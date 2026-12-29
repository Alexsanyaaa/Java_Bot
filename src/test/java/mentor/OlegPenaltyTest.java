package mentor;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class OlegPenaltyTest {
    private static final Instant NOW = Instant.parse("2026-12-06T20:24:59Z");
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Test
    void penaltyExpiresAndOlegSeesTheIncidentAfterARestart() {
        var state = new MentorState();
        assertThat(JSON.writeValueAsString(state)).doesNotContain("olegPenalty");
        var message = JSON.readTree("""
                {"message_id":19,"text":"Проверил урок №20 вместо №19"}
                """);
        var reply = MentorBot.punishOleg(state, message, "Перепутал урок", NOW);
        assertThat(reply.text()).contains("говна");
        assertThat(reply.buttons()).extracting(TelegramApi.Button::callback_data).contains("oleg");
        MentorBot.punishOleg(state, message, "Повторный клик", NOW.plusSeconds(60));

        var reloaded = JSON.readValue(JSON.writeValueAsString(state), MentorState.class);
        assertThat(reloaded.olegPenalty.active(NOW.plusSeconds(119))).isTrue();
        assertThat(MentorBot.penaltyContext(reloaded, NOW.plusSeconds(119))).isEmpty();
        assertThat(reloaded.olegPenalty.active(NOW.plusSeconds(120))).isFalse();
        assertThat(MentorBot.penaltyContext(reloaded, NOW.plusSeconds(120)))
                .contains("19", "Перепутал урок", "Проверил урок №20 вместо №19", "пожирателя говна")
                .doesNotContain("Повторный клик");
    }

    @Test
    void routesEatingFollowupToTheModelWithTheIncident() throws Exception {
        var state = new MentorState();
        assertThat(MentorBot.isPenaltyFollowup(null, "Как покушал ?", NOW)).isFalse();
        MentorBot.punishOleg(state, JSON.createObjectNode(), "Перепутал урок", NOW);
        Instant returned = NOW.plusSeconds(121);
        assertThat(MentorBot.isPenaltyFollowup(state.olegPenalty, "Ну как ты ?", returned)).isTrue();
        assertThat(MentorBot.isPenaltyFollowup(state.olegPenalty, "Как покушал ?", returned)).isTrue();
        assertThat(MentorBot.isPenaltyFollowup(state.olegPenalty, "Как работает HashMap?", returned)).isFalse();

        var request = new AtomicReference<String>();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/chat/completions", exchange -> {
            request.set(JSON.readTree(exchange.getRequestBody()).path("messages").toString());
            byte[] body = """
                    {"choices":[{"message":{"content":"Дегустация не задалась. Виноват."}}]}
                    """.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });
        server.start();
        try {
            var model = new MentorModel(JSON, "http://127.0.0.1:" + server.getAddress().getPort(), "test", "");
            assertThat(model.penaltyDialogue(state.olegPenalty, returned, "Как покушал ?"))
                    .isEqualTo("Дегустация не задалась. Виноват.");
            assertThat(request.get()).contains("Перепутал урок", "Наказание завершилось", "пожирателя говна",
                    "жалеешь", "Как покушал ?");
        } finally {
            server.stop(0);
        }
    }

    @Test
    void canReleaseOlegWithoutErasingTheIncident() {
        var state = new MentorState();
        MentorBot.punishOleg(state, JSON.createObjectNode(), "Подмена темы", NOW);
        assertThat(MentorBot.releaseOleg(state, NOW.plusSeconds(20))).contains("Олег вернулся");
        assertThat(state.olegPenalty.active(NOW.plusSeconds(20))).isFalse();
        assertThat(MentorBot.penaltyContext(state, NOW.plusSeconds(21))).contains("Подмена темы");
    }
}
