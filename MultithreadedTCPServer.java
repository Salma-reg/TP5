import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

/*
 * TP5 - Part 3/4 : the multithreaded server (thread per client)
 *
 * The main thread ONLY accepts connections; each client is handled by its own
 * ConnectionThread. IDs (1, 2, 3, ...) are given by the main thread.
 *
 * Part 4 (Step 10): the two shared counters are now AtomicInteger instead of
 * plain int. incrementAndGet() / decrementAndGet() do the read-modify-write in
 * ONE atomic step, so two threads can no longer lose an increment. The race
 * condition of Step 9 disappears: totalMessages now ends exactly at N * M.
 */
public class MultithreadedTCPServer {

    private static final int DEFAULT_PORT = 8081;

    // Shared counters, now thread-safe (Step 10).
    static AtomicInteger activeClients = new AtomicInteger(0);
    static AtomicInteger totalMessages = new AtomicInteger(0);

    private final int port;
    private int nextClientId = 0; // given by the main thread only

    public MultithreadedTCPServer(int port) {
        this.port = port;
    }

    public MultithreadedTCPServer() {
        this(DEFAULT_PORT);
    }

    public void launch() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Multithreaded server started on port " + port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                int clientId = ++nextClientId;
                new ConnectionThread(clientSocket, clientId).start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    // Step 15: same method as in ThreadPoolTCPServer, to compare the two servers.
    static void printThreadStats() {
        Runtime runtime = Runtime.getRuntime();
        System.out.println("=== Thread statistics ===");
        System.out.println("Active threads: " + Thread.activeCount());
        System.out.println("Memory used: "
                + (runtime.totalMemory() - runtime.freeMemory()) / 1024 + " KB");
    }

    @Override
    public String toString() {
        return "MultithreadedTCPServer on port " + port;
    }

    public static void main(String[] args) {
        MultithreadedTCPServer server = (args.length >= 1)
                ? new MultithreadedTCPServer(Integer.parseInt(args[0]))
                : new MultithreadedTCPServer();
        server.launch();
    }
}
