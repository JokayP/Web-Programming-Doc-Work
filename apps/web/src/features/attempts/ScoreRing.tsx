export function ScoreRing({ score }: { score: number | null }) {
  return <div>
    <h2>Puntaje total</h2>
    {score === null ? <p>No disponible</p> :
      <div role="progressbar" aria-label="Puntaje total" aria-valuemin={0} aria-valuemax={100} aria-valuenow={score}>
        {score} / 100
      </div>}
  </div>;
}
