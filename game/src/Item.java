enum Item {
    SWORD("Деревянный меч"),
    BOW("Деревянный лук"),
    POTION("Малое лечебное зелье");

    final String title;

    Item(String title) {
        this.title = title;
    }

    Camera chooseCamera(java.util.Random random) {
        return switch (this) {
            case SWORD -> Camera.BEACH;
            case BOW -> Camera.TREE;
            case POTION -> random.nextBoolean() ? Camera.GROVE : Camera.DUNGEON;
        };
    }
}
