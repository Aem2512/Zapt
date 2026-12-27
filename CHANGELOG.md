# Changelog








## 1.2.9
- Fixed: the automatic update check never ran on Android 14 and newer. It now starts by itself after this update. Check Now always worked.
- For this, Zapt can now see whether the phone is online (Android's "view network connections", no question asked).
## 1.2.8
- New: Beta Versions on the Updates page. Turn it on to get test versions of Zapt before everyone else, from Check Now and the automatic check. They may have bugs. A test version shows as Beta.
## 1.2.7
- App Lock asks every time you come back to Zapt, not only after 30 seconds away. Settings › Lock After: every close, or after 1, 2, 5 or 10 minutes.
- Picking a file or granting a permission from inside Zapt doesn't lock it.
## 1.2.6
- The time of each notification now sits in the same place on every row, whatever the app name or picture.
## 1.2.5
- Fixed: the update check could say "Up to date" when a newer version was out. When GitHub's API refuses (its hourly limit), the check now asks the releases page instead, which has no such limit.
## 1.2.4
- Check Now: the limit is 3 GitHub checks in 3 minutes (was 30).
## 1.2.3
- Check Now asks GitHub at most 3 times in 30 minutes while you are up to date; more taps show the last answer. If GitHub doesn't answer, a check from the last hour is shown instead of "Couldn't check".
## 1.2.2
- The card with the icon is only on the log now, not in Settings.
- Its glow is the icon's own colour instead of the phone's theme colour.
## 1.2.1
- Cleaner icons: no thin light edge around the frosted card.
- The springy card with the icon is now at the top of the log too, and it shows the icon without its dark tile.
## 1.2.0
- Deleted and edited messages: when someone deletes or edits a chat message (WhatsApp, Telegram and other chat apps), Zapt keeps what it first said and tags it Deleted or Edited. Works in any language, even when the phone stays locked.
- Sender photos with the app's icon on the corner, and notification pictures. Tap one to see it full screen, zoom in, and save it to the gallery or to Files.
- One-time codes are found even when the sender doesn't follow the usual format (Turkish cargo and bank SMS too). A code card with Copy Code; tap the code to copy it. Copied codes are hidden in the clipboard preview.
- Tracking numbers, order numbers and links are highlighted too, with Copy and Open buttons. Highlight Words: add your own words.
- Swipe a notification left to delete it. Long-press to select several, then copy or delete them.
- New icons: four frosted-glass designs to pick from in Settings › App Icon. Your home screen icon may need adding again once after this update.
- Setup Guide on first launch, and Send Test Notifications in Settings.

## 1.1.0
- New ColorOS 17 look, like Trace and Cue: the log is grouped by day, with a ColorOS search bar and app chips.
- New icon: a violet notification card with a gold bolt.
- Tap a notification for its full text: copy it, open the app, show all from that app, mute it or delete it.
- Settings page with setup checks (notification access, battery, auto launch), Keep Notifications, Muted Apps, App Lock and the Quick Settings tile.
- In-app updates, settings backup and import, and Version History.
- The log is now plain SQLite with full-text search, so 1.0.0's log starts empty.

## 1.0.0
- First signed release.
- Logs notifications locally with full-text search, per-app mute, auto-prune and JSON export.
- Quick Settings tile for one-tap access.
