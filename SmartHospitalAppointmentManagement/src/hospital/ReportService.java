package hospital;

import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class ReportService {

    private final HospitalService hospitalService;

    public ReportService(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
    }

    public void generateReport() {
        List<Appointment> appointments = hospitalService.getAppointmentsSnapshot();

        long total = appointments.size();
        long booked = appointments.stream()
                .filter(a -> a.status() instanceof Booked)
                .count();
        long cancelled = appointments.stream()
                .filter(a -> a.status() instanceof Cancelled)
                .count();
        double revenue = appointments.stream()
                .filter(a -> a.status() instanceof Booked)
                .mapToDouble(Appointment::fee)
                .sum();

        Map<String, Long> doctorCounts = appointments.stream()
                .collect(Collectors.groupingBy(
                        Appointment::doctorName,
                        Collectors.counting()
                ));

        var highestDoctor = doctorCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue());

        System.out.println("""

                ========== HOSPITAL REPORT ==========
                """);
        System.out.println("Total Appointments  : " + total);
        System.out.println("Booked Appointments : " + booked);
        System.out.println("Cancelled           : " + cancelled);
        System.out.println("Total Revenue       : " + formatMoney(revenue));
        System.out.println("\nDoctor Wise Appointments:");
        if (doctorCounts.isEmpty()) {
            System.out.println("No appointment data available.");
        } else {
            doctorCounts.forEach((doctor, count)
                    -> System.out.println(doctor + " : " + count));
            highestDoctor.ifPresent(entry
                    -> System.out.println("Highest appointments: "
                            + entry.getKey() + " (" + entry.getValue() + ")"));
        }
        System.out.println("\nReport Generated Successfully!");
    }

    public void generateAsyncReport() {
        List<Appointment> appointments = hospitalService.getAppointmentsSnapshot();
        ExecutorService executor = Executors.newFixedThreadPool(2);

        record Statistics(long total, long booked, long cancelled) {}

        Callable<Statistics> statisticsTask = () -> {
            long total = appointments.size();
            long booked = appointments.stream()
                    .filter(a -> a.status() instanceof Booked).count();
            long cancelled = appointments.stream()
                    .filter(a -> a.status() instanceof Cancelled).count();
            return new Statistics(total, booked, cancelled);
        };

        Future<Statistics> statisticsFuture = executor.submit(statisticsTask);

        CompletableFuture<Double> revenueFuture
                = CompletableFuture.supplyAsync(()
                        -> appointments.stream()
                                .filter(a -> a.status() instanceof Booked)
                                .mapToDouble(Appointment::fee)
                                .sum(), executor);

        try {
            Statistics stats = statisticsFuture.get();
            revenueFuture
                    .thenApply(amount -> "Total Revenue: " + formatMoney(amount))
                    .thenAccept(System.out::println);

            revenueFuture.join();

            System.out.println("\n========== ASYNC HOSPITAL REPORT ==========");
            System.out.println("Total Appointments  : " + stats.total());
            System.out.println("Booked Appointments : " + stats.booked());
            System.out.println("Cancelled           : " + stats.cancelled());
            System.out.println("Doctor-wise appointments:");
            Map<String, Long> doctorCounts = appointments.stream()
                    .collect(Collectors.groupingBy(
                            Appointment::doctorName,
                            Collectors.counting()));
            doctorCounts.forEach((doctor, count)
                    -> System.out.println(doctor + " : " + count));
            doctorCounts.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .ifPresent(entry -> System.out.println(
                            "Highest appointments: " + entry.getKey()
                            + " (" + entry.getValue() + ")"));
            System.out.println("Async report generated successfully.");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            System.out.println("Report generation was interrupted.");
        } catch (ExecutionException ex) {
            System.out.println("Could not generate report: " + ex.getCause());
        } finally {
            executor.shutdown();
        }
    }

    private static String formatMoney(double amount) {
        return amount == Math.rint(amount)
                ? "Rs." + (long) amount
                : "Rs." + String.format(java.util.Locale.US, "%.2f", amount);
    }
}
