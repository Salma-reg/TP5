import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.OutputStreamWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/*
 * TP5 - Part 5, Step 12 : the same work as ConnectionThread, but as a Runnable.
 *
 * ClientHandler implements Runnable instead of extending Thread. It contains
 * exactly the same code (constructor, run(), cleanup()), but it does NOT create
 * its own thread: it is given to a thread pool (ExecutorService) which decides
 * which pool thread will run it. This is why we implement Runnable here.
 *
 * It uses the shared counters of ThreadPoolTCPServer (AtomicInteger) and calls
 * printThreadStats() at each connection and disconnection (Step 15).
 */
public class ClientHandler implements Runnable {

    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private Socket clientSocket;
    private int clientId;

    public ClientHandler(Socket clientSocket, int clientId) {
        this.clientSocket = clientSocket;
        this.clientId = clientId;
    }

    @Override
    public void run() {
        ThreadPoolTCPServer.activeClients.incrementAndGet();

        String ip = clientSocket.getInetAddress().getHostAddress();
        System.out.println("[" + LocalDateTime.now().format(TIME) + "] Client #"
                + clientId + " connected from " + ip
                + " (handled by " + Thread.currentThread().getName() + ")");
        ThreadPoolTCPServer.printThreadStats(); // Step 15: stats on connection

        try (BufferedReader in = new BufferedReader(new InputStreamReader(
                     clientSocket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(
                     clientSocket.getOutputStream(), StandardCharsets.UTF_8), true)) {

            out.println("Welcome! You are client #" + clientId
                    + ". Type 'quit' to leave.");

            String line;
            while ((line = in.readLine()) != null) {
                if (line.equals("quit")) {
                    out.println("Goodbye client #" + clientId + "!");
                    break;
                }
                ThreadPoolTCPServer.totalMessages.incrementAndGet();
                out.println(ip + ": " + line);
            }

        } catch (IOException e) {
            System.err.println("Client " + clientId + " error: " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    private void cleanup() {
        try {
            clientSocket.close();
        } catch (IOException e) {
            // closing anyway
        }
        ThreadPoolTCPServer.activeClients.decrementAndGet();

        System.out.println("[" + LocalDateTime.now().format(TIME) + "] Client #"
                + clientId + " disconnected. activeClients = "
                + ThreadPoolTCPServer.activeClients.get()
                + ", totalMessages = " + ThreadPoolTCPServer.totalMessages.get());
        ThreadPoolTCPServer.printThreadStats(); // Step 15: stats on disconnection
    }
}
