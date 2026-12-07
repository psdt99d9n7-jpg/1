package island;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

// сам остров - двумерный массив клеток
public class Island {

    private final Cell[][] cells;
    private final int width;
    private final int height;

    public Island(int width, int height) {
        this.width = width;
        this.height = height;
        cells = new Cell[width][height];
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                cells[i][j] = new Cell(i, j);
            }
        }
    }

    public Cell getCell(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) return null;
        return cells[x][y];
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    // заполняем стартовыми животными и растениями
    public void populate() {
        // растения раскидываем
        int plantTotal = Config.START_COUNT.getOrDefault("Растения", 100);
        for (int i = 0; i < plantTotal; i++) {
            int x = ThreadLocalRandom.current().nextInt(width);
            int y = ThreadLocalRandom.current().nextInt(height);
            cells[x][y].addPlants(1);
        }

        // животные
        spawn("Волк", Wolf::new);
        spawn("Удав", Boa::new);
        spawn("Лиса", Fox::new);
        spawn("Медведь", Bear::new);
        spawn("Орел", Eagle::new);
        spawn("Лошадь", Horse::new);
        spawn("Олень", Deer::new);
        spawn("Кролик", Rabbit::new);
        spawn("Мышь", Mouse::new);
        spawn("Коза", Goat::new);
        spawn("Овца", Sheep::new);
        spawn("Кабан", Boar::new);
        spawn("Буйвол", Buffalo::new);
        spawn("Утка", Duck::new);
        spawn("Гусеница", Caterpillar::new);
    }

    private void spawn(String type, AnimalFactory factory) {
        int count = Config.START_COUNT.getOrDefault(type, 0);
        int maxPer = Config.STATS.get(type).maxPerCell;
        for (int i = 0; i < count; i++) {
            // ищем клетку где еще можно
            for (int attempt = 0; attempt < 50; attempt++) {
                int x = ThreadLocalRandom.current().nextInt(width);
                int y = ThreadLocalRandom.current().nextInt(height);
                if (cells[x][y].countOfType(type) < maxPer) {
                    Animal a = factory.create(x, y, this);
                    cells[x][y].addAnimal(a);
                    break;
                }
            }
        }
    }

    // интерфейс для создания
    @FunctionalInterface
    interface AnimalFactory {
        Animal create(int x, int y, Island island);
    }

    // собрать всех живых животных
    public List<Animal> getAllAnimals() {
        List<Animal> all = new ArrayList<>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                for (Animal a : cells[i][j].getAnimals()) {
                    if (a.isAlive()) all.add(a);
                }
            }
        }
        return all;
    }

    // статистика по видам
    public Map<String, Integer> getStats() {
        Map<String, Integer> stats = new HashMap<>();
        int totalPlants = 0;
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                totalPlants += cells[i][j].getPlants();
                for (Animal a : cells[i][j].getAnimals()) {
                    if (a.isAlive()) {
                        stats.merge(a.getName(), 1, Integer::sum);
                    }
                }
            }
        }
        stats.put("Растения", totalPlants);
        return stats;
    }

    public int totalAliveAnimals() {
        int c = 0;
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                c += cells[i][j].totalAnimals();
            }
        }
        return c;
    }

    // убрать мертвых со всех клеток
    public void cleanAllDead() {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                cells[i][j].cleanDead();
            }
        }
    }
}
