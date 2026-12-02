package fr.ensea.rts.tcp.server;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

public class ConnectionThread extends Thread {

    private final Socket clientSocket;
    private final int clientId;

    private BufferedReader in;
    private PrintWriter out;

    public ConnectionThread(Socket clientSocket, int clientId) {

        this.clientSocket = clientSocket;
        this.clientId = clientId;

        // Give the thread a meaningful name
        setName("ClientHandler-" + clientId);
    }

    @Override
    public void run() {

        // Step 8: Increment the active client counter
        MultithreadedTCPServer.activeClients++;

        // Log the connection
        System.out.println("[" + LocalDateTime.now()
                + "] Client #" + clientId
                + " connected: " + clientSocket.getInetAddress());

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

                // Step 8: Count every received message
                MultithreadedTCPServer.totalMessages++;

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

            // Step 8: Decrement the active client counter
            MultithreadedTCPServer.activeClients--;

            // Step 8: Display shared counters
            System.out.println("Active clients: "
                    + MultithreadedTCPServer.activeClients);

            System.out.println("Total messages: "
                    + MultithreadedTCPServer.totalMessages);
        }
    }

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