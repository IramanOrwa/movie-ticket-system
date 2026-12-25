package models;

public class Movie {
    private String movieId;
    private String title;
    private String showTime;
    private boolean[] seats; // 10 ta seat (0-9)

    public Movie(String movieId, String title, String showTime, int totalSeats) {
        this.movieId = movieId;
        this.title = title;
        this.showTime = showTime;
        this.seats = new boolean[totalSeats]; // default false (khali)
    }

    public String getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public String getShowTime() { return showTime; }
    public boolean[] getSeats() { return seats; }

    public boolean isSeatBooked(int seatNumber) {
        return seats[seatNumber - 1];
    }

    public void bookSeat(int seatNumber) {
        seats[seatNumber - 1] = true;
    }

    public void displaySeats() {
        System.out.print("Seats: ");
        for (int i = 0; i < seats.length; i++) {
            if (seats[i]) {
                System.out.print("[X] ");
            } else {
                System.out.print("[" + (i + 1) + "] ");
            }
        }
        System.out.println(" (X = Booked)");
    }
}
