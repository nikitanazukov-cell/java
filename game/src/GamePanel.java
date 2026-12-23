import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.EnumSet;
import java.util.Random;

class GamePanel extends JPanel {
    enum Screen { MENU, HELP, NIGHT, RESULT }

    final EnumSet<Enemy> selected = EnumSet.noneOf(Enemy.class);
    final Awards awards;
    final GameView view = new GameView();
    Screen screen = Screen.MENU;
    Night night;
    boolean desert;
    int mouseX = -1;
    int mouseY = -1;
    private boolean overTablet;
    private long lastTick;
    private long resultTime;

    GamePanel(Awards awards) {
        this.awards = awards;
        Sound.loadAll();
        setBackground(Color.BLACK);
        setFocusable(true);
        MouseAdapter mouse = new MouseAdapter() {
            public void mouseMoved(MouseEvent e) { readMouse(e); }
            public void mouseDragged(MouseEvent e) { readMouse(e); }
            public void mouseExited(MouseEvent e) { readMouse(e); }

            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (SwingUtilities.isLeftMouseButton(e)) {
                    readMouse(e);
                    click();
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();
                if (screen == Screen.MENU && (key == KeyEvent.VK_UP || key == KeyEvent.VK_DOWN)) {
                    desert = !desert;
                }
                if (key == KeyEvent.VK_ESCAPE) {
                    Sound.stopAll();
                    screen = Screen.MENU;
                }
            }
        });
    }

    void start() {
        new Timer(16, e -> {
            update();
            repaint();
        }).start();
    }

    private void update() {
        long now = System.nanoTime();
        if (screen == Screen.RESULT && now - resultTime >= 5_000_000_000L) {
            screen = Screen.MENU;
        }
        if (screen != Screen.NIGHT) return;

        // Если кадр задержался, выполняем все пропущенные шаги по 10 мс.
        long stepNanos = Night.STEP * 1_000_000L;
        while (now - lastTick >= stepNanos && !night.finished()) {
            boolean merchantHere = night.merchant.active;
            boolean requestActive = night.guide.active;
            night.tick(mouseX, mouseY);
            if (!merchantHere && night.merchant.active) Sound.MIRROR.play();
            if (!requestActive && night.guide.active) Sound.REQUEST.play();
            lastTick += stepNanos;
        }
        if (night.finished()) {
            Sound.stopAll();
            awards.record(night);
            screen = Screen.RESULT;
            resultTime = now;
        }
    }

    void click() {
        switch (screen) {
            case MENU -> {
                for (Enemy enemy : Enemy.values()) {
                    if (Layout.card(enemy).contains(mouseX, mouseY)) {
                        if (selected.contains(enemy)) selected.remove(enemy);
                        else selected.add(enemy);
                    }
                }
                if (Layout.HELP.contains(mouseX, mouseY)) screen = Screen.HELP;
                if (Layout.START.contains(mouseX, mouseY)) {
                    night = new Night(selected, desert, new Random());
                    overTablet = false;
                    lastTick = System.nanoTime();
                    screen = Screen.NIGHT;
                }
            }
            case HELP -> {
                if (Layout.HELP.contains(mouseX, mouseY)) screen = Screen.MENU;
            }
            case NIGHT -> {
                Night.Action action = night.click(mouseX, mouseY);
                if (action == Night.Action.HIT) Sound.DAMAGE.play();
                if (action == Night.Action.PICKUP) Sound.PICKUP.play();
            }
            case RESULT -> {
                if (Layout.RETURN.contains(mouseX, mouseY)) screen = Screen.MENU;
            }
        }
    }

    private double scale() {
        return Math.min(getWidth() / (double) Layout.WIDTH, getHeight() / (double) Layout.HEIGHT);
    }

    private void readMouse(MouseEvent event) {
        update();
        double zoom = scale();
        if (zoom <= 0) return;
        int x = (int) Math.floor((event.getX() - getWidth() / 2.0) / zoom + Layout.WIDTH / 2.0);
        int y = (int) Math.floor((event.getY() - getHeight() / 2.0) / zoom + Layout.HEIGHT / 2.0);
        boolean onField = x >= 0 && x < Layout.WIDTH && y >= 0 && y < Layout.HEIGHT;
        x = Math.clamp(x, 0, Layout.WIDTH - 1);
        y = Math.clamp(y, 0, Layout.HEIGHT - 1);
        if (screen == Screen.NIGHT) {
            if (night.coin != null && night.coin.crossed(mouseX, mouseY, x, y)) {
                night.loss = "Курсор задел монету";
                update();
            }
            //пока курсор на кнопке, не происходит бесконечного туда-сюда открывания закрывания
            boolean inside = onField && Layout.TABLET.contains(x, y);
            if (inside && !overTablet) night.tablet = !night.tablet;
            overTablet = inside;
        }
        mouseX = x;
        mouseY = y;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        double zoom = scale();
        g.translate((getWidth() - Layout.WIDTH * zoom) / 2, (getHeight() - Layout.HEIGHT * zoom) / 2);
        g.scale(zoom, zoom);
        g.clipRect(0, 0, Layout.WIDTH, Layout.HEIGHT);
        view.draw(g, this);
        g.dispose();
    }
}
