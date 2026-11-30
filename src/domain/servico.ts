import type { EscolhaRegistrada } from "./modelo";

/** Contrato de persistência — implementações: Firebase (planejado) ou local de demonstração. */
export interface RepositorioVotos {
  readonly nuvem: boolean;
  /** Grava um envelope anônimo de cédula completa. Deve ser idempotente pelo id. */
  registrarCedula(idCedula: string, escolhas: readonly EscolhaRegistrada[], oficina?: string): Promise<void>;
  obterTotais(): Promise<Record<string, number>>;
}

export type ResultadoEnvio = { ok: true; nuvem: boolean } | { ok: false; erro: string };

/** Orquestra o envio garantindo que a mesma cédula não seja enviada duas vezes. */
export class ServicoVotacao {
  private enviadas = new Set<string>();
  private emAndamento = new Set<string>();

  constructor(private readonly repo: RepositorioVotos) {}

  async enviar(idCedula: string, escolhas: readonly EscolhaRegistrada[], oficina?: string): Promise<ResultadoEnvio> {
    if (this.enviadas.has(idCedula)) return { ok: true, nuvem: this.repo.nuvem };
    if (this.emAndamento.has(idCedula)) return { ok: false, erro: "Envio já em andamento." };
    this.emAndamento.add(idCedula);
    try {
      await this.repo.registrarCedula(idCedula, escolhas, oficina);
      this.enviadas.add(idCedula);
      return { ok: true, nuvem: this.repo.nuvem };
    } catch (e) {
      return { ok: false, erro: e instanceof Error ? e.message : "Falha desconhecida" };
    } finally {
      this.emAndamento.delete(idCedula);
    }
  }
}

/** Repositório local (somente este navegador). Usado até o banco em nuvem ser configurado. */
export class RepositorioLocal implements RepositorioVotos {
  readonly nuvem = false;
  private chave = "urna-cidada:totais";
  private chaveIds = "urna-cidada:cedulas";

  async registrarCedula(id: string, escolhas: readonly EscolhaRegistrada[]) {
    if (typeof localStorage === "undefined") throw new Error("Armazenamento indisponível");
    const ids: string[] = JSON.parse(localStorage.getItem(this.chaveIds) ?? "[]");
    if (ids.includes(id)) return;
    const totais = await this.obterTotais();
    for (const e of escolhas) {
      const k = `${e.cargoId}:${e.tipo === "valido" ? e.numero : e.tipo === "legenda" ? `legenda_${e.numero}` : e.tipo}`;
      totais[k] = (totais[k] ?? 0) + 1;
    }
    totais["simulacoes"] = (totais["simulacoes"] ?? 0) + 1;
    localStorage.setItem(this.chave, JSON.stringify(totais));
    localStorage.setItem(this.chaveIds, JSON.stringify([...ids, id].slice(-500)));
  }

  async obterTotais(): Promise<Record<string, number>> {
    if (typeof localStorage === "undefined") return {};
    return JSON.parse(localStorage.getItem(this.chave) ?? "{}");
  }
}
