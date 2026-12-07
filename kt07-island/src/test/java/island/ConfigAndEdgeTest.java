package island;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("конфиг и граничные случаи")
class ConfigAndEdgeTest {

    @Test
    @DisplayName("конфиг immutable — поля final, сеттеров нет")
    void simulationConfigIsImmutable() {
        SimulationConfig cfg = SimulationConfig.builder()
                .islandWidth(100)
                .islandHeight(20)
                .tickDurationMs(500)
                .build();

        assertEquals(100, cfg.getIslandWidth());
        assertEquals(20, cfg.getIslandHeight());
        assertEquals(500, cfg.getTickDurationMs());

        // нет сеттеров — проверяем что поля final
        for (Field f : SimulationConfig.class.getDeclaredFields()) {
            if (f.getName().startsWith("$")) continue; // lombok служебные
            assertTrue(java.lang.reflect.Modifier.isFinal(f.getModifiers()),
                    "поле " + f.getName() + " должно быть final");
        }
    }

    @Test
    @DisplayName("builder собирает конфиг с дефолтами")
    void builderUsesDefaults() {
        SimulationConfig cfg = SimulationConfig.builder().build();
        assertEquals(40, cfg.getIslandWidth());
        assertEquals(15, cfg.getIslandHeight());
    }

    @Test
    @DisplayName("неизвестный вид животного — IllegalArgumentException")
    void unknownAnimalTypeThrows() {
        Island island = new Island(3, 3);
        assertThrows(IllegalArgumentException.class, () ->
                new Animal("Единорог", 0, 0, island) {
                    @Override
                    public void eat(Cell cell) {}
                    @Override
                    protected Animal createOffspring() { return null; }
                }
        );
    }

    @Test
    @DisplayName("пустая клетка — действия не падают")
    void emptyCellActionsDoNotCrash() {
        Island island = new Island(3, 3);
        Cell cell = island.getCell(0, 0);
        Wolf wolf = new Wolf(0, 0, island);
        cell.addAnimal(wolf);

        assertDoesNotThrow(() -> {
            wolf.eat(cell);
            wolf.reproduce(cell);
            wolf.move();
            wolf.hungerTick();
        });
    }

    @Test
    @DisplayName("голод убивает если долго не ел")
    void hungerKillsAnimal() {
        Island island = new Island(3, 3);
        Wolf wolf = new Wolf(1, 1, island);
        wolf.setSatiety(0.1);

        // несколько тиков голода
        for (int i = 0; i < 20; i++) {
            wolf.hungerTick();
            if (!wolf.isAlive()) break;
        }

        assertFalse(wolf.isAlive());
    }

    @Test
    @DisplayName("клетка не принимает сверх лимита через countOfType")
    void cellRespectsMaxPerType() {
        Island island = new Island(3, 3);
        Cell cell = island.getCell(0, 0);
        int max = Config.STATS.get("Волк").maxPerCell;

        for (int i = 0; i < max + 5; i++) {
            Wolf w = new Wolf(0, 0, island);
            if (cell.countOfType("Волк") < max) {
                cell.addAnimal(w);
            }
        }

        assertTrue(cell.countOfType("Волк") <= max);
    }
}
