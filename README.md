# DocsProject

Веб-сервис для заполнения справок и иных документов на Java.

## Стек

- Java 21
- Spring Boot 4.2
- Maven Wrapper
- Bean Validation
- Thymeleaf

## Запуск

```bash
./mvnw spring-boot:run
```

## Docker

Собрать и запустить:

```bash
docker build -t docs-project .
docker run --rm -p 8080:8080 docs-project
```

Или через Docker Compose:

```bash
docker compose up --build
```

Остановить: `docker compose down`.

Открыть `http://localhost:8080/`. В образ уже включены Java, `typst` 0.15.1
и шрифты Liberation/DejaVu, поэтому снаружи ничего ставить не нужно.

## Веб-форма

После запуска открой в браузере:

```text
http://localhost:8080/
```

На странице четыре формы — справка с места работы, больничный, заявление на
отпуск и заявление на увольнение. JavaScript не используется: форма отправляет
обычный `form-urlencoded` запрос. Java проверяет поля и ставит задание в
очередь, после чего браузер попадает на страницу статуса. Пока документ
готовится, страница обновляется через `<meta refresh>`; когда готов — появляется
ссылка на PDF. Шаблон страницы — `src/main/resources/templates/index.html`
(Thymeleaf).

## Очередь и нагрузка

Генерация PDF не выполняется в потоке HTTP-запроса:

```text
POST формы → проверка полей → задание в очередь → 302 /jobs/{id}
                                        │
                                        ▼
                              N воркеров → typst → PDF на диск
```

Настройки в `application.yml`:

```yaml
documents:
  jobs:
    workers: 2            # сколько PDF собирается одновременно
    queue-capacity: 20    # сколько заданий может ждать
    ttl: 1h               # сколько хранить готовый PDF
```

- Пока задание в очереди или выполняется, страница статуса обновляется сама.
- Готовый PDF доступен по `/jobs/{id}/file`.
- Если очередь переполнена, форма возвращает `503` с сообщением
  «Сервис перегружен» — сервер не падает, а честно отказывает.
- Файлы старше `ttl` удаляются при поступлении новых заданий и при остановке
  приложения.
- JSON API `/api/documents/...` пока остаётся синхронным; очередь подключена
  к HTML-формам.

## Health-check

```bash
curl http://127.0.0.1:8080/health
```

```json
{"status":"ok","service":"docs-project"}
```

## Справка с места работы

`POST /api/documents/employment` принимает данные и возвращает готовый PDF.

```bash
curl -X POST http://127.0.0.1:8080/api/documents/employment \
  -H 'Content-Type: application/json' \
  -o employment.pdf \
  --data '{
    "organizationName": "ООО «Ромашка»",
    "employeeFullName": "Иванов Иван Иванович",
    "position": "Ведущий инженер",
    "employmentDate": "2022-03-01",
    "salary": 150000.00,
    "issueDate": "2026-12-11",
    "directorName": "Петров Пётр Петрович"
  }'
```

Ответ:

```text
Content-Type: application/pdf
Content-Disposition: attachment; filename="employment.pdf"
```

Невалидные данные возвращают `400` и список ошибок по полям.

## Справка о больничном

`POST /api/documents/sick-leave` принимает данные и возвращает готовый PDF.

```bash
curl -X POST http://127.0.0.1:8080/api/documents/sick-leave \
  -H 'Content-Type: application/json' \
  -o sick-leave.pdf \
  --data '{
    "organizationName": "ООО «Ромашка»",
    "employeeFullName": "Иванов Иван Иванович",
    "position": "Инженер",
    "certificateNumber": "СЛ-2026/042",
    "sickLeaveFrom": "2026-11-10",
    "sickLeaveTo": "2026-11-18",
    "issueDate": "2026-11-19",
    "directorName": "Петров Пётр Петрович"
  }'
```

Ответ:

```text
Content-Type: application/pdf
Content-Disposition: attachment; filename="sick-leave.pdf"
```

Для генерации нужен установленный `typst` в `PATH`:

```bash
typst --version
```

Невалидные данные, как и у справки с места работы, возвращают `400`
и список ошибок по полям.

## Заявление на отпуск

`POST /api/documents/vacation` принимает данные и возвращает готовый PDF.

```bash
curl -X POST http://127.0.0.1:8080/api/documents/vacation \
  -H 'Content-Type: application/json' \
  -o vacation.pdf \
  --data '{
    "organizationName": "ООО «Ромашка»",
    "employeeFullName": "Иванов Иван Иванович",
    "position": "Инженер",
    "vacationFrom": "2027-01-12",
    "vacationTo": "2027-01-25",
    "applicationDate": "2026-12-11",
    "directorName": "Петров Пётр Петрович"
  }'
```

Ответ:

```text
Content-Type: application/pdf
Content-Disposition: attachment; filename="vacation.pdf"
```

Проверки: дата окончания отпуска не раньше даты начала, дата заявления не в
будущем и не позже начала отпуска.

## Заявление на увольнение

`POST /api/documents/resignation` принимает данные и возвращает готовый PDF.

```bash
curl -X POST http://127.0.0.1:8080/api/documents/resignation \
  -H 'Content-Type: application/json' \
  -o resignation.pdf \
  --data '{
    "organizationName": "ООО «Ромашка»",
    "employeeFullName": "Иванов Иван Иванович",
    "position": "Инженер",
    "resignationDate": "2027-01-15",
    "applicationDate": "2026-12-11",
    "directorName": "Петров Пётр Петрович"
  }'
```

Ответ:

```text
Content-Type: application/pdf
Content-Disposition: attachment; filename="resignation.pdf"
```

Проверки: дата заявления не в будущем, дата увольнения не раньше даты заявления.

## Как устроен код

```text
src/main/java/org/example/docs
├── DocsProjectApplication.java        # main + GET /health
├── document/EmploymentDocument.java   # справка с места работы + PDF
├── document/SickLeaveDocument.java    # больничный + PDF
├── document/VacationDocument.java     # заявление на отпуск + PDF
├── document/ResignationDocument.java  # заявление на увольнение + PDF
├── web/DocumentFormController.java    # HTML-формы без JavaScript
├── web/DocumentJobService.java        # очередь заданий и воркеры
└── web/ApiExceptionHandler.java       # ошибки в JSON
```

Плюс шаблоны страниц:

```text
src/main/resources/templates/index.html   # формы для всех документов
src/main/resources/templates/job.html     # статус задания
```

- Один документ — один файл: внутри каждого `*Document` лежат endpoint,
  request-record и логика документа.
- Контроллер — это `http.HandlerFunc`, только метод выбирается аннотацией
  (`@GetMapping`, `@PostMapping`), а не вручную по `r.Method`/`r.URL.Path`.
- `record` — неизменяемая структура с геттерами; Jackson сам читает из неё JSON
  и пишет в неё JSON.
- `@Valid` перед `@RequestBody` запускает проверки из request-записи.
- Любой `*Document` создаёт временный каталог, копирует шаблон и `data.json`,
  запускает `typst compile` через `ProcessBuilder`, читает PDF и удаляет каталог.
- `DocumentJobService` ограничивает число одновременных генераций и хранит
  готовые PDF на диске; HTTP-поток при этом не занят ожиданием.
- Spring сам поднимает встроенный Tomcat, поэтому `main` просто вызывает
  `SpringApplication.run(...)`.

## Шаблоны Typst

Шаблоны документов лежат в `src/main/resources/templates`:

```text
templates/
├── employment/
│   ├── template.typ   # справка с места работы
│   └── data.json
├── sick-leave/
│   ├── template.typ   # справка о временной нетрудоспособности
│   └── data.json
├── vacation/
│   ├── template.typ   # заявление на отпуск
│   └── data.json
└── resignation/
    ├── template.typ   # заявление на увольнение
    └── data.json
```

Шаблон читает данные из соседнего `data.json`:

```typ
#let data = json("data.json")
```

Скомпилировать PDF вручную (пример для больничного, для остальных каталогов
команда такая же):

```bash
cd src/main/resources/templates/sick-leave
typst compile template.typ ../../../../../target/sick-leave.pdf
```

Результат — `target/sick-leave.pdf`. Для предпросмотра можно собрать PNG:

```bash
typst compile template.typ ../../../../../target/sick-leave.png --ppi 150
```

## Проверка

```bash
./mvnw test
```
