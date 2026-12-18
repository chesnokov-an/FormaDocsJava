# FormaDocsProject

Генератор документов: пользователь заполняет форму и получает PDF.
Spring Boot + Typst.

## Запуск

Нужны Java 21 и `typst` в `PATH`.

```bash
./mvnw spring-boot:run
```

Открыть: `http://localhost:8080/`

## Docker

```bash
docker compose up --build
```

## Документы

| Документ | Endpoint |
|---|---|
| Справка с места работы | `POST /api/documents/employment` |
| Справка о больничном | `POST /api/documents/sick-leave` |
| Заявление на отпуск | `POST /api/documents/vacation` |
| Заявление на увольнение | `POST /api/documents/resignation` |

Формы отправляют данные на `/forms/...` и показывают страницу статуса
`/jobs/{id}`. Готовый файл — `/jobs/{id}/file`.

## Очередь

2 воркера, 20 заданий, TTL 1 час — настройки в `application.yml`.
При переполнении формы возвращают `503`.

JSON API синхронный, но ограничен: одновременно выполняется не больше
2 генераций (`documents.api.max-concurrent`), сверх лимита возвращается `503`.

## Структура

```text
src/main/java/org/example/docs
├── controller/rest   # JSON API и /health
├── controller/web    # HTML-формы
├── service           # генерация PDF, очередь и хранение
└── model             # запросы с валидацией

src/main/resources
├── templates         # Thymeleaf-страницы
├── typst             # шаблоны документов Typst
└── static            # общий CSS
```

## Тесты

```bash
./mvnw test
```
