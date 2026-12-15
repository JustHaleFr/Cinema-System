package cinema.network;

import cinema.service.CinemaSystem;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

// Waits for clients. Every client gets its own thread (ClientHandler).
public class ReservationServer implements Runnable {
    public static final int PORT_NUMBER = 5050; // must be higher than 1023

    private ServerSocket serverSocket;
    private CinemaSystem system;

    public ReservationServer(CinemaSystem system) throws IOException {
        this.system = system;
        serverSocket = new ServerSocket(PORT_NUMBER);
    }

    @Override
    public void run() {
        try {
            while (true) {
                Socket socket = serverSocket.accept(); // wait for a connection request
                ClientHandler handler = new ClientHandler(socket, system);
                Thread t = new Thread(handler);
                t.start();
            }
        } catch (IOException e) {
            System.out.println("Trouble with a connection " + e);
        }
    }
}
