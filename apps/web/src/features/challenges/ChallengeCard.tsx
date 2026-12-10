
import { useId } from "react";
import { Link } from "react-router-dom";
import type { Challenge } from "./api";

export function ChallengeCard({ challenge }: { challenge: Challenge }) {
  const headingId = useId();

  return (
    <article
      className="flex h-full flex-col rounded-2xl border border-[#dce2ee] bg-white p-[clamp(1.05rem,2.6vw,1.65rem)] shadow-[0_0.3rem_1rem_#152b5510] [overflow-wrap:anywhere]"
      aria-labelledby={headingId}
    >
      <span
        className="mb-4 flex size-[2.65rem] items-center justify-center gap-[0.16rem] rounded-xl bg-surface text-primary"
        aria-hidden="true"
      >
        <span className="h-[0.55rem] w-[0.15rem] rounded-full bg-current" />
        <span className="h-[1.04rem] w-[0.15rem] rounded-full bg-current" />
        <span className="h-[0.78rem] w-[0.15rem] rounded-full bg-current" />
        <span className="h-[0.55rem] w-[0.15rem] rounded-full bg-current" />
      </span>

      <h3
        id={headingId}
        className="text-[1.15rem] font-semibold leading-[1.3] tracking-tight text-ink"
      >
        {challenge.title}
      </h3>

      <p className="mt-[0.42rem] text-[0.95rem] leading-[1.55] text-[#4f5c73]">
        {challenge.description}
      </p>

      <dl className="mt-auto flex flex-wrap gap-x-6 gap-y-3 pt-[1.1rem]">
        <div className="border-t border-[#dce2ee] pt-3">
          <dt className="text-[0.79rem] text-[#4f5c73]">
            Idioma
          </dt>

          <dd className="mt-1 text-sm font-semibold text-ink">
            {challenge.language === "ES" ? "Español" : "Inglés"}
          </dd>
        </div>

        <div className="border-t border-[#dce2ee] pt-3">
          <dt className="text-[0.79rem] text-[#4f5c73]">
            Duración
          </dt>

          <dd className="mt-1 text-sm font-semibold text-ink">
            <time dateTime={`PT${challenge.durationSeconds}S`}>
              {challenge.durationSeconds} segundos
            </time>
          </dd>
        </div>
      </dl>

      <Link
        to={`/retos/${encodeURIComponent(challenge.id)}/grabar`}
        className="mt-5 inline-flex min-h-11 w-full items-center justify-center rounded-xl bg-primary px-4 py-3 text-sm font-semibold text-white transition-colors hover:bg-ink"
      >
        Practicar
      </Link>
    </article>
  );
}
