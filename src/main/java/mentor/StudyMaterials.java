package mentor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Hand-picked reading for each topic, in Russian: Metanit, Habr, JavaRush and YouTube. The owner asked on
 * 2026-12-03 for articles and videos instead of English documentation (a browser translator also translates the
 * code). Every URL was opened on 2026-12-03; YouTube videos were checked through oEmbed (title and channel).
 * Where no single good video was found, a YouTube search link is given, so a dead video never breaks a lesson.
 */
final class StudyMaterials {
    private StudyMaterials() {}

    record Reading(String title, String url, int minutes, String focus, String boundary) {
        String text() {
            return title + " · ~" + minutes + " мин\n" + url
                    + "\nИзучить: " + focus + "\nГраница чтения: " + boundary;
        }
    }

    static String forTopic(String topic) {
        return readings(topic).stream().map(Reading::text).collect(Collectors.joining("\n\n"));
    }

    private static final String METANIT = "https://metanit.com/java/tutorial/";
    private static final String METANIT_PG = "https://metanit.com/sql/postgresql/";

    static List<Reading> readings(String topic) {
        var unit = Curriculum.UNITS.get(topic);
        if (unit != null) return List.of(reading(unit.title(), unit.url(), 20, unit.focus(),
                "Прочитай только разделы по этим понятиям и первый пример. "
                        + (Curriculum.briefOnly(topic) ? "Достаточно объяснения, запуск не нужен." : "Остальное пропусти.")));
        return switch (topic) {
            case "collections" -> List.of(
                    metanit("Metanit: класс Object", "3.9.php", 12,
                            "equals, hashCode и почему их переопределяют вместе.",
                            "Только подразделы про hashCode и equals; клонирование пропустить."),
                    metanit("Metanit: HashMap", "5.8.php", 13,
                            "put, get, containsKey и замену значения по существующему ключу.",
                            "Разделы Map и HashMap; обход всех методов API не нужен."),
                    search("YouTube: как устроен HashMap", "java HashMap как устроен equals hashCode", 15));
            case "interfaces" -> List.of(
                    metanit("Metanit: интерфейсы", "3.7.php", 9,
                            "Объявление интерфейса, implements, методы default, static и private.",
                            "Разделы про методы; вложенные интерфейсы пропустить."),
                    metanit("Metanit: множественная реализация интерфейсов", "3.29.php", 8,
                            "Конфликт одинаковых default-методов и выбор реализации через Interface.super.",
                            "Пример с двумя интерфейсами и два способа устранить конфликт."),
                    metanit("Metanit: абстрактные классы", "3.6.php", 8,
                            "Состояние, конструктор и абстрактный метод; отличие от интерфейса.",
                            "Определение и первый пример наследования."));
            case "exceptions" -> List.of(
                    metanit("Metanit: try/catch/finally", "2.10.php", 10,
                            "Порядок выполнения при успешном вызове и при исключении.",
                            "Первые примеры до раздела про сокращённую конструкцию."),
                    metanit("Metanit: классы исключений", "4.2.php", 8,
                            "Различие проверяемых и непроверяемых исключений, роль RuntimeException.",
                            "Иерархия и подразделы про два вида исключений."),
                    metanit("Metanit: try-с-ресурсами", "6.2.php", 7,
                            "Закрытие ресурса при нормальном выходе и при ошибке, роль AutoCloseable.",
                            "Первый пример автоматического закрытия; детали файлового API не учить."));
            case "threads" -> List.of(
                    metanit("Metanit: многопоточность и класс Thread", "8.1.php", 7,
                            "Что такое поток, главный поток, методы start, join, sleep и состояния потока.",
                            "Вся страница; таблицу состояний выпиши себе."),
                    metanit("Metanit: создание и выполнение потоков", "8.2.php", 8,
                            "Два способа: наследник Thread и Runnable (в том числе лямбдой). Почему start(), а не run().",
                            "Вся страница."),
                    metanit("Metanit: управление потоками", "8.11.php", 8,
                            "join, sleep, имя и приоритет потока, потоки-демоны.",
                            "Вся страница."),
                    video("YouTube: «Многопоточность в Java БАЗА за 40 минут» (Павел Сорокин)", "NCCQOw5d1lY", 15,
                            "То же самое вживую: создание потоков и join.",
                            "Можно вместо одной из статей. Смотри, пока не начнётся synchronized, — это следующая ступень."));
            case "thread-stop" -> List.of(
                    metanit("Metanit: завершение и прерывание потока", "8.4.php", 10,
                            "Остановка через флаг, interrupt(), isInterrupted() и InterruptedException у sleep.",
                            "Вся страница."),
                    metanit("Metanit: виртуальные потоки", "8.12.php", 10,
                            "Чем виртуальный поток отличается от обычного, Thread.ofVirtual() и startVirtualThread().",
                            "Вся страница; пул виртуальных потоков — бегло, пулы будут позже."),
                    habr("Хабр: «Многопоточность в Java»", "https://habr.com/ru/post/164487/", 7,
                            "Раздел про прерывание: что делает interrupt() и почему нельзя глотать InterruptedException.",
                            "Только раздел про прерывание потоков."));
            case "synchronized" -> List.of(
                    metanit("Metanit: синхронизация потоков, synchronized", "8.3.php", 12,
                            "Гонку на общем ресурсе, монитор объекта, synchronized-блок и synchronized-метод.",
                            "Вся страница."),
                    video("YouTube: «Ключевое слово synchronized» (Sergey Arkhipov)", "44GqCiEjY14", 13,
                            "Гонку и её исправление через synchronized на живом примере.",
                            "Весь ролик."),
                    habr("JavaRush: «Thread'ом Java не испортишь: Часть II — синхронизация»",
                            "https://javarush.com/groups/posts/2048-threadom-java-ne-isportishjh--chastjh-ii---sinkhronizacija", 10,
                            "Монитор, блокировка и состояние BLOCKED.",
                            "По желанию, если после Metanit осталось непонятно; wait/notify оттуда — на следующей ступени."));
            case "atomicity" -> List.of(
                    metanit("Metanit: volatile", "8.16.php", 6,
                            "Видимость изменения общей переменной между потоками.",
                            "Определение volatile и пример с флагом."),
                    metanit("Metanit: атомарность и Atomics", "8.17.php", 9,
                            "Почему count++ — не одна операция, потеря обновления и AtomicInteger.incrementAndGet().",
                            "Введение, пример счётчика; атомарные массивы и ссылки пока пропустить."),
                    video("YouTube: «Неблокирующая синхронизация и AtomicInteger» (Онлайн уроки по Java)", "g7ynfDFoCL4", 12,
                            "AtomicInteger вместо synchronized на примере.",
                            "Весь ролик; можно вместо второй статьи."));
            case "wait-notify" -> List.of(
                    metanit("Metanit: взаимодействие потоков, wait и notify", "8.5.php", 12,
                            "wait освобождает монитор, notify/notifyAll будят, зачем wait в цикле while; пример производитель-потребитель.",
                            "Вся страница."),
                    video("YouTube: «Методы wait и notify. Блокирующая очередь» (Sergey Arkhipov)", "CA4oUmywL28", 15,
                            "Своя блокирующая очередь на wait/notify.",
                            "Весь ролик."));
            case "locks" -> List.of(
                    metanit("Metanit: семафоры", "8.6.php", 8,
                            "Semaphore: разрешения, acquire и release, ограничение числа одновременных потоков.",
                            "Вся страница."),
                    metanit("Metanit: блокировки, ReentrantLock", "8.9.php", 8,
                            "lock/unlock в try/finally, tryLock и чем Lock гибче synchronized.",
                            "Вся страница."),
                    metanit("Metanit: условия в блокировках", "8.10.php", 6,
                            "Condition: await/signal как wait/notify для Lock.",
                            "Пример производитель-потребитель."),
                    video("YouTube: «Как устроить Deadlock» (Sergey Arkhipov)", "MKV3rPWqUvc", 10,
                            "Как два потока ждут друг друга вечно.",
                            "Весь ролик."));
            case "executors" -> List.of(
                    metanit("Metanit: Callable и Future", "8.13.php", 8,
                            "Задача с результатом, Future.get() и где поток ждёт.",
                            "Вся страница."),
                    metanit("Metanit: Executor — исполнитель задач", "8.14.php", 9,
                            "ExecutorService, submit, shutdown и закрытие пула.",
                            "Вся страница."),
                    video("YouTube: «Сервис запуска потоков (ExecutorService)» (Онлайн уроки по Java)", "jFKrnW5ElMg", 15,
                            "Разные пулы, возврат значения и исключение из задачи.",
                            "Весь ролик; можно вместо статей."));
            case "completable" -> List.of(
                    metanit("Metanit: CompletableFuture и промисы", "8.18.php", 12,
                            "supplyAsync, thenApply, thenAccept, thenCombine и join.",
                            "Вся страница."),
                    metanit("Metanit: CompletableFuture, ошибки и завершение", "8.19.php", 10,
                            "exceptionally, handle и что происходит с исключением в цепочке.",
                            "Вся страница."),
                    search("YouTube: CompletableFuture по-русски", "CompletableFuture java на русском", 15));
            case "sql" -> List.of(
                    reading("Metanit: OUTER JOIN", METANIT_PG + "6.3.php", 8,
                            "Какая строка остаётся у пользователя без заказов и где появляются NULL.",
                            "Только LEFT JOIN; RIGHT, FULL и CROSS JOIN пока пропустить."),
                    reading("Metanit: группировка в соединениях", METANIT_PG + "6.4.php", 10,
                            "Группировку по покупателю и подсчёт его заказов, включая покупателей без заказов.",
                            "Первые два запроса с Customers и Orders."),
                    reading("Metanit: агрегатные функции", METANIT_PG + "4.5.php", 7,
                            "Различие COUNT(*) и COUNT(столбец) при NULL.",
                            "Раздел про COUNT."));
            case "di" -> List.of(
                    habr("Хабр: «Введение в Spring, или что делать, если по всему проекту @Autowired и @Component»",
                            "https://habr.com/ru/post/455794/", 15,
                            "Что такое IoC и DI на простом примере, кто создаёт объекты и как передаются зависимости.",
                            "До настройки XML; Maven-подключение пролистать."),
                    habr("Хабр: «Что такое Spring Framework? От внедрения зависимостей до Web MVC»",
                            "https://habr.com/ru/articles/490586/", 10,
                            "ApplicationContext, @Component, @Autowired и внедрение через конструктор.",
                            "Только части про контекст и внедрение зависимостей; Web MVC — на следующем уроке."));
            case "mvc" -> List.of(
                    habr("JavaRush: «Обзор REST. Часть 3: RESTful сервис на Spring Boot»",
                            "https://javarush.com/groups/posts/2488-obzor-rest-chastjh-3-sozdanie-restful-servisa-na-spring-boot", 20,
                            "@RestController, @GetMapping/@PostMapping, @PathVariable и @RequestBody на живом примере.",
                            "Создание контроллера и методов; генерацию проекта пролистать."),
                    search("YouTube: REST-контроллер на Spring Boot", "spring boot rest контроллер RequestBody для начинающих", 15));
            case "dto" -> List.of(
                    habr("Хабр: «Валидация и обработка исключений с помощью Spring»", "https://habr.com/ru/articles/523888/", 15,
                            "@Valid на @RequestBody, аннотации @NotNull, @Positive и ответ 400 при ошибке.",
                            "Валидация DTO; собственные валидаторы пропустить."),
                    habr("JavaRush: «REST API и валидация данных»",
                            "https://javarush.com/groups/posts/3918-rest-api-i-validacija-dannihkh", 10,
                            "Что проверяет DTO, а что — бизнес-логика в сервисе.",
                            "Примеры с контроллером."));
            case "jpa" -> List.of(
                    habr("Хабр: «Middle-starter-pack по Spring Data»", "https://habr.com/ru/articles/824936/", 15,
                            "@Entity, @Id, @GeneratedValue, репозиторий на CrudRepository и как Spring создаёт его реализацию.",
                            "Сущность, репозиторий и сервис; продвинутые запросы пропустить."),
                    habr("Хабр: «Spring Data JPA»", "https://habr.com/ru/articles/435114/", 10,
                            "Методы по имени (findBy…) и что уже есть в CrudRepository.",
                            "Первые разделы; @Query и @Modifying — бегло."));
            case "transactions" -> List.of(
                    reading("Postgres Pro: транзакции (по-русски)", "https://postgrespro.ru/docs/postgresql/16/tutorial-transactions", 10,
                            "Перевод денег как единое действие, BEGIN, COMMIT и ROLLBACK.",
                            "От начала до точек сохранения (SAVEPOINT)."),
                    habr("Хабр: «Управление транзакциями в Spring: подробно о @Transactional»",
                            "https://habr.com/ru/companies/spring_aio/articles/911160/", 15,
                            "Как @Transactional оборачивает бин в прокси и почему вызов через this не открывает транзакцию.",
                            "Основы и раздел про прокси; propagation — бегло."));
            case "streams" -> List.of(
                    metanit("Metanit: введение в Stream API", "10.1.php", 8,
                            "Источник, промежуточные и терминальные операции; ленивость.",
                            "Вся страница."),
                    metanit("Metanit: фильтрация и отображение", "10.3.php", 10,
                            "filter, map и forEach в одном конвейере.",
                            "Примеры filter и map; flatMap пока пропустить."),
                    search("YouTube: Stream API по-русски", "java stream api для начинающих filter map", 15));
            case "http-auth" -> List.of(
                    habr("Хабр: «Разбираемся с концепцией аутентификации в HTTP»", "https://habr.com/ru/articles/682170/", 12,
                            "Схема Basic, заголовок Authorization, 401 и WWW-Authenticate.",
                            "Разделы про Basic; остальные схемы — бегло."),
                    habr("Хабр: «Spring Security для начинающих: конспект от аутентификации до JWT»",
                            "https://habr.com/ru/articles/946912/", 13,
                            "Аутентификация против авторизации, 401 против 403, цепочка фильтров.",
                            "До JWT."));
            case "tests" -> List.of(
                    habr("Хабр: «Туториал по JUnit 5 — Введение»", "https://habr.com/ru/articles/590607/", 10,
                            "@Test, assertEquals, assertThrows и структура тестового класса.",
                            "Вся статья."),
                    habr("Хабр: «Обзор модульного и интеграционного тестирования Spring Boot»",
                            "https://habr.com/ru/articles/561520/", 15,
                            "Чем юнит-тест отличается от интеграционного и что ловит только тест с базой.",
                            "Введение и раздел про модульные тесты; срезы контекста — бегло."));
            case "generics" -> List.of(
                    metanit("Metanit: обобщения (Generics)", "3.11.php", 8,
                            "Обобщённый класс и метод, зачем они нужны.",
                            "Вся страница."),
                    metanit("Metanit: wildcards в обобщениях", "3.32.php", 12,
                            "Инвариантность, ? extends и ? super, правило «читаю — extends, пишу — super».",
                            "Вся страница."),
                    search("YouTube: wildcards в Java", "java generics wildcards extends super на русском", 10));
            case "optional" -> List.of(
                    metanit("Metanit: тип Optional", "10.12.php", 15,
                            "ofNullable, map, orElse, orElseGet и isPresent.",
                            "Вся страница."),
                    search("YouTube: Optional в Java", "java Optional для начинающих orElse orElseGet", 10));
            case "sql-aggregates" -> List.of(
                    reading("Metanit: агрегатные функции", METANIT_PG + "4.5.php", 10,
                            "COUNT, SUM, AVG, MIN, MAX и как они обходят NULL.",
                            "Вся страница."),
                    reading("Metanit: группировка", METANIT_PG + "4.6.php", 15,
                            "GROUP BY и HAVING; порядок WHERE → GROUP BY → HAVING.",
                            "Вся страница."));
            case "indexes" -> List.of(
                    habr("Хабр: «Погружение в индексы PostgreSQL»", "https://habr.com/ru/companies/otus/articles/747882/", 15,
                            "Зачем нужен индекс, B-tree и цена индекса при записи.",
                            "Введение и B-tree; редкие типы индексов пропустить."),
                    reading("Postgres Pro: использование EXPLAIN (по-русски)",
                            "https://postgrespro.ru/docs/postgresql/16/using-explain", 10,
                            "Seq Scan, Index Scan и оценка числа строк.",
                            "Основы EXPLAIN, первые примеры. EXPLAIN ANALYZE оставь на потом."));
            case "spring-errors" -> List.of(
                    habr("Хабр: «Обработка исключений в контроллерах Spring»", "https://habr.com/ru/articles/528116/", 20,
                            "@ExceptionHandler, @ControllerAdvice и ResponseEntity с нужным кодом.",
                            "Вся статья; HandlerExceptionResolver — бегло."));
            case "collectors" -> List.of(
                    metanit("Metanit: метод collect", "10.6.php", 10,
                            "toList, toSet, toMap и функцию слияния при одинаковых ключах.",
                            "Вся страница."),
                    metanit("Metanit: группировка", "10.7.php", 12,
                            "groupingBy, counting и summing.",
                            "Вся страница."));
            case "mockmvc" -> List.of(
                    habr("Хабр: «Тестирование Spring Boot через MockMVC»", "https://habr.com/ru/companies/otus/articles/746414/", 20,
                            "@WebMvcTest, MockMvc.perform, status() и jsonPath(), заглушка сервиса.",
                            "Первый полный пример; безопасность пропустить."));
            default -> List.of();
        };
    }

    private static Reading metanit(String title, String page, int minutes, String focus, String boundary) {
        return new Reading(title, METANIT + page, minutes, focus, boundary);
    }

    private static Reading habr(String title, String url, int minutes, String focus, String boundary) {
        return new Reading(title, url, minutes, focus, boundary);
    }

    private static Reading reading(String title, String url, int minutes, String focus, String boundary) {
        return new Reading(title, url, minutes, focus, boundary);
    }

    private static Reading video(String title, String id, int minutes, String focus, String boundary) {
        return new Reading(title, "https://www.youtube.com/watch?v=" + id, minutes, focus, boundary);
    }

    /** A YouTube search instead of one fixed video: always opens and shows fresh Russian videos. */
    private static Reading search(String title, String query, int minutes) {
        return new Reading(title, "https://www.youtube.com/results?search_query="
                + URLEncoder.encode(query, StandardCharsets.UTF_8), minutes,
                "Выбери одно видео на 10–20 минут, где тему показывают на коде.",
                "По желанию, вместо или после статьи. Дальше по плейлисту не уходи.");
    }
}
