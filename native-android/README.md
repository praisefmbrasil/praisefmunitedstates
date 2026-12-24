# Praise FM USA — Android native beta

Separate from main; not for merging into the production website. The React interface is bundled in Capacitor; Media3 ExoPlayer and MediaSessionService own the audio. Version 1.0.7 uses the existing station branding and switches from SejaHost to the direct Zeno AutoDJ stream if playback fails or buffers for about ten seconds. Zeno is retried if it stalls. After at least 30 seconds on backup and two healthy primary status responses 20 seconds apart, the player returns to SejaHost. Native metadata follows the selected source and does not open a second audio listener.

The native player uses an 8–20 second buffer, starts after 1.5 seconds, and resumes after 3.5 seconds. Actual end-to-end delay depends on the network and server queues.

## Build and test

Use GitHub Actions / Praise FM Android Beta on the android-native branch. The workflow generates the Capacitor platform, installs the native service and builds a debug-signed APK and can build an official APK using the existing station signing key. For upgrade testing, use the signed 1.0.7 APK, not the debug APK.

1. Test default battery settings and 60 minutes of locked-screen playback.
2. Open other apps and reopen Praise FM; verify that the interface reflects native playback.
3. Interrupt internet for 20–30 seconds, restore it, verify automatic recovery.
4. Pause manually; verify it does not reconnect. Test calls and Bluetooth disconnect.
5. Check schedule, metadata, API content and volume controls. The APK bundles the current layout and schedule; a new build is needed for changes to bundled content.
6. Compare the live audio against TuneIn on the same network immediately after playing and again after 15 minutes; verify that latency does not accumulate. Check for interruptions after switching Wi-Fi/mobile data.
7. Confirm SejaHost listener registration; interrupt only SejaHost and verify Zeno audio and matching titles, then restore SejaHost and verify automatic return. Pause and play again; verify the counter and the music title.

The signed 1.0.7 APK must be validated on an Android device before public release.
