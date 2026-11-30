# URNA CIDADÃ — Simulador Educativo de Votação Eletrônica

Projeto acadêmico de Programação Orientada a Objetos, Engenharia de Software, UNIJORGE. A entrega principal é **Java 21 + Swing + Spring Boot + Firebase Cloud Firestore**. React é somente demonstração complementar. Não tem valor eleitoral nem vínculo com a Justiça Eleitoral. Todos os candidatos e partidos são fictícios.

## Problema e objetivo

Promover compreensão do processo de votação e pensamento crítico frente à desinformação. O adolescente experimenta votos válidos, brancos e nulos, e aprende a verificar notícias e reconhecer deepfakes, sem cadastro pessoal ou escolha partidária real.

## Arquitetura e arquivos

```text
pom.xml                         agregador Maven dos dois módulos
urna-cidada-backend/             API Java, domínio, Firestore e testes existentes
urna-cidada-desktop/             Swing, controlador de apresentação, cliente HTTP e testes
docs/                           validação, roteiro Windows e apresentação
compilar-java.bat                compilação e testes padrão
iniciar-backend.bat              servidor separado
iniciar-urna.bat                 aplicativo desktop sem IDE
src/                            demonstração web complementar, preservada
```

Fluxo: **Swing → HTTP → Spring Boot → domínio Java → RepositorioVotos → transação Firestore**. O desktop depende do JAR `domain` gerado a partir das classes existentes: não copia regras de negócio nem carrega Spring. A classificação visual usa `UrnaEletronica`; a API reexecuta as entradas e é a autoridade definitiva. HTTP ocorre fora da thread gráfica.

### Classes e quatro pilares de POO

| Pilar | Classes reais e aplicação |
|---|---|
| Encapsulamento | `Candidato` mantém atributos privados; `Eleicao` e `UrnaEletronica` protegem listas e estado. |
| Herança | `CargoProporcional` e `CargoMajoritario` estendem `Cargo`. |
| Polimorfismo | Dígitos, sistema, descrição e aceitação de voto de legenda (`aceitaVotoLegenda`) variam conforme a subclasse de `Cargo`. |
| Abstração | `Cargo` define responsabilidades comuns; `RepositorioVotos` separa persistência do domínio. |

`EscolhaRegistrada` é um valor imutável anônimo. `VotacaoService` só anuncia registro depois da confirmação do repositório. `FinalizacaoService` valida a cédula com o domínio existente. `FirestoreRepositorioVotos` registra recibo idempotente e incrementa totais atomicamente. `ApiClient` transporta dados; `VotacaoController` coordena a apresentação; `UrnaFrame` apresenta telas Swing.

## Funcionalidades implementadas

Início, sobre, educação digital, teclado 0–9, CORRIGE, BRANCO, CONFIRMA, candidato/partido/avatar ilustrado, Deputado Federal (4 dígitos, os 2 primeiros = número do partido, com **voto de legenda**), Presidente (2 dígitos = número do partido, sem legenda), avanço automático, FIM, nova simulação e tentativa de registro após falha. Enter confirma e Backspace corrige. Sem backend não se inicia a votação; nenhuma resposta positiva é inventada.

A confirmação local dos dois cargos não significa persistência. A tela FIM distingue registro Firebase real, registro no **EMULADOR — ambiente de testes**, e registro pendente/falho. A repetição usa o mesmo identificador de cédula. **Nova simulação descarta a tentativa pendente anterior** e usa novo identificador; feche a aplicação apenas depois de confirmar o registro necessário, pois cédulas pendentes ficam apenas em memória.

## Windows — execução exata sem IDE

Pré-requisitos: Windows com interface gráfica, **JDK 21 completo**, Maven 3.9+ no PATH. Para emulador: Node.js 20+ e Firebase CLI (`npm install -g firebase-tools@14.2.1`). A primeira compilação exige internet. No PowerShell, abra a pasta raiz do projeto e execute:

```powershell
java -version
mvn -version
.\compilar-java.bat
```

Use **três janelas** PowerShell, todas na raiz:

**1 — Firestore Emulator** (mantenha aberto):
```powershell
firebase emulators:start --config urna-cidada-backend/firebase.json --only firestore --project demo-urna-cidada
```

**2 — Backend** (mantenha aberto):
```powershell
.\iniciar-backend.bat emulador
```

**3 — Desktop**:
```powershell
Invoke-RestMethod http://127.0.0.1:8081/api/health
.\iniciar-urna.bat
```

Também pode executar diretamente: `java -jar urna-cidada-desktop/target/urna-cidada-desktop-1.0.0-SNAPSHOT.jar`. O servidor precisa estar iniciado separadamente. Ao fechar o emulador, os dados de teste podem ser descartados; não são dados de produção.

### Firebase real para apresentação local

1. Crie/selecionе o **seu** projeto Firebase e habilite Cloud Firestore. Não substitua por outro banco.
2. Configure ADC no computador do backend, por exemplo `gcloud auth application-default login`, com conta autorizada para Firestore. Alternativamente, aponte `GOOGLE_APPLICATION_CREDENTIALS` para arquivo privado **fora desta pasta**. Nunca envie ou inclua esse arquivo no repositório.
3. Configure as variáveis na janela do backend:

```powershell
Remove-Item Env:FIRESTORE_EMULATOR_HOST -ErrorAction SilentlyContinue
$env:FIREBASE_PROJECT_ID = 'SEU_ID_REAL'
# Apenas demonstracao LOCAL, servidor limitado ao loopback:
$env:FIREBASE_APP_CHECK_REQUIRED = 'false'
$env:SERVER_ADDRESS = '127.0.0.1'
.\iniciar-backend.bat
```

4. Em outra janela, `.\iniciar-urna.bat`, conclua uma votação e confirme a mensagem **Registro confirmado no Firebase Cloud Firestore**. Confira o incremento em `resultados/simulacao-educativa-v1` no console Firebase. Teste repetição e falhas segundo `docs/VALIDACAO-MANUAL.md`.

Desativar App Check é uma opção explícita **apenas para apresentação local isolada**; não publique nem exponha esse servidor à rede. O desktop não implementa emissão/renovação automática de App Check. Um servidor remoto exige HTTPS e App Check válido (`URNA_APP_CHECK_TOKEN` privado fornecido pelo operador, sujeito à expiração); integração remota protegida permanece não validada. No padrão, o backend exige App Check e recusará envios sem token. Detalhes de IAM/CORS/proteção estão no README do backend. ADC nunca fica no desktop.

O navegador não pode gravar resultados: `firestore.rules` nega acesso direto. O SDK Admin do backend usa IAM. Recibos guardam hash, não dados pessoais nem escolhas brutas; resultados são agregados. O número de voto nulo só transita para revalidação, não é persistido. `/api/health` confirma serviço, **não confirma conexão Firestore**.

## Testes e evidências

```powershell
# Ambos os módulos: testes padrão, sem exigir tela/emulador
mvn clean verify
# Testes Swing (abre janelas durante o teste)
mvn clean verify -Pgui
# Testes Firestore reais no emulador
firebase emulators:exec --config urna-cidada-backend/firebase.json --only firestore --project demo-urna-cidada "mvn clean verify -Pemulator"
# Com emulador E backend ja iniciados nas outras janelas:
$env:FIRESTORE_EMULATOR_HOST = '127.0.0.1:8085'
mvn clean verify -Pdesktop-integration
```

Os testes de integração Firestore limpam o banco do **emulador demo** entre casos; nunca use produção. Para testar módulo isolado: `mvn -f urna-cidada-backend/pom.xml clean install` e `mvn -f urna-cidada-desktop/pom.xml clean verify` (o classifier domain precisa estar instalado). JAR desktop contém dependências, dispensando Maven depois da compilação.

Evidências e limites: [docs/VALIDACAO-JAVA.md](docs/VALIDACAO-JAVA.md). Roteiro de validação no Windows: [docs/VALIDACAO-MANUAL.md](docs/VALIDACAO-MANUAL.md). Apresentação de 6 minutos: [docs/APRESENTACAO.md](docs/APRESENTACAO.md).

**Estado: implementado e validado em Linux com tela virtual e Firestore Emulator; não declarar entrega definitivamente finalizada antes de validar Windows e Firebase real.** Nenhuma credencial Firebase real foi fornecida. A prévia web não executa Swing nem hospeda JVM: use os JARs no computador Windows.
