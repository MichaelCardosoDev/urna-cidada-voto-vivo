package br.edu.urnacidada.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Abstração de cargo; subclasses determinam dígitos e sistema por polimorfismo. */
public abstract class Cargo {
    private final String id;
    private final String nome;
    private final List<Candidato> candidatos = new ArrayList<>();

    protected Cargo(String id, String nome) {
        this.id = Candidato.textoObrigatorio(id, "id");
        this.nome = Candidato.textoObrigatorio(nome, "nome");
    }

    public final String getId() { return id; }
    public final String getNome() { return nome; }
    public abstract int getDigitos();
    public abstract String getSistema();
    public abstract String descreverSistema();

    public final boolean numeroValido(String numero) {
        return numero != null && numero.matches("[0-9]{" + getDigitos() + "}");
    }

    public final void adicionarCandidato(Candidato candidato) {
        Objects.requireNonNull(candidato, "candidato");
        if (!id.equals(candidato.getCargoId()) || !numeroValido(candidato.getNumero())) {
            throw new IllegalArgumentException("Candidato incompatível com o cargo.");
        }
        if (candidatos.stream().anyMatch(c -> c.getNumero().equals(candidato.getNumero())
                || c.getId().equals(candidato.getId()))) {
            throw new IllegalArgumentException("Candidato ou número duplicado.");
        }
        candidatos.add(candidato);
    }

    public final List<Candidato> listarCandidatos() {
        return candidatos.stream().filter(Candidato::isAtivo).toList();
    }

    public final Optional<Candidato> buscarPorNumero(String numero) {
        return listarCandidatos().stream().filter(c -> c.getNumero().equals(numero)).findFirst();
    }
}