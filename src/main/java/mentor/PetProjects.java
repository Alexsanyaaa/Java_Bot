package mentor;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import mentor.MentorState.Task;

final class PetProjects {
    record Pet(String id, String title, String goal, List<String> steps) {}

    static final List<Pet> ALL = List.of(
            new Pet("jobs", "Радар стажировок", "Выбери вакансии, до которых тебе осталось подтянуть один навык.", List.of(
                    "Создай схему radar и таблицу для импорта ~/javka/oleg-lab/job-skills.csv через DBeaver или psql (\\copy). Покажи число строк и уникальных job_id. Почему числа разные?",
                    "Разнеси вакансии, навыки и связи по трём таблицам. Импортируй повторно. Покажи, что число связей не выросло.",
                    "Выведи топ-5 требований по каждому уровню. Считай долю уникальных вакансий, покажи числитель и знаменатель.",
                    "Запиши свои навыки в отдельную таблицу. Найди вакансии, где не хватает ровно одного. Проверь вручную один пример или объясни пустой результат.",
                    "В ~/javka/oleg-lab добавь поиск по уровню через JDBC и PreparedStatement. Покажи вывод для существующего и неизвестного уровня.",
                    "Сформируй короткий отчёт для отклика. Выбери три вакансии, проверь актуальность по ссылкам в java-jobs.json и объясни, что подтянуть первым.")),
            new Pet("tickets", "Последний билет", "Два клиента одновременно бронируют одно место. Победить должен один.", List.of(
                    "В схеме tickets опиши сеансы, места и брони. Попробуй дважды продать место на один сеанс и покажи ограничение, которое сработало.",
                    "Открой два независимых соединения oleg-sql. Забронируй последнее место в обеих транзакциях, покажи, кто ждёт и что меняет ROLLBACK.",
                    "Сделай JDBC-операцию бронирования. Верни занято или успешно и покажи результат двух попыток для одного места.",
                    "Добавь срок брони. Покажи запрос свободных мест до и после истечения срока на фиксированных датах.",
                    "Сохрани ключ идемпотентности. Повтори один запрос дважды, покажи одинаковый номер брони и одну строку в БД.",
                    "Сравни EXPLAIN ANALYZE списка активных броней до и после индекса на своих данных. Объясни, почему план изменился или остался тем же.")),
            new Pet("events", "Заказ-призрак", "Симулятор доставки событий с дублями и сбоями. Достаточно Java и PostgreSQL, брокер не нужен.", List.of(
                    "Подготовь файл событий с event_id, order_id, версией и статусом. Добавь дубль и запоздавшее событие. Покажи порядок чтения Java-клиентом.",
                    "В схеме events сохрани журнал и текущее состояние заказа. Докажи, что повтор event_id не меняет состояние.",
                    "Обновляй статус только при более новой версии. Пришли состояние после подачи версий 1, 3, 2.",
                    "Свяжи запись события и обновление заказа одной JDBC-транзакцией. Сымитируй ошибку между записями, покажи состояние после отката.",
                    "Запиши позицию чтения, перезапусти клиент с предыдущей позиции. Сравни итог с непрерывным запуском.",
                    "Разложи события по трём очередям по ключу заказа. Покажи распределение и объясни, как ключ, partition и offset соотносятся с Kafka.")));

    static Pet selected(MentorState state) {
        return ALL.stream().filter(p -> p.id().equals(state.petId)).findFirst().orElse(null);
    }

    static boolean active(MentorState state, Instant now) {
        return Planner.date(state, now).equals(state.petModeDay) && selected(state) != null;
    }

    static int done(MentorState state) {
        return state.petSteps.getOrDefault(state.petId, 0);
    }

    static Task step(MentorState state) {
        Pet pet = selected(state);
        int index = done(state);
        if (pet == null || index >= pet.steps().size()) return null;
        return new Task("Пет-проект", "pet-" + pet.id() + "-" + index, 30, pet.steps().get(index),
                "Объясни результат и приведи запрошенную проверку для этого шага.", "", null, null);
    }

    static String status(MentorState state) {
        Pet pet = selected(state);
        if (pet == null) return "Выбери пет-проект через /pets.";
        Task task = step(state);
        return "🧩 " + pet.title() + " · " + done(state) + "/" + pet.steps().size() + "\n" + pet.goal()
                + (task == null ? "\nПроект завершён! Другие проекты — /pets."
                : "\n\nШаг " + (done(state) + 1) + ". " + task.prompt()
                    + "\n\nОтчёт — /petdone текст. Обсуждение — /pet. Вернуться к уроку — /daily.");
    }

    static String accept(MentorState state, Task reviewed, Instant now, long update) {
        if (reviewed == null || !reviewed.equals(step(state)) || (update > 0 && state.petLastUpdate == update))
            return "Шаг уже сменился. Текущий статус — /pet.";
        state.petLastUpdate = update;
        state.petSteps.put(state.petId, done(state) + 1);
        state.petStepDay = Planner.date(state, now);
        return "Шаг пет-проекта засчитан.\n\n" + status(state);
    }

    static String nudge(MentorState state, Instant now) {
        var day = Planner.date(state, now);
        var time = now.atZone(ZoneId.of(state.zone)).toLocalTime();
        if (step(state) == null || day.equals(state.petNudgeDay) || day.equals(state.petStepDay)
                || Planner.isPaused(state, day) || state.skippedDays.contains(day)
                || time.isBefore(SchoolMentor.NUDGE_FROM) || !time.isBefore(SchoolMentor.NUDGE_UNTIL)) return null;
        state.petNudgeDay = day;
        return "Как там «" + selected(state).title() + "»? Покажешь, что уже работает?\n" + step(state).prompt();
    }

    private PetProjects() {}
}
