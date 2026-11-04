"""Optional helper (not part of the Java application): screenshots of the running admin pages.

    run.cmd --reset            (in one terminal: starts the Java app on port 8080)
    python tools/screenshots.py http://127.0.0.1:8080

Needs Python with Playwright and a local Google Chrome. Saves PNGs into docs/screenshots/.
"""
import sys
import urllib.parse
import urllib.request
from pathlib import Path

from playwright.sync_api import sync_playwright

OUT = Path(__file__).resolve().parents[1] / "docs" / "screenshots"
PAGES = {
    "01-dashboard": "/",
    "02-donations": "/donations",
    "03-record-donation": "/donations/new",
    "04-donor-detail": "/donors/3",
    "05-receipt": "/donations/1/receipt",
    "06-event-matching": "/events/1?strategy=balanced",
    "07-volunteer-form": "/records/volunteers/1/edit",
    "08-beneficiary": "/beneficiaries/2",
    "09-communication": "/communication",
    "10-lookups": "/admin/lookups",
    "11-lookup-payment-methods": "/admin/lookups/payment_methods",
}


def post(base, path, fields):
    data = urllib.parse.urlencode(fields, doseq=True).encode()
    urllib.request.urlopen(urllib.request.Request(base + path, data=data))


def main(base):
    OUT.mkdir(parents=True, exist_ok=True)
    # A little live activity so the dashboard and the communication page have content.
    post(base, "/beneficiaries/2/distributions", {"item": "Food box", "quantity": "2", "unit_value": "450"})
    post(base, "/communication/social", {"text": "Our winter blanket drive starts next week. Join us!",
                                         "platforms": ["facebook", "x"]})
    with sync_playwright() as playwright:
        browser = playwright.chromium.launch(channel="chrome", headless=True)
        page = browser.new_page(viewport={"width": 1366, "height": 900})
        for name, url in PAGES.items():
            page.goto(base + url)
            page.screenshot(path=str(OUT / f"{name}.png"), full_page=True)
            print("saved", name)
        browser.close()


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8080")
