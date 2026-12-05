import java.util.ArrayList;
import java.util.List;

public class QuoteService {

    public Shipment createShipment(String serviceType, double weightKg, Zone zone, String customerName)
            throws InvalidInputException {
        if (serviceType == null || serviceType.trim().isEmpty()) {
            throw new InvalidInputException("Please select a courier service type.");
        }

        String normalized = serviceType.trim().toUpperCase().replace("-", "").replace(" ", "");
        switch (normalized) {
            case "STANDARD":
                return new StandardShipment(weightKg, zone, customerName);
            case "EXPRESS":
                return new ExpressShipment(weightKg, zone, customerName);
            case "SAMEDAY":
                return new SameDayShipment(weightKg, zone, customerName);
            default:
                throw new InvalidInputException(
                    "Unknown service type '" + serviceType + "'. Choose STANDARD, EXPRESS, or SAMEDAY."
                );
        }
    }

    public List<Shipment> compareAll(double weightKg, Zone zone, String customerName)
            throws InvalidInputException {
        if (Double.isNaN(weightKg) || Double.isInfinite(weightKg) || weightKg <= 0) {
            throw new InvalidInputException("Parcel weight must be greater than 0 kg.");
        }
        if (zone == null) {
            throw new InvalidInputException("Destination zone cannot be empty.");
        }

        List<Shipment> availableQuotes = new ArrayList<>();
        String[] serviceTypes = { "STANDARD", "EXPRESS", "SAMEDAY" };

        for (String type : serviceTypes) {
            try {
                Shipment shipment = createShipment(type, weightKg, zone, customerName);
                availableQuotes.add(shipment);
            } catch (InvalidInputException ignored) {
                // Skip services not eligible for the given weight or destination zone
            }
        }

        if (availableQuotes.isEmpty()) {
            throw new InvalidInputException(
                "No courier service supports a parcel of " + weightKg + " kg (maximum limit is 50 kg)."
            );
        }

        return availableQuotes;
    }

    public List<String> getIneligibleNotes(double weightKg, Zone zone) {
        List<String> notes = new ArrayList<>();
        if (weightKg > 30.0 && weightKg <= 50.0) {
            notes.add("Express is unavailable above 30 kg.");
        }
        if (zone != Zone.LOCAL) {
            notes.add("Same-Day is available for Local zone only.");
        } else if (weightKg > 10.0 && weightKg <= 50.0) {
            notes.add("Same-Day is unavailable above 10 kg.");
        }
        return notes;
    }
}