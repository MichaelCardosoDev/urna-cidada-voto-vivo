/**
 * Modelo de domínio da URNA CIDADÃ (POO).
 * Cada classe tem equivalente direto em Java (ver docs/ARQUITETURA.md).
 */

export type TipoVoto = "valido" | "branco" | "nulo";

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

  adicionarCandidato(c: Candidato) {
    if (c.numero.length !== this.digitos) throw new Error(`Número inválido para ${this.nome}`);
    if (this.candidatos.some((x) => x.numero === c.numero)) throw new Error("Número duplicado");
    this.candidatos.push(c);
  }
  listarCandidatos(): readonly Candidato[] { return this.candidatos.filter((c) => c.ativo); }
  buscarPorNumero(numero: string): Candidato | undefined {
    return this.listarCandidatos().find((c) => c.numero === numero);
  }
  numeroValido(numero: string) { return /^\d+$/.test(numero) && numero.length === this.digitos; }
}

/** Herança + polimorfismo. */
export class CargoProporcional extends Cargo {
  get digitos() { return 4; }
  get sistema() { return "Proporcional"; }
  descreverSistema() {
    return "As vagas são distribuídas conforme os votos recebidos por partidos e candidatos.";
  }
}

export class CargoMajoritario extends Cargo {
  get digitos() { return 2; }
  get sistema() { return "Majoritário"; }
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
  previa(): { tipo: TipoVoto | "incompleto" | "vazio"; candidato?: Candidato } {
    const cargo = this.cargoAtual();
    if (!cargo || this.estado.fase !== "votando") return { tipo: "vazio" };
    if (this.estado.branco) return { tipo: "branco" };
    const n = this.estado.digitado;
    if (n.length === 0) return { tipo: "vazio" };
    if (n.length < cargo.digitos) return { tipo: "incompleto" };
    const c = cargo.buscarPorNumero(n);
    return c ? { tipo: "valido", candidato: c } : { tipo: "nulo" };
  }

  podeConfirmar() {
    const t = this.previa().tipo;
    return t === "valido" || t === "branco" || t === "nulo";
  }

  /** Retorna a escolha confirmada ou null quando não há o que confirmar. */
  confirmar(): EscolhaRegistrada | null {
    if (this.estado.fase !== "votando" || !this.podeConfirmar()) return null;
    const cargo = this.cargoAtual()!;
    const p = this.previa();
    const escolha: EscolhaRegistrada =
      p.tipo === "valido"
        ? { cargoId: cargo.id, tipo: "valido", numero: this.estado.digitado }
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
