# Praise FM USA — Android native beta

Separate from main; not for merging or production web deployment yet. The React interface is bundled in Capacitor; Media3 ExoPlayer and MediaSessionService own the audio. Native notification, lock-screen controls, audio focus, network wake mode and recovery are implemented. Version 1.0.5 refreshes the launcher icon, splash screen and station branding. It uses only the SejaHost stream and retrieves song titles directly from its SHOUTcast status endpoint, without opening an extra audio connection. Automatic retry reconnects to the same server. Web listening events are disabled for the APK to avoid duplicate listening statistics.

## Build and test

Use GitHub Actions / Praise FM Android Beta on the android-native branch. The workflow generates the Capacitor platform, installs the native service and builds a debug-signed APK and can build an official APK using the existing station signing key. For upgrade testing, use the signed 1.0.5 APK, not the debug APK.

1. Test default battery settings and 60 minutes of locked-screen playback.
2. Open other apps and reopen Praise FM; verify that the interface reflects native playback.
3. Interrupt internet for 20–30 seconds, restore it, verify automatic recovery.
4. Pause manually; verify it does not reconnect. Test calls and Bluetooth disconnect.
5. Check schedule, metadata, API content and volume controls. The APK bundles the current layout and schedule; a new build is needed for changes to bundled content.
6. Confirm SejaHost listener registration; interrupt the stream and restore networking to verify same-server reconnection. Pause and play again; verify the counter and the music title.

The signed 1.0.5 APK must be validated on an Android device before public release.
