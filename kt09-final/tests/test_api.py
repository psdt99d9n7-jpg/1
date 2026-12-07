import base64

import pytest
import requests

from conftest import BASE, PASSWORD, new_name, token_for


def bug(text):
    return pytest.mark.xfail(reason=text, raises=AssertionError, strict=False)


def auth(user):
    return {"Authorization": f"Bearer {token_for(user['name']).json()['token']}"}


def test_tc01_token_is_issued(user):
    body = token_for(user["name"]).json()
    assert body["status"] == "Success"
    assert body["token"].count(".") == 2


def test_tc02_weak_password_rejected():
    response = requests.post(f"{BASE}/Account/v1/User",
                             json={"userName": new_name(), "password": "1"}, timeout=40)
    assert response.status_code == 400


def test_tc03_duplicate_user_rejected(user):
    response = requests.post(f"{BASE}/Account/v1/User",
                             json={"userName": user["name"], "password": PASSWORD}, timeout=40)
    assert response.status_code == 406


def test_tc04_profile_requires_token(user):
    assert requests.get(f"{BASE}/Account/v1/User/{user['id']}", timeout=40).status_code == 401


@bug("BUG-01: пароль хранится в токене открытым текстом")
def test_tc05_token_has_no_password(user):
    payload = token_for(user["name"]).json()["token"].split(".")[1]
    decoded = base64.urlsafe_b64decode(payload + "=" * (-len(payload) % 4)).decode()
    assert PASSWORD not in decoded


@bug("BUG-02: на неверный пароль приходит 200 вместо 401")
def test_tc06_wrong_password_status(user):
    assert token_for(user["name"], "Wrong0!pass").status_code == 401


@bug("BUG-03: на неверный JSON сервер отдаёт HTML со стеком ошибки")
def test_tc07_invalid_json_has_no_stack():
    response = requests.post(f"{BASE}/Account/v1/User", data="{oops",
                             headers={"Content-Type": "application/json"}, timeout=40)
    assert response.status_code == 400
    assert "at JSON.parse" not in response.text


def test_tc08_book_collection(user):
    headers = auth(user)
    isbn = requests.get(f"{BASE}/BookStore/v1/Books", timeout=40).json()["books"][0]["isbn"]
    body = {"userId": user["id"], "collectionOfIsbns": [{"isbn": isbn}]}
    assert requests.post(f"{BASE}/BookStore/v1/Books", json=body, headers=headers,
                         timeout=40).status_code == 201
    assert requests.post(f"{BASE}/BookStore/v1/Books", json=body, headers=headers,
                         timeout=40).status_code == 400
    assert requests.delete(f"{BASE}/BookStore/v1/Book", headers=headers, timeout=40,
                           json={"isbn": isbn, "userId": user["id"]}).status_code == 204


def test_tc09_delete_account(user):
    headers = auth(user)
    url = f"{BASE}/Account/v1/User/{user['id']}"
    assert requests.delete(url, headers=headers, timeout=40).status_code == 204
    assert requests.get(url, headers=headers, timeout=40).json()["message"] == "User not found!"
