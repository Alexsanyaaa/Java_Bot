package mentor;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

/** Gemini gets its key both as Bearer (the OpenAI-compatible endpoint requires it) and as x-goog-api-key. */
class GeminiAuthTest {
    @Test
    void geminiKeyGoesInBothHeaders() throws Exception {
        var json = JsonMapper.builder().build();
        var googleKey = new AtomicReference<String>();
        var bearer = new AtomicReference<String>("none");
        var server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/gemini/chat/completions", exchange -> {
            googleKey.set(exchange.getRequestHeaders().getFirst("x-goog-api-key"));
            String auth = exchange.getRequestHeaders().getFirst("Authorization");
            bearer.set(auth == null ? "none" : auth);
            exchange.getRequestBody().readAllBytes();
            byte[] body = json.writeValueAsString(Map.of("choices", List.of(Map.of("message",
                    Map.of("content", "Жрал с удовольствием."))))).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            try (var out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();
        try {
            String base = "http://localhost:" + server.getAddress().getPort();
            var model = new MentorModel(json, base + "/openrouter", "gemini:gemini-flash-latest", "openrouter-key");
            TestFields.set(model, "geminiKey", "AQ.test-key");
            TestFields.set(model, "geminiBase", base + "/gemini");
            var reply = model.talk("ты все лимиты сожрал", List.of(), "заметки", "", false);
            assertThat(reply.answer()).contains("Жрал");
            assertThat(googleKey.get()).isEqualTo("AQ.test-key");
            assertThat(bearer.get()).isEqualTo("Bearer AQ.test-key");
        } finally {
            server.stop(0);
        }
    }
    @Test
    void geminiUsesTheProxyButFallbackUsesTheDirectClient() throws Exception {
        var json = JsonMapper.builder().build();
        var geminiHost = new AtomicReference<String>();
        var directCalls = new java.util.concurrent.atomic.AtomicInteger();
        var proxy = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var fallback = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        proxy.createContext("/", exchange -> {
            geminiHost.set(exchange.getRequestURI().getHost());
            exchange.getRequestBody().readAllBytes();
            exchange.sendResponseHeaders(503, -1);
            exchange.close();
        });
        fallback.createContext("/chat/completions", exchange -> {
            directCalls.incrementAndGet();
            exchange.getRequestBody().readAllBytes();
            byte[] body = """
                    {"choices":[{"message":{"content":"Ответ резервной модели."}}]}
                    """.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            try (var out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        proxy.start();
        fallback.start();
        try {
            var model = MentorModel.fromEnv(json, new Env(Map.of(
                    "LLM_GEMINI_BASE", "http://gemini.test",
                    "LLM_GEMINI_HTTP_PROXY", "http://127.0.0.1:" + proxy.getAddress().getPort(),
                    "GEMINI_API_KEY", "test",
                    "LLM_API_KEY", "test",
                    "LLM_MODEL", "gemini:test",
                    "LLM_FALLBACK_MODELS", "direct-test",
                    "LLM_BASE_URL", "http://127.0.0.1:" + fallback.getAddress().getPort())));
            assertThat(model.talk("Проверка", List.of(), "", "", false).answer()).contains("Ответ резервной модели");
            assertThat(geminiHost.get()).isEqualTo("gemini.test");
            assertThat(directCalls.get()).isEqualTo(1);
        } finally {
            proxy.stop(0);
            fallback.stop(0);
        }
    }
}
