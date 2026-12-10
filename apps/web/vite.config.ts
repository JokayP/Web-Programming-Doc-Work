
import react from "@vitejs/plugin-react";
import tailwindcss from "@tailwindcss/vite";
import { defineConfig } from "vitest/config";

export default defineConfig({
  base: "./",

  plugins: [
    react(),
    tailwindcss(),
  ],

  server: {
    port: 5173,
    strictPort: true,

    proxy: {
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
});
