public class StandardShipment extends Shipment {
    private static final double BASE_FEE = 30.0;
    private static final double RATE_PER_KG = 40.0;
    private static final double MAX_WEIGHT_KG = 50.0;

    public StandardShipment(double weightKg, Zone zone, String customerName) throws InvalidInputException {
        super(weightKg, zone, customerName);
    }

    @Override
    public String getServiceName() {
        return "Standard";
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
        switch (getZone()) {
            case LOCAL:
                return "2–3 days";
            case REGIONAL:
                return "3–5 days";
            case NATIONAL:
                return "5–7 days";
            default:
                return "3–5 days";
        }
    }
}