package Hotelapp;

import java.util.ArrayList;
import java.util.List;

public class HotelManager {
    private List<Room> rooms = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();

    public HotelManager() {
        rooms.add(new StandardRoom("101", 500000));
        rooms.add(new StandardRoom("102", 500000));
        rooms.add(new DeluxeRoom("201", 800000, true));
        rooms.add(new DeluxeRoom("202", 800000, false));
        rooms.add(new SuiteRoom("301", 1500000, 300000));
    }

    public List<Room> getRooms() { return rooms; }
    public List<Booking> getBookings() { return bookings; }

    public Room findRoom(String roomNumber) {
        for (Room r : rooms) {
            if (r.getRoomNumber().equalsIgnoreCase(roomNumber)) return r;
        }
        return null;
    }

    public boolean addRoom(Room room) {
        if (findRoom(room.getRoomNumber()) != null) return false;
        rooms.add(room);
        return true;
    }

    public void removeRoom(Room room) {
        rooms.remove(room);
    }

    public boolean bookRoom(String roomNumber, Customer customer, int nights) {
        Room r = findRoom(roomNumber);
        if (r != null && r.book()) {
            bookings.add(new Booking(customer, r, nights));
            return true;
        }
        return false;
    }

    public boolean checkOutRoom(String roomNumber) {
        Room r = findRoom(roomNumber);
        return r != null && r.checkOut();
    }

    public double getTotalRevenue() {
        double total = 0;
        for (Booking b : bookings) {
            total += b.calculateTotal();
        }
        return total;
    }

    public List<Room> filterRooms(String type) {
        if (type == null || type.equals("Tất cả")) return new ArrayList<>(rooms);
        List<Room> result = new ArrayList<>();
        for (Room r : rooms) {
            if (r.getRoomType().equals(type)) result.add(r);
        }
        return result;
    }
}
