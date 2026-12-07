package island;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("клетка и остров")
class CellAndIslandTest {

    private final int maxPlants = Config.STATS.get("Растения").maxPerCell;

    @Test
    @DisplayName("растения не уходят в минус и не превышают лимит")
    void plantsAreClamped() {
        Cell cell = new Cell(0, 0);
        cell.removePlants(10);
        assertEquals(0, cell.getPlants());
        cell.addPlants(maxPlants + 100);
        assertEquals(maxPlants, cell.getPlants());
        cell.growPlants();
        assertEquals(maxPlants, cell.getPlants());
    }

    @Test
    @DisplayName("за такт вырастает от 1 до 3 растений")
    void plantsGrow() {
        Cell cell = new Cell(0, 0);
        cell.growPlants();
        assertTrue(cell.getPlants() >= 1 && cell.getPlants() <= 3);
    }

    @Test
    @DisplayName("null и мёртвое животное не добавляются, мёртвые удаляются")
    void deadAnimalsAreIgnored() {
        Island island = new Island(2, 2);
        Cell cell = island.getCell(0, 0);
        Wolf dead = new Wolf(0, 0, island);
        dead.die();
        cell.addAnimal(null);
        cell.addAnimal(dead);
        assertTrue(cell.getAnimals().isEmpty());

        Wolf wolf = new Wolf(0, 0, island);
        cell.addAnimal(wolf);
        wolf.die();
        assertEquals(0, cell.totalAnimals());
        cell.cleanDead();
        assertTrue(cell.getAnimals().isEmpty());
    }

    @ParameterizedTest(name = "клетка ({0}; {1}) вне острова 4x3")
    @CsvSource({"-1,0", "0,-1", "4,0", "0,3"})
    void outOfBoundsCellIsNull(int x, int y) {
        assertNull(new Island(4, 3).getCell(x, y));
    }

    @Test
    @DisplayName("populate заселяет все виды без превышения лимитов")
    void populate() {
        Island island = new Island(40, 15);
        assertEquals(40, island.getWidth());
        assertEquals(15, island.getHeight());
        island.populate();

        var stats = island.getStats();
        Config.START_COUNT.keySet().forEach(type -> assertTrue(stats.get(type) > 0, type));
        assertEquals(island.getAllAnimals().size(), island.totalAliveAnimals());
        for (int x = 0; x < 40; x++) {
            for (int y = 0; y < 15; y++) {
                Cell cell = island.getCell(x, y);
                for (Animal a : cell.getAnimals()) {
                    assertTrue(cell.countOfType(a.getName()) <= a.getMaxPerCell());
                }
            }
        }
    }

    @Test
    @DisplayName("cleanAllDead убирает мёртвых со всех клеток")
    void cleanAllDead() {
        Island island = new Island(3, 3);
        Wolf wolf = new Wolf(2, 2, island);
        island.getCell(2, 2).addAnimal(wolf);
        wolf.die();
        island.cleanAllDead();
        assertTrue(island.getCell(2, 2).getAnimals().isEmpty());
    }

    @Test
    @DisplayName("BUG-02: на маленьком острове животное не выходит за край")
    void animalStaysInsideSmallIsland() {
        Island island = new Island(2, 2);
        Wolf wolf = new Wolf(1, 1, island);
        island.getCell(1, 1).addAnimal(wolf);

        for (int i = 0; i < 200; i++) {
            wolf.move();
            assertNotNull(island.getCell(wolf.getX(), wolf.getY()));
        }
    }

    @Test
    @DisplayName("BUG-01: removeAnimal удаляет именно переданное животное")
    void removesExactlyThatAnimal() {
        Island island = new Island(2, 2);
        Cell cell = island.getCell(0, 0);
        Wolf first = new Wolf(0, 0, island);
        Wolf second = new Wolf(0, 0, island);
        cell.addAnimal(first);
        cell.addAnimal(second);

        cell.removeAnimal(second);

        assertSame(first, cell.getAnimals().get(0));
    }
}
