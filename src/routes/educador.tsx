import { createFileRoute } from "@tanstack/react-router";
import { EmBreve } from "@/components/SiteLayout";

export const Route = createFileRoute("/educador")({
  head: () => ({
    meta: [
      { title: "Acesso do educador — URNA CIDADÃ" },
      { name: "description", content: "Acesso do educador: módulo do simulador educativo URNA CIDADÃ." },
      { property: "og:title", content: "Acesso do educador — URNA CIDADÃ" },
      { property: "og:description", content: "Acesso do educador: módulo do simulador educativo URNA CIDADÃ." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary" },
    ],
  }),
  component: () => <EmBreve titulo="Acesso do educador" fase="Fase 3" itens={["Login de educadores","Gestão de oficinas e códigos de acesso","Dashboard de indicadores","Gestão de candidatos fictícios","Relatórios CSV/PDF e ODS 4 e 16"]} />,
});
