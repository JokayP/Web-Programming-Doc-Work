import { useEffect, useRef, useState } from "react";
import { fetchChallenges, type Challenge } from "./api";
import { ChallengeCard } from "./ChallengeCard";

type CatalogState =
  | { status: "loading" }
  | { status: "error" }
  | { status: "ready"; challenges: Challenge[] };

function catalogStatus(state: CatalogState): string {
  if (state.status === "loading") return "Cargando retos…";
  if (state.status === "error") return "";

  const count = state.challenges.length;
  return count === 1 ? "1 reto disponible" : `${count} retos disponibles`;
}

export function Catalog() {
  const [request, setRequest] = useState(0);
  const [state, setState] = useState<CatalogState>({ status: "loading" });
  const heading = useRef<HTMLHeadingElement>(null);

  useEffect(() => {
    const controller = new AbortController();
    let active = true;
    const timeout = window.setTimeout(() => controller.abort(), 15_000);

    void fetchChallenges(controller.signal)
      .then((challenges) => {
        if (active) setState({ status: "ready", challenges });
      })
      .catch(() => {
        if (active) setState({ status: "error" });
      })
      .finally(() => window.clearTimeout(timeout));

    return () => {
      active = false;
      window.clearTimeout(timeout);
      controller.abort();
    };
  }, [request]);

  function retry() {
    heading.current?.focus();
    setState({ status: "loading" });
    setRequest((previous) => previous + 1);
  }

  
  return (
    <section
      className="mt-[clamp(1.8rem,5vw,3.5rem)]"
      aria-labelledby="catalogo"
    >
      <div className="mb-[1.05rem] flex flex-wrap items-center justify-between gap-x-4 gap-y-1">
        <h2
          id="catalogo"
          ref={heading}
          tabIndex={-1}
          className="text-[clamp(1.45rem,3vw,2rem)] font-bold tracking-tight text-ink"
        >
          Retos disponibles
        </h2>

        <p
          className="text-[0.92rem] leading-normal text-[#4f5c73]"
          role="status"
        >
          {catalogStatus(state)}
        </p>
      </div>

      {state.status === "loading" && (
        <div
          className="grid min-h-36 place-items-center rounded-2xl border border-[#dce2ee] bg-white p-5"
          aria-hidden="true"
        >
          <span className="size-[1.85rem] animate-spin rounded-full border-[0.2rem] border-lavender border-t-primary motion-reduce:animate-none" />
        </div>
      )}

      {state.status === "error" && (
        <div className="grid min-h-36 place-content-center justify-items-center gap-3 rounded-2xl border border-[#dce2ee] bg-white p-5 text-center">
          <div role="alert">
            <h3 className="text-lg font-semibold text-ink">
              No pudimos cargar los retos
            </h3>
            <p className="mt-2 text-sm text-[#4f5c73]">
              Verifica tu conexión e inténtalo de nuevo.
            </p>
          </div>

          <button
            className="min-h-11 cursor-pointer rounded-xl bg-primary px-4 py-2 font-semibold text-white hover:bg-ink"
            type="button"
            onClick={retry}
          >
            Reintentar
          </button>
        </div>
      )}

      {state.status === "ready" &&
        (state.challenges.length === 0 ? (
          <div className="grid min-h-36 place-content-center justify-items-center gap-3 rounded-2xl border border-[#dce2ee] bg-white p-5 text-center">
            <h3 className="text-lg font-semibold text-ink">
              Aún no hay retos disponibles
            </h3>

            <p className="text-sm text-[#4f5c73]">
              Vuelve más tarde para consultar el catálogo.
            </p>
          </div>
        ) : (
          <ul
            className="m-0 grid list-none grid-cols-1 gap-4 p-0 min-[38.01rem]:grid-cols-2 min-[62.01rem]:grid-cols-3"
            role="list"
          >
            {state.challenges.map((challenge) => (
              <li key={challenge.id}>
                <ChallengeCard challenge={challenge} />
              </li>
            ))}
          </ul>
        ))}
    </section>
  );
}

