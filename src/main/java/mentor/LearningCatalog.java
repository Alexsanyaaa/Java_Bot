package mentor;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import mentor.MentorState.Project;
import mentor.MentorState.Task;

final class LearningCatalog {
    private LearningCatalog() {}

    private static final int THEORY_MINUTES = 45;
    static final int ALGORITHM_MINUTES = 25;
    static final int INTERVIEW_MINUTES = 30;
    static final int INTERVIEW_TRACK_MINUTES = THEORY_MINUTES + ALGORITHM_MINUTES + INTERVIEW_MINUTES;
    static final int PRACTICE_MINUTES = 20;
    static final String METANIT_JAVA = "https://metanit.com/java/tutorial/";
    static final String YOUTUBE_PLAYLIST_1 = "https://www.youtube.com/playlist?list=PL5BhKu-LkR_3zYHvQZ-AjkmcYciv65QVB";
    static final String YOUTUBE_PLAYLIST_2 = "https://www.youtube.com/playlist?list=PL5BhKu-LkR_0mDGftRWeaakqGuYE1ToGG";
    static final String T04B = "t04b";
    static final String T03_CONTEXT = "T03 — завершённый Spring Boot проект «Крестики-нолики», основа для T04 и T05. "
            + "Используй его реализацию как отправную точку; запуск T03 нужен для сверки перед переносом в T04B.";
    static final String T04B_DESCRIPTION = "Продолжение серверных крестиков-ноликов T03. PostgreSQL, JPA и CrudRepository "
            + "вместо GameStorage. Пользователи с UUID, регистрация, Basic Auth, AuthFilter и SecurityFilterChain. "
            + "Состояния партии, значки, игра с человеком или компьютером, список доступных игр, вступление, ход, "
            + "чтение игры и публичных данных пользователя. Решение в src ветки develop.";

    static final String T03_TRACE = "По исходникам T03 (снимок develop a079b99): Swagger UI /swagger-ui/index.html. "
            + "Ход — POST /game/{gameId}, gameId — UUID. В Swagger есть пример «Первый ход». "
            + "Цепочка: GameController.play → GameServiceImpl.play → GameRepositoryImpl.update → GameStorage.update "
            + "→ games.compute(id, ...). Поле games имеет тип ConcurrentHashMap<UUID, StoredGame>, поэтому игра хранится в памяти.";
    static final String T04B_REQUIREMENTS = """
            Условие T04B, переданное учеником:
            1. PostgreSQL через application.properties, убрать класс-хранилище, добавить аннотации сущностей, репозитории на CrudRepository.
            2. Пользователь с UUID, логином и паролем на всех слоях. SignUpRequest, сервис и публичные маршруты регистрации и авторизации.
               Авторизация принимает Base64(login:password) в заголовке и возвращает UUID. AuthFilter наследует GenericFilterBean,
               пропускает запрос при успешной проверке и возвращает 401 иначе. SecurityFilterChain требует авторизацию для остальных маршрутов.
            3. Игра с человеком или компьютером. Состояния: ожидание, ход игрока с UUID, ничья, победа игрока с UUID.
               Значки игроков и проверка конца партии. Маршруты: создание игры, список доступных игр, присоединение, ход,
               получение игры и получение информации о пользователе по UUID.
            PDF /pdf project — пособие по T04B. Ежедневные шаги составлены для этого бота и могут дробить официальные пункты.
            """;

    /**
     * exercise — what the student must send after reading; criterion — how the review grades it.
     * Both live together, so the criterion always matches the visible task.
     */
    private record Topic(String id, String title, String exercise, String criterion, String question, String answerKey) {}

    private static final List<Topic> ORIGINAL = List.of(
            new Topic("collections", "Равенство и HashMap",
                    "Напиши класс User(id, name), где equals и hashCode считаются только по id. Положи в HashMap<User, String> "
                            + "два разных объекта User с одинаковым id.\nПришли: код и сколько записей окажется в мапе и почему.",
                    "equals и hashCode согласованы и используют id. В мапе одна запись: HashMap ищет корзину по hashCode, "
                            + "затем сравнивает equals. Без переопределения hashCode было бы две записи.",
                    "Почему одинаковый hashCode не означает, что два объекта равны?",
                    "Равные объекты обязаны иметь одинаковый hashCode, у разных возможна коллизия."),
            new Topic("mvc", "Spring MVC",
                    "Есть запрос POST /games с телом {\"size\": 3}. Напиши метод контроллера, который получает это тело "
                            + "в объект CreateGameRequest.\nПришли: метод с аннотациями и одну фразу — кто превращает JSON в объект.",
                    "@PostMapping(\"/games\") и параметр @RequestBody CreateGameRequest. JSON в объект превращает "
                            + "HttpMessageConverter на базе Jackson до вызова метода.",
                    "Какие два случая могут остановить запрос до вызова твоего контроллера?",
                    "Различает маршрут, преобразование параметров, десериализацию JSON и вызов метода."),
            new Topic("di", "IoC и внедрение зависимостей",
                    "Есть цепочка GameController → GameService → GameRepository. Напиши GameService с внедрением "
                            + "репозитория через конструктор.\nПришли: 5–10 строк кода и 1–2 фразы — кто создаёт эти объекты в Spring.",
                    "Репозиторий передаётся через конструктор (лучше в final-поле), класс помечен @Service или объявлен бином. "
                            + "Объекты создаёт и связывает IoC-контейнер Spring, а не new в коде.",
                    "Зачем внедрять репозиторий через конструктор и как это помогает тестированию?",
                    "Контейнер создаёт бины и подставляет зависимости. В тесте можно явно передать замену."),
            new Topic("interfaces", "Интерфейсы и абстрактные классы",
                    "Приведи один пример, где нужен интерфейс, и один, где нужен абстрактный класс.\n"
                            + "Пришли: по 2–3 строки кода на каждый и одну фразу — почему выбрал именно так.",
                    "Интерфейс — контракт без состояния, который могут реализовать несвязанные классы, и их может быть несколько. "
                            + "Абстрактный класс — общие поля, конструктор или общая реализация; наследование только одно. Примеры этому соответствуют.",
                    "Два несвязанных интерфейса определяют одинаковый default-метод. Что должен сделать класс?",
                    "Класс обязан переопределить метод и может вызвать нужную реализацию через Interface.super.method()."),
            new Topic("jpa", "JPA и модели",
                    "На примере крестиков-ноликов: чем отличаются GameEntity (JPA), Game (доменная модель) и GameDto?\n"
                            + "Пришли: по фразе о роли каждого и что сломается, если отдавать Entity прямо в API.",
                    "Entity — отображение на таблицу (@Entity, @Id), доменная модель — правила игры без зависимостей от БД, "
                            + "DTO — формат API. Отдача Entity наружу связывает API со схемой БД и может отдать лишние поля.",
                    "Кто реализует интерфейс CrudRepository и за что отвечает адаптер репозитория?",
                    "Реализацию создаёт Spring Data при запуске. Адаптер переводит доменную модель в сущности и обратно."),
            new Topic("atomicity", "Атомарность и видимость",
                    "Два потока одновременно делают count++ над общим полем int count = 0.\n"
                            + "Пришли: по шагам (чтение / +1 / запись), как после двух инкрементов получается 1, и один способ это починить.",
                    "Оба потока читают 0 до записи и оба пишут 1: count++ — это три операции, а не одна. "
                            + "Починка — synchronized, Lock или AtomicInteger.incrementAndGet(); volatile не помогает.",
                    "Почему volatile не делает count++ атомарным? Назови один рабочий способ защиты.",
                    "Два потока могут прочитать старое значение. Подойдёт общий монитор или AtomicInteger."),
            new Topic("sql", "LEFT JOIN и COUNT",
                    "Таблицы users(id, name) и orders(id, user_id). Напиши запрос: имя каждого пользователя и число его заказов, "
                            + "включая тех, у кого заказов нет.\nПришли: SQL.",
                    "LEFT JOIN orders ON orders.user_id = users.id, GROUP BY пользователю и COUNT(orders.id). "
                            + "COUNT(*) не подходит: у пользователя без заказов он даст 1.",
                    "Что вернут COUNT(*) и COUNT(o.id) для пользователя без заказов после LEFT JOIN и GROUP BY?",
                    "LEFT JOIN сохраняет одну строку. COUNT(*) даёт 1, COUNT(o.id) даёт 0."),
            new Topic("transactions", "Транзакции",
                    "Перевод 100 ₽ со счёта A на счёт B — это два UPDATE. Приложение упало сразу после первого.\n"
                            + "Пришли: что будет с деньгами без транзакции и что будет с @Transactional.",
                    "Без транзакции списание сохранится, а зачисление нет — деньги пропадут. С транзакцией изменения "
                            + "фиксируются вместе или откатываются вместе (commit/rollback).",
                    "Почему два отдельных вызова чтения и записи могут потерять конкурентное изменение?",
                    "Объясняет окно гонки и называет защиту, например проверку версии или блокировку."),
            new Topic("streams", "Stream API",
                    "Из List.of(\"java\", \"\", \"spring\", \"sql\") получи через Stream API список непустых строк "
                            + "в верхнем регистре.\nПришли: код и результат.",
                    "Есть filter по непустым строкам, map(String::toUpperCase) и toList() или collect. "
                            + "Результат [JAVA, SPRING, SQL].",
                    "Когда начинают выполняться промежуточные операции Stream? Можно ли запустить тот же Stream второй раз?",
                    "Называет ленивость промежуточных операций, терминальную операцию и одноразовое потребление потока."),
            new Topic("exceptions", "Исключения",
                    "Что напечатает вызов f() и что он вернёт?\n```java\nstatic int f() {\n    try {\n        System.out.println(\"A\");\n"
                            + "        throw new IllegalStateException();\n    } catch (IllegalStateException e) {\n        System.out.println(\"B\");\n"
                            + "        return 1;\n    } finally {\n        System.out.println(\"C\");\n    }\n}\n```\n"
                            + "Пришли: вывод, возвращаемое значение и одну фразу — почему C печатается, хотя в catch уже был return.",
                    "Вывод A, B, C; метод вернёт 1. finally выполняется перед фактическим выходом из метода, даже после return в catch.",
                    "Чем checked-исключения отличаются от unchecked и как закрывается ресурс при ошибке?",
                    "Checked компилятор требует поймать или объявить в throws, unchecked — наследники RuntimeException. "
                            + "Ресурс закрывает try-with-resources через AutoCloseable.close(), в том числе при ошибке."),
            new Topic("dto", "DTO и валидация",
                    "Пришёл заказ {\"productId\": \"abc\", \"quantity\": -5}, а на складе 3 штуки.\n"
                            + "Пришли: список ошибок, для каждой — где её ловить (DTO и @Valid или сервис) и какой HTTP-код вернуть.",
                    "Неверный формат productId и отрицательное quantity ловит валидация DTO (@Valid) — 400. "
                            + "Нехватка остатка — бизнес-правило в сервисе — 409 или 422.",
                    "Почему формат UUID и проверка доступного остатка товара живут в разных слоях?",
                    "Различает транспортную проверку входа и предметное правило."),
            new Topic("http-auth", "Аутентификация HTTP",
                    "Пользователь залогинен и открывает /orders/42, но заказ чужой. Какой код вернуть? А если запрос вообще без логина?\n"
                            + "Пришли: два кода и 1–2 фразы о разнице.",
                    "Без аутентификации — 401. Аутентифицирован, но нет прав на чужой заказ — 403 (или 404, чтобы скрыть существование). "
                            + "Различает аутентификацию и авторизацию.",
                    "Что отличает HTTP 401 от 403? Почему Base64 не шифрует пароль?",
                    "Различает отсутствующую или неверную аутентификацию и недостаточные права. Base64 — обратимое кодирование."),
            new Topic("tests", "Уровни тестов",
                    "Метод discount(sum) даёт скидку 10% начиная с 1000 ₽. Напиши на него JUnit-тест.\n"
                            + "Пришли: тест и одну фразу — какую ошибку найдёт только интеграционный тест с базой.",
                    "Юнит-тест проверяет граничные значения (например 999 и 1000) через assertEquals без БД и Spring. "
                            + "Интеграционный ловит ошибки маппинга, схемы, SQL или транзакций.",
                    "Какие ошибки найдёт интеграционный тест с БД, которые пропустит заглушка?",
                    "Приводит пример ошибки схемы, отображения или поведения транзакции."),
            new Topic("generics", "Generics и wildcards",
                    "Напиши copyNumbers, который копирует числа из List<Integer> или List<Double> в List<Number>.\n"
                            + "Пришли: сигнатуру, тело и пояснение, в какой список можно добавлять элементы.",
                    "Источник читает через List<? extends Number>, приёмник принимает Number через List<? super Number>.",
                    "Почему List<Integer> нельзя присвоить переменной List<Number>?",
                    "Обобщённые типы инвариантны. Иначе через ссылку List<Number> в список Integer можно было бы добавить Double."),
            new Topic("optional", "Optional и отсутствие результата",
                    "Репозиторий возвращает Optional<User>. Получи Optional<String> с email из найденного пользователя.\n"
                            + "Пришли: код для пустого результата и для пользователя с email.",
                    "Использует map без принудительного get, отсутствие значения сохраняется.",
                    "Чем orElse отличается от orElseGet, если вычисление значения по умолчанию дорогое?",
                    "Аргумент orElse вычисляется при вызове метода, Supplier в orElseGet выполняется только при пустом Optional."),
            new Topic("executors", "ExecutorService и Future",
                    "Напиши пример с пулом из двух потоков и двумя Callable<Integer>. Собери сумму результатов.\n"
                            + "Пришли: код с завершением пула и объяснение, где поток ждёт.",
                    "Есть submit для обеих задач, Future.get ожидает результаты, пул закрывается даже при ошибке.",
                    "В каком потоке выполняется Callable и где проявится исключение из неё?",
                    "Задачу выполняет executor, Future.get в ожидающем потоке бросает ExecutionException с исходной причиной."),
            new Topic("sql-aggregates", "SQL: GROUP BY и HAVING",
                    "Найди покупателей, оформивших минимум два оплаченных заказа. Таблица orders(user_id, status).\n"
                            + "Пришли: запрос и пояснение, какие строки отбрасывает WHERE и какие группы HAVING.",
                    "WHERE оставляет оплаченные строки, группировка идёт по user_id, HAVING COUNT(*) >= 2 выбирает группы.",
                    "Почему условие COUNT(*) >= 2 обычно пишут в HAVING, а не WHERE?",
                    "WHERE фильтрует строки перед агрегацией, HAVING фильтрует группы с вычисленными агрегатами."),
            new Topic("indexes", "PostgreSQL: индексы и EXPLAIN",
                    "Для часто выполняемого поиска заказов по user_id предложи индекс.\n"
                            + "Пришли: SQL создания и команду для просмотра плана запроса, объясни цену индекса при записи.",
                    "Индекс по orders(user_id) подходит для него, EXPLAIN показывает выбранный план, индекс занимает место и поддерживается при записи.",
                    "Почему PostgreSQL может выбрать Seq Scan даже при наличии подходящего индекса?",
                    "Если таблица мала или запрос читает большую долю строк, последовательное чтение может стоить дешевле."),
            new Topic("spring-errors", "Spring MVC: обработка ошибок API",
                    "Опиши, как превратить OrderNotFoundException в HTTP 404 с полями code и message.\n"
                            + "Пришли: обработчик и пример JSON.",
                    "Использует @ExceptionHandler в @RestControllerAdvice или эквивалент, явно задаёт HTTP 404 и тело.",
                    "Зачем выносить обработку исключений из каждого контроллера в @RestControllerAdvice?",
                    "Общее сопоставление исключений HTTP-ответам даёт единый формат и убирает дублирование."),
            new Topic("collectors", "Stream API: Collectors",
                    "Из списка заказов собери Map<String, Long> с числом заказов по статусам.\n"
                            + "Пришли: код и результат для двух PAID и одного NEW.",
                    "Использует groupingBy по статусу и counting либо эквивалентный Collector, сохраняет количество для каждого статуса.",
                    "Что произойдёт у Collectors.toMap, если ключ встретится дважды и функция слияния не задана?",
                    "Будет IllegalStateException. Можно явно задать функцию слияния или выбрать groupingBy."),
            new Topic("mockmvc", "Spring MVC: тесты с MockMvc",
                    "Набросай MockMvc-тест GET /orders/42, который проверяет HTTP 200 и поле id в JSON.\n"
                            + "Пришли: тест и способ задать данные для сервиса.",
                    "Выполняет запрос через MockMvc, проверяет статус и JSON, данные контролируемые, например через заглушку сервиса.",
                    "Что проверяет MockMvc, чего не проверит прямой вызов метода контроллера?",
                    "Маршрутизацию, обработку HTTP-входа, сериализацию и другие настроенные компоненты MVC без запуска реального HTTP-сервера."),
            // Concurrency ladder (2026-12-03): small steps in the order of Metanit's chapter, each needs the previous one.
            new Topic("threads", "Потоки: класс Thread, создание и управление",
                    "Создай два потока: один через наследника Thread, другой через Runnable-лямбду. Каждый 3 раза печатает своё "
                            + "имя с паузой sleep(100). main дожидается обоих через join и печатает «готово».\n"
                            + "Пришли: код, вывод и одну фразу — что изменится, если вызвать run() вместо start().",
                    "Два потока созданы двумя способами, запуск через start(), main ждёт их через join, «готово» печатается последним. "
                            + "run() выполнил бы код в текущем потоке main последовательно, нового потока не было бы.",
                    "Чем вызов start() отличается от run() у потока?",
                    "start() создаёт новый поток и вызывает run() в нём; прямой run() — обычный вызов метода в текущем потоке."),
            new Topic("thread-stop", "Прерывание потока и виртуальные потоки",
                    "Поток в цикле печатает «работаю» каждые 200 мс. Через секунду main останавливает его через interrupt(), "
                            + "а поток выходит с сообщением «остановлен».\nПришли: код, вывод и где именно поток узнаёт о прерывании.",
                    "Используется interrupt(). Поток проверяет isInterrupted() и/или ловит InterruptedException из sleep и выходит "
                            + "из цикла, исключение не глотается молча. Понимает, что sleep бросает исключение и сбрасывает флаг.",
                    "Что делает interrupt() и что должен сделать код, поймавший InterruptedException?",
                    "interrupt() ставит флаг; sleep, wait и join бросают InterruptedException и сбрасывают флаг. Код завершает работу "
                            + "или восстанавливает флаг через Thread.currentThread().interrupt(), а не глотает исключение."),
            new Topic("synchronized", "Гонка потоков и synchronized",
                    "Класс Counter с методом increment(). Два потока по 10 000 раз вызывают increment(). Сначала без синхронизации, "
                            + "потом с synchronized.\nПришли: код, итог в обоих случаях и почему без synchronized выходит меньше 20 000.",
                    "Без синхронизации итог обычно меньше 20 000 из-за гонки: count++ — чтение, +1 и запись. С synchronized всегда "
                            + "20 000, main дождался потоков через join. Назван монитор (this).",
                    "На каком объекте блокируется synchronized-метод экземпляра, а на каком — static synchronized метод?",
                    "Метод экземпляра — на мониторе this, static synchronized — на объекте класса (Counter.class)."),
            new Topic("wait-notify", "Взаимодействие потоков: wait и notify",
                    "Сделай «почтовый ящик» на одно сообщение: put(String) ждёт, пока ящик пуст, take() ждёт, пока в нём что-то есть. "
                            + "Используй synchronized, wait и notifyAll. Один поток кладёт 5 сообщений, другой забирает.\nПришли: код и вывод.",
                    "wait вызывается внутри synchronized и в цикле while по условию, после изменения состояния — notifyAll или notify. "
                            + "Все 5 сообщений получены по порядку, без IllegalMonitorStateException.",
                    "Почему wait() вызывают в цикле while, а не в if?",
                    "Бывают ложные пробуждения, и условие может смениться, пока поток снова захватывает монитор: после пробуждения его надо проверить заново."),
            new Topic("locks", "Семафоры и блокировки: Semaphore, ReentrantLock, deadlock",
                    "Парковка на 2 места: 5 потоков-машин, Semaphore(2) пускает не больше двух одновременно, каждая стоит 300 мс.\n"
                            + "Пришли: код, вывод (кто заехал и уехал) и одну фразу — что будет, если забыть release().",
                    "acquire перед парковкой, release в finally; одновременно не больше двух машин. Без release места не освободятся, "
                            + "и остальные потоки зависнут.",
                    "Что такое deadlock и как его избежать, когда нужны две блокировки?",
                    "Два потока держат по блокировке и ждут чужую. Избежать — единый порядок захвата, tryLock с таймаутом или одна общая блокировка."),
            new Topic("completable", "Асинхронность: CompletableFuture",
                    "Через CompletableFuture.supplyAsync параллельно «загрузи» цену (sleep 300 мс, 100) и скидку (sleep 300 мс, 15), "
                            + "объедини через thenCombine и выведи цену со скидкой.\n"
                            + "Пришли: код, результат и примерное время работы — почему не 600 мс.",
                    "Две задачи supplyAsync, thenCombine (или allOf) объединяет результаты, join или get в конце. Время около 300 мс: "
                            + "задачи шли параллельно.",
                    "Чем thenApply отличается от thenCompose?",
                    "thenApply превращает результат в значение; thenCompose принимает функцию, возвращающую CompletableFuture, и "
                            + "разворачивает её без вложенного CompletableFuture<CompletableFuture<T>>.")
    );

    private static final List<Topic> TOPICS = catalog();

    private static List<Topic> catalog() {
        var all = new java.util.ArrayList<>(ORIGINAL);
        Curriculum.UNITS.forEach((id, u) -> all.add(new Topic(id, u.title(),
                "Объясни своими словами «" + u.focus() + "». Приведи свой пример и укажи, где подход не сработает.",
                "Правильно объяснена тема «" + u.focus() + "», есть пример и ограничение. Достаточно устного ответа.",
                u.question(), u.answer())));
        return List.copyOf(all);
    }

    /**
     * What has to be studied before a topic (2026-12-03: thread pools came before the student had met Thread). A topic
     * is offered only after its prerequisites were mastered or are on an earlier day of the plan.
     */
    private static final java.util.Map<String, List<String>> REQUIRES = java.util.Map.ofEntries(
            java.util.Map.entry("thread-stop", List.of("threads")),
            java.util.Map.entry("synchronized", List.of("threads")),
            java.util.Map.entry("atomicity", List.of("synchronized")),
            java.util.Map.entry("wait-notify", List.of("synchronized")),
            java.util.Map.entry("locks", List.of("wait-notify")),
            java.util.Map.entry("executors", List.of("thread-stop", "synchronized")),
            java.util.Map.entry("completable", List.of("executors")),
            java.util.Map.entry("mvc", List.of("di")),
            java.util.Map.entry("dto", List.of("mvc")),
            java.util.Map.entry("spring-errors", List.of("mvc")),
            java.util.Map.entry("mockmvc", List.of("mvc", "tests")),
            java.util.Map.entry("jpa", List.of("di")),
            java.util.Map.entry("sql-aggregates", List.of("sql")),
            java.util.Map.entry("indexes", List.of("sql")),
            java.util.Map.entry("collectors", List.of("streams")));

    static List<String> requires(String topic) {
        var unit = Curriculum.UNITS.get(topic);
        if (unit != null) return unit.base().isEmpty() ? List.of() : List.of(unit.base());
        return REQUIRES.getOrDefault(topic, List.of());
    }

    /** Ready when every prerequisite is in {@code covered} (mastered or on an earlier day). */
    static boolean ready(String topic, java.util.Collection<String> covered) {
        return covered.containsAll(requires(topic));
    }

    /** Criteria for lesson cards created before the exercises were rewritten. */
    private static final java.util.Map<String, String> LEGACY_THEORY_CRITERIA = java.util.Map.ofEntries(
            java.util.Map.entry("collections", "Ключи с одинаковым ID равны и имеют одинаковый hashCode. Пример показывает одну запись в HashMap."),
            java.util.Map.entry("interfaces", "Два примера: интерфейс как общий контракт и абстрактный класс для общего состояния или поведения."),
            java.util.Map.entry("mvc", "На примере POST показывает привязку JSON из тела запроса к аргументу метода контроллера."),
            java.util.Map.entry("di", "Верно связывает контроллер, сервис и репозиторий, указывает, что зависимости создаёт и передаёт контейнер."),
            java.util.Map.entry("jpa", "На примере игры различает хранение в JPA, правила доменной модели и данные, передаваемые через DTO."),
            java.util.Map.entry("atomicity", "Показывает порядок чтения и записи двух потоков, при котором один инкремент теряется."),
            java.util.Map.entry("sql", "Запрос сохраняет пользователей без заказов и считает заказы по непустому полю правой таблицы."),
            java.util.Map.entry("transactions", "Часть одной транзакции включает оба изменения счёта. При откате ни одно из них не сохраняется."),
            java.util.Map.entry("streams", "Пример использует filter и map перед collect или toList."),
            java.util.Map.entry("exceptions", "Называет порядок: код try до исключения, затем подходящий catch, затем finally. "
                    + "Достаточно короткого ответа по сути, в том числе «в таком порядке», если порядок перечислен в вопросе."),
            java.util.Map.entry("dto", "На примере заказа различает проверку формата входных данных и проверку бизнес-правила."),
            java.util.Map.entry("http-auth", "Различает проверку личности и проверку права читать чужой заказ."),
            java.util.Map.entry("tests", "Один тест проверяет правило скидки изолированно, другой проверяет сохранение заказа через базу."));

    private record Problem(int id, String title, String slug, String criterion) {}
    private static final String TOP_K_CRITERION = "Возвращает k различных наиболее частых значений в любом порядке. "
            + "Min-heap по частоте, из которого удаляют минимум при размере больше k, решает задачу. "
            + "Убывающий порядок при извлечении из готовой кучи не требуется. Проверь оценку времени и памяти.";

    private static final List<Problem> PROBLEMS = List.of(
            new Problem(1, "Two Sum", "two-sum",
                    "Нужно вернуть индексы двух разных элементов с заданной суммой. Учитывает одинаковые значения на разных позициях."),
            new Problem(20, "Valid Parentheses", "valid-parentheses",
                    "Учитывает тип и порядок вложенности скобок, лишнюю закрывающую скобку и незакрытые пары."),
            new Problem(121, "Best Time to Buy and Sell Stock", "best-time-to-buy-and-sell-stock",
                    "Одна покупка до одной продажи. На невозрастающих ценах возвращает 0."),
            new Problem(49, "Group Anagrams", "group-anagrams",
                    "Группирует все строки по совпадающим частотам букв. Учитывает пустые строки и дубликаты."),
            new Problem(704, "Binary Search", "binary-search",
                    "Возвращает индекс цели или -1 в отсортированном массиве. Границы корректны, время O(log n)."),
            new Problem(347, "Top K Frequent Elements", "top-k-frequent-elements",
                    TOP_K_CRITERION),
            new Problem(217, "Contains Duplicate", "contains-duplicate",
                    "Определяет, повторяется ли хотя бы одно значение. Проверяет случай без дубликатов и сложность."),
            new Problem(11, "Container With Most Water", "container-with-most-water",
                    "Возвращает максимальную площадь и объясняет, почему можно сдвинуть меньшую сторону."),
            new Problem(33, "Search in Rotated Sorted Array", "search-in-rotated-sorted-array",
                    "Ищет за O(log n), корректно определяет отсортированную половину и возвращает -1 при отсутствии цели."),
            new Problem(53, "Maximum Subarray", "maximum-subarray",
                    "Ищет максимум по непустым непрерывным подмассивам, в том числе когда все числа отрицательные."),
            new Problem(56, "Merge Intervals", "merge-intervals",
                    "Объединяет пересекающиеся и соприкасающиеся интервалы, учитывает произвольный входной порядок."),
            new Problem(98, "Validate Binary Search Tree", "validate-binary-search-tree",
                    "Соблюдает ограничения всех предков и строгий порядок, включая случай повторяющегося значения."),
            new Problem(102, "Binary Tree Level Order Traversal", "binary-tree-level-order-traversal",
                    "Возвращает отдельный список для каждого уровня слева направо и пустой список для пустого дерева."),
            new Problem(198, "House Robber", "house-robber",
                    "Находит максимальную сумму несмежных элементов и объясняет переход и базовые случаи."),
            new Problem(238, "Product of Array Except Self", "product-of-array-except-self",
                    "Возвращает произведения без деления за O(n) и учитывает случаи с одним и двумя нулями."),
            // Classic interview set (Blind 75 and neighbours), roughly from easier to harder.
            p(242, "Valid Anagram", "valid-anagram"), p(125, "Valid Palindrome", "valid-palindrome"),
            p(206, "Reverse Linked List", "reverse-linked-list"), p(21, "Merge Two Sorted Lists", "merge-two-sorted-lists"),
            p(141, "Linked List Cycle", "linked-list-cycle"), p(104, "Maximum Depth of Binary Tree", "maximum-depth-of-binary-tree"),
            p(100, "Same Tree", "same-tree"), p(226, "Invert Binary Tree", "invert-binary-tree"),
            p(70, "Climbing Stairs", "climbing-stairs"), p(268, "Missing Number", "missing-number"),
            p(191, "Number of 1 Bits", "number-of-1-bits"), p(338, "Counting Bits", "counting-bits"),
            p(190, "Reverse Bits", "reverse-bits"), p(155, "Min Stack", "min-stack"),
            p(167, "Two Sum II - Input Array Is Sorted", "two-sum-ii-input-array-is-sorted"),
            p(543, "Diameter of Binary Tree", "diameter-of-binary-tree"), p(110, "Balanced Binary Tree", "balanced-binary-tree"),
            p(572, "Subtree of Another Tree", "subtree-of-another-tree"), p(1046, "Last Stone Weight", "last-stone-weight"),
            p(235, "Lowest Common Ancestor of a Binary Search Tree", "lowest-common-ancestor-of-a-binary-search-tree"),
            p(128, "Longest Consecutive Sequence", "longest-consecutive-sequence"), p(15, "3Sum", "3sum"),
            p(3, "Longest Substring Without Repeating Characters", "longest-substring-without-repeating-characters"),
            p(424, "Longest Repeating Character Replacement", "longest-repeating-character-replacement"),
            p(150, "Evaluate Reverse Polish Notation", "evaluate-reverse-polish-notation"),
            p(739, "Daily Temperatures", "daily-temperatures"), p(74, "Search a 2D Matrix", "search-a-2d-matrix"),
            p(875, "Koko Eating Bananas", "koko-eating-bananas"),
            p(153, "Find Minimum in Rotated Sorted Array", "find-minimum-in-rotated-sorted-array"),
            p(143, "Reorder List", "reorder-list"), p(19, "Remove Nth Node From End of List", "remove-nth-node-from-end-of-list"),
            p(146, "LRU Cache", "lru-cache"), p(199, "Binary Tree Right Side View", "binary-tree-right-side-view"),
            p(230, "Kth Smallest Element in a BST", "kth-smallest-element-in-a-bst"),
            p(105, "Construct Binary Tree from Preorder and Inorder Traversal", "construct-binary-tree-from-preorder-and-inorder-traversal"),
            p(208, "Implement Trie (Prefix Tree)", "implement-trie-prefix-tree"),
            p(211, "Design Add and Search Words Data Structure", "design-add-and-search-words-data-structure"),
            p(215, "Kth Largest Element in an Array", "kth-largest-element-in-an-array"),
            p(973, "K Closest Points to Origin", "k-closest-points-to-origin"), p(78, "Subsets", "subsets"),
            p(39, "Combination Sum", "combination-sum"), p(46, "Permutations", "permutations"), p(79, "Word Search", "word-search"),
            p(200, "Number of Islands", "number-of-islands"), p(133, "Clone Graph", "clone-graph"),
            p(994, "Rotting Oranges", "rotting-oranges"), p(417, "Pacific Atlantic Water Flow", "pacific-atlantic-water-flow"),
            p(207, "Course Schedule", "course-schedule"), p(57, "Insert Interval", "insert-interval"),
            p(435, "Non-overlapping Intervals", "non-overlapping-intervals"), p(213, "House Robber II", "house-robber-ii"),
            p(5, "Longest Palindromic Substring", "longest-palindromic-substring"),
            p(647, "Palindromic Substrings", "palindromic-substrings"), p(91, "Decode Ways", "decode-ways"),
            p(322, "Coin Change", "coin-change"), p(152, "Maximum Product Subarray", "maximum-product-subarray"),
            p(139, "Word Break", "word-break"), p(300, "Longest Increasing Subsequence", "longest-increasing-subsequence"),
            p(62, "Unique Paths", "unique-paths"), p(1143, "Longest Common Subsequence", "longest-common-subsequence"),
            p(55, "Jump Game", "jump-game"), p(73, "Set Matrix Zeroes", "set-matrix-zeroes"),
            p(54, "Spiral Matrix", "spiral-matrix"), p(48, "Rotate Image", "rotate-image"),
            p(371, "Sum of Two Integers", "sum-of-two-integers"), p(377, "Combination Sum IV", "combination-sum-iv"),
            p(42, "Trapping Rain Water", "trapping-rain-water"), p(76, "Minimum Window Substring", "minimum-window-substring"),
            p(23, "Merge k Sorted Lists", "merge-k-sorted-lists"), p(124, "Binary Tree Maximum Path Sum", "binary-tree-maximum-path-sum"),
            p(297, "Serialize and Deserialize Binary Tree", "serialize-and-deserialize-binary-tree"),
            p(295, "Find Median from Data Stream", "find-median-from-data-stream"), p(212, "Word Search II", "word-search-ii")
    );

    private static Problem p(int id, String title, String slug) {
        return new Problem(id, title, slug, "Решение корректно на примерах и граничных случаях из условия "
                + "(пустой ввод, один элемент, повторы — что применимо); правильный рабочий код или верная идея.");
    }

    private static final java.util.regex.Pattern PROBLEM_LINK =
            java.util.regex.Pattern.compile("leetcode\\.com/problems/([a-z0-9-]+)");

    /** The catalog problem a text links to (the last link wins), or null. */
    static Integer linkedProblem(String text) {
        var matcher = PROBLEM_LINK.matcher(text);
        Integer found = null;
        while (matcher.find()) {
            String slug = matcher.group(1);
            found = PROBLEMS.stream().filter(problem -> problem.slug().equals(slug)).map(Problem::id).findFirst().orElse(found);
        }
        return found;
    }

    /** A catalog problem named in a message by title or LeetCode slug, or null. */
    static Integer namedProblem(String message) {
        String lower = message.toLowerCase(java.util.Locale.ROOT);
        return PROBLEMS.stream().filter(problem -> lower.contains(problem.title().toLowerCase(java.util.Locale.ROOT))
                        || lower.contains(problem.slug())).map(Problem::id).findFirst().orElse(null);
    }

    static String problemTitle(int id) {
        return PROBLEMS.stream().filter(problem -> problem.id() == id).map(Problem::title).findFirst().orElse("задача " + id);
    }

    /** The next unsolved catalog problems, for «дай задачу» in chat. */
    static List<String> unsolvedProblems(MentorState state, int limit) {
        return PROBLEMS.stream().filter(problem -> !state.solved.contains(problem.id())).limit(limit)
                .map(problem -> problem.id() + ". " + problem.title() + " — https://leetcode.com/problems/" + problem.slug() + "/")
                .toList();
    }

    private static final List<String> PROJECT_STEPS = List.of(
            "Запусти T03, в Swagger отправь POST /game/{gameId} с примером «Первый ход» и проследи вызовы до GameStorage.update и games.compute. Пришли цепочку и тип хранилища.",
            "Перенеси рабочую основу T03 в src T04B и запусти существующие тесты.",
            "Настрой PostgreSQL через application.properties и подтверди подключение приложения.",
            "Выбери представление доски в БД. Сохрани одну игру через CrudRepository и прочитай по UUID.",
            "Переключи игровой сценарий на PostgreSQL, убери GameStorage и проверь ход против компьютера.",
            "Перезапусти приложение и продолжи партию по тому же UUID. Проверь, что предыдущие ходы сохранились.",
            "Определи границу транзакции при ходе, чтобы чтение и запись защищали игру от потери обновлений.",
            "Сохрани пользователя с UUID и уникальным логином. Проверь, что в БД сохраняется хеш пароля.",
            "Добавь SignUpRequest, UserService и публичный endpoint регистрации. Проверь успех и повторный логин.",
            "Проверь Basic Auth: верные логин и пароль дают UUID пользователя.",
            "Подключи AuthFilter к SecurityFilterChain. Проверь публичные маршруты и 401 до вызова контроллера.",
            "Опиши состояния игры, UUID игроков и значки. Проверь переход от ожидания к первому ходу.",
            "Добавь создание игры в обоих режимах и получение доступных партий.",
            "Добавь присоединение и проверь, что второе место нельзя занять дважды.",
            "Проверь очерёдность и завершение игры, ход компьютера и отказ при ходе постороннего.",
            "Проверь чтение партии и получение публичных данных пользователя по UUID.",
            "Прогони сценарии T04B целиком, включая перезапуск, 401, игру вдвоём и игру с компьютером."
    );

    static List<Task> day(MentorState state, LocalDate date, String topic, Task algorithm) {
        return new java.util.ArrayList<>(List.of(theoryForTopic(topic), algorithm, interview(state, date, topic),
                dailyPractice(topic)));
    }

    /**
     * A day of two topics from different areas (2026-12-03: «в каждом дне минимум 2 темы… коллекции и многопоточка,
     * спринг и sql»): the main one in depth, the second one briefly. Practice goes from easy to hard, and the hard
     * task only on a topic already studied.
     */
    static List<Task> day(MentorState state, LocalDate date, String topic, String pair, Task algorithm) {
        if (pair == null || pair.isBlank() || pair.equals(topic)) return day(state, date, topic, algorithm);
        return new java.util.ArrayList<>(List.of(theoryForTopics(topic, pair), algorithm,
                interview(state, date, topic, pair), dailyPractice(topic, pair, studied(state, topic))));
    }

    /** Areas of study; a day pairs two different ones. Concurrency is the light second strand, one step a day. */
    static final String CORE = "Java", CONCURRENCY = "Многопоточность", SPRING = "Spring", SQL = "SQL";

    static String area(String topic) {
        var unit = Curriculum.UNITS.get(topic);
        if (unit != null) return switch (unit.tier()) {
            case "S" -> SQL;
            case "A" -> CORE;
            case "B" -> "Архитектура и Git";
            default -> "Инструменты";
        };
        return switch (topic) {
            case "threads", "thread-stop", "synchronized", "atomicity", "wait-notify", "locks", "executors",
                 "completable" -> CONCURRENCY;
            case "di", "mvc", "dto", "jpa", "transactions", "http-auth", "spring-errors", "mockmvc", "tests" -> SPRING;
            case "sql", "sql-aggregates", "indexes" -> SQL;
            default -> CORE;
        };
    }

    /** The area that goes best next to this one: Java with concurrency, Spring with SQL. */
    static String companion(String area) {
        return switch (area) {
            case CORE -> CONCURRENCY;
            case CONCURRENCY -> CORE;
            case SPRING -> SQL;
            default -> SPRING;
        };
    }

    /** The topics interviews ask most about: they get the long, in-depth theory block as the main topic of a day. */
    private static final Set<String> DEEP = Set.of("collections", "exceptions", "streams", "sql", "sql-aggregates",
            "indexes", "di", "mvc", "jpa", "transactions", "http-auth", "tests");

    static boolean deep(String topic) {
        return DEEP.contains(topic) || Curriculum.tier(topic).equals("S");
    }

    /** Studied enough for a hard task: demonstrated in a review or marked as known. */
    static boolean studied(MentorState state, String topic) {
        var skill = state.skills.get(topic);
        return state.knownTopics.contains(topic) || skill != null && skill.demonstrated();
    }

    static final String PAIR_MARK = "\nВторая тема: ";
    private static final int PAIR_THEORY_MINUTES = 15;

    /** Theory of a two-topic day: the main topic in depth, then a short block on the second one. */
    static Task theoryForTopics(String main, String pair) {
        Topic first = topic(main);
        Topic second = topic(pair);
        int minutes = (deep(main) ? THEORY_MINUTES : 35) + PAIR_THEORY_MINUTES;
        var pairReadings = StudyMaterials.readings(pair).stream().limit(2).map(StudyMaterials.Reading::text)
                .collect(java.util.stream.Collectors.joining("\n\n"));
        String prompt = first.title() + (deep(main) ? " — подробно" : "") + "." + PAIR_MARK + second.title() + " — коротко."
                + "\nПорядок: " + (deep(main) ? "около 30 минут" : "около 20 минут") + " на основную тему (видео — по желанию "
                + "вместо статьи), затем ~10 минут на вторую, остальное — на задание."
                + EXERCISE_MARK + "1) " + first.exercise() + "\n2) Вторая тема, 2–3 предложения: " + "Объясни на своём примере один нюанс темы «" + second.title() + "» и его последствия.";
        String criterion = "1) " + first.criterion() + " 2) Пример и корректное объяснение нюанса темы «" + second.title() + "».";
        String resource = "Основная тема — " + first.title() + ":\n" + StudyMaterials.forTopic(main)
                + "\n\nВторая тема — " + second.title() + ":\n" + pairReadings
                + (area(main).equals(SQL) || area(pair).equals(SQL) ? "\n\n" + Curriculum.SETUP : "");
        return new Task("Теория", first.id(), minutes, prompt, criterion, resource, null, null);
    }

    static Task freshTheory(Task previous, String pair, boolean repeated) {
        Task rebuilt = pair.isBlank() ? theoryForTopic(previous.topic()) : theoryForTopics(previous.topic(), pair);
        if (!repeated) return rebuilt;
        int mark = rebuilt.prompt().indexOf(EXERCISE_MARK);
        String prompt = rebuilt.prompt().substring(0, mark) + EXERCISE_MARK + "Новый сценарий: найди пример по теме «"
                + topicTitle(previous.topic()) + "» с ошибочным предположением, которого не было в прошлых уроках. "
                + "Покажи ошибочный и исправленный результат и объясни разницу."
                + (pair.isBlank() ? "" : "\nПо второй теме придумай другое реальное применение и обоснуй выбор инструмента.");
        String criterion = "Новый пример по теме, корректно объяснённая ошибка, исправление и проверяемый результат."
                + (pair.isBlank() ? "" : " Для второй темы — конкретное применение и корректное обоснование.");
        return new Task(previous.type(), previous.topic(), previous.minutes(), prompt, criterion, rebuilt.resource(), null, null);
    }

    /** The second topic of a two-topic theory card, or "" for a one-topic card. */
    static String pairOf(Task theory) {
        int mark = theory.prompt().indexOf(PAIR_MARK);
        if (mark < 0) return "";
        int end = theory.prompt().indexOf(" — коротко.", mark);
        String title = end < 0 ? "" : theory.prompt().substring(mark + PAIR_MARK.length(), end);
        return TOPICS.stream().filter(item -> item.title().equals(title)).map(Topic::id).findFirst().orElse("");
    }

    static Task nextAlgorithm(MentorState state, Set<Integer> chosen) {
        return PROBLEMS.stream()
                .filter(problem -> !state.solved.contains(problem.id()) && chosen.add(problem.id()))
                .findFirst()
                .map(problem -> new Task("Алгоритмы", "leetcode-" + problem.id(), ALGORITHM_MINUTES,
                        problem.title() + ". Пришли решение или подход с оценкой времени и памяти.",
                        problem.criterion() + " Нужна оценка времени и памяти.",
                        "https://leetcode.com/problems/" + problem.slug() + "/"
                                + "\nИзучить: условие, ограничения и примеры входа/выхода. Раздел Solutions — после своей попытки.",
                        null, problem.id()))
                .orElseGet(() -> new Task("Алгоритмы", "algorithm-practice", ALGORITHM_MINUTES,
                        "Самостоятельный разбор. Выбери новую для себя задачу, сравни простой и улучшенный подход.",
                        "Есть условие, сравнение подходов, оценка затрат времени и памяти и один граничный случай.",
                        "", null, null));
    }

    private static final List<String> STUDY_ORDER = Curriculum.topics();

    static List<String> studyTopics() {
        return STUDY_ORDER;
    }

    static String topicTitle(String id) {
        return topic(id).title();
    }

    static String topicId(String name) {
        return TOPICS.stream().filter(topic -> topic.id().equalsIgnoreCase(name) || topic.title().equalsIgnoreCase(name))
                .map(Topic::id).findFirst().orElse("");
    }

    static String topics() {
        return STUDY_ORDER.stream().sorted(java.util.Comparator.comparingInt(id -> "SABC".indexOf(Curriculum.tier(id))))
                .map(id -> Curriculum.tier(id) + " · " + topicTitle(id) + " · " + id)
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    static Task theory(int index) {
        return theoryForTopic(STUDY_ORDER.get(Math.floorMod(index, STUDY_ORDER.size())));
    }

    static Task theoryForTopic(String id) {
        Topic topic = topic(id);
        return new Task("Теория", topic.id(), THEORY_MINUTES,
                topic.title() + ".\nПорядок: около 25 минут на материалы (видео — по желанию вместо статьи), затем 20 минут на задание."
                        + EXERCISE_MARK + topic.exercise(),
                topic.criterion(), StudyMaterials.forTopic(topic.id()), null, null);
    }

    private static final String EXERCISE_MARK = "\nПосле чтения: ";

    private static Topic topic(String id) {
        return TOPICS.stream().filter(item -> item.id().equals(id)).findFirst().orElseThrow();
    }

    static String gradingCriterion(Task task) {
        if (Integer.valueOf(347).equals(task.algorithmId())) return TOP_K_CRITERION;
        if (task.type().equals("Теория") && (task.prompt().contains(PAIR_MARK)
                || task.prompt().contains(EXERCISE_MARK + "Новый сценарий:"))) return task.criterion();
        if (task.type().equals("Теория") && task.prompt().contains(EXERCISE_MARK) && STUDY_ORDER.contains(task.topic())) {
            Topic topic = topic(task.topic());
            // A card saved before the exercises were rewritten keeps its matching criterion.
            return task.prompt().endsWith(topic.exercise()) ? topic.criterion() : LEGACY_THEORY_CRITERIA.getOrDefault(topic.id(), task.criterion());
        }
        return task.criterion();
    }

    /** The part of a task the student must actually do, without reading lists. */
    static String exercise(Task task) {
        int mark = task.prompt().indexOf(EXERCISE_MARK);
        return mark < 0 ? task.prompt() : task.prompt().substring(mark + EXERCISE_MARK.length());
    }

    /** Lesson card text: what to read first, then the exercise and what to send — last and clearly marked. */
    static String card(Task task) {
        String prompt = task.prompt();
        String resource = task.resource().isBlank() ? "" : "\n\n" + task.resource();
        int mark = prompt.indexOf(EXERCISE_MARK);
        if (mark >= 0) {
            return prompt.substring(0, mark) + resource + "\n\n✍️ Задание: " + prompt.substring(mark + EXERCISE_MARK.length());
        }
        return switch (task.type()) {
            case "Алгоритмы" -> {
                int split = prompt.indexOf(". ");
                String title = split < 0 ? prompt : prompt.substring(0, split);
                yield title + resource
                        + "\n\n✍️ Задание: реши задачу. Пришли код (или идею словами) и сложность по времени и памяти."
                        + "\nБонус для собеса: одной фразой — почему решение работает.";
            }
            case "Собеседование" -> prompt.startsWith("Вопросы по темам урока:")
                    ? prompt + "\n\n✍️ Ответь своими словами, можно голосовым."
                    : prompt.startsWith("1) ")
                    ? "Мини-собес, три вопроса:\n" + prompt + "\n\n✍️ Ответь на все три своими словами, можно одним сообщением."
                    : "Вопрос с собеса: " + prompt + "\n\n✍️ Ответь своими словами, как интервьюеру. Можно голосовым.";
            case "Практика" -> prompt.startsWith("Три задачи")
                    ? prompt.replace("\nПришли: ", resource + "\n\n✍️ Пришли: ")
                    : prompt + resource + "\n\n✍️ Пришли: что сделал и как проверил (вывод тестов, ошибку или кусок кода).";
            default -> prompt + resource + "\n\n✍️ Пришли: что сделал и как проверил (вывод тестов, ошибку или кусок кода).";
        };
    }

    static boolean isPlaylist(Task task) {
        return task.resource().equals(YOUTUBE_PLAYLIST_1) || task.resource().equals(YOUTUBE_PLAYLIST_2);
    }

    /** Days a topic rests after it was asked, so the same question does not come back every day (2026-11-24). */
    static final int ASK_REST_DAYS = 4;

    /** Asked on {@code date} or within the {@link #ASK_REST_DAYS} days before it. */
    static boolean askedRecently(MentorState state, String id, LocalDate date) {
        LocalDate asked = state.askedOn.get(id);
        return asked != null && !asked.isAfter(date) && asked.isAfter(date.minusDays(ASK_REST_DAYS));
    }

    /** Topics whose interview question appears in the task (a mini interview holds up to three). */
    static List<String> topicsIn(Task task) {
        return TOPICS.stream().filter(topic -> task.prompt().contains(topic.question())).map(Topic::id).toList();
    }

    static Task interview(MentorState state, LocalDate date, String fallbackTopic) {
        Topic topic = TOPICS.stream().filter(candidate -> STUDY_ORDER.contains(candidate.id()))
                .filter(candidate -> state.skills.containsKey(candidate.id()))
                .filter(candidate -> !state.skills.get(candidate.id()).reviewOn().isAfter(date))
                .filter(candidate -> !askedRecently(state, candidate.id(), date))
                .min(java.util.Comparator.<Topic, Boolean>comparing(
                        candidate -> state.skills.get(candidate.id()).demonstrated())
                        .thenComparing(candidate -> state.skills.get(candidate.id()).reviewOn()))
                .orElseGet(() -> TOPICS.stream().filter(candidate -> candidate.id().equals(fallbackTopic))
                        .findFirst().orElse(TOPICS.getFirst()));
        // Thirty minutes for one question was silly: a mini interview of three, two of them repeat studied topics.
        // Review slots: topics that rested longest first, recently asked ones only if nothing else is left.
        var pool = new java.util.ArrayList<Topic>(TOPICS.stream().filter(candidate -> STUDY_ORDER.contains(candidate.id()) && state.skills.containsKey(candidate.id()))
                .sorted(java.util.Comparator.comparing((Topic candidate) -> askedRecently(state, candidate.id(), date))
                        .thenComparing(candidate -> state.askedOn.getOrDefault(candidate.id(), LocalDate.MIN))
                        .thenComparing(candidate -> state.skills.get(candidate.id()).reviewOn()))
                .toList());
        TOPICS.stream().filter(candidate -> candidate.id().equals(fallbackTopic)).findFirst().ifPresent(today -> pool.add(0, today));
        var review = pool.stream().filter(candidate -> !candidate.id().equals(topic.id())).distinct().limit(2).toList();
        if (review.isEmpty()) return interviewQuestion(topic.id());
        var prompt = new StringBuilder("1) ").append(topic.question()).append(" Приведи небольшой пример.");
        var criterion = new StringBuilder("1) ").append(topic.answerKey());
        for (int i = 0; i < review.size(); i++) {
            prompt.append("\n").append(i + 2).append(") ").append(review.get(i).question());
            criterion.append(" ").append(i + 2).append(") ").append(review.get(i).answerKey());
        }
        prompt.append("\nОтвечай как на собесе: 2–4 предложения на вопрос, можно голосовым.");
        criterion.append(" Засчитывай, если по сути верны все ответы; мелкие неточности — нюанс в feedback.");
        return new Task("Собеседование", topic.id(), INTERVIEW_MINUTES, prompt.toString(), criterion.toString(), "", null, null);
    }

    /** Mini interview of a two-topic day: one question per topic. Review is a separate mode. */
    static Task interview(MentorState state, LocalDate date, String main, String pair) {
        if (pair == null || pair.isBlank() || pair.equals(main)) return interview(state, date, main);
        Topic first = topic(main);
        Topic second = topic(pair);
        var prompt = new StringBuilder("1) ").append(first.question()).append(" Приведи небольшой пример.")
                .append("\n2) ").append(second.question());
        var criterion = new StringBuilder("1) ").append(first.answerKey()).append(" 2) ").append(second.answerKey());
        prompt.append("\nОтвечай как на собесе: 2–4 предложения на вопрос, можно голосовым.");
        criterion.append(" Засчитывай, если по сути верны все ответы; мелкие неточности — нюанс в feedback.");
        return new Task("Собеседование", first.id(), INTERVIEW_MINUTES, prompt.toString(), criterion.toString(), "", null, null);
    }

    static String nextInterviewTopic(String previous) {
        return STUDY_ORDER.get((STUDY_ORDER.indexOf(previous) + 1) % STUDY_ORDER.size());
    }

    static Task interviewQuestion(String id) {
        Topic topic = topic(id);
        return new Task("Собеседование", topic.id(), INTERVIEW_MINUTES, topic.question()
                + " Приведи небольшой пример, который подтверждает ответ.",
                topic.answerKey(), "", null, null);
    }

    static final int T04B_STEPS = PROJECT_STEPS.size();

    /** Minutes of the daily practice step: three tasks instead of one since 2026-12-03 («практики мало»). */
    static final int DAILY_PRACTICE_MINUTES = 40;

    /**
     * Three tasks per topic, easy → medium → harder. They differ from the theory exercise of the same day: on 2026-12-01
     * the SQL practice repeated the theory query and one answer closed both steps.
     */
    private static final java.util.Map<String, List<String>> DAILY_PRACTICE = java.util.Map.ofEntries(
            practice("collections",
                    "Посчитай частоту слов в строке «a b a c b a» через HashMap<String, Integer> и merge. Выведи мапу.",
                    "Найди первый неповторяющийся символ в строке «swiss» через LinkedHashMap. Почему не подойдёт обычный HashMap?",
                    "Сгруппируй слова «apple, avocado, banana, blueberry, cherry» по первой букве в Map<Character, List<String>> "
                            + "через computeIfAbsent. Выведи результат."),
            practice("interfaces",
                    "Интерфейс Shape с методом area() и классы Circle и Rectangle. Посчитай сумму площадей списка фигур.",
                    "Добавь в Shape default-метод describe(), который возвращает «Фигура площадью X». Переопредели его в одном из классов.",
                    "Абстрактный класс Animal с полем name, конструктором и абстрактным sound(); интерфейс Pet с default-методом play(). "
                            + "Класс Dog extends Animal implements Pet. Вызови все методы."),
            practice("exceptions",
                    "Напиши parseAge(String), который бросает IllegalArgumentException для не-числа и отрицательного возраста. "
                            + "Вызови его в try/catch для «25», «abc» и «-3».",
                    "Своё checked-исключение InsufficientFundsException. Метод withdraw(balance, amount) объявляет его в throws; "
                            + "поймай его в main и выведи сообщение.",
                    "Класс Resource implements AutoCloseable печатает «открыт» и «закрыт». В try-with-resources брось внутри "
                            + "исключение и поймай его. Покажи порядок вывода: что раньше — close или catch?"),
            practice("threads",
                    "Запусти 3 потока лямбдами, каждый печатает своё имя через Thread.currentThread().getName(). "
                            + "Пришли вывод двух запусков: почему порядок разный?",
                    "Посчитай сумму чисел от 1 до 1 000 000 двумя потоками: каждый считает свою половину в свою переменную, "
                            + "main ждёт оба через join и складывает.",
                    "Поток-демон печатает «тик» каждые 200 мс, обычный поток работает 1 секунду. Что станет с демоном, когда "
                            + "закончатся main и обычный поток? Проверь и объясни."),
            practice("thread-stop",
                    "Поток засыпает на sleep(10_000). Прерви его через 500 мс и выведи, сколько он реально проспал.",
                    "Поток-счётчик крутится в while (!Thread.currentThread().isInterrupted()) без sleep. Останови его через 100 мс "
                            + "и выведи значение счётчика.",
                    "Запусти 10 000 виртуальных потоков через Thread.ofVirtual().start(): каждый спит 100 мс и пишет 1 в свою "
                            + "ячейку массива. Дождись всех через join, выведи сумму и время. Почему не 1000 секунд?"),
            practice("synchronized",
                    "Банковский счёт: synchronized deposit и withdraw. Два потока делают по 1000 пополнений на 1, третий — "
                            + "500 снятий по 1. Итог должен быть 1500.",
                    "Перепиши Counter на synchronized-блок с отдельным объектом-замком private final Object lock. "
                            + "Когда блок лучше, чем synchronized на весь метод?",
                    "Проверь опытом и объясни: synchronized-метод a() вызывает synchronized b() того же объекта — зависнет ли? "
                            + "И блокируют ли друг друга static synchronized и обычный synchronized метод одного класса?"),
            practice("atomicity",
                    "Флаг остановки: поток крутится в while (running) без sleep, main через 100 мс ставит running = false. "
                            + "Сначала без volatile, потом с volatile. Что изменилось?",
                    "Счётчик посещений на AtomicInteger: 4 потока по 25 000 incrementAndGet(). Итог должен быть 100 000.",
                    "Максимум через compareAndSet: 4 потока пишут случайные числа в AtomicInteger max и оставляют наибольшее "
                            + "(цикл get → compareAndSet). Сравни с max(), посчитанным обычным циклом."),
            practice("wait-notify",
                    "Пинг-понг: два потока по очереди печатают «пинг» и «понг» по 5 раз через wait/notify на общем объекте.",
                    "Производитель и потребитель на ArrayBlockingQueue(3): производитель кладёт 10 чисел, потребитель забирает "
                            + "и печатает. Почему здесь не нужны synchronized и wait?",
                    "Три потока печатают A, B и C строго по очереди 3 раза (ABCABCABC) через общий монитор и поле «чья очередь»."),
            practice("locks",
                    "Счётчик на ReentrantLock: lock перед try, unlock в finally. Два потока по 10 000 увеличений, итог 20 000.",
                    "tryLock: поток пытается взять занятую блокировку через tryLock(100, TimeUnit.MILLISECONDS) и при неудаче "
                            + "печатает «занято, попробую позже».",
                    "Воспроизведи deadlock двумя потоками и двумя Lock, потом исправь одинаковым порядком захвата. "
                            + "Пришли оба варианта и что происходит в каждом."),
            practice("executors",
                    "Пул Executors.newFixedThreadPool(3) выполняет 6 задач, каждая печатает имя потока. Закрой пул. "
                            + "Почему разных имён только три?",
                    "invokeAll: 5 Callable, каждый считает квадрат своего числа. Собери сумму через Future.get().",
                    "Задача в пуле бросает IllegalStateException. Обработай ExecutionException, выведи класс причины и закрой пул "
                            + "даже при ошибке (finally или try-with-resources для ExecutorService в Java 21)."),
            practice("completable",
                    "supplyAsync возвращает строку, thenApply переводит её в верхний регистр, thenAccept печатает. В конце join.",
                    "Задача в supplyAsync бросает исключение. Обработай его через exceptionally со значением по умолчанию, "
                            + "а потом то же через handle.",
                    "Три «запроса» с задержкой 100, 200 и 300 мс параллельно: через allOf дождись всех и собери результаты "
                            + "в список, через anyOf выведи самый быстрый."),
            practice("sql",
                    "Для users и orders выполни INNER JOIN и LEFT JOIN. Сравни число уникальных клиентов. Где потерялись 100 клиентов без заказов?",
                    "orders(id, user_id, amount): сумма заказов каждого пользователя, у кого заказов нет — 0 (через COALESCE).",
                    "Найди пользователей без единого заказа двумя способами: LEFT JOIN … WHERE o.id IS NULL и NOT EXISTS."),
            practice("di",
                    "Без Spring собери вручную GameController(GameService(GameRepository)) через конструкторы и вызови один метод.",
                    "Интерфейс NotificationSender и две реализации — Email и Sms. Сервис получает интерфейс через конструктор; "
                            + "в main подставь обе по очереди. Чем это помогает тестам?",
                    "В Spring два бина одного интерфейса дают NoUniqueBeanDefinitionException. Исправь через @Primary или @Qualifier. "
                            + "Нет проекта под рукой — пришли код и объясни, где упадёт."),
            practice("mvc",
                    "GET /hello?name=… возвращает JSON {\"greeting\": \"Привет, name\"}. Пришли код и ответ curl.",
                    "GET /users/{id} через @PathVariable; для id больше 100 вернуть 404 через ResponseEntity.notFound().",
                    "POST /users с @RequestBody record CreateUser(name, age) возвращает 201 Created и тело с присвоенным id "
                            + "(хранить в Map в памяти)."),
            practice("dto",
                    "record CreateOrderRequest с @NotNull и @Positive и эндпоинт с @Valid. Что вернёт запрос с quantity = -1?",
                    "Вложенный DTO Address внутри CreateUser: покажи, что без @Valid на поле вложенный объект не проверяется, и исправь.",
                    "Обработчик MethodArgumentNotValidException возвращает JSON вида {\"поле\": \"сообщение\"} для всех ошибок сразу."),
            practice("jpa",
                    "Сущность Book (@Id UUID, title, author) и BookRepository extends CrudRepository. Сохрани книгу и найди по id.",
                    "Добавь методы по имени findByAuthor(String) и findByTitleContainingIgnoreCase(String) и покажи вызов.",
                    "Связь Author 1→N Book через @OneToMany и @ManyToOne. На какой стороне внешний ключ и что значит mappedBy?"),
            practice("transactions",
                    "В psql: BEGIN, два UPDATE перевода денег, ROLLBACK — покажи, что балансы не изменились. Потом то же с COMMIT.",
                    "Сервис transfer(from, to, amount) с @Transactional бросает исключение при нехватке денег. Что с балансами и почему?",
                    "Ловушка self-invocation: публичный метод без @Transactional вызывает this.transfer() с @Transactional. "
                            + "Почему транзакции нет? Исправь, вынеся метод в другой бин."),
            practice("streams",
                    "Через Stream API посчитай сумму квадратов чётных чисел от 1 до 20.",
                    "Из списка строк найди самую длинную (max с Comparator) и среднюю длину (mapToInt и average).",
                    "Из List<List<Integer>> получи отсортированный список уникальных чисел через flatMap, distinct и sorted."),
            practice("http-auth",
                    "curl с Basic Auth на httpbin.org/basic-auth/user/pass — с верным и неверным паролем. Пришли команды и коды ответов.",
                    "Закодируй «admin:secret» в Base64 на Java (Base64.getEncoder()) и декодируй обратно. Почему это не шифрование?",
                    "Разбери контракт: /public/** без логина, остальные ресурсы требуют аутентификации. "
                            + "Какие коды вернут /public/ping и /orders без логина?"),
            practice("tests",
                    "Напиши isPalindrome(String) и JUnit 5 тест на три случая, включая пустую строку.",
                    "Тест через assertThrows: divide(1, 0) бросает ArithmeticException.",
                    "@ParameterizedTest с @CsvSource для discount(sum): 999 → 0, 1000 → 100, 5000 → 500."),
            practice("generics",
                    "Обобщённый класс Box<T> с get и set. Создай Box<String> и Box<Integer>.",
                    "Обобщённый метод <T extends Comparable<T>> T max(List<T>). Вызови его для чисел и для строк.",
                    "addDefaults(List<? super Integer>) добавляет 10 и 20. Вызови с List<Integer> и List<Number>. "
                            + "Почему в List<? extends Number> добавить нельзя?"),
            practice("optional",
                    "Показ имени: если имя null или из пробелов — «Гость» через Optional.filter и orElse. Проверь null, «   » и «Алекс».",
                    "findUser(id) возвращает Optional<User>. Получи длину email через map, по умолчанию 0, без get().",
                    "Разница orElse и orElseGet: дорогой метод defaultName() печатает «вызван». Вызови оба для непустого Optional."),
            practice("sql-aggregates",
                    "payments(category, amount): категории с суммой больше 500, считая только положительные платежи.",
                    "orders(created_at, amount): по каждому месяцу (date_trunc) число заказов и средний чек.",
                    "Пользователи, у которых средний чек выше общего среднего по всем заказам (подзапрос в HAVING)."),
            practice("indexes",
                    "Таблица events на 10 000 строк через generate_series. EXPLAIN поиска по user_id до и после индекса.",
                    "Составной индекс (user_id, created_at): какой запрос его использует — по user_id или только по created_at? "
                            + "Проверь через EXPLAIN.",
                    "Запрос, где индекс не работает: WHERE lower(email) = … Исправь функциональным индексом и покажи EXPLAIN."),
            practice("spring-errors",
                    "InvalidOrderException → HTTP 400 с кодом INVALID_ORDER через @ExceptionHandler.",
                    "@RestControllerAdvice с общим форматом {\"code\", \"message\"}: OrderNotFoundException → 404, "
                            + "любое другое Exception → 500.",
                    "В тот же advice добавь MethodArgumentNotValidException → 400 со списком полей с ошибками."),
            practice("collectors",
                    "Map<SKU, количество> через toMap со слиянием для позиций A:2, B:1, A:3.",
                    "groupingBy по длине слова → Map<Integer, List<String>>, затем то же с counting().",
                    "partitioningBy: чётные и нечётные числа 1..10. И joining слов через «, » с префиксом [ и суффиксом ]."),
            practice("mockmvc",
                    "MockMvc-тест GET /orders/not-a-number, где параметр пути — Long. Проверь HTTP 400.",
                    "@WebMvcTest для GET /orders/42 с заглушкой сервиса (@MockitoBean): status 200 и jsonPath(\"$.id\").",
                    "POST /orders с невалидным телом → 400, и проверь через verify(service, never()), что сервис не вызывался."));

    private static java.util.Map.Entry<String, List<String>> practice(String topic, String easy, String medium, String hard) {
        return java.util.Map.entry(topic, List.of(easy, medium, hard));
    }

    static final String PRACTICE_CRITERION = "Три задачи по нарастающей. Зачёт, когда есть все три: код и вывод или "
            + "объяснение. Мелкие недочёты — нюанс в разборе, не повод для доработки. Если задачи нет или она неверна по сути — "
            + "на доработку: назови, какие именно; уже верные переделывать не надо.";

    /** The fourth step of a daily lesson: three hands-on tasks on the day's topic. School 21 lives in its own mode. */
    private static List<String> exercises(String topic) {
        var unit = Curriculum.UNITS.get(topic);
        return unit == null ? DAILY_PRACTICE.getOrDefault(topic, List.of()) : unit.tasks();
    }

    static Task dailyPractice(String topic) {
        List<String> tasks = exercises(topic);
        if (tasks.isEmpty()) {
            return new Task("Практика", "practice-" + topic, PRACTICE_MINUTES,
                    "Возьми сегодняшнюю тему, напиши минимальный Java-пример и проверь один граничный случай.\nПришли: код и вывод.",
                    "Код решает задачу и есть результат запуска или вывод. Мелкие недочёты — нюанс в разборе, не повод для доработки.",
                    "", null, null);
        }
        String prompt = "Три задачи по нарастающей, ~" + DAILY_PRACTICE_MINUTES + " мин:\n"
                + "1) Разминка. " + tasks.get(0) + "\n"
                + "2) Посложнее. " + tasks.get(1) + "\n"
                + "3) Со звёздочкой. " + tasks.get(2) + "\n"
                + "Пришли: решение и результат по каждому пункту. Для схем и разборов достаточно объяснения.";
        return new Task("Практика", "practice-" + topic, DAILY_PRACTICE_MINUTES, prompt, PRACTICE_CRITERION, "", null, null);
    }

    /**
     * Practice of a two-topic day, easy to hard: a warm-up on each topic, then a harder one on the main topic. The
     * hardest («со звёздочкой») only when the main topic is already studied; a new topic stops at the medium one.
     */
    static Task dailyPractice(String main, String pair, boolean mainStudied) {
        List<String> first = exercises(main);
        List<String> second = pair == null ? List.of() : exercises(pair);
        if (first.isEmpty() || main.equals(pair)) return dailyPractice(main);
        if (second.isEmpty()) {
            String last = mainStudied ? "Со звёздочкой. " + first.get(2)
                    : "Проверка по теме «" + topicTitle(main) + "». Измени одно входное условие второго примера. Предскажи результат и сравни с фактическим.";
            return new Task("Практика", "practice-" + main, DAILY_PRACTICE_MINUTES,
                    "Три задачи по теме «" + topicTitle(main) + "»\n1) Разминка. " + first.get(0)
                    + "\n2) Посложнее. " + first.get(1) + "\n3) " + last + "\nПришли: решение и результат по каждому пункту.",
                    PRACTICE_CRITERION, "", null, null);
        }
        String prompt = "Три задачи по нарастающей, ~" + DAILY_PRACTICE_MINUTES + " мин:\n"
                + "1) Разминка, " + topicTitle(pair) + ". " + second.get(0) + "\n"
                + (mainStudied
                        ? "2) Посложнее, " + topicTitle(main) + ". " + first.get(1) + "\n"
                                + "3) Со звёздочкой, " + topicTitle(main) + ". " + first.get(2) + "\n"
                        : "2) Разминка, " + topicTitle(main) + ". " + first.get(0) + "\n"
                                + "3) Посложнее, " + topicTitle(main) + ". " + first.get(1) + "\n")
                + "Пришли: решение и результат по каждому пункту. Для схем и разборов достаточно объяснения.";
        return new Task("Практика", "practice-" + main, DAILY_PRACTICE_MINUTES, prompt, PRACTICE_CRITERION, "", null, null);
    }

    static Task freshPractice(String main, String pair, Set<String> used) {
        var exercises = java.util.stream.Stream.concat(
                exercises(main).stream(),
                exercises(pair).stream())
                .distinct().filter(text -> !used.contains(DailyQuestions.key(text))).limit(3).toList();
        if (exercises.isEmpty()) {
            exercises = List.of("Возьми новый практический случай по теме «" + topicTitle(main)
                    + "», которого не было в предыдущих заданиях. Реализуй его и покажи отдельный тест на отказ или ошибку.");
        }
        var prompt = new StringBuilder("Практика по темам урока:\n");
        for (int i = 0; i < exercises.size(); i++) prompt.append(i + 1).append(") ").append(exercises.get(i)).append('\n');
        prompt.append("Пришли: решение и вывод проверки.");
        return new Task("Практика", "practice-" + main, DAILY_PRACTICE_MINUTES, prompt.toString(),
                "Оцени каждую указанную задачу по условию: решение корректно, результат проверен.", "", null, null);
    }

    static Task practice(Project project, int step) {
        if (project == null) {
            return new Task("Практика", "java-practice", PRACTICE_MINUTES,
                    "Возьми сегодняшнюю тему. Напиши минимальный Java- или SQL-пример и проверь один граничный случай.",
                    "Есть воспроизводимый пример, ожидаемый результат и объяснение проверки.", "", null, null);
        }
        if (T04B.equals(project.id())) {
            int index = Math.min(step, PROJECT_STEPS.size() - 1);
            String reading = index == 0 ? "стр. 3–4" : index < 2 ? "стр. 6–7" : index < 7 ? "стр. 8–13"
                    : index < 11 ? "стр. 14–17" : "стр. 18–24";
            return new Task("Школа 21", "t04b-" + index, PRACTICE_MINUTES, PROJECT_STEPS.get(index),
                    "Для зачёта нужен результат указанного шага и объяснение. Если результат частичный, помоги определить следующий короткий шаг.",
                    "T04B, " + reading + " (/pdf project)" + (index == 0 ? "\n" + T03_TRACE : ""), project.id(), null);
        }
        String prompt = switch (step) {
            case 0 -> "Прочитай условие. Назови первый шаг, критерий готовности и сделай минимальную проверку.";
            case 1 -> "Реализуй минимальный сценарий из условия. Покажи его запуск и объясни результат.";
            default -> "Выбери следующий незакрытый критерий из условия, реализуй его и покажи проверку.";
        };
        return new Task("Школа 21", "project-" + project.id(), PRACTICE_MINUTES, prompt,
                "Есть конкретный результат по условию, проверка и собственное объяснение.", "", project.id(), null);
    }
}
