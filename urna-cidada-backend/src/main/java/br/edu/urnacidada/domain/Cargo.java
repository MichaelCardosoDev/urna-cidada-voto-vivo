package br.edu.urnacidada.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Abstração de cargo; subclasses determinam dígitos, sistema e voto de legenda por polimorfismo. */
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

    /** Na urna real, apenas cargos proporcionais aceitam voto somente no partido (legenda). */
    public abstract boolean aceitaVotoLegenda();

    public final boolean numeroValido(String numero) {
        return numero != null && numero.matches("[0-9]{" + getDigitos() + "}");
    }

    /** Número que pode ser confirmado na urna: completo ou, se houver legenda, só o do partido. */
    public final boolean numeroConfirmavel(String numero) {
        return numeroValido(numero)
                || (aceitaVotoLegenda() && numero != null && numero.matches("[0-9]{" + Partido.DIGITOS + "}"));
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
        Partido novo = Partido.de(candidato);
        if (candidatos.stream().map(Partido::de).anyMatch(p -> p.numero().equals(novo.numero()) != p.sigla().equals(novo.sigla()))) {
            throw new IllegalArgumentException("Os dois primeiros dígitos devem ser o número do partido.");
        }
        candidatos.add(candidato);
    }

    public final List<Candidato> listarCandidatos() {
        return candidatos.stream().filter(Candidato::isAtivo).toList();
    }

    /** Partidos com candidatos cadastrados neste cargo (inclusive candidatos desativados). */
    public final List<Partido> listarPartidos() {
        return candidatos.stream().map(Partido::de).distinct().toList();
    }

    public final Optional<Candidato> buscarPorNumero(String numero) {
        return listarCandidatos().stream().filter(c -> c.getNumero().equals(numero)).findFirst();
    }

    /** Busca o partido pelos dois primeiros dígitos digitados. */
    public final Optional<Partido> buscarPartido(String digitado) {
        if (digitado == null || digitado.length() < Partido.DIGITOS) return Optional.empty();
        String numeroPartido = digitado.substring(0, Partido.DIGITOS);
        return listarPartidos().stream().filter(p -> p.numero().equals(numeroPartido)).findFirst();
    }
}
