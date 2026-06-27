
# Multi-Modal Transport Reservation System

[![Language](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk)](https://www.oracle.com/java/)
[![Architecture](https://img.shields.io/badge/Pattern-OOP%20%7C%20MVC%20%7C%20Template%20Method-blue)]()
[![Interface](https://img.shields.io/badge/Interface-CLI%20%7C%20Swing%20GUI-purple)]()
[![License](https://img.shields.io/badge/License-MIT-green)](https://opensource.org/licenses/MIT)

A multi-modal transport reservation system built in Java, demonstrating core software engineering principles — object-oriented design, data structure optimization, and clean architectural separation. Supports seat booking, cancellation, and automated FIFO waitlist management across **Flight**, **Bus**, and **Train** vehicles, exposed via both a terminal CLI and a desktop Swing GUI.

---

## Table of Contents

- [Features](#features)
- [Project Structure](#project-structure)
- [Architecture & Design Decisions](#architecture--design-decisions)
- [Getting Started](#getting-started)
- [Usage](#usage)
- [Class Responsibilities](#class-responsibilities)
- [Key Algorithms](#key-algorithms)
- [Tech Stack](#tech-stack)
- [Future Improvements](#future-improvements)
- [License](#license)

---

## Features

| Feature | Description |
|---|---|
| **Seat Booking** | Assigns the lowest available seat number to each passenger |
| **FIFO Waitlist** | Automatically promotes the next waitlisted passenger when a seat is freed |
| **Ticket Cancellation** | Releases a seat and triggers waitlist promotion in a single step |
| **Dual Interface** | Identical business logic exposed via CLI and Swing GUI |
| **Booking Timestamps** | Every confirmed booking records a `LocalDateTime` for traceability |
| **Structured Outcomes** | All operations return a `BookingResult` enum — no void returns |
| **Fail-Fast Validation** | Input validated at object construction — invalid data never enters the system |

---

## Project Structure

```
├── Bookable.java           # Interface defining the reservation contract + BookingResult enum
├── Vehicle.java            # Abstract base class with all core booking logic
├── Flight.java             # Concrete subclass — flight-specific boarding policy
├── Bus.java                # Concrete subclass — bus-specific boarding policy
├── Train.java              # Concrete subclass — train-specific boarding policy
├── Passenger.java          # Immutable passenger model with construction-time validation
├── Booking.java            # Immutable booking record with timestamp
├── ReservationSystem.java  # CLI entry point
└── ReservationUI.java      # Swing GUI entry point (MVC-separated)
```

---

## Architecture & Design Decisions

### OOP Hierarchy

```
  <<interface>>
     Bookable
        │
        ▼
  Vehicle  (abstract)
  ├── Flight
  ├── Bus
  └── Train
```

The `Bookable` interface defines the reservation contract (`bookTicket`, `cancelTicket`, `displayStatus`). `Vehicle` implements all shared logic as a template. Each concrete subclass overrides `getVehicleType()` and `getBookingPolicy()` to supply vehicle-specific behaviour — making the inheritance meaningful rather than decorative.

---

### O(1) Seat Lookup via HashSet

The naive approach checks seat availability with a nested loop — O(n²) in the worst case. This implementation maintains a `HashSet<Integer> occupiedSeats` alongside the bookings list, reducing every membership check to O(1):

```java
// O(1) — no iteration needed
if (!occupiedSeats.contains(seat)) return seat;
```

This also eliminates a bug in the original code where the fallback path could return a duplicate seat number when all seats were taken.

---

### BookingResult Enum

Every operation returns a strongly typed outcome instead of `void`:

```java
public enum BookingResult {
    CONFIRMED, WAITLISTED, FULL,
    CANCELLED, PROMOTED, NOT_FOUND
}
```

This allows both interfaces to react to specific outcomes without parsing strings or using exceptions for control flow — a clean separation between business logic and presentation.

---

### MVC-Separated Swing GUI

A common antipattern in Swing apps is redirecting `System.out` to a `ByteArrayOutputStream` to capture console output for display. This project avoids that entirely. The GUI reads data directly from the `Vehicle` model via unmodifiable list accessors:

```java
// Direct model read — no System.out redirection
List<Booking> bookings = activeVehicle.getBookings();
```

Seat data is rendered in a `JTable` sorted by seat number, with columns for seat, passenger name, age, and booking timestamp. The table refreshes automatically after every operation.

---

### Validation at Construction

`Passenger` validates all inputs at construction time and throws `IllegalArgumentException` on failure — enforcing a single source of truth for validation regardless of which interface is used:

```java
new Passenger("", 25);       // throws — name is empty
new Passenger("John2", 25);  // throws — name contains a digit
new Passenger("John", -1);   // throws — age out of range (1–120)
new Passenger("John", 150);  // throws — age out of range (1–120)
```

---

## Getting Started

### Prerequisites

- Java Development Kit (JDK) 17 or higher
- Any Java IDE — IntelliJ IDEA, Eclipse, or VS Code with the Java Extension Pack

### Clone

```bash
git clone https://github.com/your-username/multi-modal-reservation-system.git
cd multi-modal-reservation-system
```

### Compile

```bash
javac *.java
```

### Run CLI

```bash
java ReservationSystem
```

### Run GUI

```bash
java ReservationUI
```

---

## Usage

### CLI

```
=================================================
   MULTI-MODAL RESERVATION SYSTEM
   Flight | Bus | Train
=================================================

+---------------------------------------+
|              MAIN MENU                |
+---------------------------------------+
| 1. Flight  (Indigo 6E-205 (Goa))     |
| 2. Bus     (Red Bus #V45 (Mumbai))   |
| 3. Train   (Shatabdi Express (Delhi))|
| 4. Exit                               |
+---------------------------------------+
  Enter your choice (1-4):
```

Select a vehicle, then choose to book a ticket, cancel a ticket, or view the live status report. All input is validated before processing.

### GUI

1. Launch with `java ReservationUI`
2. Select a vehicle using the **Flight / Bus / Train** buttons at the top
3. Enter passenger name and age → click **Book Ticket**
4. To cancel, enter a seat number → click **Cancel Ticket**
5. The seat table and stats bar update automatically after every operation

---

## Class Responsibilities

| Class | Responsibility | Pattern |
|---|---|---|
| `Bookable` | Reservation contract + `BookingResult` enum | Interface |
| `Vehicle` | Seat management, waitlist, O(1) tracking | Template Method |
| `Flight / Bus / Train` | Vehicle type + boarding policy | Polymorphic Subclass |
| `Passenger` | Immutable data model with validation | Value Object |
| `Booking` | Seat-to-passenger mapping with timestamp | Immutable Record |
| `ReservationSystem` | CLI input handling, delegates to `Vehicle` | CLI Controller |
| `ReservationUI` | Swing GUI, reads directly from `Vehicle` model | MVC View |

---

## Key Algorithms

### Next Available Seat — O(n) scan with O(1) membership check

```java
for (int seat = 1; seat <= totalSeats; seat++) {
    if (!occupiedSeats.contains(seat)) return seat; // O(1) HashSet lookup
}
// Unreachable if called correctly — guard at bookTicket() level
throw new IllegalStateException("No available seat — this is a bug.");
```

### FIFO Waitlist Promotion

```java
if (!waitlist.isEmpty()) {
    Passenger promoted = waitlist.remove(0); // First-in, first-out
    bookings.add(new Booking(promoted, freedSeatNumber));
    occupiedSeats.add(freedSeatNumber);
}
```

When a booking is cancelled, the freed seat number is reused by the first passenger in the waitlist — preserving seat continuity.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17+ |
| GUI Framework | Java Swing |
| Core Data Structures | `ArrayList`, `HashSet` |
| Date & Time | `java.time.LocalDateTime`, `DateTimeFormatter` |
| Design Patterns | Template Method, MVC, Strategy, Value Object |

---

## Future Improvements

- [ ] Persist bookings to SQLite or a flat JSON file so data survives restarts
- [ ] Add JUnit 5 unit tests covering all `BookingResult` outcomes and edge cases
- [ ] Introduce thread-safe collections (`CopyOnWriteArrayList`) to support concurrent bookings
- [ ] Export booking report as a formatted PDF
- [ ] Add a REST API layer using Spring Boot

---

## License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.


## 👤 Author

**Md Asif**  
B.Tech CSE  
[GitHub](https://github.com/MD-1-9) · [LinkedIn](https://www.linkedin.com/in/md-asif-449b11348)


