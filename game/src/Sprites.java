import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.EnumMap;

class Sprites extends Art {
    private static final EnumMap<Enemy, BufferedImage> actors = new EnumMap<>(Enemy.class);
    private static final EnumMap<Item, BufferedImage> items = new EnumMap<>(Item.class);
    private static final BufferedImage coins = Resources.image("converted/coin.png");

    static {
        BufferedImage guide = Resources.image("1.jpg").getSubimage(92, 0, 566, 1000);
        BufferedImage merchant = Resources.image("2.jpg").getSubimage(133, 0, 294, 501);
        actors.put(Enemy.GUIDE, Resources.character(guide, 13, 23));
        actors.put(Enemy.MERCHANT, Resources.character(merchant, 13, 22));
        actors.put(Enemy.TRUFFLE, Resources.image("converted/3.png"));
        actors.put(Enemy.DRYAD, Resources.character(Resources.image("4.png"), 13, 22));
        actors.put(Enemy.COLLECTOR, Resources.image("converted/5.png"));
        items.put(Item.SWORD, Resources.image("converted/Wooden_Sword.png"));
        items.put(Item.BOW, Resources.image("converted/Wooden_Bow.png"));
        items.put(Item.POTION, Resources.image("converted/Lesser_Healing_Potion.png"));
    }

    static void enemy(Graphics2D g, Enemy enemy, int center, int feet, int height) {
        BufferedImage image = actors.get(enemy);
        int width = image.getWidth() * height / image.getHeight();
        g.drawImage(image, center - width / 2, feet - height, width, height, null);
    }

    static void actor(Graphics2D g, Enemy enemy, Rectangle area) {
        enemy(g, enemy, area.x + area.width / 2, area.y + area.height, area.height);
    }

    static void item(Graphics2D g, Item item, Rectangle area) {
        g.drawImage(items.get(item), area.x, area.y, area.width, area.height, null);
    }

    static void coin(Graphics2D g, Coin coin, int elapsed) {
        // В одной PNG лежат восемь кадров 6 × 8. Берём только текущий кадр.
        int frame = elapsed / 55 % 8;
        int x = (int) coin.x;
        int y = (int) coin.y;
        g.drawImage(coins, x - 21, y - 28, x + 21, y + 28,
                frame * 6, 0, frame * 6 + 6, 8, null);
    }

    static void ice(Graphics2D g, int stage) {
        Rectangle body = Layout.TRUFFLE;
        int height = switch (stage) {
            case 4 -> body.height / 2;
            case 5 -> body.height / 5;
            default -> body.height + 9;
        };
        int x = body.x - 10;
        int width = body.width + 20;
        int y = body.y + body.height - height;
        g.setColor(new Color(92, 197, 255, 133));
        g.fillRect(x, y, width, height);
        box(g, x, y, width, 5, 0xC5F2FF);
        box(g, x, y, 5, height, 0x8ECBE6);
        box(g, x + width - 5, y, 5, height, 0x8ECBE6);
        if (stage >= 2) {
            g.setColor(new Color(0x193160));
            g.setStroke(new BasicStroke(4));
            g.drawPolyline(new int[]{x + 38, x + 58, x + 47, x + 72},
                    new int[]{y, y + height / 6, y + height / 4, y + height / 2}, 4);
            if (stage >= 3) {
                g.drawPolyline(new int[]{x + width, x + 88, x + 98, x + 62},
                        new int[]{y + height / 3, y + height / 2, y + height * 3 / 4, y + height}, 4);
            }
        }
    }
}
