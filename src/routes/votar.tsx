import { createFileRoute } from "@tanstack/react-router";
import { UrnaInterativa } from "@/components/urna/UrnaInterativa";

export const Route = createFileRoute("/votar")({
  head: () => ({
    meta: [
      { title: "Simular votação — URNA CIDADÃ" },
      { name: "description", content: "Urna eletrônica educativa com candidatos fictícios: vote para Deputado Federal e Presidente." },
      { property: "og:title", content: "Simular votação — URNA CIDADÃ" },
      { property: "og:description", content: "Experimente o fluxo de uma urna eletrônica com candidatos fictícios." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary" },
    ],
  }),
  component: () => (
    <section className="px-4 py-8">
      <h1 className="sr-only">Simulador de urna eletrônica</h1>
      <UrnaInterativa />
    </section>
  ),
});
