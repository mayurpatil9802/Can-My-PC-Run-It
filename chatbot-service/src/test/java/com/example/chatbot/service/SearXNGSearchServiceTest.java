package com.example.chatbot.service;

import com.example.chatbot.config.SearXNGProperties;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SearXNGSearchServiceTest {

    private HttpServer server;

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void encodesQueryAndMapsSearXNGResults() throws IOException {
        AtomicReference<String> requestUri = new AtomicReference<>();
        startServer(200, """
                {"results":[{"title":"Java Tutorials","url":"https://example.com/java",
                "content":"Java programming tutorials","engines":["engine-one","engine-two"]}]}
                """, requestUri);
        SearXNGSearchService service = service();

        var response = service.search("java & spring").block();

        assertEquals("java & spring", response.query());
        assertEquals("Java Tutorials", response.results().get(0).title());
        assertEquals("https://example.com/java", response.results().get(0).url());
        assertEquals("Java programming tutorials", response.results().get(0).content());
        assertEquals(java.util.List.of("engine-one", "engine-two"), response.results().get(0).engines());
        assertEquals("/search?q=java%20%26%20spring&format=json", requestUri.get());
    }

    @Test
    void mapsSearXNGHttpErrorsToUnavailableErrors() throws IOException {
        startServer(502, "upstream failed", new AtomicReference<>());
        SearXNGSearchService service = service();

        SearchUnavailableException exception = assertThrows(SearchUnavailableException.class,
                () -> service.search("java").block());

        assertEquals("SearXNG returned HTTP 502", exception.getMessage());
    }

    @Test
    void returnsEmptyListWhenSearchHasNoResults() throws IOException {
        startServer(200, "{\"results\":[]}", new AtomicReference<>());

        var response = service().search("no matches").block();

        assertEquals("no matches", response.query());
        assertEquals(0, response.results().size());
    }

    @Test
    void mapsConnectionFailureToUnavailableError() throws IOException {
        startServer(200, "{\"results\":[]}", new AtomicReference<>());
        int port = server.getAddress().getPort();
        server.stop(0);
        SearXNGProperties properties = new SearXNGProperties(
                true, "http://127.0.0.1:" + port, Duration.ofSeconds(2));
        SearXNGSearchService unavailableService = new SearXNGSearchService(
                WebClient.builder().baseUrl(properties.baseUrl()).build(), properties);

        SearchUnavailableException exception = assertThrows(SearchUnavailableException.class,
                () -> unavailableService.search("java").block());

        assertEquals("SearXNG search endpoint is unavailable or timed out", exception.getMessage());
    }

    private SearXNGSearchService service() {
        SearXNGProperties properties = new SearXNGProperties(
                true, "http://127.0.0.1:" + server.getAddress().getPort(), Duration.ofSeconds(2));
        return new SearXNGSearchService(WebClient.builder().baseUrl(properties.baseUrl()).build(), properties);
    }

    private void startServer(int status, String body, AtomicReference<String> requestUri) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/search", exchange -> {
            requestUri.set(exchange.getRequestURI().toString());
            if (status == 200) {
                exchange.getResponseHeaders().add("Content-Type", "application/json");
            }
            byte[] response = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
    }
}
