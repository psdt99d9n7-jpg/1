package island;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("логика передвижения")
class MoveTest {

    private Island island;

    @BeforeEach
    void setUp() {
        Config.WIDTH = 10;
        Config.HEIGHT = 10;
        // гарантируем что попытается сдвинуться
        Config.MOVE_CHANCE.put("Волк", 100);
        Config.MOVE_CHANCE.put("Лошадь", 100);
        Config.MOVE_CHANCE.put("Удав", 100);
        island = new Island(10, 10);
    }

    @Test
    @DisplayName("животное меняет координаты при движении")
    void animalChangesCoordinatesWhenMoves() {
        Wolf wolf = new Wolf(5, 5, island);
        island.getCell(5, 5).addAnimal(wolf);

        int oldX = wolf.getX();
        int oldY = wolf.getY();

        // несколько попыток — вдруг выпало dx=0 dy=0
        boolean moved = false;
        for (int i = 0; i < 20; i++) {
            wolf.move();
            if (wolf.getX() != oldX || wolf.getY() != oldY) {
                moved = true;
                break;
            }
        }

        assertTrue(moved, "волк должен сдвинуться хотя бы раз");
    }

    @Test
    @DisplayName("животное не выходит за границы острова")
    void animalDoesNotLeaveIslandBounds() {
        // ставим у края
        Wolf wolf = new Wolf(0, 0, island);
        island.getCell(0, 0).addAnimal(wolf);

        for (int i = 0; i < 30; i++) {
            wolf.move();
            assertTrue(wolf.getX() >= 0 && wolf.getX() < Config.WIDTH);
            assertTrue(wolf.getY() >= 0 && wolf.getY() < Config.HEIGHT);
        }
    }

    @Test
    @DisplayName("скорость лошади до 4 клеток, удава до 1")
    void speedMatchesTable() {
        assertEquals(4, Config.STATS.get("Лошадь").speed);
        assertEquals(1, Config.STATS.get("Удав").speed);
        assertEquals(3, Config.STATS.get("Волк").speed);

        Horse horse = new Horse(5, 5, island);
        island.getCell(5, 5).addAnimal(horse);

        // лошадь не должна улететь дальше чем на 4
        for (int i = 0; i < 15; i++) {
            int ox = horse.getX();
            int oy = horse.getY();
            horse.move();
            int dx = Math.abs(horse.getX() - ox);
            int dy = Math.abs(horse.getY() - oy);
            assertTrue(dx <= 4 && dy <= 4, "лошадь ушла слишком далеко");
        }
    }
}
