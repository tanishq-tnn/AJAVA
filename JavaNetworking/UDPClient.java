import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class UDPClient {
    private static final String HOST = "localhost";
    private static final int PORT = 5001;

    public static void main(String[] args) {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(5000);
            byte[] sendBuffer = "Hello Server!".getBytes(StandardCharsets.UTF_8);
            InetAddress address = InetAddress.getByName(HOST);

            DatagramPacket request = new DatagramPacket(
                    sendBuffer, sendBuffer.length, address, PORT);
            socket.send(request);

            byte[] receiveBuffer = new byte[1024];
            DatagramPacket response = new DatagramPacket(receiveBuffer, receiveBuffer.length);
            socket.receive(response);

            String reply = new String(response.getData(), response.getOffset(),
                    response.getLength(), StandardCharsets.UTF_8);
            System.out.println("Server says: " + reply);
        } catch (IOException e) {
            System.out.println("UDP client error: " + e.getMessage());
            System.out.println("Make sure UDPServer is running first.");
        }
    }
}
