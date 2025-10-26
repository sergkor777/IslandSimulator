package ru.javarush.sergkor777.islandsimulator.util;

import ru.javarush.sergkor777.islandsimulator.entity.organism.Organism;
import ru.javarush.sergkor777.islandsimulator.entity.organism.animal.Animal;
import ru.javarush.sergkor777.islandsimulator.locale.ResourceBundleCache;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class LifeCycleManager {
    private final Island island;
    private final ExecutorService executorService;
    private final Random random = new Random();
    private final int countThread  = 4;  // Количество потоков пула


    // ThreadPool из 4 потоков
    public LifeCycleManager(Island island) {
        this.island = island;
        this.executorService = Executors.newFixedThreadPool(countThread);
    }

    public void executeLifeCycle() {
        // 1. Фаза питания
        executeEatingPhase();

        // 2. Фаза размножения
        executeReproductionPhase();

        // 3. Фаза перемещения
        executeMovementPhase();
    }

    //  1. Фаза питания
    private void executeEatingPhase() {
        List<Future<?>> futures = new ArrayList<>();
        int emptyCells = 0;

        for (int x = 0; x < island.matrixIsland.length; x++) {
            for (int y = 0; y < island.matrixIsland[x].length; y++) {
                CopyOnWriteArrayList<Organism> cell = island.matrixIsland[x][y];
                if (cell != null && !cell.isEmpty()) {
                    EatingTask eatingTask = new EatingTask(x, y, cell);
                    Future<?> future = executorService.submit(eatingTask);
                    futures.add(future);
                } else {
                    emptyCells++;
                }
            }
        }

        System.out.println(String.format(ResourceBundleCache.getInstance().getString("cells_report"),emptyCells, futures.size()));
        waitForCompletion(futures);
    }
    // 2. Фаза размножения
    private void executeReproductionPhase() {
        List<Future<?>> futures = new ArrayList<>();

        for (int x = 0; x < island.matrixIsland.length; x++) {
            for (int y = 0; y < island.matrixIsland[x].length; y++) {
                CopyOnWriteArrayList<Organism> cell = island.matrixIsland[x][y];
                if (cell != null && !cell.isEmpty()) {
                    // Создаем Runnable задачу для размножения в клетке
                    ReproductionTask reproductionTask = new ReproductionTask(x, y, cell);
                    Future<?> future = executorService.submit(reproductionTask);
                    futures.add(future);
                }
            }
        }

        waitForCompletion(futures);
    }

    // 3. Фаза перемещения
    private void executeMovementPhase() {
        List<Future<?>> futures = new ArrayList<>();

        for (int x = 0; x < island.matrixIsland.length; x++) {
            for (int y = 0; y < island.matrixIsland[x].length; y++) {
                CopyOnWriteArrayList<Organism> cell = island.matrixIsland[x][y];
                if (cell != null && !cell.isEmpty()) {
                    // Создаем Runnable задачи для каждого животного в клетке
                    for (Organism organism : cell) {
                        if (organism instanceof Animal) {
                            Animal animal = (Animal) organism;
                            if (animal.getMaxSpeed() > 0) {
                                MovementTask movementTask = new MovementTask(animal, x, y);
                                Future<?> future = executorService.submit(movementTask);
                                futures.add(future);
                            }
                        }
                    }
                }
            }
        }

        waitForCompletion(futures);
    }

    // Runnable задача для питания
    private class EatingTask implements Runnable {
        private final int x;
        private final int y;
        private final CopyOnWriteArrayList<Organism> cell;

        public EatingTask(int x, int y, CopyOnWriteArrayList<Organism> cell) {
            this.x = x;
            this.y = y;
            this.cell = cell;
        }

        @Override
        public void run() {
            processEatingInCell(x, y, cell);
        }
    }

    // Runnable задача для размножения
    private class ReproductionTask implements Runnable {
        private final int x;
        private final int y;
        private final CopyOnWriteArrayList<Organism> cell;

        public ReproductionTask(int x, int y, CopyOnWriteArrayList<Organism> cell) {
            this.x = x;
            this.y = y;
            this.cell = cell;
        }

        @Override
        public void run() {
            processReproductionInCell(x, y, cell);
        }
    }

    // Runnable задача для перемещения
    private class MovementTask implements Runnable {
        private final Animal animal;
        private final int currentX;
        private final int currentY;

        public MovementTask(Animal animal, int currentX, int currentY) {
            this.animal = animal;
            this.currentX = currentX;
            this.currentY = currentY;
        }

        @Override
        public void run() {
            moveAnimal(animal, currentX, currentY);
        }
    }

    private void processEatingInCell(int x, int y, CopyOnWriteArrayList<Organism> cell) {
        List<Organism> organisms = new ArrayList<>(cell);
        int eatingAttempts = 0;
        int successfulEats = 0;

        // Собираем всех голодных животных (и хищников, и травоядных)
        List<Animal> hungryAnimals = organisms.stream()
                .filter(o -> o instanceof Animal)
                .map(o -> (Animal) o)
                .filter(Animal::isHungry)
                .collect(Collectors.toList());

        // Собираем всю потенциальную добычу
        List<Organism> preyList = new ArrayList<>(organisms);

        for (Animal animal : hungryAnimals) {
            // Животное ест пока не насытится или пока не кончится подходящая добыча
            while (animal.isHungry() && !Thread.currentThread().isInterrupted()) {
                boolean ateThisRound = false;

                // Ищем подходящую добычу для этого животного
                for (Organism prey : preyList) {
                    // Пропускаем себя и уже съеденную добычу
                    if (animal == prey || !cell.contains(prey)) {
                        continue;
                    }

                    // Проверяем вероятность поедания
                    if (animal.eat(prey)) {
                        eatingAttempts++;

                        // Безопасное получение веса добычи
                        double foodValue = 0.0;
                        if (prey.getMaxWeight() != null) {
                            foodValue = prey.getMaxWeight();
                        } else {
                            foodValue = 1.0; // значение по умолчанию
                        }

                        double currentSatiety = animal.getCurrentFood();
                        double maxSatiety = animal.getMaxFood();

                        // Вычисляем сколько можно съесть до максимума
                        double canEat = maxSatiety - currentSatiety;
                        double actualFood = Math.min(foodValue, canEat);

                        // Увеличиваем сытость (но не больше максимума)
                        animal.setCurrentFood(currentSatiety + actualFood);

                        handleSuccessfulEating(animal, prey, cell);
                        successfulEats++;
                        ateThisRound = true;

                        // Если достигли максимума сытости - выходим из цикла
                        if (animal.getCurrentFood() >= animal.getMaxFood()) {
                            animal.setCurrentFood(animal.getMaxFood());
                            break;
                        }

                        // Прерываем внутренний цикл после успешного поедания
                        break;
                    }
                }

                // Если в этом раунде не удалось ничего съесть - выходим из цикла
                if (!ateThisRound) {
                    break;
                }
            }
        }
    }

    private void handleSuccessfulEating(Animal predator, Organism prey, CopyOnWriteArrayList<Organism> cell) {
        synchronized (cell) {
            // Увеличиваем сытость хищника
            double foodValue = calculateFoodValue(prey);
            predator.setCurrentFood(Math.min(predator.getMaxFood(), predator.getCurrentFood() + foodValue));

            // Удаляем жертву из клетки
            cell.remove(prey);
/*
            System.out.println(Thread.currentThread().getName() + " - " +
                    predator.getClass().getSimpleName() +
                    " съел " + prey.getClass().getSimpleName() +
                    " (+" + foodValue + " еды)");

 */
        }
    }

    private double calculateFoodValue(Organism prey) {
        if (prey instanceof Animal) {
            return ((Animal) prey).getMaxWeight() * 0.1;
        }
        return prey.getMaxWeight() != null ? prey.getMaxWeight() : 0.0;
    }

    private void processReproductionInCell(int x, int y, CopyOnWriteArrayList<Organism> cell) {
        Map<Class<? extends Organism>, List<Organism>> organismsByType = groupOrganismsByType(cell);

        for (List<Organism> organismsOfType : organismsByType.values()) {
            if (organismsOfType.size() >= 2) {
                Organism firstOrganism = organismsOfType.get(0);
                int getMaxAmount = firstOrganism.getMaxAmount() != null?firstOrganism.getMaxAmount(): 0;
                if (organismsOfType.size() < (getMaxAmount)) {
                    // 50% шанс на размножение
                    if (random.nextBoolean()) {
                        Organism parent = organismsOfType.get(random.nextInt(organismsOfType.size()));
                        Organism child = parent.reproduce();

                        synchronized (cell) {
                            cell.add(child);
                           /* System.out.println(Thread.currentThread().getName() + " - " +
                                    "Родился новый " + child.getClass().getSimpleName() +
                                    " в клетке [" + x + "," + y + "]");

                            */
                        }
                    }
                }
            }
        }
    }

    private Map<Class<? extends Organism>, List<Organism>> groupOrganismsByType(CopyOnWriteArrayList<Organism> cell) {
        Map<Class<? extends Organism>, List<Organism>> result = new HashMap<>();
        for (Organism organism : cell) {
            result.computeIfAbsent(organism.getClass(), k -> new ArrayList<>()).add(organism);
        }
        return result;
    }

    private void moveAnimal(Animal animal, int currentX, int currentY) {
        int moveSpeed = animal.getMaxSpeed();
        List<int[]> possibleMoves = generatePossibleMoves(currentX, currentY, moveSpeed);

        if (!possibleMoves.isEmpty()) {
            int[] newPosition = possibleMoves.get(random.nextInt(possibleMoves.size()));
            int newX = newPosition[0];
            int newY = newPosition[1];

            // Упрощенная синхронизация - блокируем по порядку
            Object firstLock = island.matrixIsland[Math.min(currentX, newX)][Math.min(currentY, newY)];
            Object secondLock = island.matrixIsland[Math.max(currentX, newX)][Math.max(currentY, newY)];

            synchronized (firstLock) {
                synchronized (secondLock) {
                    if (canMoveToCell(animal, newX, newY)) {
                        island.matrixIsland[currentX][currentY].remove(animal);
                        if (island.matrixIsland[newX][newY] == null) {
                            island.matrixIsland[newX][newY] = new CopyOnWriteArrayList<>();
                        }
                        island.matrixIsland[newX][newY].add(animal);
                     //   System.out.println(animal.getClass().getSimpleName() + " переместился");
                    }
                }
            }
        }
    }


    private List<int[]> generatePossibleMoves(int currentX, int currentY, int moveSpeed) {
        List<int[]> possibleMoves = new ArrayList<>();

        for (int dx = -moveSpeed; dx <= moveSpeed; dx++) {
            for (int dy = -moveSpeed; dy <= moveSpeed; dy++) {
                if ((dx != 0 || dy != 0) && Math.abs(dx) + Math.abs(dy) <= moveSpeed) {
                    int newX = currentX + dx;
                    int newY = currentY + dy;

                    if (newX >= 0 && newX < island.matrixIsland.length &&
                            newY >= 0 && newY < island.matrixIsland[0].length) {
                        possibleMoves.add(new int[]{newX, newY});
                    }
                }
            }
        }

        return possibleMoves;
    }

    private boolean canMoveToCell(Animal animal, int x, int y) {
        CopyOnWriteArrayList<Organism> cell = island.matrixIsland[x][y];
        if (cell == null) return true;

        long sameTypeCount = cell.stream()
                .filter(o -> o.getClass().equals(animal.getClass()))
                .count();

        return sameTypeCount < animal.getMaxAmount();
    }

    private void waitForCompletion(List<Future<?>> futures) {
        for (Future<?> future : futures) {
            try {
                future.get(30, TimeUnit.SECONDS);
            } catch (TimeoutException e) {
                System.err.println("ТАЙМАУТ: задача выполняется слишком долго");
                future.cancel(true);
            } catch (Exception e) {
                System.err.println("ОШИБКА в задаче: " + e.getMessage());
                e.printStackTrace();
            }
        }
        futures.clear();
    }
    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
