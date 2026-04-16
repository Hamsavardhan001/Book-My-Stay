import java.util.*;

/**
 * UC2: Hotel Booking System
 * Demonstrates abstraction, inheritance, and polymorphism
 * for modeling different room types.
 */
public class HotelBookingApp {

    // ---------------- ABSTRACT BASE CLASS ----------------
    static abstract class Room {
        protected String roomType;
        protected int beds;
        protected double pricePerNight;

        public Room(String roomType, int beds, double pricePerNight) {
            this.roomType = roomType;
            this.beds = beds;
            this.pricePerNight = pricePerNight;
        }

        public abstract void displayDetails();
    }

    // ---------------- SINGLE ROOM ----------------
    static class SingleRoom extends Room {

        public SingleRoom() {
            super("Single Room", 1, 2500.0);
        }

        @Override
        public void displayDetails() {
            System.out.println(roomType + " | Beds: " + beds + " | Price: " + pricePerNight);
        }
    }

    // ---------------- DOUBLE ROOM ----------------
    static class DoubleRoom extends Room {

        public DoubleRoom() {
            super("Double Room", 2, 4000.0);
        }

        @Override
        public void displayDetails() {
            System.out.println(roomType + " | Beds: " + beds + " | Price: " + pricePerNight);
        }
    }

    // ---------------- SUITE ROOM ----------------
    static class SuiteRoom extends Room {

        public SuiteRoom() {
            super("Suite Room", 3, 8000.0);
        }

        @Override
        public void displayDetails() {
            System.out.println(roomType + " | Beds: " + beds + " | Price: " + pricePerNight);
        }
    }

    // ---------------- MAIN METHOD ----------------
    public static void main(String[] args) {

        System.out.println("=== Hotel Booking System v1.0 ===\n");

        // ---------------- ROOM OBJECT CREATION ----------------
        Room single = new SingleRoom();
        Room doubleRoom = new DoubleRoom();
        Room suite = new SuiteRoom();

        // ---------------- STATIC AVAILABILITY VARIABLES ----------------
        int singleAvailable = 5;
        int doubleAvailable = 3;
        int suiteAvailable = 2;

        // ---------------- DISPLAY ROOM DETAILS ----------------
        System.out.println("--- Room Details ---");

        single.displayDetails();
        System.out.println("Available: " + singleAvailable + "\n");

        doubleRoom.displayDetails();
        System.out.println("Available: " + doubleAvailable + "\n");

        suite.displayDetails();
        System.out.println("Available: " + suiteAvailable + "\n");

        System.out.println("Application terminated.");
    }
}