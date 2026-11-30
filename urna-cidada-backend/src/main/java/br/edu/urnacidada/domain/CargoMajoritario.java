package br.edu.urnacidada.domain;

/** Cargo majoritário da simulação: Presidente com dois dígitos (o próprio número do partido). */
public final class CargoMajoritario extends Cargo {
    public CargoMajoritario(String id, String nome) { super(id, nome); }
    @Override public int getDigitos() { return 2; }
    @Override public String getSistema() { return "Majoritário"; }
    @Override public boolean aceitaVotoLegenda() { return false; }
    @Override public String descreverSistema() {
        return "Vence quem obtiver a maioria dos votos válidos (podendo haver segundo turno).";
    }
}
