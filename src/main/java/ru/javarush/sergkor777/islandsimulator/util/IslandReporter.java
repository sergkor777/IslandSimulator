package ru.javarush.sergkor777.islandsimulator.util;

import ru.javarush.sergkor777.islandsimulator.entity.organism.Organism;
import ru.javarush.sergkor777.islandsimulator.entity.organism.animal.predators.Wolf;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import static ru.javarush.sergkor777.islandsimulator.util.OrganismFactory.PROTOTYPES_ORGANISM;

public class IslandReporter {
   /* public void report(Island island) {

        for (Map.Entry<Class<? extends Organism>, Organism> entry : PROTOTYPES_ORGANISM.entrySet()) {
            Class<? extends Organism> organismClass = entry.getKey();
            Organism organism = entry.getValue();
            // Получаем рандом от максимального числа животных этого типа на клетке
            long organismCount = Arrays.stream(island.matrixIsland)
                    .parallel()
                    .filter(Objects::nonNull)
                    .flatMap(Arrays::stream)
                    .filter(Objects::nonNull)
                    .flatMap(List::stream)
                    .filter(organismClass::isInstance)
                    .count();
            System.out.println(organism.getIcon() + " X " + organismCount);
        }
    }

    */

    public void report(Island island) {
        Map<Class<? extends Organism>, Long> counts = Arrays.stream(island.matrixIsland)
                .parallel()
                .filter(Objects::nonNull)
                .flatMap(Arrays::stream)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .collect(Collectors.groupingByConcurrent(
                        Organism::getClass,
                        Collectors.counting()
                ));

        for (Map.Entry<Class<? extends Organism>, Organism> entry : PROTOTYPES_ORGANISM.entrySet()) {
            Class<? extends Organism> organismClass = entry.getKey();
            Organism organism = entry.getValue();
            long organismCount = counts.getOrDefault(organismClass, 0L);
            System.out.println(organism.getName() + " " +  organism.getIcon() + " X " + organismCount);
        }
    }
}
