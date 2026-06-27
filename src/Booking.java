import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a confirmed seat booking for a passenger.
 * Immutable record — once created, booking details cannot be changed.
 */
public class Booking {

    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Passenger passenger;
    private final int seatNumber;
    private final LocalDateTime bookedAt;

    public Booking(Passenger passenger, int seatNumber) {
        if (passenger == null) throw new IllegalArgumentException("Passenger cannot be null.");
        if (seatNumber <= 0)   throw new IllegalArgumentException("Seat number must be positive.");
        this.passenger = passenger;
        this.seatNumber = seatNumber;
        this.bookedAt = LocalDateTime.now();
    }

    public Passenger getPassenger()         { return passenger; }
    public int getSeatNumber()              { return seatNumber; }
    public LocalDateTime getBookedAt()      { return bookedAt; }
    public String getFormattedBookedAt()    { return bookedAt.format(FORMATTER); }

    @Override
    public String toString() {
        return String.format("Seat %02d -> %s [Booked: %s]",
            seatNumber, passenger.getName(), getFormattedBookedAt());
    }
}
