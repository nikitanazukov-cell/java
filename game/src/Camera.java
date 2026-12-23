enum Camera {
    TREE("Дерево Жизни", 0x56D38D),
    DUNGEON("Темница", 0xA7B3C4),
    BEACH("Пляж", 0x43DBD5),
    GROVE("Трюфельный Лес", 0x578DFF);

    final String title;
    final int color;

    Camera(String title, int color) {
        this.title = title;
        this.color = color;
    }
}
