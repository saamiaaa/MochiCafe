
package environment;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import resources.ImageLoader;

public class CafeRenderer {

    private final CafeMap map;

    private BufferedImage background;

    // Isometric map position
    private final int originX = 500;
    private final int originY = 190;

    public CafeRenderer(CafeMap map) {

        this.map = map;

        background = ImageLoader.loadImage(
            "assets/background/cafe_background.jpeg"
        );
    }

    // MAIN RENDER METHOD

    public void draw(Graphics2D g2) {

        Graphics2D g = (Graphics2D) g2.create();

        // Draw generated cafe background
        if (background != null) {

            g.drawImage(
                background,
                0,
                0,
                1000,
                546,
                null
            );

        } else {

            System.out.println("Cafe background not found!");

        }

        // Draw furniture objects
        drawObjects(g);

        g.dispose();
    }

    // ISOMETRIC COORDINATES

    private int screenX(int col, int row) {

        return originX + (col - row) * 32;

    }

    private int screenY(int col, int row) {

        return originY + (col + row) * 16;

    }

    // DRAW OBJECTS IN DEPTH ORDER

    private void drawObjects(Graphics2D g) {

        ArrayList<CafeObject> sortedObjects =
            new ArrayList<>(map.getObjects());

        Collections.sort(
            sortedObjects,
            Comparator.comparingInt(
                object -> object.getCol() + object.getRow()
            )
        );

        for (CafeObject object : sortedObjects) {

            int x = screenX(
                object.getCol(),
                object.getRow()
            );

            int y = screenY(
                object.getCol(),
                object.getRow()
            );

            // Furniture sprites will be added here next.
            // For now, the generated background is displayed
            // without the old placeholder furniture drawings.

        }
    }
}
