
package environment;

import java.util.ArrayList;

public class CafeMap {

    public static final int COLS = 12;
    public static final int ROWS = 8;

    public static final int TILE_WIDTH = 64;
    public static final int TILE_HEIGHT = 32;

    private ArrayList<CafeObject> objects;

    public CafeMap() {

        objects = new ArrayList<>();

        createCafe();
    }

    private void createCafe() {

        // MAIN CAFE

        objects.add(new CafeObject(
            CafeObject.Type.COUNTER, 2, 2
        ));

        objects.add(new CafeObject(
            CafeObject.Type.TABLE, 3, 5
        ));

        objects.add(new CafeObject(
            CafeObject.Type.TABLE, 6, 5
        ));

        objects.add(new CafeObject(
            CafeObject.Type.TABLE, 5, 2
        ));

        // PLANTS AND FLOWERS

        objects.add(new CafeObject(
            CafeObject.Type.PLANT, 0, 2
        ));

        objects.add(new CafeObject(
            CafeObject.Type.PLANT, 1, 7
        ));

        objects.add(new CafeObject(
            CafeObject.Type.FLOWER_BED, 0, 6
        ));

        objects.add(new CafeObject(
            CafeObject.Type.FLOWER_BED, 5, 7
        ));

        objects.add(new CafeObject(
            CafeObject.Type.FLOWER_BED, 7, 1
        ));

        objects.add(new CafeObject(
            CafeObject.Type.SHELF, 6, 1
        ));

        objects.add(new CafeObject(
            CafeObject.Type.LANTERN, 1, 3
        ));

        // PET ROOM

        objects.add(new CafeObject(
            CafeObject.Type.CAT_TREE, 9, 2
        ));

        objects.add(new CafeObject(
            CafeObject.Type.CAT_BED, 9, 5
        ));

        objects.add(new CafeObject(
            CafeObject.Type.FOOD_BOWL, 10, 6
        ));

        objects.add(new CafeObject(
            CafeObject.Type.RUG, 10, 4
        ));

        objects.add(new CafeObject(
            CafeObject.Type.PLANT, 11, 2
        ));

        objects.add(new CafeObject(
            CafeObject.Type.LANTERN, 11, 6
        ));
    }

    public ArrayList<CafeObject> getObjects() {
        return objects;
    }

    public boolean isPetRoom(int col, int row) {

        return col >= 8 && row >= 2 && row <= 6;
    }
}
