package cinema.client;

import cinema.common.Command;
import cinema.common.Request;
import cinema.common.Response;
import cinema.common.Showtime;
import cinema.common.TicketOrder;

import java.util.List;

public class SmokeTest {
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 5050;
        CinemaClientConnection connection = new CinemaClientConnection(host, port);

        Response login = connection.send(new Request(Command.LOGIN).username("cashier1").password("123456"));
        require(login.isSuccess(), "cashier1 login should succeed");

        Response list = connection.send(new Request(Command.LIST_SHOWTIMES).clientId("smoke-a"));
        require(list.isSuccess(), "showtime list should load");
        @SuppressWarnings("unchecked")
        List<Showtime> showtimes = (List<Showtime>) list.getPayload();
        String showtimeId = showtimes.get(0).getShowtimeId();

        Response firstLock = connection.send(new Request(Command.LOCK_SEAT)
                .clientId("smoke-a")
                .showtimeId(showtimeId)
                .seatId("A1")
                .seatId("A2")
                .priority(1));
        require(firstLock.isSuccess(), "first client should lock A1 and A2");

        Response secondLock = connection.send(new Request(Command.LOCK_SEAT)
                .clientId("smoke-b")
                .showtimeId(showtimeId)
                .seatId("A1")
                .priority(10));
        require(!secondLock.isSuccess(), "second client should not lock A1");

        Response booking = connection.send(new Request(Command.CONFIRM_BOOKING)
                .clientId("smoke-a")
                .showtimeId(showtimeId)
                .seatId("A1")
                .seatId("A2"));
        require(booking.isSuccess(), "booking should confirm after lock");
        TicketOrder order = (TicketOrder) booking.getPayload();
        System.out.println("Smoke test passed: " + order);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
