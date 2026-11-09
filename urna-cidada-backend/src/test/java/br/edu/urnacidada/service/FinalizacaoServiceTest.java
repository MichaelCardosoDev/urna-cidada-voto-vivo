package br.edu.urnacidada.service;

import br.edu.urnacidada.api.*;
import br.edu.urnacidada.config.EleicaoConfig;
import br.edu.urnacidada.domain.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FinalizacaoServiceTest {
    @Test void confirmaBrancoENuloSemPersistirNumeroNulo() throws Exception {
        var repo = mock(RepositorioVotos.class);
        var service = new FinalizacaoService(new EleicaoConfig().eleicao(), repo);
        service.finalizar(new VotacaoRequest("id-1", List.of(
                new VotacaoRequest.Escolha("deputado-federal", TipoVoto.BRANCO, null),
                new VotacaoRequest.Escolha("presidente", TipoVoto.NULO, "99"))));
        verify(repo).registrarCedula("id-1", List.of(new EscolhaRegistrada("deputado-federal", TipoVoto.BRANCO, null),
                new EscolhaRegistrada("presidente", TipoVoto.NULO, null)));
    }
    @Test void rejeitaNuloComNumeroDeCandidatoValido() {
        var repo = mock(RepositorioVotos.class);
        assertThrows(IllegalArgumentException.class, () -> new FinalizacaoService(new EleicaoConfig().eleicao(), repo)
                .finalizar(new VotacaoRequest("id-1", List.of(
                        new VotacaoRequest.Escolha("deputado-federal", TipoVoto.NULO, "1234"),
                        new VotacaoRequest.Escolha("presidente", TipoVoto.BRANCO, null)))));
        verifyNoInteractions(repo);
    }
    @Test void rejeitaDigitosExtrasSemTruncar() {
        var repo = mock(RepositorioVotos.class);
        assertThrows(IllegalArgumentException.class, () -> new FinalizacaoService(new EleicaoConfig().eleicao(), repo)
                .finalizar(new VotacaoRequest("id-1", List.of(
                        new VotacaoRequest.Escolha("deputado-federal", TipoVoto.VALIDO, "123499"),
                        new VotacaoRequest.Escolha("presidente", TipoVoto.BRANCO, null)))));
        verifyNoInteractions(repo);
    }
}