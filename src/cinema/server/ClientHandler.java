package cinema.server;

import cinema.common.Request;
import cinema.common.Response;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ServerCommandProcessor processor;

    public ClientHandler(Socket socket, ServerCommandProcessor processor) {
        this.socket = socket;
        this.processor = processor;
    }

    @Override
    public void run() {
        try (socket;
             ObjectOutputStream output = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream input = new ObjectInputStream(socket.getInputStream())) {
            Object object = input.readObject();
            Response response;
            if (object instanceof Request request) {
                response = processor.process(request);
            } else {
                response = Response.fail("Unknown request payload.");
            }
            output.writeObject(response);
            output.flush();
        } catch (Exception ignored) {
            // A demo server should keep running even when one client disconnects badly.
        }
    }
}

