# HushGram Cosmetics Edition V1 — source candidate
**Status: partial functional source integration, not a released MPP.**  
Audit date: 25 December 2026. Intended target: Instagram 458.0.0.58.163 (386421780), arm64, API 28+, Android 14 device. Original source and MPP target the specified version.

## Actual changelog

- Adapted InstaEclipse's original SeekBarArt, SeekBarGpu, SeekBarShaders, SeekBarScenes and associated country/vibe/mood shader sources into HushGram's extension namespace. Removed the dependency on companion-app resources, Xposed and its custom-picture storage. Converted shader text blocks to Java 11 string literals without changing their generated contents.
- Added the actual character drawing path to HushGram's existing Feed and Reels seek bar integration. The existing SeekBar drawable mechanism, level, press state, seek listeners, surrounding clipping-restoration mechanism and media controllers are reused. This is not a settings-only transfer.
- Added the existing story-progress draw-site adapter using StoryBarArt, its Canvas/GPU paths and Motifs. It collects original segment drawing calls; if a native shader is encountered or a drawing failure occurs, it replays the original parts. It does not replace story ring drawing.
- Added the original LikeBurst/LikeGpu renderers via HushGram's existing heart play/draw/end calls. Existing explicitly enabled HushGram custom like effects take precedence. No like event is synthesized or intercepted.
- Adapted the original local ReelColor engine. The visible reel is sampled at most approximately once per 1.2 seconds; the tiny bitmap stays in the process. No network requests or permissions were added.
- Added separate Feed, Reels and Story character settings, Match Reel Colours, Sync Characters, and Double-tap Follows Characters in the existing Feed settings area. Sync uses the Reels setting as its global setting. This is a deliberately reduced scope compared with InstaEclipse's complete cross-surface Characters studio.
- Added a 30 FPS maximum self-invalidation interval, visibility/detach checks, weak view references, background shader warm-up, remembered failed shader compiles, and Canvas fallback paths. Native media progress updates can still drive extra frames. Actual RAM, CPU, frame rate, battery and lifecycle behaviour are unmeasured.
- Preserved the 25 original hosted character pack archives, 23 live wallpaper shader items and one example ring item (49 item records) from the uploaded InstaEclipse source in a source-only reference directory. They are **not installed at runtime**. Catalog metadata, pack members and SHA-256 inventory are included. The original notices are retained.
- Copied the built-in TypingArt renderer as a maintenance starting point, but did not install a typing-indicator hook or expose a nonfunctional setting.
- No Kotlin patch or Smali injection site, original navigation, Liquid Glass, feed audio, Inbox, privacy, font/emoji, gesture, or manifest source was intentionally modified. This does not establish that runtime compatibility or the absence of regressions has been proven.

## Original backup verification

| Setting | Source value | Interpretation / candidate |
|---|---|---|
| reelSeekBarStyle | 2 | Cat |
| seekBarReels | 2 | Cat — source default and backup applied |
| seekBarFeed | 2 | Cat — source default and backup applied |
| seekBarStory | 17 | Reaper (source enum name CHASE) — applied |
| seekBarTyping | 17 | Reaper — no runtime hook |
| seekBarVoice | 28 | Ninja — not implemented |
| seekBarRefresh | 0 | Original/default — unchanged |
| seekBarChat | 0 | Original/default — unchanged |
| reelSeekBarTint | true | Match Reel Colours — applied |
| syncCharacters | false | Independent place choices — applied |
| likeFollowsCharacters | Absent | FeatureFlags upstream default true; enabled in candidate by request |
| seekBarLike | Absent | Upstream default -1 (follow global design); candidate follows Reels |
| seekBarRing | Absent | Upstream default -1; no candidate ring hook |

The original explicit numeric values were resolved through InstaEclipse's own catalog, not cast to HushGram's existing shape enum. The 36 named built-in designs have source IDs 1–19, 21–29 and 38–45. ID 20 is Your picture, a custom-image facility not ported. IDs 30–37 were explicitly removed upstream and are not offered. ID 0 is an off/native option. HushGram's original backup contains 827 entries; the derived backup preserves all 827 entries individually and adds six settings that genuinely exist in modified Settings.java. The experimental backup's ten extra InstaEclipse-style keys were not blindly imported. The derived backup is source-schema checked, but not imported into a built app.

## Feature status

| Feature | Source candidate status |
|---|---|
| Feed / Reels Cat with paw prints | Original renderer plus existing runtime hook adapter implemented |
| 36 selectable built-in seek-bar styles | Original ID catalog and source renderer wired |
| Match Reel Colours | Source integration; GPU tint; native/Canvas fallback may not colour-match |
| Story progress effects, default Reaper | Original renderer wired to existing shape draw hook; needs target tests |
| Double-tap character like, default Cat | Original renderer wired to existing heart hooks; needs target tests |
| Sync Characters | Implemented for Feed/Reels/Story; like follows global Reels |
| Typing indicator | Built-in art copied, no target hook |
| Voice message, default Ninja | Source audit only; no port |
| Pull to refresh | Source audit only; no port |
| Story loading character | No distinct compatible hook confirmed; no port |
| Animated story rings | Source audit and asset preservation only; no port |
| Chat background / live wallpaper shader store | Source audit and asset preservation only; no port |
| Your picture, downloaded cosmetics and complete Characters studio | Not implemented |
| All original HushGram features | Source retained; not regression-tested |

## Build and validation

**Performed:** ZIP integrity check on original MPP; confirmed classes.dex, extensions/instagram.mpe, and extensions/shared.mpe have DEX magic. The manifest identifies v0.0.25 and Morphe Patcher 2.9.0. The original patch catalog targets 458.0.0.58.163 / 386421780. All eight supplied file hashes remained unchanged after work. Gradle 9.9.4 distribution SHA-256 equals the source wrapper's pin. The host has OpenJDK 21 runtime; the compiler module was usable, but no javac executable, Android SDK, android.jar or sdkmanager was found. Both online and offline Gradle build invocations stopped during settings-plugin resolution, before Android compilation.

Exact blocking coordinate: software.morphe.patches:software.morphe.patches.gradle.plugin:2.3.0, plugin id software.morphe.patches. The source expects repositories including MorpheApp GitHub Packages, potentially requiring a GitHub read:packages token. SDK installation is an additional unresolved dependency. No valid user token was supplied or needed for source auditing. The included workflow uses a MORPHE_PACKAGES_TOKEN secret if configured, otherwise the repository token.

**Passed host-only checks:** Java 11 parsing of 32 added/changed Java files. All seven pure shader source classes compiled using Java 11 source/target syntax from the compiler module, with a constant-only test stand-in for the unrelated Android renderer. Compared 74 generated source strings (36 seek programs, 36 heart programs, story tube and typing dots) against original Java 17 shader builds: exact SHA-256 equivalence. This tests shader *text* preservation, not Android AGSL compilation, renderer type resolution or GPU performance. The Gradle blocker means none of the Android extension or Morphe patch classes in this edition has been fully compiled. No new DEX or MPP has been made, no APK patched, and no Instagram device test has run.

## Build instructions and next steps

1. Extract source ZIP into a new GitHub repository (do not upload the personal backup or original APK). Keep the Gradle wrapper intact. Configure a private Actions secret named MORPHE_PACKAGES_TOKEN with read:packages access if the repository token cannot read Morphe packages.
2. Run Actions → Build HushGram Cosmetics V1 (source candidate) → Run workflow. The workflow installs Java 21 and SDK platforms 35/37, invokes the source's pinned Gradle wrapper and Morphe plugin, generates the patch list before building, then uses the existing buildAndroid and releaseSbom tasks. It rejects a byte-identical copy of the supplied original MPP and checks ZIP CRC, DEX magic, and cosmetic descriptors before publishing the candidate artifact, its hashes and generated SBOM. It runs extension tests separately afterward.
3. The workflow is prepared but **not executed**. Dependency access, required platform/AGP availability, compiler/lint errors and test failures must still be dealt with based on the actual runner logs. The original base patcher pin 2.9.0 and version 0.0.25 are deliberately preserved for Morphe compatibility. Edition metadata is separate; don't publish the inherited upstream release index as this edition's release index.
4. Once there is a real bundle, validate that the needed Feed seek bar, Reels seek bar and Change like animation patches and the existing story progress site apply to the exact target APK. Run test fixtures against the exact APK (not supplied here). Import the backup only to the new build. On Android 14, test normal/disabled/paused settings, seeking, scrolling, navigation/visibility transitions, story segmentation, dark/light mode, like overlap, player reuse, low-memory operation, background/foreground, GPU rejection and a lengthy session. Verify the original settings and appearance before using the edition as a daily build.
5. Continue the missing sites in the original source: map RefreshCharacterHook, TypingDotsHook, VoiceWaveHook, StoryRingHook, ChatBackdropHook and the catalog/store dependency chain to verified Morphe targets. No new injection points should be guessed from obfuscated names. The current source candidate intentionally does not ship settings for nonexistent hooks.

**Integrity:** Input hashes, shader validation logs, build failure logs, edition metadata, actual changed-file manifest and catalog inventory are embedded in docs/cosmetics-port. Output SHA-256 hashes are separate. A final MPP checksum and CycloneDX file can only be generated by a successful build; the supplied original cdx.json is not presented as this edition's SBOM.
