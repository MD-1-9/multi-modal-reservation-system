/**
 * Represents a Train in the reservation system.
 */
public class Train extends Vehicle {

    public Train(String vehicleName, int totalSeats, int waitlistLimit) {
        super(vehicleName, totalSeats, waitlistLimit);
    }

    @Override
    public String getVehicleType() {
        return "Train";
    }

    @Override
    public String getBookingPolicy() {
        return "Platform boarding closes 5 minutes before departure. PNR issued on confirmation.";
    }
}
