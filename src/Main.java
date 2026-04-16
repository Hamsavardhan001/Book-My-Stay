import java.util.*;

/**
 * UC9: Hotel Booking System
 * Demonstrates input validation, fail-fast design,
 * and custom exception handling before booking execution.
 */
public class HotelBookingApp {

    // ---------------- CUSTOM EXCEPTION ----------------
    static class InvalidBookingException extends Exception {
        public InvalidBookingException(String message) {
            super(message);
        }
    }

    // ---------------- RESERVATION ----------------
    static class Reservation {
        private final String reservationId;
        private final String guestName;
        private final String roomType;

        public Reservation(String reservationId, String guestName, String roomType) {
            this.reservationId = reservationId;
            this.guestName = guestName;
            this.roomType = roomType;
        }

        public String getRoomType() {
            return roomType;
        }

        @Override
        public String toString() {
            return reservationId + " | " + guestName + " | " + roomType;
        }
    }

    // ---------------- INVENTORY ----------------
    static class InventoryService {

        private final Map<String, Integer> availability = new HashMap<>();

        public InventoryService() {
            availability.put("Single Room", 1);
            availability.put("Double Room", 1);
            availability.put("Suite Room", 0); // intentionally unavailable
        }

        public boolean isValidRoomType(String roomType) {
            return availability.containsKey(roomType);
        }

        public boolean isAvailable(String roomType) {
            return availability.getOrDefault(roomType, 0) > 0;
        }

        public void decrement(String roomType) {
            availability.put(roomType, availability.get(roomType) - 1);
        }

        public void showInventory() {
            System.out.println("\n--- Inventory State ---");
            for (Map.Entry<String, Integer> e : availability.entrySet()) {
                System.out.println(e.getKey() + " → " + e.getValue());
            }
        }
    }

    // ---------------- VALIDATOR ----------------
    static class BookingValidator {

        private final InventoryService inventory;

        public BookingValidator(InventoryService inventory) {
            this.inventory = inventory;
        }

        public void validate(Reservation r) throws InvalidBookingException {

            String roomType = r.getRoomType();

            // ---------------- VALID ROOM TYPE CHECK ----------------
            if (!inventory.isValidRoomType(roomType)) {
                throw new InvalidBookingException("Invalid room type: " + roomType);
            }

            // ---------------- AVAILABILITY CHECK ----------------
            if (!inventory.isAvailable(roomType)) {
                throw new InvalidBookingException("No availability for: " + roomType);
            }

            // ---------------- ADDITIONAL RULE EXAMPLE ----------------
            if (roomType.equals("Suite Room")) {
                throw new InvalidBookingException("Suite Room bookings are temporarily closed.");
            }
        }
    }

    // ---------------- BOOKING SERVICE ----------------
    static class BookingService {

        private final InventoryService inventory;
        private final BookingValidator validator;

        public BookingService(InventoryService inventory, BookingValidator validator) {
            this.inventory = inventory;
            this.validator = validator;
        }

        public void processBooking(Reservation r) {

            System.out.println("\nProcessing: " + r);

            try {

                // ---------------- FAIL-FAST VALIDATION ----------------
                validator.validate(r);

                // ---------------- SAFE STATE UPDATE ----------------
                inventory.decrement(r.getRoomType());

                System.out.println("✔ Booking Confirmed: " + r);

            } catch (InvalidBookingException e) {

                // ---------------- GRACEFUL FAILURE ----------------
                System.out.println("❌ Booking Failed: " + e.getMessage());
            }
        }
    }

    // ---------------- MAIN METHOD ----------------
    public static void main(String[] args) {

        System.out.println("=== Hotel Booking System v1.0 ===");

        InventoryService inventory = new InventoryService();
        BookingValidator validator = new BookingValidator(inventory);
        BookingService bookingService = new BookingService(inventory, validator);

        // ---------------- TEST BOOKINGS ----------------
        List<Reservation> requests = Arrays.asList(
                new Reservation("R101", "Alice", "Single Room"),
                new Reservation("R102", "Bob", "Suite Room"),     // blocked rule
                new Reservation("R103", "Charlie", "Double Room"), // valid
                new Reservation("R104", "David", "Penthouse")      // invalid type
        );

        // ---------------- PROCESS ----------------
        for (Reservation r : requests) {
            bookingService.processBooking(r);
        }

        inventory.showInventory();

        System.out.println("\nSystem remains stable after validation failures.");
        System.out.println("Application terminated safely.");
    }
}