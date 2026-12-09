package hospital;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class HospitalService {

    private final List<Doctor> doctors = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    private final Map<Integer, Patient> patients = Map.of(
            201, new Patient(201, "Rahul", 22),
            202, new Patient(202, "Priya", 25),
            203, new Patient(203, "Aman", 30),
            204, new Patient(204, "Sneha", 21)
    );

    private final List<Appointment> appointments = new ArrayList<>();
    private int nextAppointmentId = 5001;

    public List<Appointment> getAppointmentsSnapshot() {
        return List.copyOf(appointments);
    }

    public void displayDoctors() {
        System.out.println("\n========== DOCTORS ==========");
        Consumer<Doctor> printer = System.out::println;
        doctors.forEach(printer);
    }

    public void searchDoctorBySpecialization(Scanner scanner) {
        System.out.print("Enter specialization: ");
        String specialization = scanner.nextLine().strip();

        if (specialization.isBlank()) {
            System.out.println("Specialization cannot be blank.");
            return;
        }

        var matches = doctors.stream()
                .filter(d -> d.specialization().equalsIgnoreCase(specialization))
                .toList();

        if (matches.isEmpty()) {
            System.out.println("No doctors found for specialization: " + specialization);
        } else {
            matches.forEach(System.out::println);
        }
    }

    public void searchPatientById(Scanner scanner) {
        System.out.print("Enter Patient ID: ");
        int id = readInt(scanner);
        Optional<Patient> patient = Optional.ofNullable(patients.get(id));
        patient.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Patient not found.")
        );
    }

    public void showDoctorsAboveFee() {
        Predicate<Doctor> feeAbove600 = doctor -> doctor.fee() > 600;
        doctors.stream().filter(feeAbove600).forEach(System.out::println);
    }

    public void sortDoctorsByFee() {
        doctors.stream()
                .sorted(Comparator.comparingDouble(Doctor::fee))
                .forEach(System.out::println);
    }

    public void bookAppointment(Scanner scanner) {
        System.out.println("\n========== BOOK APPOINTMENT ==========");
        System.out.print("Enter Patient ID: ");
        int patientId = readInt(scanner);
        System.out.print("Enter Doctor ID: ");
        int doctorId = readInt(scanner);

        Optional<Patient> patientOptional = Optional.ofNullable(patients.get(patientId));
        Optional<Doctor> doctorOptional = doctors.stream()
                .filter(d -> d.id() == doctorId)
                .findFirst();

        if (patientOptional.isEmpty()) {
            System.out.println("Invalid Patient ID.");
            return;
        }
        if (doctorOptional.isEmpty()) {
            System.out.println("Invalid Doctor ID.");
            return;
        }

        System.out.print("Enter Date (yyyy-MM-dd): ");
        LocalDate date;
        try {
            date = LocalDate.parse(scanner.nextLine().strip());
        } catch (DateTimeParseException ex) {
            System.out.println("Invalid date. Use yyyy-MM-dd.");
            return;
        }

        System.out.print("Enter Time (HH:mm, 24-hour): ");
        LocalTime time;
        try {
            time = LocalTime.parse(scanner.nextLine().strip());
        } catch (DateTimeParseException ex) {
            System.out.println("Invalid time. Use HH:mm, for example 10:30.");
            return;
        }

        Patient patient = patientOptional.orElseThrow();
        Doctor doctor = doctorOptional.orElseThrow();

        boolean duplicate = appointments.stream().anyMatch(a
                -> a.doctorId() == doctor.id()
                && a.date().equals(date)
                && a.time().equals(time)
                && a.status() instanceof Booked
        );

        if (duplicate) {
            System.out.println("Doctor is already booked at this date and time.");
            return;
        }

        Appointment appointment = new Appointment(
                nextAppointmentId++, patient.id(), doctor.id(),
                patient.name(), doctor.name(), date, time, doctor.fee(), new Booked()
        );
        appointments.add(appointment);

        System.out.println("""
                ========== CONFIRMATION ==========
                """);
        printAppointment(appointment);
        System.out.println("Appointment booked successfully!");
    }

    public void displayAppointments() {
        System.out.println("\n========== ALL APPOINTMENTS ==========");
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        appointments.forEach(HospitalService::printAppointment);
    }

    public void searchAppointmentById(Scanner scanner) {
        System.out.print("Enter Appointment ID: ");
        int id = readInt(scanner);
        appointments.stream()
                .filter(a -> a.appointmentId() == id)
                .findFirst()
                .ifPresentOrElse(
                        HospitalService::printAppointment,
                        () -> System.out.println("Appointment not found.")
                );
    }

    public void cancelAppointment(Scanner scanner) {
        System.out.print("Enter Appointment ID to cancel: ");
        int id = readInt(scanner);

        for (int i = 0; i < appointments.size(); i++) {
            Appointment current = appointments.get(i);
            if (current.appointmentId() == id) {
                if (current.status() instanceof Cancelled) {
                    System.out.println("Appointment is already cancelled.");
                    return;
                }
                appointments.set(i, current.withStatus(new Cancelled()));
                System.out.println("Appointment cancelled successfully.");
                return;
            }
        }
        System.out.println("Appointment not found.");
    }

    public void displayTodayAppointments() {
        LocalDate today = LocalDate.now();
        List<Appointment> todaysAppointments = appointments.stream()
                .filter(a -> a.date().equals(today))
                .filter(a -> a.status() instanceof Booked)
                .toList();

        System.out.println("\n========== TODAY'S APPOINTMENTS (" + today + ") ==========");
        if (todaysAppointments.isEmpty()) {
            System.out.println("No appointments scheduled for today.");
        } else {
            todaysAppointments.forEach(HospitalService::printAppointment);
        }
    }

    public static void printAppointment(Appointment a) {
        String formattedDate = a.date().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        String formattedTime = a.time().format(
                DateTimeFormatter.ofPattern("hh:mm a", Locale.US));
        System.out.printf("""
                Appointment ID : %d
                Patient         : %s (ID: %d)
                Doctor          : %s (ID: %d)
                Date            : %s
                Time            : %s
                Consultation Fee: %s
                Status          : %s
                ----------------------------------
                """,
                a.appointmentId(), a.patientName(), a.patientId(),
                a.doctorName(), a.doctorId(), formattedDate, formattedTime,
                formatMoney(a.fee()), a.statusLabel());
    }

    private static String formatMoney(double amount) {
        return amount == Math.rint(amount)
                ? "Rs." + (long) amount
                : "Rs." + String.format(Locale.US, "%.2f", amount);
    }

    public void displayDoctorsByNameFunction() {

        Function<Doctor, String> doctorName = Doctor::name;
        doctors.stream().map(doctorName).forEach(System.out::println);
    }

    public void demonstrateSupplier() {
        Supplier<String> messageSupplier = () -> "No matching record; please try again.";
        System.out.println(messageSupplier.get());
    }

    public void demonstrateCollectorsGrouping() {
        Map<String, List<Doctor>> grouped = doctors.stream()
                .collect(Collectors.groupingBy(Doctor::specialization));
        System.out.println(grouped);
    }

    private static int readInt(Scanner scanner) {
        while (true) {
            String value = scanner.nextLine().strip();
            if (value.isBlank()) {
                System.out.print("Please enter a number: ");
                continue;
            }
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                System.out.print("Invalid number. Try again: ");
            }
        }
    }
}
