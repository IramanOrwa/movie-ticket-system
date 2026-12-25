import exceptions.InvalidInputException;
import exceptions.SeatAlreadyBookedException;
import models.Movie;
import models.Ticket;
import services.BookingService;

import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BookingService service = new BookingService();
        boolean running = true;

        System.out.println("========================================");
        System.out.println("   MOVIE TICKET MANAGEMENT SYSTEM       ");
        System.out.println("========================================");

        while (running) {
            System.out.println("\n1. View Movies & Available Seats");
            System.out.println("2. Book a Ticket");
            System.out.println("3. View All Bookings");
            System.out.println("4. Exit");
            System.out.print("Select an option: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline

                switch (choice) {
                    case 1:
                        service.showMovies();
                        break;

                    case 2:
                        service.showMovies();
                        System.out.print("\nEnter Customer Name: ");
                        String name = scanner.nextLine();

                        System.out.print("Select Movie Number: ");
                        int movieIndex = scanner.nextInt();

                        Movie selected = service.getMovieByIndex(movieIndex);
                        selected.displaySeats();

                        System.out.print("Select Seat Number (1-10): ");
                        int seatNum = scanner.nextInt();

                        System.out.print("Ticket Type (1 = Regular 350 BDT, 2 = VIP 800 BDT): ");
                        int type = scanner.nextInt();

                        Ticket ticket = service.bookTicket(name, movieIndex, seatNum, type);
                        System.out.println("\nTicket Booked Successfully!");
                        ticket.displayTicketDetails();
                        break;

                    case 3:
                        service.showAllBookings();
                        break;

                    case 4:
                        System.out.println("Thank you for using Movie Ticket Management System!");
                        running = false;
                        break;

                    default:
                        System.out.println("Error: Please enter a number between 1 and 4.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Input Error: Please enter valid numbers only!");
                scanner.nextLine(); // clear invalid input
            } catch (InvalidInputException | SeatAlreadyBookedException e) {
                System.out.println("Booking Error: " + e.getMessage());
            }
        }
        scanner.close();
    }
}
