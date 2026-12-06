package metrogo.view;

import metrogo.model.Category;
import metrogo.model.Route;
import metrogo.model.Ticket;
import metrogo.model.TicketMachine;
import metrogo.model.TicketType;
import metrogo.model.exceptions.TicketMachineException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class KioskFrame extends JFrame {

    private static final String TITLE = "MetroGo - Self-Service Ticket Machine";
    private static final int WIDTH = 950;
    private static final int HEIGHT = 620;
    private static final int MIN_WIDTH = 800;
    private static final int MIN_HEIGHT = 520;
    private static final int GAP = 10;
    private static final int BUTTON_GAP = 6;

    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 22);
    private static final Font LABEL_FONT = new Font("SansSerif", Font.PLAIN, 15);
    private static final Font BOLD_FONT = new Font("SansSerif", Font.BOLD, 15);
    private static final Font MONO_FONT = new Font("Monospaced", Font.PLAIN, 14);

    private static final Color HEADER_BG = new Color(0, 82, 147);
    private static final Color STATUS_BG = new Color(230, 230, 230);
    private static final Color BUY_BG = new Color(46, 139, 87);

    private static final String WELCOME_MSG = "Welcome! Please select a route.";
    private static final String RECEIPT_PLACEHOLDER = "Your ticket / receipt will appear here.";
    private static final String ROUTE_PLACEHOLDER = "-- Select Route --";
    private static final String OUT_OF_PAPER_MSG = "Out of paper - machine unavailable. Please contact staff.";
    private static final String CURRENCY = "Rs ";

    private static final String CMD_ROUTE = "ROUTE";
    private static final String CMD_CATEGORY = "CATEGORY";
    private static final String CMD_QUANTITY = "QUANTITY";
    private static final String CMD_SINGLE = "TYPE_SINGLE";
    private static final String CMD_RETURN = "TYPE_RETURN";
    private static final String CMD_DAY_PASS = "TYPE_DAY_PASS";
    private static final String CMD_INSERT = "INSERT_";
    private static final String CMD_BUY = "BUY";
    private static final String CMD_CANCEL = "CANCEL";
    private static final String CMD_RESET = "RESET";
    private static final String CMD_ADMIN = "ADMIN";

    private final TicketMachine machine;
    private final ActionListener handler = new ControlHandler();
    private final List<JButton> noteButtons = new ArrayList<>();
    private boolean updatingForm;

    private JLabel statusLabel;
    private JComboBox<Route> routeBox;
    private JRadioButton singleRadio;
    private JRadioButton returnRadio;
    private JRadioButton dayPassRadio;
    private JComboBox<Category> categoryBox;
    private JSpinner quantitySpinner;
    private JLabel fareLabel;
    private JTextArea receiptArea;
    private JLabel balanceLabel;
    private JButton buyButton;
    private JButton cancelButton;
    private JButton resetButton;

    public KioskFrame(TicketMachine machine) {
        super(TITLE);
        this.machine = machine;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(WIDTH, HEIGHT);
        setMinimumSize(new Dimension(MIN_WIDTH, MIN_HEIGHT));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(GAP, GAP));
        root.setBorder(BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP));
        setContentPane(root);
        setJMenuBar(buildMenuBar());

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildOptionsPanel(), BorderLayout.WEST);
        root.add(buildReceiptPanel(), BorderLayout.CENTER);
        root.add(buildRightPanel(), BorderLayout.EAST);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        refreshDisplay();
    }

    private JMenuBar buildMenuBar() {
        JMenu adminMenu = new JMenu("Admin");
        adminMenu.setMnemonic(KeyEvent.VK_A);

        JMenuItem adminItem = new JMenuItem("Admin Panel...");
        adminItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A,
                InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
        register(adminItem, CMD_ADMIN);
        adminMenu.add(adminItem);

        JMenuBar menuBar = new JMenuBar();
        menuBar.add(adminMenu);
        return menuBar;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER));
        header.setBackground(HEADER_BG);

        JLabel title = new JLabel("MetroGo Ticket Machine");
        title.setFont(TITLE_FONT);
        title.setForeground(Color.WHITE);

        header.add(title);
        return header;
    }

    private JPanel buildOptionsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        routeBox = new JComboBox<>(machine.getRoutes().toArray(new Route[0]));
        routeBox.setRenderer(new RoutePlaceholderRenderer());
        routeBox.setSelectedIndex(-1);
        register(routeBox, CMD_ROUTE);
        panel.add(titledRow("1. Destination / Route", routeBox));

        singleRadio = new JRadioButton(TicketType.SINGLE.toString(), true);
        returnRadio = new JRadioButton(TicketType.RETURN.toString());
        dayPassRadio = new JRadioButton(TicketType.DAY_PASS.toString());
        ButtonGroup typeGroup = new ButtonGroup();
        typeGroup.add(singleRadio);
        typeGroup.add(returnRadio);
        typeGroup.add(dayPassRadio);
        register(singleRadio, CMD_SINGLE);
        register(returnRadio, CMD_RETURN);
        register(dayPassRadio, CMD_DAY_PASS);
        panel.add(titledRow("2. Ticket Type", singleRadio, returnRadio, dayPassRadio));

        categoryBox = new JComboBox<>(Category.values());
        register(categoryBox, CMD_CATEGORY);
        panel.add(titledRow("3. Passenger Category", categoryBox));

        quantitySpinner = new JSpinner(new SpinnerNumberModel(
                TicketMachine.MIN_QUANTITY, TicketMachine.MIN_QUANTITY, TicketMachine.MAX_QUANTITY, 1));
        quantitySpinner.addChangeListener(e -> handler.actionPerformed(
                new ActionEvent(quantitySpinner, ActionEvent.ACTION_PERFORMED, CMD_QUANTITY)));
        panel.add(titledRow("4. Quantity", quantitySpinner));

        fareLabel = new JLabel();
        panel.add(titledRow("Total Fare", fareLabel));
        fareLabel.setFont(BOLD_FONT);

        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel titledRow(String title, JComponent... components) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.setBorder(BorderFactory.createTitledBorder(title));
        for (JComponent c : components) {
            c.setFont(LABEL_FONT);
            row.add(c);
        }
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }

    private JPanel buildReceiptPanel() {
        receiptArea = new JTextArea(RECEIPT_PLACEHOLDER);
        receiptArea.setEditable(false);
        receiptArea.setFont(MONO_FONT);

        JScrollPane scrollPane = new JScrollPane(receiptArea);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Ticket / Receipt Preview"));
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildRightPanel() {
        JPanel right = new JPanel(new BorderLayout(GAP, GAP));
        right.add(buildMoneyPanel(), BorderLayout.NORTH);
        right.add(buildActionPanel(), BorderLayout.CENTER);
        return right;
    }

    private JPanel buildMoneyPanel() {
        JPanel moneyPanel = new JPanel(new GridLayout(0, 2, BUTTON_GAP, BUTTON_GAP));
        moneyPanel.setBorder(BorderFactory.createTitledBorder("Insert Money"));

        for (int note : TicketMachine.DENOMINATIONS) {
            JButton noteButton = makeButton(CURRENCY + note, CMD_INSERT + note);
            noteButton.setToolTipText("Insert a " + CURRENCY + note + " note");
            noteButtons.add(noteButton);
            moneyPanel.add(noteButton);
        }

        balanceLabel = new JLabel("", SwingConstants.CENTER);
        balanceLabel.setFont(BOLD_FONT);
        moneyPanel.add(balanceLabel);
        return moneyPanel;
    }

    private JPanel buildActionPanel() {
        JPanel actionPanel = new JPanel(new GridLayout(3, 1, BUTTON_GAP, BUTTON_GAP));
        actionPanel.setBorder(BorderFactory.createTitledBorder("Actions"));

        buyButton = makeButton("Buy", CMD_BUY);
        buyButton.setBackground(BUY_BG);
        buyButton.setForeground(Color.WHITE);
        cancelButton = makeButton("Cancel", CMD_CANCEL);
        resetButton = makeButton("Reset", CMD_RESET);

        buyButton.setToolTipText("Select a route first");
        cancelButton.setToolTipText("Refund all inserted money");
        resetButton.setToolTipText("Clear all selections");

        actionPanel.add(buyButton);
        actionPanel.add(cancelButton);
        actionPanel.add(resetButton);
        return actionPanel;
    }

    private JButton makeButton(String text, String command) {
        JButton button = new JButton(text);
        button.setFont(BOLD_FONT);
        register(button, command);
        return button;
    }

    private void register(AbstractButton button, String command) {
        button.setActionCommand(command);
        button.addActionListener(handler);
    }

    private void register(JComboBox<?> comboBox, String command) {
        comboBox.setActionCommand(command);
        comboBox.addActionListener(handler);
    }

    private JLabel buildStatusBar() {
        statusLabel = new JLabel(" " + WELCOME_MSG);
        statusLabel.setFont(LABEL_FONT);
        statusLabel.setOpaque(true);
        statusLabel.setBackground(STATUS_BG);
        statusLabel.setBorder(BorderFactory.createLoweredBevelBorder());
        return statusLabel;
    }

    private void setStatus(String message) {
        statusLabel.setText(" " + message);
    }

    private void handleOptionChange() throws TicketMachineException {
        Route route = (Route) routeBox.getSelectedItem();
        if (route != null) {
            machine.selectRoute(route);
        }
        machine.setTicketType(selectedTicketType());
        machine.setCategory((Category) categoryBox.getSelectedItem());
        machine.setQuantity((Integer) quantitySpinner.getValue());

        if (machine.isRouteSelected()) {
            setStatus(String.format("%s | %s | %s | x%d  ->  Fare %s%d",
                    route.getName(), machine.getTicketType(), machine.getCategory(),
                    machine.getQuantity(), CURRENCY, machine.calculateFare()));
        } else {
            setStatus(WELCOME_MSG);
        }
    }

    private TicketType selectedTicketType() {
        if (returnRadio.isSelected()) {
            return TicketType.RETURN;
        }
        if (dayPassRadio.isSelected()) {
            return TicketType.DAY_PASS;
        }
        return TicketType.SINGLE;
    }

    private void handleInsert(int amount) throws TicketMachineException {
        machine.insertMoney(amount);
        setStatus("Inserted " + CURRENCY + amount + ". Balance: " + CURRENCY + machine.getBalance());
    }

    private void handleBuy() throws TicketMachineException {
        Ticket ticket = machine.buyTicket();
        receiptArea.setText(ticket.toReceipt());
        receiptArea.setCaretPosition(0);
        resetForm();

        JOptionPane.showMessageDialog(this,
                "Ticket printed!\nChange: " + CURRENCY + ticket.getChangeReturned()
                        + "\nNotes: " + ticket.getChangeBreakdown(),
                "Purchase Successful", JOptionPane.INFORMATION_MESSAGE);
        setStatus("Ticket " + ticket.getId() + " issued. Ready for next passenger.");
    }

    private void handleCancel() {
        int refunded = machine.refund();
        if (refunded == 0) {
            setStatus("Nothing to refund.");
            return;
        }
        JOptionPane.showMessageDialog(this,
                "Transaction cancelled. Refunded: " + CURRENCY + refunded,
                "Refund", JOptionPane.INFORMATION_MESSAGE);
        setStatus("Refunded " + CURRENCY + refunded + ".");
    }

    private void handleReset() {
        int refunded = machine.refund();
        machine.resetSelection();
        resetForm();
        receiptArea.setText(RECEIPT_PLACEHOLDER);

        if (refunded > 0) {
            JOptionPane.showMessageDialog(this,
                    "Machine reset. Refunded: " + CURRENCY + refunded,
                    "Reset", JOptionPane.INFORMATION_MESSAGE);
        }
        setStatus(WELCOME_MSG);
    }

    private void handleAdmin() {
        JPasswordField passwordField = new JPasswordField(15);
        int choice = JOptionPane.showConfirmDialog(this, passwordField, "Enter Admin Password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        char[] password = passwordField.getPassword();
        boolean valid = machine.checkAdminPassword(password);
        Arrays.fill(password, '0');

        if (!valid) {
            showError("Incorrect admin password.");
            return;
        }
        new AdminDialog(this, machine).setVisible(true);
        setStatus(WELCOME_MSG);
    }

    private void resetForm() {
        updatingForm = true;
        routeBox.setSelectedIndex(-1);
        singleRadio.setSelected(true);
        categoryBox.setSelectedItem(Category.ADULT);
        quantitySpinner.setValue(TicketMachine.MIN_QUANTITY);
        updatingForm = false;
    }

    private void refreshDisplay() {
        fareLabel.setText(CURRENCY + machine.calculateFare());
        balanceLabel.setText("Balance: " + CURRENCY + machine.getBalance());
        updateButtonStates();
    }

    private void updateButtonStates() {
        boolean hasPaper = machine.hasPaper();

        buyButton.setEnabled(hasPaper && machine.isRouteSelected());
        cancelButton.setEnabled(machine.getBalance() > 0);
        for (JButton noteButton : noteButtons) {
            noteButton.setEnabled(hasPaper);
        }

        if (!hasPaper) {
            setStatus(OUT_OF_PAPER_MSG);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
        setStatus("Error: " + message);
    }

    private class ControlHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (updatingForm) {
                return;
            }
            String command = e.getActionCommand();
            try {
                if (command.startsWith(CMD_INSERT)) {
                    handleInsert(Integer.parseInt(command.substring(CMD_INSERT.length())));
                } else {
                    dispatch(command);
                }
            } catch (TicketMachineException ex) {
                showError(ex.getMessage());
            } catch (RuntimeException ex) {
                showError("Unexpected error. Please try again.");
            }
            refreshDisplay();
        }

        private void dispatch(String command) throws TicketMachineException {
            switch (command) {
                case CMD_ROUTE:
                case CMD_CATEGORY:
                case CMD_QUANTITY:
                case CMD_SINGLE:
                case CMD_RETURN:
                case CMD_DAY_PASS:
                    handleOptionChange();
                    break;
                case CMD_BUY:
                    handleBuy();
                    break;
                case CMD_CANCEL:
                    handleCancel();
                    break;
                case CMD_RESET:
                    handleReset();
                    break;
                case CMD_ADMIN:
                    handleAdmin();
                    break;
                default:
                    setStatus("Unknown command: " + command);
            }
        }
    }

    private static class RoutePlaceholderRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            Object shown = (value == null) ? ROUTE_PLACEHOLDER : value;
            return super.getListCellRendererComponent(list, shown, index, isSelected, cellHasFocus);
        }
    }
}