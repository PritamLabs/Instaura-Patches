#!/usr/bin/env python3
"""Verify local catalog asset identity, generated Java shader literals and settings wiring.
Does not compile AGSL or prove Android hook compatibility.
"""
import hashlib
import json
import re
import zipfile
from pathlib import Path
root = Path(__file__).resolve().parents[1]
cat = root / "cosmetics-upstream"
ext = root / "extensions/instagram/src/main/java/app/hushgram/extension/instagram"
manifest = json.loads((cat / "runtime-shader-manifest.json").read_text())
source = (ext / "cosmetics/EmbeddedPackShaders.java").read_text()
actual = {int(key): json.loads(literal) for key, literal in
          re.findall(r"^\s*case (\d+): return (.*);$", source, re.M)}
assert len(manifest) == len(actual) == 98
assert len({m["key"] for m in manifest}) == len(manifest)
packs = set()
walls = set()
for m in manifest:
    directory = cat / "items" / m["pack"]
    if m["key"] < 1000:
        with zipfile.ZipFile(directory / "main.zip") as z:
            assert z.testzip() is None
            original = z.read(m["file"])
        packs.add(m["pack"])
    else:
        original = (directory / m["file"]).read_bytes()
        walls.add(m["pack"])
    assert hashlib.sha256(original).hexdigest() == m["sha256"]
    assert actual[m["key"]].encode("utf-8") == original
assert len(packs) == 25 and len(walls) == 23
settings = (ext / "settings/Settings.java").read_text()
keys = re.findall(r'new (?:EnumSetting<>|CharacterSetting|BooleanSetting)\("(hushgram_cosmetic_[^"]+)"', settings)
assert len(keys) == len(set(keys)) == 17, keys
assert len(re.findall(r'new CharacterSetting\("hushgram_cosmetic_', settings)) == 9
for key in keys:
    assert key in settings
status = (ext / "settings/SettingsStatus.java").read_text()
patch = (root / "patches/src/main/kotlin/app/morphe/patches/instagram/feed/seekbar/AdditionalCosmeticSites.kt").read_text()
for name, renderer in [("cosmeticVoice", "VoiceCharacters"), ("cosmeticRefresh", "RefreshCharacters"), ("cosmeticTyping", "TypingCharacters")]:
    assert f"boolean {name}()" in status and f'enableStatus("{name}")' in patch
    assert renderer + ";->" in patch
    assert (ext / "cosmetics" / (renderer + ".java")).is_file()
print("PASS: 25 character packs, 23 live wallpapers, 98 exact shader bytes; 17 unique cosmetic settings and optional hook declarations.")
