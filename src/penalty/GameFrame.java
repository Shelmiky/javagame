package penalty;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class GameFrame extends JFrame implements GameConfig {
    private static final long serialVersionUID = 1L;

    private final GamePanel gamePanel;

    public GameFrame() {
        super("Penalty Shootout");
        gamePanel = new GamePanel();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(gamePanel);
        pack();
        setLocationRelativeTo(null);
    }

    public void showWindow() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                setVisible(true);
                gamePanel.requestFocusInWindow();
            }
        });
    }
}
