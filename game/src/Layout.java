import java.awt.Rectangle;

// Координаты одни и те же для рисования и проверки попадания мыши.
class Layout {
    static final int WIDTH = 1200;
    static final int HEIGHT = 675;
    static final Rectangle HELP = new Rectangle(953, 42, 189, 50);
    static final Rectangle START = new Rectangle(843, 552, 299, 71);
    static final Rectangle TABLET = new Rectangle(440, 599, 320, 76);

    // В обоих кадрах пол начинается на одной высоте.
    static final int FLOOR = 582;
    static final Rectangle GUIDE = new Rectangle(327, FLOOR - 246, 139, 246);
    static final Rectangle RIGHT = new Rectangle(950, FLOOR - 264, 156, 264);
    static final Rectangle LEFT = new Rectangle(86, FLOOR - 264, 156, 264);
    static final Rectangle TAX = new Rectangle(616, FLOOR - 258, 183, 258);
    static final Rectangle RESIDENT = new Rectangle(308, 184, 94, 159);
    static final Rectangle TRUFFLE = new Rectangle(344, 350, 100, 185);
    static final Rectangle BEACH_TAX = new Rectangle(177, 270, 129, 182);

    static Rectangle item(Item item, Camera camera) {
        return switch (item) {
            case SWORD -> new Rectangle(540, 385, 96, 96);
            case BOW -> new Rectangle(743, 457, 48, 96);
            case POTION -> camera == Camera.GROVE
                    ? new Rectangle(780, 478, 60, 78)
                    : new Rectangle(550, 501, 60, 78);
        };
    }
    static final Rectangle RETURN = new Rectangle(465, 445, 270, 62);

    static Rectangle card(Enemy enemy) {
        return new Rectangle(58 + 220 * enemy.ordinal(), 216, 204, 265);
    }

    static Rectangle camera(Camera camera) {
        int i = camera.ordinal();
        return new Rectangle(995 + i % 2 * 85, 467 + i / 2 * 85, 76, 76);
    }
}
