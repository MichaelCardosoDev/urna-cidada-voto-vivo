/** Arquivo autorizado será disponibilizado localmente em public/audio/pilili.wav. */
export class FinalizacaoSonora {
  private tocadas = new Set<string>();
  constructor(private reproduzir: () => void | Promise<void>) {}
  confirmar(cedula: string, fim: boolean, sucesso: boolean) {
    if (!fim || !sucesso || this.tocadas.has(cedula)) return;
    this.tocadas.add(cedula);
    try { void Promise.resolve(this.reproduzir()).catch(() => {}); } catch { /* Sem travar votação. */ }
  }
}

export function criarAudioFinalizacao() {
  const audio = new Audio("/audio/pilili.wav");
  audio.preload = "auto";
  // Silenciar falhas de rede/formato; não sintetizar um substituto.
  return audio;
}