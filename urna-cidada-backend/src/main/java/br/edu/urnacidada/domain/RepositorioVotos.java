package br.edu.urnacidada.domain;

import java.util.List;

/** Porta de persistência. Implementações devem gravar atomicamente e ser idempotentes
 * por idCedula, inclusive entre processos e após reinicialização. Nenhum banco é presumido. */
public interface RepositorioVotos {
    boolean isNuvem();
    void registrarCedula(String idCedula, List<EscolhaRegistrada> escolhas) throws Exception;
}