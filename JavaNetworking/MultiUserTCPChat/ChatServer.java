import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Multi-client TCP chat server. */
public class ChatServer {
    private static final int PORT = 5000;
    private static final Set<ClientHandler> CLIENTS = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        System.out.println("Starting TCP Chat Server...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server listening on port " + PORT);
            System.out.println("Waiting for clients. Press Ctrl+C to stop.");
            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler client = new ClientHandler(socket, CLIENTS);
                CLIENTS.add(client);
                client.start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    static void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : CLIENTS) {
            if (client != sender) client.sendMessage(message);
        }
        System.out.println(message);
    }

    static void removeClient(ClientHandler client) {
        CLIENTS.remove(client);
    }
}
