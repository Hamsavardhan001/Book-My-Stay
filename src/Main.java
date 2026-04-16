import java.util.*;

/**
 * UC11: Hotel Booking System
 * Demonstrates concurrency, race conditions,
 * and synchronization for thread-safe booking.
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

        public String getRoomType() {
            return roomType;
        }

        @Override
        public String toString() {
            return reservationId + " | " + guestName + " | " + roomType;
        }
    }

    // ---------------- SHARED INVENTORY (CRITICAL RESOURCE) ----------------
    static class InventoryService {

        private final Map<String, Integer> availability = new HashMap<>();

        public InventoryService() {
            availability.put("Single Room", 2);
            availability.put("Double Room", 2);
        }

        // ---------------- CRITICAL SECTION ----------------
        public synchronized boolean bookRoom(String roomType) {

            Integer count = availability.get(roomType);

            if (count == null || count <= 0) {
                return false;
            }

            // simulate processing delay (increases race condition visibility if not synchronized)
            try {
                Thread.sleep(50);
            } catch (InterruptedException ignored) {}

            availability.put(roomType, count - 1);

            return true;
        }

        public void showInventory() {
            System.out.println("\n--- Final Inventory ---");
            for (Map.Entry<String, Integer> e : availability.entrySet()) {
                System.out.println(e.getKey() + " → " + e.getValue());
            }
        }
    }

    // ---------------- BOOKING WORKER THREAD ----------------
    static class BookingWorker extends Thread {

        private final Queue<Reservation> queue;
        private final InventoryService inventory;
        private final List<String> confirmations;

        public BookingWorker(Queue<Reservation> queue,
                             InventoryService inventory,
                             List<String> confirmations) {
            this.queue = queue;
            this.inventory = inventory;
            this.confirmations = confirmations;
        }

        @Override
        public void run() {

            while (true) {

                Reservation r;

                // ---------------- SYNCHRONIZED QUEUE ACCESS ----------------
                synchronized (queue) {
                    if (queue.isEmpty()) return;
                    r = queue.poll();
                }

                System.out.println(Thread.currentThread().getName()
                        + " processing " + r);

                boolean success = inventory.bookRoom(r.getRoomType());

                if (success) {
                    synchronized (confirmations) {
                        confirmations.add("✔ Confirmed: " + r);
                    }
                } else {
                    synchronized (confirmations) {
                        confirmations.add("❌ Failed: " + r);
                    }
                }
            }
        }
    }

    // ---------------- MAIN METHOD ----------------
    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Hotel Booking System v1.0 ===");

        // ---------------- SHARED QUEUE ----------------
        Queue<Reservation> queue = new LinkedList<>();

        queue.add(new Reservation("R101", "Alice", "Single Room"));
        queue.add(new Reservation("R102", "Bob", "Single Room"));
        queue.add(new Reservation("R103", "Charlie", "Double Room"));
        queue.add(new Reservation("R104", "David", "Single Room"));
        queue.add(new Reservation("R105", "Eve", "Double Room"));

        // ---------------- SHARED RESOURCES ----------------
        InventoryService inventory = new InventoryService();
        List<String> confirmations = new ArrayList<>();

        // ---------------- MULTIPLE THREADS ----------------
        Thread t1 = new BookingWorker(queue, inventory, confirmations);
        Thread t2 = new BookingWorker(queue, inventory, confirmations);

        t1.setName("Worker-1");
        t2.setName("Worker-2");

        // ---------------- START CONCURRENT EXECUTION ----------------
        t1.start();
        t2.start();

        t1.join();
        t2.join();

        // ---------------- RESULTS ----------------
        System.out.println("\n--- Booking Results ---");
        for (String c : confirmations) {
            System.out.println(c);
        }

        inventory.showInventory();

        System.out.println("\nSystem completed safely under concurrency.");
        System.out.println("Application terminated.");
    }
}