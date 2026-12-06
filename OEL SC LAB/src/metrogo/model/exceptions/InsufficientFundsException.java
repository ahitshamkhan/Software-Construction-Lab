package metrogo.model.exceptions;

public class InsufficientFundsException extends TicketMachineException {

    private final int shortfall;

    public InsufficientFundsException(int shortfall) {
        super("Insufficient balance. Please insert Rs " + shortfall + " more.");
        this.shortfall = shortfall;
    }

    public int getShortfall() {
        return shortfall;
    }
}