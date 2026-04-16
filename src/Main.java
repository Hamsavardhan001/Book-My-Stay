import java.util.*;

/**
 * Hotel Booking System v1.0
 *
 * This class represents the entry point of the Hotel Booking application.
 * It demonstrates application startup flow, JVM execution, and console output.
 *
 * @author Hotel Booking Team
 * @version 1.0
 */
public class HotelBookingApp {

    /**
     * Entry point of the application.
     * JVM starts execution from this method.
     *
     * @param args command-line arguments (not used in this use case)
     */
    public static void main(String[] args) {

        // ---------------- APPLICATION STARTUP ----------------
        System.out.println("======================================");
        System.out.println("   Welcome to Hotel Booking System    ");
        System.out.println("======================================");

        // Application metadata
        String appName = "Hotel Booking System";
        String version = "v1.0";

        System.out.println("\nApplication: " + appName);
        System.out.println("Version    : " + version);

        // ---------------- FLOW COMPLETION ----------------
        System.out.println("\nSystem initialized successfully.");
        System.out.println("Application terminated.");
    }
}