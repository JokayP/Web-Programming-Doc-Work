import type { Metadata } from "next";
import type { ReactNode } from "react";
import "./globals.css";

export const metadata: Metadata = {
  title: "SkillCheck · rendering lab",
  description:
    "Teaching lab comparing SSR, SSG, ISR, CSR and Jamstack with Next.js App and Pages routers.",
};

export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="en">
      <body>
        <header>
          <strong>SkillCheck · rendering lab</strong>
        </header>
        <main>{children}</main>
      </body>
    </html>
  );
}
