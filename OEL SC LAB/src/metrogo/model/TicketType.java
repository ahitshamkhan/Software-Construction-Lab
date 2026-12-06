package metrogo.model;

public enum TicketType {
    SINGLE("Single", 1.0),
    RETURN("Return", 1.8),
    DAY_PASS("Day Pass", 2.5);

    private final String displayName;
    private final double multiplier;

    TicketType(String displayName, double multiplier) {
        this.displayName = displayName;
        this.multiplier = multiplier;
    }

    public double getMultiplier() {
        return multiplier;
    }

    @Override
    public String toString() {
        return displayName;
    }
}