package island;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@DisplayName("все 15 видов животных")
class SpeciesTest {

    static Stream<org.junit.jupiter.params.provider.Arguments> species() {
        return Stream.of(
                arguments("Волк", (Island.AnimalFactory) Wolf::new),
                arguments("Удав", (Island.AnimalFactory) Boa::new),
                arguments("Лиса", (Island.AnimalFactory) Fox::new),
                arguments("Медведь", (Island.AnimalFactory) Bear::new),
                arguments("Орел", (Island.AnimalFactory) Eagle::new),
                arguments("Лошадь", (Island.AnimalFactory) Horse::new),
                arguments("Олень", (Island.AnimalFactory) Deer::new),
                arguments("Кролик", (Island.AnimalFactory) Rabbit::new),
                arguments("Мышь", (Island.AnimalFactory) Mouse::new),
                arguments("Коза", (Island.AnimalFactory) Goat::new),
                arguments("Овца", (Island.AnimalFactory) Sheep::new),
                arguments("Кабан", (Island.AnimalFactory) Boar::new),
                arguments("Буйвол", (Island.AnimalFactory) Buffalo::new),
                arguments("Утка", (Island.AnimalFactory) Duck::new),
                arguments("Гусеница", (Island.AnimalFactory) Caterpillar::new));
    }

    @ParameterizedTest(name = "{0}: характеристики из таблицы и детёныш того же вида")
    @MethodSource("species")
    void statsAndOffspring(String name, Island.AnimalFactory factory) {
        Island island = new Island(3, 3);
        Animal parent = factory.create(1, 2, island);
        Config.AnimalStats stats = Config.STATS.get(name);

        assertAll(
                () -> assertEquals(name, parent.getName()),
                () -> assertEquals(stats.weight, parent.getWeight()),
                () -> assertEquals(stats.speed, parent.getSpeed()),
                () -> assertEquals(stats.foodNeeded / 2.0, parent.getSatiety()));

        Animal child = parent.createOffspring();
        assertNotSame(parent, child);
        assertEquals(parent.getClass(), child.getClass());
        assertEquals(1, child.getX());
        assertEquals(2, child.getY());
    }
}
