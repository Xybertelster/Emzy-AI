# Broadcast & Channel Integration

Updates in this commit:

- Android: BroadcastActivity added (Compose a broadcast message, select bots or all, uses the channel link from settings). The MainActivity now includes an editable channel link field (default set to https://whatsapp.com/channel/0029Vb7oP6vFCCoSftPqPG1n) and a Broadcast button that opens the broadcast composer.

- Server: /api/broadcast endpoint added. This accepts { message, bots, channel } and simulates dispatch by appending to per-bot logs under storage/logs/. Use this endpoint to test broadcasts before wiring a real WhatsApp worker.

- The app persists the channel link in SharedPreferences so you can change it in the app settings at any time; deployed bundles and broadcast messages include this channel link in their payload.

Notes:
- Broadcasting to real WhatsApp channels/groups requires a host runtime with a WhatsApp client (baileys/websocket) and appropriate account/session credentials. This scaffold only simulates that behavior via logs and queued tasks. Deploy the server scaffold to a host and implement a worker that reads logs/storage and then performs message sends via your WhatsApp library.

