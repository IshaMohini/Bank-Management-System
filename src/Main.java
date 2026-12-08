import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import ui.LoginFrame;

/**
 * Application entry point for the Bank Management System desktop application.
 */
public class Main {

    public static void main(String[] args) {
        try {
            // Cross-platform Metal L&F ensures custom institutional colors render accurately across OS themes
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look & Feel
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}

