//типа чек img sfx
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.sound.sampled.AudioSystem;

class MediaChecks {
    static void run() throws Exception {
        for (Sound sound : Sound.values()) {
            try (InputStream file = Resources.open(sound.path);
                 var audio = AudioSystem.getAudioInputStream(file)) {
                Checks.check("Звук " + sound.path, true, audio.getFrameLength() > 0);
            }
        }

        Night n = Checks.night(true, Enemy.MERCHANT, Enemy.DRYAD);
        // Дриада ускоряет ожидание. Дожидаемся начала атаки, а не конца КТ.
        while (!n.merchant.active && !n.finished()) n.tick(0, 0);
        Checks.check("Удар справа", Night.Action.HIT, n.click(1024, 400));
        Checks.check("Промах справа", Night.Action.NONE, n.click(1024, 400));
        Checks.check("Удар слева", Night.Action.HIT, n.click(163, 400));
        n.tablet = true;
        n.camera = Camera.TREE;
        Checks.check("Удар по Дриаде", Night.Action.HIT, n.click(353, 255));

        n = Checks.night(false, Enemy.GUIDE);
        Checks.advance(n, 20000);
        n.tablet = true;
        n.camera = n.itemCamera;
        Rectangle item = Layout.item(n.request, n.camera);
        Checks.check("Подбор предмета", Night.Action.PICKUP, n.click(item.x + 20, item.y + 20));
        Checks.check("Повторный подбор", Night.Action.NONE, n.click(item.x + 20, item.y + 20));

        BufferedImage coins = Resources.image("converted/coin.png");
        Checks.check("Восемь кадров монеты", 8, coins.getWidth() / 6);
        Checks.check("Прозрачный угол монеты", 0, coins.getRGB(0, 0) >>> 24);

        BufferedImage scene = new BufferedImage(1200, 675, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = scene.createGraphics();
        for (Camera camera : Camera.values()) Art.zone(g, camera);
        for (Enemy enemy : Enemy.values()) Sprites.enemy(g, enemy, 600, 500, 160);
        for (Item type : Item.values()) Sprites.item(g, type, Layout.item(type, Camera.GROVE));
        g.dispose();
    }

    // Для проверки внешнего вида перемещаем указатель без переключения экрана.
    private static int[] picture(GamePanel panel, int x, int y) {
        panel.mouseX = x;
        panel.mouseY = y;
        BufferedImage image = new BufferedImage(1200, 675, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        panel.paint(g);
        g.dispose();
        return image.getRGB(0, 0, 1200, 675, null, 0, 1200);
    }

    static void officeAndCameras(GamePanel panel) {
        int[] forest = picture(panel, 10, 200);
        Checks.check("Кнопка камер без подсветки", true,
                java.util.Arrays.equals(forest, picture(panel, 600, 630)));
        panel.desert = true;
        panel.night = Checks.night(true);
        int[] desert = picture(panel, 10, 200);
        Checks.check("Интерьеры офисов различаются", false, java.util.Arrays.equals(forest, desert));

        panel.night.tablet = true;
        for (Camera camera : Camera.values()) {
            panel.night.camera = camera;
            int[] original = picture(panel, 10, 200);
            Rectangle button = Layout.camera(camera);
            int[] hovered = picture(panel, button.x + 20, button.y + 20);
            Checks.check("Нет подсказки при наведении — " + camera.title, true,
                    java.util.Arrays.equals(original, hovered));
        }
    }
}
