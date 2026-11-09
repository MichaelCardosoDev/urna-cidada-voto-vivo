# URNA CIDADÃ — módulo Java

Biblioteca Maven **Java 17** para o domínio de votação educativa. Não substitui a aplicação React/TypeScript da Fase 1 e não é um servidor HTTP. Pode ser consumida por Java Swing ou por um futuro adaptador de backend.

## Executar

Pré-requisitos: JDK 17 ou superior e Maven 3.9 ou superior.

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

**Firebase não está conectado neste módulo.** O projeto do usuário continua sendo o destino previsto; ainda é necessário fornecer sua configuração Web e implementar/verificar o adaptador apropriado. O repositório fake existe exclusivamente nos testes e não constitui confirmação de gravação real na nuvem.

A implementação futura de `RepositorioVotos` deve garantir atomicidade e idempotência durável por identificador anônimo de cédula. A trava de `VotacaoService` protege somente a mesma instância, não processos distintos. Não reutilize um identificador para outra simulação. O serviço só informa sucesso depois que o repositório retorna sem falha; após erro permite nova tentativa com o mesmo identificador.

## Testes

JUnit 5 cobre validação de cargos/candidatos, encapsulamento das listas, votos válidos/brancos/nulos, correção, entrada inválida/incompleta, ordem dos cargos, finalização, reinício, duplicidade local e recuperação de falhas com repositório de teste. São testes unitários de domínio, não testes de permissões nem de gravação Firebase.

Plataforma inteiramente apartidária, com candidatos e partidos fictícios. Sem vínculo com a Justiça Eleitoral; resultados exclusivamente educativos.