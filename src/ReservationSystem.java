import java.util.Scanner;

/**
 * Command-line entry point for the Multi-Modal Reservation System.
 *
 * Improvements:
 *  - Input validation centralized in helper methods
 *  - Passenger validation now catches IllegalArgumentException from Passenger constructor
 *  - Booking outcomes (BookingResult) are checked and reported clearly
 *  - Scanner properly closed only on exit
 */
public class ReservationSystem {

    private static final Scanner scanner = new Scanner(System.in);

    private static final Vehicle flight = new Flight("Indigo 6E-205 (Goa)", 2, 3);
    private static final Vehicle bus    = new Bus("Red Bus #V45 (Mumbai)", 20, 5);
    private static final Vehicle train  = new Train("Shatabdi Express (Delhi)", 15, 5);

    public static void main(String[] args) {
        printBanner();
        boolean running = true;
        while (running) {
            showMainMenu();
            int choice = readInt("Enter your choice (1-4): ");
            switch (choice) {
                case 1 -> manageVehicle(flight);
                case 2 -> manageVehicle(bus);
                case 3 -> manageVehicle(train);
                case 4 -> {
                    System.out.println("\n  Thank you for using the system. Goodbye!");
                    running = false;
                }
                default -> System.out.println("  Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    // -----------------------------------------------------------------------
    // Vehicle management sub-menu
    // -----------------------------------------------------------------------

    private static void manageVehicle(Vehicle vehicle) {
        boolean inMenu = true;
        while (inMenu) {
            System.out.println("\n+---------------------------------------+");
            System.out.printf( "|  Managing: %-27s|%n", vehicle.getVehicleName());
            System.out.printf( "|  Type    : %-27s|%n", vehicle.getVehicleType());
            System.out.println("+---------------------------------------+");
            System.out.println("| 1. Book a Ticket                      |");
            System.out.println("| 2. Cancel a Ticket                    |");
            System.out.println("| 3. Show Status                        |");
            System.out.println("| 4. Back to Main Menu                  |");
            System.out.println("+---------------------------------------+");

            int choice = readInt("Enter your choice (1-4): ");
            switch (choice) {
                case 1 -> handleBooking(vehicle);
                case 2 -> handleCancellation(vehicle);
                case 3 -> vehicle.displayStatus();
                case 4 -> inMenu = false;
                default -> System.out.println("  Invalid choice. Please try again.");
            }
        }
    }

    // -----------------------------------------------------------------------
    // Booking handler
    // -----------------------------------------------------------------------

    private static void handleBooking(Vehicle vehicle) {
        String name = readPassengerName();
        int age     = readAge();

        try {
            Passenger passenger = new Passenger(name, age);
            Bookable.BookingResult result = vehicle.bookTicket(passenger);

            // Additional messaging based on result
            if (result == Bookable.BookingResult.FULL) {
                System.out.println("  Tip: Try a different vehicle or check back later.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("  Error creating passenger: " + e.getMessage());
        }
    }

    // -----------------------------------------------------------------------
    // Cancellation handler
    // -----------------------------------------------------------------------

    private static void handleCancellation(Vehicle vehicle) {
        int seatNum = readInt("Enter Seat Number to Cancel: ");
        if (seatNum <= 0) {
            System.out.println("  Invalid seat number.");
            return;
        }
        Bookable.BookingResult result = vehicle.cancelTicket(seatNum);
        if (result == Bookable.BookingResult.PROMOTED) {
            System.out.println("  A waitlisted passenger has been automatically promoted.");
        }
    }

    // -----------------------------------------------------------------------
    // Input helpers
    // -----------------------------------------------------------------------

    private static String readPassengerName() {
        while (true) {
            System.out.print("  Enter Passenger Name (letters and spaces only): ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("  Name cannot be empty.");
            } else if (name.matches(".*\\d.*")) {
                System.out.println("  Name must not contain digits.");
            } else {
                return name;
            }
        }
    }

    private static int readAge() {
        while (true) {
            int age = readInt("Enter Passenger Age (1-120): ");
            if (age >= 1 && age <= 120) return age;
            System.out.println("  Please enter a realistic age between 1 and 120.");
        }
    }

    private static int readInt(String prompt) {
        System.out.print("  " + prompt);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("  That's not a valid number.");
            return -1;
        }
    }

    // -----------------------------------------------------------------------
    // Display helpers
    // -----------------------------------------------------------------------

    private static void printBanner() {
        System.out.println("=================================================");
        System.out.println("   MULTI-MODAL RESERVATION SYSTEM");
        System.out.println("   Flight | Bus | Train");
        System.out.println("=================================================");
    }

    private static void showMainMenu() {
        System.out.println("\n+---------------------------------------+");
        System.out.println("|              MAIN MENU                |");
        System.out.println("+---------------------------------------+");
        System.out.printf("| 1. Flight  %-27s|%n", "(" + flight.getVehicleName() + ")");
        System.out.printf("| 2. Bus     %-27s|%n", "(" + bus.getVehicleName() + ")");
        System.out.printf("| 3. Train   %-27s|%n", "(" + train.getVehicleName() + ")");
        System.out.println("| 4. Exit                               |");
        System.out.println("+---------------------------------------+");
    }
}
