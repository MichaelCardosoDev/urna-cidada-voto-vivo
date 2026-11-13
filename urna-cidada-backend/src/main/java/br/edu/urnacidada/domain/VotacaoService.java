package br.edu.urnacidada.domain;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Orquestra cédulas completas. Não anuncia sucesso antes da confirmação do repositório.
 * A trava local não substitui a idempotência transacional do futuro adaptador Firebase. */
public final class VotacaoService {
    public record ResultadoEnvio(boolean ok, boolean nuvem, String erro) { }
    private final RepositorioVotos repositorio;
    private final Set<String> enviadas = new HashSet<>();

    public VotacaoService(RepositorioVotos repositorio) {
        this.repositorio = Objects.requireNonNull(repositorio, "repositorio");
    }

    public synchronized ResultadoEnvio enviar(String idCedula, UrnaEletronica urna) {
        if (idCedula == null || idCedula.isBlank()) return falha("Identificador de cédula obrigatório.");
        Objects.requireNonNull(urna, "urna");
        if (urna.getEstado().fase() != UrnaEletronica.Fase.FIM) return falha("Conclua todos os cargos antes de enviar.");
        if (enviadas.contains(idCedula)) return new ResultadoEnvio(true, repositorio.isNuvem(), null);
        List<EscolhaRegistrada> escolhas = urna.getEscolhas();
        try {
            repositorio.registrarCedula(idCedula, escolhas);
            enviadas.add(idCedula);
            return new ResultadoEnvio(true, repositorio.isNuvem(), null);
        } catch (Exception erro) {
            // Log técnico sem escolhas, números, identificador de cédula ou credenciais.
            Throwable causa = erro;
            while (causa.getCause() != null && causa.getCause() != causa) causa = causa.getCause();
            System.getLogger(VotacaoService.class.getName()).log(System.Logger.Level.WARNING,
                    "Registro recusado pelo repositório: " + erro.getClass().getSimpleName() + " / " + causa.getClass().getSimpleName());
            return falha("Sua votação não foi confirmada. Tente novamente com a mesma cédula.");
        }
    }

    private ResultadoEnvio falha(String erro) { return new ResultadoEnvio(false, false, erro); }
}