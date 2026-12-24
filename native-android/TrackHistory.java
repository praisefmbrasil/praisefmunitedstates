package com.praisefmradio.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Keeps the last music titles independently of the WebView lifecycle. */
final class TrackHistory implements AutoCloseable {
    private static final String ENDPOINT = "https://server21.srvsh.com.br:8892/stats?sid=1&json=1";
    private static final String BACKUP_ENDPOINT = "https://api.zeno.fm/mounts/metadata/subscribe/qalochfsdoftv";
    private static final String CURRENT = "current";
    private static final String PREFS = "praise_tracks";
    private static final String KEY = "history";
    private static final String[] BLOCKED = {"praise fm", "praisefm", "commercial", "spot", "promo", "ident", "sweeper", "intro", "program", "announcement", "station id", "jingle", "bumper"};
    private final SharedPreferences prefs;
    private volatile boolean closed;
    private volatile boolean backup;
    private volatile int generation;
    private final Thread worker;
    private volatile HttpURLConnection connection;

    TrackHistory(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().remove(CURRENT).apply();
        worker = new Thread(this::run, "PraiseFM-metadata");
        worker.setDaemon(true);
        worker.start();
    }

    static String snapshot(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]");
    }

    static String current(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(CURRENT, "null");
    }

    synchronized void setBackup(boolean value) {
        if (backup == value || closed) return;
        backup = value;
        generation++;
        prefs.edit().remove(CURRENT).apply();
        worker.interrupt();
        disconnectAsync();
    }

    private static HttpURLConnection connect(String endpoint, String accept, int timeout) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(endpoint).openConnection();
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(timeout);
        conn.setRequestProperty("Accept", accept);
        conn.setRequestProperty("Cache-Control", "no-cache");
        return conn;
    }

    private static JSONObject readStatus(HttpURLConnection conn) throws Exception {
        if (conn.getResponseCode() != 200) throw new java.io.IOException("Metadata HTTP " + conn.getResponseCode());
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder payload = new StringBuilder();
            char[] buffer = new char[1024];
            int count;
            while ((count = reader.read(buffer)) != -1) {
                payload.append(buffer, 0, count);
                if (payload.length() > 65536) throw new java.io.IOException("Metadata response too large");
            }
            return new JSONObject(payload.toString());
        }
    }

    static boolean primaryOnline() {
        HttpURLConnection conn = null;
        try {
            conn = connect(ENDPOINT, "application/json", 8000);
            JSONObject status = readStatus(conn);
            return status.optInt("streamstatus", 0) == 1 && status.optInt("bitrate", 0) > 0;
        } catch (Exception ignored) {
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private void run() {
        while (!closed) {
            int token = generation;
            boolean useBackup = backup;
            long delay = useBackup ? 3000 : 15000;
            HttpURLConnection conn = null;
            try {
                conn = connect(useBackup ? BACKUP_ENDPOINT : ENDPOINT,
                    useBackup ? "text/event-stream" : "application/json", useBackup ? 35000 : 8000);
                connection = conn;
                if (closed || token != generation) continue;
                if (useBackup) {
                    if (conn.getResponseCode() != 200) throw new java.io.IOException("Zeno metadata HTTP " + conn.getResponseCode());
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                        String line;
                        while (!closed && token == generation && (line = reader.readLine()) != null) {
                            if (!line.startsWith("data:")) continue;
                            try {
                                JSONObject event = new JSONObject(line.substring(5).trim());
                                accept(event.optString("streamTitle", ""), token);
                            } catch (Exception ignored) {}
                        }
                    }
                } else {
                    JSONObject data = readStatus(conn);
                    if (data.optInt("streamstatus", 0) == 1) accept(data.optString("songtitle", ""), token);
                    else clearCurrent(token);
                }
            } catch (Exception e) {
                if (!closed && token == generation) Log.d("PraiseFM", "Metadata retry: " + e.getClass().getSimpleName());
            } finally {
                if (conn != null) conn.disconnect();
                connection = null;
            }
            if (closed) break;
            if (token != generation) continue;
            try { Thread.sleep(delay); } catch (InterruptedException ignored) {}
        }
    }

    private synchronized void clearCurrent(int token) {
        if (!closed && token == generation) prefs.edit().remove(CURRENT).apply();
    }

    private synchronized void accept(String raw, int token) {
        if (closed || token != generation) return;
        try {
            int split = raw.indexOf(" - ");
            if (split < 0) return;
            String artist = raw.substring(0, split).trim();
            String title = raw.substring(split + 3).trim();
            if (artist.isEmpty() || title.isEmpty()) return;
            String lower = (artist + " " + title).toLowerCase(Locale.ROOT);
            for (String word : BLOCKED) if (lower.contains(word)) return;
            JSONArray old;
            try { old = new JSONArray(prefs.getString(KEY, "[]")); }
            catch (Exception ignored) { old = new JSONArray(); }
            JSONObject last = old.optJSONObject(0);
            if (last != null && artist.equals(last.optString("artist")) && title.equals(last.optString("title"))) {
                prefs.edit().putString(CURRENT, last.toString()).apply();
                return;
            }
            JSONObject track = new JSONObject();
            track.put("artist", artist);
            track.put("title", title);
            track.put("playedAt", System.currentTimeMillis());
            track.put("isMusic", true);
            JSONArray next = new JSONArray();
            next.put(track);
            for (int i = 0; i < Math.min(old.length(), 19); i++) next.put(old.get(i));
            if (!closed) prefs.edit().putString(KEY, next.toString()).putString(CURRENT, track.toString()).apply();
        } catch (Exception ignored) { }
    }

    @Override public void close() {
        closed = true;
        worker.interrupt();
        disconnectAsync();
    }

    private void disconnectAsync() {
        HttpURLConnection conn = connection;
        if (conn != null) {
            Thread closer = new Thread(conn::disconnect, "PraiseFM-metadata-close");
            closer.setDaemon(true);
            closer.start();
        }
    }
}
