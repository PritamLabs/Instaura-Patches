# Instaura · Release history

## 1.0.8 (2026-12-28)

### Navigation and Reels
- Keep all tabs full size, even after restoring older settings. List scrolling and timed hiding on Reels work independently.
- Choose Never or a 2, 3, 5 or 8 second delay. Tap the bottom of a Reel to bring the bar back.
- Keep the video and seek bar in place as the bar moves. Clear status icons and the optional shade are both supported.

### Settings and Cosmetics
- Pause character effects without losing your choices. Keep side double-tap seeking out of settings and backups.
- Improve dark control contrast, support search and translations across 14 languages.

### Compatibility
- Instagram 460.0.0.45.74 · ARM64 build 386614099 · 217 patches

[Verification and rollback](https://github.com/PritamLabs/Instaura-Patches/blob/v1.0.8/docs/cosmetics-port/V1.0.8.md)

## 1.0.7 (2026-12-27)

### Performance Improvements
- Scroll through Cosmetics with reusable preview rows. Artwork loads when a row needs to draw.
- Stop pending animation callbacks when a row leaves the screen. Share character labels and dialog colors instead of rebuilding them for every choice.

### Bug Fixes
- Clear stale artwork if a preview fails. Returning to the row retries the preview.
- Keep the selected label and check mark together as rows are reused.

### Improvements
- The Morphe source now includes a lavender camera icon and grouped release history. Instagram keeps its stock launcher icon by default.
- Already on 1.0.7 RC1? The stable patch bundle is identical. No repatch is needed.

### Updated App Support
- Instagram 460.0.0.45.74 · ARM64 build 386614099 · 217 patches

## 1.0.6 (2026-12-27)

### Improvements
- With Ask before a call enabled, cancel supported voice and video calls if the prompt cannot open. Ignore duplicate answers and obscured confirmation taps.
- Respect settings excluded from backups. Leave ambiguous redirect links on their original path.

### Performance Improvements
- Development build 1.0.5 reused shader inputs, reduced repeated settings lookups and scheduled decorative redraws with Android's animation frames.
- Delay diagnostic formatting until needed and reuse waveform measurements within a drawing batch.

### Bug Fixes
- Development build 1.0.4 skipped extension startup in isolated, browser sandbox and zygote warmer processes.
- Preserve saved pause decisions when storage is unavailable and limit retries when checking the safe-mode marker.

### Features
- Development build 1.0.3 added more waveform shapes, recording and playback preview phases, and shared rendering resources for compatible seek bars and like effects. Some voice animations can still be intermittent.

## 1.0.2 (2026-12-26)

### Bug Fixes
- Use the phone's emoji if a selected pack is unreadable. Keep the preference, avoid the repeated startup toast and allow a manual retry without a backup import.
- Cancel covered likes and follows if an enabled confirmation cannot open. Recheck follow status before replaying the action.

### Improvements
- Redact recognized credentials, contact details and message fields before buffering new diagnostics or writing crash reports.
- Limit shader error details. Check the patch catalog, archive and DEX files during bundle validation.

## 1.0.1 (2026-12-26)

### Improvements
- Show the lavender camera at startup on Android 13 and later. Keep the default Instagram launcher icon and existing icon choices.
- Use Instaura in Settings, the shortcut and the header while preserving custom names.

## 1.0.0 (2026-12-26)

### Features
- Introduce Instaura for Instagram 460 with 17 Cosmetics controls, 25 character packs and 23 live wallpapers.
- Customize Feed and Reels seek bars, Story progress and rings, chat scenes, typing, pull-to-refresh and like effects.
- Sync character selections and match Reel colors alongside existing Liquid Glass, privacy and navigation options.
