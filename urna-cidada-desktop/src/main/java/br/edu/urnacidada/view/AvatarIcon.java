package br.edu.urnacidada.view;

import java.awt.*;
import javax.swing.Icon;

/** Avatar ilustrado não fotográfico: todos os candidatos são fictícios. */
public final class AvatarIcon implements Icon {
    public int getIconWidth() { return 88; }
    public int getIconHeight() { return 88; }
    public void paintIcon(Component c, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Tema.FUNDO); g.fillRoundRect(x, y, 88, 88, 8, 8);
        g.setColor(Tema.AZUL); g.fillOval(x + 29, y + 14, 30, 30);
        g.setColor(Tema.VERDE); g.fillArc(x + 13, y + 46, 62, 58, 0, 180); g.dispose();
    }
}