package br.edu.urnacidada.audio;

import java.util.HashSet;
import java.util.Set;

/** Uma tentativa sonora por cédula confirmada, mesmo com repetição ou falha do dispositivo. */
public final class FinalizacaoSonora {
    private final Set<String> tocadas = new HashSet<>();
    private final Runnable reproduzir;
    public FinalizacaoSonora(Runnable reproduzir) { this.reproduzir = reproduzir; }
    public void confirmar(String cedula, boolean fim, boolean sucesso) {
        if (!fim || !sucesso || !tocadas.add(cedula)) return;
        try { reproduzir.run(); } catch (RuntimeException e) { /* Áudio nunca impede a votação. */ }
    }
}