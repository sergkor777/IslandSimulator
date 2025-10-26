package ru.javarush.sergkor777.islandsimulator.entity.organism;

public interface Reproduceble {

    public default Organism reproduce(){return null;}
}
