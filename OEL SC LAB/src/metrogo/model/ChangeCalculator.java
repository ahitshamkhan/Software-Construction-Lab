package metrogo.model;

import metrogo.model.exceptions.CannotMakeChangeException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringJoiner;
import java.util.TreeMap;

public class ChangeCalculator {

    private final Map<Integer, Integer> stock = new TreeMap<>(Collections.reverseOrder());

    public ChangeCalculator(int[] denominations, int initialCountEach) {
        if (initialCountEach < 0) {
            throw new IllegalArgumentException("Initial note count cannot be negative");
        }
        for (int note : denominations) {
            stock.put(note, initialCountEach);
        }
    }

    public Map<Integer, Integer> calculate(int amount) throws CannotMakeChangeException {
        if (amount < 0) {
            throw new IllegalArgumentException("Change amount cannot be negative");
        }
        Map<Integer, Integer> breakdown = new LinkedHashMap<>();
        int remaining = amount;

        for (Map.Entry<Integer, Integer> entry : stock.entrySet()) {
            int note = entry.getKey();
            int count = Math.min(remaining / note, entry.getValue());
            if (count > 0) {
                breakdown.put(note, count);
                remaining -= note * count;
            }
        }

        if (remaining != 0) {
            throw new CannotMakeChangeException(amount);
        }
        return breakdown;
    }

    public Map<Integer, Integer> dispense(int amount) throws CannotMakeChangeException {
        Map<Integer, Integer> breakdown = calculate(amount);
        for (Map.Entry<Integer, Integer> entry : breakdown.entrySet()) {
            stock.merge(entry.getKey(), -entry.getValue(), Integer::sum);
        }
        return breakdown;
    }

    public void addNote(int note) {
        stock.merge(note, 1, Integer::sum);
    }

    public void removeNote(int note) {
        stock.merge(note, -1, Integer::sum);
    }

    public void restock(int countEach) {
        if (countEach < 0) {
            throw new IllegalArgumentException("Note count cannot be negative");
        }
        stock.replaceAll((note, count) -> countEach);
    }

    public Map<Integer, Integer> getStock() {
        return Collections.unmodifiableMap(stock);
    }

    public static String format(Map<Integer, Integer> breakdown) {
        if (breakdown.isEmpty()) {
            return "No change";
        }
        StringJoiner joiner = new StringJoiner(", ");
        for (Map.Entry<Integer, Integer> entry : breakdown.entrySet()) {
            joiner.add(entry.getValue() + " x Rs " + entry.getKey());
        }
        return joiner.toString();
    }
}