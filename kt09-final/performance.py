import json
import statistics
import time

import requests
from playwright.sync_api import TimeoutError as PlaywrightTimeout, sync_playwright

BASE = "https://demoqa.com"
RUNS = 5


def pages():
    result = {}
    with sync_playwright() as playwright:
        browser = playwright.chromium.launch()
        for path in ["/login", "/register", "/books", "/profile"]:
            samples = []
            for _ in range(RUNS):
                context = browser.new_context()
                tab = context.new_page()
                tab.goto(BASE + path, wait_until="load", timeout=90000)
                try:
                    tab.wait_for_function(
                        "performance.getEntriesByName('first-contentful-paint').length > 0",
                        timeout=15000)
                except PlaywrightTimeout:
                    pass
                samples.append(tab.evaluate("""() => {
                    const n = performance.getEntriesByType('navigation')[0];
                    const p = performance.getEntriesByName('first-contentful-paint')[0];
                    return {ttfb: n.responseStart, fcp: p ? p.startTime : null,
                            dom: n.domContentLoadedEventEnd, load: n.loadEventEnd};
                }"""))
                context.close()
            result[path] = {}
            for key in ("ttfb", "fcp", "dom", "load"):
                values = [s[key] for s in samples if s[key] is not None]
                result[path][key] = round(statistics.median(values)) if values else None
        browser.close()
    return result


def api():
    result = {}
    for path in ["/BookStore/v1/Books", "/BookStore/v1/Book?ISBN=9781449325862"]:
        times = []
        for _ in range(RUNS * 2):
            start = time.perf_counter()
            requests.get(BASE + path, timeout=40).raise_for_status()
            times.append((time.perf_counter() - start) * 1000)
        result[path] = {"median": round(statistics.median(times)), "max": round(max(times))}
    return result


if __name__ == "__main__":
    data = {"pages": pages(), "api": api()}
    with open("performance.json", "w") as file:
        json.dump(data, file, indent=2)
    print(json.dumps(data, indent=2))
