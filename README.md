## Цель работы
Изучить способы взаимодействия стороннего клиентского приложения на JavaFX с сервером через REST API в формате JSON. Реализовать получение, фильтрацию, добавление, редактирование и удаление студентов с помощью библиотеки Jackson и отображение данных в компоненте `TableView`.

## Архитектура проекта
- **Стек:**
    - Серверная часть: Spring Boot 3, Spring Web, Spring Data JPA, Maven
    - Клиентская часть: Java 17+, JavaFX, Jackson Databind (`2.16.0`), Maven
- **СУБД:** H2 / PostgreSQL (на стороне сервера)
- **Основные слои:**
    - *Серверная часть:*
        - `Controller` — обработка HTTP-запросов (`/v1/students`, `/v1/students/{id}`, `/v1/students/dto`, `/v1/students?department=...`)
        - `Service` — бизнес-логика работы со студентами и группами
        - `Repository` — взаимодействие с БД через Spring Data JPA
    - *Клиентская часть (JavaFX):*
        - `models` — классы сущностей и DTO
        - `dao` — слой доступа к данным через HTTP-запросы к REST API
        - `controllers` — обработчики событий пользовательского интерфейса
        - `resources` (`main-view.fxml`) — разметка графического интерфейса
- **Ключевые аннотации:**
    - В Spring Boot: `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@PathVariable`, `@RequestParam`, `@RequestBody`, `@Entity`, `@Repository`
    - В JavaFX: `@FXML`, `@Override`
- **Описание моделей данных и DTO в Spring:**
    - `Student` — сущность студента (`id`, `name`, `age`, связь с `Department`).
    - `Department` — сущность учебной группы (`id`, `title`).
    - `StudentDTO` — объект передачи данных для создания/обновления студента без передачи `id` (`name`, `age`, `department`).
- **Описание моделей данных и DTO в JavaFX приложении:**
    - `ru.kafpin.testfx.models.Student` — клиентская модель студента (`id`, `name`, `age`, `department`), соответствующая JSON-структуре ответа сервера.
    - `ru.kafpin.testfx.models.Department` — модель учебной группы (`id`, `title`).
    - `ru.kafpin.testfx.models.StudentDTO` — DTO для отправки POST-запроса на создание студента (`name`, `age`, `department`).
- **Какие Dao из JavaFX приложения были изменены для работы с внешним сервисом:**
    - Вместо прямой работы с базой данных через JDBC реализован класс `StudentApiDao` (реализует интерфейс `Dao<Student, Long>`). Все CRUD-методы (`findById`, `findAll`, `save`, `update`, `delete`, `deleteById`) и дополнительный метод поиска `findByDepartment` переведены на отправку HTTP-запросов (`HttpURLConnection`) к REST API сервера и преобразование JSON с помощью `ObjectMapper` (Jackson).

## Алгоритм работы
1. При запуске JavaFX-приложения инициализируется контроллер `MainController`, настраиваются столбцы таблицы `TableView` и вызывается метод `studentDao.findAll()`.
2. `StudentApiDao` открывает HTTP-соединение (`GET http://127.0.0.1:8080/v1/students`), считывает поток байт ответа в JSON-строку и преобразует её в `List<Student>` с помощью `ObjectMapper.readValue(..., new TypeReference<List<Student>>() {})`. Полученный список отображается в таблице.
3. При поиске по ID отправляется запрос `GET /v1/students/{id}`, JSON-ответ десериализуется в объект `Student`.
4. При поиске по группе формируется URI с query-параметром `?department=...`, выполняется `GET`-запрос, и таблица обновляется отфильтрованным списком.
5. При нажатии **«Новый»** открывается диалоговое окно ввода данных, формируется объект `StudentDTO`, сериализуется в JSON методом `mapper.writeValueAsString(studentDTO)` и отправляется `POST`-запросом на сервер.
6. При нажатии **«Редактировать»** выбранный в таблице студент изменяется в диалоге и отправляется на сервер методом `PUT /v1/students/{id}` с JSON-телом.
7. При нажатии **«Удалить»** отправляется запрос `DELETE /v1/students/{id}`, после чего список в таблице перезагружается.

## Скриншоты результатов тестирования

### Главное окно и загрузка списка студентов
![Главное окно](screenshots/main.png)

### Добавление нового студента
![Добавление студента](screenshots/add.png)

### Поиск студента по ID / фильтрация по группе
![Фильтрация студентов](screenshots/filter.png)