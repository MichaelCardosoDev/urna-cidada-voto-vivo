package br.edu.urnacidada.controller;

import br.edu.urnacidada.client.ApiClient;
import br.edu.urnacidada.domain.*;
import java.io.IOException;
import java.util.*;

/** Apresentação delega classificação ao domínio compartilhado; API é autoridade final. */
public final class VotacaoController {
    private final UrnaEletronica urna;
    private final List<ApiClient.EscolhaEnvio> envio = new ArrayList<>();
    private String idCedula = UUID.randomUUID().toString();
    public VotacaoController(Eleicao eleicao) { urna = new UrnaEletronica(eleicao); }
    public UrnaEletronica urna() { return urna; }
    public String idCedula() { return idCedula; }
    public List<ApiClient.EscolhaEnvio> escolhas() { return List.copyOf(envio); }
    public void digitar(String digito) { urna.digitar(digito); }
    public void corrigir() { urna.corrigir(); }
    public void branco() { urna.branco(); }
    public boolean confirmar() {
        String digitado = urna.getEstado().digitado();
        var escolha = urna.confirmar();
        if (escolha.isEmpty()) return false;
        var e = escolha.get();
        // O domínio não persiste número nulo; API precisa da entrada original para revalidá-lo.
        envio.add(new ApiClient.EscolhaEnvio(e.cargoId(), e.tipo(), e.tipo() == TipoVoto.BRANCO ? null : digitado));
        return true;
    }
    public ApiClient.Recibo enviar(ApiClient api) throws IOException, InterruptedException {
        if (urna.getEstado().fase() != UrnaEletronica.Fase.FIM) throw new IllegalStateException("Conclua os dois cargos.");
        return api.finalizar(idCedula, escolhas());
    }
    public void novaSimulacao() { urna.reiniciar(); envio.clear(); idCedula = UUID.randomUUID().toString(); }
}