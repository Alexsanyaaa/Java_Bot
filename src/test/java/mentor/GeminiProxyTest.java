package mentor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

/** 2026-12-03: Gemini blocks the server's country, so its calls go through the local WARP proxy. */
class GeminiProxyTest {
    private static MentorModel model(int proxyPort) {
        return MentorModel.fromEnv(JsonMapper.builder().build(), new Env(Map.of(
                "LLM_MODEL", "gemini:gemini-test",
                "GEMINI_API_KEY", "fake",
                "LLM_GEMINI_BASE", "http://gemini.invalid/v1beta/openai",
                "LLM_GEMINI_PROXY", "127.0.0.1:" + proxyPort)));
    }

    private static HttpServer proxy(int status, String body, List<String> seen) throws IOException {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            seen.add(exchange.getRequestURI().toString());
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            try (var out = exchange.getResponseBody()) { out.write(bytes); }
        });
        server.start();
        return server;
    }

    @Test
    void geminiCallsGoThroughTheProxy() throws Exception {
        var seen = new CopyOnWriteArrayList<String>();
        var server = proxy(200, """
                {"model":"gemini-test","choices":[{"message":{"content":"Привет, бездельник."}}]}""", seen);
        try {
            var answer = model(server.getAddress().getPort()).talk("привет", List.of(), "", "", false);
            assertThat(answer.answer()).contains("Привет");
            assertThat(seen).singleElement().asString().startsWith("http://gemini.invalid/v1beta/openai/chat/completions");
        } finally {
            server.stop(0);
        }
    }

    @Test
    void theProvidersReasonIsKeptInTheError() throws Exception {
        var seen = new CopyOnWriteArrayList<String>();
        var server = proxy(400, """
                [{"error":{"code":400,"message":"User location is not supported for the API use.","status":"FAILED_PRECONDITION"}}]""",
                seen);
        try {
            assertThatThrownBy(() -> model(server.getAddress().getPort()).talk("привет", List.of(), "", "", false))
                    .isInstanceOf(IOException.class)
                    .hasMessageContaining("HTTP 400: User location is not supported");
        } finally {
            server.stop(0);
        }
    }
}
