package br.edu.urnacidada.config;

import br.edu.urnacidada.domain.*;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Catálogo inicial fictício, compatível com a Fase 1; sem seed de banco na inicialização. */
@Configuration
public class EleicaoConfig {
    @Bean public Eleicao eleicao() {
        Cargo dep = new CargoProporcional("deputado-federal", "Deputado Federal");
        Cargo pres = new CargoMajoritario("presidente", "Presidente");
        dep.adicionarCandidato(new Candidato("d1", "Aurora Ventania", "1234", dep.getId(), "Partido das Árvores Falantes", "PAF"));
        dep.adicionarCandidato(new Candidato("d2", "Bento Cometa", "2580", dep.getId(), "Movimento Bicicleta Livre", "MBL-F"));
        dep.adicionarCandidato(new Candidato("d3", "Clara Maré", "3698", dep.getId(), "Liga dos Livros Abertos", "LLA"));
        dep.adicionarCandidato(new Candidato("d4", "Davi Girassol", "4545", dep.getId(), "União das Hortas Urbanas", "UHU"));
        pres.adicionarCandidato(new Candidato("p1", "Estela Horizonte", "11", pres.getId(), "Partido das Árvores Falantes", "PAF"));
        pres.adicionarCandidato(new Candidato("p2", "Fábio Lanterna", "22", pres.getId(), "Liga dos Livros Abertos", "LLA"));
        pres.adicionarCandidato(new Candidato("p3", "Gaia Constelação", "33", pres.getId(), "União das Hortas Urbanas", "UHU"));
        return new Eleicao("Simulação Educativa", List.of(dep, pres));
    }
}