package com.praisefmradio.app;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.OptIn;
import androidx.media3.common.AudioAttributes;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.media3.session.MediaSession;
import androidx.media3.session.MediaSessionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@OptIn(markerClass = UnstableApi.class)
public final class RadioService extends MediaSessionService {
    static final String STREAM = "https://server21.srvsh.com.br:8892/stream";
    static final String BACKUP = "https://stream.zeno.fm/qalochfsdoftv";
    private static final long STALL_RECONNECT_MS = 10000L;
    private static final long BACKUP_STALL_MS = 20000L;
    private static final long FAILBACK_INTERVAL_MS = 20000L;
    private static final long FAILBACK_MIN_MS = 30000L;
    private static final long WATCHDOG_INTERVAL_MS = 2000L;
    private static final int LOADING_CHECK_BYTES = 32 * 1024;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ExoPlayer player;
    private MediaSession session;
    private TrackHistory trackHistory;
    private int retries;
    private boolean backup;
    private long backupSince;
    private long lastProbe;
    private int healthyProbes;
    private boolean probing;
    private int generation;
    private boolean destroyed;
    private final ExecutorService health = Executors.newSingleThreadExecutor();
    private long bufferingSince;
    private final Runnable retry = () -> {
        if (player != null && player.getPlayWhenReady()) {
            recoverStream();
        }
    };
    private final Runnable watchdog = new Runnable() {
        @Override public void run() {
            if (player != null && player.getPlayWhenReady()) {
                if (player.getPlaybackState() == Player.STATE_BUFFERING &&
                    bufferingSince != 0 && android.os.SystemClock.elapsedRealtime() - bufferingSince > (backup ? BACKUP_STALL_MS : STALL_RECONNECT_MS)) {
                    bufferingSince = android.os.SystemClock.elapsedRealtime();
                    handler.removeCallbacks(retry);
                    recoverStream();
                }
                if (backup) maybeProbePrimary();
            }
            handler.postDelayed(this, WATCHDOG_INTERVAL_MS);
        }
    };

    @Override public void onCreate() {
        super.onCreate();
        DefaultHttpDataSource.Factory http = new DefaultHttpDataSource.Factory()
            .setUserAgent("PraiseFM-Android/1.0.8")
            .setConnectTimeoutMs(15000)
            .setReadTimeoutMs(20000);
        // SHOUTcast is a progressive live stream, not an on-demand file.
        // Use a short queue and recheck loading frequently instead of reading
        // the default 1 MiB ahead before the next loading check.
        DefaultLoadControl loadControl = new DefaultLoadControl.Builder()
            .setBufferDurationsMs(8000, 20000, 1500, 3500)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build();
        ProgressiveMediaSource.Factory sourceFactory = new ProgressiveMediaSource.Factory(http)
            .setContinueLoadingCheckIntervalBytes(LOADING_CHECK_BYTES);
        player = new ExoPlayer.Builder(this)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(sourceFactory)
            .build();
        player.setAudioAttributes(new AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build(), true);
        player.setHandleAudioBecomingNoisy(true);
        player.setWakeMode(C.WAKE_MODE_NETWORK);
        player.setMediaItem(stationItem(STREAM));
        player.addListener(new Player.Listener() {
            @Override public void onPlayerError(PlaybackException error) {
                if (player.getPlayWhenReady()) scheduleRetry();
            }
            @Override public void onPlaybackStateChanged(int state) {
                bufferingSince = state == Player.STATE_BUFFERING ? android.os.SystemClock.elapsedRealtime() : 0;
                if (state == Player.STATE_ENDED && player.getPlayWhenReady()) scheduleRetry();
                if (state == Player.STATE_READY) {
                    retries = 0;
                    handler.removeCallbacks(retry);
                }
            }
            @Override public void onPlayWhenReadyChanged(boolean play, int reason) {
                if (!play) {
                    handler.removeCallbacks(retry);
                    retries = 0;
                    generation++;
                    healthyProbes = 0;
                }
            }
        });
        PendingIntent activity = PendingIntent.getActivity(this, 0,
            new Intent(this, MainActivity.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        session = new MediaSession.Builder(this, player).setSessionActivity(activity).build();
        handler.postDelayed(watchdog, WATCHDOG_INTERVAL_MS);
        trackHistory = new TrackHistory(this);
    }

    private static MediaItem stationItem(String uri) {
        return new MediaItem.Builder()
            .setUri(uri)
            .setMediaId(uri.equals(BACKUP) ? "zeno" : "sejahost")
            .setMediaMetadata(new MediaMetadata.Builder()
                .setTitle("Praise FM USA")
                .setArtist("Live Christian Radio")
                .build())
            .build();
    }

    // An unavailable primary falls back to Zeno; backup failures retry Zeno.
    private void recoverStream() {
        if (player == null || !player.getPlayWhenReady()) return;
        openStream(true);
    }

    private void openStream(boolean useBackup) {
        if (player == null || !player.getPlayWhenReady()) return;
        handler.removeCallbacks(retry);
        if (backup != useBackup) {
            backup = useBackup;
            generation++;
            healthyProbes = 0;
            retries = 0;
            lastProbe = 0;
            if (backup) backupSince = android.os.SystemClock.elapsedRealtime();
            if (trackHistory != null) trackHistory.setBackup(backup);
        }
        bufferingSince = android.os.SystemClock.elapsedRealtime();
        player.stop();
        player.setMediaItem(stationItem(backup ? BACKUP : STREAM), true);
        player.prepare();
        player.play();
    }

    // Probe only metadata, never open a second audio listener. Two consecutive
    // healthy responses and a minimum dwell time prevent source oscillation.
    private void maybeProbePrimary() {
        long now = android.os.SystemClock.elapsedRealtime();
        if (probing || now - backupSince < FAILBACK_MIN_MS ||
            lastProbe != 0 && now - lastProbe < FAILBACK_INTERVAL_MS) return;
        probing = true;
        lastProbe = now;
        final int token = generation;
        health.execute(() -> {
            boolean online = TrackHistory.primaryOnline();
            handler.post(() -> {
                probing = false;
                if (destroyed || player == null || !player.getPlayWhenReady() ||
                    !backup || generation != token) return;
                healthyProbes = online ? healthyProbes + 1 : 0;
                if (healthyProbes >= 2) openStream(false);
            });
        });
    }

    private void scheduleRetry() {
        handler.removeCallbacks(retry);
        handler.postDelayed(retry, Math.min(30000, 2000L << Math.min(retries++, 4)));
    }

    @Override public MediaSession onGetSession(MediaSession.ControllerInfo controllerInfo) {
        return session;
    }

    @Override public void onDestroy() {
        destroyed = true;
        health.shutdownNow();
        if (trackHistory != null) trackHistory.close();
        trackHistory = null;
        handler.removeCallbacksAndMessages(null);
        if (session != null) {
            session.getPlayer().release();
            session.release();
            session = null;
        }
        player = null;
        super.onDestroy();
    }
}
