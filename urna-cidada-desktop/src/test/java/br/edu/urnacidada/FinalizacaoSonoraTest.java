package br.edu.urnacidada;

import br.edu.urnacidada.audio.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FinalizacaoSonoraTest {
    @Test void naoTocaEntreCargos() { var n = new AtomicInteger(); new FinalizacaoSonora(n::incrementAndGet).confirmar("a",false,true); assertEquals(0,n.get()); }
    @Test void naoTocaQuandoRegistroFalha() { var n = new AtomicInteger(); new FinalizacaoSonora(n::incrementAndGet).confirmar("a",true,false); assertEquals(0,n.get()); }
    @Test void tocaUmaVezPorCedulaENovamenteNaProxima() { var n = new AtomicInteger(); var s = new FinalizacaoSonora(n::incrementAndGet); s.confirmar("a",true,true); s.confirmar("a",true,true); assertEquals(1,n.get()); s.confirmar("b",true,true); assertEquals(2,n.get()); }
    @Test void falhaDoAudioNaoTravaNemRepete() { var n = new AtomicInteger(); var s = new FinalizacaoSonora(() -> { n.incrementAndGet(); throw new IllegalStateException(); }); assertDoesNotThrow(() -> s.confirmar("a",true,true)); s.confirmar("a",true,true); assertEquals(1,n.get()); }
    @Test void arquivoAusenteNaoBloqueiaThreadGrafica() { assertTimeout(java.time.Duration.ofSeconds(1), SomFinalizacao::tocar); }
}