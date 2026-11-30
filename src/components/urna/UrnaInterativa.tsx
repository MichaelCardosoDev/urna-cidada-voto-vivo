import { CheckCircle2, Loader2, RotateCcw, Volume2, VolumeX, WifiOff } from "lucide-react";
import { useCallback, useEffect, useMemo, useRef, useState } from "react";

import { criarEleicaoDemo } from "@/domain/dados";
import { UrnaEletronica } from "@/domain/modelo";
import { RepositorioLocal, ServicoVotacao, type ResultadoEnvio } from "@/domain/servico";
import { cn } from "@/lib/utils";
import { RepositorioApi } from "@/domain/repositorio-api";
import { criarAudioFinalizacao, FinalizacaoSonora } from "@/lib/som-finalizacao";
import { criarSomTeclas } from "@/lib/som-teclas";

function useSom(ativo: boolean) {
  const tocar = useMemo(() => criarSomTeclas(), []);
  return useCallback(
    (tipo: "tecla" | "confirma") => {
      if (ativo) tocar(tipo);
    },
    [ativo, tocar],
  );
}

const novaCedula = () => (typeof crypto !== "undefined" && "randomUUID" in crypto ? crypto.randomUUID() : String(Math.random()));

export function UrnaInterativa() {
  const [urna, setUrna] = useState(() => new UrnaEletronica(criarEleicaoDemo()));
  const api = useMemo(() => {
    const url = import.meta.env['VITE_API_BASE_URL'];
    return url ? new RepositorioApi(url) : null;
  }, []);
  const servico = useMemo(() => new ServicoVotacao(api ?? new RepositorioLocal()), [api]);
  const [catalogo, setCatalogo] = useState(api ? "carregando" : "demo");
  useEffect(() => {
    if (!api) return;
    let ativo = true;
    api.carregarEleicao().then(eleicao => {
      if (ativo) { setUrna(new UrnaEletronica(eleicao)); setCatalogo("pronto"); }
    }).catch(() => { if (ativo) setCatalogo("erro"); });
    return () => { ativo = false; };
  }, [api]);
  const [, setTick] = useState(0);
  const [som, setSom] = useState(true);
  const audioFim = useRef<HTMLAudioElement | null>(null);
  const somAtivo = useRef(som);
  somAtivo.current = som;
  const finalizacaoSonora = useRef(new FinalizacaoSonora(() => {
    if (!somAtivo.current || !audioFim.current) return;
    audioFim.current.muted = false;
    audioFim.current.currentTime = 0;
    return audioFim.current.play();
  }));
  const prepararAudio = () => {
    if (!som || audioFim.current) return;
    try {
      const audio = criarAudioFinalizacao();
      audioFim.current = audio;
      // Desbloqueio silencioso durante o gesto do usuário; respeita recusa do navegador.
      audio.muted = true;
      void audio.play().then(() => { audio.pause(); audio.currentTime = 0; }).catch(() => {});
    } catch { /* Áudio indisponível não impede o envio do último voto. */ }
  };
  const [cedula, setCedula] = useState(novaCedula);
  const [envio, setEnvio] = useState<"idle" | "enviando" | ResultadoEnvio>("idle");
  const travado = useRef(false);
  const tocar = useSom(som);
  const refresh = () => setTick((t) => t + 1);

  const estado = urna.getEstado();
  const cargo = urna.cargoAtual();
  const previa = urna.previa();

  const enviar = useCallback(async () => {
    setEnvio("enviando");
    const r = await servico.enviar(cedula, urna.getEscolhas());
    setEnvio(r);
    finalizacaoSonora.current.confirmar(cedula, urna.getEstado().fase === "fim", r.ok);
  }, [servico, cedula, urna]);

  const acao = useCallback(
    (a: string) => {
      if (urna.getEstado().fase === "fim" || (api && catalogo !== "pronto")) return;
      if (/^\d$/.test(a)) { urna.digitar(a); tocar("tecla"); }
      else if (a === "corrige") { urna.corrigir(); tocar("tecla"); }
      else if (a === "branco") { urna.branco(); tocar("tecla"); }
      else if (a === "confirma") {
        if (travado.current) return; // evita duplo clique
        travado.current = true;
        if (previa.tipo === "nulo" && cargo) api?.guardarNumeroNulo(cargo.id, estado.fase === "votando" ? estado.digitado : "");
        const r = urna.confirmar();
        if (r) {
          if (urna.getEstado().fase === "fim") { prepararAudio(); void enviar(); }
          else tocar("confirma");
        }
        setTimeout(() => { travado.current = false; }, 400);
      }
      refresh();
    },
    [urna, tocar, enviar, api, catalogo, previa.tipo, cargo, estado],
  );

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.target instanceof HTMLInputElement || e.target instanceof HTMLTextAreaElement) return;
      // Enter ativa o controle focado; fora dos controles, confirma o voto.
      if (e.key === "Enter" && e.target instanceof Element && e.target.closest("button, a, select, [role='button'], [contenteditable='true']")) return;
      if (/^\d$/.test(e.key)) acao(e.key);
      else if (e.key === "Enter") { e.preventDefault(); acao("confirma"); }
      else if (e.key === "Backspace" || e.key === "Delete") acao("corrige");
      else if (e.key.toLowerCase() === "b") acao("branco");
    };
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [acao]);

  const reiniciar = () => {
    urna.reiniciar();
    api?.limpar();
    setCedula(novaCedula());
    setEnvio("idle");
    refresh();
  };

  return (
    <div className="mx-auto grid max-w-6xl gap-6 lg:grid-cols-[1fr_340px]">
      {/* Corpo da urna */}
      <div className="grid gap-4 rounded-2xl bg-urna-body p-4 shadow-xl sm:p-6 md:grid-cols-[1fr_260px]">
        {/* Tela */}
        <div
          className="relative min-h-[340px] rounded-lg border-4 border-urna-key/70 bg-urna-screen p-5 font-mono text-urna-key"
          role="region"
          aria-live="polite"
          aria-label="Tela da urna"
        >
          {estado.fase === "fim" ? (
            <div className="flex h-full flex-col items-center justify-center gap-4 text-center">
              <p className="font-display text-7xl font-extrabold tracking-widest">FIM</p>
              <p className="text-lg font-bold">Sua votação educativa foi concluída!</p>
            </div>
          ) : (
            <>
              <p className="text-xs uppercase">Seu voto para</p>
              <p className="font-display text-3xl font-extrabold">{cargo?.nome}</p>
              <p className="text-xs opacity-70">Etapa {estado.etapa + 1} de {urna.getEleicao().totalEtapas} · sistema {cargo?.sistema.toLowerCase()}</p>

              {estado.branco ? (
                <p className="mt-10 text-center font-display text-4xl font-extrabold">VOTO EM BRANCO</p>
              ) : (
                <div className="mt-6 flex items-end gap-6">
                  <div>
                    <p className="text-sm font-bold">Número:</p>
                    <div className="mt-1 flex gap-2" data-testid="digitos">
                      {Array.from({ length: cargo?.digitos ?? 0 }).map((_, i) => (
                        <span
                          key={i}
                          className={cn(
                            "grid h-14 w-11 place-items-center rounded border-2 border-urna-key text-3xl font-bold",
                            i === estado.digitado.length && "animate-pulse bg-urna-key/10",
                          )}
                        >
                          {estado.digitado[i] ?? ""}
                        </span>
                      ))}
                    </div>
                  </div>
                  {previa.candidato && (
                    <div className="grid h-24 w-20 place-items-center rounded border-2 border-urna-key bg-card text-5xl" aria-hidden>
                      {previa.candidato.avatar}
                    </div>
                  )}
                </div>
              )}

              {previa.candidato && (
                <div className="mt-4 text-lg">
                  <p>Nome: <strong>{previa.candidato.nome}</strong></p>
                  <p>Partido: <strong>{previa.candidato.siglaPartido}</strong> — {previa.candidato.partido}</p>
                </div>
              )}
              {!previa.candidato && previa.partido && (
                <div className="mt-4 text-lg">
                  <p>Partido: <strong>{previa.partido.sigla}</strong> — {previa.partido.nome}</p>
                </div>
              )}
              {previa.tipo === "legenda" && (
                <div className="mt-4">
                  {estado.fase === "votando" && estado.digitado.length === cargo?.digitos && <p className="font-bold">NÚMERO ERRADO</p>}
                  <p className="font-display text-4xl font-extrabold">VOTO DE LEGENDA</p>
                </div>
              )}
              {previa.tipo === "nulo" && (
                <div className="mt-4">
                  <p className="font-bold">NÚMERO ERRADO</p>
                  <p className="font-display text-4xl font-extrabold">VOTO NULO</p>
                </div>
              )}
              {previa.tipo === "incompleto" && (
                <p className="mt-4 text-sm">Digite os {cargo?.digitos} dígitos para continuar.</p>
              )}

              {urna.podeConfirmar() && (
                <div className="absolute inset-x-0 bottom-0 border-t-2 border-urna-key/60 px-5 py-2 text-xs">
                  Aperte a tecla: <strong>VERDE</strong> para CONFIRMAR este voto · <strong>LARANJA</strong> para REINICIAR este voto
                </div>
              )}
            </>
          )}
        </div>

        {/* Teclado */}
        <div className="rounded-lg bg-urna-key p-4" aria-label="Teclado da urna">
          <div className="grid grid-cols-3 gap-2">
            {["1", "2", "3", "4", "5", "6", "7", "8", "9"].map((n) => (
              <Tecla key={n} onClick={() => acao(n)}>{n}</Tecla>
            ))}
            <span />
            <Tecla onClick={() => acao("0")}>0</Tecla>
            <span />
          </div>
          <div className="mt-4 grid grid-cols-3 gap-2">
            <button onClick={() => acao("branco")} className="rounded-md bg-urna-branco py-4 text-xs font-extrabold text-urna-key shadow-[0_4px_0_rgba(0,0,0,0.4)] active:translate-y-1 active:shadow-none sm:text-sm">BRANCO</button>
            <button onClick={() => acao("corrige")} className="rounded-md bg-urna-corrige py-4 text-xs font-extrabold text-urna-key shadow-[0_4px_0_rgba(0,0,0,0.4)] active:translate-y-1 active:shadow-none sm:text-sm">CORRIGE</button>
            <button onClick={() => acao("confirma")} className="rounded-md bg-urna-confirma py-5 text-xs font-extrabold text-urna-key-foreground shadow-[0_4px_0_rgba(0,0,0,0.4)] active:translate-y-1 active:shadow-none sm:text-sm">CONFIRMA</button>
          </div>
        </div>
      </div>

      {/* Painel lateral */}
      <aside className="flex flex-col gap-4">
        {catalogo === "carregando" && <p role="status" className="text-sm text-muted-foreground">Carregando candidatos do servidor Java…</p>}
        {catalogo === "erro" && <p role="alert" className="text-sm text-destructive">Não foi possível carregar os candidatos. Verifique a conexão e recarregue a página; nenhuma votação será enviada.</p>}
        {catalogo === "demo" && <p className="text-sm text-muted-foreground">Modo demonstração: servidor Java não configurado; dados somente neste dispositivo.</p>}
        {estado.fase === "fim" ? (
          <div className="rounded-xl border border-border bg-card p-5">
            <StatusEnvio envio={envio} onRetry={enviar} />
            <button onClick={reiniciar} className="mt-4 inline-flex w-full items-center justify-center gap-2 rounded-md bg-primary px-4 py-3 font-bold text-primary-foreground">
              <RotateCcw className="h-4 w-4" /> Nova simulação
            </button>
          </div>
        ) : (
          <div className="rounded-xl border border-border bg-card p-5">
            <h2 className="font-display text-lg font-extrabold">Como votar</h2>
            <ol className="mt-3 list-decimal space-y-1 pl-5 text-sm">
              <li>Digite o número do candidato ({cargo?.digitos} dígitos).</li>
              <li>Confira nome e partido na tela.</li>
              <li><strong>CONFIRMA</strong> registra; <strong>CORRIGE</strong> apaga.</li>
              <li><strong>BRANCO</strong> (com a tela vazia) vota em branco.</li>
              {cargo?.aceitaVotoLegenda && (
                <li>Só os 2 números do partido (ou número de candidato errado de partido existente) = voto de <strong>legenda</strong>.</li>
              )}
              <li>Número sem candidato{cargo?.aceitaVotoLegenda ? " nem partido" : ""} vira voto <strong>nulo</strong>.</li>
            </ol>
            <p className="mt-3 text-xs text-muted-foreground">Teclado físico: números, Enter = confirma, Backspace = corrige, B = branco.</p>
          </div>
        )}
        {cargo && estado.fase === "votando" && (
          <div className="rounded-xl border border-border bg-card p-5">
            <h2 className="font-display text-lg font-extrabold">Candidatos fictícios</h2>
            <ul className="mt-2 space-y-1 text-sm">
              {cargo.listarCandidatos().map((c) => (
                <li key={c.id} className="flex justify-between gap-2">
                  <span>{c.avatar} {c.nome} <span className="text-muted-foreground">({c.siglaPartido})</span></span>
                  <span className="font-mono font-bold">{c.numero}</span>
                </li>
              ))}
            </ul>
          </div>
        )}
        <button onClick={() => setSom(!som)} className="inline-flex items-center gap-2 self-start rounded-md border border-border bg-card px-3 py-2 text-sm font-bold" aria-pressed={som}>
          {som ? <Volume2 className="h-4 w-4" /> : <VolumeX className="h-4 w-4" />} Som {som ? "ligado" : "desligado"}
        </button>
        <p className="text-xs text-muted-foreground">Voto anônimo: nenhum nome, CPF ou título é solicitado.</p>
      </aside>
    </div>
  );
}

function Tecla({ children, onClick }: { children: React.ReactNode; onClick: () => void }) {
  return (
    <button
      onClick={onClick}
      className="rounded-md bg-urna-key py-4 font-mono text-2xl font-bold text-urna-key-foreground shadow-[0_4px_0_rgba(0,0,0,0.6)] ring-1 ring-urna-key-foreground/20 transition active:translate-y-1 active:shadow-none"
    >
      {children}
    </button>
  );
}

function StatusEnvio({ envio, onRetry }: { envio: "idle" | "enviando" | ResultadoEnvio; onRetry: () => void }) {
  if (envio === "idle" || envio === "enviando")
    return <p className="flex items-center gap-2 font-bold"><Loader2 className="h-4 w-4 animate-spin" /> Registrando votação…</p>;
  if (!envio.ok)
    return (
      <div className="text-destructive">
        <p className="flex items-center gap-2 font-bold"><WifiOff className="h-4 w-4" /> Sua votação NÃO foi registrada.</p>
        <p className="text-sm">{envio.erro}</p>
        <button onClick={onRetry} className="mt-2 rounded-md border border-destructive px-3 py-1 text-sm font-bold">Tentar novamente</button>
      </div>
    );
  return (
    <div>
      <p className="flex items-center gap-2 font-bold text-secondary"><CheckCircle2 className="h-5 w-5" /> {envio.nuvem ? "Votação registrada na nuvem." : "Votação registrada em demonstração."}</p>
      {!envio.nuvem && (
        <p className="mt-1 text-sm text-muted-foreground">Registro fora da nuvem: armazenamento local ou emulador de desenvolvimento.</p>
      )}
    </div>
  );
}
