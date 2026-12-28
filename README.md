<img src="patches-bundle.png" width="72" alt="Instaura camera" />

# Instaura

**Scroll Less. Live More.**

[![Stable](https://img.shields.io/badge/1.0.8-stable-E5B5FF?labelColor=100D19)](https://github.com/PritamLabs/Instaura-Patches/releases/tag/v1.0.8)
![License](https://img.shields.io/badge/license-GPL--3.0-E5B5FF?labelColor=100D19)
![Instagram](https://img.shields.io/badge/Instagram-460.0.0.45.74-E5B5FF?labelColor=100D19)

Instaura is an independent, focus-first fork of [HushGram](https://github.com/SysAdminDoc/HushGram), a Morphe patch collection for Instagram on Android. Maintained by **Pritam Shil (PritamLabs)**.

Our goal is to reduce unnecessary distractions while preserving useful connections, customization and user choice.

[![Telegram](https://img.shields.io/badge/Telegram-Instaura-E5B5FF?style=flat-square&logo=telegram&logoColor=white)](https://t.me/insta_aura)

Join our [official Telegram channel](https://t.me/insta_aura) for Instaura updates and announcements.

## Instaura 1.0.8 · Stable

Keep every navigation tab full size and set an independent hide delay on Reels. Pause character effects without losing saved choices.

**[Download the MPP](https://github.com/PritamLabs/Instaura-Patches/releases/download/v1.0.8/Instaura-Patches-V1.0.8.mpp)** · [Release notes](https://github.com/PritamLabs/Instaura-Patches/releases/tag/v1.0.8) · [SHA-256](https://github.com/PritamLabs/Instaura-Patches/releases/download/v1.0.8/Instaura-Patches-V1.0.8.mpp.sha256) · [Changelog](https://github.com/PritamLabs/Instaura-Patches/blob/main/CHANGELOG.md)

[What's changed since 1.0.0](CHANGELOG.md) · [Development milestones and upstream history](CHANGELOG-ARCHIVE.md)

Back up settings and keep your working mount. Repatch the original Instagram package, then mount and restart.

**Morphe stable source**

`https://raw.githubusercontent.com/PritamLabs/Instaura-Patches/main/patches-bundle.json?icon=1`

> **Still seeing the green avatar?** Edit the existing source with the URL above and reopen Sources. The icon parameter gives the lavender camera a fresh cache address. Keep just one source. This only changes the Morphe listing.

1. Open **Sources → Instaura → Update**. If you still see an older version, edit the existing source to use the URL above. For a new installation use **Sources → + → Remote**. Select only one Instaura source and deselect HushGram and earlier Cosmetics sources.
2. Choose an unmodified [Instagram 460 bundle](https://www.apkmirror.com/apk/instagram/instagram-instagram/instagram-460-0-0-45-74-release/). For ARM64, look for **386614099** and 320–640 dpi. Avoid patching a previously patched APK.
3. Keep **Instaura settings** and **Instaura launch screen** selected. Patch the app and open it once. Check the next cold launch.

**Expected source** — Instaura 1.0.8 with 217 patches. If the download fails, disable that source and import the downloaded MPP through **Sources → + → Local**. Updating the source alone does not change the installed app.

[Tagged source](https://github.com/PritamLabs/Instaura-Patches/tree/v1.0.8) · [Validation and rollback](https://github.com/PritamLabs/Instaura-Patches/blob/v1.0.8/docs/cosmetics-port/V1.0.8.md) · [Previous 1.0.7 release](https://github.com/PritamLabs/Instaura-Patches/releases/tag/v1.0.7)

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

The V1 source contains 98 embedded shader programs. Effects depend on Android hardware and available hooks. See [validation notes](https://github.com/PritamLabs/Instaura-Patches/blob/v1.0.8/docs/cosmetics-port/V1.0.8.md) for limits and remaining tests.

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

## Release verification

**Instaura 1.0.8** passed 16,646 distinct automated cases across Linux and Windows. The maintainer reported working voice animation. Cross-device performance and all shader paths remain unverified.

SHA-256 · `b841beb9fa9e43f2c09cd820e66c13c46f5415cb7af4bc8749c04e126319b223`

When moving from Cosmetics 1.3.0, import manually if Manager considers the new fork version older.

The [previous V1 release](https://github.com/PritamLabs/Instaura-Patches/releases/tag/v1.0.0-rc.1) remains available. The [upstream reference](UPSTREAM.md) documents HushGram separately.

## Development

See [Contributing](CONTRIBUTING.md) for local checks and the [manual build workflow](.github/workflows/cosmetics-build.yml). The release was compiled locally. See [earlier development notes and upstream history](CHANGELOG-ARCHIVE.md).

## Credits and license

Instaura is derived from HushGram by SysAdminDoc and its contributors. Original copyright, attribution, provenance and [GPL-3.0 license](LICENSE) and [NOTICE](NOTICE) remain intact. This is an unofficial project, not affiliated with Meta, Instagram or Morphe. Modified clients may violate Instagram's terms and carry account risks.

---

## Contributors

- [@PritamLabs](https://github.com/PritamLabs) — Instaura maintainer
- [@SysAdminDoc](https://github.com/SysAdminDoc) — HushGram creator
- [ReSo7200](https://git.eclipsemods.com/ReSo7200) — InstaEclipse creator and Cosmetics project inspiration

Special thanks to all upstream contributors and the Morphe and ReVanced communities.

[HushGram contributors](https://github.com/SysAdminDoc/HushGram/graphs/contributors) · [InstaEclipse credits](https://github.com/Ndrag3476/InstaEclipse/blob/b1fcafa677c0a873208adc52b00eb062e95da410/README.md#contributors) · [InstaEclipse license](https://github.com/Ndrag3476/InstaEclipse/blob/b1fcafa677c0a873208adc52b00eb062e95da410/LICENSE)
