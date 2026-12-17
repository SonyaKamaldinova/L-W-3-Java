package src.elevator;

import java.util.Random;

public final class PassengerGenerator implements Runnable {
    private final SimulationConfig config;
    private final ElevatorController controller;
    private final SimulationStats stats;
    private final Random random = new Random();

    public PassengerGenerator(SimulationConfig config, ElevatorController controller, SimulationStats stats) {
        this.config = config;
        this.controller = controller;
        this.stats = stats;
    }

    @Override
    public void run() {
        long end = System.currentTimeMillis() + config.getDurationSeconds() * 1000L;
        while (!Thread.currentThread().isInterrupted() && System.currentTimeMillis() < end) {
            int from = random.nextInt(config.getFloors()) + 1;
            int to;
            do {
                to = random.nextInt(config.getFloors()) + 1;
            } while (to == from);
            double weight = config.getMinPassengerWeight() + random.nextDouble() * (config.getMaxPassengerWeight() - config.getMinPassengerWeight());
            Passenger passenger = new Passenger(from, to, weight);
            stats.passengerGenerated();
            controller.dispatch(passenger);
            int delay = config.getMinIntervalMs();
            if (config.getMaxIntervalMs() > config.getMinIntervalMs()) {
                delay += random.nextInt(config.getMaxIntervalMs() - config.getMinIntervalMs() + 1);
            }
            try {
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); break;
            }
        }
    }
}
