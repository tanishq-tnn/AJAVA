import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;

public class URLConnectionDemo {
    public static void main(String[] args) {
        try {
            URL url = new URL("https://www.example.com/");
            URLConnection connection = url.openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            System.out.println("Content Type: " + connection.getContentType());
            System.out.println("Content Length: " + connection.getContentLengthLong());
            System.out.println("\nFirst lines of response:");

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()))) {
                String line;
                int count = 0;
                while ((line = reader.readLine()) != null && count < 10) {
                    System.out.println(line);
                    count++;
                }
            }
        } catch (IOException e) {
            System.out.println("Unable to read URL: " + e.getMessage());
        }
    }
}
