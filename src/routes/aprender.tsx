import { createFileRoute } from "@tanstack/react-router";
import { EmBreve } from "@/components/SiteLayout";

export const Route = createFileRoute("/aprender")({
  head: () => ({
    meta: [
      { title: "Aprender sobre eleições — URNA CIDADÃ" },
      { name: "description", content: "Aprender sobre eleições: módulo do simulador educativo URNA CIDADÃ." },
      { property: "og:title", content: "Aprender sobre eleições — URNA CIDADÃ" },
      { property: "og:description", content: "Aprender sobre eleições: módulo do simulador educativo URNA CIDADÃ." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary" },
    ],
  }),
  component: () => <EmBreve titulo="Aprender sobre eleições" fase="Fase 2" itens={["O que é uma eleição?","Voto válido, branco e nulo","Proporcional x majoritário","Como verificar informações oficiais","Perguntas frequentes"]} />,
});
