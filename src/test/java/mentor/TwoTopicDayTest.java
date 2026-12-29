package mentor;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import org.junit.jupiter.api.Test;

/** 2026-12-03: two topics a day, the concurrency ladder in order, practice easy → hard, plain answers to questions. */
class TwoTopicDayTest {
    private static final Instant DEC_03 = Instant.parse("2026-12-03T10:00:00Z");

    private static MentorState fresh(Planner planner) {
        var state = new MentorState();
        planner.resetStudy(state, LocalDate.of(2026, 12, 3), DEC_03);
        planner.evaluate(state, DEC_03);
        return state;
    }

    @Test
    void everyDayHasTwoTopicsFromDifferentAreasAndConcurrencyIsNeverTheMainOne() {
        var state = fresh(new Planner());
        assertThat(state.lessons).hasSize(7).allSatisfy(lesson -> {
            String main = lesson.tasks.getFirst().topic();
            String pair = LearningCatalog.pairOf(lesson.tasks.getFirst());
            assertThat(pair).isNotEmpty();
            assertThat(LearningCatalog.area(pair)).isNotEqualTo(LearningCatalog.area(main));
            assertThat(LearningCatalog.area(main)).isNotEqualTo(LearningCatalog.CONCURRENCY);
            assertThat(lesson.tasks.get(2).prompt()).contains("1) ", "2) ");
            var practice = lesson.tasks.getLast().prompt();
            assertThat(practice).startsWith("Три задачи").contains(LearningCatalog.topicTitle(main));
            if (Curriculum.briefOnly(pair)) assertThat(practice).doesNotContain(LearningCatalog.topicTitle(pair));
            else assertThat(practice).contains(LearningCatalog.topicTitle(pair));
        });
    }

    @Test
    void concurrencyGoesStepByStepAfterItsBase() {
        var state = fresh(new Planner());
        var known = new HashSet<String>();
        var ladder = new ArrayList<String>();
        for (var lesson : state.lessons) {
            for (String topic : java.util.List.of(lesson.tasks.getFirst().topic(), LearningCatalog.pairOf(lesson.tasks.getFirst()))) {
                assertThat(LearningCatalog.ready(topic, known)).as(topic + " after " + known).isTrue();
                if (LearningCatalog.area(topic).equals(LearningCatalog.CONCURRENCY)) ladder.add(topic);
            }
            known.add(lesson.tasks.getFirst().topic());
            known.add(LearningCatalog.pairOf(lesson.tasks.getFirst()));
        }
        assertThat(ladder).startsWith("threads").doesNotHaveDuplicates();
        assertThat(ladder.indexOf("synchronized")).isGreaterThan(ladder.indexOf("threads"));
    }

    @Test
    void theHardTaskComesOnlyForAStudiedMainTopic() {
        var fresh = LearningCatalog.dailyPractice("collections", "threads", false).prompt();
        var studied = LearningCatalog.dailyPractice("collections", "threads", true).prompt();
        assertThat(fresh).doesNotContain("Со звёздочкой").contains("1) Разминка, Потоки", "3) Посложнее, Равенство");
        assertThat(studied).contains("3) Со звёздочкой, Равенство");
    }

    @Test
    void mainTopicIsDeepAndTheSecondShort() {
        var theory = LearningCatalog.theoryForTopics("sql", "di");
        assertThat(theory.prompt()).startsWith(LearningCatalog.topicTitle("sql") + " — подробно.")
                .contains(LearningCatalog.PAIR_MARK + LearningCatalog.topicTitle("di") + " — коротко.");
        assertThat(theory.resource()).contains("Основная тема", "Вторая тема");
        assertThat(LearningCatalog.pairOf(theory)).isEqualTo("di");
        assertThat(LearningCatalog.gradingCriterion(theory)).isEqualTo(theory.criterion());
        assertThat(LearningCatalog.card(theory)).contains("✍️ Задание:", "2) Вторая тема");
    }

    @Test
    void anUntouchedExecutorsDayBeforeThreadBasicsIsReplanned() {
        var planner = new Planner();
        var state = fresh(planner);
        var today = state.lessons.getFirst();
        today.tasks = new ArrayList<>(LearningCatalog.day(state, LocalDate.of(2026, 12, 3), "executors", today.tasks.get(1)));
        today.started = true; // the card was shown, nothing was sent
        state.curriculumVersion = 4;

        planner.evaluate(state, DEC_03);

        assertThat(today.tasks.getFirst().topic()).isNotEqualTo("executors");
        assertThat(Curriculum.tier(LearningCatalog.pairOf(today.tasks.getFirst()))).isEqualTo("S");
        assertThat(state.curriculumVersion).isEqualTo(6);
    }

    @Test
    void aLessonWithWorkKeepsItsTopic() {
        var planner = new Planner();
        var state = fresh(planner);
        var today = state.lessons.getFirst();
        today.tasks = new ArrayList<>(LearningCatalog.day(state, LocalDate.of(2026, 12, 3), "executors", today.tasks.get(1)));
        today.started = true;
        today.done.add(1);
        today.accepted = 1;
        state.curriculumVersion = 4;

        planner.evaluate(state, DEC_03);

        assertThat(today.tasks.getFirst().topic()).isEqualTo("executors");
    }

    @Test
    void plainQuestionsAreToldApartFromPlanQuestions() {
        assertThat(MentorBot.asksTheory("Чем LinkedList отличается от ArrayList?")).isTrue();
        assertThat(MentorBot.asksTheory("объясни volatile")).isTrue();
        assertThat(MentorBot.asksTheory("что мне делать дальше?")).isFalse();
        assertThat(MentorBot.asksTheory("какое сегодня задание?")).isFalse();
        assertThat(MentorBot.asksTheory("Вот решение:\npublic class A {}\nпочему не работает?")).isFalse();
    }

    @Test
    void lessonNaggingIsCutFromAnAnswerToAQuestion() {
        String answer = "LinkedList — двусвязный список: вставка в начало за O(1), доступ по индексу за O(n). "
                + "ArrayList держит массив, поэтому get(i) за O(1). На собесе спросят, что быстрее в середине. "
                + "Шаг 3 урока #15 всё ещё на месте, хватит теорию гонять.";
        assertThat(MentorBot.withoutLessonNag(answer)).contains("двусвязный", "get(i)").doesNotContain("Шаг 3", "урока #15");
    }
}
