package fr.ensea.rts.tcp.server;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the ThreadPoolTCPServer class.
 */
class ThreadPoolTCPServerTest {

    /**
     * Checks the default server configuration.
     */
    @Test
    void testDefaultConfiguration() {

        ThreadPoolTCPServer server =
                new ThreadPoolTCPServer();

        assertEquals(
                "ThreadPoolTCPServer [port=8080, poolSize=3]",
                server.toString());
    }

    /**
     * Checks a custom server configuration.
     */
    @Test
    void testCustomConfiguration() {

        ThreadPoolTCPServer server =
                new ThreadPoolTCPServer(9090, 10);

        assertEquals(
                "ThreadPoolTCPServer [port=9090, poolSize=10]",
                server.toString());
    }

    /**
     * Checks the default pool size with a custom port.
     */
    @Test
    void testCustomPort() {

        ThreadPoolTCPServer server =
                new ThreadPoolTCPServer(9090);

        assertEquals(
                "ThreadPoolTCPServer [port=9090, poolSize=3]",
                server.toString());
    }

    /**
     * Checks that a pool size of zero is rejected.
     */
    @Test
    void testZeroPoolSize() {

        assertThrows(IllegalArgumentException.class,
                () -> new ThreadPoolTCPServer(8080, 0));
    }

    /**
     * Checks that a negative pool size is rejected.
     */
    @Test
    void testNegativePoolSize() {

        assertThrows(IllegalArgumentException.class,
                () -> new ThreadPoolTCPServer(8080, -5));
    }
}