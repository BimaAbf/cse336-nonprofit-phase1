package nonprofit.view;

import static nonprofit.view.Html.esc;

/** Printable A4-style frame for documents: a Print button, the sheet, and print-friendly CSS. */
public final class PrintLayout {

    private PrintLayout() {
    }

    public static String page(String title, String backHref, String sheet) {
        return """
                <!doctype html>
                <html lang="en">
                <head>
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>%s</title>
                <style>
                  body { font: 15px/1.5 "Segoe UI", system-ui, sans-serif; color: #1f2933; background: #eef1f4; margin: 0; padding: 24px; }
                  .sheet { background: #fff; max-width: 780px; margin: 0 auto; padding: 40px 48px; border: 1px solid #d9dee5; }
                  header { display: flex; justify-content: space-between; border-bottom: 3px solid #0f6e64; padding-bottom: 12px; margin-bottom: 24px; }
                  header h1 { margin: 0; font-size: 22px; color: #0a4f48; }
                  header .ar { font-size: 18px; color: #0a4f48; }
                  h2 { font-size: 20px; margin: 0 0 4px; }
                  .meta { color: #5f6b7a; font-size: 13px; margin-bottom: 20px; }
                  .to { margin-bottom: 18px; }
                  .to .label { color: #5f6b7a; font-size: 12px; text-transform: uppercase; letter-spacing: .04em; }
                  table { width: 100%%; border-collapse: collapse; margin: 12px 0; }
                  th, td { text-align: left; border-bottom: 1px solid #d9dee5; padding: 7px 8px; }
                  td.num, th.num { text-align: right; }
                  .total td { font-weight: 700; }
                  .totals { margin-top: 8px; border-top: 2px solid #1f2933; }
                  .closing { margin-top: 20px; font-style: italic; }
                  .signature { margin-top: 40px; width: 260px; border-top: 1px solid #1f2933; padding-top: 4px; font-size: 13px; }
                  .small { color: #5f6b7a; font-size: 12px; }
                  .actions { max-width: 780px; margin: 0 auto 12px; }
                  @media print { body { background: #fff; padding: 0; } .sheet { border: 0; } .actions { display: none; } }
                </style>
                </head>
                <body>
                <div class="actions"><button onclick="window.print()">Print</button> <a href="%s">Back to admin</a></div>
                <div class="sheet">
                %s
                </div>
                </body>
                </html>
                """.formatted(esc(title), esc(backHref), sheet);
    }
}
