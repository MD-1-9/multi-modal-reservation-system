/**
 * Bookable interface defining the contract for all bookable transit vehicles.
 * Any vehicle that supports passenger reservations must implement this interface.
 */
public interface Bookable {

    /**
     * Represents the outcome of a booking or cancellation attempt.
     */
    enum BookingResult {
        CONFIRMED,      // Seat successfully assigned
        WAITLISTED,     // Added to waitlist queue
        FULL,           // Both seats and waitlist are at capacity
        CANCELLED,      // Booking successfully cancelled
        PROMOTED,       // Waitlist passenger promoted after cancellation
        NOT_FOUND       // No booking found for given seat number
    }

    BookingResult bookTicket(Passenger passenger);
    BookingResult cancelTicket(int seatNumber);
    void displayStatus();
}
