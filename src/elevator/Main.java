package src.elevator;

import java.nio.file.Path;
import java.util.Scanner;

public final class Main {
    private Main() {}
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("=== Elevator simulation ===");
            int floors = readInt(scanner, "Number of floors (at least 2): ", 2, 200);
            int count = readInt(scanner, "Number of elevators (at least 1): ", 1, 20);
            double[] capacities = new double[count];
            for (int i = 0; i < count; i++) {
                capacities[i] = readDouble(scanner, "Elevator load capacity " + (i + 1) + " (kg): ", 1, 10000);
            }
            int minInterval = readInt(scanner, "Minimum interval between calls (ms): ", 0, 60000);
            int maxInterval = readInt(scanner, "Maximum interval between calls (ms): ", minInterval, 60000);
            int duration = readInt(scanner, "Passenger generation duration (s): ", 1, 3600);
            int travel = readInt(scanner, "Time to travel one floor (ms): ", 1, 10000);
            int stop = readInt(scanner, "Dwell time at a floor (ms): ", 0, 10000);
            double minWeight = readDouble(scanner, "Minimum passenger weight (kg): ", 1, 500);
            double maxWeight = readDouble(scanner, "Maximum passenger weight (kg): ", minWeight, 500);

            SimulationConfig config = new SimulationConfig(floors, capacities, minInterval,
                    maxInterval, duration, travel, stop, minWeight, maxWeight);
            Simulation simulation = new Simulation(config);

            System.out.println("\nSimulation started. Events will be displayed once it is complete.");
            long started = System.currentTimeMillis();
            simulation.run();
            long elapsed = System.currentTimeMillis() - started;

            SimulationStats stats = simulation.getStats();
            System.out.println("\n=== Results ===");
            System.out.println("Lead time: " + elapsed + " ms");
            System.out.println("Leads generated: " + stats.getGenerated());
            System.out.println("Passengers transported: " + stats.getCompleted());
            System.out.println("Applications rejected: " + stats.getRejected());
            System.out.printf("Average wait time: %.2f ms%n", stats.getAverageWaitMs());
            System.out.println("Maximum wait time: " + stats.getMaxWaitMs() + " ms");

            Path report = new ReportGenerator().writeReport(stats, simulation.getElevators());
            System.out.println("\nReport saved: " + report);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter an integer from " + min + " to " + max + ".");
        }
    }

    private static double readDouble(Scanner scanner, String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim().replace(',', '.');
            try {
                double value = Double.parseDouble(line);
                if (Double.isFinite(value) && value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a double from " + min + " to " + max + ".");
        }
    }
}