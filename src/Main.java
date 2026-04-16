import java.util.*;

/**
 * UC4: Hotel Booking System
 * Demonstrates read-only search operations with separation of concerns.
 */
public class HotelBookingApp {

    // ---------------- DOMAIN MODEL ----------------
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

    // ---------------- INVENTORY (STATE HOLDER) ----------------
    static class RoomInventory {

        private final Map<String, Integer> availability = new HashMap<>();

        public RoomInventory() {
            availability.put("Single Room", 5);
            availability.put("Double Room", 0); // intentionally unavailable
            availability.put("Suite Room", 2);
        }

        public int getAvailability(String roomType) {
            return availability.getOrDefault(roomType, 0);
        }

        public Set<String> getAllRoomTypes() {
            return availability.keySet();
        }
    }

    // ---------------- SEARCH SERVICE (READ-ONLY) ----------------
    static class SearchService {

        private final RoomInventory inventory;
        private final Map<String, Room> roomCatalog;

        public SearchService(RoomInventory inventory, Map<String, Room> roomCatalog) {
            this.inventory = inventory;
            this.roomCatalog = roomCatalog;
        }

        // READ-ONLY SEARCH OPERATION
        public void searchAvailableRooms() {

            System.out.println("\n--- Available Room Search Results ---");

            boolean found = false;

            for (String roomType : inventory.getAllRoomTypes()) {

                int availability = inventory.getAvailability(roomType);

                // ---------------- DEFENSIVE FILTERING ----------------
                if (availability > 0 && roomCatalog.containsKey(roomType)) {

                    Room room = roomCatalog.get(roomType);

                    room.displayDetails();
                    System.out.println("Available: " + availability + "\n");

                    found = true;
                }
            }

            if (!found) {
                System.out.println("No rooms available.");
            }
        }
    }

    // ---------------- MAIN METHOD ----------------
    public static void main(String[] args) {

        System.out.println("=== Hotel Booking System v1.0 ===");

        // ---------------- ROOM CATALOG ----------------
        Map<String, Room> roomCatalog = new HashMap<>();
        roomCatalog.put("Single Room", new SingleRoom());
        roomCatalog.put("Double Room", new DoubleRoom());
        roomCatalog.put("Suite Room", new SuiteRoom());

        // ---------------- INVENTORY ----------------
        RoomInventory inventory = new RoomInventory();

        // ---------------- SEARCH SERVICE ----------------
        SearchService searchService = new SearchService(inventory, roomCatalog);

        // ---------------- GUEST SEARCH REQUEST ----------------
        System.out.println("\nGuest initiates room search...");
        searchService.searchAvailableRooms();

        System.out.println("\nSystem state remains unchanged.");
        System.out.println("Application terminated.");
    }
}