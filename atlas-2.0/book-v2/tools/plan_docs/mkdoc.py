# V1 · 2026-12-29 13:53 CST
# Paths in this file are those of the working session (scratch folder and staging folder); change them to rebuild somewhere else.
"""Shared helpers: the stamp line, markdown to html, html to pdf (same page and header as the book engine).
Used by the plan generators in /tmp/g12. Not part of the repo."""
import datetime
import html
import pathlib
import re
from zoneinfo import ZoneInfo

import markdown

CSS = """
@page { size: 8in 10.65in; }
html { font: 9.4pt/1.42 'Fira Sans','DejaVu Sans',sans-serif; color: #191919; }
body { margin: 0; }
.stamp { font-size: 7.5pt; color: #666; margin: 0 0 6pt 0; }
h1 { font-size: 20pt; line-height: 1.15; margin: 4pt 0 6pt 0; color: #0f2f5c; }
h2 { font-size: 13pt; margin: 16pt 0 5pt 0; padding-top: 5pt; border-top: 1.2pt solid #d9dee6; color: #0f2f5c; break-after: avoid; }
h3 { font-size: 10.5pt; margin: 10pt 0 3pt 0; color: #0f2f5c; break-after: avoid; }
p { margin: 4pt 0; }
ul, ol { margin: 3pt 0 3pt 15pt; padding: 0; }
li { margin: 1.5pt 0; }
table { border-collapse: collapse; width: 100%; margin: 6pt 0 8pt 0; font-size: 8.4pt; break-inside: avoid; }
th { text-align: left; background: #eef2f8; border-bottom: 1pt solid #b9c4d6; padding: 3pt 5pt; }
td { border-bottom: .6pt solid #e1e6ee; padding: 3pt 5pt; vertical-align: top; }
td.n, th.n { text-align: right; white-space: nowrap; }
blockquote { margin: 6pt 0; padding: 4pt 9pt; background: #f4f7fb; border-left: 3pt solid #257de0; }
blockquote p { margin: 3pt 0; }
img { width: 100%; margin: 4pt 0; }
p > em:only-child { display: block; font-size: 7.8pt; color: #555; font-style: normal; margin-bottom: 6pt; }
.cols { column-count: 2; column-gap: 18pt; font-size: 8.4pt; }
.cols ol { margin-left: 18pt; }
.cols li { break-inside: avoid; margin: 1pt 0; }
code { font-family: 'DejaVu Sans Mono', monospace; font-size: 8pt; background: #f1f1f1; padding: 0 2pt; }
strong { color: #0f2f5c; }
.small { font-size: 8pt; color: #555; }
.keep { break-inside: avoid; }
"""


def stamp(version=1):
    t = datetime.datetime.now(ZoneInfo('America/Chicago')) - datetime.timedelta(minutes=1)
    return f'V{version} · ' + t.strftime('%Y-%m-%d %H:%M') + (' CST' if not t.dst() else ' CDT')


def md_to_html(md_text, base_dir):
    body = md_text
    body = body.replace('<!--COLS-->', '<div class="cols" markdown="1">').replace('<!--/COLS-->', '</div>')
    body = body.replace('<!--KEEP-->', '<div class="keep" markdown="1">').replace('<!--/KEEP-->', '</div>')
    lines = body.split('\n')
    stamp_line = lines[0]
    rest = '\n'.join(lines[1:])
    h = markdown.markdown(rest, extensions=['tables', 'sane_lists', 'md_in_html', 'attr_list'])
    return f'<p class="stamp">{html.escape(stamp_line)}</p>\n{h}'


def to_pdf(md_path, pdf_path, short_title, stamp_text, images_dir=None):
    from playwright.sync_api import sync_playwright
    md_path = pathlib.Path(md_path)
    text = md_path.read_text(encoding='utf-8')
    body = md_to_html(text, md_path.parent)
    if images_dir:
        body = re.sub(r'src="([^"/]+\.png)"', lambda m: f'src="file://{images_dir}/{m.group(1)}"', body)
    page = f'<!doctype html><html><head><meta charset="utf-8"><style>{CSS}</style></head><body>{body}</body></html>'
    html_path = pathlib.Path(str(pdf_path) + '.html')
    html_path.write_text(page, encoding='utf-8')
    style = "font:7pt 'Fira Sans','DejaVu Sans',sans-serif;color:#555;width:100%;padding:0 .55in;"
    head = f'<div style="{style}display:flex;justify-content:space-between"><span>{html.escape(short_title)}</span><span>{html.escape(stamp_text)}</span></div>'
    foot = f'<div style="{style}text-align:center;font-size:8pt"><span class="pageNumber"></span></div>'
    with sync_playwright() as p:
        b = p.chromium.launch(args=['--no-sandbox'], executable_path='/usr/bin/google-chrome')
        pg = b.new_page(viewport={'width': 662, 'height': 912})
        pg.emulate_media(media='print')
        pg.goto('file://' + str(html_path), wait_until='load', timeout=0)
        pg.pdf(path=str(pdf_path), width='8in', height='10.65in', print_background=True, display_header_footer=True,
               header_template=head, footer_template=foot, tagged=False,
               margin={'top': '0.55in', 'bottom': '0.6in', 'left': '0.55in', 'right': '0.55in'})
        b.close()
    html_path.unlink()
