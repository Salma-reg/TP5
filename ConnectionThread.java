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
 * TP5 - Part 3/4 : one thread per client, with thread-safe shared counters.
 *
 * ConnectionThread handles a SINGLE client connection. The server creates one
 * ConnectionThread for each new connection and starts it, so the main thread
 * stays free to accept other clients.
 *
 * Part 4 (Step 10): the two shared counters in MultithreadedTCPServer are now
 * AtomicInteger. We use incrementAndGet() / decrementAndGet(), which are atomic,
 * so no increment is lost even when 50 threads do it at the same time.
 *   - activeClients  : +1 when the thread starts, -1 in cleanup();
 *   - totalMessages  : +1 for each line sent by any client.
 */
public class ConnectionThread extends Thread {

    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private Socket clientSocket;
    private int clientId;

    public ConnectionThread(Socket clientSocket, int clientId) {
        this.clientSocket = clientSocket;
        this.clientId = clientId;
        setName("ClientHandler-" + clientId);
    }

    @Override
    public void run() {
        // A new client is active now (atomic +1).
        MultithreadedTCPServer.activeClients.incrementAndGet();

        String ip = clientSocket.getInetAddress().getHostAddress();
        System.out.println("[" + LocalDateTime.now().format(TIME) + "] Client #"
                + clientId + " connected from " + ip);
        MultithreadedTCPServer.printThreadStats(); // Step 15: stats on connection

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
                // Count this message (atomic +1, no lost update).
                MultithreadedTCPServer.totalMessages.incrementAndGet();
                out.println(ip + ": " + line); // echo back
            }

        } catch (IOException e) {
            System.err.println("Client " + clientId + " error: " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    /*
     * cleanup() is in a finally block so the socket is ALWAYS closed, whatever
     * happens in run(). It also decrements activeClients and prints the two
     * shared counters.
     */
    private void cleanup() {
        try {
            clientSocket.close();
        } catch (IOException e) {
            // closing anyway
        }
        MultithreadedTCPServer.activeClients.decrementAndGet(); // atomic -1

        System.out.println("[" + LocalDateTime.now().format(TIME) + "] Client #"
                + clientId + " disconnected. activeClients = "
                + MultithreadedTCPServer.activeClients.get()
                + ", totalMessages = " + MultithreadedTCPServer.totalMessages.get());
        MultithreadedTCPServer.printThreadStats(); // Step 15: stats on disconnection
    }
}
