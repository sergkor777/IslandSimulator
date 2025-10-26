package ru.javarush.sergkor777.islandsimulator.actions;

import ru.javarush.sergkor777.islandsimulator.entity.Result;
import ru.javarush.sergkor777.islandsimulator.enums.ResultCode;
import ru.javarush.sergkor777.islandsimulator.util.IslandSimulation;

public class RunIslandAction implements Action{
    @Override
    public Result execute(String[] parameters) {
        IslandSimulation islandSimulation = new IslandSimulation();
        islandSimulation.build(parameters[0],parameters[1],parameters[2],parameters[3]);

         return new Result("", ResultCode.UPDATE_MENU);
    }
}
