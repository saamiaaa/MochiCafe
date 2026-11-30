
package environment;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import resources.ImageLoader;

public class CafeRenderer {

    private BufferedImage background;

    public CafeRenderer() {

        background = ImageLoader.loadImage(
            "assets/background/cafe_background.jpeg"
        );

    }

    public void draw(Graphics2D g2, int width, int height) {

        Graphics2D g = (Graphics2D) g2.create();

        // Smooth image scaling
        g.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        g.setRenderingHint(
            RenderingHints.KEY_RENDERING,
            RenderingHints.VALUE_RENDER_QUALITY
        );

        // Draw the complete cafe background
        if (background != null) {

            g.drawImage(
                background,
                0,
                0,
                width,
                height,
                null
            );

        } else {

            System.out.println(
                "Cafe background could not be loaded!"
            );

        }

        g.dispose();

    }
}
