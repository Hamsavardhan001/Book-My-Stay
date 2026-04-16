import java.util.*;

/**
 * UC5: Hotel Booking System
 * Demonstrates FIFO booking request handling using Queue.
 */
public class HotelBookingApp {

    // ---------------- DOMAIN: RESERVATION ----------------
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
            return guestName + " requested " + roomType;
        }
    }

    // ---------------- BOOKING REQUEST QUEUE ----------------
    static class BookingRequestQueue {

        private final Queue<Reservation> queue = new LinkedList<>();

        // Add request (FIFO order preserved automatically)
        public void addRequest(Reservation reservation) {
            queue.offer(reservation);
            System.out.println("Request added: " + reservation);
        }

        // View all pending requests (no removal)
        public void showPendingRequests() {

            System.out.println("\n--- Pending Booking Requests (FIFO Order) ---");

            if (queue.isEmpty()) {
                System.out.println("No pending requests.");
                return;
            }

            for (Reservation r : queue) {
                System.out.println(r);
            }
        }

        // For future UC (NOT used here - no processing yet)
        public Queue<Reservation> getQueue() {
            return queue;
        }
    }

    // ---------------- MAIN METHOD ----------------
    public static void main(String[] args) {

        System.out.println("=== Hotel Booking System v1.0 ===");

        // ---------------- BOOKING QUEUE INIT ----------------
        BookingRequestQueue requestQueue = new BookingRequestQueue();

        // ---------------- GUEST REQUESTS ----------------
        System.out.println("\nGuests submitting booking requests...\n");

        requestQueue.addRequest(new Reservation("Alice", "Single Room"));
        requestQueue.addRequest(new Reservation("Bob", "Suite Room"));
        requestQueue.addRequest(new Reservation("Charlie", "Double Room"));
        requestQueue.addRequest(new Reservation("David", "Single Room"));

        // ---------------- DISPLAY QUEUE STATE ----------------
        requestQueue.showPendingRequests();

        System.out.println("\nNo inventory updates performed.");
        System.out.println("Requests are waiting for allocation system.");
        System.out.println("Application terminated.");
    }
}