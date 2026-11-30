
package in.stonedelivery.product;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "movie_shows")
public class MovieShow {

    @Id
    private String id;

    private String movieId;
    private String movieTitle;

    private String city;
    private String theatre;
    private String screen;

    private LocalDate showDate;

    // Keep this as String because existing MongoDB records store times as strings.
    private String showTime;

    private long ticketPricePaise;

    private int seatRows;
    private int seatsPerRow;

    private boolean active;

    private List<String> bookedSeats;

    public MovieShow() {
        this.active = true;
        this.seatRows = 10;
        this.seatsPerRow = 10;
        this.bookedSeats = new ArrayList<>();
        this.ticketPricePaise = 0;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMovieId() {
        return movieId;
    }

    public void setMovieId(String movieId) {
        this.movieId = movieId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getTheatre() {
        return theatre;
    }

    public void setTheatre(String theatre) {
        this.theatre = theatre;
    }

    public String getScreen() {
        return screen;
    }

    public void setScreen(String screen) {
        this.screen = screen;
    }

    public LocalDate getShowDate() {
        return showDate;
    }

    public void setShowDate(LocalDate showDate) {
        this.showDate = showDate;
    }

    public String getShowTime() {
        return showTime;
    }

    public void setShowTime(String showTime) {
        this.showTime = showTime;
    }

    public long getTicketPricePaise() {
        return ticketPricePaise;
    }

    public void setTicketPricePaise(long ticketPricePaise) {
        this.ticketPricePaise = ticketPricePaise;
    }

    public double getTicketPrice() {
        return ticketPricePaise / 100.0;
    }

    public void setTicketPrice(double ticketPrice) {
        this.ticketPricePaise = Math.round(ticketPrice * 100);
    }

    public int getSeatRows() {
        return seatRows;
    }

    public void setSeatRows(int seatRows) {
        this.seatRows = seatRows;
    }

    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    public void setSeatsPerRow(int seatsPerRow) {
        this.seatsPerRow = seatsPerRow;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<String> getBookedSeats() {
        return bookedSeats;
    }

    public void setBookedSeats(List<String> bookedSeats) {
        this.bookedSeats = bookedSeats;
    }

    public void addBookedSeat(String seat) {
        if (this.bookedSeats == null) {
            this.bookedSeats = new ArrayList<>();
        }

        if (!this.bookedSeats.contains(seat)) {
            this.bookedSeats.add(seat);
        }
    }

    public boolean isSeatBooked(String seat) {
        return bookedSeats != null && bookedSeats.contains(seat);
    }
}
