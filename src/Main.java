import java.util.*;

/**
 * UC3: Hotel Booking System
 * Demonstrates centralized inventory management using HashMap.
 */
public class HotelBookingApp {

    // ---------------- ROOM DOMAIN MODEL ----------------
    static abstract class Room {
        protected String roomType;
        protected int beds;
        protected double pricePerNight;

        public Room(String roomType, int beds, double pricePerNight) {
            this.roomType = roomType;
            this.beds = beds;
            this.pricePerNight = pricePerNight;
        }

        public void displayDetails() {
            System.out.println(roomType + " | Beds: " + beds + " | Price: " + pricePerNight);
        }

        public String getRoomType() {
            return roomType;
        }
    }

    static class SingleRoom extends Room {
        public SingleRoom() {
            super("Single Room", 1, 2500.0);
        }
    }

    static class DoubleRoom extends Room {
        public DoubleRoom() {
            super("Double Room", 2, 4000.0);
        }
    }

    static class SuiteRoom extends Room {
        public SuiteRoom() {
            super("Suite Room", 3, 8000.0);
        }
    }

    // ---------------- ROOM INVENTORY (UC3 CORE) ----------------
    static class RoomInventory {

        private final Map<String, Integer> availability = new HashMap<>();

        // Initialize inventory
        public RoomInventory() {
            availability.put("Single Room", 5);
            availability.put("Double Room", 3);
            availability.put("Suite Room", 2);
        }

        // Get availability
        public int getAvailability(String roomType) {
            return availability.getOrDefault(roomType, 0);
        }

        // Update availability (controlled access)
        public void updateAvailability(String roomType, int count) {
            availability.put(roomType, count);
        }

        // Display full inventory
        public void displayInventory() {
            System.out.println("\n--- Room Inventory ---");
            for (Map.Entry<String, Integer> entry : availability.entrySet()) {
                System.out.println(entry.getKey() + " → Available: " + entry.getValue());
            }
        }
    }

    // ---------------- MAIN METHOD ----------------
    public static void main(String[] args) {

        System.out.println("=== Hotel Booking System v1.0 ===");

        // ---------------- ROOM OBJECTS ----------------
        Room single = new SingleRoom();
        Room doubleRoom = new DoubleRoom();
        Room suite = new SuiteRoom();

        // Display room details
        System.out.println("\n--- Room Details ---");
        single.displayDetails();
        doubleRoom.displayDetails();
        suite.displayDetails();

        // ---------------- UC3: CENTRALIZED INVENTORY ----------------
        RoomInventory inventory = new RoomInventory();

        // Display initial inventory
        inventory.displayInventory();

        // ---------------- SIMULATE UPDATE ----------------
        System.out.println("\nUpdating inventory after booking...");
        inventory.updateAvailability("Single Room", 4);

        // Display updated inventory
        inventory.displayInventory();

        System.out.println("\nApplication terminated.");
    }
}