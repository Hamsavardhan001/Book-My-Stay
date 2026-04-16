import java.util.*;

/**
 * UC7: Hotel Booking System
 * Demonstrates add-on services attached to reservations
 * using Map + List (one-to-many relationship).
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

        @Override
        public String toString() {
            return reservationId + " | " + guestName + " | " + roomType;
        }
    }

    // ---------------- ADD-ON SERVICE ----------------
    static class AddOnService {
        private final String name;
        private final double cost;

        public AddOnService(String name, double cost) {
            this.name = name;
            this.cost = cost;
        }

        public double getCost() {
            return cost;
        }

        @Override
        public String toString() {
            return name + " (₹" + cost + ")";
        }
    }

    // ---------------- ADD-ON SERVICE MANAGER ----------------
    static class AddOnServiceManager {

        // One reservation → multiple services
        private final Map<String, List<AddOnService>> serviceMap = new HashMap<>();

        // Attach service to reservation
        public void addService(String reservationId, AddOnService service) {

            serviceMap.putIfAbsent(reservationId, new ArrayList<>());
            serviceMap.get(reservationId).add(service);

            System.out.println("Added service: " + service + " → Reservation " + reservationId);
        }

        // Calculate total cost for a reservation
        public double calculateTotalCost(String reservationId) {

            List<AddOnService> services = serviceMap.get(reservationId);

            if (services == null) return 0.0;

            double total = 0.0;

            for (AddOnService s : services) {
                total += s.getCost();
            }

            return total;
        }

        // Display services
        public void showServices() {

            System.out.println("\n--- Add-On Services Summary ---");

            for (Map.Entry<String, List<AddOnService>> entry : serviceMap.entrySet()) {

                System.out.println("Reservation ID: " + entry.getKey());

                for (AddOnService s : entry.getValue()) {
                    System.out.println("   - " + s);
                }

                System.out.println("   Total Cost: ₹" + calculateTotalCost(entry.getKey()));
            }
        }
    }

    // ---------------- MAIN METHOD ----------------
    public static void main(String[] args) {

        System.out.println("=== Hotel Booking System v1.0 ===");

        // ---------------- RESERVATIONS ----------------
        Reservation r1 = new Reservation("R101", "Alice", "Single Room");
        Reservation r2 = new Reservation("R102", "Bob", "Suite Room");

        // ---------------- ADD-ON MANAGER ----------------
        AddOnServiceManager manager = new AddOnServiceManager();

        // ---------------- AVAILABLE SERVICES ----------------
        AddOnService breakfast = new AddOnService("Breakfast", 300);
        AddOnService spa = new AddOnService("Spa", 1200);
        AddOnService airportPickup = new AddOnService("Airport Pickup", 800);

        // ---------------- GUEST SELECTION ----------------
        System.out.println("\nGuests selecting add-on services...\n");

        manager.addService(r1.getReservationId(), breakfast);
        manager.addService(r1.getReservationId(), spa);

        manager.addService(r2.getReservationId(), breakfast);
        manager.addService(r2.getReservationId(), airportPickup);

        // ---------------- DISPLAY SUMMARY ----------------
        manager.showServices();

        System.out.println("\nCore booking and inventory remain unchanged.");
        System.out.println("Application terminated safely.");
    }
}