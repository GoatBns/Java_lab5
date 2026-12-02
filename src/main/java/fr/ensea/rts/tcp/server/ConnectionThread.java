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
 * Handles a client connection in a dedicated thread.
 */
public class ConnectionThread extends Thread {

    private final Socket clientSocket;
    private final int clientId;

    // Step 15: Reference to the server
    private final MultithreadedTCPServer server;

    private BufferedReader in;
    private PrintWriter out;

    /**
     * Creates a dedicated thread for a client.
     *
     * @param clientSocket connected client socket
     * @param clientId unique client identifier
     * @param server associated TCP server
     */
    public ConnectionThread(Socket clientSocket, int clientId,
                            MultithreadedTCPServer server) {

        this.clientSocket = clientSocket;
        this.clientId = clientId;
        this.server = server;

        // Give the thread a meaningful name
        setName("ClientHandler-" + clientId);
    }

    @Override
    public void run() {

        // Step 10: Atomic increment
        MultithreadedTCPServer.activeClients.incrementAndGet();

        // Log the connection
        System.out.println("[" + LocalDateTime.now()
                + "] Client #" + clientId
                + " connected: " + clientSocket.getInetAddress());

        // Step 15: Connection statistics
        server.printThreadStats();

        try {

            // Create input stream
            in = new BufferedReader(
                    new InputStreamReader(
                            clientSocket.getInputStream(),
                            StandardCharsets.UTF_8));

            // Create output stream
            out = new PrintWriter(
                    new OutputStreamWriter(
                            clientSocket.getOutputStream(),
                            StandardCharsets.UTF_8),
                    true);

            // Send an empty history header
            out.println("HISTORY 0");

            // Send welcome message with client ID
            out.println("Welcome! You are client #" + clientId);

            String message;

            // Echo loop
            while ((message = in.readLine()) != null) {

                // Step 10: Atomic message counter
                MultithreadedTCPServer.totalMessages.incrementAndGet();

                // Stop if client sends quit
                if (message.equalsIgnoreCase("quit")
                        || message.equalsIgnoreCase("/quit")) {
                    break;
                }

                System.out.println("Received from Client #"
                        + clientId + ": " + message);

                String response = clientSocket.getInetAddress()
                        + ": " + message;

                out.println(response);
            }

        } catch (IOException e) {

            System.err.println("Client " + clientId
                    + " error: " + e.getMessage());

        } finally {

            cleanup();

            // Step 10: Atomic decrement
            MultithreadedTCPServer.activeClients.decrementAndGet();

            // Display shared counters
            System.out.println("Active clients: "
                    + MultithreadedTCPServer.activeClients.get());

            System.out.println("Total messages: "
                    + MultithreadedTCPServer.totalMessages.get());

            // Step 15: Disconnection statistics
            server.printThreadStats();
        }
    }

    /**
     * Closes client streams and socket.
     */
    private void cleanup() {

        try {
            if (in != null) {
                in.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing input stream: "
                    + e.getMessage());
        }

        if (out != null) {
            out.close();
        }

        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing socket: "
                    + e.getMessage());
        }

        System.out.println("[" + LocalDateTime.now()
                + "] Client #" + clientId + " disconnected.");
    }
}