"""Check DEX integrity and defined classes, not just references. No APK required."""
import hashlib
import struct
import sys
import zipfile
import zlib


def classes(data):
    def uint(offset):
        return struct.unpack_from("<I", data, offset)[0]

    def string(offset):
        while data[offset] & 128:
            offset += 1
        return data[offset + 1:data.index(0, offset + 1)]

    if data[:4] != b"dex\n" or uint(32) != len(data):
        raise ValueError("Invalid DEX magic or length")
    if uint(8) != zlib.adler32(data[12:]) or data[12:32] != hashlib.sha1(data[32:]).digest():
        raise ValueError("Inconsistent DEX header")
    for i in range(uint(96)):
        definition = uint(100) + 32 * i
        type_index = uint(definition)
        string_index = uint(uint(68) + 4 * type_index)
        if uint(definition + 24):
            yield string(uint(uint(60) + 4 * string_index))


def has_grouped_rule(data):
    fields = b"(phone_number|mobile_number|verification_code|otp|backup_code|recovery_code|two_factor_code|login_code)"
    digits = rb"(?=[+(0-9])[+()0-9. \t-]*[0-9)](?![a-z0-9])"
    return any(fields in part and part.endswith(digits) for part in data.split(b"\0"))

required = {
    "classes.dex": ("AdditionalCosmeticSitesKt",),
    "extensions/instagram.mpe": ("feed/LikeConfirm", "profile/FollowConfirm", "feed/ConfirmDialog",
                                 "cosmetics/CharacterSceneGpu$Program", "cosmetics/CosmeticMotion", "cosmetics/VoiceCharacters", "cosmetics/CharacterStyle"),
    "extensions/shared.mpe": ("shared/Utils$ProcessGate", "settings/HushgramPause", "diagnostics/DiagnosticEvent", "diagnostics/DiagnosticRedactor", "settings/preference/LogBufferManager"),
}
with zipfile.ZipFile(sys.argv[1]) as archive:
    for entry, names in required.items():
        data = archive.read(entry)
        defined = set(classes(data))
        for name in names:
            if not any(c.endswith(("/" + name + ";").encode()) for c in defined):
                raise ValueError(f"{entry} missing definition for {name}")
        if entry.endswith("shared.mpe") and not has_grouped_rule(data):
            raise ValueError("Missing grouped number protection in shared extension")
        print(entry, hashlib.sha256(data).hexdigest())
