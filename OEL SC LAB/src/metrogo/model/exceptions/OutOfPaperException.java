
package metrogo.model.exceptions;

public class OutOfPaperException extends TicketMachineException {

    public OutOfPaperException() {
        super("Machine is out of ticket paper. Please contact staff.");
    }
}