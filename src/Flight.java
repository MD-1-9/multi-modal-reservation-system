/**
 * Represents a Flight in the reservation system.
 * Flights enforce a stricter baggage and check-in policy.
 */
public class Flight extends Vehicle {

    public Flight(String vehicleName, int totalSeats, int waitlistLimit) {
        super(vehicleName, totalSeats, waitlistLimit);
    }

    @Override
    public String getVehicleType() {
        return "Flight";
    }

    @Override
    public String getBookingPolicy() {
        return "Web check-in opens 48 hrs before departure. Baggage: 15 kg included.";
    }
}
