import { useState } from "react";
import { Button } from "@/components/ui/button";
import { classificacoes, situacoes } from "./atividades";

export function JogoVerificacao() {
  const [respostas, setRespostas] = useState<Record<number, string>>({});
  return <div className="space-y-6">
    {situacoes.map((situacao, i) => <fieldset key={situacao.texto} className="min-w-0 border-t border-border pt-4 first:border-0 first:pt-0">
      <legend className="mb-3 w-full font-bold">{i + 1}. {situacao.texto}</legend>
      <div className="flex flex-wrap gap-2">{classificacoes.map(opcao => <Button key={opcao} variant={respostas[i] === opcao ? "secondary" : "outline"} aria-pressed={respostas[i] === opcao} onClick={() => setRespostas(atual => ({ ...atual, [i]: opcao }))}>{opcao}</Button>)}</div>
      <div role="status" className="mt-3">{respostas[i] && <><p className="font-bold text-primary">{respostas[i] === situacao.correta ? "Resposta correta." : "Vamos conferir:"} {situacao.correta}.</p><p>{situacao.explicacao}</p></>}</div>
    </fieldset>)}
  </div>;
}