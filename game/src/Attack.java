// Общий цикл Гида, Торговца и Налогосборщика. Время в миллисекундах.
class Attack {
    final int limit;
    int remaining;
    boolean active;

    Attack(int delay, int limit) {
        this.limit = limit;
        restart(delay);
    }

    void restart(int delay) {
        remaining = delay;
        active = false;
    }

    // Возвращает true ровно один раз, в момент начала атаки.
    boolean advance(int millis) {
        remaining -= millis;
        if (!active && remaining <= 0) {
            active = true;
            remaining += limit;
            return true;
        }
        return false;
    }

    boolean expired() {
        return active && remaining <= 0;
    }
}
