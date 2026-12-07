import allure

from api.models import Order
from helpers import MISSING_ID, known_bug

pytestmark = allure.feature("Store")


@allure.story("GET /store/inventory")
@allure.severity(allure.severity_level.CRITICAL)
@allure.title("Получение инвентаря")
def test_inventory(api):
    response = api.request("GET", "store/inventory")
    assert response.status_code == 200
    assert all(isinstance(count, int) for count in response.json().values())


@allure.story("GET /store/inventory")
@allure.severity(allure.severity_level.MINOR)
@allure.title("Инвентарь неподдерживаемым методом")
def test_inventory_wrong_method(api):
    assert api.request("POST", "store/inventory").status_code == 405


@allure.story("POST /store/order")
@allure.severity(allure.severity_level.BLOCKER)
@allure.title("Создание заказа")
def test_create_order(api):
    order = Order()
    try:
        response = api.request("POST", "store/order", json=order.payload())
        assert response.status_code == 200
        assert Order.model_validate(response.json()) == order
    finally:
        api.request("DELETE", f"store/order/{order.id}")


@allure.story("POST /store/order")
@allure.severity(allure.severity_level.NORMAL)
@allure.title("Создание заказа: строка вместо id")
@known_bug("BUG-03", "на неверный тип id заказа сервер отвечает 500 вместо 400")
def test_create_order_invalid_id(api):
    assert api.request("POST", "store/order", json={"id": "abc"}).status_code == 400


@allure.story("GET /store/order/{orderId}")
@allure.severity(allure.severity_level.CRITICAL)
@allure.title("Получение заказа по id")
def test_get_order(api, new_order):
    response = api.wait_for("GET", f"store/order/{new_order.id}")
    assert response.status_code == 200
    assert Order.model_validate(response.json()) == new_order


@allure.story("GET /store/order/{orderId}")
@allure.severity(allure.severity_level.NORMAL)
@allure.title("Получение несуществующего заказа")
def test_get_missing_order(api):
    assert api.request("GET", f"store/order/{MISSING_ID}").status_code == 404


@allure.story("DELETE /store/order/{orderId}")
@allure.severity(allure.severity_level.CRITICAL)
@allure.title("Удаление заказа")
def test_delete_order(api, new_order):
    assert api.wait_for("DELETE", f"store/order/{new_order.id}").status_code == 200
    gone = api.wait_for("GET", f"store/order/{new_order.id}", expected_status=404)
    assert gone.status_code == 404


@allure.story("DELETE /store/order/{orderId}")
@allure.severity(allure.severity_level.NORMAL)
@allure.title("Удаление несуществующего заказа")
def test_delete_missing_order(api):
    assert api.request("DELETE", f"store/order/{MISSING_ID}").status_code == 404
