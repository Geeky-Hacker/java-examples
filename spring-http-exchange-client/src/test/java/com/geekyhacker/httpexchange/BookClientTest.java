package com.geekyhacker.httpexchange;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class BookClientTest {

    static final AtomicReference<String> LAST_API_KEY = new AtomicReference<>();
    static final AtomicReference<String> LAST_BODY = new AtomicReference<>();
    static final HttpServer SERVER = startServer();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.http.serviceclient.catalog.base-url",
                () -> "http://localhost:" + SERVER.getAddress().getPort());
    }

    @AfterAll
    static void stopServer() {
        SERVER.stop(0);
    }

    @Autowired
    BookClient client;

    @Autowired
    BookService service;

    @Test
    void findsBookAndSendsDefaultHeader() {
        Book book = client.findById(1);

        assertEquals("Effective Java", book.title());
        assertEquals("demo-key", LAST_API_KEY.get());
    }

    @Test
    void findsBooksByAuthorUsingQueryParameter() {
        List<Book> books = client.findByAuthor("Joshua Bloch");

        assertEquals(1, books.size());
        assertEquals("Joshua Bloch", books.get(0).author());
    }

    @Test
    void createsBookWithJsonBody() {
        Book created = client.create(new Book(null, "Java Concurrency in Practice", "Brian Goetz"));

        assertEquals(3L, created.id());
        assertTrue(LAST_BODY.get().contains("Java Concurrency in Practice"));
    }

    @Test
    void deleteReturnsNoContent() {
        ResponseEntity<Void> response = client.delete(1);

        assertEquals(204, response.getStatusCode().value());
    }

    @Test
    void missingBookBecomesEmptyOptional() {
        assertTrue(service.find(404).isEmpty());
    }

    private static HttpServer startServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            server.createContext("/books", BookClientTest::handle);
            server.start();
            return server;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void handle(HttpExchange exchange) throws IOException {
        LAST_API_KEY.set(exchange.getRequestHeaders().getFirst("X-Api-Key"));
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String query = exchange.getRequestURI().getRawQuery();

        int status = 200;
        String body = "";

        if ("GET".equals(method) && "/books/404".equals(path)) {
            status = 404;
            body = "{\"error\":\"not found\"}";
        } else if ("GET".equals(method) && "/books/1".equals(path)) {
            body = "{\"id\":1,\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\"}";
        } else if ("GET".equals(method) && "/books".equals(path) && query != null && query.startsWith("author=Joshua")) {
            body = "[{\"id\":1,\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\"}]";
        } else if ("POST".equals(method) && "/books".equals(path)) {
            LAST_BODY.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            body = "{\"id\":3,\"title\":\"Java Concurrency in Practice\",\"author\":\"Brian Goetz\"}";
        } else if ("DELETE".equals(method)) {
            status = 204;
        } else {
            status = 400;
        }

        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        if (!body.isEmpty()) {
            exchange.getResponseHeaders().add("Content-Type", "application/json");
        }
        exchange.sendResponseHeaders(status, status == 204 ? -1 : bytes.length);
        if (status != 204) {
            exchange.getResponseBody().write(bytes);
        }
        exchange.close();
    }
}
