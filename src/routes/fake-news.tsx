import { createFileRoute } from "@tanstack/react-router";
import { EmBreve } from "@/components/SiteLayout";

export const Route = createFileRoute("/fake-news")({
  head: () => ({
    meta: [
      { title: "Fake News e Inteligência Artificial — URNA CIDADÃ" },
      { name: "description", content: "Fake News e Inteligência Artificial: módulo do simulador educativo URNA CIDADÃ." },
      { property: "og:title", content: "Fake News e Inteligência Artificial — URNA CIDADÃ" },
      { property: "og:description", content: "Fake News e Inteligência Artificial: módulo do simulador educativo URNA CIDADÃ." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary" },
    ],
  }),
  component: () => <EmBreve titulo="Fake News e Inteligência Artificial" fase="Fase 2" itens={["O que são fake news e deepfakes","Como a IA gera conteúdo sintético","Como verificar fontes","Jogo: Verdadeiro, falso ou não verificado?"]} />,
});
