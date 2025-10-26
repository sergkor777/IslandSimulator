package ru.javarush.sergkor777.islandsimulator.util;

import ru.javarush.sergkor777.islandsimulator.entity.organism.Organism;
import ru.javarush.sergkor777.islandsimulator.entity.organism.animal.herbivores.*;
import ru.javarush.sergkor777.islandsimulator.entity.organism.animal.predators.*;
import ru.javarush.sergkor777.islandsimulator.entity.organism.plant.Plant;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class EatingProbabilityTable {
    private static final Map<Class<? extends Organism>, Map<Class<? extends Organism>, Integer>> probabilityTable = new HashMap<>();

    // Статическая инициализация
    static {
        initializeTable();
    }


    private static  void initializeTable() {
        // Волк
        addProbabilities(Wolf.class, Map.of(
                Horse.class, 10,
                Deer.class, 15,
                Rabbit.class, 60,
                Mouse.class, 80,
                Goat.class, 60,
                Sheep.class, 70,
                Boar.class, 15,
                Buffalo.class, 10,
                Duck.class, 40));

        // Удав
        addProbabilities(Boa.class, Map.of(
                Fox.class, 15,
                Rabbit.class, 20,
                Mouse.class, 40,
                Duck.class, 10));

        // Лиса
        addProbabilities(Fox.class, Map.of(
                Rabbit.class, 70,
                Mouse.class, 90,
                Duck.class, 60,
                Caterpillar.class, 40
        ));

// Медведь
        addProbabilities(Bear.class, Map.of(
                Boa.class, 80,
                Horse.class, 40,
                Deer.class, 80,
                Rabbit.class, 80,
                Mouse.class, 90,
                Goat.class, 70,
                Sheep.class, 70,
                Boar.class, 50,
                Buffalo.class, 20,
                Duck.class, 10
        ));

        // Орел
        addProbabilities(Eagle.class, Map.of(
                Fox.class, 10,
                Rabbit.class, 90,
                Mouse.class, 90,
                Duck.class, 80
        ));

        // Лошадь (травоядное)
        addProbabilities(Horse.class, Map.of(
                Plant.class, 100
        ));

        // Олень (травоядное)
        addProbabilities(Deer.class, Map.of(
                Plant.class, 100
        ));

        // Кролик (травоядное)
        addProbabilities(Rabbit.class, Map.of(
                Plant.class, 100
        ));

        // Мышь
        addProbabilities(Mouse.class, Map.of(
                Caterpillar.class, 90,
                Plant.class, 100
        ));

        // Коза (травоядное)
        addProbabilities(Goat.class, Map.of(
                Plant.class, 100
        ));

        // Овца (травоядное)
        addProbabilities(Sheep.class, Map.of(
                Plant.class, 100
        ));

        // Кабан
        addProbabilities(Boar.class, Map.of(
                Mouse.class, 50,
                Caterpillar.class, 90,
                Plant.class, 100
        ));

        // Буйвол (травоядное)
        addProbabilities(Buffalo.class, Map.of(
                Plant.class, 100
        ));

        // Утка
        addProbabilities(Duck.class, Map.of(
                Caterpillar.class, 90,
                Plant.class, 100
        ));

        // Гусеница (травоядное)
        addProbabilities(Caterpillar.class, Map.of(
                Plant.class, 100
        ));

    }

    private static void addProbabilities(Class<? extends Organism> predator, Map<Class<? extends Organism>, Integer> probabilities) {
        probabilityTable.put(predator, new HashMap<>(probabilities));
    }

    public static int getProbability(Class<? extends Organism> predator,
                                     Class<? extends Organism> prey) {
        int probability = probabilityTable.getOrDefault(predator, Collections.emptyMap())
                .getOrDefault(prey, 0);

      /*  System.out.println("      Таблица вероятностей: " +
                predator.getSimpleName() + " -> " + prey.getSimpleName() + " = " + probability + "%");

       */

        return probability;
    }}