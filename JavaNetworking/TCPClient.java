import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TCPClient {
    private static final String HOST = "localhost";
    private static final int PORT = 5000;

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PORT);
             BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter output = new PrintWriter(socket.getOutputStream(), true)) {

            output.println("Hello Server!");
            System.out.println("Server says: " + input.readLine());
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
            System.out.println("Make sure TCPServer is running first.");
        }
    }
}
