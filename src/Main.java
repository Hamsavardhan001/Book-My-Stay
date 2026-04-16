import java.io.*;
import java.util.*;

/**
 * UC12: Hotel Booking System
 * Demonstrates persistence using serialization + recovery on restart.
 */
public class HotelBookingApp {

    // ---------------- RESERVATION ----------------
    static class Reservation implements Serializable {
        private static final long serialVersionUID = 1L;

        String reservationId;
        String guestName;
        String roomType;

        public Reservation(String reservationId, String guestName, String roomType) {
            this.reservationId = reservationId;
            this.guestName = guestName;
            this.roomType = roomType;
        }

        @Override
        public String toString() {
            return reservationId + " | " + guestName + " | " + roomType;
        }
    }

    // ---------------- SYSTEM STATE ----------------
    static class SystemState implements Serializable {
        private static final long serialVersionUID = 1L;

        Map<String, Integer> inventory = new HashMap<>();
        List<Reservation> bookings = new ArrayList<>();
    }

    // ---------------- PERSISTENCE SERVICE ----------------
    static class PersistenceService {

        private static final String FILE_NAME = "hotel_state.dat";

        // SAVE STATE (SERIALIZATION)
        public void save(SystemState state) {
            try (ObjectOutputStream out = new ObjectOutputStream(
                    new FileOutputStream(FILE_NAME))) {

                out.writeObject(state);
                System.out.println("✔ System state saved successfully.");

            } catch (IOException e) {
                System.out.println("❌ Failed to save state: " + e.getMessage());
            }
        }

        // LOAD STATE (DESERIALIZATION)
        public SystemState load() {

            File file = new File(FILE_NAME);

            if (!file.exists()) {
                System.out.println("⚠ No previous state found. Starting fresh system.");
                return createDefaultState();
            }

            try (ObjectInputStream in = new ObjectInputStream(
                    new FileInputStream(file))) {

                SystemState state = (SystemState) in.readObject();
                System.out.println("✔ System state restored successfully.");
                return state;

            } catch (Exception e) {
                System.out.println("❌ Corrupted state detected. Starting fresh system.");
                return createDefaultState();
            }
        }

        private SystemState createDefaultState() {
            SystemState state = new SystemState();
            state.inventory.put("Single Room", 3);
            state.inventory.put("Double Room", 2);
            return state;
        }
    }

    // ---------------- MAIN APPLICATION ----------------
    public static void main(String[] args) {

        System.out.println("=== Hotel Booking System v1.0 ===");

        PersistenceService persistence = new PersistenceService();

        // ---------------- RESTORE STATE ----------------
        SystemState state = persistence.load();

        // ---------------- DEMO OPERATIONS ----------------
        System.out.println("\n--- Current Inventory ---");
        printInventory(state.inventory);

        System.out.println("\n--- Adding New Booking ---");

        Reservation r1 = new Reservation("R101", "Alice", "Single Room");

        if (state.inventory.getOrDefault(r1.roomType, 0) > 0) {

            state.bookings.add(r1);
            state.inventory.put(r1.roomType,
                    state.inventory.get(r1.roomType) - 1);

            System.out.println("✔ Booking confirmed: " + r1);

        } else {
            System.out.println("❌ Room not available for: " + r1.roomType);
        }

        // ---------------- DISPLAY STATE ----------------
        System.out.println("\n--- Updated Bookings ---");
        for (Reservation r : state.bookings) {
            System.out.println(r);
        }

        System.out.println("\n--- Updated Inventory ---");
        printInventory(state.inventory);

        // ---------------- SAVE STATE BEFORE EXIT ----------------
        persistence.save(state);

        System.out.println("\nSystem shutdown complete with persistence.");
    }

    // ---------------- UTILITY ----------------
    private static void printInventory(Map<String, Integer> inventory) {
        for (Map.Entry<String, Integer> e : inventory.entrySet()) {
            System.out.println(e.getKey() + " → " + e.getValue());
        }
    }
}