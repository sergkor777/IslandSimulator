package ru.javarush.sergkor777.islandsimulator.actions;

import ru.javarush.sergkor777.islandsimulator.entity.Result;

public interface Action {
    Result execute(String[] parameters);
}
