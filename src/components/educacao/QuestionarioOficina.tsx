import { useState } from "react";
import { Button } from "@/components/ui/button";
import { CartaoEducativo, CartoesEducativos } from "./ConteudoEducativo";
import { perguntas, pontuar, respostasCompletas } from "./atividades";

type Etapa = "antes" | "depois";
type Respostas = (number | null)[];

export function QuestionarioOficina() {
  const [etapa, setEtapa] = useState<Etapa | null>(null);
  const [rascunhos, setRascunhos] = useState<Record<Etapa, Respostas>>({ antes: perguntas.map(() => null), depois: perguntas.map(() => null) });
  const [enviadas, setEnviadas] = useState<Partial<Record<Etapa, Respostas>>>({});
  const [erro, setErro] = useState(false);
  const iniciar = (proxima: Etapa) => { setEtapa(proxima); setErro(false); };

  return <>
    <CartoesEducativos>
      <CartaoEducativo id="antes" titulo="Antes da oficina">
        <p>Responda antes de participar da oficina. O gabarito não será mostrado nesta etapa.</p>
        {enviadas.antes ? <p role="status" className="font-bold text-secondary">Respostas de antes recebidas nesta sessão.</p> : <Button onClick={() => iniciar("antes")} className="h-auto min-h-10 whitespace-normal">Responder antes da oficina</Button>}
      </CartaoEducativo>
      <CartaoEducativo id="depois" titulo="Depois da oficina">
        <p>Responda às mesmas perguntas após a oficina para conferir os acertos e as explicações.</p>
        {enviadas.depois ? <p role="status" className="font-bold text-secondary">Respostas de depois recebidas nesta sessão.</p> : <Button onClick={() => iniciar("depois")} className="h-auto min-h-10 whitespace-normal">Responder depois da oficina</Button>}
      </CartaoEducativo>
      <CartaoEducativo id="comparacao" titulo="Respostas e comparação">
        <p>As respostas ficam apenas enquanto esta página estiver aberta. Não são vinculadas ao voto simulado e desaparecem ao recarregar ou sair desta página.</p>
        <p>Uma comparação da turma usaria apenas totais do grupo. Esta versão não reúne respostas de outros dispositivos nem gera estatísticas coletivas.</p>
        {enviadas.antes && enviadas.depois && <div role="status" className="border-l-4 border-secondary pl-4"><p className="font-bold">Antes da oficina: {pontuar(enviadas.antes)} de 4 acertos.</p><p className="font-bold">Depois da oficina: {pontuar(enviadas.depois)} de 4 acertos.</p></div>}
      </CartaoEducativo>
    </CartoesEducativos>

    {etapa && !enviadas[etapa] && <form className="mt-8 space-y-6" onSubmit={e => {
      e.preventDefault();
      if (!respostasCompletas(rascunhos[etapa])) { setErro(true); return; }
      setEnviadas(atual => ({ ...atual, [etapa]: [...rascunhos[etapa]] })); setEtapa(null); setErro(false);
    }}>
      <h2 className="font-display text-2xl font-extrabold">{etapa === "antes" ? "Antes da oficina" : "Depois da oficina"} — perguntas</h2>
      {perguntas.map((pergunta, i) => <fieldset key={pergunta.texto} className="min-w-0 space-y-2 border-b border-border pb-5">
        <legend className="mb-3 font-bold">{i + 1}. {pergunta.texto}</legend>
        {pergunta.opcoes.map((opcao, j) => <label key={opcao} className="flex cursor-pointer items-start gap-3 rounded-md px-2 py-2 focus-within:ring-2 focus-within:ring-ring">
          <input type="radio" name={`${etapa}-${i}`} value={j} checked={rascunhos[etapa][i] === j} className="mt-1 h-4 w-4 shrink-0 accent-secondary" onChange={() => setRascunhos(atual => ({ ...atual, [etapa]: atual[etapa].map((r, n) => n === i ? j : r) }))} />
          <span>{opcao}</span>
        </label>)}
      </fieldset>)}
      {erro && <p role="alert" className="text-destructive">Responda às quatro perguntas antes de enviar.</p>}
      <Button type="submit" className="h-auto min-h-10 whitespace-normal">Enviar respostas {etapa === "antes" ? "de antes" : "de depois"}</Button>
    </form>}
    {enviadas.antes && !enviadas.depois && !etapa && <p role="status" className="mt-6">Etapa de antes concluída. Os acertos serão mostrados após o envio da etapa de depois.</p>}
    {enviadas.depois && <section className="mt-8" aria-label="Resultado e explicações">
      <h2 className="font-display text-2xl font-extrabold">Depois da oficina: {pontuar(enviadas.depois)} de 4 acertos</h2>
      {enviadas.antes && <p className="mt-3 font-bold">Antes da oficina: {pontuar(enviadas.antes)} de 4 acertos.</p>}
      <ol className="mt-5 space-y-5">{perguntas.map((pergunta, i) => <li key={pergunta.texto} className="border-b border-border pb-4">
        <h3 className="font-bold">{i + 1}. {pergunta.texto}</h3>
        <p className="mt-2">Sua resposta: {pergunta.opcoes[enviadas.depois?.[i] ?? 0]}.</p>
        <p className="font-bold text-secondary">{enviadas.depois?.[i] === pergunta.correta ? "Acertou!" : "Resposta correta:"} {pergunta.opcoes[pergunta.correta]}.</p>
        <p className="mt-1 text-muted-foreground">{pergunta.explicacao}</p>
      </li>)}</ol>
    </section>}
  </>;
}