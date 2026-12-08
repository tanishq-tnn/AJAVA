import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPServer {
    private static final int PORT = 5000;

    public static void main(String[] args) {
        System.out.println("Server waiting for client...");
        try (ServerSocket serverSocket = new ServerSocket(PORT);
             Socket socket = serverSocket.accept();
             BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter output = new PrintWriter(socket.getOutputStream(), true)) {

            System.out.println("Client connected!");
            String message = input.readLine();
            System.out.println("Client says: " + message);
            output.println("Hello Client! Message received.");
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}
