# SkillCheck Desktop (Tauri 2)

Windows desktop shell for SkillCheck, built with Tauri 2 and the system WebView2 runtime. The native window is implemented and verified. The shared React client from `apps/web` is **not integrated yet**; a clearly labeled static placeholder is used to prove the native toolchain.

## Status

| Item | State |
| --- | --- |
| Tauri 2 shell, window and build | Working and verified on Windows 11 x64 |
| Product name / identifier | `SkillCheck` / `edu.uce.skillcheck` |
| Window | Native, 1200 x 800 logical client size, resizable, centered |
| Frontend | Development placeholder in `ui/` (not a second React app) |
| Shared React integration | **Pending** — `apps/web` is still a documentation placeholder |
| API / gateway connectivity | Not tested; no backend was running in this phase |
| Code signing | Not configured (unsigned development build) |

## Verified environment

- Windows 11 Pro 10.0.26100, x64
- Rust 1.100.1, Cargo 1.100.1, `stable-x86_64-pc-windows-msvc`
- MSVC 14.51.36231 (Visual Studio Build Tools 18.11) and Windows SDK 10.0.26100.0
- WebView2 Runtime 158.0.4370.45
- Node.js 24.22.0 and pnpm 12.25.1
- Tauri CLI 2.13.0 (pinned in `package.json`) and Tauri crate 2.13.0

Docker and the Spring Boot services are out of scope for this module and were not required for the build.

## Layout

```text
apps/desktop/
  app-icon.png              # source icon for `pnpm exec tauri icon`
  ui/                       # temporary static placeholder (replaced by apps/web/dist)
  src-tauri/
    Cargo.toml              # Rust crate; Cargo.lock is committed
    build.rs
    tauri.conf.json         # product, window, CSP and bundle configuration
    capabilities/default.json
    icons/
    src/main.rs
    src/lib.rs
```

`src-tauri/target/` and generated `src-tauri/gen/schemas/` are ignored by Git.

## Commands

Run from `apps/desktop`, or replace with `pnpm --filter @skillcheck/desktop <script>` from the repository root.

```powershell
pnpm install        # from the repository root; resolves the workspace and updates pnpm-lock.yaml
pnpm dev            # compile in dev mode and launch the native window
pnpm check          # cargo check for the Tauri crate
pnpm build          # release executable plus MSI and NSIS installers
pnpm build:exe      # release executable only (no installers)
```

If Cargo is not on `PATH`, add it for the session first:

```powershell
$env:PATH = "$env:USERPROFILE\.cargo\bin;$env:PATH"
```

### Build outputs

- Executable: `src-tauri/target/release/skillcheck-desktop.exe`
- MSI: `src-tauri/target/release/bundle/msi/SkillCheck_0.1.0_x64_en-US.msi`
- NSIS: `src-tauri/target/release/bundle/nsis/SkillCheck_0.1.0_x64-setup.exe`

## Configuration

- **Product name:** `SkillCheck`
- **Identifier:** `edu.uce.skillcheck`
- **Window:** label `main`, title `SkillCheck`, 1200 x 800 logical size, minimum 800 x 600, resizable and centered.
- **Capabilities:** `capabilities/default.json` grants only `core:default` to the `main` window. No plugins are installed.
- **CSP:** `default-src 'self'`; scripts and fonts restricted to `'self'`; styles allow `'unsafe-inline'` for React inline styles; images allow `self`, Tauri asset protocol and `data:`; connections allow `self`, Tauri IPC and `http://127.0.0.1:8081`; objects, base URI changes and framing are blocked.

The CSP deliberately allows the local gateway at `http://127.0.0.1:8081`. Do not widen it to wildcard origins for shared builds.

## Shared React integration contract

`apps/web` currently contains only its README. When the frontend owner publishes a Vite React build:

1. Build the shared client with the gateway URL for native use:

   ```powershell
   $env:VITE_API_BASE_URL = "http://127.0.0.1:8081"
   pnpm --dir ../web build
   ```

   `VITE_API_BASE_URL` is consumed by the React build, not by Tauri. `apps/desktop/.env.example` records the expected local value.

2. Point Tauri at the shared output in `src-tauri/tauri.conf.json`:

   ```json
   "build": {
     "frontendDist": "../../web/dist"
   }
   ```

3. For frontend hot reload during joint work, add the web dev server instead of static assets:

   ```json
   "build": {
     "devUrl": "http://localhost:5173",
     "beforeDevCommand": "pnpm --dir ../web dev"
   }
   ```

4. Verify the packaged window loads the shared React UI, then remove `ui/` and this placeholder notice. Do not modify `apps/web` from this module.

The desktop module must not duplicate the React application; the placeholder exists only until step 4 is complete.

## Verification performed

Tested on 2026-12-02 from `apps/desktop`:

| Check | Command | Observed result |
| --- | --- | --- |
| Rust compile | `pnpm check` | `cargo check` exit 0 |
| Dev launch | `pnpm dev` | Native window opened with title `SkillCheck`; client area 1200 x 800; process stopped manually after verification |
| Release build | `pnpm build` | Exit 0; executable, MSI and NSIS generated |
| Release launch | `skillcheck-desktop.exe` | Native window opened with title `SkillCheck`; placeholder UI rendered; process stopped manually |
| Installer execution | — | Not tested in this phase |

The dev process exit code after the manual stop is not a failure; the window and build completed before termination.

## Limitations

- The shared React frontend is not integrated, so no real SkillCheck screen or API call is demonstrated.
- `apps/web` must be built and tested by its owner before desktop acceptance.
- The local gateway/backend was not running; connectivity to `http://127.0.0.1:8081` is untested.
- No code signing, auto-update, installer execution or uninstall verification was performed.
- Only Windows x64 was built; Tauri mobile/desktop targets for other platforms are out of scope here.

## Shared React build

Run `pnpm --filter @skillcheck/desktop build:exe` from the workspace. When `apps/web/package.json` is present, the wrapper builds and packages `apps/web/dist` with the API origin configured through `VITE_API_BASE_URL`. Set `SKILLCHECK_ENV=QA` or `PROD` and provide the approved HTTPS origin for those environments. DEV defaults to `http://127.0.0.1:8081`. The fallback placeholder is DEV-only and is not shared UI evidence.
