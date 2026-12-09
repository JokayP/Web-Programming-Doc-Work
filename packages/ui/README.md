# SkillCheck UI

`@skillcheck/ui` is a private workspace package for the shared SkillCheck design tokens and React theme. The package exports TypeScript source for a workspace app to bundle and uses React 19 from the consumer.

## Installation

Run `pnpm install` from the repository root. When integrating a workspace app, add `"@skillcheck/ui": "workspace:*"` to its dependencies and regenerate the workspace lockfile. Each app supplies `react` and its renderer.

## Styles

For a plain CSS app, import both public stylesheets in the app's CSS entry.

```css
@import "@skillcheck/ui/fonts.css";
@import "@skillcheck/ui/tokens.css";

body {
  background: var(--sc-color-background);
  color: var(--sc-color-text);
  font-family: var(--sc-font-sans);
}

:focus-visible {
  outline: var(--sc-focus-width) solid var(--sc-color-focus);
  outline-offset: var(--sc-focus-offset);
}
```

The font stylesheet bundles Poppins at weights 400, 600 and 700 through Fontsource. The app serves the resulting font files locally. Tokens use the `--sc-` prefix. Use the semantic `--sc-color-*` roles for UI, and use `--sc-brand-*` when the exact brand palette is needed.

## Tailwind CSS v4

In the app's CSS entry processed by Tailwind v4, import the Tailwind stylesheet, the UI theme and the local fonts.

```css
@import "tailwindcss";
@import "@skillcheck/ui/tailwind-theme.css";
@import "@skillcheck/ui/fonts.css";
```

The UI theme imports the shared tokens and defines utilities such as `bg-ui-background`, `text-ui-text`, `font-ui`, `rounded-ui-md`, and `min-h-ui-target`. Semantic utilities resolve to the active palette automatically. Use `dark:` for conditional styles that need an explicit variant. The app supplies the Tailwind toolchain and owns global styles, including its defaults, Preflight and which source paths Tailwind scans.

For WP-99, register the shared dark variant once and migrate the app's hard-coded colors and focus styles as part of its Tailwind integration. Existing app CSS may still win through cascade order or specificity. Use one React instance and mount one provider in the host so all consumers agree on the document theme.

## Theme

Mount `ThemeProvider` around the client app and use `useTheme()` in descendants.

```tsx
import { ThemeProvider, useTheme } from "@skillcheck/ui";

function ThemeControls() {
  const { theme, setTheme } = useTheme();
  return (
    <fieldset>
      <legend>Theme</legend>
      {(["light", "dark", "system"] as const).map((option) => (
        <button
          key={option}
          type="button"
          aria-pressed={theme === option}
          onClick={() => setTheme(option)}
        >
          {option}
        </button>
      ))}
    </fieldset>
  );
}

export function App() {
  return (
    <ThemeProvider>
      <ThemeControls />
    </ThemeProvider>
  );
}
```

`theme` is the selected preference and `resolvedTheme` is the effective palette. A missing or unrecognized setting defaults to `system`. System mode follows changes to `prefers-color-scheme`, with a light fallback if `matchMedia` is unavailable. The provider updates `<html data-theme="light|dark">`. It persists choices under `skillcheck-theme` when local storage is available. A failed write keeps the current choice in memory.

### Apply the theme before first paint

Insert the exported `themeInitScript` string as the content of a classic inline script in the document head, ahead of style and app scripts. Add `skillcheckTheme` to the app's Vite plugin list to inject it in development and in production builds. This example uses Node 24, the SkillCheck web toolchain, to load the TypeScript export from the Vite config.

```ts
import { themeInitScript } from "@skillcheck/ui/theme-init-script";
import type { Plugin } from "vite";

const skillcheckTheme: Plugin = {
  name: "skillcheck-theme",
  transformIndexHtml: {
    order: "pre",
    handler: () => [
      { tag: "script", children: themeInitScript, injectTo: "head-prepend" },
    ],
  },
};
```

Keep the script synchronous. If the host uses a strict Content Security Policy, allow this exact inline script with its CSP hash or nonce.

## Accessibility and checks

- Pair `text`, `text-muted`, `link`, `success-text`, and `accent-text` with the background or surface roles. Underline inline links, and include a text label for status indicators.
- Use `on-primary` for text on primary, hover and active backgrounds. Use `control-border` for visible outlines around controls. Use `focus` with an outline offset so the surrounding surface remains adjacent to the focus ring.
- **Do not use `#F2995B` as text on light backgrounds without checking the contrast.** Use `accent-text` for text on a surface and `on-accent` for text on the orange fill. Orange fills on light surfaces need a contrasting boundary when the fill identifies an interactive control.
- Size actionable controls with `--sc-min-target-size` where practical and use the motion tokens to honor reduced-motion preferences.

Run the package checks from the repository root.

```sh
pnpm --filter @skillcheck/ui check
pnpm --filter @skillcheck/ui test
node scripts/check-contrast.mjs
```

The contrast script checks the documented token pairings in both themes using WCAG relative luminance. It requires 4.5:1 for ordinary text and 3:1 for essential control borders, fills and indicators. Verify contrast again when adding different backgrounds, opacity, gradients or new pairings. Review rendered states and keyboard navigation in the consuming app.
