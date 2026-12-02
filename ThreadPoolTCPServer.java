import java.net.ServerSocket;
import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/*
 * TP5 - Part 5 : server based on a thread pool
 *
 * Instead of creating one new thread per client (which uses ~1 MB of stack each
 * and is limited by the OS), a FIXED number of threads take the connections one
 * after another. Each new connection is wrapped in a ClientHandler (Runnable)
 * and submitted to the ExecutorService; a free pool thread runs it.
 *
 *   Step 12 : the pool itself (Executors.newFixedThreadPool).
 *   Step 14 : graceful shutdown when the user types "stop" on the console.
 *   Step 15 : printThreadStats() called on each connection/disconnection.
 *
 * Run:
 *   java ThreadPoolTCPServer 8081        (pool of 3 by default)
 *   java ThreadPoolTCPServer 8081 10     (port 8081, pool of 10)
 */
public class ThreadPoolTCPServer {

    private static final int DEFAULT_PORT = 8081;
    private static final int DEFAULT_POOL = 3;

    // Shared counters (thread-safe), like the thread-per-client server.
    static AtomicInteger activeClients = new AtomicInteger(0);
    static AtomicInteger totalMessages = new AtomicInteger(0);

    private final int port;
    private final int poolSize;
    private int nextClientId = 0; // given by the main thread only

    private ServerSocket serverSocket;
    private ExecutorService threadPool;

    public ThreadPoolTCPServer(int port, int poolSize) {
        this.port = port;
        this.poolSize = poolSize;
    }

    public ThreadPoolTCPServer(int port) {
        this(port, DEFAULT_POOL);
    }

    public ThreadPoolTCPServer() {
        this(DEFAULT_PORT, DEFAULT_POOL);
    }

    public void launch() {
        // Fixed pool: at most poolSize clients are handled at the same time.
        threadPool = Executors.newFixedThreadPool(poolSize);

        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Thread pool server started on port " + port
                    + " (pool size " + poolSize + "). Type 'stop' to shut down.");

            startConsoleListener(); // Step 14: a separate thread reads "stop"

            while (true) {
                Socket clientSocket = serverSocket.accept();
                int clientId = ++nextClientId;
                // Give the work to the pool; a free thread will run it.
                threadPool.execute(new ClientHandler(clientSocket, clientId));
            }
        } catch (IOException e) {
            // When "stop" closes serverSocket, accept() throws here: normal exit.
            System.out.println("Server stopped accepting new connections.");
        } finally {
            shutdownPool();
        }
    }

    // Step 14: read the console in a separate (daemon) thread; "stop" shuts down.
    private void startConsoleListener() {
        Thread listener = new Thread(() -> {
            BufferedReader console = new BufferedReader(
                    new InputStreamReader(System.in));
            try {
                String line;
                while ((line = console.readLine()) != null) {
                    if (line.trim().equalsIgnoreCase("stop")) {
                        System.out.println("Shutdown requested...");
                        serverSocket.close(); // unblocks accept() in launch()
                        break;
                    }
                }
            } catch (IOException e) {
                // serverSocket already closed, nothing to do
            }
        });
        listener.setDaemon(true); // do not keep the JVM alive by itself
        listener.start();
    }

    // Step 14: stop accepting, let the current clients finish, then exit.
    private void shutdownPool() {
        threadPool.shutdown(); // refuse new tasks, keep running the current ones
        try {
            if (!threadPool.awaitTermination(30, TimeUnit.SECONDS)) {
                threadPool.shutdownNow(); // force if they take too long
            }
        } catch (InterruptedException e) {
            threadPool.shutdownNow();
        }
        System.out.println("Server shut down. Total messages served: "
                + totalMessages.get());
    }

    // Step 15: same method as in MultithreadedTCPServer.
    static void printThreadStats() {
        Runtime runtime = Runtime.getRuntime();
        System.out.println("=== Thread statistics ===");
        System.out.println("Active threads: " + Thread.activeCount());
        System.out.println("Memory used: "
                + (runtime.totalMemory() - runtime.freeMemory()) / 1024 + " KB");
    }

    @Override
    public String toString() {
        return "ThreadPoolTCPServer on port " + port + " (pool " + poolSize + ")";
    }

    public static void main(String[] args) {
        int port = (args.length >= 1) ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        int pool = (args.length >= 2) ? Integer.parseInt(args[1]) : DEFAULT_POOL;
        new ThreadPoolTCPServer(port, pool).launch();
    }
}
