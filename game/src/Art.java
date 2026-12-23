import java.awt.*;
import java.awt.image.BufferedImage;

// Фоны и общие элементы интерфейса.
class Art {
    static final int DARK = 0x0A1020;
    static final int WHITE = 0xF3F5FF;
    static final int GOLD = 0xFFD477;
    static final int MINT = 0x7AF0C3;
    static final int PALE = 0xBBC9DD;

    static void box(Graphics2D g, int x, int y, int w, int h, int color) {
        g.setColor(new Color(color));
        g.fillRect(x, y, w, h);
    }

    static void gradient(Graphics2D g, int x, int y, int w, int h, int top, int bottom) {
        g.setPaint(new GradientPaint(x, y, new Color(top), x, y + h, new Color(bottom)));
        g.fillRect(x, y, w, h);
    }

    static void star(Graphics2D g, int x, int y, int size, int color) {
        Polygon shape = new Polygon();
        for (int i = 0; i < 10; i++) {
            double angle = i * Math.PI / 5;
            double radius = i % 2 == 0 ? size : size * 0.48;
            shape.addPoint(x + (int) (Math.sin(angle) * radius), y - (int) (Math.cos(angle) * radius));
        }
        g.setColor(new Color(color));
        g.fillPolygon(shape);
    }

    private static final BufferedImage forest = Resources.image("forest_bg.jpg");
    private static final BufferedImage desertSky = Resources.image("converted/Desert_background.png");
    private static final BufferedImage tree = Resources.image("converted/tree.png");
    private static final BufferedImage beach = Resources.image("beach.jpg");
    private static final BufferedImage dungeon = Resources.image("converted/dungeon.png");
    private static final BufferedImage grove = Resources.image("shroom_forest.png");

    // Сохраняем пропорции. verticalFocus сдвигает кадр от верха (0) к низу (1).
    static void cover(Graphics2D g, BufferedImage image, int w, int h, double verticalFocus) {
        double scale = Math.max((double) w / image.getWidth(), (double) h / image.getHeight());
        int width = (int) Math.ceil(image.getWidth() * scale);
        int height = (int) Math.ceil(image.getHeight() * scale);
        int y = (int) ((h - height) * verticalFocus);
        g.drawImage(image, (w - width) / 2, y, width, height, null);
    }

    static void landscape(Graphics2D g, boolean desert) {
        cover(g, desert ? desertSky : forest, 1200, 675, 0.5);
        g.setPaint(new GradientPaint(0, 0, new Color(6, 10, 29, 192),
                0, 675, new Color(6, 10, 29, 90)));
        g.fillRect(0, 0, 1200, 675);
    }

    static void zone(Graphics2D g, Camera camera) {
        switch (camera) {
            case TREE -> cover(g, tree, 1200, 675, 0.27);
            case BEACH -> cover(g, beach, 1200, 675, 0.0);
            case DUNGEON -> cover(g, dungeon, 1200, 675, 0.7);
            case GROVE -> cover(g, grove, 1200, 675, 0.5);
        }
    }

    // getSubimage(x, y, ширина, высота) выбирает комнату внутри исходного JPG.
    private static final BufferedImage woodenRoom =
            Resources.image("wooden_house.jpg").getSubimage(112, 265, 168, 95);
    private static final BufferedImage desertRoom =
            Resources.image("desert_house.jpg").getSubimage(294, 145, 336, 190);

    static void office(Graphics2D g, boolean desert) {
        BufferedImage room = desert ? desertRoom : woodenRoom;
        cover(g, room, Layout.WIDTH, Layout.HEIGHT, 0.5);
    }
}
