package src.elevator;

import java.util.Arrays;

public final class SimulationConfig {
    private final int floors;
    private final double[] capacities;
    private final int minIntervalMs;
    private final int maxIntervalMs;
    private final int durationSeconds;
    private final int travelTimeMs;
    private final int stopTimeMs;
    private final double minPassengerWeight;
    private final double maxPassengerWeight;

    public SimulationConfig(int floors, double[] capacities, int minIntervalMs, int maxIntervalMs, int durationSeconds, int travelTimeMs, int stopTimeMs, double minPassengerWeight, double maxPassengerWeight) {
        if (floors < 2) {
            throw new IllegalArgumentException("There must be at least 2 floors");
        }
        if (capacities == null || capacities.length == 0) {
            throw new IllegalArgumentException("At least one elevator is needed");
        }
        if (Arrays.stream(capacities).anyMatch(c -> c <= 0)) {
            throw new IllegalArgumentException("Load capacity must be positive");
        }
        if (minIntervalMs < 0 || maxIntervalMs < minIntervalMs) {
            throw new IllegalArgumentException("Invalid call interval");
        }
        if (durationSeconds < 1 || travelTimeMs < 1 || stopTimeMs < 0) {
            throw new IllegalArgumentException("Incorrect time");
        }
        if (minPassengerWeight <= 0 || maxPassengerWeight < minPassengerWeight) {
            throw new IllegalArgumentException("Invalid mass range");
        }
        if (Arrays.stream(capacities).noneMatch(c -> c >= minPassengerWeight)) {
            throw new IllegalArgumentException("Not a single elevator can transport even the lightest passenger");
        }
        this.floors = floors;
        this.capacities = capacities.clone();
        this.minIntervalMs = minIntervalMs;
        this.maxIntervalMs = maxIntervalMs;
        this.durationSeconds = durationSeconds;
        this.travelTimeMs = travelTimeMs;
        this.stopTimeMs = stopTimeMs;
        this.minPassengerWeight = minPassengerWeight;
        this.maxPassengerWeight = maxPassengerWeight;
    }

    public int getFloors() {
        return floors;
    }
    public int getElevatorCount() {
        return capacities.length;
    }
    public double getCapacity(int index) {
        return capacities[index];
    }
    public double[] getCapacities() {
        return capacities.clone();
    }
    public int getMinIntervalMs() {
        return minIntervalMs;
    }
    public int getMaxIntervalMs() {
        return maxIntervalMs;
    }
    public int getDurationSeconds() {
        return durationSeconds;
    }
    public int getTravelTimeMs() {
        return travelTimeMs;
    }
    public int getStopTimeMs() {
        return stopTimeMs;
    }
    public double getMinPassengerWeight() {
        return minPassengerWeight;
    }
    public double getMaxPassengerWeight() {
        return maxPassengerWeight;
    }
}
