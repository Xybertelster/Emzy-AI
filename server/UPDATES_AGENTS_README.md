Updated: Splash launch, updater, code-loader, agent manager, and server updates/agents endpoints added.

- SplashActivity displays Made by Emzy, channel follow link, and support phone number (+254108936602) on first open and then launches MainActivity.
- UpdaterActivity lets admin check server /api/updates/latest and open APK download links.
- CodeLoaderActivity downloads a code bundle from a URL and loads it into active_bundle.json locally.
- AgentManagerActivity allows sending payloads (links or code) to one of 5 agents (agent-1..agent-5) via /api/agents/:id/train.
- server/index.js patched with simple updates endpoints and agents storage/training simulation.

Please review and run the server to accept uploaded updates.json manifests and to test agent training.
