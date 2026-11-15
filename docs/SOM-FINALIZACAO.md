# PILILI — preparação e limites

Referência consultada: https://www.tse.jus.br/hotsites/simulador-de-votacao/index.html
(redireciona para a página do simulador TSE). As páginas e pesquisas consultadas não
permitiram confirmar licença de reutilização de um WAV original. Isso não afirma
que tal autorização não exista: apenas não foi verificada. Nenhum áudio foi copiado
nem sintetizado como substituto.

## Arquivo necessário

Fornecer `pilili.wav` com autorização de reutilização. Adicionar o mesmo WAV a:
- `urna-cidada-desktop/src/main/resources/audio/pilili.wav` — recurso empacotado no JAR, sem internet;
- `public/audio/pilili.wav` — servido localmente na versão React.

Formato recomendado: WAV PCM 16-bit. Não há WAV incluído enquanto o arquivo autorizado
não for fornecido; os READMEs de recursos são instruções, não arquivos sonoros.

## Comportamento

FIM continua aparecendo após confirmar Presidente. Para cumprir “não tocar se a
finalização falhar”, o som aguarda confirmação positiva do registro enquanto FIM
está visível. Entre cargos não toca. Uma tentativa por cédula; tentativas de registro
repetidas não repetem áudio. Nova simulação usa outra cédula e pode tocar novamente.
Falha de registro não toca; recuperação com registro bem-sucedido pode tocar uma vez.
Falha de formato, dispositivo, recurso ou autoplay não bloqueia a aplicação.

Java usa `javax.sound.sampled.Clip` numa thread daemon fora da thread gráfica;
React tenta desbloqueio silencioso no gesto final e respeita bloqueio do navegador.
O som sintetizado de FIM anterior foi removido; sons de tecla/intermediários preservados.

## Validação depois de receber o WAV

```powershell
mvn clean verify -Pgui
jar tf urna-cidada-desktop/target/urna-cidada-desktop-1.0.0-SNAPSHOT.jar | Select-String 'audio/pilili.wav'
.\iniciar-urna.bat
```

Concluir Deputado/Presidente, ouvir somente após confirmação positiva em FIM,
repetir tentativa (não repetir som), iniciar nova simulação (som novamente),
simular falha de registro (silêncio) e testar sem dispositivo de áudio (não travar).
A reprodução audível e presença do WAV no JAR não podem ser declaradas verificadas
antes do fornecimento do arquivo. Backend, domínio e Firebase não são alterados.

## Evidências desta preparação

- `mvn clean verify -Pgui`: BUILD SUCCESS; 52 testes backend preservados, 9 controlador,
  5 de áudio e 2 Swing aprovados (68 executados); 6 emulador e 1 integração desktop
  ignorados neste perfil, não contabilizados como aprovados.
- Testes Swing exercitam duas votações, nenhum disparo entre cargos, uma chamada
  por cédula, nenhuma chamada na falha de registro e nova chamada na nova simulação.
  Reprodução é injetada como contador: isso verifica o disparo, não som audível.
- Vitest: 16 testes aprovados, incluindo 4 novos de áudio e 12 regressões existentes.
- Playwright: duas simulações completas em demonstração, FIM e registro lidos pela UI;
  chamadas `play()` instrumentadas com recusa NotAllowedError; nenhum disparo entre
  cargos, uma tentativa final por cédula e sem erro de página ou travamento.
- JAR inspecionado: classes de áudio e `audio/README.md` presentes; **pilili.wav ausente**.
- Prévia: último registro observado `build OK`.

Pendência: receber WAV autorizado, empacotá-lo e verificar reprodução real no Windows
e no navegador. Não se declara o PILILI original instalado ou audivelmente validado.