import java.util.*;

/**
 * UC8: Hotel Booking System
 * Demonstrates booking history tracking and reporting
 * without modifying core booking logic.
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

    // ---------------- BOOKING HISTORY ----------------
    static class BookingHistory {

        // Ordered storage of confirmed bookings
        private final List<Reservation> history = new ArrayList<>();

        // Add confirmed booking
        public void addBooking(Reservation reservation) {
            history.add(reservation);
            System.out.println("Added to history: " + reservation);
        }

        // Retrieve full history (read-only view)
        public List<Reservation> getAllBookings() {
            return Collections.unmodifiableList(history);
        }

        public boolean isEmpty() {
            return history.isEmpty();
        }
    }

    // ---------------- REPORT SERVICE ----------------
    static class BookingReportService {

        private final BookingHistory history;

        public BookingReportService(BookingHistory history) {
            this.history = history;
        }

        // Simple report: total bookings + breakdown
        public void generateReport() {

            System.out.println("\n--- Booking Report ---");

            if (history.isEmpty()) {
                System.out.println("No bookings available.");
                return;
            }

            List<Reservation> bookings = history.getAllBookings();

            System.out.println("Total Confirmed Bookings: " + bookings.size());

            System.out.println("\nDetailed Records:");

            for (Reservation r : bookings) {
                System.out.println(" - " + r);
            }

            // Optional grouping summary
            Map<String, Integer> roomTypeCount = new HashMap<>();

            for (Reservation r : bookings) {
                roomTypeCount.put(
                        r.roomType,
                        roomTypeCount.getOrDefault(r.roomType, 0) + 1
                );
            }

            System.out.println("\nRoom Type Summary:");
            for (Map.Entry<String, Integer> entry : roomTypeCount.entrySet()) {
                System.out.println(entry.getKey() + " → " + entry.getValue());
            }
        }
    }

    // ---------------- MAIN METHOD ----------------
    public static void main(String[] args) {

        System.out.println("=== Hotel Booking System v1.0 ===");

        // ---------------- HISTORY STORAGE ----------------
        BookingHistory history = new BookingHistory();

        // ---------------- SIMULATED CONFIRMED BOOKINGS ----------------
        System.out.println("\nConfirming bookings...\n");

        Reservation r1 = new Reservation("R101", "Alice", "Single Room");
        Reservation r2 = new Reservation("R102", "Bob", "Suite Room");
        Reservation r3 = new Reservation("R103", "Charlie", "Single Room");
        Reservation r4 = new Reservation("R104", "David", "Double Room");

        // Add to history (simulating UC6 confirmed bookings)
        history.addBooking(r1);
        history.addBooking(r2);
        history.addBooking(r3);
        history.addBooking(r4);

        // ---------------- REPORT GENERATION ----------------
        BookingReportService reportService = new BookingReportService(history);

        // Admin requests report
        reportService.generateReport();

        System.out.println("\nHistory remains unchanged (read-only reporting).");
        System.out.println("Application terminated safely.");
    }
}