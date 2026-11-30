# Validação externa obrigatória — Windows e Firebase real

Este roteiro não é evidência de execução. Preencher data, Windows, JDK, Maven, resolução/escala de tela, ambiente Firebase e resultado observado. Não registrar tokens ou chaves.

| Caso | Ação | Resultado esperado | Resultado/data |
|---|---|---|---|
| Pré-requisitos | Executar scripts sem Java/Maven; usar pasta com espaços | Erro claro, sem IDE ou caminho absoluto | Pendente |
| Abertura | Iniciar emulador, backend, desktop | Janela URNA CIDADÃ; início/sobre/educação legíveis | Pendente |
| Catálogo | INICIAR | Deputado Federal e candidatos da API | Pendente |
| Teclas | 1, 2, CORRIGE; teclado físico e botões | Limpa entrada; não confirma incompleto | Pendente |
| Válido | 3801, CONFIRMA; 38, CONFIRMA | Nomes fictícios; avanço; FIM | Pendente |
| Branco | Nova, BRANCO, CONFIRMA nos dois cargos | Dois brancos; registro confirmado | Pendente |
| Nulo | Nova, 9999 e 99, CONFIRMA | Dois nulos (99 não é partido); não salva número inexistente |
| Legenda | Nova, Deputado 47 CONFIRMA (ou 4799); Presidente 47 | Deputado: partido CPS e VOTO DE LEGENDA; Presidente: VOTO NULO (majoritário não tem legenda) | Pendente | Pendente |
| Falha real | Pare backend depois de carregar; vote ambos | FIM local; registro pendente/falhou, nunca sucesso de nuvem | Pendente |
| Recuperação | Reinicie backend; TENTAR REGISTRO NOVAMENTE | Mesma cédula, um incremento | Pendente |
| Duplicidade | Conferir recibo/totais após repetição da mesma cédula via teste | Nenhum incremento duplicado | Pendente |
| Nova | NOVA SIMULAÇÃO, concluir outra cédula | Novo identificador, incrementa uma nova simulação | Pendente |
| Educação/sobre | Abrir e voltar; maximizar, escala Windows 125/150% | Textos e botões legíveis, sem corte; rolagem educativa | Pendente |
| Firebase real | Configurar ADC privado e executar localmente | Confirmação de nuvem; totais vistos no console real | Pendente |

Firebase Emulator: console `http://127.0.0.1:4000` se UI estiver disponível. Resultados em `resultados/simulacao-educativa-v1`; recibos têm só hash. Não confundir `health=UP` com gravação confirmada.

Os testes automatizados de emulador são destrutivos para dados de teste: executá-los antes da demonstração. Conferir permissões IAM de produção separadamente; proteger acesso ao computador e ADC. Windows e Firebase real não foram validados no ambiente Lovable.