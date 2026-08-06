# EMZY Server Scaffold (updated for Qroq adapter)

This is a minimal Node.js scaffold that accepts code bundles from the Android control center and provides placeholder endpoints for bot management and tasks. It now includes a Qroq adapter placeholder for EMZY AI calls.

Included endpoints (scaffold):
- GET /api/health
- GET /api/bots
- POST /api/bots
- POST /api/bots/:id/start
- POST /api/bots/:id/stop
- POST /api/bots/:id/deploy
- POST /api/bundles (upload bundle)
- POST /api/tasks/download
- POST /api/tasks/gitclone
- GET /api/tasks/:id
- GET /api/logs/:id
- POST /api/qroq/chat (simulated Qroq AI adapter)

How to run (locally):

1. Install dependencies
   npm install

2. Start server
   npm start

3. Configure the Android app to use the server's URL as the endpoint and provide the Qroq API key in the app settings (the server expects x-qroq-key header or QROQ_API_KEY env var).

Notes:
- This scaffold is intentionally simple so you can iterate quickly. Implement production-grade authentication, rate-limiting, queueing (e.g. Bull/Redis), and worker isolation before running production workloads.
- Media download and WhatsApp bot runtime are not implemented here — those need worker processes that call bailey/whatsapp libraries and ffmpeg/yt-dlp binaries.
