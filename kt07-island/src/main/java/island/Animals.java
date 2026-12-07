package island;

// конкретные виды животных
// каждый просто вызывает супер и умеет создавать детенышей

class Wolf extends Predator {
    public Wolf(int x, int y, Island island) {
        super("Волк", x, y, island);
    }

    @Override
    protected Animal createOffspring() {
        return new Wolf(x, y, island);
    }
}

class Boa extends Predator {
    public Boa(int x, int y, Island island) {
        super("Удав", x, y, island);
    }

    @Override
    protected Animal createOffspring() {
        return new Boa(x, y, island);
    }
}

class Fox extends Predator {
    public Fox(int x, int y, Island island) {
        super("Лиса", x, y, island);
    }

    @Override
    protected Animal createOffspring() {
        return new Fox(x, y, island);
    }
}

class Bear extends Predator {
    public Bear(int x, int y, Island island) {
        super("Медведь", x, y, island);
    }

    @Override
    protected Animal createOffspring() {
        return new Bear(x, y, island);
    }
}

class Eagle extends Predator {
    public Eagle(int x, int y, Island island) {
        super("Орел", x, y, island);
    }

    @Override
    protected Animal createOffspring() {
        return new Eagle(x, y, island);
    }
}

class Horse extends Herbivore {
    public Horse(int x, int y, Island island) {
        super("Лошадь", x, y, island);
    }

    @Override
    protected Animal createOffspring() {
        return new Horse(x, y, island);
    }
}

class Deer extends Herbivore {
    public Deer(int x, int y, Island island) {
        super("Олень", x, y, island);
    }

    @Override
    protected Animal createOffspring() {
        return new Deer(x, y, island);
    }
}

class Rabbit extends Herbivore {
    public Rabbit(int x, int y, Island island) {
        super("Кролик", x, y, island);
    }

    @Override
    protected Animal createOffspring() {
        return new Rabbit(x, y, island);
    }
}

class Mouse extends Herbivore {
    public Mouse(int x, int y, Island island) {
        super("Мышь", x, y, island);
    }

    @Override
    protected Animal createOffspring() {
        return new Mouse(x, y, island);
    }
}

class Goat extends Herbivore {
    public Goat(int x, int y, Island island) {
        super("Коза", x, y, island);
    }

    @Override
    protected Animal createOffspring() {
        return new Goat(x, y, island);
    }
}

class Sheep extends Herbivore {
    public Sheep(int x, int y, Island island) {
        super("Овца", x, y, island);
    }

    @Override
    protected Animal createOffspring() {
        return new Sheep(x, y, island);
    }
}

class Boar extends Herbivore {
    public Boar(int x, int y, Island island) {
        super("Кабан", x, y, island);
    }

    @Override
    protected Animal createOffspring() {
        return new Boar(x, y, island);
    }
}

class Buffalo extends Herbivore {
    public Buffalo(int x, int y, Island island) {
        super("Буйвол", x, y, island);
    }

    @Override
    protected Animal createOffspring() {
        return new Buffalo(x, y, island);
    }
}

class Duck extends Herbivore {
    public Duck(int x, int y, Island island) {
        super("Утка", x, y, island);
    }

    @Override
    protected Animal createOffspring() {
        return new Duck(x, y, island);
    }
}

class Caterpillar extends Herbivore {
    public Caterpillar(int x, int y, Island island) {
        super("Гусеница", x, y, island);
    }

    @Override
    protected Animal createOffspring() {
        return new Caterpillar(x, y, island);
    }

    // гусеница не двигается уже в базовом
}
