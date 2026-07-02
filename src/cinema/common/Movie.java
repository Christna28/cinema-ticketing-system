package cinema.common;

import java.io.Serializable;

public class Movie implements Serializable {
    private final String movieId;
    private final String title;
    private final int durationMinutes;
    private final String rating;

    public Movie(String movieId, String title, int durationMinutes, String rating) {
        this.movieId = movieId;
        this.title = title;
        this.durationMinutes = durationMinutes;
        this.rating = rating;
    }

    public String getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public String getRating() {
        return rating;
    }
}

