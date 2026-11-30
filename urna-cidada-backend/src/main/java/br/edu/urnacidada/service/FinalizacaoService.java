package br.edu.urnacidada.service;

import br.edu.urnacidada.api.*;
import br.edu.urnacidada.domain.*;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Reproduz entradas com a máquina de estados Java; não confia na classificação do cliente. */
@Service
public class FinalizacaoService {
    private final Eleicao eleicao;
    private final RepositorioVotos repositorio;
    public FinalizacaoService(Eleicao eleicao, RepositorioVotos repositorio) {
        this.eleicao = eleicao; this.repositorio = repositorio;
    }
    public VotacaoService.ResultadoEnvio finalizar(VotacaoRequest request) {
        if (request.escolhas().size() != eleicao.getTotalEtapas()) throw new IllegalArgumentException("Cédula incompleta.");
        UrnaEletronica urna = new UrnaEletronica(eleicao);
        for (VotacaoRequest.Escolha entrada : request.escolhas()) {
            Cargo cargo = urna.cargoAtual().orElseThrow();
            if (!cargo.getId().equals(entrada.cargoId())) throw new IllegalArgumentException("Ordem de cargos inválida.");
            if (entrada.tipo() == TipoVoto.BRANCO) {
                if (entrada.numero() != null) throw new IllegalArgumentException("Branco não deve conter número.");
                urna.branco();
            } else {
                if (!cargo.numeroConfirmavel(entrada.numero())) throw new IllegalArgumentException("Quantidade de dígitos inválida.");
                entrada.numero().chars().forEach(d -> urna.digitar(String.valueOf((char) d)));
            }
            EscolhaRegistrada confirmada = urna.confirmar().orElseThrow(() -> new IllegalArgumentException("Voto incompleto."));
            if (confirmada.tipo() != entrada.tipo()) throw new IllegalArgumentException("Classificação de voto incompatível com o domínio.");
        }
        // Serviço por cédula: evita cache singleton ilimitado; idempotência durável é do Firestore.
        var resultado = new VotacaoService(repositorio).enviar(request.idCedula(), urna);
        if (!resultado.ok()) throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, resultado.erro());
        return resultado;
    }
}