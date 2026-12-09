package hospital;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            HospitalService hospitalService = new HospitalService();
            ReportService reportService = new ReportService(hospitalService);

            boolean running = true;
            while (running) {
                System.out.println("""

                        =====================================
                         HOSPITAL APPOINTMENT MANAGEMENT
                        =====================================
                        1. Display All Doctors
                        2. Search Doctor By Specialization
                        3. Search Patient By ID
                        4. Book Appointment
                        5. Display All Appointments
                        6. Search Appointment By ID
                        7. Cancel Appointment
                        8. Display Today's Appointments
                        9. Generate Hospital Report
                        10. Generate Async Report
                         11. Exit
                        """);
                System.out.print("Enter Your Choice: ");

                String input = scanner.nextLine().strip();
                if (input.isBlank()) {
                    System.out.println("Please enter a menu choice.");
                    continue;
                }

                int choice;
                try {
                    choice = Integer.parseInt(input);
                } catch (NumberFormatException ex) {
                    System.out.println("Please enter a valid number.");
                    continue;
                }

                switch (choice) {
                    case 1 ->
                        hospitalService.displayDoctors();
                    case 2 ->
                        hospitalService.searchDoctorBySpecialization(scanner);
                    case 3 ->
                        hospitalService.searchPatientById(scanner);
                    case 4 ->
                        hospitalService.bookAppointment(scanner);
                    case 5 ->
                        hospitalService.displayAppointments();
                    case 6 ->
                        hospitalService.searchAppointmentById(scanner);
                    case 7 ->
                        hospitalService.cancelAppointment(scanner);
                    case 8 ->
                        hospitalService.displayTodayAppointments();
                    case 9 ->
                        reportService.generateReport();
                    case 10 ->
                        reportService.generateAsyncReport();
                    case 11 -> {
                        System.out.println("Thank you for using the Hospital Appointment System.");
                        running = false;
                    }
                    default ->
                        System.out.println("Invalid choice. Select 1-11.");
                }
            }
        }
    }
}
