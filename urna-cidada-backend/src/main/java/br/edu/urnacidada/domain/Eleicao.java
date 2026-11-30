package br.edu.urnacidada.domain;

import java.util.List;

/** Composição de cargos; preserva a ordem e impede alterações externas na lista. */
public final class Eleicao {
    private final String titulo;
    private final List<Cargo> cargos;

    public Eleicao(String titulo, List<Cargo> cargos) {
        this.titulo = Candidato.textoObrigatorio(titulo, "titulo");
        if (cargos == null || cargos.isEmpty()) throw new IllegalArgumentException("A eleição precisa de cargos.");
        this.cargos = List.copyOf(cargos);
        if (this.cargos.stream().map(Cargo::getId).distinct().count() != this.cargos.size()) {
            throw new IllegalArgumentException("Cargo duplicado.");
        }
        // Um partido tem o mesmo número em todos os cargos, como na urna real.
        List<Partido> partidos = this.cargos.stream().flatMap(c -> c.listarPartidos().stream()).distinct().toList();
        for (Partido a : partidos) for (Partido b : partidos) {
            if (a.numero().equals(b.numero()) != a.sigla().equals(b.sigla())) {
                throw new IllegalArgumentException("Partido com números diferentes entre cargos: " + a.sigla() + "/" + b.sigla());
            }
        }
    }

    public String getTitulo() { return titulo; }
    public List<Cargo> getCargos() { return cargos; }
    public Cargo getCargo(int etapa) { return cargos.get(etapa); }
    public int getTotalEtapas() { return cargos.size(); }
}