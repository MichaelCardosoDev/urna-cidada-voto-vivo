# Evidências de validação — 09/11/2026 UTC

- Maven 3.9.12 / JDK 21.0.12.1; compilação `javac release 21`.
- `mvn clean verify`: **BUILD SUCCESS**, 52 testes unitários/REST/serviços/segurança aprovados, zero falhas/erros. Inclui os 34 testes originais sem alterações. Os cinco testes Firestore foram ignorados nessa execução padrão, não aprovados.
- `firebase emulators:exec --only firestore --project demo-urna-cidada "mvn verify -Pemulator"`: **BUILD SUCCESS**, 52 testes anteriores e **5 testes Firestore Emulator executados e aprovados**, nenhum ignorado.
- Emulador: contagem atômica, repetição/concor­rência com mesmo id, ids distintos, conflito de conteúdo e escrita anônima proibida (403).
- Frontend: **12 testes Vitest aprovados**, incluindo os 8 anteriores; cliente REST testa confirmação explícita, erros, repetição após falha e emulador não apresentado como nuvem.
- JAR Spring Boot iniciado com Java 21 em `localhost:8081`; `GET /api/health` respondeu HTTP 200, `status=UP`, `persistencia=nao-verificada`. OpenAPI obtido de `/v3/api-docs` e salvo em `openapi.json`.
- Verificação da aplicação web: último registro observado `build OK`.

## Limites

Não foram executados testes no Firebase real, tokens reais de Auth/App Check, IAM de produção nem fluxo completo React → Java → Firebase real. Login/CRUD administrativo não estão implementados. O backend Java executou neste ambiente para validação, mas exige hospedagem JVM externa para uso publicado; não é substituído por TypeScript/Node. Nenhuma integração de produção é declarada concluída.
