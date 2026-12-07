import json
import time

import allure
import requests

BASE_URL = "https://petstore.swagger.io/v2"


class BaseRequest:
    def __init__(self, base_url=BASE_URL):
        self.base_url = base_url.rstrip("/")
        self.session = requests.Session()
        self.session.headers["Accept"] = "application/json"

    def request(self, method, endpoint, **kwargs):
        url = f"{self.base_url}/{endpoint.lstrip('/')}"
        with allure.step(f"{method} /{endpoint.lstrip('/')}"):
            response = self.session.request(method, url, timeout=30, **kwargs)
            self._attach(response)
        return response

    def wait_for(self, method, endpoint, expected_status=200, check=None, attempts=8, **kwargs):
        for attempt in range(attempts):
            response = self.request(method, endpoint, **kwargs)
            if response.status_code == expected_status and (check is None or check(response)):
                return response
            if attempt < attempts - 1:
                time.sleep(1)
        return response

    @staticmethod
    def _attach(response):
        sent = response.request.body
        if sent:
            text = sent.decode(errors="replace") if isinstance(sent, bytes) else sent
            allure.attach(text, "Тело запроса", allure.attachment_type.TEXT)
        try:
            body = json.dumps(response.json(), ensure_ascii=False, indent=2)
        except ValueError:
            body = response.text
        allure.attach(body[:5000] or "(пусто)",
                      f"Ответ {response.status_code}", allure.attachment_type.TEXT)
