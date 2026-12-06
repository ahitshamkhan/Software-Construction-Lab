package metrogo.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Ticket {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private static final String LINE = "================================";
    private static final String DASH = "--------------------------------";
    private static final String ROW = "%-10s: %s%n";

    private final String id;
    private final Route route;
    private final TicketType type;
    private final Category category;
    private final int quantity;
    private final int totalPrice;
    private final int amountPaid;
    private final int changeReturned;
    private final String changeBreakdown;
    private final LocalDateTime issueTime;

    public Ticket(String id, Route route, TicketType type, Category category, int quantity,
                  int totalPrice, int amountPaid, int changeReturned, String changeBreakdown,
                  LocalDateTime issueTime) {
        this.id = id;
        this.route = route;
        this.type = type;
        this.category = category;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.amountPaid = amountPaid;
        this.changeReturned = changeReturned;
        this.changeBreakdown = changeBreakdown;
        this.issueTime = issueTime;
    }

    public String getId() {
        return id;
    }

    public Route getRoute() {
        return route;
    }

    public TicketType getType() {
        return type;
    }

    public Category getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public int getAmountPaid() {
        return amountPaid;
    }

    public int getChangeReturned() {
        return changeReturned;
    }

    public String getChangeBreakdown() {
        return changeBreakdown;
    }

    public LocalDateTime getIssueTime() {
        return issueTime;
    }

    public String toReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append(LINE).append('\n');
        sb.append("         METROGO TICKET\n");
        sb.append(LINE).append('\n');
        sb.append(String.format(ROW, "Ticket ID", id));
        sb.append(String.format(ROW, "Date/Time", issueTime.format(TIME_FORMAT)));
        sb.append(String.format(ROW, "Route", route.getName()));
        sb.append(String.format(ROW, "Type", type));
        sb.append(String.format(ROW, "Category", category));
        sb.append(String.format(ROW, "Quantity", quantity));
        sb.append(DASH).append('\n');
        sb.append(String.format(ROW, "Total", "Rs " + totalPrice));
        sb.append(String.format(ROW, "Paid", "Rs " + amountPaid));
        sb.append(String.format(ROW, "Change", "Rs " + changeReturned));
        sb.append(String.format(ROW, "Notes", changeBreakdown));
        sb.append(LINE).append('\n');
        sb.append("  Thank you for using MetroGo!\n");
        sb.append(LINE).append('\n');
        return sb.toString();
    }
}