import pytest

from api.base_request import BaseRequest
from api.models import Order, Pet, User


@pytest.fixture(scope="session")
def api():
    return BaseRequest()


@pytest.fixture
def new_pet(api):
    pet = Pet()
    assert api.request("POST", "pet", json=pet.payload()).status_code == 200
    api.wait_for("GET", f"pet/{pet.id}")
    yield pet
    api.request("DELETE", f"pet/{pet.id}")


@pytest.fixture
def new_order(api):
    order = Order()
    assert api.request("POST", "store/order", json=order.payload()).status_code == 200
    api.wait_for("GET", f"store/order/{order.id}")
    yield order
    api.request("DELETE", f"store/order/{order.id}")


@pytest.fixture
def new_user(api):
    user = User()
    assert api.request("POST", "user", json=user.payload()).status_code == 200
    api.wait_for("GET", f"user/{user.username}")
    yield user
    api.request("DELETE", f"user/{user.username}")
