# Streakeep

Streakeep is a proposed open-source Android app that sends one configurable TikTok direct message per day to each chat you select. The goal is to keep existing streak conversations active without daily manual sends.

## Product requirements

- Deliver one installable APK with the full app source in this repository. The app runs on the user's Android phone and uses the installed TikTok app and Android's built-in Accessibility service.
- Let the user set a list of existing chats, edit a shared message, and enable or pause automatic sending. Keep settings and send history on the device. Require no separate automation app, backend, or VPS.
- Attempt the daily run after the user unlocks the phone. Use the phone's local calendar date and retain per-chat state across process restarts.
- Verify the intended recipient and the message before pressing Send. Skip a chat if its identity is ambiguous or the expected controls are missing.
- Confirm the message appears in the intended conversation. Record confirmed sends and avoid duplicate attempts if the result is uncertain, including after an interruption during a send.
- Show each chat's latest result so the user can tell whether it was sent, skipped, or needs checking.

## First milestone

Test one existing chat on the target Android phone. Verify that Streakeep can identify the conversation, enter the configured text, send it, and confirm the result. Repeat the run on the same calendar day and verify that it skips the chat. Check that an unexpected screen or a mismatched recipient stops the send. Expand to multiple chats after these checks pass.

## Constraints

The first release targets existing personal TikTok direct-message conversations. It requires the phone to be unlocked for UI interaction and may need updates when TikTok changes its interface. A confirmed send records message delivery in the chat UI. TikTok controls streak eligibility and whether the badge updates.

TikTok's terms for Indonesia prohibit automated scripts from interacting with the service. Running Streakeep locally still carries account enforcement risk. [TikTok Terms of Service](https://www.tiktok.com/legal/page/row/terms-of-service/id)

## Status

Product requirements only. The Android app and APK have yet to be built. An open-source license is pending.
