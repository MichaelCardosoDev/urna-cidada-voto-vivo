/**
 * Modelo de domínio da URNA CIDADÃ (POO).
 * Cada classe tem equivalente direto em Java (ver docs/ARQUITETURA.md).
 */

export type TipoVoto = "valido" | "legenda" | "branco" | "nulo";

/** Partido fictício: número = dois primeiros dígitos dos candidatos (como na urna real). */
export interface Partido { numero: string; nome: string; sigla: string }
export const DIGITOS_PARTIDO = 2;
const partidoDe = (c: Candidato): Partido =>
  ({ numero: c.numero.slice(0, DIGITOS_PARTIDO), nome: c.partido, sigla: c.siglaPartido });

/** Candidato fictício — encapsula seus dados (somente leitura). */
export class Candidato {
  constructor(
    private readonly _id: string,
    private readonly _nome: string,
    private readonly _numero: string,
    private readonly _cargoId: string,
    private readonly _partido: string,
    private readonly _siglaPartido: string,
    private readonly _avatar: string,
    private _ativo: boolean = true,
  ) {}
  get id() { return this._id; }
  get nome() { return this._nome; }
  get numero() { return this._numero; }
  get cargoId() { return this._cargoId; }
  get partido() { return this._partido; }
  get siglaPartido() { return this._siglaPartido; }
  get avatar() { return this._avatar; }
  get ativo() { return this._ativo; }
  desativar() { this._ativo = false; }
}

/** Abstração: todo cargo define quantos dígitos tem e como explica o sistema eleitoral. */
export abstract class Cargo {
  private readonly candidatos: Candidato[] = [];
  constructor(readonly id: string, readonly nome: string) {}

  abstract get digitos(): number;
  abstract get sistema(): string;
  abstract descreverSistema(): string;
  /** Só cargos proporcionais aceitam voto de legenda (voto apenas no partido). */
  abstract get aceitaVotoLegenda(): boolean;

  adicionarCandidato(c: Candidato) {
    if (c.numero.length !== this.digitos) throw new Error(`Número inválido para ${this.nome}`);
    if (this.candidatos.some((x) => x.numero === c.numero)) throw new Error("Número duplicado");
    const p = partidoDe(c);
    if (this.listarPartidos().some((x) => (x.numero === p.numero) !== (x.sigla === p.sigla)))
      throw new Error("Os dois primeiros dígitos devem ser o número do partido");
    this.candidatos.push(c);
  }
  listarCandidatos(): readonly Candidato[] { return this.candidatos.filter((c) => c.ativo); }
  listarPartidos(): Partido[] {
    const vistos = new Map<string, Partido>();
    this.candidatos.forEach((c) => { const p = partidoDe(c); if (!vistos.has(p.numero)) vistos.set(p.numero, p); });
    return [...vistos.values()];
  }
  buscarPartido(digitado: string): Partido | undefined {
    if (digitado.length < DIGITOS_PARTIDO) return undefined;
    return this.listarPartidos().find((p) => p.numero === digitado.slice(0, DIGITOS_PARTIDO));
  }
  buscarPorNumero(numero: string): Candidato | undefined {
    return this.listarCandidatos().find((c) => c.numero === numero);
  }
  numeroValido(numero: string) { return /^\d+$/.test(numero) && numero.length === this.digitos; }
}

/** Herança + polimorfismo. */
export class CargoProporcional extends Cargo {
  get digitos() { return 4; }
  get sistema() { return "Proporcional"; }
  get aceitaVotoLegenda() { return true; }
  descreverSistema() {
    return "As vagas são distribuídas conforme os votos recebidos por partidos e candidatos. " +
      "É possível votar só no partido (voto de legenda) digitando os dois primeiros números.";
  }
}

export class CargoMajoritario extends Cargo {
  get digitos() { return 2; }
  get sistema() { return "Majoritário"; }
  get aceitaVotoLegenda() { return false; }
  descreverSistema() {
    return "Vence quem obtiver a maioria dos votos válidos (podendo haver segundo turno).";
  }
}

export class Eleicao {
  constructor(readonly titulo: string, private readonly cargos: Cargo[]) {}
  getCargos(): readonly Cargo[] { return this.cargos; }
  getCargo(i: number) { return this.cargos[i]; }
  get totalEtapas() { return this.cargos.length; }
}

export interface EscolhaRegistrada {
  cargoId: string;
  tipo: TipoVoto;
  numero?: string;
}

export type EstadoUrna =
  | { fase: "votando"; etapa: number; digitado: string; branco: boolean }
  | { fase: "fim" };

/**
 * Máquina de estados da urna. Não sabe quem vota (anonimato) e
 * não persiste nada: entrega as escolhas ao ServicoVotacao.
 */
export class UrnaEletronica {
  private estado: EstadoUrna = { fase: "votando", etapa: 0, digitado: "", branco: false };
  private escolhas: EscolhaRegistrada[] = [];

  constructor(private readonly eleicao: Eleicao) {}

  getEstado(): EstadoUrna { return this.estado; }
  getEscolhas(): readonly EscolhaRegistrada[] { return this.escolhas; }
  getEleicao() { return this.eleicao; }
  cargoAtual(): Cargo | undefined {
    return this.estado.fase === "votando" ? this.eleicao.getCargo(this.estado.etapa) : undefined;
  }

  digitar(d: string) {
    const cargo = this.cargoAtual();
    if (!cargo || this.estado.fase !== "votando" || this.estado.branco) return;
    if (!/^\d$/.test(d) || this.estado.digitado.length >= cargo.digitos) return;
    this.estado = { ...this.estado, digitado: this.estado.digitado + d };
  }

  corrigir() {
    if (this.estado.fase !== "votando") return;
    this.estado = { ...this.estado, digitado: "", branco: false };
  }

  branco() {
    if (this.estado.fase !== "votando" || this.estado.digitado.length > 0) return;
    this.estado = { ...this.estado, branco: true };
  }

  /** Classificação do que está na tela agora. */
  previa(): { tipo: TipoVoto | "incompleto" | "vazio"; candidato?: Candidato; partido?: Partido } {
    const cargo = this.cargoAtual();
    if (!cargo || this.estado.fase !== "votando") return { tipo: "vazio" };
    if (this.estado.branco) return { tipo: "branco" };
    const n = this.estado.digitado;
    if (n.length === 0) return { tipo: "vazio" };
    const partido = cargo.buscarPartido(n);
    if (n.length < cargo.digitos) {
      const legenda = cargo.aceitaVotoLegenda && partido && n.length === DIGITOS_PARTIDO;
      return { tipo: legenda ? "legenda" : "incompleto", partido };
    }
    const c = cargo.buscarPorNumero(n);
    if (c) return { tipo: "valido", candidato: c, partido };
    if (cargo.aceitaVotoLegenda && partido) return { tipo: "legenda", partido };
    return { tipo: "nulo" };
  }

  podeConfirmar() {
    const t = this.previa().tipo;
    return t === "valido" || t === "legenda" || t === "branco" || t === "nulo";
  }

  /** Retorna a escolha confirmada ou null quando não há o que confirmar. */
  confirmar(): EscolhaRegistrada | null {
    if (this.estado.fase !== "votando" || !this.podeConfirmar()) return null;
    const cargo = this.cargoAtual()!;
    const p = this.previa();
    const escolha: EscolhaRegistrada =
      p.tipo === "valido"
        ? { cargoId: cargo.id, tipo: "valido", numero: this.estado.digitado }
        : p.tipo === "legenda"
          ? { cargoId: cargo.id, tipo: "legenda", numero: p.partido!.numero }
          : { cargoId: cargo.id, tipo: p.tipo as TipoVoto };
    this.escolhas.push(escolha);
    const prox = this.estado.etapa + 1;
    this.estado =
      prox >= this.eleicao.totalEtapas
        ? { fase: "fim" }
        : { fase: "votando", etapa: prox, digitado: "", branco: false };
    return escolha;
  }

  reiniciar() {
    this.estado = { fase: "votando", etapa: 0, digitado: "", branco: false };
    this.escolhas = [];
  }
}
