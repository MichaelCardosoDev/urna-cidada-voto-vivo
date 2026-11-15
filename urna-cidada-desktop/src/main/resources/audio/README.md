# Áudio de finalização pendente

Adicionar aqui `pilili.wav` somente depois de receber arquivo e autorização de reutilização.
Formato recomendado: WAV PCM 16-bit. O Maven inclui automaticamente recursos no JAR;
o player usa `/audio/pilili.wav` via classpath e `javax.sound.sampled`, sem internet.

Não há WAV original incluído nesta entrega: não foi confirmada uma autorização de
reutilização nas referências consultadas do TSE. Não há som sintetizado substituto.
O recurso ausente é tratado sem erro de votação. Depois de adicionar o WAV,
recompilar com `mvn clean verify -Pgui` e verificar o JAR e a reprodução no Windows.