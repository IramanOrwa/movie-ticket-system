package models;

public class RegularTicket extends Ticket {
    public RegularTicket(String customerName, Movie movie, int seatNumber) {
        super(customerName, movie, seatNumber, 350.0);
    }

    @Override
    public double calculatePrice() {
        return basePrice + (basePrice * VAT_RATE);
    }

    @Override
    public void displayTicketDetails() {
        super.displayTicketDetails();
        System.out.println("Ticket Type  : Regular");
        System.out.printf("Total Price  : %.2f BDT (incl. 15%% VAT)%n", calculatePrice());
        System.out.println("========================================");
    }
}
