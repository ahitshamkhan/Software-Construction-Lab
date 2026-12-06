package metrogo.view;

import metrogo.model.Route;
import metrogo.model.TicketMachine;
import metrogo.model.exceptions.InvalidSelectionException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;
import java.util.StringJoiner;

public class AdminDialog extends JDialog {

    private static final String TITLE = "MetroGo - Admin Panel";
    private static final int WIDTH = 560;
    private static final int HEIGHT = 450;
    private static final int GAP = 10;
    private static final int REFILL_DEFAULT = 10;
    private static final int REFILL_STEP = 5;

    private static final Font LABEL_FONT = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font BOLD_FONT = new Font("SansSerif", Font.BOLD, 14);
    private static final String CURRENCY = "Rs ";
    private static final String[] TABLE_COLUMNS = {"Route", "Tickets Sold", "Revenue"};

    private final TicketMachine machine;

    private final JLabel paperLabel = new JLabel();
    private final JLabel ticketsLabel = new JLabel();
    private final JLabel salesLabel = new JLabel();
    private final JLabel notesLabel = new JLabel();
    private final DefaultTableModel tableModel = new DefaultTableModel(TABLE_COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JSpinner refillSpinner;

    public AdminDialog(JFrame owner, TicketMachine machine) {
        super(owner, TITLE, true);
        this.machine = machine;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(WIDTH, HEIGHT);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(GAP, GAP));
        root.setBorder(BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP));
        setContentPane(root);

        root.add(buildSummaryPanel(), BorderLayout.NORTH);
        root.add(buildTablePanel(), BorderLayout.CENTER);
        root.add(buildControlPanel(), BorderLayout.SOUTH);

        refresh();
    }

    private JPanel buildSummaryPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, GAP, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Machine Summary"));
        addSummaryRow(panel, "Paper remaining:", paperLabel);
        addSummaryRow(panel, "Total tickets sold:", ticketsLabel);
        addSummaryRow(panel, "Total sales:", salesLabel);
        addSummaryRow(panel, "Change notes:", notesLabel);
        return panel;
    }

    private void addSummaryRow(JPanel panel, String title, JLabel valueLabel) {
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(LABEL_FONT);
        valueLabel.setFont(BOLD_FONT);
        panel.add(titleLabel);
        panel.add(valueLabel);
    }

    private JPanel buildTablePanel() {
        JTable table = new JTable(tableModel);
        table.setFont(LABEL_FONT);
        table.setRowHeight(24);
        table.getTableHeader().setFont(BOLD_FONT);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Sales per Route"));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, GAP, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Maintenance"));

        refillSpinner = new JSpinner(
                new SpinnerNumberModel(REFILL_DEFAULT, 1, TicketMachine.MAX_PAPER, REFILL_STEP));
        JButton refillButton = new JButton("Refill Paper");
        JButton restockButton = new JButton("Restock Notes");
        JButton closeButton = new JButton("Close");

        refillButton.addActionListener(e -> refillPaper());
        restockButton.addActionListener(e -> restockNotes());
        closeButton.addActionListener(e -> dispose());

        panel.add(new JLabel("Sheets:"));
        panel.add(refillSpinner);
        panel.add(refillButton);
        panel.add(restockButton);
        panel.add(closeButton);
        return panel;
    }

    private void refillPaper() {
        int sheets = (Integer) refillSpinner.getValue();
        try {
            machine.refillPaper(sheets);
            JOptionPane.showMessageDialog(this, "Added " + sheets + " sheets of paper.",
                    "Paper Refilled", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidSelectionException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        refresh();
    }

    private void restockNotes() {
        machine.restockNotes();
        JOptionPane.showMessageDialog(this,
                "Change notes restocked to " + TicketMachine.INITIAL_NOTE_STOCK + " of each.",
                "Notes Restocked", JOptionPane.INFORMATION_MESSAGE);
        refresh();
    }

    private void refresh() {
        paperLabel.setText(machine.getPaperCount() + " / " + TicketMachine.MAX_PAPER + " sheets");
        ticketsLabel.setText(String.valueOf(machine.getTotalTicketsSold()));
        salesLabel.setText(CURRENCY + machine.getTotalSales());
        notesLabel.setText(formatNoteStock(machine.getNoteStock()));

        tableModel.setRowCount(0);
        Map<Route, Integer> sales = machine.getSalesPerRoute();
        for (Map.Entry<Route, Integer> entry : machine.getTicketsSoldPerRoute().entrySet()) {
            Route route = entry.getKey();
            tableModel.addRow(new Object[]{route.getName(), entry.getValue(), CURRENCY + sales.get(route)});
        }
    }

    private String formatNoteStock(Map<Integer, Integer> stock) {
        StringJoiner joiner = new StringJoiner("  ");
        for (Map.Entry<Integer, Integer> entry : stock.entrySet()) {
            joiner.add(entry.getKey() + "x" + entry.getValue());
        }
        return joiner.toString();
    }
}