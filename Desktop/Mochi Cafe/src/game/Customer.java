package game;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.Deque;
import resources.ImageLoader;

public class Customer {

    public enum State {
        WALKING,
        WAITING,
        READY_TO_SERVE,
        LEAVING
    }

    private final BufferedImage idleFrame;
    private final BufferedImage happyFrame;

    private final String drinkOrder;
    private final int rewardCoins;

    private double x;
    private final double y;
    private final double targetX;
    private final double exitX;
    private final double walkSpeed;

    private final int spriteHeight;
    private final int spriteWidth;

    private final double maxPatienceSeconds;
    private double remainingPatienceSeconds;

    private State state = State.WALKING;
    private double bobPhase = 0.0;

    public Customer(
        String idlePath,
        String happyPath,
        String drinkOrder,
        int rewardCoins,
        double startX,
        double targetX,
        double exitX,
        double y,
        int height,
        double walkSpeed,
        double bottomKeepRatio,
        double maxPatienceSeconds
    ) {
        BufferedImage cleanedIdle = cleanWhiteBackground(ImageLoader.loadImage(idlePath));
        BufferedImage cleanedHappy = cleanWhiteBackground(ImageLoader.loadImage(happyPath));

        this.idleFrame = cropFromBottom(cleanedIdle, bottomKeepRatio);
        this.happyFrame = cropFromBottom(cleanedHappy, bottomKeepRatio);

        this.drinkOrder = drinkOrder;
        this.rewardCoins = rewardCoins;
        this.x = startX;
        this.targetX = targetX;
        this.exitX = exitX;
        this.y = y;
        this.spriteHeight = height;
        this.walkSpeed = walkSpeed;

        this.maxPatienceSeconds = maxPatienceSeconds;
        this.remainingPatienceSeconds = maxPatienceSeconds;

        BufferedImage ref = (idleFrame != null) ? idleFrame : happyFrame;
        if (ref != null && ref.getHeight() > 0) {
            double ratio = (double) ref.getWidth() / ref.getHeight();
            this.spriteWidth = (int) Math.round(height * ratio);
        } else {
            this.spriteWidth = height;
        }
    }

    private BufferedImage cropFromBottom(BufferedImage src, double keepRatio) {
        if (src == null) {
            return null;
        }
        double clamped = Math.max(0.35, Math.min(1.0, keepRatio));
        int newHeight = Math.max(1, (int) Math.round(src.getHeight() * clamped));
        return src.getSubimage(0, 0, src.getWidth(), newHeight);
    }

    private BufferedImage cleanWhiteBackground(BufferedImage src) {
        if (src == null) {
            return null;
        }

        int w = src.getWidth();
        int h = src.getHeight();

        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();

        boolean[][] visited = new boolean[w][h];
        Deque<int[]> queue = new ArrayDeque<>();

        for (int x = 0; x < w; x++) {
            queue.add(new int[]{x, 0});
            queue.add(new int[]{x, h - 1});
        }
        for (int y = 0; y < h; y++) {
            queue.add(new int[]{0, y});
            queue.add(new int[]{w - 1, y});
        }

        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};

        while (!queue.isEmpty()) {
            int[] pt = queue.poll();
            int cx = pt[0];
            int cy = pt[1];

            if (cx < 0 || cx >= w || cy < 0 || cy >= h || visited[cx][cy]) {
                continue;
            }
            visited[cx][cy] = true;

            int argb = out.getRGB(cx, cy);
            int r = (argb >> 16) & 0xff;
            int gr = (argb >> 8) & 0xff;
            int b = argb & 0xff;

            if (r >= 238 && gr >= 238 && b >= 238) {
                out.setRGB(cx, cy, 0x00000000);

                for (int i = 0; i < 4; i++) {
                    int nx = cx + dx[i];
                    int ny = cy + dy[i];
                    if (nx >= 0 && nx < w && ny >= 0 && ny < h && !visited[nx][ny]) {
                        queue.add(new int[]{nx, ny});
                    }
                }
            }
        }

        return out;
    }

    public void update(double deltaSeconds) {
        bobPhase += 0.14;

        if (state == State.WALKING) {
            if (x < targetX) {
                x = Math.min(x + walkSpeed, targetX);
            } else if (x > targetX) {
                x = Math.max(x - walkSpeed, targetX);
            }
            if (Math.abs(x - targetX) < 0.5) {
                x = targetX;
                state = State.WAITING;
            }
        } else if (state == State.WAITING || state == State.READY_TO_SERVE) {
            if (state == State.WAITING) {
                remainingPatienceSeconds = Math.max(0.0, remainingPatienceSeconds - deltaSeconds);
                if (remainingPatienceSeconds <= 0.0) {
                    state = State.LEAVING;
                }
            }
        } else if (state == State.LEAVING) {
            if (x < exitX) {
                x = Math.min(x + walkSpeed * 1.15, exitX);
            } else if (x > exitX) {
                x = Math.max(x - walkSpeed * 1.15, exitX);
            }
        }
    }

    public boolean hasExited() {
        return state == State.LEAVING && Math.abs(x - exitX) < 0.5;
    }

    public void markReadyToServe() {
        if (state == State.WAITING) {
            state = State.READY_TO_SERVE;
        }
    }

    public void receiveDrinkAndLeave() {
        state = State.LEAVING;
    }

    public State getState() {
        return state;
    }

    public String getDrinkOrder() {
        return drinkOrder;
    }

    public int getRewardCoins() {
        return rewardCoins;
    }

    public double getPatienceRatio() {
        if (maxPatienceSeconds <= 0) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, remainingPatienceSeconds / maxPatienceSeconds));
    }

    public void draw(Graphics2D g2, int panelWidth, int panelHeight) {
        BufferedImage active = (state == State.LEAVING && happyFrame != null && remainingPatienceSeconds > 0)
            ? happyFrame
            : idleFrame;

        if (active == null) {
            return;
        }

        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        double scaleX = panelWidth / 1000.0;
        double scaleY = panelHeight / 650.0;

        double bobOffset = (state == State.WALKING || state == State.LEAVING)
            ? Math.sin(bobPhase * 1.8) * 3.0
            : Math.sin(bobPhase) * 1.4;

        int drawX = (int) Math.round(x * scaleX);
        int drawY = (int) Math.round((y + bobOffset) * scaleY);
        int drawW = (int) Math.round(spriteWidth * scaleX);
        int drawH = (int) Math.round(spriteHeight * scaleY);

        g.drawImage(active, drawX, drawY, drawW, drawH, null);

        if (state == State.WAITING || state == State.READY_TO_SERVE) {
            drawOrderAndPatienceBubble(g, drawX + drawW / 2, drawY - 8);
        }

        g.dispose();
    }

    private void drawOrderAndPatienceBubble(Graphics2D g, int centerX, int bottomY) {
        int boxW = 176;
        int boxH = 50;
        int boxX = centerX - boxW / 2;
        int boxY = bottomY - boxH;

        g.setColor(new Color(255, 250, 240, 248));
        g.fillRoundRect(boxX, boxY, boxW, boxH, 16, 16);

        g.setColor(state == State.READY_TO_SERVE ? new Color(92, 152, 96) : new Color(145, 104, 76));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(boxX, boxY, boxW, boxH, 16, 16);

        g.setColor(new Color(91, 65, 54));
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        String title = (state == State.READY_TO_SERVE)
            ? "Ready! Click to Serve"
            : drinkOrder;
        int textW = g.getFontMetrics().stringWidth(title);
        g.drawString(title, boxX + (boxW - textW) / 2, boxY + 19);

        // Patience bar
        int barX = boxX + 14;
        int barY = boxY + 28;
        int barW = boxW - 28;
        int barH = 10;

        g.setColor(new Color(226, 212, 192));
        g.fillRoundRect(barX, barY, barW, barH, 8, 8);

        double ratio = getPatienceRatio();
        int fillW = (int) Math.round(barW * ratio);
        Color barColor = ratio > 0.5
            ? new Color(139, 186, 118)
            : (ratio > 0.25 ? new Color(235, 181, 82) : new Color(214, 106, 92));

        g.setColor(barColor);
        g.fillRoundRect(barX, barY, fillW, barH, 8, 8);

        g.setColor(new Color(145, 104, 76));
        g.drawRoundRect(barX, barY, barW, barH, 8, 8);
    }

    public boolean containsClick(int clickX, int clickY, int panelWidth, int panelHeight) {
        double scaleX = panelWidth / 1000.0;
        double scaleY = panelHeight / 650.0;

        int drawX = (int) Math.round(x * scaleX);
        int drawY = (int) Math.round(y * scaleY);
        int drawW = (int) Math.round(spriteWidth * scaleX);
        int drawH = (int) Math.round(spriteHeight * scaleY);

        return clickX >= drawX && clickX <= drawX + drawW
            && clickY >= drawY - 60 && clickY <= drawY + drawH;
    }
}