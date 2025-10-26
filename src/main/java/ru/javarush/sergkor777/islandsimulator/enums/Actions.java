package ru.javarush.sergkor777.islandsimulator.enums;

import ru.javarush.sergkor777.islandsimulator.actions.*;
import ru.javarush.sergkor777.islandsimulator.exceptions.AppException;
import ru.javarush.sergkor777.islandsimulator.locale.ResourceBundleCache;

public enum Actions {
    SELECT_LANGUAGE(new SelectLanguageAction()),
    RUN_ISLAND(new RunIslandAction()),
    EXIT(new ExitAction());

    private final Action action;

    Actions(Action action) {
        this.action = action;
    }

    public static Action find(String actionName) {
        try {
            Actions value = Actions.valueOf(actionName.toUpperCase());
            return value.action;
        } catch (IllegalArgumentException e) {
            throw new AppException(ResourceBundleCache.getInstance().getString("action_not_found"), e);
        }
    }

}
