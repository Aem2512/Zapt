# Zapt

A non-root Android notification logger inspired by Litten/Alexandra's iOS tweak **Ve**, designed to work cleanly alongside **ColorOS 17** without fighting system UI.

## Features
- **Local Notification History**: Captures incoming notifications via `NotificationListenerService` into a local Room database (no internet permission required).
- **Instant Full-Text Search**: Room FTS4 search across app names, senders, titles, and message bodies.
- **Smart Filtering & Deduplication**: Skips empty group-summary shells, download progress bars, ongoing media ticks, and rapid duplicate updates.
- **MessagingStyle Support**: Extracts full chat sender names and multi-line text (including messages later unsent/deleted).
- **Quick Settings Tile**: Add **Zapt Log** to ColorOS Control Center (or pin Zapt in Smart Sidebar) for one-tap access.
- **Privacy & Retention**: Per-app mute/ignore list, optional biometric lock, configurable auto-prune (7d / 30d / 90d / Forever), and JSON export.
- **Releases**: Every push to main builds a signed APK and publishes it as `Zapt-<version>.apk` on the [Releases](https://github.com/Aem2512/Zapt/releases) page, with notes from `CHANGELOG.md`.

## ColorOS 17 Setup Tips
1. Grant **Notification Access** to Zapt from the in-app prompt.
2. Open **Settings → ColorOS Background & Auto-Launch** inside Zapt and enable **Allow background activity** and **Allow auto-launch** so ColorOS doesn't kill the listener.
3. Optional: Add the **Zapt Log** Quick Settings tile or pin Zapt to **Smart Sidebar**.

## Push to Your GitHub
```bash
unzip zapt-android.zip -d zapt
cd zapt
git init -b main
git add .
git commit -m "Initial commit: Zapt notification logger for Android"
gh repo create zapt --public --source=. --remote=origin --push
```
*(Or create an empty repo on github.com and run `git remote add origin https://github.com/<your-username>/zapt.git && git push -u origin main`.)*
