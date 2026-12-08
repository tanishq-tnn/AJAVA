import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

/** Console chat client. Run this class in multiple terminals. */
public class ChatClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             Scanner keyboard = new Scanner(System.in)) {
            BufferedReader input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            PrintWriter output = new PrintWriter(socket.getOutputStream(), true);

            System.out.println(input.readLine());
            System.out.print("Username: ");
            String username = keyboard.nextLine().trim();
            output.println(username);
            System.out.println(input.readLine());

            Thread receiver = new Thread(() -> {
                try {
                    String message;
                    while ((message = input.readLine()) != null) {
                        System.out.println("\n" + message);
                        System.out.print("> ");
                    }
                    System.out.println("\nServer closed the connection.");
                } catch (IOException e) {
                    System.out.println("\nDisconnected from server.");
                }
            }, "chat-message-receiver");
            receiver.setDaemon(true);
            receiver.start();

            System.out.println("Chat started. Enter a message; type /quit to exit.");
            System.out.print("> ");
            while (keyboard.hasNextLine()) {
                String message = keyboard.nextLine();
                output.println(message);
                if (message.trim().equalsIgnoreCase("/quit")) break;
                System.out.print("> ");
            }
        } catch (IOException e) {
            System.err.println("Could not connect to " + SERVER_HOST + ":" + SERVER_PORT
                    + ". Start the server first. Details: " + e.getMessage());
        }
    }
}
