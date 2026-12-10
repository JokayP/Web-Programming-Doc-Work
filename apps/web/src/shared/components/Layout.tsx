
import { Link, Outlet } from "react-router-dom";
import { useAuthStore } from "../../features/auth/authStore";
import { useUIStore } from "../../stores/uiStore";

export function Layout() {
    const { user, signOut } = useAuthStore();
    const language = useUIStore((state) => state.language);

    const setLanguage = useUIStore(
    (state) => state.setLanguage,
    );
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


        <nav
        aria-label="Navegación principal"
        className="flex flex-wrap items-center justify-end gap-2"
        >
        <Link
            to="/"
            className="inline-flex min-h-11 items-center rounded-[0.65rem] px-3 text-sm font-semibold text-primary hover:bg-surface"
        >
            Catálogo
        </Link>

        {user ? <>
          <Link to="/panel">Panel</Link>
          <Link to="/historial">Historial</Link>
          <Link to="/perfil">Perfil</Link>
          {user.roles.includes("ADMIN") && <Link to="/admin/retos">Administrar retos</Link>}
          <button type="button" onClick={() => void signOut().catch(() => undefined)}>Cerrar sesión</button>
        </> : <Link to="/login">Iniciar sesión</Link>}
        <div
            className="inline-flex items-center gap-1 rounded-xl border border-lavender bg-surface p-1"
            role="group"
            aria-label="Idioma de los retos"
        >
            <button
            type="button"
            aria-label="Español"
            aria-pressed={language === "ES"}
            onClick={() => setLanguage("ES")}
            className={`min-h-11 min-w-11 cursor-pointer rounded-lg px-2 text-sm font-semibold transition-colors ${
                language === "ES"
                ? "bg-primary text-white"
                : "text-ink hover:bg-lavender"
            }`}
            >
            ES
            </button>

            <button
            type="button"
            aria-label="Inglés"
            aria-pressed={language === "EN"}
            onClick={() => setLanguage("EN")}
            className={`min-h-11 min-w-11 cursor-pointer rounded-lg px-2 text-sm font-semibold transition-colors ${
                language === "EN"
                ? "bg-primary text-white"
                : "text-ink hover:bg-lavender"
            }`}
            >
            EN
            </button>
        </div>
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
