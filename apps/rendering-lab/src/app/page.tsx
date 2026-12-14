const routes = [
  {
    path: "/ssr/headers",
    mode: "SSR",
    runtime: "Server, per request",
    implementedBy: "SK-102",
  },
  {
    path: "/ssg/[slug]",
    mode: "SSG",
    runtime: "Build time",
    implementedBy: "SK-102",
  },
  {
    path: "/isr/[id]",
    mode: "ISR",
    runtime: "Server, revalidated",
    implementedBy: "SK-103",
  },
  {
    path: "/csr",
    mode: "CSR",
    runtime: "Browser",
    implementedBy: "SK-103",
  },
  {
    path: "/legacy/gssp",
    mode: "SSR (Pages Router)",
    runtime: "Server, per request",
    implementedBy: "SK-104",
  },
];

export const dynamic = "force-static";

export default function HomePage() {
  const renderingMode = process.env.RENDERING_MODE ?? "server";

  return (
    <>
      <h1>Rendering lab</h1>
      <p className="lead">
        Build mode: <code>{renderingMode}</code>. The same code base produces a
        server build (SSR, ISR) and a static export (Jamstack).
      </p>

      <table>
        <thead>
          <tr>
            <th scope="col">Route</th>
            <th scope="col">Strategy</th>
            <th scope="col">Runs in</th>
            <th scope="col">Delivered by</th>
          </tr>
        </thead>
        <tbody>
          {routes.map((route) => (
            <tr key={route.path}>
              <td>
                <code>{route.path}</code>
              </td>
              <td>{route.mode}</td>
              <td>{route.runtime}</td>
              <td className="status">{route.implementedBy}</td>
            </tr>
          ))}
        </tbody>
      </table>

      <h2>Demo API</h2>
      <p>
        The lab reads and mutates its own data through{" "}
        <code>demo-api/server.mjs</code>:{" "}
        <code>GET /api/tips</code>, <code>POST /api/tips</code> and{" "}
        <code>DELETE /api/tips/:id</code>. It is independent from the SkillCheck
        backend and exists only to make the rendering differences observable.
      </p>
      <p>
        <span className="badge">Scaffold</span> Routes are added by SK-102 to
        SK-104; this page only documents the plan.
      </p>
    </>
  );
}
