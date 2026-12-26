# Instaura 💜

**Scroll Less. Live More.**

[![Development](https://img.shields.io/badge/1.0.2-source%20candidate-E5B5FF?labelColor=100D19)](docs/cosmetics-port/V1.0.2.md)
[![Pre-release](https://img.shields.io/badge/1.0.1-pre--release-E5B5FF?labelColor=100D19)](https://github.com/PritamLabs/Instaura-Patches/releases/tag/v1.0.1-rc.1)
![License](https://img.shields.io/badge/license-GPL--3.0-E5B5FF?labelColor=100D19)
![Instagram](https://img.shields.io/badge/Instagram-460.0.0.45.74-E5B5FF?labelColor=100D19)

Instaura is an independent, focus-first fork of [HushGram](https://github.com/SysAdminDoc/HushGram), a Morphe patch collection for Instagram on Android. Maintained by **Pritam Shil (PritamLabs)**.

Our goal is to reduce unnecessary distractions while preserving useful connections, customization and user choice.

[![Telegram](https://img.shields.io/badge/Telegram-Instaura-E5B5FF?style=flat-square&logo=telegram&logoColor=white)](https://t.me/insta_aura)

Join our [official Telegram channel](https://t.me/insta_aura) for Instaura updates and announcements.

## Instaura 1.0.2 · Security & Stability

The [1.0.2 source candidate](docs/cosmetics-port/V1.0.2.md) protects new diagnostic records and cancels covered taps when an enabled like or follow confirmation cannot open. Android build and device checks are pending. The download and Morphe feed below still install 1.0.1.

## Get Instaura 1.0.1 (published pre-release)

**[Download the MPP](https://github.com/PritamLabs/Instaura-Patches/releases/download/v1.0.1-rc.1/Instaura-Patches-V1.0.1.mpp)** · [Release notes](https://github.com/PritamLabs/Instaura-Patches/releases/tag/v1.0.1-rc.1) · [Checksums](https://github.com/PritamLabs/Instaura-Patches/releases/download/v1.0.1-rc.1/Instaura-V1.0.1-SHA256SUMS.txt) · [Changelog](CHANGELOG.md)

This is a pre-release. Back up your settings before updating.

**[Add Instaura to Morphe](https://morphe.software/add-source?github=PritamLabs%2FInstaura-Patches&name=Instaura)**

1. In Morphe Manager, open **Sources → + → Remote** and paste `github.com/PritamLabs/Instaura-Patches` if the link above doesn't open the app. The main feed carries this candidate. Leave **Pre-release patches** off. Select only one Instaura source for Instagram and deselect HushGram and earlier Cosmetics sources.
2. Choose an unmodified [Instagram 460 bundle](https://www.apkmirror.com/apk/instagram/instagram-instagram/instagram-460-0-0-45-74-release/). For ARM64, look for **386614099** and 320–640 dpi. Avoid patching a previously patched APK.
3. Keep **Instaura settings** and **Instaura launch screen** selected. Patch the app and open it once. Check the next cold launch.

**If the source shows Unnamed or 0 patches**, tap its red warning and replace the URL with the [main feed](https://raw.githubusercontent.com/PritamLabs/Instaura-Patches/refs/heads/main/patches-bundle.json). Tap **Update**. For this build, expect **1.0.1** and **217 patches**. If the download still fails, disable that source and import the downloaded MPP through **Sources → + → Local**. Keep the MPP download link out of the Remote field.

For the code behind this build, download [Instaura-Patches-V1.0.1-source.zip](https://github.com/PritamLabs/Instaura-Patches/releases/download/v1.0.1-rc.1/Instaura-Patches-V1.0.1-source.zip). GitHub generated the automatic tag archives before the source sync. See the [validation report](https://github.com/PritamLabs/Instaura-Patches/releases/download/v1.0.1-rc.1/Instaura-V1.0.1-Validation.md) and [build evidence](https://github.com/PritamLabs/Instaura-Patches/releases/download/v1.0.1-rc.1/Instaura-Patches-V1.0.1-build-evidence.zip) for test coverage.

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

The V1 source contains 98 embedded shader programs. Effects depend on Android hardware and available hooks. See [validation notes](docs/cosmetics-port/V1.0.1.md) for limits and remaining tests.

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

The published **Instaura V1.0.1** is a locally compiled development candidate. The bundle and 217 patch declarations passed host checks. Exact APK patching, recording and playback effects, device performance and hardware shader rendering still need testing.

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
