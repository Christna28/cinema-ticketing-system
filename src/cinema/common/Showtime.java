package cinema.common;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Showtime implements Serializable {
    private final String showtimeId;
    private final Movie movie;
    private final String hallName;
    private final LocalDateTime startTime;
    private final double price;

    public Showtime(String showtimeId, Movie movie, String hallName, LocalDateTime startTime, double price) {
        this.showtimeId = showtimeId;
        this.movie = movie;
        this.hallName = hallName;
        this.startTime = startTime;
        this.price = price;
    }

    public String getShowtimeId() {
        return showtimeId;
    }

    public Movie getMovie() {
        return movie;
    }

    public String getHallName() {
        return hallName;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return movie.getTitle() + " | " + hallName + " | "
                + startTime.format(DateTimeFormatter.ofPattern("MM-dd HH:mm"))
                + " | RM " + String.format("%.2f", price);
    }
}

