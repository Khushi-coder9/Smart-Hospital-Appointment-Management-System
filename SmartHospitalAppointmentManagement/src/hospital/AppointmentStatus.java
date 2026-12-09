package hospital;

public sealed interface AppointmentStatus permits Booked, Cancelled {

    String label();
}
