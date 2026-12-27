package Hotelapp;

public abstract class Room implements Bookable {
    protected String roomNumber;
    protected double basePrice;
    protected boolean occupied;

    public Room(String roomNumber, double basePrice) {
        this.roomNumber = roomNumber;
        this.basePrice = basePrice;
        this.occupied = false;
    }

    public String getRoomNumber() { return roomNumber; }
    public double getBasePrice() { return basePrice; }
    public void setBasePrice(double basePrice) { this.basePrice = basePrice; }

    @Override
    public boolean isAvailable() { return !occupied; }

    @Override
    public boolean book() {
        if (!occupied) {
            occupied = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean checkOut() {
        if (occupied) {
            occupied = false;
            return true;
        }
        return false;
    }

    public abstract double calculatePrice(int nights);
    public abstract String getRoomType();
    public abstract String getDetails();

    @Override
    public abstract String toString();
}
