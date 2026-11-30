package br.edu.urnacidada.domain;

/** Cargo proporcional da simulação: Deputado Federal com quatro dígitos e voto de legenda. */
public final class CargoProporcional extends Cargo {
    public CargoProporcional(String id, String nome) { super(id, nome); }
    @Override public int getDigitos() { return 4; }
    @Override public String getSistema() { return "Proporcional"; }
    @Override public boolean aceitaVotoLegenda() { return true; }
    @Override public String descreverSistema() {
        return "As vagas são distribuídas conforme os votos recebidos por partidos e candidatos. "
                + "É possível votar só no partido (voto de legenda) digitando os dois primeiros números.";
    }
}
