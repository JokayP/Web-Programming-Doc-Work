
import react from "@vitejs/plugin-react";
import tailwindcss from "@tailwindcss/vite";
import { loadEnv } from "vite";
import { mockProfilePlugin } from "./src/features/auth/mockProfilePlugin";
import { defineConfig } from "vitest/config";

export default defineConfig(({ command, mode }) => {
  const env = loadEnv(mode, process.cwd(), "VITE_");
  if (command === "build" && (
    env.VITE_AUTH_MODE === "mock" ||
    (env.VITE_AUTH_MODE === "oidc" && (!env.VITE_OIDC_AUTHORITY || !env.VITE_OIDC_CLIENT_ID))
  )) throw new Error("Production authentication requires an OIDC authority and client ID.");
  return {
  base: "./",

  plugins: [
    react(),
    tailwindcss(),
    ...(env.VITE_AUTH_MODE === "mock" ? [mockProfilePlugin()] : []),
  ],

  server: {
    port: 5173,
    strictPort: true,

    proxy: {
      "/ws/attempts": {
        target: "ws://127.0.0.1:8081",
        ws: true,
      },
      "/api/v1": {
        target: "http://127.0.0.1:8081",
        changeOrigin: true,
      },
    },
  },

  test: {
    environment: "jsdom",

    environmentOptions: {
      jsdom: {
        url: "http://localhost:5173/",
      },
    },

    setupFiles: [
      "./src/test/setup.ts",
    ],
  },
  };
});
