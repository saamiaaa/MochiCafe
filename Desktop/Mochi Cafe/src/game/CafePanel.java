package game;

import environment.CafeRenderer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import javax.swing.Timer;

public class CafePanel extends JPanel {

    private enum ScreenMode {
        COUNTER_VIEW,
        DRINK_PREP_VIEW
    }

    private enum DrinkRecipe {
        MATCHA_LATTE("Matcha Latte", "Warm Milk", "Whisked Matcha", "Foam Cloud", new Color(142, 184, 118), 20),
        STRAWBERRY_MILK("Strawberry Milk", "Chilled Milk", "Berry Syrup", "Whipped Cream", new Color(235, 136, 154), 20),
        CARAMEL_COFFEE("Caramel Coffee", "Espresso Shot", "Caramel Drizzle", "Cream Swirl", new Color(188, 134, 82), 22),
        LAVENDER_TEA("Lavender Tea", "Hot Water", "Lavender Steep", "Honey Drop", new Color(176, 152, 214), 22),
        ICED_MOCHA("Iced Mocha", "Cold Brew", "Cocoa Blend", "Ice & Choco", new Color(118, 82, 62), 25);

        final String displayName;
        final String step1Label;
        final String step2Label;
        final String step3Label;
        final Color accentColor;
        final int coins;

        DrinkRecipe(String displayName, String s1, String s2, String s3, Color accentColor, int coins) {
            this.displayName = displayName;
            this.step1Label = s1;
            this.step2Label = s2;
            this.step3Label = s3;
            this.accentColor = accentColor;
            this.coins = coins;
        }

        static DrinkRecipe fromName(String name) {
            for (DrinkRecipe r : values()) {
                if (r.displayName.equals(name)) {
                    return r;
                }
            }
            return MATCHA_LATTE;
        }
    }

    private static final String BG_PATH = "assets/background/cafe_counter_bg.jpeg";
    private static final String IDLE_SPRITE = "assets/characters/customer_vest_idle.jpeg";
    private static final String HAPPY_SPRITE = "assets/characters/customer_vest_happy.jpeg";

    private static final double START_X = 680.0;
    private static final double TARGET_X = 525.0;
    private static final double EXIT_X = 760.0;
    private static final double CUSTOMER_Y = 170.0;
    private static final int CUSTOMER_HEIGHT = 255;
    private static final double WALK_SPEED = 4.0;
    private static final double BOTTOM_KEEP_RATIO = 0.62;
    private static final double PATIENCE_SECONDS = 18.0;

    private final CafeRenderer cafeRenderer;
    private Customer currentCustomer;
    private final Timer gameLoop;
    private Timer respawnTimer;

    private ScreenMode screenMode = ScreenMode.COUNTER_VIEW;
    private int prepStep = 0; // 0 -> 1 -> 2 -> 3 (done)
    private String statusMessage = "";

    private final Rectangle step1Btn = new Rectangle(230, 420, 170, 52);
    private final Rectangle step2Btn = new Rectangle(415, 420, 170, 52);
    private final Rectangle step3Btn = new Rectangle(600, 420, 170, 52);
    private final Rectangle backToCounterBtn = new Rectangle(415, 500, 170, 44);
    private final Rectangle openPrepBtn = new Rectangle(35, 565, 175, 46);

    private int coins = 0;
    private int popupAmount = 0;
    private double popupY = 0;
    private int popupAlpha = 0;

    public CafePanel() {
        this.cafeRenderer = new CafeRenderer(BG_PATH);
        spawnNextCustomer();

        setBackground(new Color(248, 236, 214));
        setOpaque(true);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });

        this.gameLoop = new Timer(16, e -> {
            boolean needsRepaint = false;

            if (currentCustomer != null) {
                currentCustomer.update(0.016);
                needsRepaint = true;

                if (currentCustomer.getState() == Customer.State.LEAVING
                    && currentCustomer.getPatienceRatio() <= 0.0
                    && screenMode == ScreenMode.DRINK_PREP_VIEW) {
                    screenMode = ScreenMode.COUNTER_VIEW;
                    statusMessage = "Customer ran out of patience!";
                }

                if (currentCustomer.hasExited()) {
                    currentCustomer = null;
                    scheduleNextCustomer();
                }
            }

            if (popupAlpha > 0) {
                popupY -= 1.2;
                popupAlpha = Math.max(0, popupAlpha - 5);
                needsRepaint = true;
            }

            if (needsRepaint) {
                repaint();
            }
        });
        this.gameLoop.start();
    }

    private void handleMouseClick(int mx, int my) {
        int w = getWidth();
        int h = getHeight();

        if (screenMode == ScreenMode.COUNTER_VIEW) {
            if (currentCustomer == null) {
                return;
            }

            // Click "Make Drink" button while customer is waiting
            if (currentCustomer.getState() == Customer.State.WAITING && openPrepBtn.contains(mx, my)) {
                openDrinkPrep();
                return;
            }

            if (currentCustomer.containsClick(mx, my, w, h)) {
                if (currentCustomer.getState() == Customer.State.WAITING) {
                    openDrinkPrep();
                } else if (currentCustomer.getState() == Customer.State.READY_TO_SERVE) {
                    serveReadyCustomer(mx, my);
                }
            }
        } else {
            if (currentCustomer == null) {
                screenMode = ScreenMode.COUNTER_VIEW;
                return;
            }

            if (step1Btn.contains(mx, my) && prepStep == 0) {
                prepStep = 1;
                statusMessage = "Added base!";
            } else if (step2Btn.contains(mx, my) && prepStep == 1) {
                prepStep = 2;
                statusMessage = "Mixed in flavor!";
            } else if (step3Btn.contains(mx, my) && prepStep == 2) {
                prepStep = 3;
                currentCustomer.markReadyToServe();
                statusMessage = currentCustomer.getDrinkOrder() + " is ready to serve!";
            } else if (backToCounterBtn.contains(mx, my)) {
                screenMode = ScreenMode.COUNTER_VIEW;
            }
            repaint();
        }
    }

    private void openDrinkPrep() {
        prepStep = 0;
        statusMessage = "Follow steps 1 → 2 → 3 to make " + currentCustomer.getDrinkOrder();
        screenMode = ScreenMode.DRINK_PREP_VIEW;
        repaint();
    }

    private void serveReadyCustomer(int clickX, int clickY) {
        int earned = currentCustomer.getRewardCoins();
        coins += earned;

        popupAmount = earned;
        popupY = clickY - 12;
        popupAlpha = 255;
        statusMessage = "Served " + currentCustomer.getDrinkOrder() + " (+" + earned + " coins)";

        currentCustomer.receiveDrinkAndLeave();
        repaint();
    }

    private void scheduleNextCustomer() {
        if (respawnTimer != null && respawnTimer.isRunning()) {
            return;
        }
        respawnTimer = new Timer(900, ev -> spawnNextCustomer());
        respawnTimer.setRepeats(false);
        respawnTimer.start();
    }

    private void spawnNextCustomer() {
        DrinkRecipe[] menu = DrinkRecipe.values();
        DrinkRecipe chosen = menu[(int) (Math.random() * menu.length)];

        prepStep = 0;
        statusMessage = "";
        currentCustomer = new Customer(
            IDLE_SPRITE,
            HAPPY_SPRITE,
            chosen.displayName,
            chosen.coins,
            START_X,
            TARGET_X,
            EXIT_X,
            CUSTOMER_Y,
            CUSTOMER_HEIGHT,
            WALK_SPEED,
            BOTTOM_KEEP_RATIO,
            PATIENCE_SECONDS
        );
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        cafeRenderer.draw(g2, w, h);

        if (currentCustomer != null) {
            currentCustomer.draw(g2, w, h);
        }

        if (screenMode == ScreenMode.COUNTER_VIEW) {
            drawCounterActionButton(g2);
        } else {
            drawDrinkPrepScreen(g2, w, h);
        }

        drawStatusBanner(g2);
        drawCoinPopup(g2, w / 2 - 20);
        drawCoinBadge(g2, w);

        g2.dispose();
    }

    private void drawCounterActionButton(Graphics2D g2) {
        if (currentCustomer == null || currentCustomer.getState() != Customer.State.WAITING) {
            return;
        }

        g2.setColor(new Color(255, 249, 236, 245));
        g2.fillRoundRect(openPrepBtn.x, openPrepBtn.y, openPrepBtn.width, openPrepBtn.height, 16, 16);

        g2.setColor(new Color(145, 104, 76));
        g2.setStroke(new BasicStroke(2.2f));
        g2.drawRoundRect(openPrepBtn.x, openPrepBtn.y, openPrepBtn.width, openPrepBtn.height, 16, 16);

        g2.setColor(new Color(91, 65, 54));
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        String label = "Make Drink";
        int tw = g2.getFontMetrics().stringWidth(label);
        g2.drawString(label, openPrepBtn.x + (openPrepBtn.width - tw) / 2, openPrepBtn.y + 28);
    }

    private void drawDrinkPrepScreen(Graphics2D g2, int panelWidth, int panelHeight) {
        // Soft warm overlay so the drink station pops clearly
        g2.setColor(new Color(62, 42, 28, 125));
        g2.fillRect(0, 0, panelWidth, panelHeight);

        int cardW = 580;
        int cardH = 380;
        int cardX = (panelWidth - cardW) / 2;
        int cardY = 180;

        g2.setColor(new Color(253, 246, 232));
        g2.fillRoundRect(cardX, cardY, cardW, cardH, 24, 24);

        g2.setColor(new Color(156, 114, 82));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(cardX, cardY, cardW, cardH, 24, 24);

        DrinkRecipe recipe = (currentCustomer != null)
            ? DrinkRecipe.fromName(currentCustomer.getDrinkOrder())
            : DrinkRecipe.MATCHA_LATTE;

        g2.setColor(new Color(91, 65, 54));
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        String heading = "Drink Station: " + recipe.displayName;
        int hw = g2.getFontMetrics().stringWidth(heading);
        g2.drawString(heading, cardX + (cardW - hw) / 2, cardY + 38);

        // Patience reminder inside prep screen
        if (currentCustomer != null) {
            int pBarW = 240;
            int pBarX = cardX + (cardW - pBarW) / 2;
            int pBarY = cardY + 52;
            g2.setColor(new Color(225, 210, 190));
            g2.fillRoundRect(pBarX, pBarY, pBarW, 12, 8, 8);
            g2.setColor(new Color(139, 186, 118));
            g2.fillRoundRect(pBarX, pBarY, (int) Math.round(pBarW * currentCustomer.getPatienceRatio()), 12, 8, 8);
        }

        // Cup preview in center
        int cupW = 90;
        int cupH = 115;
        int cupX = cardX + (cardW - cupW) / 2;
        int cupY = cardY + 82;

        g2.setColor(new Color(255, 255, 255, 190));
        g2.fillRoundRect(cupX, cupY, cupW, cupH, 18, 18);

        if (prepStep >= 1) {
            int fillH = (int) Math.round(cupH * (prepStep / 3.0));
            g2.setColor(recipe.accentColor);
            g2.fillRoundRect(cupX + 4, cupY + cupH - fillH, cupW - 8, fillH - 4, 14, 14);
        }

        g2.setColor(new Color(112, 78, 54));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRoundRect(cupX, cupY, cupW, cupH, 18, 18);

        // Align step buttons dynamically around the centered card
        step1Btn.setBounds(cardX + 25, cardY + 225, 170, 52);
        step2Btn.setBounds(cardX + 205, cardY + 225, 170, 52);
        step3Btn.setBounds(cardX + 385, cardY + 225, 170, 52);
        backToCounterBtn.setBounds(cardX + (cardW - 170) / 2, cardY + 298, 170, 44);

        drawStepButton(g2, step1Btn, "1. " + recipe.step1Label, prepStep >= 1, prepStep == 0);
        drawStepButton(g2, step2Btn, "2. " + recipe.step2Label, prepStep >= 2, prepStep == 1);
        drawStepButton(g2, step3Btn, "3. " + recipe.step3Label, prepStep >= 3, prepStep == 2);

        // Back / Serve button
        g2.setColor(prepStep >= 3 ? new Color(126, 178, 112) : new Color(235, 222, 202));
        g2.fillRoundRect(backToCounterBtn.x, backToCounterBtn.y, backToCounterBtn.width, backToCounterBtn.height, 14, 14);
        g2.setColor(new Color(112, 78, 54));
        g2.drawRoundRect(backToCounterBtn.x, backToCounterBtn.y, backToCounterBtn.width, backToCounterBtn.height, 14, 14);

        g2.setColor(new Color(91, 65, 54));
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        String backText = prepStep >= 3 ? "Back to Counter" : "Back";
        int btw = g2.getFontMetrics().stringWidth(backText);
        g2.drawString(backText, backToCounterBtn.x + (backToCounterBtn.width - btw) / 2, backToCounterBtn.y + 27);
    }

    private void drawStepButton(Graphics2D g2, Rectangle rect, String text, boolean done, boolean activeNext) {
        Color fill = done
            ? new Color(176, 214, 162)
            : (activeNext ? new Color(255, 240, 205) : new Color(240, 232, 220));

        g2.setColor(fill);
        g2.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 14, 14);

        g2.setColor(activeNext ? new Color(196, 128, 58) : new Color(145, 104, 76));
        g2.setStroke(new BasicStroke(activeNext ? 2.5f : 1.8f));
        g2.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 14, 14);

        g2.setColor(new Color(91, 65, 54));
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        int tw = g2.getFontMetrics().stringWidth(text);
        g2.drawString(text, rect.x + (rect.width - tw) / 2, rect.y + 31);
    }

    private void drawStatusBanner(Graphics2D g2) {
        if (statusMessage == null || statusMessage.isEmpty()) {
            return;
        }
        g2.setColor(new Color(255, 250, 240, 235));
        g2.fillRoundRect(35, 45, 360, 36, 14, 14);
        g2.setColor(new Color(145, 104, 76));
        g2.drawRoundRect(35, 45, 360, 36, 14, 14);

        g2.setColor(new Color(91, 65, 54));
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.drawString(statusMessage, 48, 68);
    }

    private void drawCoinPopup(Graphics2D g2, int x) {
        if (popupAlpha <= 0 || popupAmount <= 0) {
            return;
        }

        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2.setColor(new Color(180, 126, 48, popupAlpha));
        g2.drawString("+" + popupAmount, x, (int) Math.round(popupY));
    }

    private void drawCoinBadge(Graphics2D g2, int panelWidth) {
        int x = panelWidth - 155;
        int y = 45;

        g2.setColor(new Color(249, 239, 220, 235));
        g2.fillRoundRect(x, y, 125, 48, 22, 22);

        g2.setColor(new Color(190, 155, 112));
        g2.drawRoundRect(x, y, 125, 48, 22, 22);

        g2.setColor(new Color(180, 126, 48));
        g2.fillOval(x + 13, y + 10, 28, 28);

        g2.setColor(new Color(226, 174, 75));
        g2.fillOval(x + 16, y + 13, 22, 22);

        g2.setColor(new Color(137, 91, 37));
        g2.setFont(new Font("Serif", Font.BOLD, 16));
        g2.drawString("$", x + 23, y + 30);

        g2.setColor(new Color(91, 65, 54));
        g2.setFont(new Font("SansSerif", Font.BOLD, 17));
        g2.drawString(String.valueOf(coins), x + 52, y + 30);
    }

    public int getCoins() {
        return coins;
    }
}