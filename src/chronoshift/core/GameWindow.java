package chronoshift.core;

import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame {

    public static final String TITLE   = "Chrono Shift";
    public static final int    SCALE   = 1;

    private final GamePanel gamePanel;

    public GameWindow() {
        super(TITLE);

        gamePanel = new GamePanel();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());
        add(gamePanel, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
        setIconImage(buildIcon());

        gamePanel.startGame();
    }

    private Image buildIcon() {
        // Simple 32x32 blue square icon
        java.awt.image.BufferedImage img =
            new java.awt.image.BufferedImage(32, 32,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(new Color(0x4F8EF7));
        g2.fillRoundRect(4, 4, 24, 24, 6, 6);
        g2.setColor(Color.WHITE);
        g2.fillOval(11, 11, 10, 10);
        g2.dispose();
        return img;
    }
}
