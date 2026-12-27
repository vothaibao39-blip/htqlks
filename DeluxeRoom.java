package Hotelapp;

class DeluxeRoom extends Room {
    private boolean hasSeaView;

    public DeluxeRoom(String roomNumber, double basePrice, boolean hasSeaView) {
        super(roomNumber, basePrice);
        this.hasSeaView = hasSeaView;
    }

    public boolean isHasSeaView() { return hasSeaView; }
    public void setHasSeaView(boolean hasSeaView) { this.hasSeaView = hasSeaView; }

    @Override
    public double calculatePrice(int nights) {
        double surcharge = hasSeaView ? 200000 : 0;
        return (basePrice + surcharge) * nights;
    }

    @Override
    public String getRoomType() { return "Deluxe"; }

    @Override
    public String getDetails() { return hasSeaView ? "Có view biển (+200k/đêm)" : "Không view biển"; }

    @Override
    public String toString() {
        return "DeluxeRoom[" + roomNumber + ", seaView=" + hasSeaView + "]";
    }
}
