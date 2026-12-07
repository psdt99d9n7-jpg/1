package island;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("логика размножения")
class ReproduceTest {

    private Island island;
    private Cell cell;

    @BeforeEach
    void setUp() {
        Config.WIDTH = 5;
        Config.HEIGHT = 5;
        // повысим шанс размножения для стабильности тестов
        Config.REPRODUCE_CHANCE.put("Волк", 100);
        island = new Island(5, 5);
        cell = island.getCell(1, 1);
    }

    @Test
    @DisplayName("два волка на клетке — появляются детеныши")
    void twoWolvesReproduceAndCreateOffspring() {
        Wolf w1 = new Wolf(1, 1, island);
        Wolf w2 = new Wolf(1, 1, island);
        w1.setSatiety(w1.getFoodNeeded());
        w2.setSatiety(w2.getFoodNeeded());
        cell.addAnimal(w1);
        cell.addAnimal(w2);

        int before = cell.countOfType("Волк");
        w1.reproduce(cell);
        int after = cell.countOfType("Волк");

        assertTrue(after > before, "должно появиться хотя бы один детеныш");
    }

    @Test
    @DisplayName("один волк на клетке — размножения нет")
    void singleWolfDoesNotReproduce() {
        Wolf w = new Wolf(1, 1, island);
        w.setSatiety(w.getFoodNeeded());
        cell.addAnimal(w);

        int before = cell.countOfType("Волк");
        w.reproduce(cell);

        assertEquals(before, cell.countOfType("Волк"));
    }

    @Test
    @DisplayName("разные виды на клетке — размножения нет")
    void differentSpeciesDoNotReproduce() {
        Wolf wolf = new Wolf(1, 1, island);
        Fox fox = new Fox(1, 1, island);
        wolf.setSatiety(wolf.getFoodNeeded());
        cell.addAnimal(wolf);
        cell.addAnimal(fox);

        int wolvesBefore = cell.countOfType("Волк");
        wolf.reproduce(cell);

        assertEquals(wolvesBefore, cell.countOfType("Волк"));
    }

    @Test
    @DisplayName("превышен лимит на клетке — размножения нет")
    void noReproduceWhenCellLimitReached() {
        int max = Config.STATS.get("Волк").maxPerCell;
        Config.REPRODUCE_CHANCE.put("Волк", 100);

        for (int i = 0; i < max; i++) {
            Wolf w = new Wolf(1, 1, island);
            w.setSatiety(w.getFoodNeeded());
            cell.addAnimal(w);
        }

        int before = cell.countOfType("Волк");
        cell.getAnimalsOfType("Волк").get(0).reproduce(cell);

        assertEquals(before, cell.countOfType("Волк"));
        assertTrue(before >= max);
    }
}
