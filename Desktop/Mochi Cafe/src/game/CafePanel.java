
package game;

import javax.swing.JPanel;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Font;
import java.awt.RenderingHints;

import environment.CafeMap;
import environment.CafeRenderer;

public class CafePanel extends JPanel {

    private CafeMap cafeMap;
    private CafeRenderer cafeRenderer;

    private int coins = 0;

    private final Color darkBrown = new Color(91, 65, 54);
    private final Color cream = new Color(249, 239, 220);
    private final Color gold = new Color(226, 174, 75);

    public CafePanel() {

        cafeMap = new CafeMap();
        cafeRenderer = new CafeRenderer(cafeMap);

        setBackground(cream);
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        // Draw cafe background and environment
        cafeRenderer.draw(g2);

        // Draw coin counter
        drawCoinCounter(g2);

        g2.dispose();
    }

    private void drawCoinCounter(Graphics2D g2) {

        int x = getWidth() - 155;
        int y = 20;

        // Small rounded background
        g2.setColor(new Color(249, 239, 220, 235));
        g2.fillRoundRect(x, y, 125, 48, 22, 22);

        // Border
        g2.setColor(new Color(190, 155, 112));
        g2.drawRoundRect(x, y, 125, 48, 22, 22);

        // Coin icon
        g2.setColor(new Color(180, 126, 48));
        g2.fillOval(x + 13, y + 10, 28, 28);

        g2.setColor(gold);
        g2.fillOval(x + 16, y + 13, 22, 22);

        // Coin symbol
        g2.setColor(new Color(137, 91, 37));
        g2.setFont(new Font("Serif", Font.BOLD, 16));
        g2.drawString("$", x + 23, y + 30);

        // Coin amount
        g2.setColor(darkBrown);
        g2.setFont(new Font("SansSerif", Font.BOLD, 17));
        g2.drawString(String.valueOf(coins), x + 52, y + 30);
    }

    public void setCoins(int coins) {

        this.coins = coins;
        repaint();
    }

    public int getCoins() {

        return coins;
    }
}
