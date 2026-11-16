export const classificacoes = ["Verdadeiro", "Falso", "Não verificado"] as const;

export const situacoes = [
  { texto: "Um post afirma que votos brancos são somados ao candidato mais votado.", correta: "Falso", explicacao: "Votos brancos não são transferidos." },
  { texto: "Você recebe um áudio sem autoria dizendo que o local de votação mudou.", correta: "Não verificado", explicacao: "O áudio sozinho não confirma a mudança. Consulte o local no Autoatendimento Eleitoral ou no e-Título." },
  { texto: "O TSE disponibiliza um simulador para praticar a votação.", correta: "Verdadeiro", explicacao: "A ferramenta está disponível no portal do TSE." },
] as const;

export const perguntas = [
  { texto: "Votos brancos ou nulos são transferidos a algum candidato?", opcoes: ["Sim, ao mais votado", "Não", "Não sei"], correta: 1, explicacao: "Brancos e nulos não contam como votos válidos e não são transferidos a nenhuma candidatura." },
  { texto: "Qual sistema é usado para eleger deputados federais?", opcoes: ["Majoritário", "Proporcional", "Não sei"], correta: 1, explicacao: "O sistema proporcional considera votos nas candidaturas e nas legendas dos partidos ou federações para distribuir as vagas." },
  { texto: "Uma deepfake pode imitar a voz de alguém?", opcoes: ["Sim", "Não, só altera imagens", "Não sei"], correta: 0, explicacao: "Deepfakes podem imitar tanto o rosto quanto a voz de uma pessoa." },
  { texto: "O que fazer ao receber uma mensagem sem fonte dizendo que seu local de votação mudou?", opcoes: ["Repassar para alertar", "Conferir no e-Título ou no Autoatendimento Eleitoral", "Não sei"], correta: 1, explicacao: "Confira no canal oficial antes de clicar em links ou compartilhar a mensagem." },
] as const;

export function respostasCompletas(respostas: readonly (number | null)[]) {
  return respostas.length === perguntas.length && respostas.every((r, i) => r !== null && Number.isInteger(r) && r >= 0 && r < perguntas[i].opcoes.length);
}

export function pontuar(respostas: readonly (number | null)[]) {
  return perguntas.reduce((total, pergunta, i) => total + (respostas[i] === pergunta.correta ? 1 : 0), 0);
}