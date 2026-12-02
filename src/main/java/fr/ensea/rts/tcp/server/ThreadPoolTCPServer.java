package fr.ensea.rts.tcp.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * TCP server using a fixed-size thread pool.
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
     * Starts the server and submits client connections
     * to the thread pool.
     */
    public void launch() {

        ExecutorService threadPool =
                Executors.newFixedThreadPool(poolSize);

        try (ServerSocket serverSocket =
                     new ServerSocket(port)) {

            System.out.println(
                    "Thread Pool TCP Server started");

            System.out.println("Port: " + port);
            System.out.println("Pool size: " + poolSize);

            while (true) {

                Socket clientSocket = serverSocket.accept();

                int clientId = ++nextClientId;

                System.out.println(
                        "Accepted Client #" + clientId);

                threadPool.execute(
                        new ClientHandler(
                                clientSocket, clientId));
            }

        } catch (IOException e) {

            System.err.println("Server error: "
                    + e.getMessage());

        } finally {
            threadPool.shutdown();
        }
    }

    @Override
    public String toString() {

        return "ThreadPoolTCPServer [port=" + port
                + ", poolSize=" + poolSize + "]";
    }

    /**
     * Starts the server using optional CLI arguments.
     *
     * @param args optional port and pool size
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