package ru.javarush.sergkor777.islandsimulator.util;

import lombok.Data;
import ru.javarush.sergkor777.islandsimulator.entity.organism.Organism;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Data
public class Island {
    private Integer width;
    private Integer length;
    private Integer max_predators_count_in_one_cell;
    private Integer condition_value;

    //public List<List<CopyOnWriteArrayList<String>>> matrixIsland = new ArrayList<>();
    public CopyOnWriteArrayList<Organism>[][] matrixIsland ;

    public Island(Integer width, Integer length, Integer max_predators_count_in_one_cell, Integer condition_value) {
        this.width = width;
        this.length = length;
        this.max_predators_count_in_one_cell = max_predators_count_in_one_cell;
        this.condition_value = condition_value;
        matrixIsland = new CopyOnWriteArrayList[width][length];
    }
}
