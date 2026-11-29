
package environment;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import resources.ImageLoader;

public class CafeRenderer {

    private BufferedImage background;
    private BufferedImage counter;
    private BufferedImage fullSofaSet;
    private BufferedImage tableSet;

    public CafeRenderer(CafeMap map) {

        background = ImageLoader.loadImage(
            "assets/background/cafe_background.jpeg"
        );

        counter = ImageLoader.loadImage(
            "assets/furniture/counter.png"
        );

        fullSofaSet = ImageLoader.loadImage(
            "assets/furniture/full_sofa_set.png"
        );

        tableSet = ImageLoader.loadImage(
            "assets/furniture/table_set.png"
        );
    }

    public void draw(Graphics2D g2) {

        Graphics2D g = (Graphics2D) g2.create();

        // DRAW BACKGROUND
        if (background != null) {
            g.drawImage(
                background,
                0, 0,
                1000, 546,
                null
            );
        }

        // DRAW FURNITURE
        drawFurniture(g);

        g.dispose();
    }

    private void drawFurniture(Graphics2D g) {

        ArrayList<FurnitureSprite> furniture =
            new ArrayList<>();

        // --------------------------------
        // COUNTER - BACK WALL
        // --------------------------------

        addFurniture(
            furniture,
            counter,
            570, 270,
            260, 146
        );

        // --------------------------------
        // SOFA LOUNGE - LEFT SIDE
        // --------------------------------

        addFurniture(
            furniture,
            fullSofaSet,
            240, 410,
            205, 145
        );

        // --------------------------------
        // CUSTOMER TABLES
        // --------------------------------

        int tableWidth = 100;
        int tableHeight = 87;

        // BACK ROW

        addFurniture(
            furniture, tableSet,
            400, 325,
            tableWidth, tableHeight
        );

        addFurniture(
            furniture, tableSet,
            590, 325,
            tableWidth, tableHeight
        );

        // MIDDLE ROW

        addFurniture(
            furniture, tableSet,
            390, 390,
            tableWidth, tableHeight
        );

        addFurniture(
            furniture, tableSet,
            540, 395,
            tableWidth, tableHeight
        );

        addFurniture(
            furniture, tableSet,
            680, 390,
            tableWidth, tableHeight
        );

        // FRONT ROW

        addFurniture(
            furniture, tableSet,
            450, 450,
            tableWidth, tableHeight
        );

        addFurniture(
            furniture, tableSet,
            600, 450,
            tableWidth, tableHeight
        );

        // --------------------------------
        // SORT BACK TO FRONT
        // --------------------------------

        Collections.sort(
            furniture,
            Comparator.comparingInt(
                sprite -> sprite.bottomY
            )
        );

        // --------------------------------
        // RENDER ALL FURNITURE
        // --------------------------------

        for (FurnitureSprite sprite : furniture) {

            int x = sprite.centerX -
                    sprite.width / 2;

            int y = sprite.bottomY -
                    sprite.height;

            g.drawImage(
                sprite.image,
                x,
                y,
                sprite.width,
                sprite.height,
                null
            );
        }
    }

    // --------------------------------
    // ADD FURNITURE SPRITE
    // --------------------------------

    private void addFurniture(
        ArrayList<FurnitureSprite> furniture,
        BufferedImage image,
        int centerX,
        int bottomY,
        int width,
        int height
    ) {

        if (image != null) {

            furniture.add(
                new FurnitureSprite(
                    image,
                    centerX,
                    bottomY,
                    width,
                    height
                )
            );
        }
    }

    // --------------------------------
    // FURNITURE SPRITE CLASS
    // --------------------------------

    private static class FurnitureSprite {

        BufferedImage image;

        int centerX;
        int bottomY;

        int width;
        int height;

        FurnitureSprite(
            BufferedImage image,
            int centerX,
            int bottomY,
            int width,
            int height
        ) {

            this.image = image;

            this.centerX = centerX;
            this.bottomY = bottomY;

            this.width = width;
            this.height = height;
        }
    }
}
