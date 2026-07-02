package cinema.client;

import cinema.common.Request;
import cinema.common.Response;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class CinemaClientConnection {
    private final String host;
    private final int port;

    public CinemaClientConnection(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public Response send(Request request) throws Exception {
        try (Socket socket = new Socket(host, port);
             ObjectOutputStream output = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream input = new ObjectInputStream(socket.getInputStream())) {
            output.writeObject(request);
            output.flush();
            Object object = input.readObject();
            if (object instanceof Response response) {
                return response;
            }
            return Response.fail("Invalid response from server.");
        }
    }
}

