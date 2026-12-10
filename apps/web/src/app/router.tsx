
import { createHashRouter } from "react-router-dom";
import { Layout } from "../shared/components/Layout";
import { NotFound } from "../shared/components/NotFound";
import { CatalogPage } from "../features/challenges/CatalogPage";

function PlaceholderPage({ title }: { title: string }) {
  return (
    <section className="py-8">
      <h1 className="text-3xl font-bold text-ink">
        {title}
      </h1>
    </section>
  );
}

export const router = createHashRouter([
  {
    path: "/",
    element: <Layout />,
    children: [
      {
        index: true,
        element: <CatalogPage />,
      },
      {
        path: "retos/:challengeId/grabar",
        element: <PlaceholderPage title="Grabación" />,
      },
      {
        path: "intentos/:attemptId",
        element: <PlaceholderPage title="Resultados" />,
      },
      {
        path: "historial",
        element: <PlaceholderPage title="Historial" />,
      },
      {
        path: "login",
        element: <PlaceholderPage title="Iniciar sesión" />,
      },
      {
        path: "registro",
        element: <PlaceholderPage title="Registro" />,
      },
      {
        path: "perfil",
        element: <PlaceholderPage title="Perfil" />,
      },
      {
        path: "admin/retos",
        element: <PlaceholderPage title="Administrar retos" />,
      },
      {
        path: "panel",
        element: <PlaceholderPage title="Panel" />,
      },
      {
        path: "*",
        element: <NotFound />,
      },
    ],
  },
]);
