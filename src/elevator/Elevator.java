package src.elevator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Elevator implements Runnable {
    private final int id;
    private final int maxFloors;
    private final double capacityKg;
    private final int travelTimeMs;
    private final int stopTimeMs;
    private final SimulationStats stats;
    private final List<Passenger> waiting = new ArrayList<>();
    private final List<Passenger> onboard = new ArrayList<>();
    private final Object monitor = new Object();
    private volatile boolean running = true;
    private int currentFloor = 1;
    private Direction direction = Direction.IDLE;
    private double currentLoadKg;
    private int trips;
    private long stops;

    public Elevator(int id, int maxFloors, double capacityKg, int travelTimeMs,
                    int stopTimeMs, SimulationStats stats) {
        this.id = id;
        this.maxFloors = maxFloors;
        this.capacityKg = capacityKg;
        this.travelTimeMs = travelTimeMs;
        this.stopTimeMs = stopTimeMs;
        this.stats = stats;
    }

    public int getId() {
        return id;
    }
    public double getCapacityKg() {
        return capacityKg;
    }
    public int getTrips() {
        synchronized (monitor) {
        return trips;
        }
    }
    public long getStops() {
        synchronized (monitor) {
            return stops;
        }
    }
    public int getOnboardCount() {
        synchronized (monitor) {
            return onboard.size();
        }
    }

    public double estimateCost(Passenger p) {
        synchronized (monitor) {
            if (p.getWeightKg() > capacityKg) {
                return Double.POSITIVE_INFINITY;
            }
            int distance = Math.abs(currentFloor - p.getFromFloor());
            int directionPenalty = 0;
            if (direction == Direction.UP && p.getFromFloor() < currentFloor) {
                directionPenalty = maxFloors;
            }
            if (direction == Direction.DOWN && p.getFromFloor() > currentFloor) {
                directionPenalty = maxFloors;
            }
            double loadPenalty = currentLoadKg / capacityKg * 4.0;
            return distance + directionPenalty + loadPenalty + waiting.size() * 1.5;
        }
    }

    public void addRequest(Passenger passenger) {
        synchronized (monitor) {
            waiting.add(passenger);
            monitor.notifyAll();
        }
    }

    public boolean isIdleAndEmpty() {
        synchronized (monitor) {
            return direction == Direction.IDLE && waiting.isEmpty() && onboard.isEmpty();
        }
    }

    @Override
    public void run() {
        while (running || hasWork()) {
            boolean moved = false;
            synchronized (monitor) {
                unloadAtCurrentFloor();
                boardAtCurrentFloor();
                int target = chooseNextStop();
                if (target == -1) {
                    direction = Direction.IDLE;
                    try {
                        monitor.wait(100);
                    } catch (InterruptedException e) {
                        if (!running) break;
                    }
                    continue;
                }
                direction = target > currentFloor ? Direction.UP : target < currentFloor ? Direction.DOWN : Direction.IDLE;
                if (target == currentFloor) {
                    try {
                        monitor.wait(100);
                    } catch (InterruptedException e) {
                        if (!running) break;
                    }
                    continue;
                }
                moved = true;
            }
            if (moved) {
                try {
                    Thread.sleep(travelTimeMs);
                } catch (InterruptedException e) {
                    if (!running) break;
                }
                synchronized (monitor) {
                    int next = currentFloor + (direction == Direction.UP ? 1 : -1);
                    currentFloor = Math.max(1, Math.min(maxFloors, next));
                    stats.event("Elevator " + id + " arrived at the floor " + currentFloor);
                }
            }
        }
        stats.event("Elevator " + id + " finished the work");
    }

    public void stop() {
        running = false;
        synchronized (monitor) { monitor.notifyAll(); }
    }

    private boolean hasWork() {
        synchronized (monitor) {
            return !waiting.isEmpty() || !onboard.isEmpty();
        }
    }

    private void unloadAtCurrentFloor() {
        boolean changed = false;
        for (int i = onboard.size() - 1; i >= 0; i--) {
            Passenger p = onboard.get(i);
            if (p.getToFloor() == currentFloor) {
                onboard.remove(i);
                currentLoadKg -= p.getWeightKg();
                p.markCompleted();
                stats.passengerCompleted(p);
                trips++;
                changed = true;
                stats.event("Elevator " + id + ": has stopped " + p + " at the floor " + currentFloor);
            }
        }
        if (changed) {
            stops++;
            try {
                monitor.wait(stopTimeMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void boardAtCurrentFloor() {
        boolean boardedAny = false;
        for (int i = 0; i < waiting.size();) {
            Passenger p = waiting.get(i);
            if (p.getFromFloor() == currentFloor && currentLoadKg + p.getWeightKg() <= capacityKg) {
                waiting.remove(i);
                onboard.add(p);
                currentLoadKg += p.getWeightKg();
                p.markBoarded(id);
                boardedAny = true;
                stats.event("Elevator " + id + ": has stopped " + p + " at the floor " + currentFloor);
            } else {
                i++;
            }
        }
        if (boardedAny) {
            stops++;
            try {
                monitor.wait(stopTimeMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private int chooseNextStop() {
        List<Integer> destinations = new ArrayList<>();
        for (Passenger p : onboard) destinations.add(p.getToFloor());
        if (currentLoadKg < capacityKg) {
            for (Passenger p : waiting) {
                if (currentLoadKg + p.getWeightKg() <= capacityKg) {
                    destinations.add(p.getFromFloor());
                }
            }
        }
        if (destinations.isEmpty()) return -1;
        return destinations.stream().min(Comparator.comparingInt(f -> Math.abs(f - currentFloor))).orElse(-1);
    }
}
