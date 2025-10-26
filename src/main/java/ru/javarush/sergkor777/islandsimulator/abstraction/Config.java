package ru.javarush.sergkor777.islandsimulator.abstraction;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.net.URL;

@Retention(RetentionPolicy.RUNTIME)
public @interface Config {
    String fileName();
}
