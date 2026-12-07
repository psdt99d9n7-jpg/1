package island;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

// базовый класс для всех животных
// lombok убирает ручные геттеры сеттеры toString
@Slf4j
@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true)
public abstract class Animal {

    @ToString.Include
    protected String name;

    @ToString.Include
    protected double weight;

    protected int maxPerCell;
    protected int speed;
    protected double foodNeeded;

    @ToString.Include
    protected double satiety;

    protected boolean alive = true;

    @ToString.Include
    protected int x;

    @ToString.Include
    protected int y;

    @ToString.Exclude
    protected Island island;

    public Animal(String name, int x, int y, Island island) {
        if (weight < 0) {
            // валидация будет в наследниках через stats
        }
        this.name = name;
        this.x = x;
        this.y = y;
        this.island = island;
        Config.AnimalStats stats = Config.STATS.get(name);
        if (stats == null) {
            throw new IllegalArgumentException("неизвестный вид: " + name);
        }
        if (stats.weight < 0) {
            throw new IllegalArgumentException("вес не может быть отрицательным: " + name);
        }
        this.weight = stats.weight;
        this.maxPerCell = stats.maxPerCell;
        this.speed = stats.speed;
        this.foodNeeded = stats.foodNeeded;
        // стартуем сытыми наполовину
        this.satiety = foodNeeded / 2.0;
    }

    public boolean isAlive() {
        return alive;
    }

    public void die() {
        if (alive) {
            alive = false;
            log.info("{} умер", name);
        }
    }

    // каждый такт сытость чуть падает
    public void hungerTick() {
        if (foodNeeded <= 0) return; // гусеница не голодает
        satiety -= foodNeeded * 0.25;
        if (satiety <= 0) {
            satiety = 0;
            die();
            log.debug("{} умер от голода", name);
        }
    }

    public abstract void eat(Cell cell);

    public void reproduce(Cell cell) {
        if (!alive) return;
        if (satiety < foodNeeded * 0.5) return;

        List<Animal> same = cell.getAnimalsOfType(name);
        long aliveCount = same.stream().filter(Animal::isAlive).count();
        if (aliveCount < 2) return;

        int chance = Config.REPRODUCE_CHANCE.getOrDefault(name, 20);
        if (ThreadLocalRandom.current().nextInt(100) >= chance) return;

        if (cell.countOfType(name) >= maxPerCell) return;

        int kids = Config.OFFSPRING_COUNT.getOrDefault(name, 1);
        for (int i = 0; i < kids; i++) {
            if (cell.countOfType(name) >= maxPerCell) break;
            Animal baby = createOffspring();
            if (baby != null) {
                cell.addAnimal(baby);
                log.info("{} размножился, появился детеныш", name);
            }
        }
    }

    protected abstract Animal createOffspring();

    public void move() {
        if (!alive) return;
        if (speed <= 0) return;

        int chance = Config.MOVE_CHANCE.getOrDefault(name, 50);
        if (ThreadLocalRandom.current().nextInt(100) >= chance) return;

        int dx = ThreadLocalRandom.current().nextInt(-speed, speed + 1);
        int dy = ThreadLocalRandom.current().nextInt(-speed, speed + 1);
        if (dx == 0 && dy == 0) return;

        int newX = x + dx;
        int newY = y + dy;

        if (newX < 0 || newX >= island.getWidth() || newY < 0 || newY >= island.getHeight()) return;

        Cell target = island.getCell(newX, newY);
        if (target.countOfType(name) >= maxPerCell) return;

        Cell current = island.getCell(x, y);
        current.removeAnimal(this);

        x = newX;
        y = newY;
        target.addAnimal(this);
        log.debug("{} переместился на ({}, {})", name, x, y);
    }

    protected boolean tryEat(Animal food, Cell cell) {
        Map<String, Integer> probs = Config.EAT_PROB.get(name);
        if (probs == null) return false;
        Integer chance = probs.get(food.getName());
        if (chance == null || chance == 0) return false;

        if (ThreadLocalRandom.current().nextInt(100) < chance) {
            double gain = Math.min(food.getWeight(), foodNeeded - satiety);
            if (gain <= 0) gain = food.getWeight() * 0.3;
            satiety = Math.min(foodNeeded, satiety + gain);
            food.die();
            cell.removeAnimal(food);
            log.info("{} съел {}", name, food.getName());
            return true;
        }
        return false;
    }

    protected boolean tryEatPlant(Cell cell) {
        Map<String, Integer> probs = Config.EAT_PROB.get(name);
        if (probs == null) return false;
        Integer chance = probs.get("Растения");
        if (chance == null || chance == 0) return false;

        if (cell.getPlants() <= 0) return false;
        if (ThreadLocalRandom.current().nextInt(100) < chance) {
            double need = foodNeeded - satiety;
            if (need <= 0) return false;
            int canEat = (int) Math.ceil(need);
            int eaten = Math.min(canEat, cell.getPlants());
            cell.removePlants(eaten);
            satiety = Math.min(foodNeeded, satiety + eaten);
            log.debug("{} съел растения ({})", name, eaten);
            return true;
        }
        return false;
    }
}
