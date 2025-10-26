package ru.javarush.sergkor777.islandsimulator;

import ru.javarush.sergkor777.islandsimulator.controllers.MainController;
import ru.javarush.sergkor777.islandsimulator.entity.Result;
import ru.javarush.sergkor777.islandsimulator.exceptions.AppException;
import ru.javarush.sergkor777.islandsimulator.locale.ResourceBundleCache;

import java.util.Arrays;

public class Application {
    private final MainController mainController;

    public Application() {
        mainController = new MainController();
    }

    public Result run(String[] args) {
        // sample args (Action name/source file_name/destination file_name/cryptography key)
        // encode source.txt encode.txt 7
        if (args.length > 0) {
            String action = args[0];   // encode
            //parameters
            String[] parameters = Arrays.copyOfRange(args, 1, args.length);
            return  mainController.doAction(action, parameters);
        } else {
            throw new AppException(ResourceBundleCache.getInstance().getString("no_arguments_found"));
        }
    }
}


