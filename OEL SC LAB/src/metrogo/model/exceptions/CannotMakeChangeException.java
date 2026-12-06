package metrogo.model.exceptions;

public class CannotMakeChangeException extends TicketMachineException {

    public CannotMakeChangeException(int amount) {
        super("Sorry, the machine cannot return exact change of Rs " + amount
                + ". Please insert a smaller note or press Cancel.");
    }
}