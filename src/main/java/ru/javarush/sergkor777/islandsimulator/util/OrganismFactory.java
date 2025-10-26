package ru.javarush.sergkor777.islandsimulator.util;

import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import ru.javarush.sergkor777.islandsimulator.abstraction.Config;
import ru.javarush.sergkor777.islandsimulator.entity.organism.Organism;
import ru.javarush.sergkor777.islandsimulator.entity.organism.animal.herbivores.*;
import ru.javarush.sergkor777.islandsimulator.entity.organism.animal.predators.*;
import ru.javarush.sergkor777.islandsimulator.entity.organism.plant.Plant;
import ru.javarush.sergkor777.islandsimulator.exceptions.AppException;
import ru.javarush.sergkor777.islandsimulator.locale.ResourceBundleCache;
import java.net.URL;
import java.util.*;

@Getter
@Setter
@NoArgsConstructor
public class OrganismFactory {
    public static final Set<Class<? extends Organism>> TYPES_ORGANISM = new HashSet<>();

    public static final Map<Class<? extends Organism>, Organism> PROTOTYPES_ORGANISM = new HashMap<>();

    static {
        TYPES_ORGANISM.add(Wolf.class);
        TYPES_ORGANISM.add(Bear.class);
        TYPES_ORGANISM.add(Boa.class);
        TYPES_ORGANISM.add(Eagle.class);
        TYPES_ORGANISM.add(Fox.class);

        TYPES_ORGANISM.add(Horse.class);
        TYPES_ORGANISM.add(Boar.class);
        TYPES_ORGANISM.add(Buffalo.class);

        TYPES_ORGANISM.add(Deer.class);
        TYPES_ORGANISM.add(Duck.class);
        TYPES_ORGANISM.add(Goat.class);
        TYPES_ORGANISM.add(Mouse.class);
        TYPES_ORGANISM.add(Rabbit.class);
        TYPES_ORGANISM.add(Sheep.class);

        TYPES_ORGANISM.add(Caterpillar.class);
        TYPES_ORGANISM.add(Plant.class);
        init();
    }


    private static void init(){
        for (Class<? extends Organism> type : TYPES_ORGANISM) {
            Organism organism = createPrototypeOrganism(type);
            PROTOTYPES_ORGANISM.put(type,organism);

        }
    }

    private static Organism createPrototypeOrganism(Class<? extends Organism> type) {
        if (!type.isAnnotationPresent(Config.class)){
            throw new IllegalArgumentException(
              String.format(ResourceBundleCache.getInstance().getString("incorrect_config_class"), type.getSimpleName()));
        }
        URL resource = getConfigFilePath(type);
        return loadObject(resource,type);
    }

    private static URL getConfigFilePath(@NotNull Class<? extends Organism > type) {
        Config config = type.getAnnotation(Config.class);
        return type.getClassLoader().getResource(config.fileName());
    }

    private static Organism loadObject(URL resource, @NotNull Class<? extends Organism > type) {
        YAMLMapper yamlMapper = new YAMLMapper();
        Organism organism;

        try{
           organism = yamlMapper.readValue(resource, type);
        } catch (Exception e) {
            String message = String.format(ResourceBundleCache.getInstance().getString("config_not_found"),
                    resource.getFile(),
                    type);
            throw new AppException(message,e);
        }
       return organism;
    }


    public static Organism clone(Class<? extends Organism> type) {
        Organism prototype = PROTOTYPES_ORGANISM.get(type);
        if (prototype == null) {
            throw new AppException(
                    String.format(ResourceBundleCache.getInstance().getString("organism_type_not_found"), type.getSimpleName()));
        }

        try {
            // Способ Через сериализацию/десериализацию (глубокая копия)
            return deepCopyViaSerialization(prototype);


        } catch (Exception e) {
            throw new AppException(
                    String.format(ResourceBundleCache.getInstance().getString("clone_organism_error"),
                            type.getSimpleName()), e);
        }
    }

    /**
     * Альтернативный метод клонирования через сериализацию
     */
    private static Organism deepCopyViaSerialization(Organism original) {
        try {
            YAMLMapper yamlMapper = new YAMLMapper();
            String serialized = yamlMapper.writeValueAsString(original);
            return yamlMapper.readValue(serialized, original.getClass());
        } catch (Exception e) {
            e.printStackTrace();
            throw new AppException(ResourceBundleCache.getInstance().getString("deep_clone_organism_error"),e);
        }
    }
}
