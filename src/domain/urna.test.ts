import { describe, expect, it } from "vitest";
import { criarEleicaoDemo } from "./dados";
import { UrnaEletronica } from "./modelo";
import { ServicoVotacao, type RepositorioVotos } from "./servico";

const nova = () => new UrnaEletronica(criarEleicaoDemo());
const digitar = (u: UrnaEletronica, s: string) => [...s].forEach((d) => u.digitar(d));

describe("Urna eletrônica", () => {
  it("inicia no cargo de Deputado Federal com 4 dígitos", () => {
    const u = nova();
    expect(u.cargoAtual()?.nome).toBe("Deputado Federal");
    expect(u.cargoAtual()?.digitos).toBe(4);
  });

  it("mostra o candidato ao digitar número válido e ignora dígitos extras", () => {
    const u = nova();
    digitar(u, "380199");
    expect(u.previa().candidato?.nome).toBe("Aurora Ventania");
    expect(u.previa().partido?.sigla).toBe("PAF");
  });

  it("dois números do partido no Deputado são voto de legenda", () => {
    const u = nova();
    digitar(u, "47");
    expect(u.previa().tipo).toBe("legenda");
    expect(u.confirmar()).toEqual({ cargoId: "deputado-federal", tipo: "legenda", numero: "47" });
  });

  it("número de candidato errado com partido existente vai para a legenda", () => {
    const u = nova();
    digitar(u, "3899");
    expect(u.confirmar()).toEqual({ cargoId: "deputado-federal", tipo: "legenda", numero: "38" });
  });

  it("Presidente não tem voto de legenda", () => {
    const u = nova();
    u.branco(); u.confirmar();
    digitar(u, "47");
    expect(u.previa().tipo).toBe("nulo");
  });

  it("CORRIGE limpa a escolha", () => {
    const u = nova();
    digitar(u, "12");
    u.corrigir();
    expect(u.previa().tipo).toBe("vazio");
  });

  it("não confirma número incompleto", () => {
    const u = nova();
    digitar(u, "381");
    expect(u.confirmar()).toBeNull();
  });

  it("confirma voto em branco e número inexistente como nulo, avançando entre os cargos até o FIM", () => {
    const u = nova();
    u.branco();
    expect(u.confirmar()).toEqual({ cargoId: "deputado-federal", tipo: "branco" });
    expect(u.cargoAtual()?.nome).toBe("Presidente");
    digitar(u, "99");
    expect(u.confirmar()).toEqual({ cargoId: "presidente", tipo: "nulo" });
    expect(u.getEstado().fase).toBe("fim");
    expect(u.confirmar()).toBeNull();
  });
});

describe("ServicoVotacao", () => {
  it("não registra a mesma cédula duas vezes", async () => {
    let n = 0;
    const repo: RepositorioVotos = { nuvem: true, registrarCedula: async () => { n++; }, obterTotais: async () => ({}) };
    const s = new ServicoVotacao(repo);
    await Promise.all([s.enviar("x", []), s.enviar("x", [])]);
    await s.enviar("x", []);
    expect(n).toBe(1);
  });

  it("informa falha quando o banco não responde", async () => {
    const repo: RepositorioVotos = { nuvem: true, registrarCedula: async () => { throw new Error("offline"); }, obterTotais: async () => ({}) };
    const r = await new ServicoVotacao(repo).enviar("y", []);
    expect(r).toEqual({ ok: false, erro: "offline" });
  });
});
