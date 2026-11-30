# Roteiro de apresentação — 6 minutos

Antes: compilar, abrir emulador, backend e urna; testar uma cédula. Identificar verbalmente ambiente de testes ou Firebase real. Não abrir credenciais ou logs com tokens no projetor.

1. **0:00–0:45 — Problema e objetivo.** URNA CIDADÃ, trabalho de POO da UNIJORGE: compreender votação e desinformação, sem vínculo com a Justiça Eleitoral.
2. **0:45–1:30 — Arquitetura.** Mostrar Swing → API Spring Boot → domínio → Firestore. Java 21 em ambos os módulos; React apenas complementar. Mostrar que regras Java são reutilizadas pelo desktop e revalidadas no servidor.
3. **1:30–3:00 — Votação.** INICIAR; digitar 38 e mostrar o partido PAF (voto de legenda); CORRIGE; digitar 3801, mostrar Aurora Ventania fictícia e CONFIRMA. Presidente: BRANCO e CONFIRMA. FIM e confirmação do registro. Se emulador, dizer claramente que não é nuvem real.
4. **3:00–3:45 — Nova simulação.** NOVA; Deputado 9999 como NULO; Presidente 38 válido (mesmo número do partido PAF). Mostrar diferença entre concluir localmente e registrar no banco.
5. **3:45–4:45 — Quatro pilares.** Atributos privados em Candidato; Cargo abstrata; subclasses proporcional/majoritário; métodos polimórficos e interface RepositorioVotos. Explicar atomicidade e mesma cédula em repetição não incrementa novamente.
6. **4:45–5:30 — Educação digital.** Abrir página inicial e EDUCAÇÃO DIGITAL; contextualizar fake news, deepfakes, fonte/data/contexto e não compartilhar sem checar.
7. **5:30–6:00 — Testes e limites.** Mostrar evidências da validação e totais Firestore. Informar quais verificações Windows/Firebase real já foram feitas pelo apresentador e quais ainda faltam. Não declarar testes não executados.