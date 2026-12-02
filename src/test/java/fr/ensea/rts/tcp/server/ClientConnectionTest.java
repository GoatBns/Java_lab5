package fr.ensea.rts.tcp.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for TCP client connection handlers.
 */
class ClientConnectionTest {

    /**
     * Resets shared counters before each test.
     */
    @BeforeEach
    void resetCounters() {
        MultithreadedTCPServer.activeClients.set(0);
        MultithreadedTCPServer.totalMessages.set(0);
    }

    /**
     * Tests message exchange and disconnection.
     */
    private void checkConnection(boolean usePool, String quitCommand)
            throws Exception {

        // Use an automatically assigned local port.
        try (ServerSocket listener = new ServerSocket(0);
             Socket client = new Socket(
                     "localhost", listener.getLocalPort());
             Socket serverSocket = listener.accept()) {

            client.setSoTimeout(5000);

            Thread worker;

            if (usePool) {
                ThreadPoolTCPServer server =
                        new ThreadPoolTCPServer();

                worker = new Thread(
                        new ClientHandler(serverSocket, 1, server));
            } else {
                MultithreadedTCPServer server =
                        new MultithreadedTCPServer();

                worker = new ConnectionThread(
                        serverSocket, 1, server);
            }

            worker.setDaemon(true);
            worker.start();

            try {
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(
                                client.getInputStream(),
                                StandardCharsets.UTF_8));

                PrintWriter out = new PrintWriter(
                        new OutputStreamWriter(
                                client.getOutputStream(),
                                StandardCharsets.UTF_8), true);

                // Check initial server messages.
                assertEquals("HISTORY 0", in.readLine());

                assertEquals(
                        "Welcome! You are client #1",
                        in.readLine());

                if (!usePool) {
                    assertEquals(1,
                            MultithreadedTCPServer.activeClients.get());
                }

                // Check message echoes.
                out.println("Hello");
                assertTrue(in.readLine().endsWith(": Hello"));

                out.println("Network test");
                assertTrue(in.readLine().endsWith(": Network test"));

                // Test explicit quit or normal EOF.
                if (quitCommand != null) {
                    out.println(quitCommand);
                } else {
                    client.shutdownOutput();
                }

                assertNull(in.readLine());

                // Wait for the handler to finish.
                worker.join(5000);

                assertFalse(worker.isAlive());
                assertTrue(serverSocket.isClosed());

                // Check atomic counters.
                if (!usePool) {
                    assertEquals(0,
                            MultithreadedTCPServer.activeClients.get());

                    int expected = quitCommand == null ? 2 : 3;

                    assertEquals(expected,
                            MultithreadedTCPServer.totalMessages.get());
                }

            } finally {
                serverSocket.close();
                worker.join(5000);
            }
        }
    }

    @Test
    void testMultithreadedQuit() throws Exception {
        checkConnection(false, "quit");
    }

    @Test
    void testMultithreadedSlashQuit() throws Exception {
        checkConnection(false, "/quit");
    }

    @Test
    void testMultithreadedEOF() throws Exception {
        checkConnection(false, null);
    }

    @Test
    void testPoolHandlerQuit() throws Exception {
        checkConnection(true, "quit");
    }

    @Test
    void testPoolHandlerSlashQuit() throws Exception {
        checkConnection(true, "/quit");
    }

    @Test
    void testPoolHandlerEOF() throws Exception {
        checkConnection(true, null);
    }

    /**
     * Checks the default multithreaded server configuration.
     */
    @Test
    void testMultithreadedConfiguration() {

        MultithreadedTCPServer server =
                new MultithreadedTCPServer();

        assertEquals(
                "MultithreadedTCPServer [port=8080, running=false]",
                server.toString());
    }
}