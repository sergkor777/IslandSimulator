package ru.javarush.sergkor777.islandsimulator.actions;

import ru.javarush.sergkor777.islandsimulator.entity.Result;
import ru.javarush.sergkor777.islandsimulator.enums.ResultCode;
import ru.javarush.sergkor777.islandsimulator.exceptions.AppException;
import ru.javarush.sergkor777.islandsimulator.locale.LocaleManager;
import ru.javarush.sergkor777.islandsimulator.locale.ResourceBundleCache;

import java.util.Locale;

public class SelectLanguageAction implements Action {

    @Override
    public Result execute(String[] parameters) {
        try {
            Locale locale = switch (parameters[0].toUpperCase()) {
                case "EN" -> LocaleManager.getLocaleEn();
                case "RU" -> LocaleManager.getLocaleRu();
                default -> throw new AppException(parameters[0] + " - " +
                        ResourceBundleCache.getInstance().getString("unsupported_language"));
            };
            LocaleManager.getInstance().setLocale(locale);
            return new Result(ResourceBundleCache.getInstance().getString("default_language") +
                    " - " + locale.toString().toUpperCase(), ResultCode.UPDATE_MENU);
        } catch (RuntimeException e) {
            return new Result(ResourceBundleCache.getInstance().getString("unsupported_language") +
                    " - " + parameters[0], ResultCode.UPDATE_MENU);
        }
    }

}

