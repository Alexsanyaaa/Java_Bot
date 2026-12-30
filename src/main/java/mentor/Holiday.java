package mentor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;

import mentor.MentorState.Lesson;

final class Holiday {
    private static final Comparator<Lesson> ORDER = Comparator.comparing((Lesson lesson) -> lesson.start)
            .thenComparingLong(lesson -> lesson.id);

    private Holiday() {}

    static boolean active(MentorState state, Instant now) {
        return state.holidayLessonId != 0 && Planner.date(state, now).isBefore(state.holidayUntil);
    }

    static boolean contains(MentorState state, LocalDate day) {
        return state.holidayFrom != null && !day.isBefore(state.holidayFrom) && day.isBefore(state.holidayUntil);
    }

    static Lesson current(MentorState state) {
        return Planner.byId(state, state.holidayLessonId);
    }

    static String heading(MentorState state) {
        return "Каникулы до " + state.holidayUntil.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM"))
                + " · занимайся в любое время, без дедлайна.";
    }

    static void enable(MentorState state, Planner planner, LocalDate until, Instant now) {
        LocalDate today = Planner.date(state, now);
        if (!today.isBefore(until) || state.holidayUntil != null && !until.isAfter(state.holidayUntil)) return;
        Lesson first = state.lessons.stream().filter(lesson -> !lesson.paused && !lesson.holidayClosed && !lesson.carried
                        && !Planner.date(state, lesson.start).isBefore(today))
                .min(ORDER).orElseGet(() -> planner.appendHolidayLesson(state, today, now));
        state.holidayFrom = today;
        state.holidayUntil = until;
        state.holidayLessonId = first.id;
        state.commitAt = null;
        state.snoozeUntil = null;
        state.draft.clear();
    }

    static void advance(MentorState state, Planner planner, Instant now) {
        Lesson current = current(state);
        Lesson next = remaining(state, current).stream().findFirst().orElseGet(() -> {
            LocalDate day = Planner.date(state, current.start).plusDays(1);
            return planner.appendHolidayLesson(state, day, now);
        });
        current.holidayClosed = true;
        current.windowClosed = true;
        current.strict = false;
        // Put completed work on its actual study day so it stays in history even if it was scheduled for later.
        current.start = Planner.at(state, Planner.date(state, now), Planner.DAY_START);
        current.flexibleEnd = now;
        state.holidayLessonId = next.id;
    }

    static void finishIfDue(MentorState state, Instant now) {
        if (state.holidayLessonId == 0 || active(state, now)) return;
        Lesson current = current(state);
        LocalDate day = Planner.date(state, now);
        ZoneId zone = ZoneId.of(state.zone);
        for (Lesson lesson : remainingIncludingCurrent(state, current)) {
            if (state.flexible) {
                lesson.start = Planner.at(state, day, Planner.DAY_START);
                lesson.flexibleEnd = Planner.at(state, day.plusDays(1), Planner.DAY_START);
            } else {
                var time = lesson.start.atZone(zone).toLocalTime();
                lesson.start = Planner.at(state, day, state.windows.getOrDefault(day.getDayOfWeek().getValue(), time));
                if (lesson.start.isBefore(now)) lesson.start = now;
                lesson.flexibleEnd = null;
            }
            lesson.windowClosed = false;
            lesson.carried = false;
            lesson.scheduleShifted = true;
            lesson.preSent = false;
            lesson.startSent = false;
            lesson.followupSent = false;
            lesson.flexibleReminderSlot = 0;
            lesson.strict = false;
            lesson.strictCounted = false;
            day = day.plusDays(1);
        }
        state.holidayLessonId = 0;
    }

    private static List<Lesson> remaining(MentorState state, Lesson current) {
        return remainingIncludingCurrent(state, current).stream().filter(lesson -> lesson != current).toList();
    }

    private static List<Lesson> remainingIncludingCurrent(MentorState state, Lesson current) {
        if (current == null) return List.of();
        return state.lessons.stream().filter(lesson -> !lesson.paused && !lesson.holidayClosed
                && ORDER.compare(lesson, current) >= 0).sorted(ORDER).toList();
    }
}
