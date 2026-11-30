# URNA CIDADÃ — módulo Java

Aplicação **Spring Boot 3.4.4 / Java 21** com API REST e Firebase Admin SDK. As classes de domínio existentes permanecem independentes de Spring para reutilização em Java Swing. O servidor JVM precisa de hospedagem própria (por exemplo, Cloud Run); não é servido pelo endereço publicado do frontend Lovable.

## Executar

Pré-requisitos: JDK 21 ou superior e Maven 3.9 ou superior.

```sh
cd urna-cidada-backend
mvn test
mvn package
```

O segundo comando gera `target/urna-cidada-backend-1.0.0-SNAPSHOT.jar`. Relatórios JUnit: `target/surefire-reports/`.

## Classes e princípios de POO

| Classe | Responsabilidade e princípio |
| --- | --- |
| `Candidato` | Encapsula dados fictícios; somente a ativação pode mudar. |
| `Cargo` | Classe abstrata com cadastro e consulta protegidos por validação. |
| `CargoProporcional` | Herda `Cargo`; define quatro dígitos e sistema proporcional. |
| `CargoMajoritario` | Herda `Cargo`; define dois dígitos e sistema majoritário. |
| `Eleicao` | Compõe cargos em ordem; lista defensiva e não modificável. |
| `UrnaEletronica` | Classifica entradas, corrige, confirma e transita até `FIM`. |
| `EscolhaRegistrada`, `TipoVoto` | Valores imutáveis de voto válido, branco ou nulo. |
| `VotacaoService` | Envia apenas cédulas concluídas, trata falhas e evita reenvios já confirmados na mesma instância. |
| `RepositorioVotos` | Interface de persistência injetada; nenhuma implementação de banco é escolhida silenciosamente. |

O polimorfismo permite usar ambos os tipos de cargo como `Cargo`, sem decisões de tipo na urna. As coleções expostas são imutáveis e o estado da urna é um snapshot imutável.

```text
Cargo (abstrata)
  ├── CargoProporcional
  └── CargoMajoritario
Cargo ── contém ── Candidato
Eleicao ── contém em ordem ── Cargo
UrnaEletronica ── usa ── Eleicao
UrnaEletronica ── produz ── EscolhaRegistrada
VotacaoService ── depende da interface ── RepositorioVotos
```

## Reutilização em Swing

Os botões numéricos chamam `digitar(String)`; CORRIGE chama `corrigir()`; BRANCO chama `branco()`; CONFIRMA chama `confirmar()`. A tela consulta `getEstado()`, `cargoAtual()` e `previa()`. Após `FIM`, um `SwingWorker` pode chamar `VotacaoService.enviar(idCedula, urna)` fora da thread de eventos. Não há dependências de interface gráfica dentro do domínio.

## Regras preservadas

- Deputado Federal: quatro dígitos; Presidente: dois dígitos.
- Número completo de candidato ativo: válido. Número completo inexistente: nulo.
- Entrada vazia/incompleta não confirma. BRANCO exige tela sem número.
- CORRIGE limpa número ou branco. Dígitos extras/entrada não numérica são ignorados.
- Uma confirmação avança um cargo. Depois dos dois cargos, nenhuma entrada altera `FIM` até `reiniciar()`.
- Voto branco/nulo não guarda o número digitado. Nenhuma classe coleta nome do estudante, CPF ou título eleitoral.

## Persistência e limites

**FirestoreRepositorioVotos está implementado e testado no emulador**, mas o Firebase real do usuário ainda não foi conectado. O repositório fake existe exclusivamente nos testes. As transações gravam recibos contendo somente hash e resultados agregados; não armazenam cédulas brutas nem identidade dos participantes.

A implementação Firestore de `RepositorioVotos` garante atomicidade e idempotência durável por identificador anônimo de cédula. A trava de `VotacaoService` protege somente a mesma instância, não processos distintos. Não reutilize um identificador para outra simulação. O serviço só informa sucesso depois que o repositório retorna sem falha; após erro permite nova tentativa com o mesmo identificador.

## Testes

JUnit 5 cobre validação de cargos/candidatos, encapsulamento das listas, votos válidos/brancos/nulos, correção, entrada inválida/incompleta, ordem dos cargos, finalização, reinício, duplicidade local e recuperação de falhas com repositório de teste. O domínio tem 34 testes preservados; há também testes REST, serviços, segurança e integração Firestore Emulator. Consulte `VALIDACAO.md` para resultados executados.

Plataforma inteiramente apartidária, com candidatos e partidos fictícios. Sem vínculo com a Justiça Eleitoral; resultados exclusivamente educativos.

## API e configuração

- `GET /api/health`: disponibilidade do servidor, não confirmação de Firebase.
- `GET /api/cargos`, `GET /api/candidatos`, `GET /api/candidatos/{cargo}/{numero}`.
- `POST /api/votacoes/finalizar`: cédula completa e idempotente. Tipos: `VALIDO`, `BRANCO`, `NULO`. O Java reproduz as entradas e rejeita classificações forjadas.
- OpenAPI gerado e verificado em `openapi.json`; documentação interativa em `/swagger-ui/index.html` e `/v3/api-docs` quando `API_DOCS_ENABLED=true` (desativada por padrão).

```json
{"idCedula":"id-anonimo-unico","escolhas":[{"cargoId":"deputado-federal","tipo":"VALIDO","numero":"3801"},{"cargoId":"presidente","tipo":"NULO","numero":"99"}]}
```

Um número nulo é enviado para validação Java, descartado antes de persistir. Em falha/timeout, reenviar o MESMO id e conteúdo. O retorno `ok=true` ocorre somente após a transação. `nuvem=false` identifica emulador, nunca gravação em produção. Conteúdo diferente com o mesmo id é rejeitado sem alterar contagens (atualmente erro genérico 503 no serviço).

### PowerShell / execução local

Instale JDK 21, Maven 3.9+, Node LTS e Firebase CLI. Dentro de `urna-cidada-backend`:

```powershell
npm install -g firebase-tools
firebase emulators:start --only firestore,auth --project demo-urna-cidada
```

Em outro terminal:

```powershell
$env:FIREBASE_PROJECT_ID="demo-urna-cidada"
$env:FIRESTORE_EMULATOR_HOST="127.0.0.1:8085"
$env:FIREBASE_AUTH_EMULATOR_HOST="127.0.0.1:9099"
$env:FIREBASE_APP_CHECK_REQUIRED="false" # SOMENTE desenvolvimento local
$env:API_DOCS_ENABLED="true"
$env:FRONTEND_ALLOWED_ORIGINS="http://localhost:8080"
mvn clean verify -Pemulator
mvn spring-boot:run
Invoke-RestMethod http://localhost:8081/api/health
```

Alternativa que inicia/encerra o Firestore Emulator e executa os testes:

```powershell
firebase emulators:exec --only firestore --project demo-urna-cidada "mvn clean verify -Pemulator"
```

O perfil `emulator` falha quando não encontra um emulador local; não conecta à produção. Sem esse perfil, os cinco testes de integração são explicitamente ignorados. O id `demo-` impede acesso acidental ao Firebase real.

No frontend, configure `VITE_API_BASE_URL=http://localhost:8081` e reinicie sua execução local. Sem essa variável a demonstração local permanece rotulada. Com a variável configurada, falhas da API não selecionam armazenamento local automaticamente. O catálogo é carregado da API; as regras definitivas permanecem no Java, e a máquina TypeScript existente mantém a interação de tela/demo.

### Firebase real sem chaves privadas

1. Crie Firestore no seu projeto e configure `FIREBASE_PROJECT_ID` e `FIREBASE_PROJECT_NUMBER` no servidor Java.
2. Para desenvolvimento, autentique ADC com `gcloud auth application-default login`. Em produção, use identidade de serviço anexada ao host, sem JSON de credenciais no repositório.
3. Autorize essa identidade somente com permissões Firestore necessárias (por exemplo `roles/datastore.user` no projeto destinado à aplicação); nunca Owner/Editor. O Admin SDK ignora regras Firestore: IAM e validação Java são a barreira de segurança do servidor.
4. Publique as regras: `firebase deploy --only firestore:rules --project SEU_PROJECT_ID`. Elas negam todo acesso direto do navegador. Administração futura deverá usar endpoints autenticados; nenhum CRUD administrativo foi criado nesta etapa.
5. Remova variáveis de emulador; mantenha `FIREBASE_APP_CHECK_REQUIRED=true`. O Java verifica assinatura RS256 via JWKS oficial, validade, issuer e audience do App Check. Configure App Check no aplicativo Web e forneça token em `X-Firebase-AppCheck`. **A emissão de tokens no frontend depende da configuração Web/reCAPTCHA que ainda não foi fornecida**; o cliente REST aceita um provedor de token, mas a urna atual não o inicializa. Gravações em produção ficarão bloqueadas até essa configuração. Não desative essa proteção para publicar.
6. Defina `FRONTEND_ALLOWED_ORIGINS` com origens HTTPS exatas, separadas por vírgula, sem curingas. Configure `VITE_API_BASE_URL` com a URL HTTPS do servidor Java implantado.
7. Administração exige Firebase ID token revogado-verificado e claim `admin=true` atribuída por ambiente confiável. Não há cadastro/controle administrativo nem login Email/Senha nesta entrega.

App Check não evita todos os abusos de repetição com NOVOS ids. Antes de uso público amplo, acrescente limitação de tráfego no host e acesso por oficina. Evite registrar corpos de votação, tokens e identificadores pessoais em logs. Testes com tokens reais/App Check, IAM e Firebase de produção permanecem pendentes.

### Swing

Swing pode reutilizar o domínio ou chamar a mesma API Java por `java.net.http.HttpClient`, fora da thread de eventos. Como App Check Web não é destinado a Swing, um cliente desktop precisará de autorização própria avaliada antes de publicação; não o contorne desativando a proteção do servidor.
