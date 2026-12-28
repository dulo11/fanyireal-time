# TinyASR integration (development only)

Upstream: https://github.com/dkaraush/tinyasr/tree/39021c5372df3d311c9968583c60331e03ab097b
Engine C API version 10. Models: https://huggingface.co/TelegramMessenger/TinyASR.
GPL-3.0-or-later; license included in APK assets. Build scripts and upstream source commit are recorded here.
Before distributing a combined APK, ensure all required corresponding source (including the combined app and build scripts) is available under compatible terms. Do not publish an APK until this has been reviewed.

Run `bash scripts/build-tinyasr.sh` with Rust and Android NDK installed, then the normal Gradle build. CI builds ARM64 and x86_64. Other ABIs retain existing engines; selecting TinyASR without its library reports an error. Model catalog is copied from the pinned upstream demo. Download one pack in the existing offline model manager, choose TinyASR for that pack under ASR settings and choose a matching fixed input language. Audio is processed locally; the existing selected text translator is unchanged and may use network independently. Mixed/automatic language detection is not implemented for TinyASR in this change. Existing engines remain unchanged. The model installer decompresses gzip, copies the existing Silero VAD file, and validates the pack via the native loader before marking installed. Model download addresses follow the upstream HF main branch and are not checksum-pinned; mismatched formats fail native validation. No signed APK or device verification is implied by this source change.

## Batch model download
The offline model center has a one-tap download-all button for the full TinyASR pack catalog. It skips installed models, estimates remaining network traffic, uses the existing resumable installer sequentially, shows installed count and current pack progress, and retains failed caches. Pause stops after the current pack; leaving the model center cancels the activity-owned download and allows retry by reopening it. No download starts automatically. The queue stops after three consecutive failures or insufficient temporary storage. It does not change the selected ASR or load all model weights together.
