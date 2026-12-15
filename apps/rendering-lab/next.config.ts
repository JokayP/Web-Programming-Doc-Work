import type { NextConfig } from "next";

/**
 * A single `next.config` cannot mix `output: "export"` with SSR and ISR, so the
 * lab selects one of two build modes through `RENDERING_MODE`:
 *
 * - `server` (default): `next start` with SSR, ISR and the App Router runtime.
 * - `export`: fully static build, served by Nginx on port 3101.
 */
const renderingMode = process.env.RENDERING_MODE === "export" ? "export" : "server";

/**
 * `/ssr/headers` exists in both builds but cannot be one file: route segment
 * config must be a literal, so `force-dynamic` (server) and `force-static`
 * (export) cannot share a module. Each mode therefore sees only its own file:
 *
 * - server → `page.ssr.tsx`   (force-dynamic, reads `headers()`)
 * - export → `page.export.tsx` (force-static, documents the limitation)
 *
 * Every other route keeps the usual `page.tsx`.
 */
const modeSpecificPageExtension =
  renderingMode === "export" ? "export.tsx" : "ssr.tsx";

const nextConfig: NextConfig = {
  output: renderingMode === "export" ? "export" : "standalone",
  images: { unoptimized: true },
  trailingSlash: renderingMode === "export",
  pageExtensions: ["tsx", modeSpecificPageExtension],
  env: { RENDERING_MODE: renderingMode },
};

export default nextConfig;
