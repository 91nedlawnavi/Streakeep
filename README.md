# Streakeep

Streakeep is a proposed open-source Android app for keeping TikTok streak conversations active with less daily effort. Register your existing chats, set one shared message, and tap **Send all**. Streakeep uses Android Accessibility to work through the selected chats hands-free in the installed TikTok app.

Streakeep warns you before it controls the screen and gives you a **Stop** control throughout the run. It sends once per selected chat per local calendar day, shows the latest result for each chat, and lets you retry failed chats. If it cannot confirm a send, it asks you to check the conversation.

The first build targets one phone running Android 16 with TikTok in English and one signed-in account. Settings and results stay on the phone. The planned deliverable is an installable APK with the full app source in this repository.

## Development

[PRD.md](PRD.md) holds the product requirements, build sessions, phone checks, and current checkpoint. Start there when picking up development.

Version 0.1.0 is the setup build. It checks whether TikTok is available and whether the Streakeep Accessibility service is on. Public release and license selection come after personal validation.

## Build the debug APK

Set `JAVA_HOME` to a JDK 17 installation and `ANDROID_HOME` to the Android SDK directory. Install Android SDK Platform 36, Build-Tools 35.0.0, and Platform-Tools from Android Studio's SDK Manager or with the SDK command-line tools. Add the SDK's command-line tools and `platform-tools` directories to your `PATH` to use `sdkmanager` and `adb`.

```sh
sdkmanager "platforms;android-36" "build-tools;35.0.0" "platform-tools"
./gradlew :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Install and check setup on Android 16

Download `streakeep-0.1.0-debug.apk` from the release's **Assets** to your computer. [GitHub Releases](https://github.com/91nedlawnavi/Streakeep/releases/tag/v0.1.0)

Use USB installation for the target phone check. Play Protect blocked direct installation of the downloaded APK with its sensitive-data warning. [Google's explanation of the warning](https://developers.google.com/android/play-protect/warning-dev-guidance#app-blocked)

Enable USB debugging, connect and unlock the phone, and approve the debugging prompt. Once `adb devices` lists the phone as `device`, run `adb install -r streakeep-0.1.0-debug.apk` from the download directory. For a local build, use `app/build/outputs/apk/debug/app-debug.apk` from the repo root. [Android device setup](https://developer.android.com/studio/run/device)

1. Open **Streakeep** and confirm the TikTok row says **Available** when TikTok is installed and enabled.
2. Tap **Open Accessibility settings**, select **Streakeep**, and turn the service on. Return to the app and confirm the Accessibility row says **On**.
3. Turn the service off, return to Streakeep, and confirm the row says **Off**. Turn it back on and confirm the row returns to **On**.

If Android displays a restricted-setting message, open **Settings → Apps → Streakeep**, then use **Allow restricted settings** in the overflow menu if it is available. [Android Help](https://support.google.com/android/answer/12623953)

## Check one chat with the 0.2.0 debug build

Build and install the debug APK over USB. Chat checks use the regional TikTok 47.9.3 build inspected on the Reno14 5G running Android 16.

1. In Streakeep, tap **Add chat**. Open an existing one-to-one conversation in TikTok and tap **Inspect chat**.
2. Streakeep opens the profile from that chat’s header and reads the profile’s `@username`. Confirm the username and tap **Save chat**.
3. Reopen Streakeep and confirm the saved username is still shown. Tap **Check chat**, open the same conversation, and tap **Inspect chat**. Repeat with a different conversation and with the Inbox open to check that both are rejected.

## Constraints

The phone needs to be unlocked during a run. TikTok interface changes can affect which chats and controls Streakeep can verify. A confirmed send means the new outgoing message appeared in the chat. TikTok controls streak eligibility and whether the badge updates.

TikTok's terms for Indonesia prohibit automated scripts from interacting with the service. Running Streakeep locally still carries account enforcement risk. [TikTok Terms of Service](https://www.tiktok.com/legal/page/row/terms-of-service/id)
