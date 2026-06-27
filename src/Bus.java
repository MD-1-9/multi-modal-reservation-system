/**
 * Represents a Bus in the reservation system.
 */
public class Bus extends Vehicle {

    public Bus(String vehicleName, int totalSeats, int waitlistLimit) {
        super(vehicleName, totalSeats, waitlistLimit);
    }

    @Override
    public String getVehicleType() {
        return "Bus";
    }

    @Override
    public String getBookingPolicy() {
        return "Board 10 minutes before departure. Carry-on luggage only.";
    }
}
