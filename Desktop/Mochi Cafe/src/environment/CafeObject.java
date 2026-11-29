
package environment;

public class CafeObject {

    public enum Type {
        COUNTER,
        TABLE,
        PLANT,
        FLOWER_BED,
        CAT_TREE,
        CAT_BED,
        FOOD_BOWL,
        SHELF,
        LANTERN,
        RUG
    }

    private Type type;
    private int col;
    private int row;

    public CafeObject(Type type, int col, int row) {
        this.type = type;
        this.col = col;
        this.row = row;
    }

    public Type getType() {
        return type;
    }

    public int getCol() {
        return col;
    }

    public int getRow() {
        return row;
    }
}
