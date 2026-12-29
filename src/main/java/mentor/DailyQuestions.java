package mentor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import mentor.MentorState.Lesson;
import mentor.MentorState.Task;

/** Keeps lesson questions separate from the canonical recall bank. */
final class DailyQuestions {
    private static final String SCENARIOS = "Вопросы по темам урока:";
    private static final Pattern ITEM = Pattern.compile("(?m)^\\s*[123]\\)\\s*(?:(?:Разминка|Посложнее|Со звёздочкой)[^.!?]*\\.\\s*)?");
    private static final Pattern WORDS = Pattern.compile("[^\\p{L}\\p{N}]+");
    private record Question(String prompt, String criterion) {}

    private static final Map<String, Question> INTERVIEW = Map.ofEntries(
            q("collections", "Ключ положили в HashMap, затем изменили поле, участвующее в equals и hashCode. Почему get может перестать находить эту запись?", "После изменения хеша поиск идёт в другую корзину или не совпадает с сохранённым хешем. Для ключа нужны неизменяемые поля идентичности."),
            q("interfaces", "Библиотека добавила абстрактный метод в публичный интерфейс. Что будет с чужими реализациями при пересборке? Как добавить поведение мягче?", "Существующие конкретные реализации обязаны реализовать новый абстрактный метод. Совместимое поведение можно дать через подходящий default."),
            q("exceptions", "В try-with-resources падают и тело блока, и close(). Какое исключение увидит вызывающий код и где искать второе?", "Основное исключение из тела остаётся основным, исключение close доступно через getSuppressed()."),
            q("threads", "Поток остановили на join(). Что именно находится в ожидании и при каком событии выполнение продолжится?", "Ждёт вызывающий поток до завершения целевого, с поправкой на прерывание и таймаут для перегрузок."),
            q("thread-stop", "Почему тысяча виртуальных потоков не ускорит тысячу одновременно запущенных CPU-bound расчётов?", "Производительность ограничивают ядра, а виртуальные потоки полезны при большом числе задач, ожидающих I/O."),
            q("synchronized", "Два экземпляра сервиса обновляют одно static-поле из synchronized-метода экземпляра. Почему защита неполная?", "У экземпляров разные мониторы, для общей информации нужен общий монитор или другой атомарный примитив."),
            q("atomicity", "Почему связка if (counter.get() < limit) counter.incrementAndGet() может превысить лимит даже с AtomicInteger?", "Две атомарные операции образуют неатомарную проверку с обновлением. Нужен CAS-цикл или блокировка."),
            q("wait-notify", "Производитель меняет состояние, вызывает notifyAll() и ещё секунду держит монитор. Когда проснувшийся потребитель сможет проверить условие?", "После повторного захвата монитора, который освободит производитель; уведомление само его не отпускает."),
            q("locks", "В двух местах код берёт блокировки A и B в разном порядке. Как убрать возможность взаимной блокировки без таймаутов?", "Задать единый порядок захвата обеих блокировок во всех путях."),
            q("executors", "Пул из одного потока выполняет задачу, которая отправляет в тот же пул ещё одну задачу и ждёт её через get(). Что случится?", "Единственный исполнитель занят ожиданием, вложенная задача не начнётся; нужно убрать блокирующее ожидание или разделить исполнение."),
            q("completable", "Вызов thenApply возвращает CompletableFuture<CompletableFuture<User>>. Как получить один плоский результат и почему?", "thenCompose разворачивает асинхронный результат, thenApply применяет обычное отображение."),
            q("sql", "Нужны все клиенты, включая тех, у кого нет оплаченных заказов. Куда поместить фильтр по статусу заказа, чтобы не потерять таких клиентов?", "Предикат по правой таблице ставится в ON левого соединения; WHERE отбрасывает строки с NULL."),
            q("di", "Контейнер видит две реализации PaymentGateway. Как выбрать одну для конкретного сервиса и как сделать этот выбор явным?", "Подойдёт Qualifier на точке внедрения; Primary задаёт общий вариант по умолчанию."),
            q("mvc", "Почему одинаковый объект ответа может получить разные Content-Type в зависимости от Accept запроса?", "Spring MVC согласует представление по Accept и выбирает подходящий HttpMessageConverter."),
            q("dto", "Клиент прислал неизвестное поле и пропустил обязательное. Какие настройки или механизмы отвечают за эти две ситуации?", "Неизвестные поля регулируются десериализацией; обязательность может проверяться конструктором десериализации или Bean Validation по контракту."),
            q("jpa", "Почему getReferenceById может вернуть объект до SQL-запроса, а ошибка отсутствующей строки появиться позже?", "Может вернуть ленивую ссылку, доступ к состоянию запускает загрузку и может выявить отсутствие строки."),
            q("transactions", "Почему вызов transactional-метода из другого метода того же Spring-бина может не открыть транзакцию?", "При стандартном проксировании self-invocation обходит прокси и его перехватчик."),
            q("streams", "Почему ArrayList в побочном эффекте forEach ломается при parallelStream? Как получить список безопасно?", "Изменения общего ArrayList не синхронизированы; использовать toList или корректный коллектор."),
            q("http-auth", "Чем проверка JWT-подписи отличается от проверки, что токен можно принимать прямо сейчас для этого сервиса?", "Кроме подписи проверяют сроки, issuer, audience и применимые ограничения токена."),
            q("tests", "Модульный тест зелёный, а после миграции INSERT падает на NOT NULL. Какой тест поймает регрессию и почему?", "Интеграционный тест с реальной схемой после миграций и выполнением INSERT обнаружит ограничение, мок — нет."),
            q("generics", "Что можно безопасно прочитать и добавить через List<? super Integer> и почему?", "Можно добавить Integer, результат чтения гарантирован только как Object."),
            q("optional", "Колбэк поиска адреса возвращает Optional<Address>. Как избежать вложенного Optional и где сохранится пустой результат?", "Использовать flatMap; пустой внешний или внутренний Optional остаётся пустым."),
            q("sql-aggregates", "Как вернуть группы, в которых суммарная выручка выше заданной суммы? Почему фильтр по сумме не помещают в WHERE?", "SUM вычисляется после группировки; условие по агрегату задаётся в HAVING."),
            q("indexes", "Есть индекс (tenant_id, created_at). Почему он хорошо подходит для сортировки по created_at внутри tenant_id, но не обещает тот же эффект для всех tenant?", "Индекс упорядочен сначала по tenant_id, затем по created_at; ограничение первого столбца даёт нужный порядок на диапазоне."),
            q("spring-errors", "Два @ExceptionHandler подходят под исключение: один ловит общий класс, другой конкретный. Как сделать ответ предсказуемым?", "Использовать конкретный обработчик и учитывать приоритет контроллера и порядок advice."),
            q("collectors", "Почему toMap без mergeFunction ломается при одинаковых ключах и как сохранить обе записи?", "По умолчанию дубликат ключа вызывает исключение; для нескольких значений подойдёт groupingBy или явная функция объединения."),
            q("mockmvc", "MockMvc успешно вызывает контроллер, но в бою запрос даёт 403. Как проверить цепочку фильтров в тесте?", "Подключить Spring Security filter chain в MockMvc и явно проверить запрос с подходящими и отсутствующими полномочиями.")
    );

    private DailyQuestions() {}

    private static Map.Entry<String, Question> q(String topic, String prompt, String criterion) {
        return Map.entry(topic, new Question(prompt, criterion));
    }

    static void refresh(MentorState state, Instant now) {
        var used = new HashSet<String>();
        var lessons = state.lessons.stream().filter(lesson -> !lesson.paused)
                .sorted(Comparator.comparing(lesson -> lesson.start)).toList();
        for (Lesson lesson : lessons) {
            if (!lesson.end().isAfter(now) || lesson.windowClosed) register(lesson, used);
        }
        for (Lesson lesson : lessons) {
            if (!lesson.end().isAfter(now) || lesson.windowClosed || lesson.tasks.size() != 4) continue;
            Task theory = lesson.tasks.getFirst();
            String main = theory.topic();
            if (!LearningCatalog.studyTopics().contains(main)) continue;
            String pair = LearningCatalog.pairOf(theory);
            if (canEdit(lesson, 0) && (legacyQuestion(theory) || conflicts(theory, used))) {
                lesson.tasks.set(0, LearningCatalog.freshTheory(theory, pair, conflicts(theory, used)));
            }
            used.addAll(fingerprints(lesson.tasks.getFirst()));
            Task interview = lesson.tasks.get(2);
            if (canEdit(lesson, 2) && interview.type().equals("Собеседование")
                    && (!interview.prompt().startsWith(SCENARIOS) || conflicts(interview, used))) {
                lesson.tasks.set(2, interview(main, pair, used));
            }
            used.addAll(fingerprints(lesson.tasks.get(2)));
            Task practice = lesson.tasks.get(3);
            if (canEdit(lesson, 3) && practice.type().equals("Практика") && conflicts(practice, used)) {
                lesson.tasks.set(3, LearningCatalog.freshPractice(main, pair, used));
            }
            used.addAll(fingerprints(lesson.tasks.get(3)));
        }
    }

    private static void register(Lesson lesson, Set<String> used) {
        for (Task task : lesson.tasks) {
            if (task.type().equals("Теория") || task.type().equals("Собеседование") || task.type().equals("Практика")) {
                used.addAll(fingerprints(task));
            }
        }
    }

    private static boolean canEdit(Lesson lesson, int index) {
        return !lesson.scheduleShifted && lesson.pending == null && !lesson.stepDone(index)
                && (lesson.position != index || lesson.lastAttempt.isBlank() && lesson.hints == 0);
    }

    private static boolean legacyQuestion(Task task) {
        return !LearningCatalog.topicsIn(task).isEmpty();
    }

    private static Task interview(String main, String pair, Set<String> used) {
        var topics = new ArrayList<String>();
        topics.add(main);
        if (!pair.isBlank()) topics.add(pair);
        // Keep questions on the day's topics. If their prepared scenarios ran out, stop asking reused questions.
        var questions = topics.stream().map(id -> {
            var unit = Curriculum.UNITS.get(id);
            return unit == null ? INTERVIEW.get(id) : new Question(unit.question(), unit.answer());
        }).filter(java.util.Objects::nonNull).filter(question -> !used.contains(key(question.prompt()))).toList();
        var prompt = new StringBuilder(SCENARIOS);
        var criterion = new StringBuilder();
        for (Question question : questions) {
            int number = questions.indexOf(question) + 1;
            prompt.append('\n').append(number).append(") ").append(question.prompt());
            criterion.append(number).append(") ").append(question.criterion()).append(' ');
        }
        if (questions.isEmpty()) {
            prompt.append("\n1) Назови новый пограничный случай из темы «").append(LearningCatalog.topicTitle(main))
                    .append("», которого ещё не было в заданиях. Как он повлияет на решение и чем ты это проверишь?");
            criterion.append("Новый случай по теме, объяснение его эффекта и подходящая проверка.");
        }
        return new Task("Собеседование", main, LearningCatalog.INTERVIEW_MINUTES, prompt.toString(), criterion.toString(),
                "", null, null);
    }

    private static boolean conflicts(Task task, Set<String> used) {
        return fingerprints(task).stream().anyMatch(used::contains);
    }

    private static List<String> fingerprints(Task task) {
        String exercise = LearningCatalog.exercise(task)
                .split("(?m)^(?:Пришли:|Отвечай как на собесе:)", 2)[0].strip();
        var items = ITEM.split(exercise);
        if (items.length == 1) return exercise.isEmpty() ? List.of() : List.of(key(exercise));
        return java.util.Arrays.stream(items).skip(1).map(DailyQuestions::key).filter(item -> !item.isEmpty()).toList();
    }

    static String key(String text) {
        return WORDS.matcher(text.strip().toLowerCase(Locale.ROOT).replace('ё', 'е')).replaceAll(" ").strip();
    }

    static boolean answeredRecall(MentorState state, String topic) {
        return state.answeredRecallTopics.contains(topic) || state.recallAnswered && topic.equals(state.recallTopic)
                || state.lessons.stream().anyMatch(lesson -> {
                    for (int i = 0; i < lesson.tasks.size(); i++) {
                        if (lesson.stepDone(i) && LearningCatalog.topicsIn(lesson.tasks.get(i)).contains(topic)) return true;
                    }
                    return false;
                });
    }
}
