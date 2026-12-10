import { Card, Skeleton } from "@skillcheck/ui";
import { Link, useParams } from "react-router-dom";
import { isAttemptId, isPendingAttempt } from "./api";
import { ScoreRing } from "./ScoreRing";
import { useAttemptStatus } from "./useAttemptStatus";

export function ResultsPage() {
  const { attemptId = "" } = useParams();
  const result = useAttemptStatus(attemptId);
  const attempt = result.data;

  return <section className="recording-page">
    <h1>Resultados</h1>
    {!isAttemptId(attemptId) ? <p role="alert">No encontramos este intento.</p> :
      result.isPending ? <><p role="status">Cargando resultados…</p><Skeleton /></> :
      result.isError || !attempt ? <p role="alert">No pudimos cargar los resultados. <button onClick={() => void result.refetch()}>Reintentar</button></p> :
      isPendingAttempt(attempt.status) ? <><p role="status">Estamos evaluando tu grabación…</p><Skeleton /></> :
      attempt.status === "REVIEW_REQUIRED" || attempt.status === "FAILED" || attempt.status === "CREATED" ?
        <><p role="alert">{attempt.status === "CREATED" ? "El audio aún no se ha enviado." :
          attempt.status === "FAILED" ? "Ocurrió un error al evaluar tu audio." : "No pudimos evaluar tu audio"}</p>
          <Link to={`/retos/${encodeURIComponent(attempt.challengeId)}/grabar`}>Repetir</Link></> :
        <>
          <Card><ScoreRing score={null} /><p>Rango no disponible</p></Card>
          <Card><h2>Duración</h2><p>{attempt.durationMs === null ? "No disponible" : `${attempt.durationMs / 1000} s`}</p></Card>
          <Card><h2>Muletillas</h2><p>No disponible</p></Card>
          <Card><h2>Claridad</h2><p>No disponible</p></Card>
          <Card><h2>Consejo de mejora</h2><p>No disponible</p></Card>
          <details><summary>Transcripción</summary><p>No disponible</p></details>
          <details><summary>Cómo se evaluó</summary><p>No disponible para este intento.</p></details>
        </>}
    <p><Link to="/historial">Volver al historial</Link></p>
  </section>;
}
