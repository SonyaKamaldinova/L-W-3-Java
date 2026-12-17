package src.elevator;

import java.util.ArrayList;
import java.util.List;

public final class Simulation {
    private final SimulationConfig config;
    private final SimulationStats stats = new SimulationStats();
    private final List<Elevator> elevators = new ArrayList<>();
    private final List<Thread> elevatorThreads = new ArrayList<>();

    public Simulation(SimulationConfig config) {
        this.config = config;
        for (int i = 0; i < config.getElevatorCount(); i++) {
            elevators.add(new Elevator(i + 1, config.getFloors(), config.getCapacity(i), config.getTravelTimeMs(), config.getStopTimeMs(), stats));
        }
    }

    public SimulationStats getStats() {
        return stats;
    }
    public List<Elevator> getElevators() {
        return List.copyOf(elevators);
    }

    public void run() throws InterruptedException {
        for (Elevator elevator : elevators) {
            Thread thread = new Thread(elevator, "Elevator-" + elevator.getId());
            elevatorThreads.add(thread);
            thread.start();
        }

        Thread generator = new Thread(new PassengerGenerator(config, new ElevatorController(elevators, stats), stats), "Passenger-Generator");
        generator.start();
        generator.join();

        long deadline = System.currentTimeMillis() + 60_000;
        while (System.currentTimeMillis() < deadline && elevators.stream().anyMatch(e -> !e.isIdleAndEmpty())) {
            Thread.sleep(100);
        }

        for (Elevator elevator : elevators) elevator.stop();
        for (Thread thread : elevatorThreads) {
            thread.interrupt();
            thread.join(2_000);
        }
    }
}
