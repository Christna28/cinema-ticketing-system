package cinema.common;

import java.io.Serializable;

public class Seat implements Serializable {
    private final String seatId;
    private final String row;
    private final int number;
    private SeatStatus status;
    private String lockedByClientId;

    public Seat(String seatId, String row, int number) {
        this.seatId = seatId;
        this.row = row;
        this.number = number;
        this.status = SeatStatus.AVAILABLE;
    }

    public Seat(Seat other) {
        this.seatId = other.seatId;
        this.row = other.row;
        this.number = other.number;
        this.status = other.status;
        this.lockedByClientId = other.lockedByClientId;
    }

    public String getSeatId() {
        return seatId;
    }

    public String getRow() {
        return row;
    }

    public int getNumber() {
        return number;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public void setStatus(SeatStatus status) {
        this.status = status;
    }

    public String getLockedByClientId() {
        return lockedByClientId;
    }

    public void setLockedByClientId(String lockedByClientId) {
        this.lockedByClientId = lockedByClientId;
    }
}

