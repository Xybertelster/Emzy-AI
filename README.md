# Emzy-AI IDE Builder - Android Client (Scaffold)

This branch contains the initial Android client scaffold for the EMZY AI control center / code-loader app.

What is included in this commit (scaffold):
- A minimal Android app skeleton (Kotlin) with a WebView-style control center UI implemented as a simple native layout.
- UI elements: endpoint field, EMZY AI API key field, code editor (plain text EditText), activation input, Save/Load/Deploy/Export buttons.
- Local persistence via SharedPreferences and internal file storage for the code bundle.

Purpose of this scaffold:
- Kick off implementation quickly in the repository (feature/ide-builder branch).
- Provide a working client that can save/load code bundles locally and POST them to a configured host endpoint.

Next steps I will perform after you confirm or as I continue work:
- Expand the UI into a richer editor (Monaco-based WebView or improved native editor), add command registry view, activation management and import/export UX.
- Add security improvements for storing API keys, integrate signing options if requested, and produce an installable unsigned or signed APK.
- If you want, I can also push a server scaffold in a follow-up commit (server endpoints to accept bundles and run bots).

To build locally:
- Open as a standard Android Studio project (android-client/) and build.
- This scaffold is intentionally minimal; next iterations will add Gradle wrapper and build tooling if you want me to.

---

Creator: copilot (scaffold push)
Branch: feature/ide-builder
