package ru.javarush.sergkor777.islandsimulator.util;

import ru.javarush.sergkor777.islandsimulator.entity.organism.Organism;
import ru.javarush.sergkor777.islandsimulator.entity.organism.animal.Animal;
import ru.javarush.sergkor777.islandsimulator.entity.organism.animal.herbivores.Herbivore;
import ru.javarush.sergkor777.islandsimulator.entity.organism.animal.predators.Predator;
import ru.javarush.sergkor777.islandsimulator.entity.organism.plant.Plant;
import ru.javarush.sergkor777.islandsimulator.locale.ResourceBundleCache;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import static ru.javarush.sergkor777.islandsimulator.util.OrganismFactory.TYPES_ORGANISM;

public class IslandSimulation {
    private Island island;
    private LifeCycleManager lifeCycleManager;
    private int MAX_DAY_SIMYLATION = 30;  //Задал максимальное количество дней(тактов) симуляции, если условие остановки не выполнится)

    private final OrganismFactory organismFactory = new OrganismFactory();

    public void build(String width, String length, String predators_count, String stop_condition) {
        island = new Island(Integer.parseInt(width), Integer.parseInt(length), Integer.parseInt(predators_count), Integer.parseInt(stop_condition));
        System.out.println(String.format("============%s=============", ResourceBundleCache.getInstance().getString("island_init")));

        init(island);
        IslandReporter islandReporter = new IslandReporter();
        islandReporter.report(island);

        lifeCycleManager = new LifeCycleManager(island);

        int day = 0;
        int stopCondition = Integer.parseInt(stop_condition);

// Дополнительно ограничил 30 днями симуляцию
        while (true || day <= MAX_DAY_SIMYLATION) {
            System.out.println(String.format(ResourceBundleCache.getInstance().getString("island_begin_day"),++day));

            // Выполняем полный жизненный цикл
            lifeCycleManager.executeLifeCycle();

            // Уменьшаем сытость всех животных
            decreaseFoodForAllAnimals();

            // Статистика
            islandReporter.report(island);

            // Проверяем условие остановки
            if (checkStopCondition(stopCondition)) {
                System.out.println(ResourceBundleCache.getInstance().getString("check_stop_condition"));
                break;
            }
            else if (day == MAX_DAY_SIMYLATION) {
                System.out.println(ResourceBundleCache.getInstance().getString("check_max_day") + " - " + MAX_DAY_SIMYLATION);
                break;
            }

            try {
                Thread.sleep(1000); // Пауза 1 секунда между днями
            } catch (InterruptedException e) {
                break;
            }
        }

        lifeCycleManager.shutdown();
        System.out.println(ResourceBundleCache.getInstance().getString("island_end") + " " + day);
    }

    // Метод проверки условий остановки
    private boolean checkStopCondition(int stopCondition) {
        switch (stopCondition) {
            case 1: // На острове остались только хищники
                return onlyPredatorsLeft();
            case 2: // Съели все растения
                return allPlantsEaten();
            case 3: // Все животные погибли
                return allAnimalsDead();
            default:
                return false;
        }
    }

    // Проверка: остались только хищники
    private boolean onlyPredatorsLeft() {
        boolean hasHerbivores = false;
        boolean hasPredators = false;

        for (int i = 0; i < island.matrixIsland.length; i++) {
            for (int j = 0; j < island.matrixIsland[i].length; j++) {
                for (Organism organism : island.matrixIsland[i][j]) {
                    if (organism instanceof Herbivore) {
                        hasHerbivores = true;
                    } else if (organism instanceof Predator) {
                        hasPredators = true;
                    }
                }
            }
        }
        return hasPredators && !hasHerbivores;
    }

    // Проверка: съели все растения
    private boolean allPlantsEaten() {
        for (int i = 0; i < island.matrixIsland.length; i++) {
            for (int j = 0; j < island.matrixIsland[i].length; j++) {
                for (Organism organism : island.matrixIsland[i][j]) {
                    if (organism instanceof Plant) {
                        return false; // Нашли хотя бы одно растение
                    }
                }
            }
        }
        return true; // Растений не найдено
    }

    // Проверка: все животные погибли
    private boolean allAnimalsDead() {
        for (int i = 0; i < island.matrixIsland.length; i++) {
            for (int j = 0; j < island.matrixIsland[i].length; j++) {
                for (Organism organism : island.matrixIsland[i][j]) {
                    if (organism instanceof Animal) {
                        return false; // Нашли хотя бы одно животное
                    }
                }
            }
        }
        return true; // Животных не найдено
    }

    private void decreaseFoodForAllAnimals() {
        for (int x = 0; x < island.matrixIsland.length; x++) {
            for (int y = 0; y < island.matrixIsland[x].length; y++) {
                CopyOnWriteArrayList<Organism> cell = island.matrixIsland[x][y];
                if (cell != null) {
                    // Создаем список для удаления (безопасно для CopyOnWriteArrayList)
                    List<Organism> toRemove = new ArrayList<>();

                    for (Organism organism : cell) {
                        if (organism instanceof Animal) {
                            Animal animal = (Animal) organism;
                            boolean died = animal.decreaseFood();
                            if (died) {
                                toRemove.add(organism);
                            }
                        }
                    }

                    // Удаляем всех умерших животных
                    cell.removeAll(toRemove);

                    // Логируем если были удаления
                    if (!toRemove.isEmpty()) {
                        //System.out.println("В клетке [" + x + "," + y + "] удалено " +    toRemove.size() + " умерших животных");
                    }
                }
            }
        }
    }

    private void printStatistics(int day) {
        // Простая статистика по популяциям
        Map<Class<?>, Integer> population = new HashMap<>();

        for (int x = 0; x < island.matrixIsland.length; x++) {
            for (int y = 0; y < island.matrixIsland[x].length; y++) {
                if (island.matrixIsland[x][y] != null) {
                    for (Organism organism : island.matrixIsland[x][y]) {
                        population.merge(organism.getClass(), 1, Integer::sum);
                    }
                }
            }
        }

        System.out.println("Статистика дня " + day + ":");
        population.forEach((type, count) ->
                System.out.println("  " + type.getSimpleName() + ": " + count));
    }

    /*
        private void init(Island island){
            for (int i = 0; i < island.matrixIsland.length; i++) {
                for (int i1 = 0; i1 < island.matrixIsland[i].length; i1++) {
                    island.matrixIsland[i][i1] = new CopyOnWriteArrayList<>();
                    // Проход по всем записям (класс + организм)
                    for (Map.Entry<Class<? extends Organism>, Organism> entry : PROTOTYPES_ORGANISM.entrySet()) {
                        Class<? extends Organism> organismClass = entry.getKey();
                        Organism organism = entry.getValue();
                        // Получаем рандом от максимального числа животных этого типа на клетке
                        int count = ThreadLocalRandom.current().nextInt(organism.getMaxAmount());
                        for (int i2 = 0; i2 < count; i2++) {
                            //клонируем животных и добавляем в клетку
                            island.matrixIsland[i][i1].add(organismFactory.clone(organismClass));
                        }

                    }

                }
            }

        }

     */
    private void init(Island island) {
        // Кэш прототипов для быстрого клонирования
        Map<Class<? extends Organism>, Organism> prototypeCache = new HashMap<>();

        // Получаем список всех типов животных из TYPES_ORGANISM (исключая Plant)
        List<Class<? extends Organism>> allAnimalTypes = TYPES_ORGANISM.stream()
                .filter(type -> !Plant.class.equals(type)) // исключаем растения
                .filter(type -> Animal.class.isAssignableFrom(type)) // оставляем только животных
                .collect(Collectors.toList());

        // Создаем временные объекты для проверки типа
        List<Class<? extends Organism>> predatorTypes = new ArrayList<>();
        List<Class<? extends Organism>> herbivoreTypes = new ArrayList<>();

        for (Class<? extends Organism> animalType : allAnimalTypes) {
            Organism prototype = OrganismFactory.clone(animalType);
            if (prototype instanceof Predator) {
                predatorTypes.add(animalType);
            } else if (prototype instanceof Herbivore) {
                herbivoreTypes.add(animalType);
            }
            // Сохраняем в кэш для дальнейшего использования
            prototypeCache.put(animalType, prototype);
        }

        // Остальной код без изменений...
        for (int i = 0; i < island.matrixIsland.length; i++) {
            for (int j = 0; j < island.matrixIsland[i].length; j++) {
                island.matrixIsland[i][j] = new CopyOnWriteArrayList<>();

                // 1. В КАЖДУЮ клетку добавляем РАСТЕНИЯ (обязательно!)
                Organism plantPrototype = prototypeCache.computeIfAbsent(Plant.class,
                        type -> OrganismFactory.clone(type));
                int plantCount = ThreadLocalRandom.current().nextInt(5) + 3; // 3-7 растений
                for (int n = 0; n < plantCount; n++) {
                    island.matrixIsland[i][j].add(OrganismFactory.clone(Plant.class));
                }

                // 2. Добавляем хищников (не более predators_count каждого типа)
                for (Class<? extends Organism> predatorType : predatorTypes) {
                    Organism predatorPrototype = prototypeCache.get(predatorType);

                    // Ограничиваем максимальное количество хищников
                    int maxPossible = Math.min(predatorPrototype.getMaxAmount(), island.getMax_predators_count_in_one_cell());
                    int predatorCount = ThreadLocalRandom.current().nextInt(maxPossible) + 1;

                    for (int n = 0; n < predatorCount; n++) {
                        island.matrixIsland[i][j].add(OrganismFactory.clone(predatorType));
                    }
                }

                // 3. Добавляем травоядных (случайные типы)
                int herbivoreTypesInCell = ThreadLocalRandom.current().nextInt(herbivoreTypes.size()) + 1;
                Collections.shuffle(herbivoreTypes);

                for (int k = 0; k < herbivoreTypesInCell; k++) {
                    Class<? extends Organism> herbivoreType = herbivoreTypes.get(k);
                    Organism herbivorePrototype = prototypeCache.get(herbivoreType);

                    int maxHerbivores = herbivorePrototype.getMaxAmount();
                    int herbivoreCount = ThreadLocalRandom.current().nextInt(Math.min(3, maxHerbivores)) + 1;

                    for (int n = 0; n < herbivoreCount; n++) {
                        island.matrixIsland[i][j].add(OrganismFactory.clone(herbivoreType));
                    }
                }
            }
        }
    }
}