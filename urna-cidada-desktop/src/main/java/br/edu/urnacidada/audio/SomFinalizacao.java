package br.edu.urnacidada.audio;

import java.io.BufferedInputStream;
import javax.sound.sampled.*;

/** WAV autorizado empacotado no classpath; não sintetiza nem baixa uma imitação. */
public final class SomFinalizacao {
    private SomFinalizacao() { }
    public static void tocar() {
        Thread.ofPlatform().daemon().name("urna-som-finalizacao").start(() -> {
            Clip clip = null;
            try {
                var resource = SomFinalizacao.class.getResourceAsStream("/audio/pilili.wav");
                if (resource == null) return; // Arquivo autorizado ainda não fornecido.
                try (var input = new BufferedInputStream(resource);
                     var audio = AudioSystem.getAudioInputStream(input)) {
                    clip = AudioSystem.getClip();
                    clip.open(audio);
                    clip.start();
                    // Aguarda somente nesta thread; jamais bloqueia a thread gráfica.
                    Thread.sleep(Math.max(1, clip.getMicrosecondLength() / 1000) + 100);
                }
            } catch (Exception e) {
                System.getLogger(SomFinalizacao.class.getName()).log(System.Logger.Level.WARNING,
                        "Áudio de finalização indisponível; votação preservada.");
            } finally { if (clip != null) clip.close(); }
        });
    }
}