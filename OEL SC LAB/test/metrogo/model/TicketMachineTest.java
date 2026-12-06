package metrogo.model;

import metrogo.model.exceptions.InsufficientFundsException;
import metrogo.model.exceptions.InvalidSelectionException;
import metrogo.model.exceptions.OutOfPaperException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TicketMachineTest {

    private TicketMachine machine;
    private Route route;

    @BeforeEach
    void setUp() {
        machine = new TicketMachine();
        route = machine.getRoutes().get(2);
    }

    @Test
    @DisplayName("Single Adult fare equals the base fare")
    void singleAdultFare() throws Exception {
        assertEquals(100, machine.calculateFare(route, TicketType.SINGLE, Category.ADULT, 1));
    }

    @Test
    @DisplayName("Return = 1.8x and Day Pass = 2.5x the single fare")
    void ticketTypeMultipliers() throws Exception {
        assertEquals(180, machine.calculateFare(route, TicketType.RETURN, Category.ADULT, 1));
        assertEquals(250, machine.calculateFare(route, TicketType.DAY_PASS, Category.ADULT, 1));
    }

    @Test
    @DisplayName("Child pays 50% and Senior pays 60% of the adult fare")
    void categoryDiscounts() throws Exception {
        assertEquals(50, machine.calculateFare(route, TicketType.SINGLE, Category.CHILD, 1));
        assertEquals(60, machine.calculateFare(route, TicketType.SINGLE, Category.SENIOR, 1));
    }

    @Test
    @DisplayName("Fare is multiplied by quantity")
    void quantityMultipliesFare() throws Exception {
        assertEquals(360, machine.calculateFare(route, TicketType.RETURN, Category.ADULT, 2));
    }

    @Test
    @DisplayName("Quantity of zero or below is rejected")
    void invalidQuantityRejected() {
        assertThrows(InvalidSelectionException.class,
                () -> machine.calculateFare(route, TicketType.SINGLE, Category.ADULT, 0));
        assertThrows(InvalidSelectionException.class, () -> machine.setQuantity(-1));
    }

    @Test
    @DisplayName("Buying without selecting a route is rejected")
    void buyWithoutRouteRejected() {
        assertThrows(InvalidSelectionException.class, () -> machine.buyTicket());
    }

    @Test
    @DisplayName("Buying with too little money throws InsufficientFundsException")
    void insufficientFunds() throws Exception {
        machine.selectRoute(route);
        machine.insertMoney(50);

        InsufficientFundsException ex =
                assertThrows(InsufficientFundsException.class, () -> machine.buyTicket());
        assertEquals(50, ex.getShortfall());
    }

    @Test
    @DisplayName("Notes that are not accepted denominations are rejected")
    void invalidNoteRejected() {
        assertThrows(InvalidSelectionException.class, () -> machine.insertMoney(30));
        assertEquals(0, machine.getBalance());
    }

    @Test
    @DisplayName("Successful purchase returns correct change and resets balance")
    void successfulPurchase() throws Exception {
        machine.selectRoute(route);
        machine.setTicketType(TicketType.RETURN);
        machine.setQuantity(2);
        machine.insertMoney(500);
        machine.insertMoney(100);

        Ticket ticket = machine.buyTicket();

        assertEquals(360, ticket.getTotalPrice());
        assertEquals(240, ticket.getChangeReturned());
        assertEquals("2 x Rs 100, 2 x Rs 20", ticket.getChangeBreakdown());
        assertEquals(0, machine.getBalance());
        assertEquals(9, machine.getPaperCount());
    }

    @Test
    @DisplayName("Refund returns the full inserted balance")
    void refundReturnsFullBalance() throws Exception {
        machine.insertMoney(100);
        machine.insertMoney(20);

        assertEquals(120, machine.refund());
        assertEquals(0, machine.getBalance());
    }

    @Test
    @DisplayName("Machine refuses money and sales when out of paper")
    void outOfPaper() throws Exception {
        TicketMachine onePaper = new TicketMachine(1);
        Route cheap = onePaper.getRoutes().get(0);
        onePaper.selectRoute(cheap);
        onePaper.insertMoney(100);
        onePaper.buyTicket();

        assertFalse(onePaper.hasPaper());
        assertThrows(OutOfPaperException.class, () -> onePaper.insertMoney(10));
        onePaper.selectRoute(cheap);
        assertThrows(OutOfPaperException.class, () -> onePaper.buyTicket());
    }

    @Test
    @DisplayName("Admin password check and paper refill limits")
    void adminFunctions() throws Exception {
        assertTrue(machine.checkAdminPassword("admin123".toCharArray()));
        assertFalse(machine.checkAdminPassword("wrong".toCharArray()));

        assertThrows(InvalidSelectionException.class, () -> machine.refillPaper(0));
        assertThrows(InvalidSelectionException.class, () -> machine.refillPaper(91));
        machine.refillPaper(90);
        assertEquals(TicketMachine.MAX_PAPER, machine.getPaperCount());
    }
}