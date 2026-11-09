import { afterEach, describe, expect, it, vi } from "vitest";
import { RepositorioApi } from "./repositorio-api";
import { ServicoVotacao } from "./servico";

afterEach(() => vi.unstubAllGlobals());
describe("Persistência REST Java", () => {
  it("só anuncia nuvem após confirmação explícita", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(Response.json({ ok: true, nuvem: true })));
    const repo = new RepositorioApi("http://localhost:8081");
    expect(repo.nuvem).toBe(false);
    const result = await new ServicoVotacao(repo).enviar("id-1", [{ cargoId: "presidente", tipo: "branco" }]);
    expect(result).toEqual({ ok: true, nuvem: true });
  });
  it("não anuncia sucesso se o servidor retorna falha", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(Response.json({ ok: false, erro: "Falha de gravação" }, { status: 503 })));
    const result = await new ServicoVotacao(new RepositorioApi("http://localhost:8081")).enviar("id-1", []);
    expect(result.ok).toBe(false);
  });
  it("permite tentar novamente com o mesmo id após conexão falhar", async () => {
    const fetchMock = vi.fn().mockRejectedValueOnce(new TypeError("offline")).mockResolvedValueOnce(Response.json({ ok: true, nuvem: false }));
    vi.stubGlobal("fetch", fetchMock);
    const service = new ServicoVotacao(new RepositorioApi("http://localhost:8081"));
    expect((await service.enviar("id-1", [])).ok).toBe(false);
    expect(await service.enviar("id-1", [])).toEqual({ ok: true, nuvem: false });
    expect(JSON.parse(fetchMock.mock.calls[1]?.[1].body).idCedula).toBe("id-1");
  });
  it("resposta sem confirmação não é sucesso", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(Response.json({ status: "UP" })));
    expect((await new ServicoVotacao(new RepositorioApi("http://localhost:8081")).enviar("id-1", [])).ok).toBe(false);
  });
});