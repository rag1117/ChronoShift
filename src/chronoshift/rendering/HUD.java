package chronoshift.rendering;

import chronoshift.core.GameState;

import java.awt.*;

import static chronoshift.core.GameConstants.*;

public class HUD {

    private static final Color BG_PANEL = new Color(12, 12, 24, 180);
    private static final Color TEXT_PRI = new Color(230, 230, 220);
    private static final Color TEXT_SEC = new Color(140, 138, 128);
    private static final Color SHIELD_C = new Color(0x7F77DD);
    private static final Color FREEZE_C = new Color(0x378ADD);
    private static final Color BOOST_C  = new Color(0xEF9F27);
    private static final Color DANGER_C = new Color(0xE24B4A);

    private static final Font LABEL_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 10);
    private static final Font VALUE_FONT = new Font(Font.SANS_SERIF, Font.BOLD,  15);
    private static final Font MSG_FONT   = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    private String message = "";
    private long   msgUntil = 0;

    public void setMessage(String msg, int durationMs) {
        message  = msg;
        msgUntil = System.currentTimeMillis() + durationMs;
    }

    public void render(Graphics2D g2,
                       int score, int best, int ghosts,
                       long spawnCdMs,
                       boolean shieldOn, long shieldMs,
                       boolean freezeOn, long freezeMs,
                       boolean boostOn,  long boostMs,
                       boolean muted,
                       int panelW) {

        int barH = 40;
        g2.setColor(BG_PANEL);
        g2.fillRect(0, 0, panelW, barH);

        int cols  = 6;
        int colW  = panelW / cols;

        drawStat(g2, "Score",      String.valueOf(score),               0,       barH, colW);
        drawStat(g2, "Best",       String.valueOf(best),                colW,    barH, colW);
        drawStat(g2, "Ghosts",     String.valueOf(ghosts),              colW*2,  barH, colW);
        drawStat(g2, "Next ghost", Math.max(0, spawnCdMs/1000) + "s",  colW*3,  barH, colW);

        // Shield stat (colour coded)
        String shieldVal = shieldOn ? (shieldMs / 1000 + 1) + "s" : "-";
        drawStatColored(g2, "Shield", shieldVal, shieldOn ? SHIELD_C : TEXT_SEC, colW*4, barH, colW);

        // Freeze stat
        String freezeVal = freezeOn ? (freezeMs / 1000 + 1) + "s" : "-";
        drawStatColored(g2, "Freeze", freezeVal, freezeOn ? FREEZE_C : TEXT_SEC, colW*5, barH, colW);

        // Mute indicator
        if (muted) {
            g2.setColor(TEXT_SEC);
            g2.setFont(LABEL_FONT);
            g2.drawString("[M] muted", panelW - 68, 14);
        }

        // Message bar
        if (System.currentTimeMillis() < msgUntil && !message.isEmpty()) {
            g2.setColor(new Color(20, 20, 35, 200));
            g2.fillRect(0, VIEW_H - 24, panelW, 24);
            g2.setColor(TEXT_PRI);
            g2.setFont(MSG_FONT);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(message, (panelW - fm.stringWidth(message)) / 2, VIEW_H - 7);
        }
    }

    public void renderGameOver(Graphics2D g2, int score, int best, int panelW, int panelH) {
        g2.setColor(new Color(12, 12, 24, 190));
        g2.fillRect(0, 0, panelW, panelH);

        g2.setColor(DANGER_C);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        FontMetrics fm = g2.getFontMetrics();
        String title = "GAME OVER";
        g2.drawString(title, (panelW - fm.stringWidth(title)) / 2, panelH / 2 - 20);

        g2.setColor(TEXT_PRI);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        fm = g2.getFontMetrics();
        String sub = "Score: " + score + "   Best: " + best;
        g2.drawString(sub, (panelW - fm.stringWidth(sub)) / 2, panelH / 2 + 10);

        g2.setColor(TEXT_SEC);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        fm = g2.getFontMetrics();
        String hint = "Press R to restart";
        g2.drawString(hint, (panelW - fm.stringWidth(hint)) / 2, panelH / 2 + 34);
    }

    private void drawStat(Graphics2D g2, String label, String value, int x, int barH, int colW) {
        drawStatColored(g2, label, value, TEXT_PRI, x, barH, colW);
    }

    private void drawStatColored(Graphics2D g2, String label, String value,
                                  Color valueColor, int x, int barH, int colW) {
        int cx = x + colW / 2;
        g2.setFont(LABEL_FONT);
        g2.setColor(TEXT_SEC);
        FontMetrics fmL = g2.getFontMetrics();
        g2.drawString(label, cx - fmL.stringWidth(label) / 2, 13);

        g2.setFont(VALUE_FONT);
        g2.setColor(valueColor);
        FontMetrics fmV = g2.getFontMetrics();
        g2.drawString(value, cx - fmV.stringWidth(value) / 2, 31);
    }
}
