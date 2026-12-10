import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { Catalog } from "./challenges/Catalog";
import "./styles/theme.css";
import "./styles.css";

function SkillCheck() {
  return (
    <>
      <a className="skip-link" href="#contenido">Saltar al contenido</a>
      
      <header className="border-b border-[#dce2ee] bg-white pt-[env(safe-area-inset-top)]">
        <div className="page-width flex min-h-[4.6rem] items-center justify-between gap-3 max-[38rem]:min-h-16">
          <a
            className="inline-flex min-h-11 items-center gap-[0.65rem] text-xl font-bold tracking-tight text-ink"
            href="#inicio"
          >
            <span
              className="grid size-8 place-items-center rounded-[0.65rem] bg-primary"
              aria-hidden="true"
            >
              <span className="mt-[-0.15rem] h-[0.44rem] w-[0.78rem] -rotate-45 border-b-[0.14rem] border-l-[0.14rem] border-white" />
            </span>
            SkillCheck
          </a>

          <nav aria-label="Navegación principal">
            <a
              className="inline-flex min-h-11 items-center rounded-[0.65rem] px-3 text-sm font-semibold text-primary hover:bg-surface"
              href="#catalogo"
            >
              Catálogo
            </a>
          </nav>
        </div>
      </header>


      <main className="page-width main-content" id="contenido" tabIndex={-1}>
        <section className="hero" aria-labelledby="inicio">
          <div className="hero-content">
            <h1 id="inicio">Entrena tu<br className="hero-break" /> comunicación oral</h1>
            <p>Explora retos en español de 60 a 90 segundos para practicar cómo expresas tus ideas.</p>
          </div>
          <div className="hero-wave" aria-hidden="true">
            {Array.from({ length: 17 }, (_, index) => <span key={index} />)}
          </div>
        </section>

        <Catalog />
      </main>
    </>
  );
}

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <SkillCheck />
  </StrictMode>,
);
