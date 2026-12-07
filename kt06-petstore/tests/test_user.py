import allure
import pytest

from api.models import ApiResponse, User
from helpers import JSON_HEADERS, known_bug

pytestmark = allure.feature("User")

MISSING_USER = "no_such_user_zz91"


@allure.story("POST /user")
@allure.severity(allure.severity_level.BLOCKER)
@allure.title("Создание пользователя")
def test_create_user(api):
    user = User()
    try:
        response = api.request("POST", "user", json=user.payload())
        assert response.status_code == 200
        assert ApiResponse.model_validate(response.json()).message == str(user.id)
    finally:
        api.request("DELETE", f"user/{user.username}")


@allure.story("POST /user")
@allure.severity(allure.severity_level.NORMAL)
@allure.title("Создание пользователя: тело не является JSON")
def test_create_user_invalid_json(api):
    assert api.request("POST", "user", data="oops", headers=JSON_HEADERS).status_code == 400


@pytest.mark.parametrize("endpoint", [
    pytest.param("createWithArray", id="array"),
    pytest.param("createWithList", id="list"),
])
@allure.story("POST /user/createWithArray, /user/createWithList")
@allure.severity(allure.severity_level.NORMAL)
@allure.title("Массовое создание пользователей ({endpoint})")
def test_create_users_batch(api, endpoint):
    users = [User(), User()]
    try:
        response = api.request("POST", f"user/{endpoint}", json=[u.payload() for u in users])
        assert response.status_code == 200
        for user in users:
            assert api.wait_for("GET", f"user/{user.username}").status_code == 200
    finally:
        for user in users:
            api.request("DELETE", f"user/{user.username}")


@allure.story("POST /user/createWithArray, /user/createWithList")
@allure.severity(allure.severity_level.MINOR)
@allure.title("createWithArray: объект вместо массива")
@known_bug("BUG-04", "на объект вместо массива сервер отвечает 500 вместо 400")
def test_create_with_array_not_array(api):
    assert api.request("POST", "user/createWithArray", json={"a": 1}).status_code == 400


@allure.story("POST /user/createWithArray, /user/createWithList")
@allure.severity(allure.severity_level.MINOR)
@allure.title("createWithList: тело не является JSON")
def test_create_with_list_invalid_json(api):
    response = api.request("POST", "user/createWithList", data="oops", headers=JSON_HEADERS)
    assert response.status_code == 400


@allure.story("GET /user/login")
@allure.severity(allure.severity_level.BLOCKER)
@allure.title("Вход с верными данными")
def test_login(api, new_user):
    response = api.request("GET", "user/login",
                           params={"username": new_user.username, "password": new_user.password})
    assert response.status_code == 200
    assert "logged in user session" in response.json()["message"]


@allure.story("GET /user/login")
@allure.severity(allure.severity_level.BLOCKER)
@allure.title("Вход с неверным паролем")
@known_bug("BUG-05", "вход с неверным паролем успешен")
def test_login_wrong_password(api, new_user):
    response = api.request("GET", "user/login",
                           params={"username": new_user.username, "password": "wrong"})
    assert response.status_code == 400


@allure.story("GET /user/logout")
@allure.severity(allure.severity_level.NORMAL)
@allure.title("Выход")
def test_logout(api):
    response = api.request("GET", "user/logout")
    assert response.status_code == 200
    assert response.json()["message"] == "ok"


@allure.story("GET /user/logout")
@allure.severity(allure.severity_level.TRIVIAL)
@allure.title("Выход неподдерживаемым методом")
def test_logout_wrong_method(api):
    assert api.request("POST", "user/logout").status_code == 405


@allure.story("GET /user/{username}")
@allure.severity(allure.severity_level.CRITICAL)
@allure.title("Получение пользователя")
def test_get_user(api, new_user):
    response = api.wait_for("GET", f"user/{new_user.username}")
    assert response.status_code == 200
    assert User.model_validate(response.json()) == new_user


@allure.story("GET /user/{username}")
@allure.severity(allure.severity_level.NORMAL)
@allure.title("Получение несуществующего пользователя")
def test_get_missing_user(api):
    assert api.request("GET", f"user/{MISSING_USER}").status_code == 404


@allure.story("PUT /user/{username}")
@allure.severity(allure.severity_level.CRITICAL)
@allure.title("Обновление пользователя")
def test_update_user(api, new_user):
    updated = new_user.model_copy(update={"first_name": "Updated"})
    assert api.request("PUT", f"user/{new_user.username}",
                       json=updated.payload()).status_code == 200
    response = api.wait_for("GET", f"user/{new_user.username}",
                            check=lambda r: r.json()["firstName"] == "Updated")
    assert response.json()["firstName"] == "Updated"


@allure.story("PUT /user/{username}")
@allure.severity(allure.severity_level.NORMAL)
@allure.title("Обновление пользователя: строка вместо id")
@known_bug("BUG-06", "на неверный тип id пользователя сервер отвечает 500 вместо 400")
def test_update_user_invalid_id(api):
    assert api.request("PUT", f"user/{MISSING_USER}", json={"id": "abc"}).status_code == 400


@allure.story("DELETE /user/{username}")
@allure.severity(allure.severity_level.CRITICAL)
@allure.title("Удаление пользователя")
def test_delete_user(api, new_user):
    assert api.wait_for("DELETE", f"user/{new_user.username}").status_code == 200
    gone = api.wait_for("GET", f"user/{new_user.username}", expected_status=404)
    assert gone.status_code == 404


@allure.story("DELETE /user/{username}")
@allure.severity(allure.severity_level.NORMAL)
@allure.title("Удаление несуществующего пользователя")
def test_delete_missing_user(api):
    assert api.request("DELETE", f"user/{MISSING_USER}").status_code == 404
