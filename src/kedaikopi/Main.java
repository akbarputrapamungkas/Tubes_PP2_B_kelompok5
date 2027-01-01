package kedaikopi;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import kedaikopi.view.LoginFrame;

/**
 * Titik masuk utama aplikasi desktop Kasir dan Stok Kedai Kopi (SK-03).
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
