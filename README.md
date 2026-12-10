# Zapt

Your notification history for Android, in the ColorOS 17 style of [Trace](https://github.com/Aem2512/Trace) and [Cue](https://github.com/Aem2512/Cue). Inspired by the iOS tweak Ve.

## Features
- **Notification log**: every notification you get is saved on the phone, grouped by day. Nothing is sent anywhere.
- **Search**: full-text search across apps, senders, titles and messages, plus one-tap app filters.
- **Chat apps**: keeps the sender and the full message, even if it is later unsent or deleted.
- **Details**: tap a notification to copy its text, open the app, see everything from that app, mute it or delete it.
- **Clean log**: skips group summaries, progress bars, ongoing and media notifications, and quick repeats.
- **Privacy**: App Lock (fingerprint, face or screen lock), Muted Apps, and auto-delete after a week, a month, 3 months, a year, or never.
- **Quick Settings tile**, JSON export, settings backup, and in-app updates from this repository's releases.

## Install
Download `Zapt-<version>.apk` from [Releases](https://github.com/Aem2512/Zapt/releases). Then, in Zapt's Settings:
1. Turn on **Notification Access**.
2. Set **Battery** to Unrestricted.
3. On ColorOS, allow **Auto Launch** and background activity, so the listener keeps running.

## Building
CI builds Zapt as a module of [COUI17](https://github.com/TIANLI0/COUI17) (pinned by commit), then signs it in a separate job and publishes it to Releases. Notes come from `CHANGELOG.md`.

## License
GPL-3.0. Built with COUI17 by TIANLI0 (Apache-2.0).
