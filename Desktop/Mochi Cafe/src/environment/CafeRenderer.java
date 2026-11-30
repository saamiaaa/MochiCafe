package environment;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import resources.ImageLoader;

public class CafeRenderer {

    private final BufferedImage background;

    public CafeRenderer(String imagePath) {
        this.background = ImageLoader.loadImage(imagePath);
    }

    public void draw(Graphics2D g2, int width, int height) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        if (background != null) {
            g.drawImage(background, 0, 0, width, height, null);
        } else {
            // Visible placeholder room so you never get a blank screen
            g.setColor(new Color(248, 236, 214));
            g.fillRect(0, 0, width, height);

            g.setColor(new Color(186, 138, 96));
            g.fillRect(0, (int) (height * 0.72), width, (int) (height * 0.28));
        }

        g.dispose();
    }
}