import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Set;

/** Handles one connected chat client in its own thread. */
public class ClientHandler extends Thread {
    private final Socket socket;
    private final Set<ClientHandler> clients;
    private PrintWriter output;
    private String username = "Guest";

    public ClientHandler(Socket socket, Set<ClientHandler> clients) {
        this.socket = socket;
        this.clients = clients;
    }

    @Override
    public void run() {
        try (BufferedReader input = new BufferedReader(
                new InputStreamReader(socket.getInputStream()))) {
            output = new PrintWriter(socket.getOutputStream(), true);
            output.println("Enter your username:");

            String requestedName = input.readLine();
            if (requestedName == null || requestedName.trim().isEmpty()) {
                requestedName = "Guest";
            }
            username = requestedName.trim();
            output.println("Welcome, " + username + "! Type /quit to leave.");
            ChatServer.broadcast("[SERVER] " + username + " joined the chat.", this);

            String message;
            while ((message = input.readLine()) != null) {
                if (message.trim().equalsIgnoreCase("/quit")) break;
                if (!message.trim().isEmpty()) {
                    ChatServer.broadcast(username + ": " + message, this);
                }
            }
        } catch (IOException e) {
            System.out.println(username + " connection ended: " + e.getMessage());
        } finally {
            ChatServer.removeClient(this);
            ChatServer.broadcast("[SERVER] " + username + " left the chat.", this);
            try {
                socket.close();
            } catch (IOException ignored) {
                // Socket is already closed.
            }
        }
    }

    public void sendMessage(String message) {
        if (output != null) output.println(message);
    }
}
