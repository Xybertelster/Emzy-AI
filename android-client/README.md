# Android client - Local Host & Host button

This update adds a small Local HTTP server (NanoHTTPD) and host settings in the Android control-center app.

Features added:
- Local-Run toggle (experimental) to allow limited on-device execution of command handler snippets.
- Start/Stop Local Host button which starts a local HTTP endpoint (port 8085) for admin tasks (deploy, status).
- Use Phone Data toggle (UI only) to indicate the app can use mobile data to forward tasks.
- Forward media toggle (UI only) to enable forwarding of media for anonymized training.
- Activation codes file under assets/activation_codes.json with 10 generated codes.
- Local deployment endpoint: POST /deploy on the local host saves the posted bundle to app storage.

Limitations:
- This is a lightweight local host for testing and gateway use. It does NOT run WhatsApp/baileys or heavy media processing on-device.
- For production bot runtime and media downloads, deploy the server scaffold provided in the repo to a host with Node/ffmpeg/yt-dlp.

