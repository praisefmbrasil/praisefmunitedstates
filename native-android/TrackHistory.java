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
    private static final String ENDPOINT = "https://api.zeno.fm/mounts/metadata/subscribe/vku09lx2rkntv";
    private static final String PREFS = "praise_tracks";
    private static final String KEY = "history";
    private static final String[] BLOCKED = {"praise fm", "praisefm", "commercial", "spot", "promo", "ident", "sweeper", "intro", "program", "announcement", "station id", "jingle", "bumper"};
    private final SharedPreferences prefs;
    private volatile boolean closed;
    private final Thread worker;
    private volatile HttpURLConnection connection;

    TrackHistory(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        worker = new Thread(this::run, "PraiseFM-metadata");
        worker.setDaemon(true);
        worker.start();
    }

    static String snapshot(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]");
    }

    private void run() {
        long delay = 2000;
        while (!closed) {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(ENDPOINT).openConnection();
                connection = conn;
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(90000);
                conn.setRequestProperty("Accept", "text/event-stream");
                conn.setRequestProperty("Cache-Control", "no-cache");
                if (closed) break;
                if (conn.getResponseCode() != 200) throw new java.io.IOException("Metadata HTTP " + conn.getResponseCode());
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    StringBuilder event = new StringBuilder();
                    while (!closed && (line = reader.readLine()) != null) {
                        if (line.isEmpty()) {
                            if (event.length() > 0) {
                                accept(event.toString());
                                event.setLength(0);
                                delay = 2000;
                            }
                        } else if (line.startsWith("data:")) {
                            if (event.length() > 0) event.append('\n');
                            event.append(line.substring(5).trim());
                            if (event.length() > 16384) event.setLength(0);
                        }
                    }
                }
            } catch (Exception e) {
                if (!closed) Log.d("PraiseFM", "Metadata reconnect: " + e.getClass().getSimpleName());
            } finally {
                if (conn != null) conn.disconnect();
                connection = null;
            }
            if (closed) break;
            try { Thread.sleep(delay); } catch (InterruptedException ignored) {}
            delay = Math.min(30000, delay * 2);
        }
    }

    private void accept(String payload) {
        if (closed) return;
        try {
            String raw = new JSONObject(payload).optString("streamTitle", "");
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
            if (last != null && artist.equals(last.optString("artist")) && title.equals(last.optString("title"))) return;
            JSONObject track = new JSONObject();
            track.put("artist", artist);
            track.put("title", title);
            track.put("playedAt", System.currentTimeMillis());
            track.put("isMusic", true);
            JSONArray next = new JSONArray();
            next.put(track);
            for (int i = 0; i < Math.min(old.length(), 19); i++) next.put(old.get(i));
            if (!closed) prefs.edit().putString(KEY, next.toString()).apply();
        } catch (Exception ignored) { }
    }

    @Override public void close() {
        closed = true;
        worker.interrupt();
        HttpURLConnection conn = connection;
        if (conn != null) {
            Thread closer = new Thread(conn::disconnect, "PraiseFM-metadata-close");
            closer.setDaemon(true);
            closer.start();
        }
    }
}
