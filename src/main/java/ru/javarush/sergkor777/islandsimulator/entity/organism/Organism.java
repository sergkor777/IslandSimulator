package ru.javarush.sergkor777.islandsimulator.entity.organism;

import lombok.Data;
import ru.javarush.sergkor777.islandsimulator.entity.organism.animal.Animal;
import ru.javarush.sergkor777.islandsimulator.util.OrganismFactory;

@Data
public abstract class Organism implements Reproduceble{
    protected String name;
    protected String icon;
    protected Double maxWeight;
    protected Integer maxAmount;

    @Override
    public Organism reproduce(){
        Organism organism = OrganismFactory.clone(this.getClass());
        if (organism instanceof Animal) {
            Animal animal = (Animal) organism;
            animal.setCurrentFood(0.00);
        }
        return organism;
    }
}
