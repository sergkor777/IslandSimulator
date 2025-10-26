package ru.javarush.sergkor777.islandsimulator.controllers;

import ru.javarush.sergkor777.islandsimulator.actions.Action;
import ru.javarush.sergkor777.islandsimulator.entity.Result;
import ru.javarush.sergkor777.islandsimulator.enums.Actions;

public class MainController {
    public Result doAction(String actionNane, String[] parameters) {
        // тут валидация аргумента и если он 0 то выход
        Action action = Actions.find(actionNane);
        return action.execute(parameters);
    }

}
