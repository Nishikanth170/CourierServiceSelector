public class ExpressShipment extends Shipment {
    private static final double BASE_FEE = 60.0;
    private static final double RATE_PER_KG = 70.0;
    private static final double MAX_WEIGHT_KG = 30.0;

    public ExpressShipment(double weightKg, Zone zone, String customerName) throws InvalidInputException {
        super(weightKg, zone, customerName);
    }

    @Override
    public String getServiceName() {
        return "Express";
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
                return "1 day";
            case REGIONAL:
                return "1–2 days";
            case NATIONAL:
                return "2–3 days";
            default:
                return "1–2 days";
        }
    }
}