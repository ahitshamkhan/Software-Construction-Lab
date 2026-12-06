package metrogo.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class KioskFrame extends JFrame {

    private static final String TITLE = "MetroGo - Self-Service Ticket Machine";
    private static final int WIDTH = 900;
    private static final int HEIGHT = 600;
    private static final int MIN_WIDTH = 750;
    private static final int MIN_HEIGHT = 500;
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
    private static final String CURRENCY = "Rs ";

    private static final String[] ROUTES = {
            "-- Select Route --", "Saddar - Clifton", "Saddar - Gulshan",
            "Airport - Tower", "Korangi - Nazimabad"
    };
    private static final String[] CATEGORIES = {"Adult", "Child", "Senior"};
    private static final int[] DENOMINATIONS = {10, 20, 50, 100, 500};

    private static final int QTY_DEFAULT = 1;
    private static final int QTY_MIN = 1;
    private static final int QTY_MAX = 10;
    private static final int QTY_STEP = 1;

    private static final String CMD_ROUTE = "ROUTE";
    private static final String CMD_CATEGORY = "CATEGORY";
    private static final String CMD_SINGLE = "TYPE_SINGLE";
    private static final String CMD_RETURN = "TYPE_RETURN";
    private static final String CMD_DAY_PASS = "TYPE_DAY_PASS";
    private static final String CMD_INSERT = "INSERT_";
    private static final String CMD_BUY = "BUY";
    private static final String CMD_CANCEL = "CANCEL";
    private static final String CMD_RESET = "RESET";

    private final ActionListener handler = new ControlHandler();

    private JLabel statusLabel;
    private JComboBox<String> routeBox;
    private JRadioButton singleRadio;
    private JRadioButton returnRadio;
    private JRadioButton dayPassRadio;
    private JComboBox<String> categoryBox;
    private JSpinner quantitySpinner;
    private JLabel fareLabel;
    private JTextArea receiptArea;
    private JLabel balanceLabel;
    private JButton buyButton;
    private JButton cancelButton;
    private JButton resetButton;

    public KioskFrame() {
        super(TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(WIDTH, HEIGHT);
        setMinimumSize(new Dimension(MIN_WIDTH, MIN_HEIGHT));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(GAP, GAP));
        root.setBorder(BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP));
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildOptionsPanel(), BorderLayout.WEST);
        root.add(buildReceiptPanel(), BorderLayout.CENTER);
        root.add(buildRightPanel(), BorderLayout.EAST);
        root.add(buildStatusBar(), BorderLayout.SOUTH);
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

        routeBox = new JComboBox<>(ROUTES);
        register(routeBox, CMD_ROUTE);
        panel.add(titledRow("1. Destination / Route", routeBox));

        singleRadio = new JRadioButton("Single", true);
        returnRadio = new JRadioButton("Return");
        dayPassRadio = new JRadioButton("Day Pass");
        ButtonGroup typeGroup = new ButtonGroup();
        typeGroup.add(singleRadio);
        typeGroup.add(returnRadio);
        typeGroup.add(dayPassRadio);
        register(singleRadio, CMD_SINGLE);
        register(returnRadio, CMD_RETURN);
        register(dayPassRadio, CMD_DAY_PASS);
        panel.add(titledRow("2. Ticket Type", singleRadio, returnRadio, dayPassRadio));

        categoryBox = new JComboBox<>(CATEGORIES);
        register(categoryBox, CMD_CATEGORY);
        panel.add(titledRow("3. Passenger Category", categoryBox));

        quantitySpinner = new JSpinner(
                new SpinnerNumberModel(QTY_DEFAULT, QTY_MIN, QTY_MAX, QTY_STEP));
        quantitySpinner.addChangeListener(e ->
                setStatus("Quantity changed to " + quantitySpinner.getValue()));
        panel.add(titledRow("4. Quantity", quantitySpinner));

        fareLabel = new JLabel(CURRENCY + 0);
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
        receiptArea.setLineWrap(true);
        receiptArea.setWrapStyleWord(true);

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

        for (int note : DENOMINATIONS) {
            JButton noteButton = makeButton(CURRENCY + note, CMD_INSERT + note);
            noteButton.setToolTipText("Insert a " + CURRENCY + note + " note");
            moneyPanel.add(noteButton);
        }

        balanceLabel = new JLabel("Balance: " + CURRENCY + 0, SwingConstants.CENTER);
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

    private void register(JComboBox<String> comboBox, String command) {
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

    private class ControlHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String command = e.getActionCommand();

            if (command.startsWith(CMD_INSERT)) {
                String amount = command.substring(CMD_INSERT.length());
                setStatus("Insert Money clicked: " + CURRENCY + amount);
                return;
            }

            switch (command) {
                case CMD_ROUTE:
                    setStatus("Route selected: " + routeBox.getSelectedItem());
                    break;
                case CMD_CATEGORY:
                    setStatus("Category selected: " + categoryBox.getSelectedItem());
                    break;
                case CMD_SINGLE:
                    setStatus("Ticket type: Single");
                    break;
                case CMD_RETURN:
                    setStatus("Ticket type: Return");
                    break;
                case CMD_DAY_PASS:
                    setStatus("Ticket type: Day Pass");
                    break;
                case CMD_BUY:
                    setStatus("Buy clicked");
                    break;
                case CMD_CANCEL:
                    setStatus("Cancel clicked");
                    break;
                case CMD_RESET:
                    setStatus("Reset clicked");
                    break;
                default:
                    setStatus("Unknown command: " + command);
            }
        }
    }
}