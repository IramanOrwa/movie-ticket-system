package models;

public class VIPTicket extends Ticket {
    private static final double VIP_LOUNGE_CHARGE = 200.0;

    public VIPTicket(String customerName, Movie movie, int seatNumber) {
        super(customerName, movie, seatNumber, 600.0);
    }

    @Override
    public double calculatePrice() {
        double subtotal = basePrice + VIP_LOUNGE_CHARGE;
        return subtotal + (subtotal * VAT_RATE);
    }

    @Override
    public void displayTicketDetails() {
        super.displayTicketDetails();
        System.out.println("Ticket Type  : VIP (Includes Lounge & Popcorn)");
        System.out.printf("Total Price  : %.2f BDT (incl. 15%% VAT)%n", calculatePrice());
        System.out.println("========================================");
    }
}
