import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;

class Resources {
    // В готовой сборке файлы лежат в JAR, при запуске из IDEA — рядом с src.
    static InputStream open(String path) throws IOException {
        InputStream stream = Resources.class.getResourceAsStream("/" + path);
        if (stream != null) return new BufferedInputStream(stream);
        return new BufferedInputStream(Files.newInputStream(Path.of(path)));
    }

    static BufferedImage image(String name) {
        try (InputStream stream = open("img/" + name)) {
            BufferedImage image = ImageIO.read(stream);
            if (image == null) throw new IOException("Неверный формат изображения");
            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось открыть img/" + name, e);
        }
    }

    // Исходные фигурки увеличены в несколько раз. Берём цвет из центра
    // каждой клетки, чтобы не захватить светлую кайму от сжатия JPEG.
    static BufferedImage character(BufferedImage source, int columns, int rows) {
        BufferedImage sprite = new BufferedImage(columns, rows, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < columns; x++) {
                int sx = (int) ((x + 0.5) * source.getWidth() / columns);
                int sy = (int) ((y + 0.5) * source.getHeight() / rows);
                sprite.setRGB(x, y, source.getRGB(sx, sy));
            }
        }
        for (int y = 0; y < rows; y++) {
            clearBackground(sprite, 0, y);
            clearBackground(sprite, columns - 1, y);
        }
        for (int x = 0; x < columns; x++) {
            clearBackground(sprite, x, 0);
            clearBackground(sprite, x, rows - 1);
        }
        return sprite;
    }

    // Заливка от краёв до контура. Белые детали внутри персонажа сохраняются.
    private static void clearBackground(BufferedImage sprite, int x, int y) {
        if (x < 0 || y < 0 || x >= sprite.getWidth() || y >= sprite.getHeight()) return;
        int rgb = sprite.getRGB(x, y);
        if (((rgb >> 16) & 255) < 210 || ((rgb >> 8) & 255) < 210 || (rgb & 255) < 210) return;
        sprite.setRGB(x, y, 0);
        clearBackground(sprite, x - 1, y);
        clearBackground(sprite, x + 1, y);
        clearBackground(sprite, x, y - 1);
        clearBackground(sprite, x, y + 1);
    }
}
