# Rendering lab (`apps/rendering-lab`)

Independent Next.js application (App Router, TypeScript) used to compare SSR,
SSG, ISR, CSR and Jamstack on the same code base. It has its own mutable demo
API and is **not** part of the SkillCheck product: nothing here ships to web,
Android or Windows.

Related issues: **SK-101** (scaffold, this page), SK-102 (SSR/SSG), SK-103
(ISR/CSR), SK-104 (Jamstack and Pages Router), SK-506 (E2E).

## Why two build modes

A single `next.config` cannot mix `output: "export"` with SSR and ISR. The lab
selects the mode with `RENDERING_MODE`:

| `RENDERING_MODE` | Output | Served by |
| --- | --- | --- |
| `server` (default) | `output: "standalone"` | `next start` on port 3100 |
| `export` | `output: "export"` | Nginx on port 3101 |

## Routes

Published on day 1 even when the routes do not exist yet (SK-102 to SK-104 add
them). `/` is a static index that documents this table and links the generated
SSG pages.

| Route | Strategy | Runs in | Delivered by |
| --- | --- | --- | --- |
| `/ssr/headers` | SSR | Server, per request | SK-102 (done) |
| `/ssg/[slug]` | SSG | Build time | SK-102 (done) |
| `/isr/[id]` | ISR | Server, revalidated | SK-103 |
| `/csr` | CSR | Browser | SK-103 |
| `/legacy/gssp` | SSR (Pages Router) | Server, per request | SK-104 |

## How `/ssr/headers` exists in both builds

Route segment config has to be a literal, so `force-dynamic` (server) and
`force-static` (export) cannot live in the same module. `next.config.ts`
therefore selects the file Next.js sees:

| File | Selected when | Behaviour |
| --- | --- | --- |
| `page.ssr.tsx` | `RENDERING_MODE=server` | `force-dynamic`, reads `headers()`, fetches the demo API per request |
| `page.export.tsx` | `RENDERING_MODE=export` | `force-static`, prerendered once, documents that a static export has no request headers |

`pageExtensions: ["tsx", "ssr.tsx" | "export.tsx"]` keeps both files in the
repository while each build only compiles one of them. Every other route keeps
the usual `page.tsx`.

## SSG content

`src/lib/articles.ts` reads `GET /api/tips` while `next build` runs and turns the
first three titles into slugs. If the demo API is not reachable (CI, a clean
machine) the module falls back to three fixed articles, so:

- the build never depends on a running service;
- `/ssg/[slug]` always has three pages;
- the page states whether the data came from `demo-api` or from `fallback`.

`dynamicParams = false` makes unknown slugs a 404 instead of an on-demand render,
and `revalidate = false` keeps the HTML frozen after the build.

## Run with Compose

```bash
docker compose -f apps/rendering-lab/compose.yaml up --build
```

| Service | URL | Notes |
| --- | --- | --- |
| `app` | http://localhost:3100 | Server build (SSR, ISR) |
| `site` | http://localhost:3101 | Static export served by Nginx |
| `demo-api` | http://localhost:4010 | In-memory tips API |

The Compose context is the repository root, so the pnpm workspace and the
lockfile are available to the image build.

## Run locally

```bash
pnpm install
pnpm --dir apps/rendering-lab run dev          # http://localhost:3100
node apps/rendering-lab/demo-api/server.mjs    # http://localhost:4010
```

Static export:

```bash
RENDERING_MODE=export pnpm --dir apps/rendering-lab run build
# result: apps/rendering-lab/out/
```

On PowerShell: `$env:RENDERING_MODE="export"; pnpm --dir apps/rendering-lab run build`.

## Demo API

| Method | Path | Effect |
| --- | --- | --- |
| `GET` | `/health` | Liveness and tip count |
| `GET` | `/api/tips` | List of tips |
| `POST` | `/api/tips` | Create a tip (`{ "title": "..." }`) |
| `DELETE` | `/api/tips/:id` | Delete a tip |

Data lives in memory: restarting the container resets it. That is intentional,
so a `POST` can be used to prove that SSG does not change, ISR changes after the
revalidation window, and CSR changes immediately.

CORS allows `http://localhost:3100` and `http://localhost:3101` by default;
override with `ALLOWED_ORIGINS` (comma separated).

## Environment variables

| Variable | Default | Used by |
| --- | --- | --- |
| `RENDERING_MODE` | `server` | `next.config.ts` |
| `DEMO_API_URL` | `http://127.0.0.1:4010` | Server-side fetches (SK-102+) |
| `NEXT_PUBLIC_DEMO_API_URL` | `http://127.0.0.1:4010` | Browser fetches in the export |
| `PORT` | `3100` / `4010` | App and demo API |

## Checks

```bash
pnpm --dir apps/rendering-lab run lint
pnpm --dir apps/rendering-lab run typecheck
pnpm --dir apps/rendering-lab run build
```

`rendering-lab.yml` runs lint, typecheck, the server build and the static
export on every change under this folder.

## Verifying the rendering strategies

```bash
# SSR: two User-Agents, two different documents
curl -s -A "curl-alpha" http://127.0.0.1:3100/ssr/headers | grep -o "<td>curl-alpha</td>"
curl -s -A "curl-beta"  http://127.0.0.1:3100/ssr/headers | grep -o "<td>curl-beta</td>"

# SSG: served even with the demo API stopped
for slug in server-rendering-happens-on-every-request \
            static-generation-happens-once-at-build-time \
            incremental-regeneration-happens-in-the-background; do
  curl -s -o /dev/null -w "%{http_code} /ssg/$slug\n" "http://127.0.0.1:3100/ssg/$slug"
done

# SSG: an unknown slug is a 404, not an on-demand render
curl -s -o /dev/null -w "%{http_code}\n" http://127.0.0.1:3100/ssg/does-not-exist
```

The build output prints the symbols used by the lab: `○` static, `●` SSG with
`generateStaticParams`, `ƒ` server-rendered on demand.

## Boundaries

- Not a workspace dependency of `apps/web`; the product does not import it.
- Generated output (`.next/`, `out/`) is ignored, never committed.
- The demo API is not deployed anywhere and holds no personal data.
