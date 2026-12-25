package services;

import exceptions.InvalidInputException;
import exceptions.SeatAlreadyBookedException;
import models.*;

import java.util.ArrayList;
import java.util.List;

public class BookingService {
    private List<Movie> movies = new ArrayList<>();
    private List<Ticket> bookedTickets = new ArrayList<>();

    public BookingService() {
        // Default Movies (39 seats each)
        movies.add(new Movie("M1", "Dhurandhar 2: The Revenge", "03:00 PM", 39));
        movies.add(new Movie("M2", "Ramayana: Part 1", "06:30 PM", 39));
        movies.add(new Movie("M3", "Drishyam 3: The Conclusion", "09:15 PM", 39));
    }

    public void showMovies() {
        System.out.println("\n--- NOW SHOWING ---");
        for (int i = 0; i < movies.size(); i++) {
            Movie m = movies.get(i);
            System.out.println((i + 1) + ". " + m.getTitle() + " | Time: " + m.getShowTime());
            m.displaySeats();
        }
    }

    public Movie getMovieByIndex(int index) throws InvalidInputException {
        if (index < 1 || index > movies.size()) {
            throw new InvalidInputException("Invalid movie selection! Please choose 1 to " + movies.size());
        }
        return movies.get(index - 1);
    }

    public Ticket bookTicket(String customerName, int movieIndex, int seatNumber, int ticketType)
            throws InvalidInputException, SeatAlreadyBookedException {
        
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new InvalidInputException("Customer name cannot be empty!");
        }

        Movie movie = getMovieByIndex(movieIndex);

        if (seatNumber < 1 || seatNumber > movie.getSeats().length) {
            throw new InvalidInputException("Invalid seat number! Choose between 1 and " + movie.getSeats().length);
        }

        if (movie.isSeatBooked(seatNumber)) {
            throw new SeatAlreadyBookedException("Seat " + seatNumber + " is already booked for " + movie.getTitle() + "!");
        }

        Ticket ticket;
        if (ticketType == 1) {
            ticket = new RegularTicket(customerName, movie, seatNumber);
        } else if (ticketType == 2) {
            ticket = new VIPTicket(customerName, movie, seatNumber);
        } else {
            throw new InvalidInputException("Invalid ticket type! Choose 1 (Regular) or 2 (VIP).");
        }

        movie.bookSeat(seatNumber);
        bookedTickets.add(ticket);
        return ticket;
    }

    public void showAllBookings() {
        System.out.println("\n--- ALL BOOKED TICKETS (Total: " + Ticket.getTotalTicketsSold() + ") ---");
        if (bookedTickets.isEmpty()) {
            System.out.println("No tickets booked yet.");
            return;
        }
        for (Ticket t : bookedTickets) {
            t.displayTicketDetails();
        }
    }
}
