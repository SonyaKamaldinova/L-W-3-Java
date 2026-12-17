package src.elevator;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

public final class Passenger {
    private static final AtomicLong IDS = new AtomicLong(1);
    private final long id;
    private final int fromFloor;
    private final int toFloor;
    private final double weightKg;
    private final Instant requestedAt;
    private volatile Instant boardedAt;
    private volatile Instant completedAt;
    private volatile int elevatorId = -1;

    public Passenger(int fromFloor, int toFloor, double weightKg) {
        if (fromFloor < 1 || toFloor < 1 || fromFloor == toFloor || weightKg <= 0) {
            throw new IllegalArgumentException("Invalid passenger parameters");
        }
        this.id = IDS.getAndIncrement();
        this.fromFloor = fromFloor;
        this.toFloor = toFloor;
        this.weightKg = weightKg;
        this.requestedAt = Instant.now();
    }

    public long getId() {
        return id;
    }
    public int getFromFloor() {
        return fromFloor;
    }
    public int getToFloor() {
        return toFloor;
    }
    public double getWeightKg() {
        return weightKg;
    }
    public Instant getRequestedAt() {
        return requestedAt;
    }
    public Instant getBoardedAt() {
        return boardedAt;
    }
    public Instant getCompletedAt() {
        return completedAt;
    }
    public int getElevatorId() {
        return elevatorId;
    }

    public synchronized void markBoarded(int elevatorId) {
        if (boardedAt == null) {
            this.elevatorId = elevatorId;
            this.boardedAt = Instant.now();
        }
    }

    public synchronized void markCompleted() {
        if (completedAt == null) completedAt = Instant.now();
    }

    public long getWaitingMillis() {
        Instant end = boardedAt == null ? Instant.now() : boardedAt;
        return Duration.between(requestedAt, end).toMillis();
    }

    public long getJourneyMillis() {
        return completedAt == null || boardedAt == null ? 0 : Duration.between(boardedAt, completedAt).toMillis();
    }

    @Override
    public String toString() {
        return "Passenger " + id + " (" + fromFloor + " → " + toFloor
                + ", " + String.format("%.1f", weightKg) + " kg)";
    }
}
