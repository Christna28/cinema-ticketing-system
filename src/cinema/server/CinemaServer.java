package cinema.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CinemaServer {
    private final int port;
    private final ExecutorService clients = Executors.newCachedThreadPool();
    private final ServerCommandProcessor processor;

    public CinemaServer(int port) {
        this.port = port;
        DataStore dataStore = new DataStore();
        ReplicationManager replicationManager = new ReplicationManager(Path.of("data", "replica"));
        SeatLockManager seatLockManager = new SeatLockManager(dataStore, replicationManager);
        BookingRequestScheduler scheduler = new BookingRequestScheduler();
        this.processor = new ServerCommandProcessor(dataStore, seatLockManager, scheduler, replicationManager);
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Cinema server started on port " + port);
            while (true) {
                Socket socket = serverSocket.accept();
                clients.submit(new ClientHandler(socket, processor));
            }
        }
    }
}

