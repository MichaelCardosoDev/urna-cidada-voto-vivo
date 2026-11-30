package br.edu.urnacidada.config;

import br.edu.urnacidada.domain.*;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Catálogo fictício; sem seed de banco na inicialização.
 * Como na urna real, os dois primeiros dígitos do Deputado Federal são o número do partido
 * e o número do Presidente é o próprio número do partido. Números e siglas foram escolhidos
 * para não coincidir com partidos ou movimentos políticos reais (ação apartidária). */
@Configuration
public class EleicaoConfig {
    @Bean public Eleicao eleicao() {
        Cargo dep = new CargoProporcional("deputado-federal", "Deputado Federal");
        Cargo pres = new CargoMajoritario("presidente", "Presidente");
        dep.adicionarCandidato(new Candidato("d1", "Aurora Ventania", "3801", dep.getId(), "Partido das Árvores Falantes", "PAF"));
        dep.adicionarCandidato(new Candidato("d2", "Bento Cometa", "4702", dep.getId(), "Coletivo do Pedal Sonhador", "CPS"));
        dep.adicionarCandidato(new Candidato("d3", "Clara Maré", "6203", dep.getId(), "Liga dos Livros Abertos", "LIVRO"));
        dep.adicionarCandidato(new Candidato("d4", "Davi Girassol", "8404", dep.getId(), "União das Hortas Urbanas", "UHU"));
        pres.adicionarCandidato(new Candidato("p1", "Estela Horizonte", "38", pres.getId(), "Partido das Árvores Falantes", "PAF"));
        pres.adicionarCandidato(new Candidato("p2", "Fábio Lanterna", "62", pres.getId(), "Liga dos Livros Abertos", "LIVRO"));
        pres.adicionarCandidato(new Candidato("p3", "Gaia Constelação", "84", pres.getId(), "União das Hortas Urbanas", "UHU"));
        return new Eleicao("Simulação Educativa", List.of(dep, pres));
    }
}
