package island;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

// травоядные - в основном растения но некоторые едят гусениц и мышей
public abstract class Herbivore extends Animal {

    public Herbivore(String name, int x, int y, Island island) {
        super(name, x, y, island);
    }

    @Override
    public void eat(Cell cell) {
        if (!alive) return;
        if (satiety >= foodNeeded * 0.9) return;

        // сначала смотрим можно ли съесть кого-то живого (мышь кабан утка)
        List<Animal> candidates = new ArrayList<>(cell.getAnimals());
        for (int i = candidates.size() - 1; i > 0; i--) {
            int j = ThreadLocalRandom.current().nextInt(i + 1);
            Animal tmp = candidates.get(i);
            candidates.set(i, candidates.get(j));
            candidates.set(j, tmp);
        }

        for (Animal other : candidates) {
            if (other == this) continue;
            if (!other.isAlive()) continue;
            if (other.getName().equals(name)) continue;

            if (tryEat(other, cell)) {
                // System.out.println(name + " съел " + other.getName());
                return;
            }
        }

        // потом растения
        tryEatPlant(cell);
    }
}
