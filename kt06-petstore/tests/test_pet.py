import allure

from api.models import ApiResponse, Pet
from helpers import JSON_HEADERS, MISSING_ID, known_bug

pytestmark = allure.feature("Pet")


@allure.story("POST /pet")
@allure.severity(allure.severity_level.BLOCKER)
@allure.title("Создание питомца")
def test_add_pet(api):
    pet = Pet()
    try:
        response = api.request("POST", "pet", json=pet.payload())
        assert response.status_code == 200
        assert Pet.model_validate(response.json()) == pet
    finally:
        api.request("DELETE", f"pet/{pet.id}")


@allure.story("POST /pet")
@allure.severity(allure.severity_level.NORMAL)
@allure.title("Создание питомца: тело не является JSON")
def test_add_pet_invalid_json(api):
    response = api.request("POST", "pet", data="oops", headers=JSON_HEADERS)
    assert response.status_code == 400


@allure.story("PUT /pet")
@allure.severity(allure.severity_level.CRITICAL)
@allure.title("Обновление питомца")
def test_update_pet(api, new_pet):
    updated = new_pet.model_copy(update={"name": "updated", "status": "sold"})
    response = api.request("PUT", "pet", json=updated.payload())
    assert response.status_code == 200
    assert Pet.model_validate(response.json()) == updated


@allure.story("PUT /pet")
@allure.severity(allure.severity_level.NORMAL)
@allure.title("Обновление питомца: строка вместо id")
@known_bug("BUG-01", "на неверный тип id сервер отвечает 500 вместо 400")
def test_update_pet_invalid_id(api):
    response = api.request("PUT", "pet", json={"id": "abc"})
    assert response.status_code == 400


@allure.story("GET /pet/findByStatus")
@allure.severity(allure.severity_level.CRITICAL)
@allure.title("Поиск по статусу")
def test_find_by_status(api, new_pet):
    response = api.request("GET", "pet/findByStatus", params={"status": "available"})
    assert response.status_code == 200
    pets = response.json()
    assert pets, "список не должен быть пустым"
    assert all(pet["status"] == "available" for pet in pets)


@allure.story("GET /pet/findByStatus")
@allure.severity(allure.severity_level.MINOR)
@allure.title("Поиск по несуществующему статусу")
@known_bug("BUG-02", "на неизвестный статус приходит 200 и пустой список вместо 400")
def test_find_by_invalid_status(api):
    response = api.request("GET", "pet/findByStatus", params={"status": "zzz"})
    assert response.status_code == 400


@allure.story("GET /pet/findByTags")
@allure.severity(allure.severity_level.MINOR)
@allure.title("Поиск по тегу")
def test_find_by_tags(api, new_pet):
    response = api.wait_for("GET", "pet/findByTags", params={"tags": "friendly"},
                            check=lambda r: bool(r.json()))
    assert response.status_code == 200
    pets = response.json()
    assert pets, "список не должен быть пустым"
    assert all(any(t.get("name") == "friendly" for t in p["tags"]) for p in pets)


@allure.story("GET /pet/findByTags")
@allure.severity(allure.severity_level.TRIVIAL)
@allure.title("Поиск по несуществующему тегу")
def test_find_by_unknown_tag(api):
    response = api.request("GET", "pet/findByTags", params={"tags": "no_such_tag_zz91"})
    assert response.status_code == 200
    assert response.json() == []


@allure.story("GET /pet/{petId}")
@allure.severity(allure.severity_level.BLOCKER)
@allure.title("Получение питомца по id")
def test_get_pet(api, new_pet):
    response = api.wait_for("GET", f"pet/{new_pet.id}")
    assert response.status_code == 200
    assert Pet.model_validate(response.json()) == new_pet


@allure.story("GET /pet/{petId}")
@allure.severity(allure.severity_level.NORMAL)
@allure.title("Получение несуществующего питомца")
def test_get_missing_pet(api):
    response = api.request("GET", f"pet/{MISSING_ID}")
    assert response.status_code == 404
    assert response.json()["message"] == "Pet not found"


@allure.story("POST /pet/{petId}")
@allure.severity(allure.severity_level.NORMAL)
@allure.title("Изменение питомца данными формы")
def test_update_pet_with_form(api, new_pet):
    response = api.wait_for("POST", f"pet/{new_pet.id}",
                            data={"name": "from_form", "status": "pending"})
    assert response.status_code == 200
    updated = api.wait_for("GET", f"pet/{new_pet.id}",
                           check=lambda r: r.json()["name"] == "from_form")
    assert updated.json()["name"] == "from_form"
    assert updated.json()["status"] == "pending"


@allure.story("POST /pet/{petId}")
@allure.severity(allure.severity_level.MINOR)
@allure.title("Изменение несуществующего питомца формой")
def test_update_missing_pet_with_form(api):
    response = api.request("POST", f"pet/{MISSING_ID}", data={"name": "x"})
    assert response.status_code == 404


@allure.story("DELETE /pet/{petId}")
@allure.severity(allure.severity_level.CRITICAL)
@allure.title("Удаление питомца")
def test_delete_pet(api, new_pet):
    response = api.wait_for("DELETE", f"pet/{new_pet.id}")
    assert response.status_code == 200
    assert api.wait_for("GET", f"pet/{new_pet.id}", expected_status=404).status_code == 404


@allure.story("DELETE /pet/{petId}")
@allure.severity(allure.severity_level.NORMAL)
@allure.title("Удаление несуществующего питомца")
def test_delete_missing_pet(api):
    assert api.request("DELETE", f"pet/{MISSING_ID}").status_code == 404


@allure.story("POST /pet/{petId}/uploadImage")
@allure.severity(allure.severity_level.MINOR)
@allure.title("Загрузка изображения")
def test_upload_image(api, new_pet):
    response = api.request("POST", f"pet/{new_pet.id}/uploadImage",
                           files={"file": ("pet.png", b"\x89PNG\r\n\x1a\n", "image/png")})
    assert response.status_code == 200
    assert "pet.png" in ApiResponse.model_validate(response.json()).message


@allure.story("POST /pet/{petId}/uploadImage")
@allure.severity(allure.severity_level.TRIVIAL)
@allure.title("Загрузка изображения без файла")
def test_upload_image_without_file(api, new_pet):
    response = api.request("POST", f"pet/{new_pet.id}/uploadImage")
    assert response.status_code == 415
