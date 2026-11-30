package br.edu.urnacidada.domain;

import java.util.List;

final class EleicaoFixture {
    private EleicaoFixture() { }
    static Eleicao criar() {
        Cargo deputado = new CargoProporcional("dep", "Deputado Federal");
        deputado.adicionarCandidato(new Candidato("aurora", "Aurora Ventania", "1234", "dep", "Partido Horizonte Fictício", "PHF"));
        Cargo presidente = new CargoMajoritario("pres", "Presidente");
        presidente.adicionarCandidato(new Candidato("luz", "Luz Estelar", "56", "pres", "Partido Jardim Fictício", "PJF"));
        return new Eleicao("Eleição educativa fictícia", List.of(deputado, presidente));
    }
    static void digitar(UrnaEletronica urna, String numero) {
        numero.chars().forEach(d -> urna.digitar(String.valueOf((char) d)));
    }
    static UrnaEletronica concluida() {
        UrnaEletronica urna = new UrnaEletronica(criar());
        digitar(urna, "1234");
        urna.confirmar();
        digitar(urna, "56");
        urna.confirmar();
        return urna;
    }
}