"""Turn docs/Report.md into docs/Report.pdf (A4) with headless Chrome.

Run from the tools folder:  python report_pdf.py
Only the Markdown the report uses is supported: headings, paragraphs, bullet and numbered lists,
tables, images, code blocks, horizontal rules, **bold**, *italic*, `code` and [links](...).
"""
import html
import re
import subprocess
import tempfile
from pathlib import Path

from class_diagram import CHROME_PATHS

DOCS = Path(__file__).resolve().parent.parent / "docs"
SOURCE = DOCS / "Report.md"
TARGET = DOCS / "Report.pdf"

CSS = """
@page { size: A4; margin: 16mm 15mm 16mm 15mm; }
body { font-family: Calibri, 'Segoe UI', Arial, sans-serif; font-size: 10.5pt; line-height: 1.42; color: #1f2d3a; }
h1 { font-size: 21pt; color: #0f5b5b; margin: 0 0 6pt; }
@page wide { size: A4 landscape; margin: 8mm; }
h2 { font-size: 15pt; color: #0f5b5b; border-bottom: 1.5pt solid #0f5b5b; padding-bottom: 3pt;
     margin: 16pt 0 8pt; break-after: avoid; }
h2.page { break-before: page; margin-top: 0; }
figure.wide { page: wide; margin: 0; }
figure.wide img { max-height: 186mm; border: none; }
p { margin: 4pt 0 6pt; }
ul, ol { margin: 3pt 0 7pt; padding-left: 18pt; break-inside: avoid; }
p:has(+ ul), p:has(+ ol) { break-after: avoid; }
li { margin: 1.5pt 0; }
code { font-family: Consolas, 'Courier New', monospace; font-size: 9pt; background: #eef3f4;
       padding: 0 2pt; border-radius: 2pt; }
pre { background: #eef3f4; padding: 6pt 8pt; border-radius: 3pt; font-size: 9pt; white-space: pre-wrap; }
pre code { background: none; padding: 0; }
table { border-collapse: collapse; width: 100%; margin: 5pt 0 9pt; font-size: 9.5pt; break-inside: avoid; }
th { background: #e6f0ef; color: #0f5b5b; text-align: left; border-bottom: 1.2pt solid #0f5b5b; }
th, td { padding: 3.5pt 6pt; vertical-align: top; border-bottom: 0.5pt solid #c4d0d5; }
td.c, th.c { text-align: center; }
figure { margin: 6pt 0 10pt; break-inside: avoid; text-align: center; }
figure img { max-width: 100%; max-height: 205mm; border: 0.5pt solid #c4d0d5; }
figcaption { font-size: 9pt; color: #5a6b77; margin-top: 2pt; }
hr { display: none; }
.meta { margin-bottom: 10pt; }
"""


def inline(text):
    text = html.escape(text, quote=False)
    text = re.sub(r"`([^`]+)`", lambda m: f"<code>{m.group(1)}</code>", text)
    text = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", text)
    text = re.sub(r"(?<![\w*])\*(?!\s)(.+?)(?<!\s)\*(?![\w*])", r"<i>\1</i>", text)
    # Links to local files make no sense inside a PDF: keep the text only.
    text = re.sub(r"\[([^\]]+)\]\((?!https?:)[^)]+\)", r"\1", text)
    text = re.sub(r"\[([^\]]+)\]\((https?:[^)]+)\)", r'<a href="\2">\1</a>', text)
    return text


def table(lines):
    rows = [[c.strip() for c in line.strip().strip("|").split("|")] for line in lines]
    aligns = ["c" if a.startswith(":") and a.endswith(":") else "" for a in rows[1]]
    out = ["<table><thead><tr>"]
    out += [f'<th class="{aligns[i]}">{inline(c)}</th>' for i, c in enumerate(rows[0])]
    out.append("</tr></thead><tbody>")
    for row in rows[2:]:
        out.append("<tr>" + "".join(f'<td class="{aligns[i]}">{inline(c)}</td>' for i, c in enumerate(row)) + "</tr>")
    out.append("</tbody></table>")
    return "".join(out)


def convert(markdown):
    lines = markdown.splitlines()
    out, i = [], 0
    while i < len(lines):
        line = lines[i]
        stripped = line.strip()
        if not stripped or stripped == "---":
            i += 1
        elif stripped.startswith("```"):
            j = i + 1
            while not lines[j].strip().startswith("```"):
                j += 1
            out.append("<pre><code>" + html.escape("\n".join(lines[i + 1:j])) + "</code></pre>")
            i = j + 1
        elif stripped.startswith("#"):
            level = len(stripped) - len(stripped.lstrip("#"))
            # Section 1 (the class diagram) and section 2 (the first pattern) start a new page.
            cls = ' class="page"' if level == 2 and re.match(r"(1|2)\. ", stripped[level:].strip()) else ""
            out.append(f"<h{level}{cls}>{inline(stripped[level:].strip())}</h{level}>")
            i += 1
        elif m := re.fullmatch(r"!\[([^\]]*)\]\(([^)]+)\)", stripped):
            image = DOCS / m.group(2)
            # The class diagram is printed from the SVG (sharp at any zoom) on its own landscape page.
            wide = image.stem == "class-diagram"
            if wide and image.with_suffix(".svg").exists():
                image = image.with_suffix(".svg")
            src = image.resolve().as_uri()
            out.append(f'<figure{" class=wide" if wide else ""}><img src="{src}" alt="{html.escape(m.group(1))}">'
                       f"<figcaption>{html.escape(m.group(1))}</figcaption></figure>")
            i += 1
        elif stripped.startswith("|"):
            j = i
            while j < len(lines) and lines[j].strip().startswith("|"):
                j += 1
            out.append(table(lines[i:j]))
            i = j
        elif re.match(r"(- |\d+\. )", stripped):
            ordered = stripped[0].isdigit()
            items = []
            while i < len(lines) and lines[i].strip():
                item = lines[i].strip()
                if re.match(r"(- |\d+\. )", item):
                    items.append(re.sub(r"^(- |\d+\. )", "", item))
                else:
                    items[-1] += " " + item
                i += 1
            tag = "ol" if ordered else "ul"
            out.append(f"<{tag}>" + "".join(f"<li>{inline(t)}</li>" for t in items) + f"</{tag}>")
        else:
            para = []
            while i < len(lines) and lines[i].strip() and not re.match(r"(#|\||- |\d+\. |```|!\[)", lines[i].strip()):
                para.append(lines[i].strip() + ("\x00" if lines[i].endswith("  ") else ""))
                i += 1
            out.append("<p>" + inline(" ".join(para)).replace("\x00", "<br>") + "</p>")
    return "\n".join(out)


def main():
    body = convert(SOURCE.read_text(encoding="utf-8"))
    page = f'<!DOCTYPE html><html><head><meta charset="utf-8"><title>Project Report</title>' \
           f"<style>{CSS}</style></head><body>{body}</body></html>"
    chrome = next((p for p in CHROME_PATHS if p.exists()), None)
    if chrome is None:
        raise SystemExit("Chrome or Edge is needed to print the PDF")
    before = TARGET.stat().st_mtime if TARGET.exists() else None
    with tempfile.TemporaryDirectory() as tmp:
        page_file = Path(tmp) / "report.html"
        page_file.write_text(page, encoding="utf-8")
        subprocess.run([str(chrome), "--headless=new", "--disable-gpu", "--no-pdf-header-footer",
                        "--allow-file-access-from-files", f"--print-to-pdf={TARGET}", page_file.as_uri()],
                       check=True, capture_output=True)
    if not TARGET.exists() or TARGET.stat().st_mtime == before:
        raise SystemExit(f"could not write {TARGET} - is it open in a PDF viewer? Close it and run again.")
    print("wrote", TARGET)


if __name__ == "__main__":
    main()
