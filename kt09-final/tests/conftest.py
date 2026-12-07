import uuid

import pytest
import requests
from playwright.sync_api import sync_playwright

BASE = "https://demoqa.com"
PASSWORD = "Passw0rd!Test"


def new_name():
    return "qa_" + uuid.uuid4().hex[:10]


def token_for(name, password=PASSWORD):
    return requests.post(f"{BASE}/Account/v1/GenerateToken",
                         json={"userName": name, "password": password}, timeout=40)


@pytest.fixture
def user():
    name = new_name()
    response = requests.post(f"{BASE}/Account/v1/User",
                             json={"userName": name, "password": PASSWORD}, timeout=40)
    assert response.status_code == 201
    data = {"name": name, "id": response.json()["userID"]}
    yield data
    token = token_for(name).json().get("token")
    requests.delete(f"{BASE}/Account/v1/User/{data['id']}",
                    headers={"Authorization": f"Bearer {token}"}, timeout=40)


@pytest.fixture(scope="session")
def browser():
    with sync_playwright() as playwright:
        instance = playwright.chromium.launch()
        yield instance
        instance.close()


@pytest.fixture
def page(browser):
    context = browser.new_context(viewport={"width": 1280, "height": 900})
    context.set_default_timeout(20000)
    tab = context.new_page()
    yield tab
    context.close()


def open_page(tab, path):
    tab.goto(BASE + path, wait_until="domcontentloaded", timeout=60000)


def sign_in(tab, name, password=PASSWORD):
    open_page(tab, "/login")
    tab.fill("#userName", name)
    tab.fill("#password", password)
    tab.click("#login")
