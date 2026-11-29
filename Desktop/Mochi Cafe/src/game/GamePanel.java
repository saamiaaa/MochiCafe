
package game;

import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.Timer;
import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.border.AbstractBorder;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.RenderingHints;
import java.awt.BasicStroke;
import java.awt.Insets;
import java.awt.image.BufferedImage;

import resources.ImageLoader;

public class GamePanel extends JPanel {

    // IMAGES

    private BufferedImage background;
    private BufferedImage logo;
    private BufferedImage[] samFrames;

    // LOGO

    private final int LOGO_WIDTH = 350;

    // SAM

    private final int SAM_X = 600;
    private final int SAM_Y = 190;

    private final int SAM_WIDTH = 300;
    private final int SAM_HEIGHT = 500;

    private int startY = -1;
    private int samY;

    // ANIMATION

    private int currentFrame = 0;
    private double entranceProgress = 0;

    private boolean entranceFinished = false;
    private int animationCounter = 0;

    private Timer animationTimer;

    // GAME STATE

    private boolean gameStarted = false;

    // SETTINGS

    private boolean soundEnabled = true;
    private boolean musicEnabled = true;

    private JButton startButton;
    private JButton settingsButton;

    // CONSTRUCTOR

    public GamePanel() {

        setLayout(null);

        // Load background

        background = ImageLoader.loadImage(
            "assets/background/welcome_bg.png"
        );

        // Load logo

        logo = ImageLoader.loadImage(
            "assets/logo/MochiCafe.png"
        );

        // Load Sam's frames

        samFrames = new BufferedImage[4];

        samFrames[0] = ImageLoader.loadImage(
            "assets/characters/sam_1.png"
        );

        samFrames[1] = ImageLoader.loadImage(
            "assets/characters/sam_2.png"
        );

        samFrames[2] = ImageLoader.loadImage(
            "assets/characters/sam_3.png"
        );

        samFrames[3] = ImageLoader.loadImage(
            "assets/characters/sam_4.png"
        );

        // SETTINGS BUTTON

        settingsButton = new JButton("⚙");

        settingsButton.setBounds(25, 20, 60, 60);

        settingsButton.setFont(
            new Font("SansSerif", Font.BOLD, 34)
        );

        settingsButton.setForeground(
            new Color(91, 105, 77)
        );

        settingsButton.setBackground(
            new Color(255, 248, 226)
        );

        settingsButton.setFocusPainted(false);
        settingsButton.setBorderPainted(true);

        settingsButton.setBorder(new RoundedBorder());

        settingsButton.setOpaque(true);
        settingsButton.setContentAreaFilled(true);

        add(settingsButton);

        settingsButton.addActionListener(e -> openSettings());

        // START GAME BUTTON

        startButton = new CartoonButton("START GAME");

        startButton.setBounds(155, 465, 230, 65);

        add(startButton);

        startButton.addActionListener(e -> {

            gameStarted = true;

            animationTimer.stop();

            startButton.setVisible(false);

            repaint();

        });

        // SAM'S ANIMATION TIMER

        animationTimer = new Timer(30, e -> {

            // Sam enters from the bottom

            if (!entranceFinished) {

                entranceProgress += 0.02;

                if (entranceProgress >= 1) {

                    entranceProgress = 1;
                    entranceFinished = true;

                }

            }

            // Sam slowly waves

            else {

                animationCounter++;

                if (animationCounter >= 20) {

                    animationCounter = 0;

                    currentFrame++;

                    if (currentFrame >= samFrames.length) {
                        currentFrame = 0;
                    }

                }

            }

            repaint();

        });

        animationTimer.start();

    }

    // SETTINGS MENU

    private void openSettings() {

        JPopupMenu settingsMenu = new JPopupMenu();

        settingsMenu.setBackground(
            new Color(255, 248, 226)
        );

        settingsMenu.setFont(
            new Font("SansSerif", Font.PLAIN, 15)
        );

        // Sound effects

        JCheckBoxMenuItem soundOption =
            new JCheckBoxMenuItem("Sound effects", soundEnabled);

        soundOption.addActionListener(e -> {

            soundEnabled = soundOption.isSelected();

        });

        // Background music

        JCheckBoxMenuItem musicOption =
            new JCheckBoxMenuItem("Background music", musicEnabled);

        musicOption.addActionListener(e -> {

            musicEnabled = musicOption.isSelected();

        });

        settingsMenu.add(soundOption);
        settingsMenu.add(musicOption);

        settingsMenu.addSeparator();

        // Return to welcome screen

        JMenuItem titleOption =
            new JMenuItem("Return to title");

        titleOption.addActionListener(e -> {

            showWelcomeScreen();

        });

        settingsMenu.add(titleOption);

        // Exit game

        JMenuItem exitOption =
            new JMenuItem("Exit game");

        exitOption.addActionListener(e -> {

            System.exit(0);

        });

        settingsMenu.add(exitOption);

        settingsMenu.show(
            settingsButton,
            0,
            settingsButton.getHeight()
        );

    }

    // RETURN TO WELCOME SCREEN

    private void showWelcomeScreen() {

        gameStarted = false;

        startButton.setVisible(true);

        // Reset Sam's animation

        currentFrame = 0;
        entranceProgress = 0;
        entranceFinished = false;
        animationCounter = 0;

        startY = -1;

        animationTimer.start();

        repaint();

    }

    // DRAW EVERYTHING

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setRenderingHint(
            RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        // SHOW THE NEW SCREEN AFTER START

        if (gameStarted) {

            drawTransitionScreen(g2);

            g2.dispose();

            return;

        }

        // BACKGROUND

        if (background != null) {

            g2.drawImage(
                background,
                0, 0,
                getWidth(), getHeight(),
                this
            );

        }

        // LOGO - PRESERVE ORIGINAL PROPORTIONS

        if (logo != null) {

            int maxWidth = 650;
            int maxHeight = 300;

            double scale = Math.min(
                maxWidth / (double) logo.getWidth(),
                maxHeight / (double) logo.getHeight()
            );

            int logoWidth = (int) (logo.getWidth() * scale);
            int logoHeight = (int) (logo.getHeight() * scale);

            int logoX = (getWidth() - logoWidth) / 2;
            int logoY = 25;

            g2.drawImage(
                logo,
                logoX, logoY,
                logoWidth, logoHeight,
                this
            );

        }

        // WELCOME BUBBLE

        drawWelcomeBubble(g2);

        // SAM'S ENTRANCE

        if (startY == -1) {

            startY = getHeight() + 20;

            samY = startY;

        }

        double smoothProgress =
            1 - Math.pow(1 - entranceProgress, 3);

        samY = (int) (
            startY + (SAM_Y - startY) * smoothProgress
        );

        // DRAW SAM

        if (samFrames[currentFrame] != null) {

            g2.drawImage(
                samFrames[currentFrame],
                SAM_X, samY,
                SAM_WIDTH, SAM_HEIGHT,
                this
            );

        }

        g2.dispose();

    }

    // CARTOON WELCOME BUBBLE

    private void drawWelcomeBubble(Graphics2D g2) {

        int x = 85;
        int y = 275;

        int width = 375;
        int height = 155;

        // Shadow

        g2.setColor(new Color(65, 48, 39, 100));

        g2.fillRoundRect(
            x + 7, y + 8,
            width, height,
            40, 40
        );

        // Cream background

        g2.setColor(new Color(255, 248, 226));

        g2.fillRoundRect(
            x, y,
            width, height,
            40, 40
        );

        // Border

        g2.setColor(new Color(105, 76, 59));

        g2.setStroke(new BasicStroke(5));

        g2.drawRoundRect(
            x, y,
            width, height,
            40, 40
        );

        // Main heading

        String heading = "Welcome to Mochi Cafe!";

        g2.setFont(
            new Font("Chalkboard", Font.BOLD, 29)
        );

        FontMetrics fm = g2.getFontMetrics();

        int headingX =
            x + (width - fm.stringWidth(heading)) / 2;

        g2.setColor(new Color(115, 75, 69));

        g2.drawString(
            heading,
            headingX,
            y + 65
        );

        // Short subtitle

        String subtitle = "Your cozy little adventure awaits!";

        g2.setFont(
            new Font("Chalkboard", Font.BOLD, 19)
        );

        fm = g2.getFontMetrics();

        int subtitleX =
            x + (width - fm.stringWidth(subtitle)) / 2;

        g2.setColor(new Color(133, 112, 94));

        g2.drawString(
            subtitle,
            subtitleX,
            y + 108
        );

    }

    // NEW TRANSITION SCREEN

    private void drawTransitionScreen(Graphics2D g2) {

        g2.setColor(new Color(239, 232, 215));

        g2.fillRect(
            0, 0,
            getWidth(), getHeight()
        );

        // Decorative central card

        g2.setColor(new Color(255, 248, 226));

        g2.fillRoundRect(
            190, 190,
            620, 260,
            45, 45
        );

        g2.setColor(new Color(105, 76, 59));

        g2.setStroke(new BasicStroke(5));

        g2.drawRoundRect(
            190, 190,
            620, 260,
            45, 45
        );

        // Message

        g2.setFont(
            new Font("Chalkboard", Font.BOLD, 32)
        );

        String message = "A new day is blooming...";

        FontMetrics fm = g2.getFontMetrics();

        int textX =
            (getWidth() - fm.stringWidth(message)) / 2;

        g2.setColor(new Color(115, 75, 69));

        g2.drawString(
            message,
            textX, 310
        );

        // Subtitle

        g2.setFont(
            new Font("Chalkboard", Font.PLAIN, 20)
        );

        String subtitle = "Preparing your little garden cafe";

        fm = g2.getFontMetrics();

        textX =
            (getWidth() - fm.stringWidth(subtitle)) / 2;

        g2.setColor(new Color(133, 112, 94));

        g2.drawString(
            subtitle,
            textX, 355
        );

    }

    // CARTOON BUTTON CLASS

    private class CartoonButton extends JButton {

        public CartoonButton(String text) {

            super(text);

            setFont(
                new Font("Chalkboard", Font.BOLD, 22)
            );

            setForeground(Color.WHITE);

            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);

        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            // Shadow

            g2.setColor(new Color(75, 65, 53));

            g2.fillRoundRect(
                3, 6,
                getWidth() - 6,
                getHeight() - 6,
                30, 30
            );

            // Button

            g2.setColor(new Color(150, 174, 133));

            g2.fillRoundRect(
                3, 2,
                getWidth() - 6,
                getHeight() - 10,
                30, 30
            );

            // Outline

            g2.setColor(new Color(91, 105, 77));

            g2.setStroke(new BasicStroke(4));

            g2.drawRoundRect(
                3, 2,
                getWidth() - 6,
                getHeight() - 10,
                30, 30
            );

            // Text

            FontMetrics fm = g2.getFontMetrics();

            int textX =
                (getWidth() - fm.stringWidth(getText())) / 2;

            int textY =
                (getHeight() - 10 - fm.getHeight()) / 2
                + fm.getAscent() + 2;

            g2.setColor(Color.WHITE);

            g2.drawString(
                getText(),
                textX, textY
            );

            g2.dispose();

        }

    }

    // ROUNDED BORDER FOR SETTINGS BUTTON

    private class RoundedBorder extends AbstractBorder {

        @Override
        public void paintBorder(
            java.awt.Component c,
            Graphics g,
            int x,
            int y,
            int width,
            int height
        ) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setColor(new Color(105, 76, 59));

            g2.setStroke(new BasicStroke(3));

            g2.drawRoundRect(
                x + 1, y + 1,
                width - 3, height - 3,
                22, 22
            );

            g2.dispose();

        }

        @Override
        public Insets getBorderInsets(java.awt.Component c) {

            return new Insets(5, 5, 5, 5);

        }

    }

}
