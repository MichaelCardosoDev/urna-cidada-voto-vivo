package br.edu.urnacidada;

import br.edu.urnacidada.client.ApiClient;
import br.edu.urnacidada.view.*;
import javax.swing.*;

public final class DesktopApplication {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); Tema.aplicar();
                String base = System.getenv().getOrDefault("URNA_API_BASE_URL", "http://127.0.0.1:8081");
                new UrnaFrame(new ApiClient(base, System.getenv("URNA_APP_CHECK_TOKEN"))).setVisible(true);
            } catch (Exception e) { JOptionPane.showMessageDialog(null, "Não foi possível abrir a urna. Verifique Java 21 e URNA_API_BASE_URL.", "URNA CIDADÃ", JOptionPane.ERROR_MESSAGE); }
        });
    }
}