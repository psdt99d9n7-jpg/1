# КТ №8. Анализ результатов: JUnit 5 и TestNG

API-тесты https://petstore.swagger.io/v2: pet, store, user. В каждой папке по 38 тестов: 19 запросов, на каждый позитивный и негативный сценарий. Устаревший `findByTags` не входит.

| Папка | Что внутри |
|---|---|
| [junit-tests](junit-tests/) | JUnit 5, RestAssured, параллельный запуск |
| [testng-tests](testng-tests/) | TestNG, RestAssured, параллельный запуск |
| [before](before/) | первый вариант тестов, до рефакторинга |

- [Таблицы анализа и рефакторинг](analysis.md)
- [Ответы на контрольные вопросы](questions.md)

## Запуск

Нужны Java 17 или новее и Maven.

```bash
cd junit-tests
mvn test
```

```bash
cd testng-tests
mvn test
```

В обоих наборах 6 тестов падают: это дефекты самого сервиса, поэтому сборка заканчивается `BUILD FAILURE`.

| Тест | Ожидается | Приходит |
|---|---|---|
| Строка вместо id в PUT /pet | 400 | 500 |
| Строка вместо id в POST /store/order | 400 | 500 |
| Строка вместо id в PUT /user | 400 | 500 |
| Объект вместо массива в createWithArray | 400 | 500 |
| Неизвестный статус в findByStatus | 400 | 200 |
| Вход несуществующего пользователя | 400 | 200 |

## Результаты запуска

JUnit 5

![JUnit 5](screenshots/junit-tests.png)

TestNG

![TestNG](screenshots/testng-tests.png)

До рефакторинга

![До](screenshots/before.png)
