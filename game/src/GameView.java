import java.awt.*;
import java.awt.image.BufferedImage;

class GameView extends Art {
    private Graphics2D g;
    private GamePanel game;
    private final BufferedImage background = new BufferedImage(1200, 675, BufferedImage.TYPE_INT_RGB);
    private String previousScene = "";

    void draw(Graphics2D graphics, GamePanel panel) {
        g = graphics;
        game = panel;
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        drawBackground();
        switch (game.screen) {
            case MENU -> menu();
            case HELP -> help();
            case NIGHT -> night(game.night);
            case RESULT -> result(game.night);
        }
    }

    // Статичную часть сцены перерисовываем только при переходе.
    private void drawBackground() {
        Night n = game.night;
        boolean playing = game.screen == GamePanel.Screen.NIGHT;
        String scene = "menu" + game.desert;
        if (playing) scene = n.tablet ? n.camera.name() : "office" + game.desert;
        if (!scene.equals(previousScene)) {
            Graphics2D bg = background.createGraphics();
            if (!playing) landscape(bg, game.desert);
            else if (n.tablet) zone(bg, n.camera);
            else office(bg, game.desert);
            bg.dispose();
            previousScene = scene;
        }
        g.drawImage(background, 0, 0, null);
    }

    private void text(String value, int x, int baseline, int size, int color) {
        g.setFont(new Font("Segoe UI", Font.BOLD, size));
        g.setColor(new Color(color));
        g.drawString(value, x, baseline);
    }

    private void center(String value, int x, int baseline, int size, int color) {
        Font font = new Font("Segoe UI", Font.BOLD, size);
        int width = g.getFontMetrics(font).stringWidth(value);
        text(value, x - width / 2, baseline, size, color);
    }

    private boolean hover(Rectangle r) {
        return r.contains(game.mouseX, game.mouseY);
    }

    private void frame(Rectangle r, int border, int fill) {
        box(g, r.x, r.y, r.width, r.height, border);
        box(g, r.x + 3, r.y + 3, r.width - 6, r.height - 6, fill);
    }

    private void button(Rectangle r, String caption, int color) {
        frame(r, WHITE, hover(r) ? WHITE : color);
        center(caption, r.x + r.width / 2, r.y + r.height / 2 + 7, 20, DARK);
    }

    private void menu() {
        int accent = game.desert ? GOLD : MINT;
        text("Продержитесь до 6 Утра", 57, 82, 37, WHITE);
        text("Продолжительность ночи - 3 минуты", 59, 118, 20, PALE);
        button(Layout.HELP, "Как играть", PALE);
        text("ПРОТИВНИКИ   " + game.selected.size() + " / 5", 59, 195, 18, WHITE);
        if (game.selected.size() == Enemy.values().length) {
            center(game.desert ? "Desert" : "Overworld", 1040, 195, 23, accent);
        }
        for (Enemy enemy : Enemy.values()) card(enemy);

        box(g, 58, 541, 405, 88, DARK);
        box(g, 58, 541, 6, 88, accent);
        text(game.desert ? "Пустыня (Сложно)" : "Лес (Обычно)", 85, 578, 26, accent);
        text("↑  ↓    Сменить сложность", 85, 609, 18, PALE);
        if (game.awards.forest) star(g, 1055, 519, 24, MINT);
        if (game.awards.desert) star(g, 1115, 519, 24, GOLD);
        if (game.awards.saveFailed) text("Ошибка файла наград", 487, 602, 17, GOLD);
        button(Layout.START, "НАЧАТЬ НОЧЬ    →", accent);
    }

    private void card(Enemy enemy) {
        Rectangle r = Layout.card(enemy);
        boolean on = game.selected.contains(enemy);
        int x = r.x;
        int middle = x + r.width / 2;
        int color = enemy.color;
        int border = on ? color : hover(r) ? WHITE : 0x3E506A;
        frame(r, border, DARK);
        int shade = new Color(color).darker().darker().darker().getRGB();
        gradient(g, x + 5, r.y + 5, r.width - 10, 200, on ? shade : 0x19243B, DARK);
        Sprites.enemy(g, enemy, middle, r.y + 194, 173);
        box(g, x + 5, r.y + 207, r.width - 10, 53, on ? color : 0x1B273D);
        center(enemy.title, middle, r.y + 240, 20, on ? DARK : WHITE);
    }

    private void help() {
        box(g, 32, 28, 1136, 620, DARK);
        text("Как пережить ночь", 66, 85, 39, WHITE);
        button(Layout.HELP, "В меню", MINT);
        text("ЛКМ - выбрать или нажать. Наведите мышь на нижнюю панель, чтобы открыть камеры.", 66, 132, 20, PALE);
        text("Для возврата выведите курсор с панели и наведите снова. Esc - прервать ночь.", 66, 162, 20, PALE);
        rule(Enemy.GUIDE, 214, "Ищите предмет с картинки над Гидом за 6 с, в Пустыне за 5 с.",
                "Меч - Пляж, лук - Дерево Жизни, зелье - Трюфельный Лес или Темница.");
        rule(Enemy.MERCHANT, 293, "После звона нажмите справа в офисе. В Пустыне затем нажмите",
                "слева. На оба нажатия вместе даётся 5 с.");
        rule(Enemy.DRYAD, 372, "Ускоряет врагов до x2. Нажмите на неё на камере Дерева Жизни.",
                "Рост на 0,1 каждые 5 с в Лесу и каждые 2,5 с в Пустыне.");
        rule(Enemy.TRUFFLE, 451, "Смотрите Трюфельный Лес, чтобы остановить таяние. Лёд не восстановится.",
                "Без пауз и ускорения лёд растает за 105 с в Лесу или 75 с в Пустыне.");
        rule(Enemy.COLLECTOR, 530, "Молча уходит с Пляжа. Нажмите на него в офисе за 4 с.",
                "В Пустыне уводите курсор от монеты даже при просмотре камер.");
        text("За победу со всеми пятью врагами вы получите звезду. Лес - Overworld, Пустыня - Desert.", 66, 620, 19, GOLD);
    }

    private void rule(Enemy enemy, int y, String first, String second) {
        Sprites.enemy(g, enemy, 95, y + 31, 50);
        text(enemy.title, 138, y + 15, 20, enemy.color);
        text(first, 332, y, 19, WHITE);
        text(second, 332, y + 27, 19, PALE);
    }

    private void night(Night n) {
        if (n.tablet) cameras(n);
        else officeActors(n);
        box(g, 24, 24, 144, 60, DARK);
        center(n.clock(), 96, 65, 30, WHITE);
        box(g, 988, 24, 128, 60, DARK);
        String factor = n.tenths() / 10 + "," + n.tenths() % 10;
        center("×" + factor, 1052, 64, 28, MINT);
        if (n.guide.active && !n.tablet) {
            // Образец над Гидом показывает, какой предмет нужно найти.
            Rectangle item = Layout.item(n.request, n.itemCamera);
            int x = Layout.GUIDE.x + (Layout.GUIDE.width - item.width) / 2;
            int y = Layout.GUIDE.y - item.height - 16;
            Sprites.item(g, n.request, new Rectangle(x, y, item.width, item.height));
        }
        Rectangle tablet = Layout.TABLET;
        frame(tablet, PALE, DARK);
        center("Камеры", (int) tablet.getCenterX(), (int) tablet.getCenterY() + 8, 24, WHITE);
        if (n.coin != null) Sprites.coin(g, n.coin, n.elapsed);
    }

    private void officeActors(Night n) {
        if (n.has(Enemy.GUIDE)) Sprites.actor(g, Enemy.GUIDE, Layout.GUIDE);
        if (n.merchant.active) Sprites.actor(g, Enemy.MERCHANT, n.merchantLeft ? Layout.LEFT : Layout.RIGHT);
        if (n.collector.active) Sprites.actor(g, Enemy.COLLECTOR, Layout.TAX);
    }

    private void cameras(Night n) {
        box(g, 433, 24, 334, 60, DARK);
        center(n.camera.title, 600, 63, 25, n.camera.color);
        if (n.watching(Camera.TREE) && n.has(Enemy.DRYAD)) {
            Sprites.actor(g, Enemy.DRYAD, Layout.RESIDENT);
        }
        if (n.watching(Camera.BEACH) && n.has(Enemy.COLLECTOR) && !n.collector.active) {
            Sprites.actor(g, Enemy.COLLECTOR, Layout.BEACH_TAX);
        }
        if (n.watching(Camera.GROVE) && n.has(Enemy.TRUFFLE)) {
            Sprites.actor(g, Enemy.TRUFFLE, Layout.TRUFFLE);
            Sprites.ice(g, n.iceStage());
        }
        if (n.guide.active && n.camera == n.itemCamera) {
            Sprites.item(g, n.request, Layout.item(n.request, n.camera));
        }
        for (Camera camera : Camera.values()) {
            Rectangle r = Layout.camera(camera);
            frame(r, n.camera == camera ? WHITE : DARK, camera.color);
            center("0" + (camera.ordinal() + 1), r.x + 38, r.y + 46, 23, DARK);
        }
    }

    private void result(Night n) {
        int accent = n.won() ? MINT : 0xFF927A;
        frame(new Rectangle(236, 127, 728, 422), accent, DARK);
        center(n.clock(), 600, 213, 32, accent);
        center(n.won() ? "Ночь пройдена" : "Смена прервана", 600, 297, 51, WHITE);
        if (n.won() && n.maxMode()) {
            star(g, 600, 345, 30, n.desert ? GOLD : MINT);
            center(n.desert ? "Desert" : "Overworld", 600, 405, 23, PALE);
        } else {
            center(n.won() ? "Вы продержались до рассвета" : n.loss, 600, 370, 25, PALE);
        }
        button(Layout.RETURN, "В меню", accent);
    }
}
