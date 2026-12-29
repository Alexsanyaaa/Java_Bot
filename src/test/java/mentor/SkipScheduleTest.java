package mentor;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class SkipScheduleTest {
    private static final Instant NOW = Instant.parse("2026-12-11T17:00:00Z");
    private static final LocalDate FRIDAY = LocalDate.of(2026, 12, 11);
    private static final Instant SATURDAY = NOW.plusSeconds(86400);
    private final Planner planner = new Planner();

    @Test
    void skippingKeepsTheLessonsAndMovesThemToTheNextDays() {
        var state = prepare();
        var originalDays = days(state);
        var originalTopics = topics(state);
        var first = state.lessons.getFirst();
        first.started = true;
        first.flexibleReminderSlot = 5;
        state.commitLessonId = first.id;
        state.commitAt = NOW.plusSeconds(300);
        state.snoozeUntil = NOW.plusSeconds(1200);

        assertThat(planner.skipDay(state, FRIDAY, NOW)).contains("перенесён на 2026-12-12");
        assertThat(state.skippedDays).containsExactly(FRIDAY);
        assertThat(Planner.active(state, NOW)).isNull();
        assertThat(planner.nextNotice(state, NOW)).isNull();
        assertThat(state.commitAt).isNull();
        assertThat(state.snoozeUntil).isNull();
        assertThat(first.started).isTrue();
        assertThat(first.flexibleReminderSlot).isZero();
        assertShiftedByOne(state, originalDays);
        assertThat(topics(state)).isEqualTo(originalTopics);

        var mapper = JsonMapper.builder().build();
        var reloaded = mapper.readValue(mapper.writeValueAsString(state), MentorState.class);
        planner.evaluate(reloaded, SATURDAY);
        assertThat(Planner.active(reloaded, SATURDAY).id).isEqualTo(first.id);
        assertShiftedByOne(reloaded, originalDays);
        assertThat(topics(reloaded).entrySet()).containsAll(originalTopics.entrySet());
        assertThat(reloaded.evaluatedDays).doesNotContainKey(FRIDAY);
        assertThat(planner.skipDay(reloaded, FRIDAY.plusDays(1), SATURDAY)).contains("уже использован");
    }

    @Test
    void recoversYesterdaysLegacySkipOnceAndKeepsTheAlreadyStartedLesson() {
        var state = prepare();
        var skipped = state.lessons.getFirst();
        var today = state.lessons.get(1);
        var following = state.lessons.get(2);
        var oldTopic = skipped.tasks.getFirst().topic();
        skipped.paused = true;
        skipped.windowClosed = true;
        state.skippedDays.add(FRIDAY);
        today.started = true;
        today.pending = new MentorState.Attempt("Решение на проверке", SATURDAY);
        Instant start = today.start;
        var submittedTasks = List.copyOf(today.tasks);

        planner.evaluate(state, SATURDAY);
        assertThat(today.start).isEqualTo(start);
        assertThat(today.pending).isNotNull();
        assertThat(today.tasks).isEqualTo(submittedTasks);
        assertThat(Planner.active(state, SATURDAY)).isSameAs(today);
        assertThat(Planner.date(state, skipped.start)).isEqualTo(FRIDAY.plusDays(2));
        assertThat(Planner.date(state, following.start)).isEqualTo(FRIDAY.plusDays(3));
        assertThat(skipped.paused).isFalse();
        assertThat(skipped.windowClosed).isFalse();
        assertThat(skipped.tasks.getFirst().topic()).isEqualTo(oldTopic);

        var dates = days(state);
        planner.evaluate(state, SATURDAY);
        assertThat(days(state)).isEqualTo(dates);
    }

    @Test
    void movesFixedWindowsAtTheirLocalTimesAndLeavesAnExistingDayOff() {
        var state = new MentorState();
        state.zone = "Europe/Berlin";
        LocalDate saturday = LocalDate.of(2026, 3, 28);
        Instant now = Planner.at(state, saturday, LocalTime.NOON);
        state.windows.put(6, LocalTime.of(19, 0));
        state.windows.put(7, LocalTime.of(19, 0));
        planner.draft(state, now);
        assertThat(planner.confirm(state, now)).isEqualTo(2);
        state.skippedDays.add(saturday.plusDays(2)); // already arranged Monday off
        var first = state.lessons.getFirst();
        var second = state.lessons.get(1);

        planner.skipDay(state, saturday, now);

        assertThat(first.start).isEqualTo(Planner.at(state, saturday.plusDays(1), LocalTime.of(19, 0)));
        assertThat(second.start).isEqualTo(Planner.at(state, saturday.plusDays(3), LocalTime.of(19, 0)));
    }

    private MentorState prepare() {
        var state = new MentorState();
        planner.resetStudy(state, FRIDAY, NOW);
        planner.evaluate(state, NOW);
        return state;
    }

    private static Map<Long, LocalDate> days(MentorState state) {
        return state.lessons.stream().collect(Collectors.toMap(lesson -> lesson.id,
                lesson -> Planner.date(state, lesson.start)));
    }

    private static Map<Long, String> topics(MentorState state) {
        return state.lessons.stream().collect(Collectors.toMap(lesson -> lesson.id,
                lesson -> lesson.tasks.getFirst().topic()));
    }

    private static void assertShiftedByOne(MentorState state, Map<Long, LocalDate> originalDays) {
        originalDays.forEach((id, before) -> assertThat(Planner.date(state, Planner.byId(state, id).start))
                .isEqualTo(before.plusDays(1)));
    }
}
