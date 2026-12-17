package src.elevator;

import java.util.Comparator;
import java.util.List;

public final class ElevatorController {
    private final List<Elevator> elevators;
    private final SimulationStats stats;

    public ElevatorController(List<Elevator> elevators, SimulationStats stats) {
        this.elevators = List.copyOf(elevators);
        this.stats = stats;
    }

    public boolean dispatch(Passenger passenger) {
        Elevator selected = elevators.stream()
                .filter(e -> passenger.getWeightKg() <= e.getCapacityKg())
                .min(Comparator.comparingDouble(e -> e.estimateCost(passenger)))
                .orElse(null);
        if (selected == null) {
            stats.passengerRejected();
            stats.event("Application rejected " + passenger + ": there is no elevator with a suitable load capacity");
            return false;
        }
        selected.addRequest(passenger);
        stats.event("Application " + passenger.getId() + " assigned to the elevator " + selected.getId());
        return true;
    }
}
