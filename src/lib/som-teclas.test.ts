import { afterEach, describe, expect, it, vi } from "vitest";
import { criarSomTeclas } from "./som-teclas";

afterEach(() => vi.unstubAllGlobals());

describe("falhas de áudio das teclas", () => {
  it("não interrompe a ação quando AudioContext está indisponível", () => {
    vi.stubGlobal("AudioContext", undefined);
    const tocar = criarSomTeclas();
    expect(() => tocar("tecla")).not.toThrow();
    expect(() => tocar("confirma")).not.toThrow();
  });
  it("não interrompe a ação quando o dispositivo recusa a inicialização", () => {
    const tentativa = vi.fn(function () { throw new Error("NotAllowedError"); });
    vi.stubGlobal("AudioContext", tentativa);
    expect(() => criarSomTeclas()("tecla")).not.toThrow();
    expect(tentativa).toHaveBeenCalledTimes(1);
  });
  it("isola falhas ao criar o oscilador", () => {
    const oscilador = vi.fn(() => { throw new Error("Device unavailable"); });
    vi.stubGlobal("AudioContext", class {
      state = "running";
      currentTime = 0;
      createOscillator = oscilador;
    });
    expect(() => criarSomTeclas()("confirma")).not.toThrow();
    expect(oscilador).toHaveBeenCalledTimes(1);
  });
});