"""Optional helper (not part of the Java application): HTML and PDF copies of the requirements.

    python tools/build_docs.py

Converts docs/Client-Requirements.md into docs/Client-Requirements.html (self-contained) and
docs/Client-Requirements.pdf (printed by the local Chrome). Needs Python with `markdown` and
Playwright.
"""
from pathlib import Path

import markdown
from playwright.sync_api import sync_playwright

DOCS = Path(__file__).resolve().parents[1] / "docs"
STYLE = """
body { font: 14px/1.55 "Segoe UI", Arial, sans-serif; color: #1f2933; max-width: 960px; margin: 32px auto; padding: 0 24px; }
h1 { color: #0a4f48; font-size: 26px; } h2 { color: #0a4f48; border-bottom: 2px solid #d9dee5; padding-bottom: 4px; margin-top: 30px; }
h3 { margin-top: 22px; } table { border-collapse: collapse; width: 100%; margin: 12px 0; font-size: 13px; }
th, td { border: 1px solid #d9dee5; padding: 6px 8px; text-align: left; vertical-align: top; } th { background: #eef1f4; }
td:first-child { white-space: nowrap; }
blockquote { margin: 12px 0; padding: 8px 14px; background: #fff8e6; border-left: 4px solid #c47f17; }
code { background: #f1f3f5; padding: 1px 4px; border-radius: 3px; font-size: 12.5px; }
@media print { body { margin: 0; max-width: none; } h2 { page-break-after: avoid; } tr { page-break-inside: avoid; } }
"""


def main():
    source = DOCS / "Client-Requirements.md"
    body = markdown.markdown(source.read_text(encoding="utf-8"), extensions=["tables"])
    html = (f"<!doctype html><html lang=\"en\"><head><meta charset=\"utf-8\">"
            f"<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
            f"<title>Client Requirements</title><style>{STYLE}</style></head><body>{body}</body></html>")
    html_file = DOCS / "Client-Requirements.html"
    html_file.write_text(html, encoding="utf-8")
    with sync_playwright() as playwright:
        browser = playwright.chromium.launch(channel="chrome", headless=True)
        page = browser.new_page()
        page.goto(html_file.as_uri())
        page.pdf(path=str(DOCS / "Client-Requirements.pdf"), format="A4",
                 margin={"top": "18mm", "bottom": "18mm", "left": "16mm", "right": "16mm"})
        browser.close()
    print("wrote", html_file.name, "and Client-Requirements.pdf")


if __name__ == "__main__":
    main()
