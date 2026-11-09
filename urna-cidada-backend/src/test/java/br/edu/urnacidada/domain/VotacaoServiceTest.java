package br.edu.urnacidada.domain;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VotacaoServiceTest {
    /** Fake somente para testes, nunca selecionado pela aplicação. */
    private static final class RepositorioTeste implements RepositorioVotos {
        int chamadas;
        boolean falhar;
        boolean nuvem = true;
        String id;
        List<EscolhaRegistrada> escolhas;
        @Override public boolean isNuvem() { return nuvem; }
        @Override public void registrarCedula(String id, List<EscolhaRegistrada> escolhas) throws Exception {
            chamadas++;
            if (falhar) throw new Exception("Falha de conexão simulada");
            this.id = id;
            this.escolhas = List.copyOf(escolhas);
        }
    }
    @Test void registraCedulaCompletaAntesDeConfirmarSucesso() {
        var repo = new RepositorioTeste();
        var resultado = new VotacaoService(repo).enviar("cedula-1", EleicaoFixture.concluida());
        assertTrue(resultado.ok());
        assertTrue(resultado.nuvem());
        assertNull(resultado.erro());
        assertEquals("cedula-1", repo.id);
        assertEquals(2, repo.escolhas.size());
        assertEquals("1234", repo.escolhas.get(0).numero());
        assertEquals("12", repo.escolhas.get(1).numero());
    }
    @Test void naoEnviaVotacaoIncompleta() {
        var repo = new RepositorioTeste();
        assertFalse(new VotacaoService(repo).enviar("cedula-1", new UrnaEletronica(EleicaoFixture.criar())).ok());
        assertEquals(0, repo.chamadas);
    }
    @Test void confirmaMesmoIdApenasUmaVezNaMesmaInstancia() {
        var repo = new RepositorioTeste(); var service = new VotacaoService(repo);
        var urna = EleicaoFixture.concluida();
        assertTrue(service.enviar("cedula-1", urna).ok());
        assertTrue(service.enviar("cedula-1", urna).ok());
        assertEquals(1, repo.chamadas);
    }
    @Test void falhaNaoExibeSucessoNemGravacaoNaNuvem() {
        var repo = new RepositorioTeste(); repo.falhar = true;
        var resultado = new VotacaoService(repo).enviar("cedula-1", EleicaoFixture.concluida());
        assertFalse(resultado.ok());
        assertFalse(resultado.nuvem());
        assertNotNull(resultado.erro());
        assertNull(repo.escolhas);
    }
    @Test void permiteReenviarMesmoIdAposFalha() {
        var repo = new RepositorioTeste(); repo.falhar = true;
        var service = new VotacaoService(repo); var urna = EleicaoFixture.concluida();
        assertFalse(service.enviar("cedula-1", urna).ok());
        repo.falhar = false;
        assertTrue(service.enviar("cedula-1", urna).ok());
        assertEquals(2, repo.chamadas);
        assertEquals("cedula-1", repo.id);
    }
    @Test void repositorioNaoNuvemNuncaEhApresentadoComoNuvem() {
        var repo = new RepositorioTeste(); repo.nuvem = false;
        var resultado = new VotacaoService(repo).enviar("cedula-1", EleicaoFixture.concluida());
        assertTrue(resultado.ok());
        assertFalse(resultado.nuvem());
    }
    @Test void exigeIdentificadorDeCedula() {
        var repo = new RepositorioTeste();
        assertFalse(new VotacaoService(repo).enviar(" ", EleicaoFixture.concluida()).ok());
        assertEquals(0, repo.chamadas);
    }
}