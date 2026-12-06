package metrogo.model;

import metrogo.model.exceptions.CannotMakeChangeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ChangeCalculatorTest {

    private static final int[] NOTES = {10, 20, 50, 100, 500};

    private ChangeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new ChangeCalculator(NOTES, 5);
    }

    @Test
    @DisplayName("Greedy algorithm uses largest notes first")
    void greedyBreakdown() throws Exception {
        Map<Integer, Integer> result = calculator.calculate(80);

        assertEquals(1, result.get(50));
        assertEquals(1, result.get(20));
        assertEquals(1, result.get(10));
        assertEquals("1 x Rs 50, 1 x Rs 20, 1 x Rs 10", ChangeCalculator.format(result));
    }

    @Test
    @DisplayName("Zero change gives an empty breakdown")
    void zeroChange() throws Exception {
        Map<Integer, Integer> result = calculator.calculate(0);

        assertTrue(result.isEmpty());
        assertEquals("No change", ChangeCalculator.format(result));
    }

    @Test
    @DisplayName("Throws CannotMakeChangeException when stock is empty")
    void cannotMakeChange() {
        ChangeCalculator empty = new ChangeCalculator(NOTES, 0);
        assertThrows(CannotMakeChangeException.class, () -> empty.calculate(30));
    }

    @Test
    @DisplayName("Dispensing removes notes from stock")
    void dispenseReducesStock() throws Exception {
        calculator.dispense(200);
        assertEquals(3, calculator.getStock().get(100));
    }

    @Test
    @DisplayName("Calculate only plans and does not change stock")
    void calculateDoesNotChangeStock() throws Exception {
        calculator.calculate(200);
        assertEquals(5, calculator.getStock().get(100));
    }
}