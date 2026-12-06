package metrogo.model;

public class Route {

    private final String name;
    private final int baseFare;

    public Route(String name, int baseFare) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Route name cannot be empty");
        }
        if (baseFare <= 0) {
            throw new IllegalArgumentException("Base fare must be positive");
        }
        this.name = name;
        this.baseFare = baseFare;
    }

    public String getName() {
        return name;
    }

    public int getBaseFare() {
        return baseFare;
    }

    @Override
    public String toString() {
        return name + " (Rs " + baseFare + ")";
    }
}