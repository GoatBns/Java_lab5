package fr.ensea.rts.tcp.server;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * TCP server using a fixed-size thread pool
 * with graceful shutdown and performance monitoring.
 */
public class ThreadPoolTCPServer {

    private final int port;
    private final int poolSize;
    private int nextClientId = 0;

    /**
     * Creates a server with a configurable thread pool.
     *
     * @param port listening port
     * @param poolSize number of worker threads
     */
    public ThreadPoolTCPServer(int port, int poolSize) {

        if (poolSize <= 0) {
            throw new IllegalArgumentException(
                    "Pool size must be positive.");
        }

        this.port = port;
        this.poolSize = poolSize;
    }

    public ThreadPoolTCPServer(int port) {
        this(port, 3);
    }

    public ThreadPoolTCPServer() {
        this(8080, 3);
    }

    /**
     * Starts the server and accepts client connections.
     */
    public void launch() {

        ExecutorService threadPool =
                Executors.newFixedThreadPool(poolSize);

        try (ServerSocket serverSocket =
                     new ServerSocket(port, 500)) {

            System.out.println("Thread Pool TCP Server started");
            System.out.println("Port: " + port);
            System.out.println("Pool size: " + poolSize);
            System.out.println("Type 'stop' to stop the server.");

            startConsoleListener(serverSocket);

            while (!serverSocket.isClosed()) {

                try {
                    Socket clientSocket = serverSocket.accept();

                    int clientId = ++nextClientId;

                    System.out.println(
                            "Accepted Client #" + clientId);

                    // Step 15: Pass the server to the handler.
                    threadPool.execute(
                            new ClientHandler(
                                    clientSocket, clientId, this));

                } catch (IOException e) {

                    if (!serverSocket.isClosed()) {
                        throw e;
                    }
                }
            }

        } catch (IOException e) {

            System.err.println("Server error: " + e.getMessage());

        } finally {

            shutdownPool(threadPool);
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

    /**
     * Listens for the stop command in a separate thread.
     */
    private void startConsoleListener(ServerSocket serverSocket) {

        Thread consoleThread = new Thread(() -> {

            BufferedReader keyboard = new BufferedReader(
                    new InputStreamReader(System.in));

            try {
                String command;

                while ((command = keyboard.readLine()) != null) {

                    if (command.trim().equalsIgnoreCase("stop")) {

                        System.out.println("Stop command received.");
                        System.out.println("Stopping new connections...");

                        serverSocket.close();
                        break;
                    }
                }

            } catch (IOException e) {

                System.err.println(
                        "Console error: " + e.getMessage());
            }

        }, "ConsoleListener");

        consoleThread.setDaemon(true);
        consoleThread.start();
    }

    /**
     * Stops the thread pool and waits for clients to finish.
     */
    private void shutdownPool(ExecutorService threadPool) {

        threadPool.shutdown();

        System.out.println("Waiting for clients to finish...");

        try {

            while (!threadPool.awaitTermination(
                    5, TimeUnit.SECONDS)) {

                System.out.println("Clients are still active...");
            }

            System.out.println("All clients have finished.");
            System.out.println("Server stopped gracefully.");

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.err.println("Shutdown wait interrupted.");
        }
    }

    @Override
    public String toString() {

        return "ThreadPoolTCPServer [port=" + port
                + ", poolSize=" + poolSize + "]";
    }

    /**
     * Starts the server using optional CLI arguments.
     */
    public static void main(String[] args) {

        int port = 8080;
        int poolSize = 3;

        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }

        if (args.length > 1) {
            poolSize = Integer.parseInt(args[1]);
        }

        ThreadPoolTCPServer server =
                new ThreadPoolTCPServer(port, poolSize);

        System.out.println(server);

        server.launch();
    }
}