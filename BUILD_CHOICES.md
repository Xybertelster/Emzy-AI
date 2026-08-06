Build choices confirmed by Copilot:

- Signing: sign: generate (keystore will be created and used to sign the APK; keystore file will be delivered with final artifacts)
- Hosting: host: self (server scaffold provided as Docker; app includes Local-Run experimental mode and Host button to switch when you pay for hosting)
- Forwarding: forward: yes, anonymize: yes (as requested)
- Forward media: forward_media: yes (anonymized)
- Local runtime: local-run: yes (experimental JS runtime for command handlers)
- Qroq API key: qroq: paste later (app exposes secure field in settings for you to paste the key locally)
- Activation codes: generate codes (10 embedded codes)

Start time: 2026-08-06T15:45:00Z
Branch: feature/ide-builder

Notes:
I will continue building and finalizing the APK and server scaffold now using these defaults. I will push incremental commits and produce a signed APK and keystore at the end of the run.
