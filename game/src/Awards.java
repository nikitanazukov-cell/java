import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

class Awards {
    private final Path file;
    boolean forest;
    boolean desert;
    boolean saveFailed;

    Awards(Path file) {
        this.file = file;
        if (!Files.exists(file)) return;
        try {
            List<String> lines = Files.readAllLines(file);
            forest = lines.contains("forest");
            desert = lines.contains("desert");
        } catch (IOException e) {
            saveFailed = true;
        }
    }

    void record(Night night) {
        if (!night.won() || !night.maxMode()) return;
        if (night.desert) desert = true;
        else forest = true;
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, (forest ? "forest\n" : "") + (desert ? "desert\n" : ""));
            saveFailed = false;
        } catch (IOException e) {
            saveFailed = true; // Звезда по-прежнему видна до закрытия окна.
        }
    }
}
