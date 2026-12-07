package island;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

// абстрактный хищник - ест в основном животных
public abstract class Predator extends Animal {

    public Predator(String name, int x, int y, Island island) {
        super(name, x, y, island);
    }

    @Override
    public void eat(Cell cell) {
        if (!alive) return;
        if (satiety >= foodNeeded * 0.9) return; // уже сыт

        // сначала пробуем животных
        List<Animal> candidates = new ArrayList<>(cell.getAnimals());
        // перемешаем чтобы не всегда первых ели
        for (int i = candidates.size() - 1; i > 0; i--) {
            int j = ThreadLocalRandom.current().nextInt(i + 1);
            Animal tmp = candidates.get(i);
            candidates.set(i, candidates.get(j));
            candidates.set(j, tmp);
        }

        for (Animal other : candidates) {
            if (other == this) continue;
            if (!other.isAlive()) continue;
            if (other.getName().equals(name)) continue; // своих не едим

            if (tryEat(other, cell)) {
                // System.out.println(name + " съел " + other.getName());
                return; // одного за раз достаточно
            }
        }

        // некоторые хищники могут есть растения? нет по таблице
    }
}
