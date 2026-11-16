import type { ReactNode } from "react";
import { ExternalLink } from "lucide-react";
import { Accordion, AccordionContent, AccordionItem, AccordionTrigger } from "@/components/ui/accordion";

export function PaginaEducativa({ titulo, descricao, children }: { titulo: string; descricao: string; children: ReactNode }) {
  return <section className="mx-auto max-w-3xl px-4 py-10 sm:py-14">
    <h1 className="font-display text-3xl font-extrabold sm:text-4xl">{titulo}</h1>
    <p className="mb-8 mt-4 text-lg leading-relaxed text-muted-foreground">{descricao}</p>
    {children}
  </section>;
}

export function CartoesEducativos({ children }: { children: ReactNode }) {
  return <Accordion type="multiple" className="grid gap-3">{children}</Accordion>;
}

export function CartaoEducativo({ id, titulo, children }: { id: string; titulo: string; children: ReactNode }) {
  return <AccordionItem value={id} className="min-w-0 rounded-lg border border-border bg-card px-5">
    <AccordionTrigger className="gap-4 py-5 text-base font-bold focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring motion-reduce:transition-none">{titulo}</AccordionTrigger>
    <AccordionContent className="space-y-4 pb-5 text-base leading-relaxed">{children}</AccordionContent>
  </AccordionItem>;
}

export function LinkOficial({ href, children }: { href: string; children: ReactNode }) {
  return <a href={href} target="_blank" rel="noopener noreferrer" className="inline text-primary underline underline-offset-4 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring">{children}<ExternalLink className="ml-1 inline h-4 w-4" aria-hidden /><span className="sr-only"> (abre em nova aba)</span></a>;
}