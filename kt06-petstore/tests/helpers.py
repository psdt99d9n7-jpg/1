import pytest

MISSING_ID = 987654321987
JSON_HEADERS = {"Content-Type": "application/json"}


def known_bug(code, text):
    return pytest.mark.xfail(reason=f"{code}: {text}", raises=AssertionError, strict=False)
