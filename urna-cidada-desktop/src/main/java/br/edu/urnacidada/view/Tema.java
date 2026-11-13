package br.edu.urnacidada.view;

import java.awt.*;
import javax.swing.*;

/** Paleta centralizada da aplicação educativa; nenhuma marca oficial. */
public final class Tema {
    private Tema() { }
    public static final Color AZUL = new Color(0x123A63), VERDE = new Color(0x17875D), FUNDO = new Color(0xF3F5F7), BRANCO = Color.WHITE, TEXTO = new Color(0x202831), LARANJA = new Color(0xEAA04B);
    public static void aplicar() {
        var font = new Font("SansSerif", Font.PLAIN, 16);
        for (var key : java.util.Collections.list(UIManager.getDefaults().keys()))
            if (key.toString().endsWith(".font")) UIManager.put(key, font);
    }
    public static JButton botao(String texto, Color fundo) {
        JButton b = new JButton(texto); b.setBackground(fundo);
        b.setForeground(fundo.equals(AZUL) || fundo.equals(VERDE) ? BRANCO : TEXTO);
        b.setFont(new Font("SansSerif", Font.BOLD, 16)); b.setFocusPainted(true);
        b.setContentAreaFilled(false);
        b.setPreferredSize(new Dimension(Math.max(170, b.getFontMetrics(b.getFont()).stringWidth(texto) + 36), 48));
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(fundo.equals(BRANCO) ? AZUL : fundo), BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        b.setOpaque(true); return b;
    }
    public static JPanel painel() { JPanel p = new JPanel(); p.setBackground(FUNDO); return p; }
}