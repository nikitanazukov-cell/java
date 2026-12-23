enum Enemy {
    GUIDE("Гид", 0x7ED2FF),
    MERCHANT("Торговец", 0xFF985D),
    DRYAD("Дриада", 0x8CE6A4),
    TRUFFLE("Трюфель", 0xAC9AFF),
    COLLECTOR("Налогосборщик", 0xFFD160);

    final String title;
    final int color;

    Enemy(String title, int color) {
        this.title = title;
        this.color = color;
    }
}
