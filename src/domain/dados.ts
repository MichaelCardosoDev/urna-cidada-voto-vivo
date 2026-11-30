import { Candidato, CargoMajoritario, CargoProporcional, Eleicao } from "./modelo";

/** Dados 100% fictícios, iguais ao catálogo Java (EleicaoConfig). Como na urna real, os dois
 * primeiros dígitos do Deputado são o número do partido e o Presidente usa o próprio número do
 * partido. Números e siglas não coincidem com partidos ou movimentos políticos reais. */
export function criarEleicaoDemo(): Eleicao {
  const dep = new CargoProporcional("deputado-federal", "Deputado Federal");
  const pres = new CargoMajoritario("presidente", "Presidente");

  [
    new Candidato("d1", "Aurora Ventania", "3801", dep.id, "Partido das Árvores Falantes", "PAF", "🌳"),
    new Candidato("d2", "Bento Cometa", "4702", dep.id, "Coletivo do Pedal Sonhador", "CPS", "🚲"),
    new Candidato("d3", "Clara Maré", "6203", dep.id, "Liga dos Livros Abertos", "LIVRO", "📚"),
    new Candidato("d4", "Davi Girassol", "8404", dep.id, "União das Hortas Urbanas", "UHU", "🌻"),
  ].forEach((c) => dep.adicionarCandidato(c));

  [
    new Candidato("p1", "Estela Horizonte", "38", pres.id, "Partido das Árvores Falantes", "PAF", "🌅"),
    new Candidato("p2", "Fábio Lanterna", "62", pres.id, "Liga dos Livros Abertos", "LIVRO", "🏮"),
    new Candidato("p3", "Gaia Constelação", "84", pres.id, "União das Hortas Urbanas", "UHU", "✨"),
  ].forEach((c) => pres.adicionarCandidato(c));

  return new Eleicao("Simulação Educativa", [dep, pres]);
}
