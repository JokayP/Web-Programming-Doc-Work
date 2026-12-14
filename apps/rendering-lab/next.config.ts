import type { NextConfig } from "next";

/**
 * A single `next.config` cannot mix `output: "export"` with SSR and ISR, so the
 * lab selects one of two build modes through `RENDERING_MODE`:
 *
 * - `server` (default): `next start` with SSR, ISR and the App Router runtime.
 * - `export`: fully static build, served by Nginx on port 3101.
 */
const renderingMode = process.env.RENDERING_MODE === "export" ? "export" : "server";

const nextConfig: NextConfig = {
  output: renderingMode === "export" ? "export" : "standalone",
  images: { unoptimized: true },
  trailingSlash: renderingMode === "export",
  env: { RENDERING_MODE: renderingMode },
};

export default nextConfig;
