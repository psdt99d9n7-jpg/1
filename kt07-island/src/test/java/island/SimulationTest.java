package island;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("управление симуляцией")
@Timeout(20)
class SimulationTest {

    private int width, height, tickMs, maxTicks, minAnimals;
    private Simulation simulation;

    @BeforeEach
    void setUp() {
        width = Config.WIDTH;
        height = Config.HEIGHT;
        tickMs = Config.TICK_DURATION_MS;
        maxTicks = Config.MAX_TICKS;
        minAnimals = Config.MIN_ANIMALS_TO_CONTINUE;
        Config.WIDTH = 10;
        Config.HEIGHT = 5;
        Config.TICK_DURATION_MS = 50;
        Config.MAX_TICKS = 0;
        Config.MIN_ANIMALS_TO_CONTINUE = 0;
        simulation = new Simulation();
    }

    @AfterEach
    void tearDown() {
        simulation.stop();
        Config.WIDTH = width;
        Config.HEIGHT = height;
        Config.TICK_DURATION_MS = tickMs;
        Config.MAX_TICKS = maxTicks;
        Config.MIN_ANIMALS_TO_CONTINUE = minAnimals;
    }

    private CountDownLatch countTicks(int ticks) {
        CountDownLatch latch = new CountDownLatch(ticks);
        simulation.setOnTick(s -> {
            if (s.getTick() > 0) latch.countDown();
        });
        return latch;
    }

    @Test
    @DisplayName("start заселяет остров и считает такты")
    void startRunsTicks() throws InterruptedException {
        CountDownLatch latch = countTicks(3);
        simulation.start();
        simulation.start();

        assertTrue(latch.await(10, TimeUnit.SECONDS));
        assertTrue(simulation.isRunning());
        assertTrue(simulation.getTick() >= 3);
        assertFalse(simulation.getIsland().getAllAnimals().isEmpty());
    }

    @Test
    @DisplayName("pause и resume")
    void pauseAndResume() {
        simulation.resume();
        assertFalse(simulation.isRunning());
        simulation.start();
        simulation.pause();
        assertTrue(simulation.isPaused());
        assertFalse(simulation.isRunning());
        simulation.resume();
        assertTrue(simulation.isRunning());
    }

    @Test
    @DisplayName("смена скорости не останавливает симуляцию")
    void changeSpeed() throws InterruptedException {
        simulation.start();
        CountDownLatch latch = countTicks(2);
        simulation.setTickMs(1);

        assertTrue(latch.await(10, TimeUnit.SECONDS));
        assertTrue(simulation.isRunning());
    }

    @Test
    @DisplayName("reset возвращает пустой остров и нулевой счётчик")
    void reset() throws InterruptedException {
        CountDownLatch latch = countTicks(1);
        simulation.start();
        assertTrue(latch.await(10, TimeUnit.SECONDS));

        simulation.reset();

        assertEquals(0, simulation.getTick());
        assertFalse(simulation.isRunning());
        assertEquals(0, simulation.getIsland().totalAliveAnimals());
    }

    @Test
    @DisplayName("остановка по MAX_TICKS")
    void stopsAfterMaxTicks() throws InterruptedException {
        Config.MAX_TICKS = 2;
        CountDownLatch stopped = new CountDownLatch(1);
        simulation.setOnTick(s -> {
            if (s.getTick() > 2 && !s.isRunning()) stopped.countDown();
        });
        simulation.start();

        assertTrue(stopped.await(10, TimeUnit.SECONDS));
    }

    @Test
    @DisplayName("остановка, когда животных меньше минимума")
    void stopsWhenTooFewAnimals() throws InterruptedException {
        Config.MIN_ANIMALS_TO_CONTINUE = Integer.MAX_VALUE;
        CountDownLatch stopped = new CountDownLatch(1);
        simulation.setOnTick(s -> {
            if (s.getTick() == 1 && !s.isRunning()) stopped.countDown();
        });
        simulation.start();

        assertTrue(stopped.await(10, TimeUnit.SECONDS));
    }
}
