public enum Zone {
    LOCAL("Local (Within City)", 1.0),
    REGIONAL("Regional (Within State)", 1.5),
    NATIONAL("National (Across Country)", 2.0);

    private final String displayName;
    private final double multiplier;

    Zone(String displayName, double multiplier) {
        this.displayName = displayName;
        this.multiplier = multiplier;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public static Zone fromString(String value) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException("Destination zone is required.");
        }
        try {
            return Zone.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidInputException(
                "Invalid destination zone '" + value + "'. Valid options: LOCAL, REGIONAL, NATIONAL."
            );
        }
    }
}