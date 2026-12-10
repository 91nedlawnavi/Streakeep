# Streakeep

Streakeep is a proposed open-source Android app for keeping TikTok streak conversations active with less daily effort. Register your existing chats, set one shared message, and tap **Send all**. Streakeep uses Android Accessibility to work through the selected chats hands-free in the installed TikTok app.

Streakeep warns you before it controls the screen and gives you a **Stop** control throughout the run. It sends once per selected chat per local calendar day, shows the latest result for each chat, and lets you retry failed chats. If it cannot confirm a send, it asks you to check the conversation.

The first build targets one phone running Android 16 with TikTok in English and one signed-in account. Settings and results stay on the phone. The planned deliverable is an installable APK with the full app source in this repository.

## Development

[PRD.md](PRD.md) holds the product requirements, build sessions, phone checks, and current checkpoint. Start there when picking up development.

The app and APK are pending. Public release and license selection come after personal validation.

## Constraints

The phone needs to be unlocked during a run. TikTok interface changes can affect which chats and controls Streakeep can verify. A confirmed send means the new outgoing message appeared in the chat. TikTok controls streak eligibility and whether the badge updates.

TikTok's terms for Indonesia prohibit automated scripts from interacting with the service. Running Streakeep locally still carries account enforcement risk. [TikTok Terms of Service](https://www.tiktok.com/legal/page/row/terms-of-service/id)
