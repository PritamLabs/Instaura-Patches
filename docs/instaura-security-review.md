# Instaura security review — development candidate

This branch extends the 1.0.1 candidate. The published RC and remote feed still refer to the previous binary. It is not an account enforcement bypass.

## Opt-in confirmation behavior

Enable Ask before a like or Ask before a follow to use the corresponding guard. When a covered tap needs confirmation and the dialog cannot open, the tap is cancelled. Retry on a visible screen. A confirmed tap can replay once. These controls do not intercept all gestures. Paused or unread settings, an unrecognized follow state, unfollow and cancellation retain previous behavior. No new background polling or account requests.

## Data handling

New diagnostic buffer events and Java/NPTH crash writes pass through redaction before retention. Oversize incomplete fields are discarded. Recognized examples include session IDs, LSD, CSRF, OTP, named contact fields and labelled DM text. Error toast deduplication uses sanitized text. Several shader failures now log exception type only. Existing reports on disk are not migrated. Clear diagnostic data when appropriate. Review exports before sharing. Free text, unknown field names and unlabelled content can still identify people. No added encryption or global Instagram log filtering.

## Scope of source review

- Checked shared logger, crash storage, export flows and confirmation hooks. Clipboard helper already sets the sensitive flag. Settings storage includes app-private preferences.
- WebManifest handles Instagram web cookies and disables automatic redirects. Downloader checks redirect destinations. Emoji fonts use HTTPS URLs and byte-count and SHA-256 checks. These observations do not cover every network path, host interceptor or third-party binary.
- Extension manifests inspected do not establish the permissions of the resulting patched APK. Inspect the merged manifest and exported components on the exact ARM64 build.
- Wrapper distribution checksum and Gradle verification metadata exist. Signature verification in Gradle metadata is off. No independent verification of every dependency or review of every native library was performed. Workflow changes require strict checksum verification, avoid persisting checkout credentials, scope the package token to Gradle steps, and require extension tests before bundle artifact upload. Gradle code and its plugins still run with package credentials. Use trusted branches and read-only package access.
- Release SHA-256 is a consistency check. No feed signature has been added.

## Validation before release

1. Run the manual build on the reviewed branch with trusted package access. Review strict dependency failures independently. Check unit tests and mapped hook compatibility.
2. On Instagram 460.0.0.45.74 ARM64 (386614099), check enabled and disabled controls, changing activities, Cancel, Continue, repeated taps, and unfollow. Verify voice, Cosmetics, launcher, splash and navigation.
3. Use synthetic values only. Check buffer, both crash reports, toast, logcat, clipboard and file exports. Measure logging overhead on device.
4. Review the final manifest, network destinations and package contents. Publish only a separately versioned candidate after review and verify the new digest, source and feed. Keep the existing release available for rollback.
