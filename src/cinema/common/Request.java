package cinema.common;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Request implements Serializable {
    private final Command command;
    private String clientId;
    private String username;
    private String password;
    private String showtimeId;
    private final List<String> seatIds = new ArrayList<>();
    private int priority;

    public Request(Command command) {
        this.command = command;
    }

    public Command getCommand() {
        return command;
    }

    public String getClientId() {
        return clientId;
    }

    public Request clientId(String clientId) {
        this.clientId = clientId;
        return this;
    }

    public String getUsername() {
        return username;
    }

    public Request username(String username) {
        this.username = username;
        return this;
    }

    public String getPassword() {
        return password;
    }

    public Request password(String password) {
        this.password = password;
        return this;
    }

    public String getShowtimeId() {
        return showtimeId;
    }

    public Request showtimeId(String showtimeId) {
        this.showtimeId = showtimeId;
        return this;
    }

    public List<String> getSeatIds() {
        return seatIds;
    }

    public Request seatId(String seatId) {
        this.seatIds.add(seatId);
        return this;
    }

    public int getPriority() {
        return priority;
    }

    public Request priority(int priority) {
        this.priority = priority;
        return this;
    }
}

