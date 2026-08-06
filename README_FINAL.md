# Final build README

This repository contains the Android client and server scaffold for the EMZY system. The finalization includes a multi-file editor, snapshot manager, broadcast UI, command registry, server broadcast endpoint, model upload/hot-swap, and training pipeline helpers.

Important files and how to build

Android client
- Path: android-client/
- To build locally (Linux/macOS with JDK and Android SDK installed):
  1. cd android-client
  2. ./gradlew assembleRelease
  3. The release APK will be at app/build/outputs/apk/release/app-release.apk

- Keystore generation (script included): scripts/gen_keystore.sh — run it locally to create my-release-key.jks and keystore_pass.txt
- To sign the APK locally (if you prefer manual sign):
  jarsigner -keystore my-release-key.jks app-release-unsigned.apk emzykey
  zipalign -v 4 app-release-unsigned.apk app-release.apk

- The repo includes scripts to generate command stubs (server/scripts/generate_commands.js) which will write commands to server/seed_commands.json and to android-client/app/src/main/assets/commands_seed.json. Run:
  node server/scripts/generate_commands.js 600

Server scaffold
- Path: server/
- Quick start (self-host):
  1. cd server
  2. npm install
  3. npm start

- Docker: build and run per README in server/ (Dockerfile included). The server expects STORAGE_DIR env var or will use ./server/storage.

Training pipeline
- Prepare anonymized training data from stored messages:
  python3 server/scripts/prepare_training.py --storage ./server/storage --out training.jsonl
- Use your preferred fine-tuning process (local GPU or cloud). The script pseudonymizes phone numbers and emails.

Notes & limitations
- Local-run on phone is experimental and limited: heavy tasks (WhatsApp session runtime, ffmpeg/yt-dlp, and large-model training) should run on a host.
- Do NOT paste your Qroq API key in public chat. Paste it into the app Settings after installing the APK.
- Forwarding is anonymized by default, but you must ensure legal consent to collect/forward messages/media.

