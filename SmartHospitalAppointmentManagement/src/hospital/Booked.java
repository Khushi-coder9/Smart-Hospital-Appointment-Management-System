package hospital;

public record Booked() implements AppointmentStatus {

    @Override
    public String label() {
        return "BOOKED";
    }
}
