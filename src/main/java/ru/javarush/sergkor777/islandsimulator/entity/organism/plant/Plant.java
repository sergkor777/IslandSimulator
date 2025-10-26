package ru.javarush.sergkor777.islandsimulator.entity.organism.plant;

import ru.javarush.sergkor777.islandsimulator.abstraction.Config;
import ru.javarush.sergkor777.islandsimulator.entity.organism.Organism;

@Config(fileName = "config/plants/plant.yaml")
public class Plant extends Organism {
    @Override
    public Organism reproduce() {
        return new Plant();
    }
}
