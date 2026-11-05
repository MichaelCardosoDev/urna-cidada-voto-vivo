import { Candidato, CargoMajoritario, CargoProporcional, Eleicao } from "./modelo";

/** Dados 100% fictícios. Qualquer semelhança com pessoas ou partidos reais é coincidência. */
export function criarEleicaoDemo(): Eleicao {
  const dep = new CargoProporcional("deputado-federal", "Deputado Federal");
  const pres = new CargoMajoritario("presidente", "Presidente");

  [
    new Candidato("d1", "Aurora Ventania", "1234", dep.id, "Partido das Árvores Falantes", "PAF", "🌳"),
    new Candidato("d2", "Bento Cometa", "2580", dep.id, "Movimento Bicicleta Livre", "MBL-F", "🚲"),
    new Candidato("d3", "Clara Maré", "3698", dep.id, "Liga dos Livros Abertos", "LLA", "📚"),
    new Candidato("d4", "Davi Girassol", "4545", dep.id, "União das Hortas Urbanas", "UHU", "🌻"),
  ].forEach((c) => dep.adicionarCandidato(c));

  [
    new Candidato("p1", "Estela Horizonte", "11", pres.id, "Partido das Árvores Falantes", "PAF", "🌅"),
    new Candidato("p2", "Fábio Lanterna", "22", pres.id, "Liga dos Livros Abertos", "LLA", "🏮"),
    new Candidato("p3", "Gaia Constelação", "33", pres.id, "União das Hortas Urbanas", "UHU", "✨"),
  ].forEach((c) => pres.adicionarCandidato(c));

  return new Eleicao("Simulação Educativa", [dep, pres]);
}
