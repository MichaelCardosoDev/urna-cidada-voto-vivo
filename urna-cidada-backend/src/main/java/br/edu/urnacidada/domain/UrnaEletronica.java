package br.edu.urnacidada.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Máquina de estados independente de tela, Swing, rede e persistência. */
public final class UrnaEletronica {
    public enum Fase { VOTANDO, FIM }
    public enum TipoPrevia { VAZIO, INCOMPLETO, VALIDO, BRANCO, NULO }
    public record Estado(Fase fase, int etapa, String digitado, boolean branco) { }
    public record Previa(TipoPrevia tipo, Optional<Candidato> candidato) { }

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
        if (estado.fase() == Fase.FIM) return new Previa(TipoPrevia.VAZIO, Optional.empty());
        if (estado.branco()) return new Previa(TipoPrevia.BRANCO, Optional.empty());
        if (estado.digitado().isEmpty()) return new Previa(TipoPrevia.VAZIO, Optional.empty());
        Cargo cargo = eleicao.getCargo(estado.etapa());
        if (estado.digitado().length() < cargo.getDigitos()) return new Previa(TipoPrevia.INCOMPLETO, Optional.empty());
        Optional<Candidato> candidato = cargo.buscarPorNumero(estado.digitado());
        return new Previa(candidato.isPresent() ? TipoPrevia.VALIDO : TipoPrevia.NULO, candidato);
    }

    public boolean podeConfirmar() {
        return switch (previa().tipo()) {
            case VALIDO, BRANCO, NULO -> true;
            default -> false;
        };
    }

    public Optional<EscolhaRegistrada> confirmar() {
        if (!podeConfirmar()) return Optional.empty();
        Cargo cargo = eleicao.getCargo(estado.etapa());
        TipoVoto tipo = switch (previa().tipo()) {
            case VALIDO -> TipoVoto.VALIDO;
            case BRANCO -> TipoVoto.BRANCO;
            case NULO -> TipoVoto.NULO;
            default -> throw new IllegalStateException("Prévia não confirmável.");
        };
        EscolhaRegistrada escolha = new EscolhaRegistrada(cargo.getId(), tipo,
                tipo == TipoVoto.VALIDO ? estado.digitado() : null);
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