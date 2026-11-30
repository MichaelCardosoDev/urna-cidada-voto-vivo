package br.edu.urnacidada.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CargoTest {
    @Test void proporcionalTemQuatroDigitos() {
        Cargo cargo = new CargoProporcional("dep", "Deputado Federal");
        assertEquals(4, cargo.getDigitos());
        assertEquals("Proporcional", cargo.getSistema());
        assertTrue(cargo.numeroValido("1234"));
        assertFalse(cargo.numeroValido("12"));
        assertFalse(cargo.numeroValido("12ab"));
    }
    @Test void majoritarioTemDoisDigitos() {
        Cargo cargo = new CargoMajoritario("pres", "Presidente");
        assertEquals(2, cargo.getDigitos());
        assertEquals("Majoritário", cargo.getSistema());
        assertTrue(cargo.numeroValido("12"));
        assertFalse(cargo.numeroValido("1234"));
    }
    @Test void rejeitaNumeroComQuantidadeIncorreta() {
        Cargo cargo = new CargoProporcional("dep", "Deputado Federal");
        assertThrows(IllegalArgumentException.class, () -> cargo.adicionarCandidato(candidato("a", "12", "dep")));
    }
    @Test void rejeitaCandidatoDeOutroCargo() {
        Cargo cargo = new CargoProporcional("dep", "Deputado Federal");
        assertThrows(IllegalArgumentException.class, () -> cargo.adicionarCandidato(candidato("a", "1234", "outro")));
    }
    @Test void rejeitaNumeroDuplicadoMesmoDesativado() {
        Cargo cargo = EleicaoFixture.criar().getCargo(0);
        cargo.buscarPorNumero("1234").orElseThrow().desativar();
        assertThrows(IllegalArgumentException.class, () -> cargo.adicionarCandidato(candidato("novo", "1234", "dep")));
    }
    @Test void naoListaNemEncontraCandidatoDesativado() {
        Cargo cargo = EleicaoFixture.criar().getCargo(0);
        cargo.buscarPorNumero("1234").orElseThrow().desativar();
        assertTrue(cargo.listarCandidatos().isEmpty());
        assertTrue(cargo.buscarPorNumero("1234").isEmpty());
    }
    @Test void listaDeCandidatosNaoPodeSerAlteradaExternamente() {
        Cargo cargo = EleicaoFixture.criar().getCargo(0);
        assertThrows(UnsupportedOperationException.class, () -> cargo.listarCandidatos().clear());
        assertEquals(1, cargo.listarCandidatos().size());
    }
    @Test void somenteProporcionalAceitaLegenda() {
        assertTrue(new CargoProporcional("dep", "Deputado Federal").aceitaVotoLegenda());
        assertFalse(new CargoMajoritario("pres", "Presidente").aceitaVotoLegenda());
        assertTrue(new CargoProporcional("dep", "Deputado Federal").numeroConfirmavel("12"));
        assertFalse(new CargoProporcional("dep", "Deputado Federal").numeroConfirmavel("123"));
    }
    @Test void doisPrimeirosDigitosSaoONumeroDoPartido() {
        Cargo cargo = EleicaoFixture.criar().getCargo(0); // 1234 = PHF
        assertThrows(IllegalArgumentException.class, () -> cargo.adicionarCandidato(
                new Candidato("x", "Outro", "1299", "dep", "Outro Partido", "OP")));
        assertThrows(IllegalArgumentException.class, () -> cargo.adicionarCandidato(
                new Candidato("y", "Outro", "7788", "dep", "Partido Horizonte Fictício", "PHF")));
        cargo.adicionarCandidato(new Candidato("z", "Colega", "1288", "dep", "Partido Horizonte Fictício", "PHF"));
        assertEquals(1, cargo.listarPartidos().size());
        assertEquals("12", cargo.buscarPartido("1288").orElseThrow().numero());
    }
    private Candidato candidato(String id, String numero, String cargo) {
        return new Candidato(id, "Candidato Fictício", numero, cargo, "Partido Fictício", "PF");
    }
}