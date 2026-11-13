# Evidências de execução Java

Execução neste sandbox Linux: **13/11/2026 UTC**, JDK 21.0.12.1, Maven 3.9.12, tela virtual Xvfb, Firebase CLI 14.2.1, Firestore Emulator 1.19.8. As evidências atuais complementam o histórico em `urna-cidada-backend/VALIDACAO.md`.

## Resultado observado

- `mvn clean verify -Pgui`: BUILD SUCCESS (00:26:08 UTC). Backend: 52 testes; desktop: 9 testes de controlador/HTTP e 2 Swing. Integração desktop/emulador ignorada nessa execução; não contada como aprovada.
- Emulador iniciado por `firebase emulators:exec --config urna-cidada-backend/firebase.json --only firestore --project demo-urna-cidada`, com servidor Spring Boot separado em 8081 e `FIREBASE_APP_CHECK_REQUIRED=false` somente nesse ambiente de teste.
- `mvn verify -Pemulator`: BUILD SUCCESS (00:29:44 UTC): **52 testes backend + 6 integração emulador + 9 desktop** aprovados. Dois Swing e um desktop/emulador ignorados nesse perfil.
- `mvn verify -Pdesktop-integration`: BUILD SUCCESS (00:30:13 UTC): **52 testes backend + 12 desktop** aprovados; seis testes backend/emulador ignorados nesse perfil e já executados no perfil anterior.
- Total de casos Java distintos aprovados nesses perfis: **70** (52 + 6 + 12), sem somar repetições. Os 34 testes de domínio originais foram preservados.
- Swing: janela aberta, INICIAR, números, CORRIGE, branco, nulo, válido, transição, FIM, repetição após 503, nova simulação.
- Integração completa com **janela Swing real**, API Spring Boot real e Firestore Emulator: 1234 válido + branco; repetição da mesma cédula não soma; nova cédula com 9999 nulo + 11 válido. Totais lidos de volta do emulador e comparados: simulacoes +2, deputado-federal_1234 +1, presidente_branco +1, deputado-federal_nulo +1, presidente_11 +1.
- Nova cobertura `FirebaseWiringIT`: inicialização real dos beans Spring e escrita/leitura no emulador. Essa verificação revelou um erro antes não coberto pelos mocks: proxy lazy de `FirebaseApp` não permitia inicialização real. Substituído por `ObjectProvider`, com regressão aprovada.
- Screenshot da tela FIM foi inspecionado: registro explicitamente identificado como EMULADOR, não nuvem real.
- Verificação final após ajuste de legibilidade dos botões: `mvn clean verify -Pgui` BUILD SUCCESS (00:32:31 UTC), 63 casos executados. Perfis emulador e desktop-integration repetidos com BUILD SUCCESS em 00:33:42 e 00:34:16 UTC, respectivamente; 70 casos distintos mantidos. Telas início, candidato 1234 e FIM inspecionadas visualmente, com botões e textos legíveis.
- Regressão web final: `bunx vitest run src/domain/urna.test.ts src/domain/repositorio-api.test.ts src/test/app-routing.test.tsx`, **12 testes aprovados** (00:32:31 UTC). Último registro de compilação da prévia: `build OK`.

## Arquivos entregues ou ajustados nesta finalização

- `pom.xml` raiz e `urna-cidada-desktop/pom.xml`: compilação dos dois módulos e JAR Swing com dependências.
- `urna-cidada-backend/pom.xml`: classifier `domain`, reutilizando as classes existentes.
- `urna-cidada-desktop/src/main/java/br/edu/urnacidada/`: `DesktopApplication`, `client/ApiClient`, `controller/VotacaoController`, `view/UrnaFrame`, `view/Tema`, `view/AvatarIcon`.
- `urna-cidada-desktop/src/test/java/br/edu/urnacidada/`: fixture HTTP, testes de controlador, Swing e integração Firestore completa.
- `urna-cidada-backend/.../config/FirebaseConfig.java`, `domain/VotacaoService.java`, `config/FirebaseWiringIT.java`: correção da inicialização real Firebase, diagnóstico sem dados privados e teste de regressão.
- `verificar-java.bat`, `compilar-java.bat`, `iniciar-backend.bat`, `iniciar-urna.bat`: caminhos relativos e verificações de pré-requisitos.
- `README.md`, `docs/APRESENTACAO.md`, `docs/VALIDACAO-MANUAL.md`, `docs/VALIDACAO-JAVA.md`, `roadmap.md` e `AGENTS.md`: execução, evidências, limites e arquitetura.

## Reproduzir e consultar evidências locais

Comandos Windows estão no README. Relatórios gerados por cada execução: `urna-cidada-backend/target/surefire-reports`, `target/failsafe-reports` e `urna-cidada-desktop/target/surefire-reports`. Esses diretórios são gerados, não versionados; `clean` os substitui. Não incluir relatórios que possam conter informações privadas numa entrega pública.

## Limites reais

Não foram executados Windows, arquivos .bat sob cmd.exe, Firebase real, ADC/IAM reais ou emissão/renovação App Check no desktop. Sobre/educação e escalas de tela Windows têm roteiro manual; conteúdo implementado, mas essa navegação ainda não foi exercitada automaticamente. Não afirmar conclusão definitiva da apresentação antes dessas verificações externas. JARs são gerados em `target/`, não versionados; recompilação cria ambos. Não há hospedagem JVM/Swing na prévia web.