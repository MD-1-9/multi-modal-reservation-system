/**
 * Represents a passenger in the reservation system.
 * Immutable once created; validated at construction time.
 */
public class Passenger {

    private static final int MIN_AGE = 1;
    private static final int MAX_AGE = 120;

    private final String name;
    private final int age;

    /**
     * @param name Passenger's full name (letters and spaces only)
     * @param age  Passenger's age (1–120)
     * @throws IllegalArgumentException if name or age is invalid
     */
    public Passenger(String name, int age) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Passenger name cannot be empty.");
        }
        if (name.matches(".*\\d.*")) {
            throw new IllegalArgumentException("Passenger name must not contain digits.");
        }
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException(
                String.format("Age must be between %d and %d.", MIN_AGE, MAX_AGE));
        }
        this.name = name.trim();
        this.age = age;
    }

    public String getName() { return name; }
    public int getAge()     { return age; }

    @Override
    public String toString() {
        return String.format("%s (Age: %d)", name, age);
    }
}
