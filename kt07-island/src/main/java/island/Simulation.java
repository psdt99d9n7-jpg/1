package island;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

// симуляция с возможностью паузы сброса и колбэка для gui
public class Simulation {

    private Island island;
    private ScheduledExecutorService scheduler;
    private ExecutorService animalPool;
    private ScheduledFuture<?> tickFuture;
    private final AtomicInteger tick = new AtomicInteger(0);
    private volatile boolean running = false;
    private volatile boolean paused = false;
    private int tickMs = Config.TICK_DURATION_MS;
    private Consumer<Simulation> onTick; // колбэк после каждого такта

    public Simulation() {
        reinit();
    }

    private void reinit() {
        island = new Island(Config.WIDTH, Config.HEIGHT);
        scheduler = Executors.newScheduledThreadPool(2);
        animalPool = Executors.newFixedThreadPool(Math.max(2, Runtime.getRuntime().availableProcessors()));
        tick.set(0);
        running = false;
        paused = false;
    }

    public void setOnTick(Consumer<Simulation> onTick) {
        this.onTick = onTick;
    }

    public Island getIsland() {
        return island;
    }

    public int getTick() {
        return tick.get();
    }

    public boolean isRunning() {
        return running && !paused;
    }

    public boolean isPaused() {
        return paused;
    }

    public void setTickMs(int ms) {
        this.tickMs = Math.max(50, ms);
        // если уже крутится — перезапустим с новым интервалом
        if (running && !paused && tickFuture != null) {
            tickFuture.cancel(false);
            tickFuture = scheduler.scheduleAtFixedRate(this::doTick, tickMs, tickMs, TimeUnit.MILLISECONDS);
        }
    }

    public void start() {
        if (running) return;
        island.populate();
        running = true;
        paused = false;
        tickFuture = scheduler.scheduleAtFixedRate(this::doTick, 0, tickMs, TimeUnit.MILLISECONDS);
        if (onTick != null) onTick.accept(this);
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        if (!running) return;
        paused = false;
    }

    public void reset() {
        stop();
        reinit();
        if (onTick != null) onTick.accept(this);
    }

    public void stop() {
        running = false;
        paused = false;
        if (tickFuture != null) {
            tickFuture.cancel(false);
            tickFuture = null;
        }
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        if (animalPool != null && !animalPool.isShutdown()) {
            animalPool.shutdownNow();
        }
    }

    private void doTick() {
        if (!running || paused) return;

        int current = tick.incrementAndGet();
        if (Config.MAX_TICKS > 0 && current > Config.MAX_TICKS) {
            stop();
            if (onTick != null) onTick.accept(this);
            return;
        }

        growAllPlants();

        List<Animal> animals = island.getAllAnimals();
        if (animals.size() < Config.MIN_ANIMALS_TO_CONTINUE) {
            stop();
            if (onTick != null) onTick.accept(this);
            return;
        }

        for (Animal a : animals) {
            animalPool.submit(() -> {
                try {
                    if (!a.isAlive()) return;
                    Cell cell = island.getCell(a.getX(), a.getY());
                    if (cell == null) return;
                    a.eat(cell);
                    a.reproduce(cell);
                    a.move();
                    a.hungerTick();
                } catch (Exception e) {
                    // игнор чтобы пул жил
                }
            });
        }

        try {
            Thread.sleep(Math.min(200, 30 + animals.size() / 20));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        island.cleanAllDead();

        if (onTick != null) {
            onTick.accept(this);
        }
    }

    private void growAllPlants() {
        for (int i = 0; i < Config.WIDTH; i++) {
            for (int j = 0; j < Config.HEIGHT; j++) {
                island.getCell(i, j).growPlants();
            }
        }
    }

    // для консольного запуска как раньше
    public static void main(String[] args) {
        // запускаем gui
        javax.swing.SwingUtilities.invokeLater(() -> {
            IslandGUI gui = new IslandGUI();
            gui.setVisible(true);
        });
    }
}
