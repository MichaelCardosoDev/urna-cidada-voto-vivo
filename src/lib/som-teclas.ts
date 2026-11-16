/** Som opcional: indisponibilidade de áudio nunca interrompe uma ação da urna. */
export function criarSomTeclas() {
  let contexto: AudioContext | null = null;
  return (tipo: "tecla" | "confirma") => {
    try {
      if (typeof window === "undefined" || typeof window.AudioContext !== "function") return;
      contexto ??= new window.AudioContext();
      const ac = contexto;
      if (ac.state === "suspended") void ac.resume().catch(() => {});
      const seq = tipo === "tecla" ? [[880, 0.06]] : [[660, 0.12], [990, 0.18]];
      let t = ac.currentTime;
      for (const [f, d] of seq) {
        if (f === undefined || d === undefined) continue;
        const o = ac.createOscillator();
        const g = ac.createGain();
        o.type = "square";
        o.frequency.value = f;
        g.gain.setValueAtTime(0.06, t);
        g.gain.exponentialRampToValueAtTime(0.0001, t + d);
        o.connect(g).connect(ac.destination);
        o.start(t);
        o.stop(t + d);
        t += d;
      }
    } catch {
      // Falha de dispositivo, permissão ou formato: continuar a votação sem som.
    }
  };
}