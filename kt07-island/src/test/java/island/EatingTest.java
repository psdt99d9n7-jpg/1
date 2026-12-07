package island;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("логика питания")
class EatingTest {

    private Island island;
    private Cell cell;

    @BeforeEach
    void setUp() {
        // маленький остров для изоляции
        Config.WIDTH = 5;
        Config.HEIGHT = 5;
        island = new Island(5, 5);
        cell = island.getCell(2, 2);
    }

    @Test
    @DisplayName("волк ест кролика на одной клетке — сытость растёт, кролик умирает")
    void wolfEatsRabbitWhenBothOnSameLocation() {
        Wolf wolf = new Wolf(2, 2, island);
        Rabbit rabbit = new Rabbit(2, 2, island);
        cell.addAnimal(wolf);
        cell.addAnimal(rabbit);

        double satietyBefore = wolf.getSatiety();
        // заставляем быть голодным
        wolf.setSatiety(1.0);

        // много попыток из-за вероятности 60%
        boolean eaten = false;
        for (int i = 0; i < 50; i++) {
            if (!rabbit.isAlive()) {
                eaten = true;
                break;
            }
            wolf.eat(cell);
        }

        assertTrue(eaten || !rabbit.isAlive(), "кролик должен быть съеден хотя бы раз из 50 попыток");
        if (!rabbit.isAlive()) {
            assertTrue(wolf.getSatiety() > 1.0, "сытость волка должна вырасти");
        }
    }

    @Test
    @DisplayName("волк не ест растения")
    void wolfDoesNotEatPlants() {
        Wolf wolf = new Wolf(2, 2, island);
        wolf.setSatiety(1.0);
        cell.addAnimal(wolf);
        cell.setPlants(50);

        int plantsBefore = cell.getPlants();
        wolf.eat(cell);

        // у волка в таблице нет растений — ничего не должно съесться
        assertEquals(plantsBefore, cell.getPlants());
    }

    @Test
    @DisplayName("утка ест гусеницу")
    void duckEatsCaterpillar() {
        Duck duck = new Duck(2, 2, island);
        Caterpillar cat = new Caterpillar(2, 2, island);
        duck.setSatiety(0.01);
        cell.addAnimal(duck);
        cell.addAnimal(cat);

        boolean eaten = false;
        for (int i = 0; i < 30; i++) {
            if (!cat.isAlive()) {
                eaten = true;
                break;
            }
            duck.eat(cell);
        }

        assertTrue(eaten || !cat.isAlive(), "утка должна съесть гусеницу (шанс 90%)");
    }

    @Test
    @DisplayName("сытое животное отказывается есть")
    void fullAnimalRefusesToEat() {
        Wolf wolf = new Wolf(2, 2, island);
        Rabbit rabbit = new Rabbit(2, 2, island);
        // почти полная сытость
        wolf.setSatiety(wolf.getFoodNeeded() * 0.95);
        cell.addAnimal(wolf);
        cell.addAnimal(rabbit);

        wolf.eat(cell);

        // кролик должен остаться живым потому что волк сыт
        assertTrue(rabbit.isAlive());
    }

    @Test
    @DisplayName("голодное животное без еды на клетке ничего не ест")
    void hungryAnimalWithNoFoodDoesNothing() {
        Wolf wolf = new Wolf(2, 2, island);
        wolf.setSatiety(0.5);
        cell.addAnimal(wolf);
        // клетка пустая кроме волка

        double before = wolf.getSatiety();
        wolf.eat(cell);

        assertEquals(before, wolf.getSatiety(), 0.001);
        assertTrue(wolf.isAlive());
    }

    @Test
    @DisplayName("статистика: волк ест кролика примерно в 60% случаев")
    void wolfEatsRabbitAboutSixtyPercent() {
        int success = 0;
        int trials = 200;

        for (int i = 0; i < trials; i++) {
            Island isl = new Island(3, 3);
            Cell c = isl.getCell(1, 1);
            Wolf w = new Wolf(1, 1, isl);
            Rabbit r = new Rabbit(1, 1, isl);
            w.setSatiety(0.5);
            c.addAnimal(w);
            c.addAnimal(r);

            w.eat(c);
            if (!r.isAlive()) success++;
        }

        double rate = success * 100.0 / trials;
        // 60% ± 15% допуск на случайность
        assertTrue(rate > 40 && rate < 80,
                "ожидали ~60%, получили " + rate + "%");
    }
}
