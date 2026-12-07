package island;

import java.util.HashMap;
import java.util.Map;

// все параметры симуляции в одном месте чтобы легко крутить
public class Config {

    // размер острова
    public static int WIDTH = 40;
    public static int HEIGHT = 15;

    // сколько миллисекунд длится один такт
    public static int TICK_DURATION_MS = 1000;

    // сколько тактов максимум крутить (0 = бесконечно)
    public static int MAX_TICKS = 100;

    // условие остановки - если животных меньше этого числа то стоп
    public static int MIN_ANIMALS_TO_CONTINUE = 5;

    // стартовое количество каждого вида
    public static Map<String, Integer> START_COUNT = new HashMap<>();

    // сколько детенышей рождается за раз
    public static Map<String, Integer> OFFSPRING_COUNT = new HashMap<>();

    // вероятность что животное вообще попытается подвинуться (0-100)
    public static Map<String, Integer> MOVE_CHANCE = new HashMap<>();

    // вероятность размножения если есть пара и сытость нормальная
    public static Map<String, Integer> REPRODUCE_CHANCE = new HashMap<>();

    static {
        // стартовые количества - можно менять
        START_COUNT.put("Волк", 10);
        START_COUNT.put("Удав", 5);
        START_COUNT.put("Лиса", 8);
        START_COUNT.put("Медведь", 3);
        START_COUNT.put("Орел", 6);
        START_COUNT.put("Лошадь", 10);
        START_COUNT.put("Олень", 12);
        START_COUNT.put("Кролик", 30);
        START_COUNT.put("Мышь", 50);
        START_COUNT.put("Коза", 15);
        START_COUNT.put("Овца", 15);
        START_COUNT.put("Кабан", 8);
        START_COUNT.put("Буйвол", 4);
        START_COUNT.put("Утка", 20);
        START_COUNT.put("Гусеница", 40);
        START_COUNT.put("Растения", 100); // на всю карту примерно

        // сколько детей рождается
        OFFSPRING_COUNT.put("Волк", 1);
        OFFSPRING_COUNT.put("Удав", 2);
        OFFSPRING_COUNT.put("Лиса", 2);
        OFFSPRING_COUNT.put("Медведь", 1);
        OFFSPRING_COUNT.put("Орел", 1);
        OFFSPRING_COUNT.put("Лошадь", 1);
        OFFSPRING_COUNT.put("Олень", 1);
        OFFSPRING_COUNT.put("Кролик", 2);
        OFFSPRING_COUNT.put("Мышь", 2);
        OFFSPRING_COUNT.put("Коза", 1);
        OFFSPRING_COUNT.put("Овца", 1);
        OFFSPRING_COUNT.put("Кабан", 2);
        OFFSPRING_COUNT.put("Буйвол", 1);
        OFFSPRING_COUNT.put("Утка", 2);
        OFFSPRING_COUNT.put("Гусеница", 3);

        // шанс сдвинуться
        MOVE_CHANCE.put("Волк", 70);
        MOVE_CHANCE.put("Удав", 40);
        MOVE_CHANCE.put("Лиса", 80);
        MOVE_CHANCE.put("Медведь", 50);
        MOVE_CHANCE.put("Орел", 90);
        MOVE_CHANCE.put("Лошадь", 60);
        MOVE_CHANCE.put("Олень", 70);
        MOVE_CHANCE.put("Кролик", 85);
        MOVE_CHANCE.put("Мышь", 90);
        MOVE_CHANCE.put("Коза", 55);
        MOVE_CHANCE.put("Овца", 50);
        MOVE_CHANCE.put("Кабан", 45);
        MOVE_CHANCE.put("Буйвол", 40);
        MOVE_CHANCE.put("Утка", 75);
        MOVE_CHANCE.put("Гусеница", 0); // не двигается

        // шанс размножиться
        REPRODUCE_CHANCE.put("Волк", 30);
        REPRODUCE_CHANCE.put("Удав", 25);
        REPRODUCE_CHANCE.put("Лиса", 40);
        REPRODUCE_CHANCE.put("Медведь", 20);
        REPRODUCE_CHANCE.put("Орел", 35);
        REPRODUCE_CHANCE.put("Лошадь", 25);
        REPRODUCE_CHANCE.put("Олень", 30);
        REPRODUCE_CHANCE.put("Кролик", 30);
        REPRODUCE_CHANCE.put("Мышь", 35);
        REPRODUCE_CHANCE.put("Коза", 35);
        REPRODUCE_CHANCE.put("Овца", 35);
        REPRODUCE_CHANCE.put("Кабан", 40);
        REPRODUCE_CHANCE.put("Буйвол", 20);
        REPRODUCE_CHANCE.put("Утка", 50);
        REPRODUCE_CHANCE.put("Гусеница", 40);
    }

    // характеристики из таблицы 2
    public static class AnimalStats {
        public final double weight;
        public final int maxPerCell;
        public final int speed;
        public final double foodNeeded;

        public AnimalStats(double weight, int maxPerCell, int speed, double foodNeeded) {
            this.weight = weight;
            this.maxPerCell = maxPerCell;
            this.speed = speed;
            this.foodNeeded = foodNeeded;
        }
    }

    public static final Map<String, AnimalStats> STATS = new HashMap<>();

    static {
        STATS.put("Волк", new AnimalStats(50, 30, 3, 8));
        STATS.put("Удав", new AnimalStats(15, 30, 1, 3));
        STATS.put("Лиса", new AnimalStats(8, 30, 2, 2));
        STATS.put("Медведь", new AnimalStats(500, 5, 2, 80));
        STATS.put("Орел", new AnimalStats(6, 20, 3, 1));
        STATS.put("Лошадь", new AnimalStats(400, 20, 4, 60));
        STATS.put("Олень", new AnimalStats(300, 20, 4, 50));
        STATS.put("Кролик", new AnimalStats(2, 150, 2, 0.45));
        STATS.put("Мышь", new AnimalStats(0.05, 500, 1, 0.01));
        STATS.put("Коза", new AnimalStats(60, 140, 3, 10));
        STATS.put("Овца", new AnimalStats(70, 140, 3, 15));
        STATS.put("Кабан", new AnimalStats(400, 50, 2, 50));
        STATS.put("Буйвол", new AnimalStats(700, 10, 3, 100));
        STATS.put("Утка", new AnimalStats(1, 200, 4, 0.15));
        STATS.put("Гусеница", new AnimalStats(0.01, 1000, 0, 0));
        STATS.put("Растения", new AnimalStats(1, 200, 0, 0));
    }

    // цветной ascii - никаких эмодзи
    // ANSI коды цветов
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";
    public static final String BRIGHT_RED = "\u001B[91m";
    public static final String BRIGHT_GREEN = "\u001B[92m";
    public static final String BRIGHT_YELLOW = "\u001B[93m";
    public static final String BRIGHT_BLUE = "\u001B[94m";
    public static final String BRIGHT_PURPLE = "\u001B[95m";
    public static final String BRIGHT_CYAN = "\u001B[96m";
    public static final String GRAY = "\u001B[90m";
    public static final String BOLD = "\u001B[1m";

    // символ + цвет для каждого вида
    public static final Map<String, String> SYMBOLS = new HashMap<>();
    public static final Map<String, String> COLORS = new HashMap<>();

    static {
        // хищники - красные/оранжевые
        SYMBOLS.put("Волк", "W");
        COLORS.put("Волк", BRIGHT_RED);
        SYMBOLS.put("Удав", "S");
        COLORS.put("Удав", RED);
        SYMBOLS.put("Лиса", "F");
        COLORS.put("Лиса", YELLOW);
        SYMBOLS.put("Медведь", "B");
        COLORS.put("Медведь", BRIGHT_PURPLE);
        SYMBOLS.put("Орел", "E");
        COLORS.put("Орел", BRIGHT_YELLOW);

        // травоядные - зеленые/синие
        SYMBOLS.put("Лошадь", "H");
        COLORS.put("Лошадь", BRIGHT_GREEN);
        SYMBOLS.put("Олень", "D");
        COLORS.put("Олень", GREEN);
        SYMBOLS.put("Кролик", "R");
        COLORS.put("Кролик", CYAN);
        SYMBOLS.put("Мышь", "m");
        COLORS.put("Мышь", GRAY);
        SYMBOLS.put("Коза", "G");
        COLORS.put("Коза", BRIGHT_GREEN);
        SYMBOLS.put("Овца", "s");
        COLORS.put("Овца", WHITE);
        SYMBOLS.put("Кабан", "o");
        COLORS.put("Кабан", YELLOW);
        SYMBOLS.put("Буйвол", "U");
        COLORS.put("Буйвол", BLUE);
        SYMBOLS.put("Утка", "u");
        COLORS.put("Утка", BRIGHT_CYAN);
        SYMBOLS.put("Гусеница", "c");
        COLORS.put("Гусеница", GREEN);

        // растения и пусто
        SYMBOLS.put("Растения", ".");
        COLORS.put("Растения", BRIGHT_GREEN);
        SYMBOLS.put("пусто", " ");
        COLORS.put("пусто", GRAY);
    }

    public static String colored(String name) {
        String sym = SYMBOLS.getOrDefault(name, "?");
        String col = COLORS.getOrDefault(name, RESET);
        return col + sym + RESET;
    }

    // таблица вероятностей поедания из таблицы 1
    // ключ - кто ест, значение - мапа кого ест и с каким шансом
    public static final Map<String, Map<String, Integer>> EAT_PROB = new HashMap<>();

    static {
        // волк
        Map<String, Integer> wolf = new HashMap<>();
        wolf.put("Лошадь", 10);
        wolf.put("Олень", 15);
        wolf.put("Кролик", 60);
        wolf.put("Мышь", 80);
        wolf.put("Коза", 60);
        wolf.put("Овца", 70);
        wolf.put("Кабан", 15);
        wolf.put("Буйвол", 10);
        wolf.put("Утка", 40);
        EAT_PROB.put("Волк", wolf);

        // удав
        Map<String, Integer> boa = new HashMap<>();
        boa.put("Лиса", 15);
        boa.put("Кролик", 20);
        boa.put("Мышь", 40);
        boa.put("Утка", 10);
        EAT_PROB.put("Удав", boa);

        // лиса
        Map<String, Integer> fox = new HashMap<>();
        fox.put("Кролик", 70);
        fox.put("Мышь", 90);
        fox.put("Утка", 60);
        fox.put("Гусеница", 40);
        EAT_PROB.put("Лиса", fox);

        // медведь
        Map<String, Integer> bear = new HashMap<>();
        bear.put("Удав", 80);
        bear.put("Лошадь", 40);
        bear.put("Олень", 80);
        bear.put("Кролик", 80);
        bear.put("Мышь", 90);
        bear.put("Коза", 70);
        bear.put("Овца", 70);
        bear.put("Кабан", 50);
        bear.put("Буйвол", 20);
        bear.put("Утка", 10);
        EAT_PROB.put("Медведь", bear);

        // орел
        Map<String, Integer> eagle = new HashMap<>();
        eagle.put("Лиса", 10);
        eagle.put("Кролик", 90);
        eagle.put("Мышь", 90);
        eagle.put("Утка", 80);
        EAT_PROB.put("Орел", eagle);

        // лошадь только растения
        Map<String, Integer> horse = new HashMap<>();
        horse.put("Растения", 100);
        EAT_PROB.put("Лошадь", horse);

        // олень
        Map<String, Integer> deer = new HashMap<>();
        deer.put("Растения", 100);
        EAT_PROB.put("Олень", deer);

        // кролик
        Map<String, Integer> rabbit = new HashMap<>();
        rabbit.put("Растения", 100);
        EAT_PROB.put("Кролик", rabbit);

        // мышь
        Map<String, Integer> mouse = new HashMap<>();
        mouse.put("Гусеница", 90);
        mouse.put("Растения", 100);
        EAT_PROB.put("Мышь", mouse);

        // коза
        Map<String, Integer> goat = new HashMap<>();
        goat.put("Растения", 100);
        EAT_PROB.put("Коза", goat);

        // овца
        Map<String, Integer> sheep = new HashMap<>();
        sheep.put("Растения", 100);
        EAT_PROB.put("Овца", sheep);

        // кабан
        Map<String, Integer> boar = new HashMap<>();
        boar.put("Мышь", 50);
        boar.put("Гусеница", 90);
        boar.put("Растения", 100);
        EAT_PROB.put("Кабан", boar);

        // буйвол
        Map<String, Integer> buffalo = new HashMap<>();
        buffalo.put("Растения", 100);
        EAT_PROB.put("Буйвол", buffalo);

        // утка
        Map<String, Integer> duck = new HashMap<>();
        duck.put("Гусеница", 90);
        duck.put("Растения", 100);
        EAT_PROB.put("Утка", duck);

        // гусеница
        Map<String, Integer> caterpillar = new HashMap<>();
        caterpillar.put("Растения", 100);
        EAT_PROB.put("Гусеница", caterpillar);
    }
}
