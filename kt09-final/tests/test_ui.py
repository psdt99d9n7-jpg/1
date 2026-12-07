import re

import pytest
from playwright.sync_api import expect

from conftest import PASSWORD, new_name, open_page, sign_in


def bug(text):
    return pytest.mark.xfail(reason=text, raises=AssertionError, strict=False)


def test_tc10_login(page, user):
    sign_in(page, user["name"])
    expect(page).to_have_url(re.compile("/profile"))
    expect(page.locator("#userName-value")).to_have_text(user["name"])


def test_tc11_login_wrong_password(page, user):
    sign_in(page, user["name"], "Wrong0!pass")
    expect(page.locator("#output")).to_contain_text("Invalid username or password!")


def test_tc12_login_empty_fields(page):
    open_page(page, "/login")
    page.click("#login")
    expect(page.locator("input.is-invalid")).to_have_count(2)


def test_tc13_logout(page, user):
    sign_in(page, user["name"])
    expect(page.locator("#userName-value")).to_be_visible()
    page.get_by_role("button", name=re.compile("log ?out", re.I)).click()
    expect(page).to_have_url(re.compile("/login"))


@bug("BUG-04: в автоматизированном браузере форма отклоняется с «Please verify reCaptcha», капчи на странице не видно")
def test_tc14_register_form(page):
    open_page(page, "/register")
    for field, value in [("firstname", "Ivan"), ("lastname", "Test"),
                         ("userName", new_name()), ("password", PASSWORD)]:
        page.fill(f"#{field}", value)
    messages = []
    page.on("dialog", lambda dialog: (messages.append(dialog.message), dialog.accept()))
    page.click("#register")
    page.wait_for_timeout(5000)
    assert any("successfully" in text.lower() for text in messages)


def test_tc15_catalog_search(page):
    open_page(page, "/books")
    page.fill("#searchBox", "git")
    expect(page.locator("tbody tr a")).to_have_text(["Git Pocket Guide"])


@bug("BUG-05: поиск не обрезает пробелы вокруг запроса")
def test_tc16_search_with_spaces(page):
    open_page(page, "/books")
    expect(page.locator("tbody tr a").first).to_be_visible()
    page.fill("#searchBox", "  git")
    page.wait_for_timeout(1500)
    assert page.locator("tbody tr a").count() == 1


@bug("BUG-06: при пустом результате показывается «Page 1 of 0»")
def test_tc17_empty_search_pagination(page):
    open_page(page, "/books")
    expect(page.locator("tbody tr a").first).to_be_visible()
    page.fill("#searchBox", "zzzz")
    page.wait_for_timeout(1500)
    assert "1 of 0" not in page.locator("body").inner_text()


def test_tc18_book_details(page):
    open_page(page, "/books")
    page.get_by_role("link", name="Git Pocket Guide").click()
    expect(page.locator("body")).to_contain_text("Richard E. Silverman")
    expect(page.locator("body")).to_contain_text("234")


def test_tc19_mobile_layout(page):
    page.set_viewport_size({"width": 375, "height": 800})
    open_page(page, "/books")
    expect(page.locator("#searchBox")).to_be_visible()
    assert page.evaluate("document.documentElement.scrollWidth <= window.innerWidth")


@bug("BUG-07: cookie с токеном без флагов HttpOnly и Secure")
def test_tc20_token_cookie_flags(page, user):
    sign_in(page, user["name"])
    expect(page.locator("#userName-value")).to_be_visible()
    token = next(c for c in page.context.cookies() if c["name"] == "token")
    assert token["httpOnly"] and token["secure"]
