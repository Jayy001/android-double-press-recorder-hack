# PowerRec

Double-press the power button on a Pixel and Pixel Recorder starts recording. Double-press again and it stops.

I wanted a one-gesture way to start a recording, and Android doesn't let you remap the power button to an app. So this uses a workaround that takes advantage of the Wallet shortcut.

## How it works

The double-press power gesture can open Wallet, and Android lets you pick which app counts as your wallet. PowerRec registers as one, with no cards. When the gesture fires, SystemUI opens its Wallet screen. An accessibility service in PowerRec notices that screen, opens Recorder's record screen, and taps Record for you.

```mermaid
sequenceDiagram
    actor You
    participant SystemUI as Android SystemUI
    participant Watcher as PowerRec (accessibility service)
    participant Recorder as Pixel Recorder

    You->>SystemUI: Double-press power
    SystemUI->>SystemUI: Open Wallet screen (PowerRec is the wallet app)
    SystemUI-->>Watcher: Window event: WalletActivity
    Watcher->>Recorder: Open record screen (MediaStore RECORD_SOUND)
    Watcher->>Recorder: Click Record (or Stop if already recording)
    Recorder-->>You: Recording
```

Two other routes didn't work. The camera gesture is hardwired to Google Camera, so another app can't take it over. And a background service can't start the microphone on its own, which is why the app clicks Recorder's button instead of recording itself.

## Install

You need a Pixel (tested on a Pixel 9 Pro on the Android beta), USB debugging, and `adb`.

1. Download the APK from the [Releases](../../releases) page, or build it yourself (below).
2. Install it and set it up:

```sh
adb install -r app-debug.apk
adb shell cmd role add-role-holder --user 0 android.app.role.WALLET dev.skii.powerrec
adb shell settings put secure enabled_accessibility_services dev.skii.powerrec/dev.skii.powerrec.WalletWatcher
adb shell settings put secure accessibility_enabled 1
```

3. Go to Settings > System > Gestures > Double-press power button and choose Wallet.

Reinstalling resets the wallet role and the accessibility setting, so run the three `adb shell` commands again after every install.

To go back to Google Wallet:

```sh
adb shell cmd role add-role-holder --user 0 android.app.role.WALLET com.google.android.gms
```

## Build

You need JDK 17 and the Android SDK (platform 35, build-tools 35.0.0). Point `local.properties` at your SDK, then:

```sh
./gradlew assembleDebug
```

The APK lands in `app/build/outputs/apk/debug/`. It's a debug build signed with a debug key.

## Limitations

- While PowerRec is your wallet app, Google Pay tap-to-pay won't work. Switch back with the command above when you need it.
- The service finds Recorder's buttons by their English labels, "Record" and "Stop". Other languages won't match.
- I tested starting a recording with the phone unlocked. Stopping with a second double-press clicks Stop, but I haven't confirmed that part. Locked-screen use is untested.
- A Recorder update that renames or moves those buttons will break it.
- It needs the accessibility service. That service can read the screen, but it's limited to SystemUI and Pixel Recorder windows in `app/src/main/res/xml/watcher.xml`.

## Disclaimer

All the code in this repository was written by Claude, Anthropic's AI model, working from my prompts. I tested it on one phone and nobody has audited it. It comes with no warranty and no support, and you use it at your own risk. This project has no license, so it is all rights reserved until I choose one.

It is not affiliated with or endorsed by Google. Pixel, Pixel Recorder and Google Wallet belong to Google.

Recording people without their knowledge is illegal in many places. Make sure you know the rules where you are before you use this.
