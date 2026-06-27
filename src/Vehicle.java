import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Abstract base class for all bookable transit vehicles.
 *
 * Improvements over original:
 *  - Uses a HashSet for O(1) occupied-seat lookup (was O(n) nested loop)
 *  - Returns BookingResult enum instead of void — callers can react to outcomes
 *  - Fixed getNextAvailableSeat() fallback bug (could return duplicate seat)
 *  - Booking timestamp recorded and shown in status report
 *  - Subclass hook methods: getVehicleType(), getBookingPolicy()
 *  - Unmodifiable view of bookings/waitlist exposed for read-only access
 */
public abstract class Vehicle implements Bookable {

    private final String vehicleName;
    private final int totalSeats;
    private final int waitlistLimit;
    private final List<Booking> bookings;
    private final List<Passenger> waitlist;
    private final Set<Integer> occupiedSeats; // O(1) seat lookup

    public Vehicle(String vehicleName, int totalSeats, int waitlistLimit) {
        if (totalSeats <= 0)    throw new IllegalArgumentException("Total seats must be positive.");
        if (waitlistLimit < 0)  throw new IllegalArgumentException("Waitlist limit cannot be negative.");
        this.vehicleName   = vehicleName;
        this.totalSeats    = totalSeats;
        this.waitlistLimit = waitlistLimit;
        this.bookings      = new ArrayList<>();
        this.waitlist      = new ArrayList<>();
        this.occupiedSeats = new HashSet<>();
    }

    // -----------------------------------------------------------------------
    // Subclass hook methods — override in Flight, Bus, Train for specific info
    // -----------------------------------------------------------------------

    /** Returns a short label for the vehicle type (e.g., "Flight", "Bus"). */
    public abstract String getVehicleType();

    /** Returns any special booking policy note for this vehicle type. */
    public String getBookingPolicy() {
        return "Standard reservation policy applies.";
    }

    // -----------------------------------------------------------------------
    // Bookable implementation
    // -----------------------------------------------------------------------

    @Override
    public BookingResult bookTicket(Passenger passenger) {
        if (passenger == null) throw new IllegalArgumentException("Passenger cannot be null.");

        if (bookings.size() < totalSeats) {
            int seat = getNextAvailableSeat();
            bookings.add(new Booking(passenger, seat));
            occupiedSeats.add(seat);

            System.out.println("=================================================");
            System.out.println("  TRANSACTION SUCCESSFUL");
            System.out.println("=================================================");
            System.out.printf("  [✓] Passenger    : %s%n", passenger);
            System.out.printf("  [•] Seat Assigned : %02d%n", seat);
            System.out.printf("  [•] Vehicle       : %s (%s)%n", vehicleName, getVehicleType());
            System.out.printf("  [•] Policy        : %s%n", getBookingPolicy());
            System.out.println("=================================================");
            return BookingResult.CONFIRMED;

        } else if (waitlist.size() < waitlistLimit) {
            waitlist.add(passenger);

            System.out.println("=================================================");
            System.out.println("  SEATS FULL — ADDED TO WAITLIST");
            System.out.println("=================================================");
            System.out.printf("  [⏳] Passenger    : %s%n", passenger);
            System.out.printf("  [•] Waitlist Pos  : #%d of %d%n", waitlist.size(), waitlistLimit);
            System.out.println("=================================================");
            return BookingResult.WAITLISTED;

        } else {
            System.out.println("=================================================");
            System.out.println("  BOOKING FAILED — CAPACITY EXCEEDED");
            System.out.println("=================================================");
            System.out.printf("  [-] No seats or waitlist spots available on %s.%n", vehicleName);
            System.out.println("=================================================");
            return BookingResult.FULL;
        }
    }

    @Override
    public BookingResult cancelTicket(int seatNumber) {
        if (seatNumber <= 0 || seatNumber > totalSeats) {
            System.out.printf("  [-] Invalid seat number: %d%n", seatNumber);
            return BookingResult.NOT_FOUND;
        }

        Booking toCancel = findBookingBySeat(seatNumber);

        if (toCancel == null) {
            System.out.println("=================================================");
            System.out.println("  ERROR: BOOKING NOT FOUND");
            System.out.println("=================================================");
            System.out.printf("  [-] No confirmed booking for Seat %02d.%n", seatNumber);
            System.out.println("=================================================");
            return BookingResult.NOT_FOUND;
        }

        bookings.remove(toCancel);
        occupiedSeats.remove(seatNumber);

        System.out.println("=================================================");
        System.out.println("  CANCELLATION CONFIRMED");
        System.out.println("=================================================");
        System.out.printf("  [✓] Released Seat %02d held by: %s%n",
            seatNumber, toCancel.getPassenger().getName());

        if (!waitlist.isEmpty()) {
            Passenger promoted = waitlist.remove(0);
            bookings.add(new Booking(promoted, seatNumber));
            occupiedSeats.add(seatNumber);
            System.out.println("-------------------------------------------------");
            System.out.println("  WAITLIST PROMOTION");
            System.out.println("-------------------------------------------------");
            System.out.printf("  [💺] Seat %02d assigned to: %s (from waitlist)%n",
                seatNumber, promoted.getName());
            System.out.println("=================================================");
            return BookingResult.PROMOTED;
        } else {
            System.out.printf("  [ ] Seat %02d is now vacant.%n", seatNumber);
            System.out.println("=================================================");
            return BookingResult.CANCELLED;
        }
    }

    @Override
    public void displayStatus() {
        int occupied  = bookings.size();
        int available = totalSeats - occupied;

        System.out.println("=================================================");
        System.out.printf("  STATUS REPORT: %s%n", vehicleName.toUpperCase());
        System.out.printf("  Type: %s%n", getVehicleType());
        System.out.println("=================================================");
        System.out.printf("  [•] Total Seats : %d%n", totalSeats);
        System.out.printf("  [✓] Occupied    : %d%n", occupied);
        System.out.printf("  [ ] Available   : %d%n", available);
        System.out.println("-------------------------------------------------");
        System.out.println("  SEAT ASSIGNMENTS");
        System.out.println("-------------------------------------------------");

        if (bookings.isEmpty()) {
            System.out.println("  All seats are currently vacant.");
        } else {
            // Sort by seat number for clean display
            List<Booking> sorted = new ArrayList<>(bookings);
            sorted.sort((a, b) -> Integer.compare(a.getSeatNumber(), b.getSeatNumber()));
            for (Booking b : sorted) {
                System.out.printf("  [💺 Seat %02d] %-20s Booked: %s%n",
                    b.getSeatNumber(),
                    b.getPassenger().getName(),
                    b.getFormattedBookedAt());
            }
        }

        System.out.println("-------------------------------------------------");
        System.out.printf("  WAITLIST  (%d / %d slots used)%n", waitlist.size(), waitlistLimit);
        System.out.println("-------------------------------------------------");
        if (waitlist.isEmpty()) {
            System.out.println("  No passengers on waitlist.");
        } else {
            for (int i = 0; i < waitlist.size(); i++) {
                System.out.printf("  [⏳ #%d] %s%n", i + 1, waitlist.get(i));
            }
        }
        System.out.println("=================================================\n");
    }

    // -----------------------------------------------------------------------
    // Private helpers
    // -----------------------------------------------------------------------

    /**
     * Finds the lowest-numbered available seat in O(n) — but occupiedSeats
     * lookup inside the loop is O(1) thanks to the HashSet.
     */
    private int getNextAvailableSeat() {
        for (int seat = 1; seat <= totalSeats; seat++) {
            if (!occupiedSeats.contains(seat)) return seat;
        }
        // Should never reach here because we check bookings.size() < totalSeats before calling
        throw new IllegalStateException("No available seat found — this is a bug.");
    }

    private Booking findBookingBySeat(int seatNumber) {
        for (Booking b : bookings) {
            if (b.getSeatNumber() == seatNumber) return b;
        }
        return null;
    }

    // -----------------------------------------------------------------------
    // Accessors (read-only views for external use)
    // -----------------------------------------------------------------------

    public String getVehicleName()              { return vehicleName; }
    public int getTotalSeats()                  { return totalSeats; }
    public int getAvailableSeats()              { return totalSeats - bookings.size(); }
    public int getWaitlistCount()               { return waitlist.size(); }
    public int getWaitlistLimit()               { return waitlistLimit; }
    public List<Booking> getBookings()          { return Collections.unmodifiableList(bookings); }
    public List<Passenger> getWaitlist()        { return Collections.unmodifiableList(waitlist); }
}
