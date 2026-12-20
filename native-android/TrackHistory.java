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
        long delay = 20000;
        while (!closed) {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(ENDPOINT).openConnection();
                connection = conn;
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setRequestProperty("Accept", "application/json");
                conn.setRequestProperty("Cache-Control", "no-cache");
                if (closed) break;
                if (conn.getResponseCode() != 200) throw new java.io.IOException("Metadata HTTP " + conn.getResponseCode());
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder payload = new StringBuilder();
                    char[] buffer = new char[1024];
                    int count;
                    while (!closed && (count = reader.read(buffer)) != -1) {
                        payload.append(buffer, 0, count);
                        if (payload.length() > 65536) throw new java.io.IOException("Metadata response too large");
                    }
                    if (!closed) {
                        JSONObject data = new JSONObject(payload.toString());
                        if (data.optInt("streamstatus", 0) == 1) accept(data.optString("songtitle", ""));
                    }
                }
                delay = 20000;
            } catch (Exception e) {
                if (!closed) Log.d("PraiseFM", "Metadata retry: " + e.getClass().getSimpleName());
                delay = Math.min(60000, delay * 2);
            } finally {
                if (conn != null) conn.disconnect();
                connection = null;
            }
            if (closed) break;
            try { Thread.sleep(delay); } catch (InterruptedException ignored) {}
        }
    }

    private void accept(String raw) {
        if (closed) return;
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
