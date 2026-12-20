# V2 · 2026-12-20 17:35 CST
"""layers/book.py: the book "The Axioms and the Layers" as an EPUB and a PDF.

  python3 -I layers/book.py --out-dir DIR              both files, named with the date and the version
  python3 -I layers/book.py --epub F.epub --pdf F.pdf  named by hand (either one alone is fine)
  python3 -I layers/book.py --out-dir DIR --layers 0,1 a part of the book: only those layers
  python3 -I layers/book.py --out-dir DIR --record     also add a row to layers/book-versions.csv

The tree, the story and the code come from layers/build.py, so the page, the gate and the book all see the same
material. Each layer is a chapter. Boxes become plain entries, the folding controls are dropped, code lines wrap, and
every link inside the book still works. The version is the next number in layers/book-versions.csv. Every file
starts with its version and a timestamp: the title page, the file names carry the date and V<number>.

Needs lxml. The PDF needs Playwright with Chrome. The cover needs Pillow. The PDF contents and index carry page
numbers: the book is laid out twice, the first time to learn where every entry lands.
"""
import argparse
import colorsys
import csv
import datetime
import html
import pathlib
import re
import subprocess
import sys
import uuid
import zipfile
from zoneinfo import ZoneInfo

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))                 # python3 -I leaves the script's own folder off the path
import build                                  # noqa: E402
from lxml import etree, html as lh            # noqa: E402

TITLE = 'The Axioms and the Layers'
SUB = 'Atlas 2.0'
VERSIONS = HERE / 'book-versions.csv'
LIMIT = 170_000                               # bytes of XHTML per EPUB file, so a phone reader opens each one fast
CHROME = '/usr/bin/google-chrome'


def esc(s):
    return html.escape(s, quote=False)


def hx(h, s, l):
    r, g, b = colorsys.hls_to_rgb(h / 360, l / 100, s / 100)
    return '#%02x%02x%02x' % (round(r * 255), round(g * 255), round(b * 255))


# ---------------------------------------------------------------------------------------------------------------
# 1. the page's layers, turned into plain pieces of a book

class Piece:
    """A part of a chapter that is never split across two files: a heading, a note, one block, one problem."""
    def __init__(self, kind, pid, title, xml, layer):
        self.kind, self.id, self.title, self.xml, self.layer = kind, pid, title, xml, layer
        self.size = len(xml.encode('utf-8'))


def inner(el):
    out = [esc(el.text or '')]
    for ch in el:
        out.append(etree.tostring(ch, method='xml', encoding='unicode', with_tail=True))
    return ''.join(out)


def ser(el):
    return etree.tostring(el, method='xml', encoding='unicode', with_tail=False)


def shorten_used(d, keep=12):
    """The page's Used-by fold, as a plain paragraph: the first few links, then how many more there are."""
    p = d.find("p[@class='used']")
    segs = []
    for seg in ser(p).replace('<p class="used">', '').replace('</p>', '').split('<br/>'):
        m = re.match(r'\s*([A-Za-z ]+:)\s*', seg)
        label = m.group(1) if m else ''
        items = re.findall(r'<a\b[^>]*>.*?</a>(?:<sup>.*?</sup>)?', seg)
        extra = re.search(r'and (\d+) more', seg)
        more = len(items) - keep + (int(extra.group(1)) if extra else 0)
        shown = (' · ' if label == 'Blocks:' else ' ').join(items[:keep])
        segs.append(f'{label} {shown}' + (f' and {more} more' if more > 0 else ''))
    return lh.fragment_fromstring('<p class="used"><b>Used by.</b> ' + '<br/>'.join(segs) + '</p>')


def unfold(el):
    """Take the page's buttons out of el. Folds become plain text: a code box stays a code box, a story keeps its
    label, and the Used-by list shows its first links."""
    for b in list(el.iter('button')):
        b.drop_tree()
    for d in list(el.iter('details')):
        c = cl(d)
        if 'cd' in c:
            box = lh.Element('div', {'class': 'codebox'})
            pre = d.find('.//pre')
            if pre is not None:
                box.append(pre)
        elif 'story' in c:
            box = lh.Element('div', {'class': 'story'})
            lab = lh.Element('p', {'class': 'sty'})
            lab.text = d.find('summary').text_content().strip()
            box.append(lab)
            for ch in [x for x in d if x.tag != 'summary']:
                box.append(ch)
        elif 'more' in c:
            box = shorten_used(d)
        else:
            continue
        box.tail = d.tail
        d.getparent().replace(d, box)
    return el


def cl(el):
    return (el.get('class') or '').split()


def meta_of(summary):
    m = summary.find(".//span[@class='meta']")
    return m.text_content().strip() if m is not None else ''


def entry_block(a, n):
    unfold(a)
    bid = a.get('id')
    h = a.find('h4')
    nm = h.find('span').text_content().strip()
    tag = h.find('small').text_content().strip()
    body = inner(a.find("div[@class='bb']"))
    t = re.search(r'--t:(\d+)', a.get('style') or '')
    tint = f' style="background-color:{hx(int(t.group(1)), 75, 95)}"' if t else ''
    return Piece('blk', bid, nm, f'<section class="blk" id="{bid}"{tint}><h3><span class="nm">{esc(nm)}</span> '
                                 f'<small>{esc(tag)}</small></h3>{body}</section>', n)


def entry_prob(a, n):
    unfold(a)
    pid = a.get('id')
    h = a.find('h5')
    nm = h.find('span').text_content().strip()
    chips = h.find("span[@class='chips']")
    cx = inner(chips) if chips is not None else ''
    body = inner(a.find("div[@class='bb']"))
    return Piece('prob', pid, nm, f'<section class="prob" id="{pid}"><h4><span class="nm">{esc(nm)}</span> '
                                  f'<span class="chips">{cx}</span></h4>{body}</section>', n)


def pieces_for(n, frag):
    lay = lh.fragment_fromstring(frag, create_parent='div')[0]
    head = lay.find('summary')
    title = head.find('h2').text_content().strip()
    out = [Piece('layer', f'layer-{n}', title,
                 f'<h1 id="layer-{n}">{esc(title)}</h1><p class="meta">{esc(meta_of(head))}</p>', n)]
    for ch in lay:
        c = cl(ch)
        if ch is head:
            continue
        if ch.tag == 'p':
            out.append(Piece('note', None, '', ser(ch), n))
        elif ch.tag == 'div' and 'grid' in c:                        # the layer's own notes
            for box in ch:
                unfold(box)
                t = box.find('h3').text_content().strip()
                out.append(Piece('note', None, t, f'<section class="note"><h2>{esc(t)}</h2>'
                                                  f'{inner(box.find("div"))}</section>', n))
        elif ch.tag == 'details' and 'sec' in c:
            sid = ch.get('id')
            sh = ch.find('summary')
            st = sh.find('h3').text_content().strip()
            out.append(Piece('sech', sid, st, f'<h2 id="{sid}">{esc(st)}</h2><p class="meta">{esc(meta_of(sh))}</p>', n))
            for x in ch:
                xc = cl(x)
                if x is sh:
                    continue
                if x.tag == 'div' and 'prose' in xc:
                    out.append(Piece('prose', None, '', f'<div class="prose">{inner(unfold(x))}</div>', n))
                elif x.tag == 'div' and 'grid' in xc:                # the blocks
                    out.extend(entry_block(a, n) for a in x)
                elif x.tag == 'details' and 'grp' in xc:             # a group of problems
                    gs = x.find('summary')
                    gn = gs.find('h4').text_content().strip()
                    gid = f'layer-{n}-g-' + re.sub(r'[^a-z0-9]+', '-', gn.lower()).strip('-')
                    out.append(Piece('grp', gid, gn, f'<h3 class="grp" id="{gid}">{esc(gn)} '
                                                     f'<small>{esc(meta_of(gs))}</small></h3>', n))
                    grid = [d for d in x if d.tag == 'div'][0]
                    out.extend(entry_prob(a, n) for a in grid)
    return out


# ---------------------------------------------------------------------------------------------------------------
# 2. files, contents and links

def chunk_layer(n, pieces):
    """Split a layer into EPUB files: a new file at each section, at a group once the file is half full,
    and whenever the next entry would take it past LIMIT."""
    chunks, cur, base = [], None, ''

    def new(label):
        nonlocal cur
        cur = {'label': label, 'pieces': [], 'size': 0, 'file': f'L{n:02d}-{len(chunks):02d}.xhtml'}
        chunks.append(cur)

    for p in pieces:
        if p.kind == 'layer':
            new(p.title)
        elif p.kind == 'sech':
            base = p.title
            new(p.title)
        elif p.kind == 'grp' and cur['size'] > LIMIT // 2:
            new(f'{base}: {p.title}')
        elif p.kind in ('blk', 'prob') and cur['size'] + p.size > LIMIT:
            new(f'{base} (continued)')
        cur['pieces'].append(p)
        cur['size'] += p.size
    return chunks


def contents_tree(n, pieces):
    """The contents entries of one layer: the layer, its sections, then its blocks and its groups."""
    node = {'t': next(p.title for p in pieces if p.kind == 'layer'), 'id': f'layer-{n}', 'k': []}
    sec = None
    for p in pieces:
        if p.kind == 'sech':
            sec = {'t': p.title, 'id': p.id, 'k': []}
            node['k'].append(sec)
        elif p.kind in ('blk', 'grp') and sec is not None:
            sec['k'].append({'t': p.title, 'id': p.id, 'k': []})
    return node


def ol(nodes, link, depth, pg=None):
    if not nodes or depth == 0:
        return ''
    items = []
    for nd in nodes:
        label = f'<span class="tt">{esc(nd["t"])}</span>'
        if pg is not None:
            label += f'<span class="pg">{pg(nd["id"])}</span>'
        items.append(f'<li><a href="{link(nd["id"])}">{label}</a>{ol(nd["k"], link, depth - 1, pg)}</li>')
    return '<ol>' + ''.join(items) + '</ol>'


HREF = re.compile(r'href="#([^"]+)"')


def relink(xml, here, idfile, missing):
    def sub(m):
        t = m.group(1)
        f = idfile.get(t)
        if f is None:
            missing.add(t)
            return m.group(0)
        return f'href="{"" if f == here else f}#{t}"'
    return HREF.sub(sub, xml)


def drop_links(xml, missing):
    for t in missing:
        xml = re.sub(r'<a\b[^>]*href="#%s"[^>]*>(.*?)</a>' % re.escape(t), r'\1', xml, flags=re.S)
    return xml


# ---------------------------------------------------------------------------------------------------------------
# 3. look

BASE_CSS = '''body{font-family:serif;line-height:1.45;margin:0}
h1,h2,h3,h4,.meta,small,.built,.glue,.used,.links,.twin,.doubt,.todo,.chip,.ix,.toc,.ver,.sub,.lab,.src{font-family:sans-serif}
h1{font-size:1.55em;line-height:1.2;margin:1.1em 0 .15em;padding-bottom:.12em}
h2{font-size:1.16em;line-height:1.25;margin:1.3em 0 .35em;padding:.22em .5em}
h3{font-size:1.04em;line-height:1.25;margin:1.1em 0 .25em}
h3.grp{margin-top:1.5em;text-transform:capitalize}
h4{font-size:.98em;line-height:1.3;margin:0 0 .25em}
p{margin:.42em 0}
ul,ol{margin:.4em 0;padding-left:1.3em}
li{margin:.12em 0}
small,.meta{font-size:.78em;color:#555;font-weight:normal}
section.blk,section.prob{margin:0 0 1em;padding:0 0 .6em;border-bottom:1px solid #d8d8d8}
section.blk{padding:.3em .65em .55em;border-bottom:0;border-radius:.4em}
section.note{margin:.7em 0 1em;padding:0 .8em .4em;border:1px solid #d8d8d8}
section.note h2{margin:0 -.8em .5em}
.built,.glue,.used,.links{font-size:.8em;color:#444}
.twin{font-size:.82em;background:#fff4d1;border-left:.25em solid #e8b923;padding:.3em .5em;color:#5c4300}
.used{font-size:.8em;color:#444}
.ask{margin:.35em 0}
.doubt,.todo{font-size:.8em;color:#a24b1a}
.chips{white-space:nowrap}
.chip{font-size:.66em;font-weight:bold;padding:.12em .5em;border-radius:1em;white-space:nowrap;vertical-align:.12em}
.d-easy{background:#d6f3dc;color:#17582a}.d-medium{background:#ffefc2;color:#6f4b00}.d-hard{background:#fcd9d9;color:#86191b}
.tg-premium{background:#ffe08a;color:#5c4000}.tg-title{background:#e4e8ef;color:#434d5c}
.lab{font-size:.7em;font-weight:bold;padding:.05em .4em;border-radius:1em;background:#e4e8ef}
.src{font-size:.8em;color:#555}
.codebox{margin:.45em 0}
pre{margin:0;padding:.45em .55em;background:#f6f5ef;border:1px solid #d9d6c9;white-space:pre-wrap;overflow-wrap:anywhere;word-wrap:break-word;font-family:monospace;font-size:.76em;line-height:1.32}
pre .cm{color:#666}
code{font-family:monospace;font-size:.92em}
a{color:#1f4f8a}
a.call{text-decoration:none;border-bottom:1px dotted #8a8a8a;color:inherit}
sup{font-size:.65em;color:#666}
.fact,.logic{margin:.5em 0;padding:.3em .6em;border-radius:.35em;font-size:.95em}
.fact{background:#fff4d1;border:1px solid #e0b020;color:#4a3600}
.logic{background:#e4effc;border:1px solid #6f9fdc;color:#163050}
.fact p,.logic p{margin:.2em 0}
.tag{font-family:sans-serif;font-size:.68em;font-weight:bold;letter-spacing:.04em;text-transform:uppercase;padding:.1em .5em;border-radius:1em;background:#fff;border:1px solid #888;margin-right:.4em;white-space:nowrap}
.story{margin:.5em 0;padding:.05em .7em;border-left:.28em solid #c8c4b4}
.sty{font-family:sans-serif;font-size:.78em;font-weight:bold;color:#555;margin:.35em 0 .1em;text-transform:uppercase;letter-spacing:.03em}
.titlepage{text-align:center;margin-top:16%}
.rbar{margin:0 auto 2.2em;width:90%;font-size:0;line-height:0}
.rbar i{display:inline-block;width:10%;height:.7rem}
.tt1{font-size:2em;line-height:1.15;margin:.2em 0}
.sub{font-size:1.2em;margin:.2em 0 1.6em;color:#444}
.ver{font-size:1.25em;font-weight:bold;margin:1.2em 0 .2em}
.ix{margin:.12em 0;font-size:.82em}
.toc ol{list-style:none;padding-left:1em}.toc>ol{padding-left:0}
.toc li{margin:.18em 0}.toc a{text-decoration:none}
.pg{color:#555}
'''

PDF_CSS = '''@page{size:6in 9in}
*{-webkit-print-color-adjust:exact;print-color-adjust:exact}
body{font-family:'Bitstream Charter','Charis SIL',Georgia,serif;font-size:9.6pt;line-height:1.4}
h1,h2,h3,h4,.meta,small,.built,.glue,.used,.links,.twin,.doubt,.todo,.chip,.ix,.toc,.ver,.sub,.lab,.src{font-family:'Fira Sans','DejaVu Sans',sans-serif}
pre,code{font-family:'DejaVu Sans Mono',monospace}
pre{font-size:6.7pt;line-height:1.3}
h1{break-before:page;font-size:19pt;padding:.35em .5em;margin:0 0 .3em;border:0;border-radius:.2em}
h1,h2,h3,h4{break-after:avoid}
h2{font-size:12pt}h3{font-size:10.4pt}h4{font-size:9.8pt}
section.blk,section.prob,section.note,.codebox,.twin,.fact,.logic,.story{break-inside:avoid}
section.prob,section.blk{margin-bottom:.8em;padding-bottom:.45em}
.built,.glue,.used,.links{font-size:7.6pt}
.twin{font-size:7.8pt}
.titlepage{break-before:avoid;margin-top:1.6in}
.tt1{font-size:30pt}.sub{font-size:15pt}.ver{font-size:14pt}
.rbar i{height:9pt}
h1.tt1{break-before:avoid}
h1.plain{color:#222;background:none;border-bottom:2pt solid #999;border-radius:0;padding:.2em 0}
.toc{font-size:8.4pt}
.toc a{display:flex;gap:.5em;align-items:baseline;color:#222}
.toc .tt{flex:1}.toc .pg{min-width:2.4em;text-align:right;font-variant-numeric:tabular-nums}
.toc ol.cols{columns:2;column-gap:1.4em}
.toc li{break-inside:avoid}
.toc h1{break-before:page}
.idx{columns:2;column-gap:1.4em;font-size:7pt}
.idx a{display:flex;gap:.4em;align-items:baseline;color:#222;text-decoration:none}
.idx .tt{flex:1}.idx .pg{min-width:2.4em;text-align:right;font-variant-numeric:tabular-nums}
.idx p{margin:.1em 0;break-inside:avoid}
a{text-decoration:none}
'''


def hue_css(count, pdf=False):
    out = []
    for n in range(count):
        h = build.hue(n)
        dark, mid, tint, line = hx(h, 70, 22), hx(h, 62, 38), hx(h, 85, 92), hx(h, 60, 80)
        if pdf:
            out.append(f'.L{n} h1{{background:{mid};color:#fff}}')
        else:
            out.append(f'.L{n} h1{{color:{dark};border-bottom:.22em solid {mid}}}')
        out.append(f'.L{n} h2{{color:{dark};background:{tint};border-left:.4em solid {mid}}}'
                   f'.L{n} h3,.L{n} h4{{color:{dark}}}.L{n} a{{color:{mid}}}.L{n} a.call{{color:inherit}}'
                   f'.L{n} section.blk,.L{n} section.prob{{border-bottom-color:{line}}}.L{n} section.note{{border-color:{line}}}')
    return '\n'.join(out)


def rainbow():
    return '<div class="rbar">' + ''.join(f'<i style="background:{hx(build.hue(n), 70, 55)}"></i>' for n in range(10)) + '</div>'


# ---------------------------------------------------------------------------------------------------------------
# 4. the pieces of the book that are not a layer

def title_page(ctx):
    return (f'<div class="titlepage" id="titlepage">{rainbow()}<h1 class="tt1">{esc(TITLE)}</h1><p class="sub">{esc(SUB)}</p>'
            f'<p class="ver">V{ctx["version"]} · {esc(ctx["stamp"])}</p>'
            f'<p class="meta">{esc(ctx["stats"])}</p></div>')


def about_page(ctx):
    hero = lh.fragment_fromstring(build.HEAD.replace('%STATS%', ctx['parts']['stats']).replace('%TOC%', ''),
                                  create_parent='div')[0]
    paras = [ser(p) for p in hero.findall('p') if not cl(p).count('meta') and not p.text_content().startswith('Click or tap')]
    part = ('<p><b>A first part.</b> This copy holds only ' + ctx['which'] + '. The other layers come in later copies. '
            'In a Used-by list, a number with no link is a problem that lives in one of those later layers.</p>') if ctx['subset'] else ''
    how = ('<p><b>How to read a box.</b> Every axiom and block sits in a box with its own soft colour. A <b>Fact</b> box (gold) is '
           'something that depends on the language or the machine: keep it in memory. A <b>Logic</b> box (blue) says why the axiom '
           'stands on its own; it holds in any language, so you can rebuild it. The story says how people came to need it.</p>')
    return '<h1 class="plain" id="about">About this book</h1>' + part + ''.join(paras) + how


def colophon(ctx):
    n_b = sum(1 for _, ps in ctx['chapters'] for p in ps if p.kind == 'blk')
    n_p = sum(1 for _, ps in ctx['chapters'] for p in ps if p.kind == 'prob')
    return (f'<h1 class="plain" id="colophon">Colophon</h1><p class="ver">V{ctx["version"]} · {esc(ctx["stamp"])}</p>'
            f'<p>Built from the Atlas 2.0 tree{esc(", commit " + ctx["commit"]) if ctx["commit"] else ""}. '
            f'{n_b} blocks and {n_p} problems in this book.</p>'
            '<p>The code is the code that the layer gate compiles and runs. Premium problems carry their number and title only.</p>')


def problem_index(ctx):
    rows = sorted((int(e['id']), e['t'], e['l']) for e in ctx['parts']['index']
                  if e['k'] == 'p' and e['l'] in ctx['keep'])
    return rows


# ---------------------------------------------------------------------------------------------------------------
# 5. the EPUB

def cover_png(path, ctx):
    from PIL import Image, ImageDraw, ImageFont

    def font(name, size):
        try:
            f = subprocess.run(['fc-match', '-f', '%{file}', name], capture_output=True, text=True).stdout
            return ImageFont.truetype(f, size)
        except Exception:
            return ImageFont.load_default()
    W, H = 1200, 1800
    im = Image.new('RGB', (W, H), (250, 248, 242))
    d = ImageDraw.Draw(im)
    for n in range(10):                                       # ten colour bands across the top
        x0 = n * W // 10
        d.rectangle([x0, 0, x0 + W // 10, 140], fill=tuple(round(v * 255) for v in colorsys.hls_to_rgb(build.hue(n) / 360, .55, .7)))
    big, mid, small = font('Fira Sans:bold', 118), font('Fira Sans', 64), font('Fira Sans:bold', 54)
    y = 320
    for line in ('The Axioms', 'and the Layers'):
        w = d.textlength(line, font=big)
        d.text(((W - w) / 2, y), line, font=big, fill=(28, 36, 48))
        y += 150
    w = d.textlength(SUB, font=mid)
    d.text(((W - w) / 2, y + 20), SUB, font=mid, fill=(80, 90, 105))
    base, bh = 1400, 58                                       # the layers stacked on the axioms: widest at the bottom
    for n in range(10):
        wd = 900 - n * 62
        top = base - n * (bh + 7)
        col = tuple(round(v * 255) for v in colorsys.hls_to_rgb(build.hue(n) / 360, .38, .62))
        d.rounded_rectangle([(W - wd) // 2, top, (W + wd) // 2, top + bh], radius=14, fill=col)
    for text, yy, f in ((f'V{ctx["version"]}', 1470, big), (ctx['stamp'], 1625, small)):
        w = d.textlength(text, font=f)
        d.text(((W - w) / 2, yy), text, font=f, fill=(28, 36, 48))
    im.save(path)


def write_epub(path, ctx):
    stamp, ver = ctx['stamp'], ctx['version']
    mark = f'<!-- V{ver} · {stamp} -->'
    files, order = {}, []                                     # name -> bytes; spine names

    def page(name, title, body, cls='front'):
        files[name] = (f'<?xml version="1.0" encoding="utf-8"?>\n<!DOCTYPE html>\n{mark}\n'
                       '<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops" lang="en" xml:lang="en">'
                       f'<head><meta charset="utf-8"/><title>{esc(title)}</title>'
                       f'<link rel="stylesheet" type="text/css" href="style.css"/></head><body class="{cls}">{body}</body></html>\n'
                       ).encode('utf-8')
        order.append(name)

    idfile, missing = {}, set()
    for n, chunks in ctx['chunks']:
        for ch in chunks:
            for p in ch['pieces']:
                if p.id:
                    idfile[p.id] = ch['file']
    ix_rows = problem_index(ctx)
    ix_files = [(f'index-{k // 500 + 1:02d}.xhtml', ix_rows[k:k + 500]) for k in range(0, len(ix_rows), 500)]

    page('title.xhtml', TITLE, title_page(ctx))
    page('about.xhtml', 'About this book', about_page(ctx))
    link = lambda i: f'{idfile[i]}#{i}'                      # noqa: E731
    contents = '<h1 class="plain">Contents</h1><div class="toc">' + ol(ctx['tree'], link, 2) + '</div>'
    page('contents.xhtml', 'Contents', contents)
    for n, chunks in ctx['chunks']:
        for ch in chunks:
            body = ''.join(relink(p.xml, ch['file'], idfile, missing) for p in ch['pieces'])
            page(ch['file'], ch['label'], body, f'L{n}')
    for fn, rows in ix_files:
        body = f'<h1 class="plain">Problem index: {rows[0][0]} to {rows[-1][0]}</h1>' + ''.join(
            f'<p class="ix"><a href="{idfile.get("p-" + str(no)) or ""}#p-{no}">{no}. {esc(t)}</a> <small>L{l}</small></p>'
            for no, t, l in rows)
        page(fn, 'Problem index', body)
    page('colophon.xhtml', 'Colophon', colophon(ctx))

    if missing and not ctx['subset']:
        raise SystemExit('links to ids that are not in the book: ' + ', '.join(sorted(missing)[:10]))
    if missing:
        for name in order:
            s = files[name].decode('utf-8')
            files[name] = drop_links(s, missing).encode('utf-8')

    # contents for readers
    def ncx_points(nodes, counter):
        out = []
        for nd in nodes:
            counter[0] += 1
            out.append(f'<navPoint id="n{counter[0]}" playOrder="{counter[0]}"><navLabel><text>{esc(nd["t"])}</text></navLabel>'
                       f'<content src="{link(nd["id"])}"/>{"".join(ncx_points(nd["k"], counter))}</navPoint>')
        return out
    first_body = ctx['chunks'][0][1][0]['file']
    nav_items = ('<li><a href="title.xhtml">Title page · V%d</a></li><li><a href="about.xhtml">About this book</a></li>'
                 '<li><a href="contents.xhtml">Contents</a></li>' % ver)
    nav_tail = ''.join(f'<li><a href="{fn}">Problem index {rows[0][0]} to {rows[-1][0]}</a></li>' for fn, rows in ix_files if rows)
    nav = ('<?xml version="1.0" encoding="utf-8"?>\n<!DOCTYPE html>\n' + mark + '\n'
           '<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops" lang="en" xml:lang="en">'
           '<head><meta charset="utf-8"/><title>Contents</title><link rel="stylesheet" type="text/css" href="style.css"/></head><body>'
           '<nav epub:type="toc" id="toc"><h1>Contents</h1><ol>' + nav_items
           + ''.join(f'<li><a href="{link(nd["id"])}">{esc(nd["t"])}</a>{ol(nd["k"], link, 3)}</li>' for nd in ctx['tree'])
           + nav_tail + '<li><a href="colophon.xhtml">Colophon</a></li></ol></nav>'
           '<nav epub:type="landmarks" hidden="hidden"><ol><li><a epub:type="titlepage" href="title.xhtml">Title page</a></li>'
           f'<li><a epub:type="bodymatter" href="{first_body}">Start</a></li></ol></nav></body></html>\n')
    files['nav.xhtml'] = nav.encode('utf-8')
    cnt = [3]
    pts = ncx_points(ctx['tree'], cnt)
    ncx = ('<?xml version="1.0" encoding="utf-8"?>\n' + mark + '\n<ncx xmlns="http://www.daisy.org/z3986/2005/ncx/" version="2005-1">'
           f'<head><meta name="dtb:uid" content="{ctx["uid"]}"/><meta name="dtb:depth" content="3"/>'
           '<meta name="dtb:totalPageCount" content="0"/><meta name="dtb:maxPageNumber" content="0"/></head>'
           f'<docTitle><text>{esc(TITLE)} (V{ver})</text></docTitle><navMap>'
           '<navPoint id="n1" playOrder="1"><navLabel><text>Title page</text></navLabel><content src="title.xhtml"/></navPoint>'
           '<navPoint id="n2" playOrder="2"><navLabel><text>About this book</text></navLabel><content src="about.xhtml"/></navPoint>'
           '<navPoint id="n3" playOrder="3"><navLabel><text>Contents</text></navLabel><content src="contents.xhtml"/></navPoint>'
           + ''.join(pts) + '</navMap></ncx>\n')
    files['toc.ncx'] = ncx.encode('utf-8')
    files['style.css'] = (f'/* V{ver} · {stamp} */\n' + BASE_CSS + hue_css(ctx['nlayers'])).encode('utf-8')
    cover_png('/tmp/atlas-cover.png', ctx)
    files['cover.png'] = pathlib.Path('/tmp/atlas-cover.png').read_bytes()

    items = [('nav', 'nav.xhtml', 'application/xhtml+xml', ' properties="nav"'), ('ncx', 'toc.ncx', 'application/x-dtbncx+xml', ''),
             ('css', 'style.css', 'text/css', ''), ('cover-image', 'cover.png', 'image/png', ' properties="cover-image"')]
    items += [(f'c{i}', name, 'application/xhtml+xml', '') for i, name in enumerate(order)]
    opf = ('<?xml version="1.0" encoding="utf-8"?>\n' + mark + '\n'
           '<package xmlns="http://www.idpf.org/2007/opf" version="3.0" unique-identifier="bookid" xml:lang="en">'
           '<metadata xmlns:dc="http://purl.org/dc/elements/1.1/">'
           f'<dc:identifier id="bookid">{ctx["uid"]}</dc:identifier><dc:title>{esc(TITLE)}: {esc(SUB)} (V{ver})</dc:title>'
           '<dc:creator>Algorithm Evolution Atlas</dc:creator><dc:language>en</dc:language>'
           f'<dc:date>{ctx["date"]}</dc:date><dc:description>V{ver} · {esc(stamp)}</dc:description>'
           f'<meta property="dcterms:modified">{ctx["utc"]}</meta><meta name="cover" content="cover-image"/></metadata><manifest>'
           + ''.join(f'<item id="{i}" href="{h}" media-type="{m}"{p}/>' for i, h, m, p in items)
           + '</manifest><spine toc="ncx">' + ''.join(f'<itemref idref="c{i}"/>' for i in range(len(order))) + '</spine></package>\n')
    files['content.opf'] = opf.encode('utf-8')
    container = ('<?xml version="1.0" encoding="utf-8"?>\n<container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container">'
                 '<rootfiles><rootfile full-path="OEBPS/content.opf" media-type="application/oebps-package+xml"/></rootfiles></container>\n')
    t = ctx['now'].timetuple()[:6]
    with zipfile.ZipFile(path, 'w') as z:
        zi = zipfile.ZipInfo('mimetype', date_time=t)
        z.writestr(zi, 'application/epub+zip', compress_type=zipfile.ZIP_STORED)
        z.writestr(zipfile.ZipInfo('META-INF/container.xml', date_time=t), container, compress_type=zipfile.ZIP_DEFLATED)
        for name, data in files.items():
            z.writestr(zipfile.ZipInfo('OEBPS/' + name, date_time=t), data, compress_type=zipfile.ZIP_DEFLATED)
    return len(order)


# ---------------------------------------------------------------------------------------------------------------
# 6. the PDF

def pdf_document(ctx, pages):
    """One HTML file for the whole book. pages maps an id to its page number (None: use a placeholder of the same width)."""
    stamp, ver = ctx['stamp'], ctx['version']
    idfile = {p.id: 'book' for _, ps in ctx['chapters'] for p in ps if p.id}
    missing = set()
    pg = (lambda i: str(pages.get(i, ''))) if pages is not None else (lambda i: '0000')   # noqa: E731
    link = lambda i: '#' + i                                      # noqa: E731
    out = [f'<!DOCTYPE html>\n<!-- V{ver} · {stamp} -->\n<html lang="en"><head><meta charset="utf-8"/><title>{esc(TITLE)}: {esc(SUB)} (V{ver})</title>'
           f'<style>/* V{ver} · {stamp} */\n{BASE_CSS}\n{hue_css(ctx["nlayers"], True)}\n{PDF_CSS}</style></head><body>']
    # Chrome writes a page address only for an anchor that some link points at; the bookmarks need these five
    out.append('<div style="display:none">' + ''.join(f'<a href="#{i}">.</a>' for i in
               ('titlepage', 'about', 'contents', 'problem-index', 'colophon')) + '</div>')
    out.append(title_page(ctx))
    out.append(about_page(ctx))
    def item(nd, inside=''):
        return (f'<li><a href="#{nd["id"]}"><span class="tt">{esc(nd["t"])}</span><span class="pg">{pg(nd["id"])}</span></a>'
                f'{inside}</li>')
    toc = []
    for lay in ctx['tree']:
        secs = ''
        for s in lay['k']:
            kids = ''.join(item(k) for k in s['k'])
            secs += item(s, f'<ol{" class=cols" if len(s["k"]) > 6 else ""}>{kids}</ol>' if kids else '')
        toc.append(item(lay, f'<ol>{secs}</ol>'))
    out.append(f'<div class="toc" id="contents"><h1 class="plain">Contents</h1><ol>{"".join(toc)}</ol></div>')
    for n, ps in ctx['chapters']:
        out.append(f'<div class="L{n}">' + ''.join(relink(p.xml, 'book', idfile, missing) for p in ps) + '</div>')
    rows = problem_index(ctx)
    idx = ''.join(f'<p><a href="#p-{no}"><span class="tt">{no}. {esc(t)}</span><span class="pg">{pg("p-" + str(no))}</span></a></p>'
                  for no, t, _ in rows if f'p-{no}' in idfile)
    out.append(f'<h1 class="plain" id="problem-index">Problem index</h1><div class="idx">{idx}</div>')
    out.append(colophon(ctx) + '</body></html>\n')
    doc = '\n'.join(out)
    if missing and not ctx['subset']:
        raise SystemExit('links to ids that are not in the book: ' + ', '.join(sorted(missing)[:10]))
    return drop_links(doc, missing) if missing else doc


def render_pdf(html_path, pdf_path, ctx):
    from playwright.sync_api import sync_playwright
    stamp, ver = ctx['stamp'], ctx['version']
    style = "font:7pt 'Fira Sans','DejaVu Sans',sans-serif;color:#777;width:100%;padding:0 .5in;"
    head = f'<div style="{style}display:flex;justify-content:space-between"><span>{esc(TITLE)}</span><span>V{ver} · {esc(stamp)}</span></div>'
    foot = f'<div style="{style}text-align:center"><span class="pageNumber"></span></div>'
    with sync_playwright() as p:
        kw = {'executable_path': CHROME} if pathlib.Path(CHROME).exists() else {}
        b = p.chromium.launch(args=['--no-sandbox'], **kw)
        pg = b.new_page()
        pg.goto('file://' + str(html_path), wait_until='load', timeout=0)
        pg.pdf(path=str(pdf_path), width='6in', height='9in', print_background=True, display_header_footer=True,
               header_template=head, footer_template=foot, outline=False, tagged=False,
               margin={'top': '0.55in', 'bottom': '0.55in', 'left': '0.5in', 'right': '0.5in'})
        b.close()


def page_map(pdf_path):
    """id -> page number (1 is the title page), from the named destinations Chrome writes for every anchor."""
    import pikepdf
    out, raw = {}, {}
    with pikepdf.open(pdf_path) as pdf:
        pages = {pg.objgen: i + 1 for i, pg in enumerate(pdf.pages)}

        def walk(node):
            if '/Names' in node:
                arr = node['/Names']
                for i in range(0, len(arr), 2):
                    raw[str(arr[i])] = arr[i + 1]
            for kid in node.get('/Kids', []):
                walk(kid)
        names = pdf.Root.get('/Names')
        if names is not None and '/Dests' in names:
            walk(names['/Dests'])
        old = pdf.Root.get('/Dests')
        if old is not None:
            for k in old.keys():
                raw[str(k).lstrip('/')] = old[k]
        for name, d in raw.items():
            if isinstance(d, pikepdf.Dictionary):
                d = d['/D']
            try:
                out[name] = pages[d[0].objgen]
            except Exception:
                pass
    return out


def add_outline(pdf, ctx, pages):
    """Bookmarks: front pages, then each layer with its sections and blocks, then the index and the colophon."""
    from pikepdf import OutlineItem
    with pdf.open_outline() as o:
        def top(title, pid):
            if pid in pages:
                o.root.append(OutlineItem(title, pages[pid] - 1))
        top('Title page', 'titlepage')
        top('About this book', 'about')
        top('Contents', 'contents')
        for lay in ctx['tree']:
            if lay['id'] not in pages:
                continue
            item = OutlineItem(lay['t'], pages[lay['id']] - 1)
            for sec in lay['k']:
                if sec['id'] not in pages:
                    continue
                si = OutlineItem(sec['t'], pages[sec['id']] - 1)
                si.children.extend(OutlineItem(k['t'], pages[k['id']] - 1) for k in sec['k'] if k['id'] in pages)
                item.children.append(si)
            o.root.append(item)
        top('Problem index', 'problem-index')
        top('Colophon', 'colophon')


def stamp_pdf(pdf_path, ctx):
    import pikepdf
    pages = page_map(pdf_path)
    with pikepdf.open(pdf_path, allow_overwriting_input=True) as pdf:
        add_outline(pdf, ctx, pages)
        pdf.docinfo['/Title'] = f'{TITLE}: {SUB} (V{ctx["version"]})'
        pdf.docinfo['/Subject'] = f'V{ctx["version"]} · {ctx["stamp"]}'
        pdf.docinfo['/Author'] = 'Algorithm Evolution Atlas'
        pdf.save(pdf_path)


# ---------------------------------------------------------------------------------------------------------------
# 7. versions and the command line

def log_rows():
    if not VERSIONS.exists():
        return []
    lines = [l for l in VERSIONS.read_text(encoding='utf-8').splitlines() if l.strip() and not l.startswith('#')]
    return list(csv.DictReader(lines))


def next_version():
    nums = [int(r['version']) for r in log_rows() if str(r.get('version', '')).isdigit()]
    return max(nums, default=0) + 1


def commit():
    try:
        return subprocess.run(['git', '-C', str(HERE), 'rev-parse', '--short', 'HEAD'], capture_output=True, text=True).stdout.strip()
    except Exception:
        return ''


def main():
    ap = argparse.ArgumentParser(description='The layers book as an EPUB and a PDF.')
    ap.add_argument('--out-dir', help='write both files here, named with the date and the version')
    ap.add_argument('--epub')
    ap.add_argument('--pdf')
    ap.add_argument('--layers', help='only these layers, a part of the book, e.g. 0,1')
    ap.add_argument('--version', type=int)
    ap.add_argument('--record', action='store_true', help='add a row to layers/book-versions.csv')
    ap.add_argument('--passes', type=int, default=3, help='PDF layouts at most (page numbers need the book laid out twice)')
    ap.add_argument('--keep-html', action='store_true')
    a = ap.parse_args()
    now = datetime.datetime.now(ZoneInfo('America/Chicago'))
    ver = a.version or next_version()
    stamp = now.strftime('%Y-%m-%d %H:%M %Z')
    date = now.strftime('%Y-%m-%d')
    keep = None if not a.layers else {int(x) for x in a.layers.split(',')}
    part = '' if keep is None else '_L' + '-L'.join(str(n) for n in sorted(keep))
    stem = f'Atlas-2.0_Axioms-and-Layers{part}_{date}_V{ver}'
    epub, pdf = a.epub, a.pdf
    if a.out_dir:
        d = pathlib.Path(a.out_dir)
        d.mkdir(parents=True, exist_ok=True)
        epub, pdf = epub or str(d / (stem + '.epub')), pdf or str(d / (stem + '.pdf'))
    if not (epub or pdf):
        ap.error('give --out-dir, --epub or --pdf')
    parts = build.build_parts()
    nlayers = len(parts['body'])
    chapters = [(n, pieces_for(n, frag)) for n, frag in enumerate(parts['body']) if keep is None or n in keep]
    names = ['the axioms' if n == 0 else f'layer {n}' for n, _ in chapters]
    which = ' and '.join([', '.join(names[:-1]), names[-1]]) if len(names) > 1 else names[0]
    nb = sum(1 for _, ps in chapters for q in ps if q.kind == 'blk')
    npb = sum(1 for _, ps in chapters for q in ps if q.kind == 'prob')
    stats = f'{which[0].upper() + which[1:]} · {nb} blocks · {npb} problems' if keep is not None else parts['stats']
    ctx = {'which': which, 'stats': stats, 'version': ver, 'stamp': stamp, 'date': date, 'now': now, 'parts': parts, 'chapters': chapters, 'nlayers': nlayers,
           'keep': {n for n, _ in chapters}, 'subset': keep is not None, 'commit': commit(),
           'utc': now.astimezone(datetime.timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ'),
           'uid': 'urn:uuid:' + str(uuid.uuid5(uuid.NAMESPACE_DNS, f'atlas-2.0-axioms-and-layers-V{ver}')),
           'chunks': [(n, chunk_layer(n, ps)) for n, ps in chapters],
           'tree': [contents_tree(n, ps) for n, ps in chapters]}
    made = []
    if epub:
        files = write_epub(epub, ctx)
        print(f'EPUB V{ver}: {epub} ({pathlib.Path(epub).stat().st_size // 1024} KB, {files} files)')
        made.append(epub)
    if pdf:
        import time
        html_path = pathlib.Path(pdf).with_suffix('.html')
        pages, stable = ({} if a.passes < 2 else None), False
        for i in range(max(1, a.passes)):
            t0 = time.time()
            html_path.write_text(pdf_document(ctx, pages), encoding='utf-8')
            render_pdf(html_path, pdf, ctx)
            new = page_map(pdf)
            print(f'PDF layout {i + 1}: {round(time.time() - t0)} s, {len(new)} anchors found', flush=True)
            if pages and all(new.get(k) == v for k, v in pages.items()):
                stable = True
                break
            pages = new
        if a.passes > 1 and not stable:
            print('warning: the page numbers in the contents may be off by a page; run with more --passes')
        stamp_pdf(pdf, ctx)
        print(f'PDF V{ver}: {pdf} ({pathlib.Path(pdf).stat().st_size // 1024} KB)')
        made.append(pdf)
        if not a.keep_html:
            html_path.unlink()
    if a.record:
        cols = ['version', 'date', 'time', 'commit', 'layers', 'epub', 'pdf']
        rows = log_rows() + [{'version': ver, 'date': date, 'time': now.strftime('%H:%M %Z'), 'commit': ctx['commit'],
                              'layers': which if keep is not None else 'all',
                              'epub': pathlib.Path(epub).name if epub else '', 'pdf': pathlib.Path(pdf).name if pdf else ''}]
        with open(VERSIONS, 'w', newline='', encoding='utf-8') as f:
            f.write(f'# V{ver} · {stamp} · the book versions, newest last\n')
            w = csv.DictWriter(f, fieldnames=cols, extrasaction='ignore')
            w.writeheader()
            w.writerows(rows)
        print(f'recorded V{ver} in {VERSIONS.name}')


if __name__ == '__main__':
    main()
