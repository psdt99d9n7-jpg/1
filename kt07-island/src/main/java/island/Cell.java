package island;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

// одна клетка острова
// @RequiredArgsConstructor генерит конструктор для final полей (x, y)
//
// @Data тут нельзя использовать потому что:
// 1) equals/hashCode по умолчанию включат список animals
// 2) список меняется во время симуляции → hashCode будет плясать
// 3) два Cell с одинаковыми координатами но разным составом животных
//    станут "не равны", хотя по смыслу локация та же
// 4) equals с коллекцией животных легко даёт рекурсию или тяжёлые сравнения
// поэтому equals/hashCode не генерим, координаты достаточно через геттеры
@Getter
@RequiredArgsConstructor
public class Cell {

    private final int x;
    private final int y;

    @Setter
    private int plants;

    private final List<Animal> animals = new CopyOnWriteArrayList<>();

    public void setPlants(int plants) {
        this.plants = Math.max(0, Math.min(plants, Config.STATS.get("Растения").maxPerCell));
    }

    public void addPlants(int amount) {
        setPlants(this.plants + amount);
    }

    public void removePlants(int amount) {
        setPlants(this.plants - amount);
    }

    public void addAnimal(Animal a) {
        if (a != null && a.isAlive()) {
            animals.add(a);
        }
    }

    public void removeAnimal(Animal a) {
        animals.remove(a);
    }

    public int countOfType(String type) {
        int c = 0;
        for (Animal a : animals) {
            if (a.isAlive() && a.getName().equals(type)) c++;
        }
        return c;
    }

    public List<Animal> getAnimalsOfType(String type) {
        return animals.stream()
                .filter(a -> a.isAlive() && a.getName().equals(type))
                .collect(Collectors.toList());
    }

    public void cleanDead() {
        animals.removeIf(a -> !a.isAlive());
    }

    public void growPlants() {
        int max = Config.STATS.get("Растения").maxPerCell;
        if (plants < max) {
            int grow = 1 + (int) (Math.random() * 3);
            addPlants(grow);
        }
    }

    public int totalAnimals() {
        int c = 0;
        for (Animal a : animals) {
            if (a.isAlive()) c++;
        }
        return c;
    }
}
