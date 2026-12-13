# Streakeep product requirements

## Objective

Make it easy to keep several existing TikTok streak conversations active. The user registers their chats and writes one shared message. Each day, they open Streakeep and tap **Send all** once. Streakeep temporarily controls the unlocked phone, works through the chats hands-free, and shows where it succeeded or needs help.

The first release is a personal APK for the user's Android 16 phone, with TikTok in English and one account signed in. Build and validate it on that phone first. Public open-source release comes later. The repository will contain the full app source, and the installed app will use the user's existing TikTok app and Android Accessibility. Setup, settings, and results stay on the phone. The app runs independently of any backend, VPS, or separate automation app.

Success means the user can start a batch with one tap, check the results at a glance, and recover from a failure without redoing the successful chats. Confirmation means a new outgoing message appeared in the intended TikTok chat. Streak badges, replies, and outgoing messages sent manually in TikTok play no part in deciding whether to send.

## First-release experience

### Setup

1. Open Streakeep and follow the prompt to enable its Accessibility service. Show whether it is ready and what to fix if the service is off or TikTok is unavailable.
2. Tap **Add chat** and open the existing conversation in TikTok. Streakeep captures the recipient from the open conversation and shows the chat it identified for the user to confirm. Choose the exact capture interaction after inspecting the target phone. If Streakeep cannot identify the chat reliably, it explains why registration failed.
3. Repeat for each desired chat. Show registered chats in one list with an inclusion toggle and a remove action per chat. Registering the same chat again keeps one entry. The toggle controls which chats the next **Send all** includes.
4. Save one nonblank text message shared by all selected chats. A run requires at least one selected chat and a saved message.

### Run a batch

- **Send all** is the only way to start a regular batch. Show a warning beside it explaining that Streakeep will control the screen until the run finishes or the user stops it. The tap starts the batch directly.
- Use the selected chats and saved message as they were when the batch started. Process one chat at a time. Keep one run active at a time even if the user taps again.
- Show which chat is in progress, with an accessible **Stop** control while TikTok is on screen. Verify its placement and operation on the target phone before the first real send. When the user stops, prevent further send actions and retain completed results. If a send was already issued and remains unconfirmed, show **Check in TikTok**. Unreached chats remain eligible when the user next taps **Send all**.
- When the run finishes or stops, show the latest result for each chat in Streakeep. If the phone locks, the service disconnects, or TikTok reaches an unexpected state the app cannot safely leave, stop the batch and explain what happened. Require a deliberate tap to start again.

### Read results and retry

| What the user sees | What happens next |
| --- | --- |
| **Ready** | The selected chat has no attempt for the current day. **Send all** can run it. |
| **Sent today** | Streakeep confirmed the outgoing message, or the user confirmed it during review. Later runs that day skip this chat. |
| **Failed** with a short reason | Streakeep stopped before issuing Send. **Try again** runs only selected chats that failed before Send today. |
| **Check in TikTok** | Send may have happened. Open the chat and check. Choose **Mark as sent** if the message is present, or **Try this chat again** if it is absent. The retry is specific to that chat. |

Show the date with a previous day's result. A later run that skips a chat already sent today keeps **Sent today** visible. An unreached chat keeps its previous result, with today's eligibility visible. Use clear failure reasons such as **Chat couldn't be verified** or **Send button couldn't be found**.

## Send and recovery rules

1. **Match the registered chat.** Use a recipient identifier the prototype can verify during both registration and sending. A display name by itself is insufficient when it can refer to multiple chats. Before entering text, confirm the intended TikTok conversation is open. Immediately before Send, verify the conversation again and check that the composer contains exactly the saved message. If the chat, composer, or Send control is ambiguous, record the failure and advance only if TikTok can return to a known screen.
2. **Send once per chat for the phone's local calendar date.** Guard by the registered chat identity and date. A changed message, a re-registration of the same chat, or a process restart leaves the same-day guard in force. Use the date immediately before the send attempt. If the local date changes during a batch, finish accounting for any send already issued, then stop so the user can start the new day's run deliberately.
3. **Record the attempt before issuing Send.** Persist a record that the send may have happened immediately before issuing the action. If the process stops in that window, recover the chat as **Check in TikTok**. Ordinary runs and **Try again** leave a same-day uncertain attempt for review. After the user checks the conversation, **Mark as sent** records a confirmation for that attempt's date. **Try this chat again** authorizes one new attempt, subject to the same checks and the current day's send guard.
4. **Confirm a new outgoing message.** Compare the conversation before and after Send so a pre-existing identical message cannot count as success. A successful UI click alone leaves the result uncertain. Persist the result before advancing to the next chat.
5. **Keep recovery simple.** Following a stop, **Send all** can pick up eligible chats, including those the run did not reach. A new day permits a new daily send. Earlier unresolved results remain visible until superseded and do not trigger catch-up attempts. Store the state required for the send guard and latest results locally.

## Release scope

The personal APK covers text messages to existing, registered TikTok conversations, manual batch runs, Stop, retries, and the latest result per chat. Broader device, language, and account support belongs to a later release decision. Scheduling, unlock triggers, automatic retries, per-chat messages, a history screen, analytics, and streak badge verification are outside the first release.

## Development sessions

Work through one session at a time. The phone check is the handoff for the user. At the end of each session, update the checkpoint with the outcome, the latest build or commit, and the next session. If a phone check exposes a blocker, record the exact screen or behavior and carry that session forward. Use the same known test chat for the first send checks, with an identifiable test message.

### Session 1. Install the app shell

- **Build** the Android project, a debug APK, and a small setup screen that reports whether TikTok and the Accessibility service are ready. Add build and install instructions to the README once the commands are verified.
- **Phone check.** Install the APK, open Streakeep, and enable its Accessibility service. Turn the service off and back on to check that the app reflects both states.
- **Done when** the project builds from the repo, the app runs on the target Android 16 phone, and the readiness display matches the phone's settings.

### Session 2. Register and recognize one chat

- **Build** the registration flow and a read-only check that recognizes the registered conversation on screen. Inspect the actual English TikTok screens on the target phone and record which indicators reliably identify the recipient and composer.
- **Phone check.** Register one existing chat, reopen Streakeep, and verify that it remembers the chat. Run the recognition check on that chat, a different chat, and a non-chat TikTok screen.
- **Done when** the correct chat is recognized after restarting Streakeep and the other screens are rejected. If the phone exposes no reliable recipient identifier, resolve that finding before enabling Send.

### Session 3. Send once to the test chat

- **Build** the single-chat **Send all** path, including the shared message field, warning, access to **Stop** from TikTok, recipient and composer checks, persisted daily guard, and confirmation of a new outgoing message. Implement the uncertain state before enabling the first actual Send action.
- **Phone check.** Tap **Send all** and verify exactly one new message and **Sent today**. Tap it again after restarting Streakeep and verify there is still one. Use a controlled test that presents a wrong chat or unexpected screen at verification and check that Send is never issued. Use **Stop** on a test run to check that it prevents subsequent send actions.
- **Done when** the intended message is confirmed in the intended chat, same-day duplicates are skipped after restart, and the stop and recipient checks pass on the phone.

### Session 4. Run multiple chats and retry failures

- **Build** chat selection, sequential processing, per-chat results, and **Try again** for failed chats. Finish the explicit review and single-chat retry flow for **Check in TikTok**.
- **Phone check.** Run a small batch with one successful chat and a controlled failure before Send. Fix the failure and tap **Try again**. Verify that it processes the failed chat alone. On a fresh batch with eligible chats, stop midway and verify a later **Send all** can reach the unfinished chats without resending to successful ones.
- **Done when** the user can register, select, and send to several chats from the same screen and recover using the displayed results.

### Session 5. Verify recovery and package the personal APK

- **Build and verify** the release candidate against the phone checklist below. Exercise uncertain sends and day boundaries with controlled test conditions so the checks can be repeated. Document the exact APK installation and everyday use steps in the README.
- **Phone check.** Install the candidate and use it for a normal batch on two local dates. Verify results, interruption recovery, and that a new day allows a new send.
- **Done when** the checklist passes, the APK can be installed on the target phone, and the user can complete setup and a daily run from the README.

### Later session. Prepare a public release

After personal validation, decide the initial public compatibility scope, choose an open-source license, and document what was tested and any known limitations. Review distribution and the applicable service terms noted in the README. Personal APK delivery can be completed before this session.

## Personal APK acceptance checklist

- [ ] The APK installs on the target Android 16 phone. Setup clearly shows when TikTok or Accessibility access needs attention.
- [ ] The user can register and select multiple existing chats and save one shared message. Settings survive an app restart.
- [ ] One **Send all** tap starts a hands-free run. The warning is visible beforehand, and **Stop** is reachable while TikTok is open.
- [ ] Each successful chat shows one new outgoing message with the saved text. A second run that day, including after a restart, sends nothing to confirmed chats. A new local date allows a new send.
- [ ] If a recipient, composer, or Send control cannot be verified, no message is sent to that chat. An existing identical message cannot confirm a new send.
- [ ] **Try again** runs only selected pre-send failures from today. **Check in TikTok** survives restart and keeps an uncertain same-day attempt out of ordinary runs until the user reviews it.
- [ ] Stopping or losing screen access prevents new send actions. Completed results remain visible, unresolved actions are shown for review, and untouched eligible chats can be picked up with **Send all**.
- [ ] The README identifies the tested phone setup and gives working build, installation, and daily-use instructions.

## Current checkpoint

Session 1 is complete. The setup screen reports TikTok availability and the Streakeep Accessibility service state. The Gradle wrapper build and lint passed, and the debug APK signature verified. Build 0.1.0 targets Android 16 (API 36) and is available at `app/build/outputs/apk/debug/app-debug.apk`.

The signed debug APK is also available for download from the Session 1 prerelease. [Streakeep 0.1.0](https://github.com/91nedlawnavi/Streakeep/releases/tag/v0.1.0)

On an Android 16 emulator, the APK installed and opened, the setup button opened Android Accessibility settings, and the status changed when the service was turned on or off. TikTok availability was checked with no TikTok installed and with test packages for both supported TikTok package IDs.

Play Protect initially blocked direct installation on the target phone with “App blocked to protect your device” and a sensitive-data warning. The APK has since been installed and opened on the phone. The phone check confirmed **TikTok Available** and that the Accessibility row reflected **On**, **Off**, and **On** as the service was toggled.

Session 2 is complete with debug build 0.2.0 (`8fae622`) on the OPPO Reno14 5G (CPH2737, Android 16). The English TikTok 47.9.3 build (`com.ss.android.ugc.trill`, version code 470903) exposes one editable control under `ui_slot_input_layout_redesign` in the test conversation. Its chat header opens the recipient’s profile, where `tg5` under `view_profile` exposes the `@username`. The preview uses this route for the tested TikTok version and keeps the registered handle on the phone.

On the target phone, **Add chat → Inspect chat** opened the recipient’s profile and showed the username for confirmation in Streakeep. The saved chat survived a cold start and **Check chat** recognized it. A different one-to-one chat returned **This is a different chat**. The Inbox returned **Couldn’t verify an open TikTok conversation**. ColorOS turned off the service when Streakeep was force-stopped for the restart test, so it was re-enabled before recognition checks. Build, lint, and APK signature verification passed.

**Next session.** Session 3, send once to the registered test chat. Verify the return from the recipient profile to the conversation and add the Stop control, daily guard, and uncertain-attempt record before enabling the first send action.
