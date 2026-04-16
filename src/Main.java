import java.util.*;

/**
 * UC10: Hotel Booking System
 * Demonstrates safe cancellation using Stack-based rollback,
 * inventory restoration, and history update consistency.
 */
public class HotelBookingApp {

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

        public String getReservationId() {
            return reservationId;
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
            availability.put("Single Room", 0);
            availability.put("Double Room", 0);
            availability.put("Suite Room", 0);
        }

        public void increment(String roomType) {
            availability.put(roomType, availability.getOrDefault(roomType, 0) + 1);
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

    // ---------------- BOOKING HISTORY ----------------
    static class BookingHistory {

        private final List<Reservation> history = new ArrayList<>();

        public void add(Reservation r) {
            history.add(r);
        }

        public boolean exists(String reservationId) {
            return history.stream()
                    .anyMatch(r -> r.getReservationId().equals(reservationId));
        }

        public Reservation get(String reservationId) {
            for (Reservation r : history) {
                if (r.getReservationId().equals(reservationId)) {
                    return r;
                }
            }
            return null;
        }

        public void remove(String reservationId) {
            history.removeIf(r -> r.getReservationId().equals(reservationId));
        }

        public void showHistory() {
            System.out.println("\n--- Booking History ---");
            for (Reservation r : history) {
                System.out.println(r);
            }
        }
    }

    // ---------------- CANCELLATION SERVICE ----------------
    static class CancellationService {

        private final InventoryService inventory;
        private final BookingHistory history;

        // LIFO rollback tracking
        private final Stack<String> releasedRoomStack = new Stack<>();

        public CancellationService(InventoryService inventory, BookingHistory history) {
            this.inventory = inventory;
            this.history = history;
        }

        public void cancel(String reservationId) {

            System.out.println("\nProcessing cancellation: " + reservationId);

            // ---------------- VALIDATION ----------------
            if (!history.exists(reservationId)) {
                System.out.println("❌ Cancellation Failed: Reservation does not exist.");
                return;
            }

            Reservation r = history.get(reservationId);

            if (r == null) {
                System.out.println("❌ Cancellation Failed: Invalid reservation reference.");
                return;
            }

            String roomType = r.getRoomType();

            // ---------------- ROLLBACK TRACKING ----------------
            releasedRoomStack.push(roomType);

            // ---------------- INVENTORY RESTORE ----------------
            inventory.increment(roomType);

            // ---------------- HISTORY UPDATE ----------------
            history.remove(reservationId);

            // ---------------- LIFO LOGIC DEMONSTRATION ----------------
            String released = releasedRoomStack.pop();
            System.out.println("↩ Room released (rollback LIFO): " + released);

            System.out.println("✔ Cancellation successful for: " + reservationId);
        }
    }

    // ---------------- MAIN METHOD ----------------
    public static void main(String[] args) {

        System.out.println("=== Hotel Booking System v1.0 ===");

        InventoryService inventory = new InventoryService();
        BookingHistory history = new BookingHistory();
        CancellationService cancellationService = new CancellationService(inventory, history);

        // ---------------- SIMULATED BOOKINGS ----------------
        Reservation r1 = new Reservation("R101", "Alice", "Single Room");
        Reservation r2 = new Reservation("R102", "Bob", "Double Room");
        Reservation r3 = new Reservation("R103", "Charlie", "Suite Room");

        history.add(r1);
        history.add(r2);
        history.add(r3);

        inventory.increment("Single Room");
        inventory.increment("Double Room");
        inventory.increment("Suite Room");

        System.out.println("\nInitial state loaded.");

        history.showHistory();
        inventory.showInventory();

        // ---------------- CANCELLATIONS ----------------
        cancellationService.cancel("R102");
        cancellationService.cancel("R999"); // invalid case
        cancellationService.cancel("R101");

        // ---------------- FINAL STATE ----------------
        history.showHistory();
        inventory.showInventory();

        System.out.println("\nSystem restored safely after cancellations.");
        System.out.println("Application terminated safely.");
    }
}