package br.edu.urnacidada.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UrnaEletronicaTest {
    private UrnaEletronica urna;
    @BeforeEach void iniciar() { urna = new UrnaEletronica(EleicaoFixture.criar()); }

    @Test void iniciaNoDeputadoFederal() {
        assertEquals(UrnaEletronica.Fase.VOTANDO, urna.getEstado().fase());
        assertEquals(0, urna.getEstado().etapa());
        assertEquals("Deputado Federal", urna.cargoAtual().orElseThrow().getNome());
        assertEquals(4, urna.cargoAtual().orElseThrow().getDigitos());
    }
    @Test void votoVazioNaoPodeSerConfirmado() {
        assertFalse(urna.podeConfirmar());
        assertTrue(urna.confirmar().isEmpty());
        assertTrue(urna.getEscolhas().isEmpty());
    }
    @Test void votoIncompletoNaoAvancaCargo() {
        EleicaoFixture.digitar(urna, "123");
        assertEquals(UrnaEletronica.TipoPrevia.INCOMPLETO, urna.previa().tipo());
        assertEquals("PHF", urna.previa().partido().orElseThrow().sigla());
        assertTrue(urna.confirmar().isEmpty());
        assertEquals(0, urna.getEstado().etapa());
    }
    @Test void reconheceCandidatoEIgnoraDigitosExtras() {
        EleicaoFixture.digitar(urna, "123499");
        assertEquals("1234", urna.getEstado().digitado());
        assertEquals(UrnaEletronica.TipoPrevia.VALIDO, urna.previa().tipo());
        assertEquals("Aurora Ventania", urna.previa().candidato().orElseThrow().getNome());
    }
    @Test void ignoraEntradaNaoNumericaOuMultiplosDigitos() {
        urna.digitar("a"); urna.digitar("12"); urna.digitar(null);
        assertEquals("", urna.getEstado().digitado());
    }
    @Test void confirmaValidoEAvancaParaPresidenteComTelaLimpa() {
        EleicaoFixture.digitar(urna, "1234");
        EscolhaRegistrada voto = urna.confirmar().orElseThrow();
        assertEquals(TipoVoto.VALIDO, voto.tipo());
        assertEquals("1234", voto.numero());
        assertEquals("dep", voto.cargoId());
        assertEquals("Presidente", urna.cargoAtual().orElseThrow().getNome());
        assertEquals(2, urna.cargoAtual().orElseThrow().getDigitos());
        assertEquals("", urna.getEstado().digitado());
        assertFalse(urna.getEstado().branco());
    }
    @Test void brancoConfirmadoNaoArmazenaNumero() {
        urna.branco();
        urna.digitar("1");
        assertEquals(UrnaEletronica.TipoPrevia.BRANCO, urna.previa().tipo());
        EscolhaRegistrada voto = urna.confirmar().orElseThrow();
        assertEquals(TipoVoto.BRANCO, voto.tipo());
        assertNull(voto.numero());
        assertEquals(1, urna.getEstado().etapa());
    }
    @Test void brancoNaoSubstituiNumeroJaDigitado() {
        urna.digitar("1"); urna.branco();
        assertFalse(urna.getEstado().branco());
        assertEquals("1", urna.getEstado().digitado());
    }
    @Test void numeroInexistenteViraNuloSemGuardarNumero() {
        EleicaoFixture.digitar(urna, "9999");
        assertEquals(UrnaEletronica.TipoPrevia.NULO, urna.previa().tipo());
        EscolhaRegistrada voto = urna.confirmar().orElseThrow();
        assertEquals(TipoVoto.NULO, voto.tipo());
        assertNull(voto.numero());
    }
    @Test void candidatoInativoDoProporcionalVaiParaLegendaDoPartido() {
        urna.getEleicao().getCargo(0).buscarPorNumero("1234").orElseThrow().desativar();
        EleicaoFixture.digitar(urna, "1234");
        EscolhaRegistrada voto = urna.confirmar().orElseThrow();
        assertEquals(TipoVoto.LEGENDA, voto.tipo());
        assertEquals("12", voto.numero());
    }
    @Test void doisDigitosDoPartidoNoProporcionalSaoVotoDeLegenda() {
        EleicaoFixture.digitar(urna, "12");
        var previa = urna.previa();
        assertEquals(UrnaEletronica.TipoPrevia.LEGENDA, previa.tipo());
        assertEquals("PHF", previa.partido().orElseThrow().sigla());
        assertTrue(previa.candidato().isEmpty());
        EscolhaRegistrada voto = urna.confirmar().orElseThrow();
        assertEquals(TipoVoto.LEGENDA, voto.tipo());
        assertEquals("12", voto.numero());
        assertEquals(1, urna.getEstado().etapa());
    }
    @Test void numeroDeCandidatoErradoComPartidoExistenteViraLegenda() {
        EleicaoFixture.digitar(urna, "1299");
        assertEquals(UrnaEletronica.TipoPrevia.LEGENDA, urna.previa().tipo());
        assertEquals("12", urna.confirmar().orElseThrow().numero());
    }
    @Test void doisDigitosDePartidoInexistenteNaoConfirmam() {
        EleicaoFixture.digitar(urna, "99");
        assertEquals(UrnaEletronica.TipoPrevia.INCOMPLETO, urna.previa().tipo());
        assertFalse(urna.podeConfirmar());
    }
    @Test void validoMostraCandidatoEPartido() {
        EleicaoFixture.digitar(urna, "1234");
        assertEquals("PHF", urna.previa().partido().orElseThrow().sigla());
    }
    @Test void majoritarioNaoTemVotoDeLegenda() {
        urna.branco(); urna.confirmar();
        EleicaoFixture.digitar(urna, "12"); // partido existe, mas sem candidato a Presidente
        assertEquals(UrnaEletronica.TipoPrevia.NULO, urna.previa().tipo());
        assertEquals(TipoVoto.NULO, urna.confirmar().orElseThrow().tipo());
    }
    @Test void corrigeLimpaNumero() {
        EleicaoFixture.digitar(urna, "1234"); urna.corrigir();
        assertEquals(UrnaEletronica.TipoPrevia.VAZIO, urna.previa().tipo());
        assertFalse(urna.podeConfirmar());
    }
    @Test void corrigeDesfazBranco() {
        urna.branco(); urna.corrigir();
        assertFalse(urna.getEstado().branco());
        assertEquals(UrnaEletronica.TipoPrevia.VAZIO, urna.previa().tipo());
    }
    @Test void finalizaSomenteDepoisDosDoisCargos() {
        urna.branco(); urna.confirmar();
        assertEquals(UrnaEletronica.Fase.VOTANDO, urna.getEstado().fase());
        EleicaoFixture.digitar(urna, "99"); urna.confirmar();
        assertEquals(UrnaEletronica.Fase.FIM, urna.getEstado().fase());
        assertTrue(urna.cargoAtual().isEmpty());
        assertEquals(2, urna.getEscolhas().size());
        assertEquals(TipoVoto.BRANCO, urna.getEscolhas().get(0).tipo());
        assertEquals(TipoVoto.NULO, urna.getEscolhas().get(1).tipo());
    }
    @Test void duplaConfirmacaoNaoRegistraOutroCargoSemEntrada() {
        EleicaoFixture.digitar(urna, "1234"); urna.confirmar();
        assertTrue(urna.confirmar().isEmpty());
        assertEquals(1, urna.getEscolhas().size());
    }
    @Test void depoisDoFimNaoAceitaNovasOperacoes() {
        urna = EleicaoFixture.concluida();
        urna.digitar("1"); urna.branco(); urna.corrigir();
        assertTrue(urna.confirmar().isEmpty());
        assertEquals(UrnaEletronica.Fase.FIM, urna.getEstado().fase());
        assertEquals(2, urna.getEscolhas().size());
    }
    @Test void reiniciarRemoveEscolhasERetornaAoPrimeiroCargo() {
        urna = EleicaoFixture.concluida(); urna.reiniciar();
        assertTrue(urna.getEscolhas().isEmpty());
        assertEquals(0, urna.getEstado().etapa());
        assertEquals(UrnaEletronica.Fase.VOTANDO, urna.getEstado().fase());
        assertEquals("", urna.getEstado().digitado());
    }
    @Test void escolhasExpostasSaoSnapshotImutavel() {
        urna.branco(); urna.confirmar();
        var snapshot = urna.getEscolhas();
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        urna.branco(); urna.confirmar();
        assertEquals(1, snapshot.size());
        assertEquals(2, urna.getEscolhas().size());
    }
}