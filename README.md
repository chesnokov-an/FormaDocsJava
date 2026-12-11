# DocsProject

Веб-сервис для заполнения справок и иных документов на Java.

## Стек

- Java 21
- Spring Boot 4.2
- Maven Wrapper
- Bean Validation

## Запуск

```bash
./mvnw spring-boot:run
```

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

## Как устроен код

```text
src/main/java/org/example/docs
├── DocsProjectApplication.java        # main + GET /health
├── document/EmploymentDocument.java   # справка с места работы + PDF
├── document/SickLeaveDocument.java    # больничный + PDF
└── web/ApiExceptionHandler.java       # ошибки в JSON
```

- Один документ — один файл: внутри `EmploymentDocument` и `SickLeaveDocument`
  лежат endpoint, request-record и логика документа.
- Контроллер — это `http.HandlerFunc`, только метод выбирается аннотацией
  (`@GetMapping`, `@PostMapping`), а не вручную по `r.Method`/`r.URL.Path`.
- `record` — неизменяемая структура с геттерами; Jackson сам читает из неё JSON
  и пишет в неё JSON.
- `@Valid` перед `@RequestBody` запускает проверки из request-записи.
- `SickLeaveDocument` создаёт временный каталог, копирует шаблон и `data.json`,
  запускает `typst compile` через `ProcessBuilder`, читает PDF и удаляет каталог.
- Spring сам поднимает встроенный Tomcat, поэтому `main` просто вызывает
  `SpringApplication.run(...)`.

## Шаблоны Typst

Шаблоны документов лежат в `src/main/resources/templates`:

```text
templates/
├── employment/
│   ├── template.typ   # справка с места работы
│   └── data.json
└── sick-leave/
    ├── template.typ   # справка о временной нетрудоспособности
    └── data.json
```

Шаблон читает данные из соседнего `data.json`:

```typ
#let data = json("data.json")
```

Скомпилировать PDF вручную (пример для больничного, для `employment`
команда такая же, только другой каталог):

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
