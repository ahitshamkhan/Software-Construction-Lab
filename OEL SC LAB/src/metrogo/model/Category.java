package metrogo.model;

public enum Category {
    ADULT("Adult", 1.0),
    CHILD("Child", 0.5),
    SENIOR("Senior", 0.6);

    private final String displayName;
    private final double discountFactor;

    Category(String displayName, double discountFactor) {
        this.displayName = displayName;
        this.discountFactor = discountFactor;
    }

    public double getDiscountFactor() {
        return discountFactor;
    }

    @Override
    public String toString() {
        return displayName;
    }
}