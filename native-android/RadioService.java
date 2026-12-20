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
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.session.MediaSession;
import androidx.media3.session.MediaSessionService;

@OptIn(markerClass = UnstableApi.class)
public final class RadioService extends MediaSessionService {
    static final String STREAM = "https://server21.srvsh.com.br:8892/stream";
    private static final String FALLBACK_STREAM = "https://stream.zeno.fm/vku09lx2rkntv";
    private boolean usingFallback;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ExoPlayer player;
    private MediaSession session;
    private TrackHistory trackHistory;
    private int retries;
    private long bufferingSince;
    private final Runnable retry = () -> {
        if (player != null && player.getPlayWhenReady()) {
            restartLiveStream();
        }
    };
    private final Runnable watchdog = new Runnable() {
        @Override public void run() {
            if (player != null && player.getPlayWhenReady()) {
                if (player.getPlaybackState() == Player.STATE_BUFFERING &&
                    bufferingSince != 0 && android.os.SystemClock.elapsedRealtime() - bufferingSince > 30000) {
                    bufferingSince = android.os.SystemClock.elapsedRealtime();
                    handler.removeCallbacks(retry);
                    restartLiveStream();
                }
            }
            handler.postDelayed(this, 5000);
        }
    };

    @Override public void onCreate() {
        super.onCreate();
        DefaultHttpDataSource.Factory http = new DefaultHttpDataSource.Factory()
            .setUserAgent("PraiseFM-Android/1.0.3")
            .setConnectTimeoutMs(15000)
            .setReadTimeoutMs(20000);
        player = new ExoPlayer.Builder(this)
            .setMediaSourceFactory(new DefaultMediaSourceFactory(http))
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
                    // A new listening session should prefer SejaHost again.
                    handler.post(() -> {
                        if (player != null && !player.getPlayWhenReady() && usingFallback) {
                            player.stop();
                            usingFallback = false;
                            player.setMediaItem(stationItem(STREAM));
                        }
                    });
                }
            }
        });
        PendingIntent activity = PendingIntent.getActivity(this, 0,
            new Intent(this, MainActivity.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        session = new MediaSession.Builder(this, player).setSessionActivity(activity).build();
        handler.postDelayed(watchdog, 5000);
        trackHistory = new TrackHistory(this);
    }

    private static MediaItem stationItem(String uri) {
        return new MediaItem.Builder()
            .setUri(uri)
            .setMediaMetadata(new MediaMetadata.Builder()
                .setTitle("Praise FM USA")
                .setArtist("Live Christian Radio")
                .build())
            .build();
    }

    // An error, unexpected end or prolonged buffering opens the other server
    // at its live edge. Only one media source is connected at a time.
    private void restartLiveStream() {
        if (player == null || !player.getPlayWhenReady()) return;
        usingFallback = !usingFallback;
        player.stop();
        player.setMediaItem(stationItem(usingFallback ? FALLBACK_STREAM : STREAM), true);
        player.prepare();
        player.play();
    }

    private void scheduleRetry() {
        handler.removeCallbacks(retry);
        handler.postDelayed(retry, Math.min(30000, 2000L << Math.min(retries++, 4)));
    }

    @Override public MediaSession onGetSession(MediaSession.ControllerInfo controllerInfo) {
        return session;
    }

    @Override public void onDestroy() {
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
