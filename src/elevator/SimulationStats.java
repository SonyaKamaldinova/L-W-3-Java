package src.elevator;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.atomic.AtomicLong;

public final class SimulationStats {
    private final AtomicInteger generated = new AtomicInteger();
    private final AtomicInteger completed = new AtomicInteger();
    private final AtomicInteger rejected = new AtomicInteger();
    private final LongAdder totalWaitMs = new LongAdder();
    private final AtomicLong maxWaitMs = new AtomicLong();
    private final CopyOnWriteArrayList<Passenger> completedPassengers = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<String> events = new CopyOnWriteArrayList<>();

    public void passengerGenerated() {
        generated.incrementAndGet();
    }
    public void passengerRejected() {
        rejected.incrementAndGet();
    }
    public void passengerCompleted(Passenger p) {
        completed.incrementAndGet();
        totalWaitMs.add(p.getWaitingMillis());
        maxWaitMs.updateAndGet(current -> Math.max(current, p.getWaitingMillis()));
        completedPassengers.add(p);
    }
    public void event(String message) {
        events.add(message);
    }
    public int getGenerated() {
        return generated.get();
    }
    public int getCompleted() {
        return completed.get();
    }
    public int getRejected() {
        return rejected.get();
    }
    public long getTotalWaitMs() {
        return totalWaitMs.sum();
    }
    public long getMaxWaitMs() {
        return maxWaitMs.get();
    }
    public List<Passenger> getCompletedPassengers() {
        return List.copyOf(completedPassengers);
    }
    public List<String> getEvents() {
        return List.copyOf(events);
    }
    public double getAverageWaitMs() {
        return completed.get() == 0 ? 0 : (double) totalWaitMs.sum() / completed.get();
    }
}
