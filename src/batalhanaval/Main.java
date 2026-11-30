package batalhanaval;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Sons.iniciarAmbiente();
        SwingUtilities.invokeLater(() -> new TelaInicial().setVisible(true));
    }
}
