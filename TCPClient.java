import java.net.Socket;
import java.net.ConnectException;
import java.net.UnknownHostException;
import java.io.BufferedReader;
import java.io.Console;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.OutputStreamWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/*
 * TP3 - Part 2 : TCP client
 *
 * Connects to the TCP server, then in a loop: reads a line typed by the user,
 * sends it to the server, reads the server's echo and prints it.
 *
 * Step 5: errors are reported with a clear message instead of a stack trace
 * (server not started, or server closing the connection while we run).
 *
 * Run:
 *   java TCPClient localhost 8081
 */
public class TCPClient {

    private final String host;
    private final int port;

    public TCPClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void start() {
        // try-with-resources: the socket and streams close automatically.
        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(
                     socket.getOutputStream(), StandardCharsets.UTF_8), true)) {

            System.out.println("Connected to " + host + ":" + port
                    + " (type /quit to leave)");

            BufferedReader keyboard = openKeyboard();
            String line;
            while ((line = keyboard.readLine()) != null) {
                if (line.equals("/quit")) {
                    break; // user asked to leave
                }

                // Send the line to the server (UTF-8, autoflush is on).
                out.println(line);

                // Read the server's echo.
                String response = in.readLine();
                if (response == null) {
                    // The server closed the connection while we were running.
                    System.out.println("The server closed the connection.");
                    break;
                }
                System.out.println(response);
            }

        } catch (UnknownHostException e) {
            System.err.println("Error: unknown host \"" + host + "\".");
        } catch (ConnectException e) {
            // Thrown when nothing is listening on that port (server not started).
            System.err.println("Error: could not connect to " + host + ":" + port
                    + " - is the server started?");
        } catch (IOException e) {
            System.err.println("Connection error: " + e.getMessage());
        }

        System.out.println("Client stopped.");
    }

    // Keyboard reader: console in a terminal, System.in otherwise (e.g. in an IDE).
    private static BufferedReader openKeyboard() {
        Console console = System.console();
        if (console != null) {
            return new BufferedReader(console.reader());
        }
        return new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8));
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Usage: java TCPClient <host> <port>");
            System.exit(1);
        }
        new TCPClient(args[0], Integer.parseInt(args[1])).start();
    }
}
