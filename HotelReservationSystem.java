import java.util.*;

class Room {
    private String roomNumber;
    private String roomType;
    private double pricePerNight;
    private boolean isAvailable;
    private int maxOccupancy;

    public Room(String roomNumber, String roomType, double pricePerNight, int maxOccupancy) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.pricePerNight = pricePerNight;
        this.isAvailable = true;
        this.maxOccupancy = maxOccupancy;
    }

    public String getRoomNumber() { return roomNumber; }
    public String getRoomType() { return roomType; }
    public double getPricePerNight() { return pricePerNight; }
    public boolean isAvailable() { return isAvailable; }
    public int getMaxOccupancy() { return maxOccupancy; }

    public void setAvailable(boolean available) { this.isAvailable = available; }

    @Override
    public String toString() {
        return "Room " + roomNumber + " | " + roomType + " | $" + pricePerNight + "/night | " +
               (isAvailable ? "Available" : "Occupied") + " | Max Occupancy: " + maxOccupancy;
    }
}

class Guest {
    private String guestId;
    private String guestName;
    private String phoneNumber;
    private String email;
    private List<String> bookingHistory;

    public Guest(String guestId, String guestName, String phoneNumber, String email) {
        this.guestId = guestId;
        this.guestName = guestName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.bookingHistory = new ArrayList<>();
    }

    public String getGuestId() { return guestId; }
    public String getGuestName() { return guestName; }
    public void addBookingHistory(String bookingId) { bookingHistory.add(bookingId); }

    @Override
    public String toString() {
        return guestName + " | Phone: " + phoneNumber + " | Email: " + email;
    }
}

class Booking {
    private String bookingId;
    private Guest guest;
    private Room room;
    private String checkInDate;
    private String checkOutDate;
    private double totalAmount;

    private static int totalBookings = 0;
    private static double hotelRevenue = 0.0;
    private static String hotelName = "DreamStay Hotel";

    public Booking(String bookingId, Guest guest, Room room, String checkInDate, String checkOutDate, int nights) {
        this.bookingId = bookingId;
        this.guest = guest;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalAmount = nights * room.getPricePerNight();
        totalBookings++;
        hotelRevenue += totalAmount;
        guest.addBookingHistory(bookingId);
        room.setAvailable(false);
    }

    public static int getTotalBookings() { return totalBookings; }
    public static double getTotalRevenue() { return hotelRevenue; }
    public static String getHotelName() { return hotelName; }

    public String getBookingId() { return bookingId; }
    public Room getRoom() { return room; }
    public double getTotalAmount() { return totalAmount; }

    public void cancelReservation() {
        room.setAvailable(true);
        hotelRevenue -= totalAmount;
        totalBookings--;
    }

    @Override
    public String toString() {
        return "Booking ID: " + bookingId + " | Guest: " + guest.getGuestName() + " | Room: " + room.getRoomNumber() +
               " | " + checkInDate + " to " + checkOutDate + " | Total: $" + totalAmount;
    }
}

class HotelSystem {
    private List<Room> rooms;
    private List<Guest> guests;
    private List<Booking> bookings;

    public HotelSystem() {
        rooms = new ArrayList<>();
        guests = new ArrayList<>();
        bookings = new ArrayList<>();
    }

    public void addRoom(Room room) { rooms.add(room); }
    public void addGuest(Guest guest) { guests.add(guest); }

    public void displayRooms() {
        System.out.println("\n--- Room List ---");
        for (Room r : rooms) System.out.println(r);
    }

    public Room checkAvailability(String roomType) {
        for (Room r : rooms) {
            if (r.isAvailable() && r.getRoomType().equalsIgnoreCase(roomType)) {
                return r;
            }
        }
        return null;
    }

    public Booking makeReservation(String bookingId, Guest guest, String roomType, String checkIn, String checkOut, int nights) {
        Room availableRoom = checkAvailability(roomType);
        if (availableRoom != null) {
            Booking booking = new Booking(bookingId, guest, availableRoom, checkIn, checkOut, nights);
            bookings.add(booking);
            System.out.println("Reservation successful: " + booking);
            return booking;
        } else {
            System.out.println("No available rooms of type " + roomType);
            return null;
        }
    }

    public void cancelReservation(String bookingId) {
        for (Booking b : bookings) {
            if (b.getBookingId().equals(bookingId)) {
                b.cancelReservation();
                bookings.remove(b);
                System.out.println("Booking " + bookingId + " cancelled.");
                return;
            }
        }
        System.out.println("Booking not found.");
    }

    public static double getOccupancyRate(List<Room> rooms) {
        int occupied = 0;
        for (Room r : rooms) if (!r.isAvailable()) occupied++;
        return (occupied * 100.0) / rooms.size();
    }

    public static String getMostPopularRoomType(List<Booking> bookings) {
        Map<String, Integer> counter = new HashMap<>();
        for (Booking b : bookings) {
            String type = b.getRoom().getRoomType();
            counter.put(type, counter.getOrDefault(type, 0) + 1);
        }
        String mostPopular = "None";
        int max = 0;
        for (String type : counter.keySet()) {
            if (counter.get(type) > max) {
                max = counter.get(type);
                mostPopular = type;
            }
        }
        return mostPopular;
    }

    public void generateReport() {
        System.out.println("\n=== Hotel Report ===");
        System.out.println("Hotel: " + Booking.getHotelName());
        System.out.println("Total Bookings: " + Booking.getTotalBookings());
        System.out.println("Total Revenue: $" + Booking.getTotalRevenue());
        System.out.println("Occupancy Rate: " + getOccupancyRate(rooms) + "%");
        System.out.println("Most Popular Room Type: " + getMostPopularRoomType(bookings));
    }
}

public class HotelReservationSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        HotelSystem hotel = new HotelSystem();

        hotel.addRoom(new Room("101", "Single", 2000, 1));
        hotel.addRoom(new Room("102", "Double", 3500, 2));
        hotel.addRoom(new Room("103", "Suite", 6000, 4));
        hotel.addRoom(new Room("104", "Single", 2000, 1));
        hotel.addRoom(new Room("105", "Double", 3500, 2));

        Guest g1 = new Guest("G001", "Alice", "9999999999", "alice@mail.com");
        Guest g2 = new Guest("G002", "Bob", "8888888888", "bob@mail.com");
        hotel.addGuest(g1);
        hotel.addGuest(g2);

        int choice;
        do {
            System.out.println("\n=== Hotel Reservation Menu ===");
            System.out.println("1. View Rooms");
            System.out.println("2. Make Reservation");
            System.out.println("3. Cancel Reservation");
            System.out.println("4. Generate Report");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    hotel.displayRooms();
                    break;

                case 2:
                    System.out.print("Enter Booking ID: ");
                    String bid = sc.nextLine();
                    System.out.print("Enter Guest ID (G001/G002): ");
                    String gid = sc.nextLine();
                    Guest guest = gid.equals("G001") ? g1 : g2;
                    System.out.print("Enter Room Type (Single/Double/Suite): ");
                    String type = sc.nextLine();
                    System.out.print("Enter Check-in Date: ");
                    String in = sc.nextLine();
                    System.out.print("Enter Check-out Date: ");
                    String out = sc.nextLine();
                    System.out.print("Enter Number of Nights: ");
                    int nights = sc.nextInt();
                    sc.nextLine();
                    hotel.makeReservation(bid, guest, type, in, out, nights);
                    break;

                case 3:
                    System.out.print("Enter Booking ID to cancel: ");
                    String cancelId = sc.nextLine();
                    hotel.cancelReservation(cancelId);
                    break;

                case 4:
                    hotel.generateReport();
                    break;

                case 5:
                    System.out.println("Exiting... Goodbye!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        } while (choice != 5);

        sc.close();
    }
}
