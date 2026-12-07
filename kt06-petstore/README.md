# КТ №5–6. API-тесты Petstore: pytest + Allure + Pydantic

Тестируемый API: https://petstore.swagger.io/v2 (вариант 1). Продолжение работы с классом `BaseRequest` из прошлых КТ.

## Запуск

```bash
pip install -r requirements.txt
pytest --alluredir=allure-results --clean-alluredir
npx allure@3 awesome ./allure-results --single-file -o allure-report
```

Готовый отчёт: [allure-report.html](allure-report.html).

## Структура

- `api/base_request.py` — базовый класс: шаги и вложения Allure, повтор запроса при задержке данных
- `api/models.py` — модели Pydantic: генерация тестового JSON и проверка ответов
- `tests/` — тесты Pet, Store, User

## Покрытие

Все 20 операций Swagger (pet — 8, store — 4, user — 8): на каждую позитивный и негативный сценарий. `createWithArray` и `createWithList` в позитивном сценарии объединены параметризацией.

У каждого теста заданы `feature`, `story`, `severity` и `title`.

## Результат: 40 тестов, 34 passed, 6 xfailed

`xfail` — дефекты самого сервиса. Тест проверяет правильное поведение и ожидаемо не проходит.

| ID | Запрос | Ожидалось | Получено |
|----|--------|-----------|----------|
| BUG-01 | `PUT /pet`, строка вместо id | 400 | 500 |
| BUG-02 | `GET /pet/findByStatus?status=zzz` | 400 | 200, пустой список |
| BUG-03 | `POST /store/order`, строка вместо id | 400 | 500 |
| BUG-04 | `POST /user/createWithArray`, объект вместо массива | 400 | 500 |
| BUG-05 | `GET /user/login`, неверный пароль | 400 | 200, сессия выдана |
| BUG-06 | `PUT /user/{username}`, строка вместо id | 400 | 500 |

![pytest](screenshots/pytest.png)
![Allure](screenshots/allure.png)
