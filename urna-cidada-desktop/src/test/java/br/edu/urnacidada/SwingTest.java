package br.edu.urnacidada;

import br.edu.urnacidada.client.ApiClient;
import br.edu.urnacidada.domain.*;
import br.edu.urnacidada.view.*;
import javax.swing.*;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="desktop.gui", matches="true")
class SwingTest {
    ApiFixture fixture; UrnaFrame frame;
    java.util.concurrent.atomic.AtomicInteger sons = new java.util.concurrent.atomic.AtomicInteger();
    static <T> T edt(Callable<T> action) throws Exception { FutureTask<T> t = new FutureTask<>(action); SwingUtilities.invokeAndWait(t); return t.get(); }
    static void await(Callable<Boolean> check) throws Exception { long end = System.nanoTime() + 30_000_000_000L; while (!edt(check)) { if (System.nanoTime() > end) fail("Tempo de espera excedido"); Thread.sleep(40); } }
    @BeforeEach void open() throws Exception { fixture = new ApiFixture(); frame = edt(() -> { Tema.aplicar(); UrnaFrame f = new UrnaFrame(new ApiClient(fixture.url(), null), sons::incrementAndGet); f.setVisible(true); return f; }); }
    @AfterEach void close() throws Exception { edt(() -> { frame.dispose(); return null; }); fixture.close(); }
    void click(String name) throws Exception { edt(() -> { frame.botao(name).doClick(); return null; }); }
    void start() throws Exception { click("INICIAR"); await(() -> frame.controller() != null); }
    @Test void abreIniciaDigitaCorrigeBrancoNuloFimENova() throws Exception {
        assertTrue(edt(() -> frame.isShowing())); start();
        click("1"); click("2"); assertEquals("12", edt(() -> frame.controller().urna().getEstado().digitado())); click("CORRIGE");
        assertEquals("", edt(() -> frame.controller().urna().getEstado().digitado())); click("BRANCO"); click("CONFIRMA");
        assertEquals("presidente", edt(() -> frame.controller().urna().cargoAtual().orElseThrow().getId()));
        assertEquals(0, sons.get());
        click("9"); click("9"); assertEquals(UrnaEletronica.TipoPrevia.NULO, edt(() -> frame.controller().urna().previa().tipo())); click("CONFIRMA");
        await(() -> frame.mensagemRegistro().contains("EMULADOR")); assertEquals(1, fixture.posts.get());
        assertEquals(1, sons.get()); click("RETRY"); await(() -> frame.botao("NOVA").isEnabled()); assertEquals(1, sons.get());
        assertEquals(UrnaEletronica.Fase.FIM, edt(() -> frame.controller().urna().getEstado().fase())); click("NOVA");
        assertEquals(0, edt(() -> frame.controller().urna().getEstado().etapa()));
        click("BRANCO"); click("CONFIRMA"); assertEquals(1, sons.get()); click("BRANCO"); click("CONFIRMA"); await(() -> frame.botao("NOVA").isEnabled()); assertEquals(2, sons.get());
    }
    @Test void votoValidoENovaVotacaoAposFalhaSemFalsoSucesso() throws Exception {
        start(); for (String d : new String[]{"1","2","3","4"}) click(d);
        assertEquals("Aurora Ventania", edt(() -> frame.controller().urna().previa().candidato().orElseThrow().getNome()));
        click("CONFIRMA"); click("1"); click("1"); fixture.status = 503; click("CONFIRMA");
        await(() -> frame.mensagemRegistro().contains("falhou")); String first = fixture.ultimoEnvio;
        assertEquals(0, sons.get());
        fixture.status = 200; click("RETRY"); await(() -> frame.mensagemRegistro().contains("EMULADOR")); assertEquals(first, fixture.ultimoEnvio);
        click("NOVA"); assertTrue(edt(() -> frame.controller().escolhas().isEmpty()));
    }
}