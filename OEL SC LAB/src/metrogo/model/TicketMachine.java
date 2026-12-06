package metrogo.model;

import metrogo.model.exceptions.InsufficientFundsException;
import metrogo.model.exceptions.InvalidSelectionException;
import metrogo.model.exceptions.OutOfPaperException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TicketMachine {

    public static final int[] DENOMINATIONS = {10, 20, 50, 100, 500};
    public static final int DEFAULT_PAPER = 10;
    public static final int MIN_QUANTITY = 1;
    public static final int MAX_QUANTITY = 10;

    private static final String ID_PREFIX = "MG-";
    private static final DateTimeFormatter ID_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final List<Route> routes = new ArrayList<>();
    private final List<Ticket> soldTickets = new ArrayList<>();

    private Route selectedRoute;
    private TicketType ticketType;
    private Category category;
    private int quantity;

    private int balance;
    private int paperCount;
    private int lastChange;
    private int nextTicketNumber = 1;

    public TicketMachine() {
        this(DEFAULT_PAPER);
    }

    public TicketMachine(int paperCount) {
        if (paperCount < 0) {
            throw new IllegalArgumentException("Paper count cannot be negative");
        }
        this.paperCount = paperCount;
        loadDefaultRoutes();
        resetSelection();
    }

    private void loadDefaultRoutes() {
        routes.add(new Route("Saddar - Clifton", 60));
        routes.add(new Route("Saddar - Gulshan", 80));
        routes.add(new Route("Airport - Tower", 100));
        routes.add(new Route("Korangi - Nazimabad", 120));
    }

    public List<Route> getRoutes() {
        return Collections.unmodifiableList(routes);
    }

    public void selectRoute(Route route) throws InvalidSelectionException {
        if (route == null || !routes.contains(route)) {
            throw new InvalidSelectionException("Please select a valid route.");
        }
        selectedRoute = route;
    }

    public void setTicketType(TicketType type) throws InvalidSelectionException {
        if (type == null) {
            throw new InvalidSelectionException("Please select a ticket type.");
        }
        ticketType = type;
    }

    public void setCategory(Category category) throws InvalidSelectionException {
        if (category == null) {
            throw new InvalidSelectionException("Please select a passenger category.");
        }
        this.category = category;
    }

    public void setQuantity(int quantity) throws InvalidSelectionException {
        validateQuantity(quantity);
        this.quantity = quantity;
    }

    public void resetSelection() {
        selectedRoute = null;
        ticketType = TicketType.SINGLE;
        category = Category.ADULT;
        quantity = MIN_QUANTITY;
    }

    public int calculateFare(Route route, TicketType type, Category category, int quantity)
            throws InvalidSelectionException {
        if (route == null) {
            throw new InvalidSelectionException("Please select a route.");
        }
        if (type == null || category == null) {
            throw new InvalidSelectionException("Ticket type and category are required.");
        }
        validateQuantity(quantity);
        return computeFare(route, type, category, quantity);
    }

    public int calculateFare() {
        if (selectedRoute == null) {
            return 0;
        }
        return computeFare(selectedRoute, ticketType, category, quantity);
    }

    private int computeFare(Route route, TicketType type, Category category, int quantity) {
        double perTicket = route.getBaseFare() * type.getMultiplier() * category.getDiscountFactor();
        return (int) Math.round(perTicket) * quantity;
    }

    private void validateQuantity(int quantity) throws InvalidSelectionException {
        if (quantity < MIN_QUANTITY || quantity > MAX_QUANTITY) {
            throw new InvalidSelectionException(
                    "Quantity must be between " + MIN_QUANTITY + " and " + MAX_QUANTITY + ".");
        }
    }

    public void insertMoney(int amount) throws InvalidSelectionException, OutOfPaperException {
        if (!hasPaper()) {
            throw new OutOfPaperException();
        }
        if (!isValidDenomination(amount)) {
            throw new InvalidSelectionException("Rs " + amount + " is not an accepted note.");
        }
        balance += amount;
    }

    private boolean isValidDenomination(int amount) {
        for (int note : DENOMINATIONS) {
            if (note == amount) {
                return true;
            }
        }
        return false;
    }

    public Ticket buyTicket()
            throws InvalidSelectionException, OutOfPaperException, InsufficientFundsException {
        if (selectedRoute == null) {
            throw new InvalidSelectionException("Please select a route before buying.");
        }
        if (!hasPaper()) {
            throw new OutOfPaperException();
        }
        int fare = calculateFare();
        if (balance < fare) {
            throw new InsufficientFundsException(fare - balance);
        }

        int change = balance - fare;
        Ticket ticket = new Ticket(generateTicketId(), selectedRoute, ticketType, category,
                quantity, fare, balance, change, LocalDateTime.now());

        soldTickets.add(ticket);
        paperCount--;
        lastChange = change;
        balance = 0;
        resetSelection();
        return ticket;
    }

    private String generateTicketId() {
        return String.format("%s%s-%04d", ID_PREFIX, LocalDate.now().format(ID_DATE), nextTicketNumber++);
    }

    public int refund() {
        int refunded = balance;
        balance = 0;
        return refunded;
    }

    public int getChange() {
        return lastChange;
    }

    public int getBalance() {
        return balance;
    }

    public int getPaperCount() {
        return paperCount;
    }

    public boolean hasPaper() {
        return paperCount > 0;
    }

    public boolean isRouteSelected() {
        return selectedRoute != null;
    }

    public Route getSelectedRoute() {
        return selectedRoute;
    }

    public TicketType getTicketType() {
        return ticketType;
    }

    public Category getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public List<Ticket> getSoldTickets() {
        return Collections.unmodifiableList(soldTickets);
    }
}