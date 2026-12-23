//типа чек механик

import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Random;
import javax.swing.SwingUtilities;

public class Checks {
    static int count;

    public static void main(String[] args) throws Exception {
        clock();
        merchant();
        dryadAndIce();
        guide();
        collector();
        awards();
        combinations();
        MediaChecks.run();
        SwingUtilities.invokeAndWait(Checks::interfaceChecks);
        System.out.println("Успешных проверок — " + count);
        System.exit(0);
    }

    static void check(String scenario, Object expected, Object actual) {
        System.out.println(scenario + " | ожидалось " + expected + " | получено " + actual);
        if (!expected.equals(actual)) throw new AssertionError(scenario);
        count++;
    }

    static Night night(boolean desert, Enemy... enemies) {
        EnumSet<Enemy> active = EnumSet.noneOf(Enemy.class);
        for (Enemy enemy : enemies) active.add(enemy);
        return new Night(active, desert, new Random(10));
    }

    static void advance(Night n, int millis) {
        for (int time = 0; time < millis; time += Night.STEP) n.tick(40, 500);
    }

    static void click(Night n, Rectangle r) {
        n.click(r.x + r.width / 2, r.y + r.height / 2);
    }

    static void clock() {
        Night n = night(false);
        advance(n, 29_990);
        check("До смены часа", "12 AM", n.clock());
        advance(n, 10);
        check("Ровно 30 с", "1 AM", n.clock());
        advance(n, 149_990);
        check("Без врагов за 10 мс до конца", false, n.finished());
        advance(n, 10);
        check("Победа без врагов", true, n.won());
        check("Конец ночи", "6 AM", n.clock());
        advance(n, 1000);
        check("Таймер после победы", 180_000, n.elapsed);
    }

    static void merchant() {
        Night n = night(true, Enemy.MERCHANT);
        check("Интервал Торговца", true, n.merchant.remaining >= 20000 && n.merchant.remaining <= 22000);
        advance(n, n.merchant.remaining);
        advance(n, 4000);
        int before = n.merchant.remaining;
        click(n, Layout.RIGHT);
        check("Первый клик в Пустыне сохраняет КТ, мс", before, n.merchant.remaining);
        click(n, Layout.RIGHT);
        check("Повторный клик справа не помогает", true, n.merchantLeft);
        advance(n, 1000);
        check("Пропущен второй клик", "Вы не успели остановить Торговца", n.loss);

        n = night(true, Enemy.MERCHANT);
        advance(n, 22000);
        click(n, Layout.RIGHT);
        click(n, Layout.LEFT);
        check("Оба клика успели", false, n.merchant.active);
        n = night(false, Enemy.MERCHANT);
        advance(n, 22000);
        click(n, Layout.RIGHT);
        check("В Лесу достаточно одного клика", false, n.merchant.active);
    }

    static void dryadAndIce() {
        Night n = night(false, Enemy.DRYAD, Enemy.TRUFFLE);
        advance(n, 5000);
        check("Множитель через 5 с в десятых", 11, n.tenths());
        advance(n, 1000);
        check("Ускорение таяния", 6100, n.melted);
        n.tablet = true;
        advance(n, 50000);
        check("Таяние на паузе", 6100, n.melted);
        check("Максимум в десятых", 20, n.tenths());
        click(n, Layout.camera(Camera.TREE));
        click(n, Layout.RESIDENT);
        advance(n, 1000);
        check("Сброс Дриады и продолжение таяния", 7100, n.melted);
        n = night(true, Enemy.DRYAD);
        advance(n, 2500);
        check("Дриада в Пустыне", 11, n.tenths());
        advance(n, 177500);
        check("Одна Дриада безопасна", true, n.won());
        n = night(true, Enemy.TRUFFLE);
        advance(n, 74990);
        check("Последняя стадия льда", 5, n.iceStage());
        advance(n, 10);
        check("Трюфель на 75 с", "Трюфель выбрался изо льда", n.loss);
        n = night(false, Enemy.TRUFFLE);
        advance(n, 105000);
        check("Трюфель на 105 с", "Трюфель выбрался изо льда", n.loss);
    }

    static void guide() {
        Night n = night(false, Enemy.GUIDE);
        check("Интервал Гида", true, n.guide.remaining >= 18000 && n.guide.remaining <= 20000);
        advance(n, 20000);
        n.tablet = true;
        n.camera = n.itemCamera == Camera.TREE ? Camera.BEACH : Camera.TREE;
        click(n, Layout.item(n.request, n.itemCamera));
        check("Неверная камера", true, n.guide.active);
        click(n, Layout.camera(n.itemCamera));
        click(n, Layout.item(n.request, n.itemCamera));
        check("Верная камера", false, n.guide.active);
        check("Меч", Camera.BEACH, Item.SWORD.chooseCamera(n.random));
        check("Лук", Camera.TREE, Item.BOW.chooseCamera(n.random));
        EnumSet<Camera> zones = EnumSet.noneOf(Camera.class);
        for (int i = 0; i < 50; i++) zones.add(Item.POTION.chooseCamera(n.random));
        check("Зелье", EnumSet.of(Camera.GROVE, Camera.DUNGEON), zones);
        n = night(true, Enemy.GUIDE);
        check("КТ Гида в Пустыне", 5000, n.guide.limit);
        advance(n, 25000);
        check("Запрос пропущен", "Гид не дождался предмета", n.loss);
    }

    static void collector() {
        Night n = night(false, Enemy.COLLECTOR);
        advance(n, 36000);
        check("Уход с Пляжа", true, n.collector.active);
        check("В Лесу нет монеты", true, n.coin == null);
        n.tablet = true;
        click(n, Layout.TAX);
        check("Нельзя отбить атаку из камер", true, n.collector.active);
        n.tablet = false;
        click(n, Layout.TAX);
        check("Возврат на Пляж", false, n.collector.active);
        advance(n, 40000);
        check("КТ истёк", "Налогосборщик остался в офисе", n.loss);
        n = night(true, Enemy.COLLECTOR);
        Coin c = n.coin;
        double x = c.x;
        c.chase(0, 40, 1000);
        check("Шаг монеты влево", x - Coin.SPEED, c.x);
        c.chase((int) c.x, 600, 1000);
        check("Поворот вслед за мышью", 40.0 + Coin.SPEED, c.y);
        check("Быстрое пересечение", true, c.crossed(901, 90, 1199, 90));
        n.tablet = true;
        n.tick((int) c.x, (int) c.y);
        check("Касание на камерах", "Монета коснулась курсора", n.loss);
    }

    // Моделируем действия внимательного игрока без ожидания трёх реальных минут.
    static Night playAll(boolean desert) {
        Night n = night(desert, Enemy.values());
        n.tablet = true;
        while (!n.finished()) {
            // Курсор держим на противоположной стороне от монеты.
            int target = desert && n.coin.x < 600 ? 1150 : 50;
            n.tick(target, 390);
            if (n.elapsed % 500 != 0) continue;
            n.tablet = false;
            if (n.merchant.active) click(n, n.merchantLeft ? Layout.LEFT : Layout.RIGHT);
            if (n.collector.active) click(n, Layout.TAX);
            n.tablet = true;
            if (n.guide.active) {
                click(n, Layout.camera(n.itemCamera));
                click(n, Layout.item(n.request, n.itemCamera));
            }
            if (n.tenths() > 10) {
                click(n, Layout.camera(Camera.TREE));
                click(n, Layout.RESIDENT);
            }
            click(n, Layout.camera(Camera.GROVE));
        }
        return n;
    }

    static void awards() throws Exception {
        Path file = Files.createTempFile("night-test", ".txt");
        Awards stars = new Awards(file);
        Night empty = night(false);
        advance(empty, 180000);
        stars.record(empty);
        check("Без врагов звезды нет", false, stars.forest);
        stars.record(playAll(false));
        check("Overworld в Лесу", true, stars.forest && !stars.desert);
        stars.record(playAll(true));
        Awards saved = new Awards(file);
        check("Обе звезды после загрузки", true, saved.forest && saved.desert);
        Files.delete(file);
    }

    // Перебираем варианты выбора. В каждом разряде двоичного числа один враг.
    static void combinations() {
        int completed = 0;
        for (boolean desert : new boolean[]{false, true}) {
            for (int mask = 0; mask < 32; mask++) {
                EnumSet<Enemy> group = EnumSet.noneOf(Enemy.class);
                for (Enemy enemy : Enemy.values()) {
                    if ((mask & (1 << enemy.ordinal())) != 0) group.add(enemy);
                }
                Night n = new Night(group, desert, new Random(3));
                advance(n, 180000);
                boolean safe = group.isEmpty() || group.equals(EnumSet.of(Enemy.DRYAD));
                if (n.finished() && n.won() == safe) completed++;
            }
        }
        check("Все наборы врагов на обеих сложностях без действий игрока", 64, completed);
    }

    static void move(GamePanel panel, int x, int y) {
        panel.dispatchEvent(new MouseEvent(panel, MouseEvent.MOUSE_MOVED, 0, 0, x, y, 0, false));
    }

    static void interfaceChecks() {
        GamePanel panel = new GamePanel(new Awards(Path.of("build", "test-stars.txt")));
        panel.setSize(1200, 675);
        move(panel, 960, 580);
        panel.click();
        check("Начало в офисе", false, panel.night.tablet);
        move(panel, 600, 620);
        move(panel, 605, 620);
        check("Движение внутри панели не закрывает её", true, panel.night.tablet);
        move(panel, 600, 410);
        move(panel, 605, 620);
        check("Повторное наведение закрывает планшет", false, panel.night.tablet);
        MediaChecks.officeAndCameras(panel);
    }
}
