package com.geekyhacker.claude;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Runs both libraries against a local fake of the Messages API. */
class ClaudeClientTest {

    private static final String ANSWER = """
            {"id":"msg_1","type":"message","role":"assistant","model":"claude-opus-5-6",
             "content":[{"type":"thinking","thinking":"","signature":"sig"},
                        {"type":"text","text":"class LruCache {}"}],
             "stop_reason":"end_turn","stop_sequence":null,
             "usage":{"input_tokens":1000,"output_tokens":5000,
                      "cache_creation_input_tokens":0,"cache_read_input_tokens":0}}
            """;

    private static final String REFUSAL = """
            {"id":"msg_2","type":"message","role":"assistant","model":"claude-opus-5-6",
             "content":[],"stop_reason":"refusal","stop_sequence":null,
             "stop_details":{"type":"refusal","category":"frontier_llm","explanation":null},
             "usage":{"input_tokens":412,"output_tokens":0,
                      "cache_creation_input_tokens":0,"cache_read_input_tokens":0}}
            """;

    private final ObjectMapper json = new ObjectMapper();
    private HttpServer server;
    private String baseUrl;
    private volatile String reply = ANSWER;
    private volatile String requestBody;
    private volatile String requestPath;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            requestPath = exchange.getRequestURI().getPath();
            requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] body = reply.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        String host = server.getAddress().getAddress().getHostAddress();
        if (host.contains(":")) {
            host = "[" + host + "]";
        }
        baseUrl = "http://" + host + ":" + server.getAddress().getPort();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void springAiSendsEffortAndReadsTheAnswer() throws IOException {
        RunResult result = new SpringAiClaudeClient(baseUrl, "test-key")
                .run("claude-opus-5-6", "xhigh", "Write an LRU cache");

        assertRequest("xhigh");
        assertAnswer(result);
    }

    @Test
    void langChain4jSendsEffortAndReadsTheAnswer() throws IOException {
        RunResult result = new LangChain4jClaudeClient(baseUrl, "test-key")
                .run("claude-opus-5-6", "low", "Write an LRU cache");

        assertRequest("low");
        assertAnswer(result);
    }

    @Test
    void springAiReturnsNoResultForAnEmptyRefusal() {
        reply = REFUSAL;

        RunResult result = new SpringAiClaudeClient(baseUrl, "test-key")
                .run("claude-opus-5-6", "medium", "Write a tokenizer");

        assertEquals("empty_response", result.stopReason());
        assertTrue(result.text().isEmpty());
    }

    @Test
    void langChain4jExposesTheRefusalStopReason() {
        reply = REFUSAL;

        RunResult result = new LangChain4jClaudeClient(baseUrl, "test-key")
                .run("claude-opus-5-6", "medium", "Write a tokenizer");

        assertEquals("refusal", result.stopReason());
        assertTrue(result.text().isEmpty());
    }

    private void assertRequest(String effort) throws IOException {
        JsonNode request = json.readTree(requestBody);
        assertEquals("/v1/messages", requestPath);
        assertEquals("claude-opus-5-6", request.path("model").asText());
        assertEquals(effort, request.path("output_config").path("effort").asText());
        assertEquals(16_000, request.path("max_tokens").asInt());
        assertFalse(request.has("temperature"));
    }

    private void assertAnswer(RunResult result) {
        assertEquals("class LruCache {}", result.text());
        assertEquals("end_turn", result.stopReason());
        assertEquals(1000, result.inputTokens());
        assertEquals(5000, result.outputTokens());
        assertEquals(0.104, result.costUsd(), 1e-9);
    }
}
