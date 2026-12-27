package Hotelapp;

class StandardRoom extends Room {
    public StandardRoom(String roomNumber, double basePrice) {
        super(roomNumber, basePrice);
    }

    @Override
    public double calculatePrice(int nights) {
        return basePrice * nights;
    }

    @Override
    public String getRoomType() { return "Standard"; }

    @Override
    public String getDetails() { return "Phòng tiêu chuẩn"; }

    @Override
    public String toString() {
        return "StandardRoom[" + roomNumber + ", " + basePrice + "]";
    }
}
