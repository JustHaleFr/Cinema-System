package cinema.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

// The client side: connects to the server, sends a message and reads the answer.
public class ReservationClient {
    private Socket socket;
    private BufferedReader fromServer;
    private PrintWriter toServer;

    public ReservationClient(String host) throws IOException {
        socket = new Socket(host, ReservationServer.PORT_NUMBER);
        fromServer = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        toServer = new PrintWriter(socket.getOutputStream(), true);
    }

    public String send(String message) throws IOException {
        toServer.println(message);
        String answer = fromServer.readLine();
        if (answer == null) {
            return "Error: the server is closed";
        }
        return answer;
    }

    public void close() throws IOException {
        fromServer.close();
        toServer.close();
        socket.close();
    }
}
