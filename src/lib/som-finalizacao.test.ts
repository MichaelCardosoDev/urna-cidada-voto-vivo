import { describe, it, expect, vi } from "vitest";
import { FinalizacaoSonora } from "./som-finalizacao";

describe("som de finalização", () => {
  it("não toca entre cargos", () => { const play = vi.fn(); new FinalizacaoSonora(play).confirmar("a", false, true); expect(play).toHaveBeenCalledTimes(0); });
  it("não toca na falha", () => { const play = vi.fn(); new FinalizacaoSonora(play).confirmar("a", true, false); expect(play).toHaveBeenCalledTimes(0); });
  it("uma vez por cédula e novamente em nova simulação", () => { const play = vi.fn(); const s = new FinalizacaoSonora(play); s.confirmar("a", true, true); s.confirmar("a", true, true); expect(play).toHaveBeenCalledTimes(1); s.confirmar("b", true, true); expect(play).toHaveBeenCalledTimes(2); });
  it("recusa do navegador não rejeita a votação", async () => { const play = vi.fn().mockRejectedValue(new Error("NotAllowedError")); const s = new FinalizacaoSonora(play); expect(() => s.confirmar("a", true, true)).not.toThrow(); await Promise.resolve(); s.confirmar("a", true, true); expect(play).toHaveBeenCalledTimes(1); });
});