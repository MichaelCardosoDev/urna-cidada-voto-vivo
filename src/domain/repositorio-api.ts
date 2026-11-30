import { z } from "zod";
import { Candidato, CargoMajoritario, CargoProporcional, Eleicao, type EscolhaRegistrada } from "./modelo";
import type { RepositorioVotos } from "./servico";

const cargoSchema = z.object({ id: z.string(), nome: z.string(), digitos: z.number(), sistema: z.string() });
const candidatoSchema = z.object({ id: z.string(), nome: z.string(), numero: z.string(), cargoId: z.string(), partido: z.string(), siglaPartido: z.string() });

/** Cliente REST; classificação definitiva e gravação são responsabilidade do Java. */
export class RepositorioApi implements RepositorioVotos {
  nuvem = false;
  private numerosNulos = new Map<string, string>();
  constructor(private readonly baseUrl: string, private readonly tokenAppCheck?: () => Promise<string>) {}
  guardarNumeroNulo(cargoId: string, numero: string) { this.numerosNulos.set(cargoId, numero); }
  limpar() { this.numerosNulos.clear(); }
  private async request(path: string, init?: RequestInit): Promise<unknown> {
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 15000);
    try {
      const response = await fetch(`${this.baseUrl.replace(/\/$/, "")}${path}`, { ...init, signal: controller.signal });
      const data: unknown = await response.json();
      if (!response.ok) {
        const failure = z.object({ erro: z.string() }).safeParse(data);
        throw new Error(failure.success ? failure.data.erro : "A operação não foi confirmada pelo servidor.");
      }
      return data;
    } catch (error) {
      if (controller.signal.aborted) throw new Error("Tempo de espera esgotado. A gravação não foi confirmada; tente novamente com a mesma cédula.");
      if (error instanceof TypeError) throw new Error("Não foi possível conectar ao servidor Java. Verifique sua conexão e tente novamente.");
      throw error;
    } finally { clearTimeout(timer); }
  }
  async carregarEleicao(): Promise<Eleicao> {
    const [rawCargos, rawCandidatos] = await Promise.all([this.request("/api/cargos"), this.request("/api/candidatos")]);
    const cargos = z.array(cargoSchema).parse(rawCargos).map(c => {
      if (c.sistema === "Proporcional" && c.digitos === 4) return new CargoProporcional(c.id, c.nome);
      if (c.sistema === "Majoritário" && c.digitos === 2) return new CargoMajoritario(c.id, c.nome);
      throw new Error("Configuração de cargo incompatível com esta urna.");
    });
    for (const c of z.array(candidatoSchema).parse(rawCandidatos)) {
      const cargo = cargos.find(cargo => cargo.id === c.cargoId);
      if (!cargo) throw new Error("Catálogo de candidatos inválido.");
      cargo.adicionarCandidato(new Candidato(c.id, c.nome, c.numero, c.cargoId, c.partido, c.siglaPartido, "👤"));
    }
    return new Eleicao("Simulação Educativa", cargos);
  }
  async registrarCedula(idCedula: string, escolhas: readonly EscolhaRegistrada[], oficina?: string) {
    if (oficina) throw new Error("Oficinas ainda não estão disponíveis nesta API.");
    const token = this.tokenAppCheck ? await this.tokenAppCheck() : undefined;
    const headers: Record<string, string> = { "Content-Type": "application/json" };
    if (token) headers["X-Firebase-AppCheck"] = token;
    const response = await this.request("/api/votacoes/finalizar", {
      method: "POST", headers,
      body: JSON.stringify({ idCedula, escolhas: escolhas.map(e => ({ cargoId: e.cargoId, tipo: e.tipo.toUpperCase(),
        ...(e.tipo === "valido" || e.tipo === "legenda" ? { numero: e.numero } : e.tipo === "nulo" ? { numero: this.numerosNulos.get(e.cargoId) } : {}) })) }),
    });
    const result = z.object({ ok: z.literal(true), nuvem: z.boolean() }).safeParse(response);
    if (!result.success) throw new Error("O servidor não confirmou a gravação. Tente novamente.");
    this.nuvem = result.data.nuvem;
  }
  async obterTotais(): Promise<Record<string, number>> { throw new Error("Consulta de totais ainda não disponível nesta API."); }
}