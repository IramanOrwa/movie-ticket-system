package models;

public abstract class Ticket {
    // Static & Final keywords
    private static int ticketCounter = 1000;
    public static final double VAT_RATE = 0.15;

    private String ticketId;
    private String customerName;
    private Movie movie;
    private int seatNumber;
    protected double basePrice;

    public Ticket(String customerName, Movie movie, int seatNumber, double basePrice) {
        this.ticketId = "TKT-" + (++ticketCounter);
        this.customerName = customerName;
        this.movie = movie;
        this.seatNumber = seatNumber;
        this.basePrice = basePrice;
    }

    // Abstract method (Polymorphism)
    public abstract double calculatePrice();

    public String getTicketId() { return ticketId; }
    public String getCustomerName() { return customerName; }
    public Movie getMovie() { return movie; }
    public int getSeatNumber() { return seatNumber; }

    public static int getTotalTicketsSold() {
        return ticketCounter - 1000;
    }

    public void displayTicketDetails() {
        System.out.println("========================================");
        System.out.println("            MOVIE TICKET                ");
        System.out.println("========================================");
        System.out.println("Ticket ID    : " + ticketId);
        System.out.println("Customer     : " + customerName);
        System.out.println("Movie        : " + movie.getTitle());
        System.out.println("Show Time    : " + movie.getShowTime());
        System.out.println("Seat Number  : " + seatNumber);
    }
}
