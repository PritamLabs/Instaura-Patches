# Instaura 💜

**Scroll Less. Live More.**

[![Development](https://img.shields.io/badge/1.0.6-source%20candidate-E5B5FF?labelColor=100D19)](docs/cosmetics-port/V1.0.6.md)
[![Pre-release](https://img.shields.io/badge/1.0.2-pre--release-E5B5FF?labelColor=100D19)](https://github.com/PritamLabs/Instaura-Patches/releases/tag/v1.0.2-rc.1)
![License](https://img.shields.io/badge/license-GPL--3.0-E5B5FF?labelColor=100D19)
![Instagram](https://img.shields.io/badge/Instagram-460.0.0.45.74-E5B5FF?labelColor=100D19)

Instaura is an independent, focus-first fork of [HushGram](https://github.com/SysAdminDoc/HushGram), a Morphe patch collection for Instagram on Android. Maintained by **Pritam Shil (PritamLabs)**.

Our goal is to reduce unnecessary distractions while preserving useful connections, customization and user choice.

[![Telegram](https://img.shields.io/badge/Telegram-Instaura-E5B5FF?style=flat-square&logo=telegram&logoColor=white)](https://t.me/insta_aura)

Join our [official Telegram channel](https://t.me/insta_aura) for Instaura updates and announcements.

## Instaura 1.0.6 · Shield candidate

[Shield](docs/cosmetics-port/V1.0.6.md) protects confirmed chat calls against stale and duplicate answers, respects backup exclusions and keeps ambiguous links on their original redirect path. The existing **Messages → Ask before a call** preference controls call confirmation. Shield cannot prevent account restrictions.

### Performance work from 1.0.5

This development build reduces repeated work in animated previews, voice waveforms and diagnostics. No performance settings are needed. [Host benchmarks and remaining device tests](docs/cosmetics-port/V1.0.5.md) cover the limits of the evidence.

## Get Instaura 1.0.2 (published pre-release)

[Release notes and files](https://github.com/PritamLabs/Instaura-Patches/releases/tag/v1.0.2-rc.1)

1. In Morphe Manager, open **Sources → + → Remote** and paste `https://raw.githubusercontent.com/PritamLabs/Instaura-Patches/morphe-feed/patches-bundle.json`. Use only one Instaura source for Instagram. Deselect HushGram and other Cosmetics sources.
2. Choose an unmodified [Instagram 460 bundle](https://www.apkmirror.com/apk/instagram/instagram-instagram/instagram-460-0-0-45-74-release/). For ARM64, look for **386614099** and 320–640 dpi. Avoid patching a previously patched APK.
3. Keep **Instaura settings** and **Instaura launch screen** selected. Patch the app and open it once. Check the next cold launch.

If the download fails, disable the remote source and import the release MPP through **Sources → + → Local**. Keep the MPP download link out of the Remote field.

## Cosmetics

Inspired by InstaEclipse, Cosmetics is a key focus of Instaura's development.

**25 character packs · 23 live wallpapers · 17 customization settings**

| Area | Customization |
| --- | --- |
| Playback | Feed seek bar, Reels seek bar, matching Reel colors |
| Stories | Story progress, story appearance, animated rings, ring speed |
| Messages | Chat character scenes, live wallpapers, voice recording waveform, typing characters, typing appearance |
| Interactions | Pull-to-refresh animation, double-tap like effects, use Reels character for likes, likes follow character selection |
| Personalization | Sync characters across supported surfaces |

The V1 source contains 98 embedded shader programs. Effects depend on Android hardware and available hooks. See [validation notes](docs/cosmetics-port/V1.0.5.md) for limits and remaining tests.

Full credit to InstaEclipse and its [contributors](#contributors).

## Launch screen hotfix

The lavender camera appears only at startup. Android 13+ applies the theme after the first run. Leave the launcher on Instagram for its original icon. In **Instaura settings → Layout**, enable **Instaura launch screen** and leave **Launch screen in the accent color** off for the midnight background. Existing saved switches and custom names are respected.

## Compatibility

| Item | Value |
| --- | --- |
| Recommended target | Instagram 460.0.0.45.74 |
| ARM64 version code | 386614099 |
| Architecture | arm64-v8a |
| Android | 9+ for the recommended bundle, 13+ for the launch theme |
| Patcher | Morphe Patcher 2.9.1 |

## Development status

The published **Instaura V1.0.2** is a pre-release. Keep it available for rollback when testing a local build.

When moving from Cosmetics 1.3.0, import manually if Manager considers the new fork version older.

The [previous V1 release](https://github.com/PritamLabs/Instaura-Patches/releases/tag/v1.0.0-rc.1) remains available. The [upstream reference](UPSTREAM.md) documents HushGram separately.

## Development

See [Contributing](CONTRIBUTING.md) for local checks and the [manual build workflow](.github/workflows/cosmetics-build.yml). The published hotfix was built locally.

## Credits and license

Instaura is derived from HushGram by SysAdminDoc and its contributors. Original copyright, attribution, provenance and [GPL-3.0 license](LICENSE) and [NOTICE](NOTICE) remain intact. This is an unofficial project, not affiliated with Meta, Instagram or Morphe. Modified clients may violate Instagram's terms and carry account risks.

---

## Contributors

- [@PritamLabs](https://github.com/PritamLabs) — Instaura maintainer
- [@SysAdminDoc](https://github.com/SysAdminDoc) — HushGram creator
- [ReSo7200](https://git.eclipsemods.com/ReSo7200) — InstaEclipse creator and Cosmetics project inspiration

Special thanks to all upstream contributors and the Morphe and ReVanced communities.

[HushGram contributors](https://github.com/SysAdminDoc/HushGram/graphs/contributors) · [InstaEclipse credits](https://github.com/Ndrag3476/InstaEclipse/blob/b1fcafa677c0a873208adc52b00eb062e95da410/README.md#contributors) · [InstaEclipse license](https://github.com/Ndrag3476/InstaEclipse/blob/b1fcafa677c0a873208adc52b00eb062e95da410/LICENSE)
