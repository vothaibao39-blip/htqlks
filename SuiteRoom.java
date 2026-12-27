package Hotelapp;

class SuiteRoom extends Room {
    private double serviceFee;

    public SuiteRoom(String roomNumber, double basePrice, double serviceFee) {
        super(roomNumber, basePrice);
        this.serviceFee = serviceFee;
    }

    public double getServiceFee() { return serviceFee; }
    public void setServiceFee(double serviceFee) { this.serviceFee = serviceFee; }

    @Override
    public double calculatePrice(int nights) {
        return (basePrice + serviceFee) * nights;
    }

    @Override
    public String getRoomType() { return "Suite"; }

    @Override
    public String getDetails() { return "Phí dịch vụ VIP: " + String.format("%,.0f đ/đêm", serviceFee); }

    @Override
    public String toString() {
        return "SuiteRoom[" + roomNumber + ", serviceFee=" + serviceFee + "]";
    }
}
