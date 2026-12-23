import java.io.*;
import javax.sound.sampled.*;

enum Sound {
    MIRROR("magic-mirror", 1),
    REQUEST("guide", 1),
    PICKUP("item_4", 1),
    DAMAGE("damage", 4);

    final String path;
    private final Clip[] clips;
    private int next;

    Sound(String name, int copies) {
        path = "sfx/wav/" + name + ".wav";
        clips = new Clip[copies];
    }

    static void loadAll() {
        for (Sound sound : values()) {
            for (int i = 0; i < sound.clips.length; i++) {
                if (sound.clips[i] == null) sound.clips[i] = sound.load();
            }
        }
    }

    private Clip load() {
        try (InputStream file = Resources.open(path);
             AudioInputStream audio = AudioSystem.getAudioInputStream(file)) {
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            return clip;
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException
                 | IllegalArgumentException | SecurityException e) {
            System.err.println("Звук недоступен " + path + " — " + e.getMessage());
            return null;
        }
    }

    void play() {
        // Быстрые удары могут звучать одновременно, например при двух кликах по Торговцу.
        Clip clip = clips[next];
        next = (next + 1) % clips.length;
        if (clip == null) return;
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    static void stopAll() {
        for (Sound sound : values()) {
            for (Clip clip : sound.clips) {
                if (clip != null) clip.stop();
            }
        }
    }
}
