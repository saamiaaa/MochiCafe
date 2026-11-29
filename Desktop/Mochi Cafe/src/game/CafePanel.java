
package game;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Font;

public class CafePanel extends JPanel {

    // Main colours
    private final Color wallColor = new Color(225, 216, 190);
    private final Color floorColor = new Color(190, 157, 119);
    private final Color sageGreen = new Color(135, 157, 119);
    private final Color darkBrown = new Color(91, 62, 47);
    private final Color cream = new Color(250, 240, 216);

    public CafePanel() {
        setBackground(cream);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        drawRoom(g2);
        drawWindows(g2);
        drawFloor(g2);
        drawCounter(g2);
        drawTables(g2);
        drawPlants(g2);
        drawGameInterface(g2);

        g2.dispose();
    }

    // Main café background
    private void drawRoom(Graphics2D g2) {

        g2.setColor(wallColor);
        g2.fillRect(0, 0, getWidth(), 400);

        // Wall decoration
        g2.setColor(new Color(202, 188, 157));
        g2.fillRect(0, 390, getWidth(), 12);

        // Wall panels
        g2.setColor(new Color(214, 201, 174));

        for (int x = 0; x < getWidth(); x += 200) {
            g2.drawLine(x, 0, x, 390);
        }
    }

    // Café windows
    private void drawWindows(Graphics2D g2) {

        int[][] windows = {
            {90, 65},
            {390, 65},
            {690, 65}
        };

        for (int[] window : windows) {

            int x = window[0];
            int y = window[1];

            // Window frame
            g2.setColor(darkBrown);
            g2.fillRoundRect(x - 5, y - 5, 175, 190, 12, 12);

            // Glass
            g2.setColor(new Color(191, 218, 190));
            g2.fillRoundRect(x, y, 165, 180, 8, 8);

            // Sunlight
            g2.setColor(new Color(238, 222, 164));
            g2.fillOval(x + 105, y + 15, 35, 35);

            // Window divisions
            g2.setColor(cream);
            g2.fillRect(x + 79, y, 7, 180);
            g2.fillRect(x, y + 85, 165, 7);

            // Outside greenery
            g2.setColor(sageGreen);
            g2.fillOval(x + 10, y + 115, 65, 45);
            g2.fillOval(x + 80, y + 125, 75, 40);
        }
    }

    // Wooden floor
    private void drawFloor(Graphics2D g2) {

        g2.setColor(floorColor);
        g2.fillRect(0, 402, getWidth(), getHeight() - 402);

        g2.setColor(new Color(165, 132, 98));

        for (int y = 410; y < getHeight(); y += 65) {
            g2.drawLine(0, y, getWidth(), y);
        }

        for (int x = 0; x < getWidth(); x += 150) {
            g2.drawLine(x, 402, x, getHeight());
        }
    }

    // Café counter
    private void drawCounter(Graphics2D g2) {

        // Counter shadow
        g2.setColor(new Color(90, 58, 43, 70));
        g2.fillRoundRect(340, 275, 340, 145, 18, 18);

        // Counter body
        g2.setColor(new Color(145, 103, 75));
        g2.fillRoundRect(330, 260, 340, 145, 18, 18);

        // Counter front
        g2.setColor(new Color(170, 126, 94));
        g2.fillRoundRect(340, 290, 320, 110, 12, 12);

        // Counter top
        g2.setColor(new Color(104, 75, 56));
        g2.fillRoundRect(320, 245, 360, 35, 12, 12);

        // Counter label
        g2.setColor(cream);
        g2.setFont(new Font("Serif", Font.BOLD, 22));
        g2.drawString("MOCHI CAFE", 425, 350);

        // Coffee machine
        g2.setColor(new Color(225, 215, 193));
        g2.fillRoundRect(370, 190, 75, 60, 10, 10);

        g2.setColor(darkBrown);
        g2.fillRoundRect(390, 205, 35, 25, 5, 5);

        // Cups
        g2.setColor(cream);
        g2.fillRoundRect(485, 210, 28, 35, 5, 5);
        g2.fillRoundRect(520, 210, 28, 35, 5, 5);

        // Coffee jars
        g2.setColor(new Color(196, 155, 104));
        g2.fillRoundRect(590, 205, 35, 40, 5, 5);
    }

    // Customer tables
    private void drawTables(Graphics2D g2) {

        drawTable(g2, 130, 460);
        drawTable(g2, 760, 455);
        drawTable(g2, 440, 530);
    }

    private void drawTable(Graphics2D g2, int x, int y) {

        // Table shadow
        g2.setColor(new Color(75, 49, 34, 60));
        g2.fillOval(x - 5, y + 15, 125, 55);

        // Table legs
        g2.setColor(darkBrown);
        g2.fillRect(x + 20, y + 25, 12, 45);
        g2.fillRect(x + 90, y + 25, 12, 45);

        // Tabletop
        g2.setColor(new Color(151, 108, 76));
        g2.fillOval(x, y, 120, 55);

        g2.setColor(new Color(184, 140, 105));
        g2.fillOval(x + 5, y + 3, 110, 45);

        // Small flower vase
        g2.setColor(sageGreen);
        g2.fillRect(x + 56, y + 12, 8, 15);

        g2.setColor(new Color(205, 135, 150));
        g2.fillOval(x + 48, y + 4, 12, 12);
        g2.fillOval(x + 61, y + 2, 12, 12);
    }

    // Decorative plants
    private void drawPlants(Graphics2D g2) {

        drawPlant(g2, 25, 330);
        drawPlant(g2, 890, 330);
    }

    private void drawPlant(Graphics2D g2, int x, int y) {

        // Pot
        g2.setColor(new Color(174, 112, 89));
        g2.fillRoundRect(x, y + 45, 65, 65, 8, 8);

        // Leaves
        g2.setColor(new Color(91, 132, 86));

        g2.fillOval(x - 10, y + 10, 40, 55);
        g2.fillOval(x + 20, y - 5, 40, 60);
        g2.fillOval(x + 35, y + 15, 40, 50);
        g2.fillOval(x + 5, y - 10, 35, 55);
    }

    // Top game interface
    private void drawGameInterface(Graphics2D g2) {

        // Top bar
        g2.setColor(new Color(250, 240, 216, 235));
        g2.fillRoundRect(20, 15, 960, 55, 18, 18);

        g2.setColor(darkBrown);
        g2.setFont(new Font("Serif", Font.BOLD, 23));
        g2.drawString("Mochi Cafe", 45, 50);

        // Coins
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2.drawString("Coins: 0", 830, 49);

        // Day indicator
        g2.setFont(new Font("SansSerif", Font.PLAIN, 15));
        g2.drawString("Day 1", 700, 48);
    }
}
