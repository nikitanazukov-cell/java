import java.util.EnumSet;
import java.util.Random;

// Одна партия. В этом классе нет таймера Swing, графики и чтения файлов.
class Night {
    static final int STEP = 10;
    static final int DURATION = 180_000;
    final EnumSet<Enemy> enemies;
    final boolean desert;
    final Random random;
    final Attack guide;
    final Attack merchant;
    final Attack collector = new Attack(36_000, 4_000);
    final Coin coin;
    final int iceLimit;

    int elapsed;
    int melted;
    int dryadTime;
    boolean merchantLeft;
    boolean tablet;
    Camera camera = Camera.GROVE;
    Item request;
    Camera itemCamera;
    String loss;

    Night(EnumSet<Enemy> selected, boolean desert, Random random) {
        this.enemies = selected.clone();
        this.desert = desert;
        this.random = random;
        guide = new Attack(guideDelay(), desert ? 5_000 : 6_000);
        merchant = new Attack(merchantDelay(), 5_000);
        iceLimit = desert ? 75_000 : 105_000;
        coin = desert && has(Enemy.COLLECTOR) ? new Coin() : null;
    }

    int guideDelay() {
        return random.nextInt(18_000, 20_001);
    }

    int merchantDelay() {
        return random.nextInt(20_000, 22_001);
    }

    boolean has(Enemy enemy) {
        return enemies.contains(enemy);
    }

    boolean watching(Camera zone) {
        return tablet && camera == zone;
    }

    boolean won() {
        return elapsed >= DURATION && loss == null;
    }

    boolean finished() {
        return won() || loss != null;
    }

    boolean maxMode() {
        return enemies.size() == Enemy.values().length;
    }

    String clock() {
        int hour = elapsed / 30_000;
        return (hour == 0 ? 12 : hour) + " AM";
    }

    int iceStage() {
        return Math.min(5, 1 + melted * 5 / iceLimit);
    }

    // 10 означает x1,0. Один шаг в 10 мс превращается в 10–20 мс для врагов
    int tenths() {
        int interval = desert ? 2_500 : 5_000;
        return Math.min(20, 10 + dryadTime / interval);
    }

    void tick(int mouseX, int mouseY) {
        if (finished()) return;
        int enemyMillis = STEP * tenths() / 10;
        elapsed += STEP;
        if (has(Enemy.DRYAD)) dryadTime += STEP;

        if (has(Enemy.GUIDE) && guide.advance(enemyMillis)) {
            Item[] items = Item.values();
            request = items[random.nextInt(items.length)];
            itemCamera = request.chooseCamera(random);
        }
        if (has(Enemy.MERCHANT)) merchant.advance(enemyMillis);
        if (has(Enemy.COLLECTOR)) collector.advance(enemyMillis);
        if (has(Enemy.TRUFFLE) && !watching(Camera.GROVE)) melted += enemyMillis;

        if (guide.expired()) loss = "Гид не дождался предмета";
        else if (merchant.expired()) loss = "Не остановили Торговца";
        else if (collector.expired()) loss = "Налогосборщик остался в офисе";
        else if (melted >= iceLimit) loss = "Трюфель выбрался изо льда";
        else if (coin != null && coin.chase(mouseX, mouseY, enemyMillis)) {
            loss = "Монета коснулась курсора";
        }
    }

    enum Action { NONE, HIT, PICKUP }

    Action click(int x, int y) {
        if (finished()) return Action.NONE;
        if (tablet) return clickCamera(x, y);
        return clickOffice(x, y);
    }

    private Action clickOffice(int x, int y) {
        if (collector.active && Layout.TAX.contains(x, y)) {
            collector.restart(36_000);
        }
        if (merchant.active && (merchantLeft ? Layout.LEFT : Layout.RIGHT).contains(x, y)) {
            if (desert && !merchantLeft) {
                merchantLeft = true;  // КТ продолжается с прежнего значения
            } else {
                merchantLeft = false;
                merchant.restart(merchantDelay());
            }
            return Action.HIT;
        }
        return Action.NONE;
    }

    private Action clickCamera(int x, int y) {
        for (Camera zone : Camera.values()) {
            if (Layout.camera(zone).contains(x, y)) {
                camera = zone;
                return Action.NONE;
            }
        }
        if (has(Enemy.DRYAD) && camera == Camera.TREE && Layout.RESIDENT.contains(x, y)) {
            dryadTime = 0;
            return Action.HIT;
        }
        if (guide.active && camera == itemCamera && Layout.item(request, camera).contains(x, y)) {
            guide.restart(guideDelay());
            request = null;
            itemCamera = null;
            return Action.PICKUP;
        }
        return Action.NONE;
    }
}
