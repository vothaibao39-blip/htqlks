package Hotelapp;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Booking {
    private static int nextId = 1;
    private int bookingId;
    private Customer customer;
    private Room room;
    private int nights;
    private String timestamp;

    public Booking(Customer customer, Room room, int nights) {
        this.bookingId = nextId++;
        this.customer = customer;
        this.room = room;
        this.nights = nights;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }

    public int getBookingId() { return bookingId; }
    public Customer getCustomer() { return customer; }
    public Room getRoom() { return room; }
    public int getNights() { return nights; }
    public String getTimestamp() { return timestamp; }

    public double calculateTotal() {
        return room.calculatePrice(nights);
    }
}
