package br.edu.urnacidada.domain;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EleicaoTest {
    @Test void exigeAoMenosUmCargo() {
        assertThrows(IllegalArgumentException.class, () -> new Eleicao("Teste", List.of()));
    }
    @Test void rejeitaCargosComIdentidadeDuplicada() {
        assertThrows(IllegalArgumentException.class, () -> new Eleicao("Teste", List.of(
                new CargoProporcional("igual", "Deputado Federal"), new CargoMajoritario("igual", "Presidente"))));
    }
    @Test void protegeOrdemDaListaRecebidaEDaListaExposta() {
        List<Cargo> cargos = new ArrayList<>(EleicaoFixture.criar().getCargos());
        Eleicao eleicao = new Eleicao("Teste", cargos);
        cargos.clear();
        assertEquals(2, eleicao.getTotalEtapas());
        assertEquals("Deputado Federal", eleicao.getCargo(0).getNome());
        assertEquals("Presidente", eleicao.getCargo(1).getNome());
        assertThrows(UnsupportedOperationException.class, () -> eleicao.getCargos().clear());
    }
}