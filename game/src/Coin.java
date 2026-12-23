import java.awt.geom.Line2D;

class Coin {
    static final int SPEED = 50; //пикселей в секунду при множителе 1.0
    static final int RADIUS = 27;
    double x = Layout.WIDTH - 34;
    double y = 40;

    boolean chase(int mouseX, int mouseY, int millis) {
        double dx = mouseX - x;
        double dy = mouseY - y;
        double distance = Math.hypot(dx, dy);
        double step = SPEED * millis / 1000.0;
        if (distance <= RADIUS + step) {
            return true;
        }
        // Деление на длину даёт направление. За один шаг проходим ровно step.
        x += step * dx / distance;
        y += step * dy / distance;
        return false;
    }

    boolean crossed(int fromX, int fromY, int toX, int toY) {
        // Даже быстрое движение между двумя событиями мыши может задеть монету.
        return Line2D.ptSegDist(fromX, fromY, toX, toY, x, y) <= RADIUS;
    }
}
