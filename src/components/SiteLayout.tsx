import { Link } from "@tanstack/react-router";
import { Menu, Vote, X } from "lucide-react";
import { useState } from "react";

const links = [
  { to: "/", label: "Início" },
  { to: "/votar", label: "Simular votação" },
  { to: "/aprender", label: "Aprender sobre eleições" },
  { to: "/fake-news", label: "Fake News e IA" },
  { to: "/questionario", label: "Questionário" },
  { to: "/educador", label: "Acesso do educador" },
] as const;

export function SiteHeader() {
  const [open, setOpen] = useState(false);
  return (
    <header className="sticky top-0 z-40 border-b border-border bg-primary text-primary-foreground">
      <div className="mx-auto flex max-w-7xl items-center justify-between gap-4 px-4 py-3">
        <Link to="/" className="flex items-center gap-2 font-display text-xl font-extrabold tracking-tight">
          <span className="grid h-9 w-9 place-items-center rounded-md bg-secondary">
            <Vote className="h-5 w-5" aria-hidden />
          </span>
          URNA CIDADÃ
        </Link>
        <nav className="hidden gap-1 lg:flex" aria-label="Principal">
          {links.map((l) => (
            <Link
              key={l.to}
              to={l.to}
              activeOptions={{ exact: true }}
              className="rounded-md px-3 py-2 text-sm font-bold opacity-85 transition hover:bg-primary-foreground/10 hover:opacity-100 data-[status=active]:bg-primary-foreground/15 data-[status=active]:opacity-100"
            >
              {l.label}
            </Link>
          ))}
        </nav>
        <button className="rounded-md p-2 lg:hidden" onClick={() => setOpen(!open)} aria-label="Abrir menu" aria-expanded={open}>
          {open ? <X /> : <Menu />}
        </button>
      </div>
      {open && (
        <nav className="flex flex-col border-t border-primary-foreground/15 px-4 pb-3 lg:hidden" aria-label="Principal móvel">
          {links.map((l) => (
            <Link key={l.to} to={l.to} onClick={() => setOpen(false)} className="py-3 font-bold">
              {l.label}
            </Link>
          ))}
        </nav>
      )}
    </header>
  );
}

export function SiteFooter() {
  return (
    <footer className="border-t border-border bg-card">
      <div className="mx-auto max-w-7xl px-4 py-6 text-sm text-muted-foreground">
        <p className="font-bold text-foreground">
          Simulador educativo independente. Este sistema não realiza eleições oficiais e não possui vínculo com a Justiça Eleitoral.
        </p>
        <p className="mt-1">Projeto de extensão — Engenharia de Software, UNIJORGE. Conteúdo apartidário com candidatos e partidos fictícios.</p>
      </div>
    </footer>
  );
}

export function EmBreve({ titulo, fase, itens }: { titulo: string; fase: string; itens: string[] }) {
  return (
    <section className="mx-auto max-w-3xl px-4 py-16">
      <p className="text-sm font-bold uppercase tracking-widest text-secondary">{fase}</p>
      <h1 className="mt-2 font-display text-4xl font-extrabold">{titulo}</h1>
      <p className="mt-4 text-lg text-muted-foreground">
        Este módulo faz parte das próximas fases do projeto e ainda não está disponível. Conteúdo previsto:
      </p>
      <ul className="mt-6 grid gap-2">
        {itens.map((i) => (
          <li key={i} className="rounded-lg border border-border bg-card px-4 py-3">{i}</li>
        ))}
      </ul>
      <Link to="/votar" className="mt-8 inline-flex rounded-md bg-secondary px-5 py-3 font-bold text-secondary-foreground">
        Enquanto isso, experimente a urna
      </Link>
    </section>
  );
}
