# Praise FM USA — Android native beta

Separate from main; not for merging or production web deployment yet. The React interface is bundled in Capacitor; Media3 ExoPlayer and MediaSessionService own the audio. Native notification, lock-screen controls, audio focus, network wake mode and recovery are implemented. Zeno stream remains unchanged. Web listening events are disabled for the APK to avoid false listening statistics; Zeno reports still apply.

## Build and test

Use GitHub Actions / Praise FM Android Beta on the android-native branch. The workflow generates the Capacitor platform, installs the native service and builds a debug-signed APK. Download and unzip the artifact PraiseFM-Android-beta. Private testing only; a permanent release key and version policy are needed before public distribution.

1. Test default battery settings and 60 minutes of locked-screen playback.
2. Open other apps and reopen Praise FM; verify that the interface reflects native playback.
3. Interrupt internet for 20–30 seconds, restore it, verify automatic recovery.
4. Pause manually; verify it does not reconnect. Test calls and Bluetooth disconnect.
5. Check schedule, metadata, API content and volume controls. The APK bundles the current layout and schedule; a new build is needed for changes to bundled content.
6. Compare Zeno listening hours and verify no duplicate audio stream.

First implementation, not a validated release. No APK is published to the website yet.
