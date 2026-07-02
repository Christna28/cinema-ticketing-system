package cinema.common;

import java.io.Serializable;

public enum Command implements Serializable {
    LOGIN,
    LIST_SHOWTIMES,
    GET_SEATS,
    LOCK_SEAT,
    RELEASE_LOCKS,
    CONFIRM_BOOKING,
    ADD_SHOWTIME,
    GET_MONITOR,
    RESTORE_FROM_REPLICA
}
