import { createFileRoute } from "@tanstack/react-router";
import { EmBreve } from "@/components/SiteLayout";

export const Route = createFileRoute("/questionario")({
  head: () => ({
    meta: [
      { title: "Questionário da oficina — URNA CIDADÃ" },
      { name: "description", content: "Questionário da oficina: módulo do simulador educativo URNA CIDADÃ." },
      { property: "og:title", content: "Questionário da oficina — URNA CIDADÃ" },
      { property: "og:description", content: "Questionário da oficina: módulo do simulador educativo URNA CIDADÃ." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary" },
    ],
  }),
  component: () => <EmBreve titulo="Questionário da oficina" fase="Fase 3" itens={["Questionário antes da oficina","Questionário depois da oficina","Respostas anônimas e comparação agregada"]} />,
});
