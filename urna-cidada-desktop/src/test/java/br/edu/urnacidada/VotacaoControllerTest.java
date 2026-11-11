package br.edu.urnacidada;

import br.edu.urnacidada.client.ApiClient;
import br.edu.urnacidada.controller.VotacaoController;
import br.edu.urnacidada.domain.*;
import java.io.IOException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class VotacaoControllerTest {
    ApiFixture fixture; ApiClient api; VotacaoController c;
    @BeforeEach void setup() throws Exception { fixture = new ApiFixture(); api = new ApiClient(fixture.url(), null); c = new VotacaoController(api.carregarEleicao()); }
    @AfterEach void close() { fixture.close(); }
    void digits(String n) { n.chars().forEach(d -> c.digitar(String.valueOf((char)d))); }
    @Test void quatroEDoisDigitosComTransicaoEFinalizacao() {
        digits("123"); assertFalse(c.confirmar()); assertEquals(0, c.urna().getEstado().etapa());
        digits("4"); assertTrue(c.confirmar()); assertEquals("presidente", c.urna().cargoAtual().orElseThrow().getId());
        digits("1"); assertFalse(c.confirmar()); digits("1"); assertTrue(c.confirmar()); assertEquals(UrnaEletronica.Fase.FIM, c.urna().getEstado().fase());
        assertEquals(TipoVoto.VALIDO, c.escolhas().getFirst().tipo()); assertFalse(c.confirmar());
    }
    @Test void brancoENuloPreservamEntradaSomenteParaApi() {
        c.branco(); c.confirmar(); digits("99"); c.confirmar();
        assertEquals(TipoVoto.BRANCO, c.escolhas().get(0).tipo()); assertNull(c.escolhas().get(0).numero());
        assertEquals(TipoVoto.NULO, c.escolhas().get(1).tipo()); assertEquals("99", c.escolhas().get(1).numero()); assertNull(c.urna().getEscolhas().get(1).numero());
    }
    @Test void corrigeLimpaNumeroEBranco() {
        digits("12"); c.corrigir(); assertEquals("", c.urna().getEstado().digitado());
        c.branco(); c.corrigir(); assertEquals(UrnaEletronica.TipoPrevia.VAZIO, c.urna().previa().tipo());
    }
    @Test void repeticaoAposFalhaUsaMesmaCedula() throws Exception {
        c.branco(); c.confirmar(); c.branco(); c.confirmar(); String id = c.idCedula();
        fixture.status = 503; assertThrows(IOException.class, () -> c.enviar(api)); String anterior = fixture.ultimoEnvio;
        fixture.status = 200; assertFalse(c.enviar(api).nuvem()); assertEquals(anterior, fixture.ultimoEnvio); assertEquals(id, c.idCedula()); assertEquals(2, fixture.posts.get());
    }
    @Test void apiNaoConfirmaRespostaFalsaOuIncompleta() {
        c.branco(); c.confirmar(); c.branco(); c.confirmar(); fixture.resposta = "{\"ok\":false,\"nuvem\":true}";
        assertThrows(IOException.class, () -> c.enviar(api)); fixture.resposta = "{\"ok\":true}"; assertThrows(IOException.class, () -> c.enviar(api));
    }
    @Test void novaSimulacaoTemNovoIdSemEscolhas() {
        String id = c.idCedula(); c.branco(); c.confirmar(); c.branco(); c.confirmar(); c.novaSimulacao();
        assertNotEquals(id, c.idCedula()); assertEquals(0, c.escolhas().size()); assertEquals(0, c.urna().getEstado().etapa()); assertEquals(UrnaEletronica.Fase.VOTANDO, c.urna().getEstado().fase());
    }
    @Test void naoEnviaCedulaIncompleta() { assertThrows(IllegalStateException.class, () -> c.enviar(api)); assertEquals(0, fixture.posts.get()); }
    @Test void semBackendNaoHaCatalogoNemSucesso() throws Exception {
        fixture.close(); assertThrows(IOException.class, () -> api.carregarEleicao());
    }
    @Test void remotoExigeHttps() { assertThrows(IllegalArgumentException.class, () -> new ApiClient("http://example.com", null)); }
}