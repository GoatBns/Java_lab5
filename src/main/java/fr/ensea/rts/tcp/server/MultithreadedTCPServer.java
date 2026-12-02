package fr.ensea.rts.tcp.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Multithreaded TCP server using one thread per client.
 */
public class MultithreadedTCPServer {

    private final int port;
    private boolean running;
    private int nextClientId = 0;

    // Step 10: Thread-safe shared counters
    static final AtomicInteger activeClients = new AtomicInteger(0);
    static final AtomicInteger totalMessages = new AtomicInteger(0);

    /**
     * Creates a multithreaded server on the specified port.
     */
    public MultithreadedTCPServer(int port) {
        this.port = port;
        this.running = false;
    }

    /**
     * Creates a server on the default port.
     */
    public MultithreadedTCPServer() {
        this(8080);
    }

    /**
     * Accepts client connections and creates
     * a new thread for each client.
     */
    public void launch() {

        try (ServerSocket serverSocket = new ServerSocket(port, 500)) {

            running = true;

            System.out.println(
                    "Multithreaded server started on port " + port);

            while (true) {

                // Wait for a new client connection
                Socket clientSocket = serverSocket.accept();

                // Assign a unique ID
                int clientId = ++nextClientId;

                // Step 15: Pass the server reference
                new ConnectionThread(
                        clientSocket, clientId, this).start();
            }

        } catch (IOException e) {

            System.err.println("Server error: " + e.getMessage());

        } finally {

            running = false;
        }
    }

    /**
     * Step 15: Displays thread and memory statistics.
     */
    synchronized void printThreadStats() {

        Runtime runtime = Runtime.getRuntime();

        System.out.println("=== Thread statistics ===");

        System.out.println("Active threads: "
                + Thread.activeCount());

        System.out.println("Memory used: "
                + (runtime.totalMemory() - runtime.freeMemory())
                / 1024 + " KB");
    }

    @Override
    public String toString() {

        return "MultithreadedTCPServer [port=" + port
                + ", running=" + running + "]";
    }

    /**
     * Starts the server using command-line arguments.
     */
    public static void main(String[] args) {

        int port = 8080;

        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }

        MultithreadedTCPServer server =
                new MultithreadedTCPServer(port);

        System.out.println(server);

        server.launch();
    }
}