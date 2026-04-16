import java.util.*;

/**
 * UC6: Hotel Booking System
 * Demonstrates safe booking confirmation with FIFO queue processing,
 * unique room allocation, and inventory synchronization.
 */
public class HotelBookingApp {

    // ---------------- RESERVATION ----------------
    static class Reservation {
        private final String guestName;
        private final String roomType;

        public Reservation(String guestName, String roomType) {
            this.guestName = guestName;
            this.roomType = roomType;
        }

        public String getGuestName() {
            return guestName;
        }

        public String getRoomType() {
            return roomType;
        }

        @Override
        public String toString() {
            return guestName + " → " + roomType;
        }
    }

    // ---------------- INVENTORY SERVICE ----------------
    static class InventoryService {

        private final Map<String, Integer> availability = new HashMap<>();

        public InventoryService() {
            availability.put("Single Room", 2);
            availability.put("Double Room", 2);
            availability.put("Suite Room", 1);
        }

        public boolean isAvailable(String roomType) {
            return availability.getOrDefault(roomType, 0) > 0;
        }

        public void decrement(String roomType) {
            availability.put(roomType, availability.get(roomType) - 1);
        }

        public void showInventory() {
            System.out.println("\n--- Current Inventory ---");
            for (Map.Entry<String, Integer> entry : availability.entrySet()) {
                System.out.println(entry.getKey() + " → " + entry.getValue());
            }
        }
    }

    // ---------------- BOOKING SERVICE ----------------
    static class BookingService {

        private final Queue<Reservation> queue;
        private final InventoryService inventory;

        // Prevent duplicate room allocation
        private final Map<String, Set<String>> allocatedRooms = new HashMap<>();

        public BookingService(Queue<Reservation> queue, InventoryService inventory) {
            this.queue = queue;
            this.inventory = inventory;
        }

        // Generate unique room ID
        private String generateRoomId(String roomType, int index) {
            return roomType.substring(0, 2).toUpperCase() + "-" + (100 + index);
        }

        // Process bookings in FIFO order
        public void processBookings() {

            System.out.println("\n--- Processing Bookings (FIFO) ---");

            int counter = 1;

            while (!queue.isEmpty()) {

                Reservation r = queue.poll();

                System.out.println("\nProcessing: " + r);

                String roomType = r.getRoomType();

                // ---------------- AVAILABILITY CHECK ----------------
                if (!inventory.isAvailable(roomType)) {
                    System.out.println("❌ No availability for " + roomType);
                    continue;
                }

                // ---------------- UNIQUE ROOM ID GENERATION ----------------
                String roomId = generateRoomId(roomType, counter);

                allocatedRooms.putIfAbsent(roomType, new HashSet<>());

                Set<String> assigned = allocatedRooms.get(roomType);

                // Ensure uniqueness
                while (assigned.contains(roomId)) {
                    counter++;
                    roomId = generateRoomId(roomType, counter);
                }

                assigned.add(roomId);

                // ---------------- INVENTORY UPDATE ----------------
                inventory.decrement(roomType);

                // ---------------- CONFIRMATION ----------------
                System.out.println("✔ Booking Confirmed for " + r.getGuestName());
                System.out.println("Assigned Room ID: " + roomId);

                counter++;
            }
        }

        public void showAllocatedRooms() {

            System.out.println("\n--- Allocated Rooms ---");

            for (Map.Entry<String, Set<String>> entry : allocatedRooms.entrySet()) {
                System.out.println(entry.getKey() + " → " + entry.getValue());
            }
        }
    }

    // ---------------- MAIN METHOD ----------------
    public static void main(String[] args) {

        System.out.println("=== Hotel Booking System v1.0 ===");

        // ---------------- INVENTORY ----------------
        InventoryService inventory = new InventoryService();

        // ---------------- REQUEST QUEUE ----------------
        Queue<Reservation> queue = new LinkedList<>();

        queue.add(new Reservation("Alice", "Single Room"));
        queue.add(new Reservation("Bob", "Suite Room"));
        queue.add(new Reservation("Charlie", "Single Room"));
        queue.add(new Reservation("David", "Double Room"));
        queue.add(new Reservation("Eve", "Single Room"));

        // ---------------- BOOKING SERVICE ----------------
        BookingService bookingService = new BookingService(queue, inventory);

        // Show initial state
        inventory.showInventory();

        // Process bookings
        bookingService.processBookings();

        // Final state
        inventory.showInventory();
        bookingService.showAllocatedRooms();

        System.out.println("\nApplication terminated safely.");
    }
}