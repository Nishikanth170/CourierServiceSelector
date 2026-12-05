public class SameDayShipment extends Shipment {
    private static final double BASE_FEE = 100.0;
    private static final double RATE_PER_KG = 120.0;
    private static final double MAX_WEIGHT_KG = 10.0;

    public SameDayShipment(double weightKg, Zone zone, String customerName) throws InvalidInputException {
        super(weightKg, zone, customerName);
        if (zone != Zone.LOCAL) {
            throw new InvalidInputException("Same-Day service is available for LOCAL zone deliveries only.");
        }
    }

    @Override
    public String getServiceName() {
        return "Same-Day";
    }

    @Override
    public double getBaseFee() {
        return BASE_FEE;
    }

    @Override
    public double getRatePerKg() {
        return RATE_PER_KG;
    }

    @Override
    public double getMaxWeightKg() {
        return MAX_WEIGHT_KG;
    }

    @Override
    public double calculateCharge() {
        double rawCharge = BASE_FEE + (getWeightKg() * RATE_PER_KG);
        return rawCharge * getZone().getMultiplier();
    }

    @Override
    public String getDeliveryWindow() {
        return "Within 6 hours";
    }
}