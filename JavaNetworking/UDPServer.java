import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class UDPServer {
    private static final int PORT = 5001;

    public static void main(String[] args) {
        byte[] receiveBuffer = new byte[1024];
        System.out.println("UDP Server Waiting...");

        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            DatagramPacket request = new DatagramPacket(receiveBuffer, receiveBuffer.length);
            socket.receive(request);

            String message = new String(request.getData(), request.getOffset(),
                    request.getLength(), StandardCharsets.UTF_8);
            System.out.println("Client says: " + message);

            byte[] replyBytes = "Hello Client!".getBytes(StandardCharsets.UTF_8);
            InetAddress clientAddress = request.getAddress();
            DatagramPacket response = new DatagramPacket(
                    replyBytes, replyBytes.length, clientAddress, request.getPort());
            socket.send(response);
        } catch (IOException e) {
            System.out.println("UDP server error: " + e.getMessage());
        }
    }
}
