package src.elevator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportGenerator {
    public Path writeReport(SimulationStats stats, List<Elevator> elevators) throws IOException {
        Path directory = Path.of("reports");
        Files.createDirectories(directory);
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        Path file = directory.resolve("elevator-report-" + stamp + ".txt");
        StringBuilder out = new StringBuilder();
        out.append("Elevator simulation report\n");
        out.append("Date: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))).append("\n\n");
        out.append("Passengers generated: ").append(stats.getGenerated()).append('\n');
        out.append("Successfully transported: ").append(stats.getCompleted()).append('\n');
        out.append("Rejected: ").append(stats.getRejected()).append('\n');
        out.append(String.format("Average wait time: %.2f мс%n", stats.getAverageWaitMs()));
        out.append("Maximum wait time: ").append(stats.getMaxWaitMs()).append(" mс\n\n");
        out.append("Elevator statistics\n");
        for (Elevator e : elevators) {
            out.append("Elevator ").append(e.getId()).append(": completed transports = ").append(e.getTrips()).append(", stops = ").append(e.getStops()).append(", passengers in the cabin upon completion = ").append(e.getOnboardCount()).append('\n');
        }
        out.append("\nEvent log\n");
        for (String event : stats.getEvents()) out.append(event).append('\n');
        Files.writeString(file, out.toString(), StandardCharsets.UTF_8);
        return file.toAbsolutePath();
    }
}
