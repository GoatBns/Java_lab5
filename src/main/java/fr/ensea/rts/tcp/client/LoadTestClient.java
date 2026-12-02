package fr.ensea.rts.tcp.client;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simulates multiple simultaneous TCP clients.
 */
public class LoadTestClient {

    private final String host;
    private final int port;
    private final int numberOfClients;
    private final int messagesPerClient;

    private final AtomicInteger failedClients = new AtomicInteger(0);

    public LoadTestClient(String host, int port,
                          int numberOfClients, int messagesPerClient) {

        this.host = host;
        this.port = port;
        this.numberOfClients = numberOfClients;
        this.messagesPerClient = messagesPerClient;
    }

    /**
     * Connects one client and exchanges messages with the server.
     */
    private void runClient(int clientId) {

        try (Socket socket = new Socket(host, port);

             BufferedReader in = new BufferedReader(
                     new InputStreamReader(
                             socket.getInputStream(),
                             StandardCharsets.UTF_8));

             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(
                             socket.getOutputStream(),
                             StandardCharsets.UTF_8), true)) {

            socket.setSoTimeout(120000);

            // Receive the history header
            String header = in.readLine();

            if (header == null || !header.matches("HISTORY (10|[0-9])")) {
                throw new IOException("Invalid history header");
            }

            int historyCount = Integer.parseInt(header.substring(8));

            // Read history messages
            for (int i = 0; i < historyCount; i++) {
                if (in.readLine() == null) {
                    throw new IOException("Incomplete history");
                }
            }

            // Receive the welcome message
            if (in.readLine() == null) {
                throw new IOException("Missing welcome message");
            }

            // Send messages and receive echoes
            for (int i = 1; i <= messagesPerClient; i++) {

                String message = "Client " + clientId
                        + " - Message " + i;

                out.println(message);

                String response = in.readLine();

                if (response == null
                        || !response.endsWith(": " + message)) {
                    throw new IOException("Invalid server response");
                }
            }

            // Close the connection without sending quit

        } catch (IOException e) {

            failedClients.incrementAndGet();

            System.err.println("Client " + clientId
                    + " error: " + e.getMessage());
        }
    }

    /**
     * Starts all client threads and waits for their completion.
     */
    public void launch() throws InterruptedException {

        Thread[] threads = new Thread[numberOfClients];

        // Start all clients at approximately the same time
        CountDownLatch startSignal = new CountDownLatch(1);

        System.out.println("Number of clients: " + numberOfClients);
        System.out.println("Messages per client: " + messagesPerClient);

        System.out.println("Expected total messages: "
                + (long) numberOfClients * messagesPerClient);

        for (int i = 0; i < numberOfClients; i++) {

            final int clientId = i + 1;

            threads[i] = new Thread(() -> {

                try {
                    startSignal.await();
                    runClient(clientId);

                } catch (InterruptedException e) {
                    failedClients.incrementAndGet();
                    Thread.currentThread().interrupt();
                }

            }, "LoadClient-" + clientId);

            threads[i].start();
        }

        long startTime = System.currentTimeMillis();

        // Release all client threads
        startSignal.countDown();

        // Wait for all clients to finish
        for (Thread thread : threads) {
            thread.join();
        }

        long endTime = System.currentTimeMillis();

        System.out.println("Load test completed.");
        System.out.println("Successful clients: "
                + (numberOfClients - failedClients.get()));

        System.out.println("Failed clients: " + failedClients.get());

        System.out.println("Execution time: "
                + (endTime - startTime) + " ms");
    }

    /**
     * Starts the load test using command-line arguments.
     */
    public static void main(String[] args)
            throws InterruptedException {

        if (args.length != 4) {
            System.out.println(
                    "Usage: java LoadTestClient <host> <port> <N> <M>");
            return;
        }

        try {

            String host = args[0];
            int port = Integer.parseInt(args[1]);
            int numberOfClients = Integer.parseInt(args[2]);
            int messagesPerClient = Integer.parseInt(args[3]);

            if (port < 1 || port > 65535
                    || numberOfClients <= 0
                    || messagesPerClient <= 0) {

                System.out.println("Invalid arguments.");
                return;
            }

            LoadTestClient client = new LoadTestClient(
                    host, port, numberOfClients, messagesPerClient);

            client.launch();

        } catch (NumberFormatException e) {
            System.out.println("Invalid numeric arguments.");
        }
    }
}