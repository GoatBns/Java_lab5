package fr.ensea.rts.tcp.server;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * Handles a client connection using a worker thread
 * from the thread pool.
 */
public class ClientHandler implements Runnable {

    private final Socket clientSocket;
    private final int clientId;

    // Step 15: Reference to the server.
    private final ThreadPoolTCPServer server;

    /**
     * Creates a handler for a client connection.
     *
     * @param clientSocket connected client socket
     * @param clientId unique client identifier
     * @param server associated TCP server
     */
    public ClientHandler(Socket clientSocket, int clientId,
                         ThreadPoolTCPServer server) {

        this.clientSocket = clientSocket;
        this.clientId = clientId;
        this.server = server;
    }

    /**
     * Handles communication with the client.
     */
    @Override
    public void run() {

        System.out.println("[" + LocalDateTime.now()
                + "] Client #" + clientId
                + " connected: "
                + clientSocket.getInetAddress()
                + " - Worker: "
                + Thread.currentThread().getName());

        // Step 15: Statistics at connection handling.
        server.printThreadStats();

        try (
            BufferedReader in = new BufferedReader(
                new InputStreamReader(
                    clientSocket.getInputStream(),
                    StandardCharsets.UTF_8));

            PrintWriter out = new PrintWriter(
                new OutputStreamWriter(
                    clientSocket.getOutputStream(),
                    StandardCharsets.UTF_8), true)
        ) {

            // Send an empty history and a welcome message.
            out.println("HISTORY 0");
            out.println("Welcome! You are client #" + clientId);

            String message;

            // Read and echo client messages.
            while ((message = in.readLine()) != null) {

                if (message.equalsIgnoreCase("quit")
                        || message.equalsIgnoreCase("/quit")) {
                    break;
                }

                System.out.println("Client #" + clientId
                        + ": " + message);

                out.println(clientSocket.getInetAddress()
                        + ": " + message);
            }

        } catch (IOException e) {

            System.err.println("Client #" + clientId
                    + " error: " + e.getMessage());

        } finally {

            cleanup();

            // Step 15: Statistics at disconnection.
            server.printThreadStats();
        }
    }

    /**
     * Releases the client socket and logs disconnection.
     */
    private void cleanup() {

        try {
            clientSocket.close();

        } catch (IOException e) {
            System.err.println("Socket closing error: "
                    + e.getMessage());
        }

        System.out.println("[" + LocalDateTime.now()
                + "] Client #" + clientId
                + " disconnected.");
    }
}