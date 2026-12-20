# Praise FM USA — Android native beta

Separate from main; not for merging or production web deployment yet. The React interface is bundled in Capacitor; Media3 ExoPlayer and MediaSessionService own the audio. Native notification, lock-screen controls, audio focus, network wake mode and recovery are implemented. Version 1.0.3 connects directly to SejaHost first, with the existing Zeno stream as fallback on playback failure, unexpected end or prolonged buffering. Reopening a listening session after pausing fallback prefers SejaHost. Track metadata and recent history temporarily continue to use the Zeno metadata endpoint during the parallel broadcast. Web listening events are disabled for the APK to avoid duplicate listening statistics.

## Build and test

Use GitHub Actions / Praise FM Android Beta on the android-native branch. The workflow generates the Capacitor platform, installs the native service and builds a debug-signed APK and can build an official APK using the existing station signing key. For upgrade testing, use the signed 1.0.3 APK, not the debug APK.

1. Test default battery settings and 60 minutes of locked-screen playback.
2. Open other apps and reopen Praise FM; verify that the interface reflects native playback.
3. Interrupt internet for 20–30 seconds, restore it, verify automatic recovery.
4. Pause manually; verify it does not reconnect. Test calls and Bluetooth disconnect.
5. Check schedule, metadata, API content and volume controls. The APK bundles the current layout and schedule; a new build is needed for changes to bundled content.
6. Confirm SejaHost listener registration; interrupt the primary stream and verify fallback to Zeno without simultaneous playback. Pause and play again with primary available; verify SejaHost.

The signed 1.0.3 APK must be validated on an Android device before public release.
