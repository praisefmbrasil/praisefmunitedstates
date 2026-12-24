package com.praisefmradio.app;

import android.content.ComponentName;
import androidx.core.content.ContextCompat;
import androidx.media3.common.Player;
import androidx.media3.common.PlaybackParameters;
import androidx.media3.session.MediaController;
import androidx.media3.session.SessionToken;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.google.common.util.concurrent.ListenableFuture;

@CapacitorPlugin(name = "PraiseRadio")
public final class RadioPlugin extends Plugin {
    private ListenableFuture<MediaController> future;
    private MediaController controller;
    private boolean destroyed;
    private final Player.Listener listener = new Player.Listener() {
        @Override public void onEvents(Player player, Player.Events events) {
            notifyListeners("state", status(player));
        }
    };

    private JSObject status(Player player) {
        JSObject data = new JSObject();
        data.put("playing", player.isPlaying());
        data.put("requested", player.getPlayWhenReady());
        data.put("buffering", player.getPlaybackState() == Player.STATE_BUFFERING);
        data.put("volume", (double) player.getVolume());
        return data;
    }

    private interface Action { void run(MediaController c); }

    private void withController(PluginCall call, Action action) {
        getActivity().runOnUiThread(() -> {
            if (destroyed) { call.reject("Radio bridge closed"); return; }
            try {
                if (future == null) {
                    SessionToken token = new SessionToken(getContext(),
                        new ComponentName(getContext(), RadioService.class));
                    future = new MediaController.Builder(getContext(), token).buildAsync();
                }
                final ListenableFuture<MediaController> pending = future;
                pending.addListener(() -> {
                    if (destroyed) { call.reject("Radio bridge closed"); return; }
                    try {
                        MediaController c = pending.get();
                        if (controller != c) {
                            controller = c;
                            c.addListener(listener);
                        }
                        action.run(c);
                        call.resolve(status(c));
                    } catch (Exception e) {
                        if (future == pending) {
                            MediaController.releaseFuture(pending);
                            future = null;
                            controller = null;
                        }
                        call.reject("Native radio unavailable", e);
                    }
                }, ContextCompat.getMainExecutor(getContext()));
            } catch (Exception e) {
                call.reject("Cannot connect to native radio", e);
            }
        });
    }

    @PluginMethod public void play(PluginCall call) {
        withController(call, c -> {
            if (c.getPlaybackState() == Player.STATE_IDLE || c.getPlaybackState() == Player.STATE_ENDED) {
                if (c.getPlaybackState() == Player.STATE_ENDED) c.seekToDefaultPosition();
                c.prepare();
            }
            c.play();
        });
    }

    @PluginMethod public void pause(PluginCall call) {
        withController(call, c -> { c.pause(); c.stop(); });
    }

    @PluginMethod public void history(PluginCall call) {
        try {
            JSObject result = new JSObject();
            result.put("tracks", new com.getcapacitor.JSArray(TrackHistory.snapshot(getContext())));
            String current = TrackHistory.current(getContext());
            result.put("current", current.equals("null") ? org.json.JSONObject.NULL : new org.json.JSONObject(current));
            call.resolve(result);
        } catch (Exception e) {
            call.reject("Could not read track history", e);
        }
    }

    @PluginMethod public void status(PluginCall call) {
        withController(call, c -> {});
    }

    @PluginMethod public void setAudio(PluginCall call) {
        withController(call, c -> {
            Double volume = call.getDouble("volume");
            Double speed = call.getDouble("speed");
            if (volume != null && Double.isFinite(volume)) c.setVolume((float)Math.max(0, Math.min(1, volume)));
            if (speed != null && Double.isFinite(speed)) c.setPlaybackParameters(new PlaybackParameters((float)Math.max(0.5, Math.min(2, speed))));
        });
    }

    @Override protected void handleOnDestroy() {
        destroyed = true;
        if (controller != null) controller.removeListener(listener);
        if (future != null) MediaController.releaseFuture(future);
        controller = null;
        future = null;
        super.handleOnDestroy();
    }
}
