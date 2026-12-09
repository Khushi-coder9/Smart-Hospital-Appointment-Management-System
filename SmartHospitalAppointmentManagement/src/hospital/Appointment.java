package hospital;

import java.time.LocalDate;
import java.time.LocalTime;

public record Appointment(
        int appointmentId,
        int patientId,
        int doctorId,
        String patientName,
        String doctorName,
        LocalDate date,
        LocalTime time,
        double fee,
        AppointmentStatus status
        ) {

    public String statusLabel() {

        return switch (status) {
            case Booked ignored ->
                "BOOKED";
            case Cancelled ignored ->
                "CANCELLED";
        };
    }

    public Appointment withStatus(AppointmentStatus newStatus) {
        return new Appointment(
                appointmentId, patientId, doctorId, patientName, doctorName,
                date, time, fee, newStatus
        );
    }
}
