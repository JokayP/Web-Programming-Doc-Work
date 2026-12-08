import { defineConfig, devices } from '@playwright/test';
import { fileURLToPath } from 'node:url';
import './fixtures/make-wav.mjs';

const wav = fileURLToPath(new URL('./fixtures/tone.wav', import.meta.url));
export default defineConfig({
  testDir: './specs',
  outputDir: '../test-results',
  reporter: [['list'], ['html', { outputFolder: '../playwright-report', open: 'never' }]],
  grepInvert: process.env.E2E_INCLUDE_PENDING === '1' ? undefined : /@pending-ui/,
  use: {
    channel: 'chromium',
    baseURL: process.env.E2E_BASE_URL ?? 'http://127.0.0.1:8080',
    trace: 'retain-on-failure',
    permissions: ['microphone'],
    launchOptions: { executablePath: process.env.E2E_CHROMIUM_PATH,
      args: ['--use-fake-ui-for-media-stream', '--use-fake-device-for-media-stream',
      '--use-file-for-fake-audio-capture=' + wav] }
  },
  projects: [
    { name: 'chromium', use: devices['Desktop Chrome'] },
    { name: 'mobile-chrome', use: devices['Pixel 7'] }
  ]
});
