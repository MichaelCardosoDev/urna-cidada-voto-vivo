package br.edu.urnacidada.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Máquina de estados independente de tela, Swing, rede e persistência. */
public final class UrnaEletronica {
    public enum Fase { VOTANDO, FIM }
    public enum TipoPrevia { VAZIO, INCOMPLETO, VALIDO, LEGENDA, BRANCO, NULO }
    public record Estado(Fase fase, int etapa, String digitado, boolean branco) { }
    /** O partido aparece assim que os dois primeiros dígitos correspondem a um partido, como na urna real. */
    public record Previa(TipoPrevia tipo, Optional<Candidato> candidato, Optional<Partido> partido) {
        Previa(TipoPrevia tipo) { this(tipo, Optional.empty(), Optional.empty()); }
    }

    private final Eleicao eleicao;
    private Estado estado = new Estado(Fase.VOTANDO, 0, "", false);
    private final List<EscolhaRegistrada> escolhas = new ArrayList<>();

    public UrnaEletronica(Eleicao eleicao) { this.eleicao = Objects.requireNonNull(eleicao, "eleicao"); }
    public Estado getEstado() { return estado; }
    public Eleicao getEleicao() { return eleicao; }
    public List<EscolhaRegistrada> getEscolhas() { return List.copyOf(escolhas); }
    public Optional<Cargo> cargoAtual() {
        return estado.fase() == Fase.FIM ? Optional.empty() : Optional.of(eleicao.getCargo(estado.etapa()));
    }

    public void digitar(String digito) {
        if (estado.fase() == Fase.FIM || estado.branco() || digito == null || !digito.matches("[0-9]")) return;
        if (estado.digitado().length() >= eleicao.getCargo(estado.etapa()).getDigitos()) return;
        estado = new Estado(Fase.VOTANDO, estado.etapa(), estado.digitado() + digito, false);
    }

    public void corrigir() {
        if (estado.fase() == Fase.VOTANDO) estado = new Estado(Fase.VOTANDO, estado.etapa(), "", false);
    }

    public void branco() {
        if (estado.fase() == Fase.VOTANDO && estado.digitado().isEmpty()) {
            estado = new Estado(Fase.VOTANDO, estado.etapa(), "", true);
        }
    }

    public Previa previa() {
        if (estado.fase() == Fase.FIM) return new Previa(TipoPrevia.VAZIO);
        if (estado.branco()) return new Previa(TipoPrevia.BRANCO);
        String digitado = estado.digitado();
        if (digitado.isEmpty()) return new Previa(TipoPrevia.VAZIO);
        Cargo cargo = eleicao.getCargo(estado.etapa());
        Optional<Partido> partido = cargo.buscarPartido(digitado);
        if (digitado.length() < cargo.getDigitos()) {
            // Voto de legenda: só os dois dígitos do partido em cargo proporcional.
            boolean legenda = cargo.aceitaVotoLegenda() && partido.isPresent() && digitado.length() == Partido.DIGITOS;
            return new Previa(legenda ? TipoPrevia.LEGENDA : TipoPrevia.INCOMPLETO, Optional.empty(), partido);
        }
        Optional<Candidato> candidato = cargo.buscarPorNumero(digitado);
        if (candidato.isPresent()) return new Previa(TipoPrevia.VALIDO, candidato, partido);
        // Número de candidato errado com partido existente vai para a legenda (cargo proporcional).
        if (cargo.aceitaVotoLegenda() && partido.isPresent()) return new Previa(TipoPrevia.LEGENDA, Optional.empty(), partido);
        return new Previa(TipoPrevia.NULO);
    }

    public boolean podeConfirmar() {
        return switch (previa().tipo()) {
            case VALIDO, LEGENDA, BRANCO, NULO -> true;
            default -> false;
        };
    }

    public Optional<EscolhaRegistrada> confirmar() {
        if (!podeConfirmar()) return Optional.empty();
        Cargo cargo = eleicao.getCargo(estado.etapa());
        Previa previa = previa();
        EscolhaRegistrada escolha = switch (previa.tipo()) {
            case VALIDO -> new EscolhaRegistrada(cargo.getId(), TipoVoto.VALIDO, estado.digitado());
            case LEGENDA -> new EscolhaRegistrada(cargo.getId(), TipoVoto.LEGENDA, previa.partido().orElseThrow().numero());
            case BRANCO -> new EscolhaRegistrada(cargo.getId(), TipoVoto.BRANCO, null);
            case NULO -> new EscolhaRegistrada(cargo.getId(), TipoVoto.NULO, null);
            default -> throw new IllegalStateException("Prévia não confirmável.");
        };
        escolhas.add(escolha);
        int proxima = estado.etapa() + 1;
        estado = new Estado(proxima >= eleicao.getTotalEtapas() ? Fase.FIM : Fase.VOTANDO, proxima, "", false);
        return Optional.of(escolha);
    }

    public void reiniciar() {
        escolhas.clear();
        estado = new Estado(Fase.VOTANDO, 0, "", false);
    }
}