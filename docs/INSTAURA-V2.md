# Instaura 2.0.0 · Android

Pritam Shil · PritamLabs
Scroll Less. Live More.

This is a locally importable Morphe patch bundle for **Instagram 460.0.0.45.74, arm64-v8a, version code 386614099**. The included checks use Android extension code and simulated host views. They cannot confirm the installed app's layout, account flags or performance. No Instagram installer, login, chat export or private media is included.

## Getting started

1. Keep your last working patch bundle and export the settings you want to keep. Retain the previous Instagram package for your usual rollback process.
2. Select the V2 MPP as a local bundle in your existing Morphe setup, then patch the matching original Instagram build with the features you intend to use. For the new controls, keep **Instaura settings**, **Jump a profile's posts to a date**, **Sort reels on profiles**, **Message box buttons**, **Read messages without the seen receipt** and **Chat history tools** selected. Follow your usual APatch mount process. The MPP is a patch bundle and cannot be installed as an APK.
3. Confirm that Instaura shows the expected version. Try a regular Home tap and a long press. If the long press already runs a different configured shortcut, free that assignment or assign Home to Instaura settings. The settings title also opens Themes & UI on a long press. The globe opens Android’s app language controls where available. Use Android Back to leave the editor.
4. For rollback, restore the working bundle through the same manager and mount workflow. Avoid clearing Instagram app data.

## Find the controls

| What you want | Where to go | Behavior |
| --- | --- | --- |
| Quick Access | Hold Home | Settings, Developer Options, Restart App, Download History, Change Themes and Activity History. Drag the title down or tap outside to dismiss. |
| Themes & UI | Quick Access → Change Themes | Select a glass engine, edit the bar, choose fonts or emoji and open profile and playback controls. |
| Oldest first | Profile → Reels → sort arrow → Oldest | Loads a separate grid of detected Reels in chronological order. Tap a tile to open the Reel. Back returns to Instagram. |
| Another way to sort | Themes & UI → Reels & Playback | Turn on Profile sort menu and Calendar shortcut, reopen the profile, switch to Reels and hold its calendar. Show the sort arrow requests the native menu on more profiles. |
| Jump to one date or Reel | Tap the calendar | Pick a date or choose Oldest reel for a single result. |
| Chat Toolkit | Themes & UI → Chat Toolkit, then reopen a chat | Tap the star where the composer has space, or hold the eye in the chat header. A regular eye tap retains the per-chat seen choices. |
| Resume by profile | Enable Continue Watching, view a Reel, then open Profile preferences | Pick a creator marked ▶. Resume opens their last recorded Reel. Select Never remember this profile to exclude it. |
| Filter captions | Smart Reels Filter or Profile preferences | Use one word or phrase per line. Clear the field to remove a filter. |
| Double tap | Reels & Playback → Custom double tap | Choose native behavior, no action, a frame saved under Pictures/Instaura or playback quality. Saving requires Android 10+ and a readable video surface. |
| Glass and tabs | Themes & UI → Reorder Navigation Bar, Liquid Glass | Hold a tab and drop it onto another. Restart after reordering. Drag the preview highlight or tap the sky to change the gradient. Width is limited by space for touch targets. |
| Companion effects | Themes & UI → Character collections | Tap a character to preview, hold to apply, or pick from the list. A collection changes the like reaction, seek bars, Story effect and chat wallpaper together. |
| Notification island | Quick Access section of Themes & UI | Changes where supported Instaura alerts appear. |
| Smart Media Quality | Reels & Playback | Uses Android's network estimates and metering together with the existing playback options. A manual quality choice takes precedence. |

## Things to check on the phone

- The new menu looks for the native Latest and Most viewed controls. A different locale, custom-drawn labels or a different Instagram test layout can prevent matching. The calendar provides a second entry. Large profiles require loading more pages, which uses data. Stop looking cancels an active scan. The local grid is limited to 12,000 distinct tiles and five minutes. Thumbnails have a separate 12 MiB budget. A date and play symbol can replace a missing thumbnail. Hidden, removed or unavailable Reels cannot be included.
- Continue Watching is off initially. It keeps one local shortcut for up to 80 creators per account. Turning it off clears the saved shortcuts for all accounts on this device. Profile preferences also lets you clear only the current account. These shortcuts do not preserve exact playback seconds.
- Chat Toolkit uses the per-chat seen feature. Mark as Read needs a held receipt. Check the recipient before sharing an audio file. Send Audio hands the chosen file to Instagram if the installed client accepts that audio format. Video to Audio saves a compatible AAC track as M4A to Music/Instaura on Android 10+. It never sends the export automatically.
- In Deleted Messages, open settings to opt in for that chat session. Opening this screen compares currently loaded messages with the prior snapshot. Only a matching explicit deletion marker counts. Instagram may remove a message without exposing a marker. Text and media type labels stay in memory only, with up to 120 entries per list. Hidden media, attachment bytes and past server deletions cannot be recovered. Leaving the chat clears this session.
- Developer Options attempts the original Home action, with a diagnostics search as fallback. Download and activity history depend on their existing tracking options. System blur depends on Android and battery settings. Some labels use English fallback. Smart backup covers supported Instaura settings. Device-only V2 flags, account shortcuts, filters and chat session data are outside that export.

## Before calling this stable

Confirm launch and restart on the actual device. Exercise regular Home, the six links, account switching, lock and pause behavior, original and chronological Reels sort, a multi-page profile on a slow connection, chat controls, text entry, media export, glass sizing during rotation and keyboard transitions, and a settings backup and restore. Check real CPU, memory and scroll behavior under normal use. Automated previews show component layouts with synthetic inputs. They contain no personal chat or profile data.
