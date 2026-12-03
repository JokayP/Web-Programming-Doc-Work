# SkillCheck web client

The shared React and TypeScript app is pending integration into `develop`. Its Vite build will produce `apps/web/dist` for the web image, the Capacitor wrapper and Tauri.

The demo launcher checks for both `apps/web/package.json` and `apps/web/Dockerfile`. When present, it builds web and uses `http://127.0.0.1:8080`. The Nginx web service proxies relative `/api/v1/**` paths to Gateway. Native builds use an approved `VITE_API_BASE_URL`. Until the shared build lands, the launcher reports backend-only mode.
