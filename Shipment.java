public abstract class Shipment {
    private double weightKg;
    private Zone zone;
    private String customerName;

    public Shipment(double weightKg, Zone zone, String customerName) throws InvalidInputException {
        setZone(zone);
        setWeightKg(weightKg);
        setCustomerName(customerName);
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) throws InvalidInputException {
        if (Double.isNaN(weightKg) || Double.isInfinite(weightKg) || weightKg <= 0) {
            throw new InvalidInputException("Parcel weight must be greater than 0 kg.");
        }
        if (weightKg > getMaxWeightKg()) {
            throw new InvalidInputException(
                getServiceName() + " supports a maximum weight of " + (int) getMaxWeightKg() + " kg."
            );
        }
        this.weightKg = weightKg;
    }

    public Zone getZone() {
        return zone;
    }

    public void setZone(Zone zone) throws InvalidInputException {
        if (zone == null) {
            throw new InvalidInputException("Destination zone cannot be empty.");
        }
        this.zone = zone;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            this.customerName = "Walk-in Customer";
        } else {
            this.customerName = customerName.trim();
        }
    }

    // Abstract contract implemented polymorphically by each courier tier
    public abstract String getServiceName();
    public abstract double getBaseFee();
    public abstract double getRatePerKg();
    public abstract double getMaxWeightKg();
    public abstract double calculateCharge();
    public abstract String getDeliveryWindow();
}