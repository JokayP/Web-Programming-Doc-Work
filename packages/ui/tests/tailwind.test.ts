// @vitest-environment node
import { readFile } from "node:fs/promises";
import { createRequire } from "node:module";
import { dirname } from "node:path";
import { compile } from "tailwindcss";
import { expect, it } from "vitest";

const require = createRequire(import.meta.url);

it("compiles the public CSS entry points with Tailwind v4", async () => {
  const source = [
    '@import "tailwindcss";',
    '@import "@skillcheck/ui/tailwind-theme.css";',
    '@import "@skillcheck/ui/fonts.css";',
  ].join("\n");
  const compiler = await compile(source, {
    base: import.meta.dirname,
    async loadStylesheet(id, base) {
      const path = require.resolve(id === "tailwindcss" ? "tailwindcss/index.css" : id, {
        paths: [base],
      });
      return { path, base: dirname(path), content: await readFile(path, "utf8") };
    },
  });
  const css = compiler.build([
    "bg-ui-background",
    "text-ui-text",
    "dark:bg-ui-surface",
    "font-ui",
    "min-h-ui-target",
    "rounded-ui-md",
  ]);

  expect(css).toContain('color-scheme: dark;');
  expect(css).toContain("background-color: var(--sc-color-background);");
  expect(css).toContain("color: var(--sc-color-text);");
  expect(css).toContain('where([data-theme="dark"], [data-theme="dark"] *)');
  expect(css).toContain("background-color: var(--sc-color-surface);");
  expect(css).toContain("font-family: var(--sc-font-sans);");
  expect(css).toContain("min-height: var(--sc-min-target-size);");
  expect(css).toContain("border-radius: var(--sc-radius-md);");
  for (const weight of [400, 600, 700]) {
    expect(css).toContain(`font-weight: ${weight};`);
  }
});
