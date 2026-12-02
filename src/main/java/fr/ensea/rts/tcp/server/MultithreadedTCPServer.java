
package fr.ensea.rts.tcp.server;
import java.util.concurrent.atomic.AtomicInteger;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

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
     * Accepts client connections and creates a new thread for each client.
     */
    public void launch() {

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            running = true;

            System.out.println(
                    "Multithreaded server started on port " + port);

            while (true) {

                // Wait for a new client connection
                Socket clientSocket = serverSocket.accept();

                // Assign a unique ID
                int clientId = ++nextClientId;

                // Create and start a new thread for this client
                new ConnectionThread(clientSocket, clientId).start();

                // Display the number of active threads
                System.out.println(
                        "Active threads: " + Thread.activeCount());
            }

        } catch (IOException e) {

            System.err.println("Server error: " + e.getMessage());

        } finally {
            running = false;
        }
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
