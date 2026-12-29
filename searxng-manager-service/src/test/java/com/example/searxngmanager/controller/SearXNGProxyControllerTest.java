package com.example.searxngmanager.controller;

import com.example.searxngmanager.config.SearXNGProperties;
import com.example.searxngmanager.service.SearXNGManager;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SearXNGProxyControllerTest {

    private HttpServer server;

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void proxiesEncodedSearchQueryAndJsonResponse() throws Exception {
        AtomicReference<String> receivedQuery = new AtomicReference<>();
        startServer(200, "{\"results\":[]}", receivedQuery);
        SearXNGProxyController controller = controller();

        var response = controller.search("c++ & java").block();

        assertEquals(200, response.getStatusCode().value());
        assertEquals("{\"results\":[]}", response.getBody());
        assertEquals("q=c++ & java&format=json",
                URLDecoder.decode(receivedQuery.get(), StandardCharsets.UTF_8));
    }

    @Test
    void refusesSearchWhenManagerIsNotReady() throws Exception {
        startServer(200, "{\"results\":[]}", new AtomicReference<>());
        SearXNGProperties properties = properties();
        SearXNGManager manager = mock(SearXNGManager.class);
        when(manager.isAvailable()).thenReturn(false);
        SearXNGProxyController controller = new SearXNGProxyController(
                WebClient.builder().baseUrl(properties.baseUrl()).build(), manager, properties);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> controller.search("java").block());

        assertEquals(503, exception.getStatusCode().value());
    }

    @Test
    void mapsUpstreamFailureToServiceUnavailable() throws Exception {
        startServer(502, "upstream error", new AtomicReference<>());
        SearXNGProxyController controller = controller();

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> controller.search("java").block());

        assertEquals(503, exception.getStatusCode().value());
    }

    private SearXNGProxyController controller() {
        SearXNGProperties properties = properties();
        SearXNGManager manager = mock(SearXNGManager.class);
        when(manager.isAvailable()).thenReturn(true);
        return new SearXNGProxyController(
                WebClient.builder().baseUrl(properties.baseUrl()).build(), manager, properties);
    }

    private SearXNGProperties properties() {
        return new SearXNGProperties(
                true,
                "http://127.0.0.1:" + server.getAddress().getPort(),
                Duration.ofSeconds(2),
                Duration.ofSeconds(2),
                "./searxng",
                "",
                "docker",
                true,
                true);
    }

    private void startServer(int status, String body, AtomicReference<String> query) throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/search", exchange -> {
            query.set(exchange.getRequestURI().getRawQuery());
            byte[] response = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
    }
}
