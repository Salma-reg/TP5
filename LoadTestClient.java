import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.OutputStreamWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/*
 * TP5 - Part 4, Step 9 : load test client
 *
 * Starts N threads (default 50). Each thread opens its own connection to the
 * server, sends M lines (default 1000) as fast as possible, reads each echo,
 * then sends "quit" and closes. When everything is finished, the server should
 * show activeClients = 0 and totalMessages = N * M.
 *
 * Run (restart the server before each run):
 *   java LoadTestClient localhost 8081
 *   java LoadTestClient localhost 8081 50 1000   (host port N M)
 */
public class LoadTestClient {

    private static final int DEFAULT_N = 50;   // number of clients
    private static final int DEFAULT_M = 1000; // messages per client

    public static void main(String[] args) throws InterruptedException {
        String host = (args.length >= 1) ? args[0] : "localhost";
        int port    = (args.length >= 2) ? Integer.parseInt(args[1]) : 8081;
        int n       = (args.length >= 3) ? Integer.parseInt(args[2]) : DEFAULT_N;
        int m       = (args.length >= 4) ? Integer.parseInt(args[3]) : DEFAULT_M;

        System.out.println("Load test: " + n + " clients x " + m
                + " messages = " + ((long) n * m) + " expected total");

        long start = System.currentTimeMillis();

        // Create and start the N client threads.
        Thread[] clients = new Thread[n];
        for (int i = 0; i < n; i++) {
            final int id = i;
            clients[i] = new Thread(() -> runOneClient(host, port, m, id));
            clients[i].start();
        }
        // Wait for all of them to finish.
        for (Thread t : clients) {
            t.join();
        }

        long duration = System.currentTimeMillis() - start;
        System.out.println("All " + n + " clients finished in " + duration + " ms.");
    }

    // One client: connect, send m lines (reading each echo), then quit.
    private static void runOneClient(String host, int port, int m, int id) {
        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(
                     socket.getOutputStream(), StandardCharsets.UTF_8), true)) {

            in.readLine(); // read the welcome message

            for (int j = 0; j < m; j++) {
                out.println("message " + j + " from client " + id);
                in.readLine(); // read the echo (keeps us in step with the server)
            }

            out.println("quit");
            in.readLine(); // read the goodbye
        } catch (IOException e) {
            System.err.println("Client " + id + " error: " + e.getMessage());
        }
    }
}
