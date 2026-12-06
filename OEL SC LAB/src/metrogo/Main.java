package metrogo;

import metrogo.model.TicketMachine;
import metrogo.view.KioskFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KioskFrame(new TicketMachine()).setVisible(true));
    }
}