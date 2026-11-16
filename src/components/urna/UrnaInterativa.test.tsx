import { cleanup, fireEvent, render, screen } from "@testing-library/react";
import { afterEach, describe, expect, it, vi } from "vitest";
import { UrnaInterativa } from "./UrnaInterativa";

afterEach(() => { cleanup(); vi.restoreAllMocks(); });

describe("controles de teclado da urna", () => {
  it("preserva Enter para ativar o botão de som sem confirmar um voto", () => {
    render(<UrnaInterativa />);
    fireEvent.click(screen.getByRole("button", { name: "BRANCO" }));
    const som = screen.getByRole("button", { name: "Som ligado" });
    const evento = new KeyboardEvent("keydown", { key: "Enter", bubbles: true, cancelable: true });
    som.dispatchEvent(evento);
    expect(evento.defaultPrevented).toBe(false);
    expect(screen.getByText("Deputado Federal", { exact: true })).toBeInTheDocument();
  });

  it("mantém Enter fora de um controle como confirmação do voto", () => {
    render(<UrnaInterativa />);
    fireEvent.click(screen.getByRole("button", { name: "BRANCO" }));
    fireEvent.keyDown(window, { key: "Enter" });
    expect(screen.getByText("Presidente", { exact: true })).toBeInTheDocument();
  });
});