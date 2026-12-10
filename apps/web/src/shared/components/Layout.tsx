
import { Link, Outlet } from "react-router-dom";

export function Layout() {
  return (
    <>
      <a
        className="skip-link"
        href="#contenido"
        onClick={(event) => {
          event.preventDefault();
          document.getElementById("contenido")?.focus();
        }}
      >
        Saltar al contenido
      </a>

      <header className="border-b border-[#dce2ee] bg-white pt-[env(safe-area-inset-top)]">
        <div className="page-width flex min-h-[4.6rem] items-center justify-between gap-3 max-[38rem]:min-h-16">
          <Link
            to="/"
            className="inline-flex min-h-11 items-center gap-[0.65rem] text-xl font-bold tracking-tight text-ink"
          >
            <span
              className="grid size-8 place-items-center rounded-[0.65rem] bg-primary"
              aria-hidden="true"
            >
              <span className="mt-[-0.15rem] h-[0.44rem] w-[0.78rem] -rotate-45 border-b-[0.14rem] border-l-[0.14rem] border-white" />
            </span>

            SkillCheck
          </Link>

          <nav aria-label="Navegación principal">
            <Link
              to="/"
              className="inline-flex min-h-11 items-center rounded-[0.65rem] px-3 text-sm font-semibold text-primary hover:bg-surface"
            >
              Catálogo
            </Link>
          </nav>
        </div>
      </header>

      <main
        id="contenido"
        tabIndex={-1}
        className="page-width main-content"
      >
        <Outlet />
      </main>
    </>
  );
}
