import { createFileRoute, Link } from "@tanstack/react-router";
import { Landmark, ShieldCheck, Vote } from "lucide-react";

export const Route = createFileRoute("/")({
  head: () => ({
    meta: [
      { title: "URNA CIDADÃ — Seu voto, sua voz, seu futuro" },
      { name: "description", content: "Simulador educativo de votação eletrônica e pensamento crítico para o Ensino Médio." },
      { property: "og:title", content: "URNA CIDADÃ — Simulador educativo" },
      { property: "og:description", content: "Aprenda como funciona a votação eletrônica e combata a desinformação." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary_large_image" },
    ],
  }),
  component: Index,
});

const cards = [
  { icon: Vote, t: "O voto", d: "Entenda voto válido, branco e nulo e por que cada escolha importa." },
  { icon: ShieldCheck, t: "Segurança digital", d: "Aprenda a checar fontes e reconhecer conteúdos manipulados por IA." },
  { icon: Landmark, t: "Cidadania", d: "Participar é mais que votar: é se informar e debater com respeito." },
];

function Index() {
  return (
    <>
      <section className="bg-primary text-primary-foreground">
        <div className="mx-auto grid max-w-7xl items-center gap-10 px-4 py-16 md:grid-cols-[1.2fr_1fr] md:py-24">
          <div>
            <p className="text-sm font-bold uppercase tracking-widest text-accent">Simulador educativo apartidário</p>
            <h1 className="mt-3 font-display text-5xl font-extrabold leading-[1.05] md:text-6xl">
              Seu voto, sua voz, <span className="text-accent">seu futuro.</span>
            </h1>
            <p className="mt-5 max-w-xl text-lg opacity-90">
              Aprenda como funciona a votação eletrônica e desenvolva seu pensamento crítico no mundo digital.
            </p>
            <div className="mt-8 flex flex-wrap gap-3">
              <Link to="/votar" className="rounded-md bg-secondary px-6 py-3 text-lg font-bold text-secondary-foreground">Iniciar simulação</Link>
              <Link to="/aprender" className="rounded-md border-2 border-primary-foreground/40 px-6 py-3 text-lg font-bold">Como funciona?</Link>
              <Link to="/fake-news" className="rounded-md border-2 border-primary-foreground/40 px-6 py-3 text-lg font-bold">Aprender sobre fake news</Link>
            </div>
          </div>
          <div className="hidden rounded-2xl bg-urna-body p-5 shadow-2xl md:block" aria-hidden>
            <div className="rounded-md bg-urna-screen p-5 font-mono text-urna-key">
              <p className="text-xs">SEU VOTO PARA</p>
              <p className="font-display text-2xl font-extrabold">Presidente</p>
              <div className="mt-4 flex gap-2">
                {["3", "3"].map((d, i) => <span key={i} className="grid h-12 w-10 place-items-center rounded border-2 border-urna-key text-2xl font-bold">{d}</span>)}
              </div>
              <p className="mt-3">Nome: <strong>Gaia Constelação</strong></p>
            </div>
            <div className="mt-4 grid grid-cols-3 gap-2">
              <span className="rounded bg-urna-branco py-3 text-center text-xs font-extrabold text-urna-key">BRANCO</span>
              <span className="rounded bg-urna-corrige py-3 text-center text-xs font-extrabold text-urna-key">CORRIGE</span>
              <span className="rounded bg-urna-confirma py-3 text-center text-xs font-extrabold text-urna-key-foreground">CONFIRMA</span>
            </div>
          </div>
        </div>
      </section>
      <section className="mx-auto grid max-w-7xl gap-5 px-4 py-14 md:grid-cols-3">
        {cards.map(({ icon: Icon, t, d }) => (
          <article key={t} className="rounded-xl border border-border bg-card p-6">
            <Icon className="h-8 w-8 text-secondary" aria-hidden />
            <h2 className="mt-3 font-display text-xl font-extrabold">{t}</h2>
            <p className="mt-2 text-muted-foreground">{d}</p>
          </article>
        ))}
      </section>
    </>
  );
}
