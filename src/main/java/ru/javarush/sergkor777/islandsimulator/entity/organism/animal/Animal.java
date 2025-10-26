package ru.javarush.sergkor777.islandsimulator.entity.organism.animal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import ru.javarush.sergkor777.islandsimulator.entity.organism.Eateble;
import ru.javarush.sergkor777.islandsimulator.entity.organism.Movable;
import ru.javarush.sergkor777.islandsimulator.entity.organism.Organism;
import ru.javarush.sergkor777.islandsimulator.util.EatingProbabilityTable;

import java.util.Random;

@Data
public class Animal extends Organism implements  Eateble, Movable {
    protected Integer maxSpeed;
    protected Double maxFood;
    protected Double currentFood = 0.00D ;

    @Override
    public boolean eat(Organism organism) {
  //      System.out.println("    МЕТОД EAT: " + this.getClass().getSimpleName() + " -> " + organism.getClass().getSimpleName());

        // Быстрая проверка - не пытаться есть себя
        if (this == organism) {
            return false;
        }

        // Проверка на каннибализм
        if (this.getClass().equals(organism.getClass())) {
   //         System.out.println("      ❌ Не может съесть свой вид");
            return false;
        }

        // Проверяем вероятность через таблицу
        int probability = EatingProbabilityTable.getProbability(this.getClass(), organism.getClass());

        if (probability == 0) {
       //     System.out.println("      ❌ Вероятность 0% - не может есть этот вид");
            return false;
        }

        Random random = new Random();
        int roll = random.nextInt(100);
        boolean success = roll < probability;

   //     System.out.println("      Бросок: " + roll + " < " + probability + " = " + success);

        if (success) {
    //        System.out.println("      ✅ " + this.getClass().getSimpleName() + " СЪЕЛ " + organism.getClass().getSimpleName());
        }

        return success;
    }

    @Override
    public  void move() {
        // Реализация в LifeCycleManager
    }

    // Проверка, голодно ли животное
    @JsonIgnore
// Проверка, голодно ли животное
    public boolean isHungry() {
        boolean hungry = currentFood < maxFood * 0.8;
     //   System.out.println("    Проверка голода: " + this.getClass().getSimpleName() +
       //         " (сытость: " + currentFood + "/" + maxFood + ") = " + hungry);
        return hungry;
    }
    // Уменьшение сытости со временем

        // Уменьшение сытости со временем и проверка на смерть
        public boolean decreaseFood() {
            this.currentFood = Math.max(0, this.currentFood - this.maxFood * 0.1);

            // Возвращаем true если животное умерло от голода
            if (this.currentFood == 0) {
            //    System.out.println(Thread.currentThread().getName() + " - " +
              //          this.getClass().getSimpleName() + " умер от голода!");
                return true; // животное умерло
            }
            return false; // животное выжило
        }
    }

