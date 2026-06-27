import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Swing GUI for the Multi-Modal Reservation System.
 *
 * Improvements over original:
 *  - Removed System.out redirection hack — UI reads data directly from Vehicle
 *  - Status panel built from Vehicle's getBookings() / getWaitlist() — proper MVC
 *  - BookingResult enum used to show specific outcome messages
 *  - Cleaner layout with status table instead of raw console text
 *  - Input validation uses Passenger constructor (single source of truth)
 */
public class ReservationUI extends JFrame {

    private final Vehicle flight = new Flight("Indigo 6E-205 (Goa)", 2, 3);
    private final Vehicle bus    = new Bus("Red Bus #V45 (Mumbai)", 20, 5);
    private final Vehicle train  = new Train("Shatabdi Express (Delhi)", 15, 5);
    private Vehicle activeVehicle = flight;

    // Input fields
    private JTextField nameField, ageField, seatField;
    private JLabel currentVehicleLabel, seatCountLabel, waitlistCountLabel;
    private JTextArea logArea;
    private JTable seatTable;
    private javax.swing.table.DefaultTableModel tableModel;

    public ReservationUI() {
        setTitle("Multi-Modal Reservation System");
        setSize(750, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(8, 8, 8, 8));

        add(buildTopPanel(),    BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        refreshDisplay();
    }

    // -----------------------------------------------------------------------
    // Panel builders
    // -----------------------------------------------------------------------

    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Select Vehicle"));

        JButton flightBtn = new JButton("✈ Flight");
        JButton busBtn    = new JButton("🚌 Bus");
        JButton trainBtn  = new JButton("🚆 Train");

        currentVehicleLabel = new JLabel();
        currentVehicleLabel.setFont(new Font("Arial", Font.BOLD, 13));

        flightBtn.addActionListener(e -> switchVehicle(flight));
        busBtn.addActionListener(e    -> switchVehicle(bus));
        trainBtn.addActionListener(e  -> switchVehicle(train));

        panel.add(flightBtn);
        panel.add(busBtn);
        panel.add(trainBtn);
        panel.add(new JLabel("  |  Active:"));
        panel.add(currentVehicleLabel);

        return panel;
    }

    private JSplitPane buildCenterPanel() {
        // --- Seat table (left) ---
        String[] cols = {"Seat", "Passenger", "Age", "Booked At"};
        tableModel = new javax.swing.table.DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        seatTable = new JTable(tableModel);
        seatTable.setFont(new Font("Consolas", Font.PLAIN, 12));
        seatTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        JScrollPane tableScroll = new JScrollPane(seatTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Seat Assignments"));

        // --- Log area (right) ---
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        logArea.setBackground(new Color(245, 247, 250));
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Operation Log"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, logScroll);
        split.setDividerLocation(370);
        return split;
    }

    private JPanel buildBottomPanel() {
        JPanel outer = new JPanel(new GridLayout(2, 1, 5, 5));
        outer.setBorder(new EmptyBorder(4, 0, 0, 0));

        // Stats bar
        JPanel statsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 2));
        seatCountLabel    = new JLabel();
        waitlistCountLabel = new JLabel();
        statsBar.add(seatCountLabel);
        statsBar.add(new JLabel("|"));
        statsBar.add(waitlistCountLabel);

        // Controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));

        controls.add(new JLabel("Name:"));
        nameField = new JTextField(12);
        controls.add(nameField);

        controls.add(new JLabel("Age:"));
        ageField = new JTextField(4);
        controls.add(ageField);

        JButton bookBtn = new JButton("Book Ticket");
        controls.add(bookBtn);

        controls.add(new JSeparator(SwingConstants.VERTICAL));
        controls.add(new JLabel("Seat No:"));
        seatField = new JTextField(4);
        controls.add(seatField);

        JButton cancelBtn = new JButton("Cancel Ticket");
        controls.add(cancelBtn);

        outer.add(statsBar);
        outer.add(controls);

        // Listeners
        bookBtn.addActionListener(e   -> handleBook());
        cancelBtn.addActionListener(e -> handleCancel());

        return outer;
    }

    // -----------------------------------------------------------------------
    // Action handlers
    // -----------------------------------------------------------------------

    private void handleBook() {
        String name    = nameField.getText().trim();
        String ageText = ageField.getText().trim();

        try {
            int age = Integer.parseInt(ageText);
            Passenger p = new Passenger(name, age); // validates name & age
            Bookable.BookingResult result = activeVehicle.bookTicket(p);

            switch (result) {
                case CONFIRMED   -> log("✅ Booked: " + p + " — seat confirmed.");
                case WAITLISTED  -> log("⏳ Waitlisted: " + p.getName()
                                        + " (#" + activeVehicle.getWaitlistCount() + " in queue).");
                case FULL        -> log("❌ Fully booked. No seats or waitlist spots available.");
                default          -> log("Unknown result: " + result);
            }
        } catch (NumberFormatException ex) {
            log("⚠️ Age must be a whole number.");
            return;
        } catch (IllegalArgumentException ex) {
            log("⚠️ " + ex.getMessage());
            return;
        }

        nameField.setText("");
        ageField.setText("");
        refreshDisplay();
    }

    private void handleCancel() {
        try {
            int seat = Integer.parseInt(seatField.getText().trim());
            Bookable.BookingResult result = activeVehicle.cancelTicket(seat);

            switch (result) {
                case CANCELLED  -> log("✅ Seat " + seat + " cancelled and now vacant.");
                case PROMOTED   -> log("✅ Seat " + seat + " cancelled. Waitlisted passenger promoted.");
                case NOT_FOUND  -> log("⚠️ No booking found for seat " + seat + ".");
                default         -> log("Unknown result: " + result);
            }
        } catch (NumberFormatException ex) {
            log("⚠️ Please enter a valid seat number.");
            return;
        }

        seatField.setText("");
        refreshDisplay();
    }

    // -----------------------------------------------------------------------
    // Display refresh — reads directly from Vehicle, no System.out tricks
    // -----------------------------------------------------------------------

    private void refreshDisplay() {
        // Update vehicle label
        currentVehicleLabel.setText(
            activeVehicle.getVehicleName() + " (" + activeVehicle.getVehicleType() + ")");

        // Update stats bar
        seatCountLabel.setText(String.format("Seats: %d / %d occupied",
            activeVehicle.getBookings().size(), activeVehicle.getTotalSeats()));
        waitlistCountLabel.setText(String.format("Waitlist: %d / %d",
            activeVehicle.getWaitlistCount(), activeVehicle.getWaitlistLimit()));

        // Rebuild seat table
        tableModel.setRowCount(0);
        List<Booking> bookings = activeVehicle.getBookings();
        bookings.stream()
            .sorted((a, b) -> Integer.compare(a.getSeatNumber(), b.getSeatNumber()))
            .forEach(b -> tableModel.addRow(new Object[]{
                String.format("%02d", b.getSeatNumber()),
                b.getPassenger().getName(),
                b.getPassenger().getAge(),
                b.getFormattedBookedAt()
            }));
    }

    private void switchVehicle(Vehicle v) {
        activeVehicle = v;
        log("--- Switched to: " + v.getVehicleName() + " ---");
        refreshDisplay();
    }

    private void log(String msg) {
        logArea.append(msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    // -----------------------------------------------------------------------
    // Entry point
    // -----------------------------------------------------------------------

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReservationUI().setVisible(true));
    }
}
