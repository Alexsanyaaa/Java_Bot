package mentor;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class HolidayTest {
    @Test
    void progressionRequiresTwoCreditsAndExplicitAdvanceAcrossMidnightAndRestart() {
        var start = Instant.parse("2026-12-30T12:00:00Z");
        var later = start.plusSeconds(3 * 86400);
        var until = LocalDate.of(2027, 1, 12);
        var resume = Instant.parse("2027-01-12T01:00:00Z");
        var json = JsonMapper.builder().build();
        var planner = new Planner();
        var state = new MentorState();
        planner.resetStudy(state, Planner.date(state, start), start);
        var db = new Database("jdbc:h2:mem:" + UUID.randomUUID(), "sa", "");
        var bot = new MentorBot(new StateStore(db, json), planner, new TelegramApi(json, "", "", 0),
                new MentorModel(json, "", "", ""), Clock.systemUTC(), "", "", "");
        Holiday.enable(state, planner, until, start);
        var current = Holiday.current(state);
        var next = state.lessons.get(1);
        assertThat(bot.respond(state, "/lesson", Long.toString(next.id), start).text()).contains("На каникулах открыт");
        assertThat(bot.respond(state, "/move:" + current.id + ":" + current.start.getEpochSecond(), "", start).text())
                .contains("после каникул");
        assertThat(bot.respond(state, "/skip", "", start).text()).contains("после каникул");
        current.accepted = 1;
        assertThat(bot.respond(state, "/nextday", "", later).text()).contains("1 из 4", "хотя бы 2");
        assertThat(bot.respond(state, "/today", "", later).text()).contains("Урок #" + current.id, "без дедлайна");
        assertThat(planner.nextNotice(state, later)).isNull();
        assertThat(planner.planRequest(state, later).slots()).isEmpty();
        assertThat(MentorContext.snapshot(state, "покажи урок #" + next.id, later))
                .doesNotContain("Дедлайн урока", "Урок по запросу вне указанной недели");
        assertThat(bot.respond(state, "/submit", "Это результат одного из заданий текущего урока.", later).text())
                .contains("сохранена");
        current.pending = null;
        current.accepted = 2;
        assertThat(Planner.active(state, later).id).isEqualTo(current.id);
        assertThat(bot.respond(state, "/nextday", Long.toString(current.id), later).text()).contains("2/4", "Урок #" + next.id);
        assertThat(current.done).hasSize(2);
        assertThat(bot.respond(state, "/nextday", Long.toString(current.id), later).text()).contains("Урок #" + next.id);
        state = json.readValue(json.writeValueAsBytes(state), MentorState.class);
        Holiday.enable(state, planner, until, later);
        assertThat(Holiday.current(state).id).isEqualTo(next.id);
        Holiday.current(state).accepted = 1;
        assertThat(Holiday.active(state, resume.minusSeconds(1))).isTrue();
        planner.evaluate(state, resume);
        assertThat(Holiday.active(state, resume)).isFalse();
        assertThat(state.holidayLessonId).isZero();
        assertThat(Planner.active(state, resume).id).isEqualTo(next.id);
        assertThat(Planner.active(state, resume).accepted).isOne();
        assertThat(state.evaluatedDays).doesNotContainKey(Planner.date(state, later));
        assertThat(Planner.byId(state, current.id).accepted).isEqualTo(2);
        db.close();
    }

    @Test
    void canContinueAfterPreparedLessonsRunOut() {
        var start = Instant.parse("2026-12-30T12:00:00Z");
        var planner = new Planner();
        var state = new MentorState();
        planner.resetStudy(state, Planner.date(state, start), start);
        state.lessons = new java.util.ArrayList<>(List.of(state.lessons.getFirst()));
        Holiday.enable(state, planner, LocalDate.of(2027, 1, 12), start);
        var first = Holiday.current(state);
        first.accepted = 2;
        Holiday.advance(state, planner, start);
        assertThat(Holiday.current(state).id).isGreaterThan(first.id);
        assertThat(Holiday.current(state).tasks).hasSize(4);
        assertThat(state.lessons).hasSize(2);
    }
}
