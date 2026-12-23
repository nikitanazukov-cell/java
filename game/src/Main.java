import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::openWindow);
    }

    static void openWindow() {
        JFrame frame = new JFrame("12 AM – 6 AM");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        GamePanel panel = new GamePanel(new Awards(Path.of(System.getProperty("user.home"),
                ".night-watch", "stars.txt")));
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        double scale = Math.min(1, Math.min((screen.width - 60) / 1200.0, (screen.height - 105) / 675.0));
        panel.setPreferredSize(new Dimension((int) (1200 * scale), (int) (675 * scale)));
        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        panel.requestFocusInWindow();
        panel.start();
    }
}
