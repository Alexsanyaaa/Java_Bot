package mentor;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class CurriculumTest {
    private static final Instant START = Instant.parse("2026-12-29T18:00:00Z");

    @Test
    void rotationOverSixtyDaysRespectsPrerequisitesAndTheTwoGitLessons() {
        var planner = new Planner();
        var state = new MentorState();
        planner.resetStudy(state, Planner.date(state, START), START);
        var known = new HashSet<String>();
        var counts = new HashMap<String, Integer>();
        int git = 0;
        var lastDay = new HashMap<String, Integer>();
        for (int day = 0; day < 60; day++) {
            var now = START.plusSeconds(86400L * day);
            planner.evaluate(state, now);
            var lesson = state.lessons.stream().filter(l -> Planner.date(state, l.start).equals(Planner.date(state, now)))
                    .findFirst().orElseThrow();
            var card = lesson.tasks.getFirst();
            String main = card.topic(), pair = LearningCatalog.pairOf(card);
            assertThat(lesson.tasks).hasSize(4);
            for (String id : List.of(main, pair)) {
                assertThat(known).as(id).containsAll(LearningCatalog.requires(id));
                assertThat(day - lastDay.getOrDefault(id, -10)).as(id).isGreaterThan(6);
                lastDay.put(id, day);
                counts.merge(Curriculum.tier(id), 1, Integer::sum);
                if (id.startsWith("git-")) git++;
                assertThat(id).isNotIn("di", "mvc", "spring-errors", "mockmvc", "tests");
                assertThat(StudyMaterials.readings(id)).as(id).isNotEmpty();
            }
            if (Curriculum.briefOnly(pair)) {
                assertThat(lesson.tasks.getLast().prompt()).doesNotContain(LearningCatalog.topicTitle(pair));
            }
            known.add(main);
            known.add(pair);
            lesson.done.addAll(List.of(0, 1, 2, 3));
            lesson.accepted = lesson.position = 4;
            if (day % 10 == 9) {
                assertThat(counts).isEqualTo(Map.of("S",9,"A",6,"B",3,"C",2));
                counts.clear();
            }
        }
        assertThat(git).isEqualTo(2);
        assertThat(known).contains("jdbc", "hibernate", "db-architecture", "kafka", "junit", "docker");
    }

    @Test
    void longAbsenceDoesNotBreakScheduling() {
        var planner = new Planner();
        var state = new MentorState();
        planner.resetStudy(state, Planner.date(state, START), START);
        for (int day = 0; day < 30; day++) planner.evaluate(state, START.plusSeconds(86400L * day));
    }

    @Test
    void projectProgressSurvivesReloadAndStaleChecksCannotCreditAnotherStep() {
        var state = new MentorState();
        assertThat(PetProjects.nudge(state, START)).isNull();
        state.petId = "jobs";
        state.petModeDay = Planner.date(state, START);
        assertThat(PetProjects.nudge(state, START)).contains("Радар");
        assertThat(PetProjects.nudge(state, START)).isNull();
        var first = PetProjects.step(state);
        PetProjects.accept(state, first, START, 42);
        var json = JsonMapper.builder().build();
        var restored = json.readValue(json.writeValueAsBytes(state), MentorState.class);
        PetProjects.accept(restored, first, START, 43);
        PetProjects.accept(restored, PetProjects.step(restored), START, 42);
        assertThat(PetProjects.done(restored)).isOne();
        restored.petId = "tickets";
        PetProjects.accept(restored, first, START, 44);
        assertThat(PetProjects.done(restored)).isZero();
        assertThat(restored.petSteps).containsOnlyKeys("jobs");
        assertThat(restored.stepsByDay).isEmpty();
        assertThat(PetProjects.active(restored, START.plusSeconds(86400))).isFalse();
    }
}
