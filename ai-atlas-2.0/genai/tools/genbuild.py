# V2 · 2026-12-23 14:52 CST
"""genbuild.py: the reading edition of the Gen AI Atlas, one self-contained HTML file for a phone (METHOD 9).

  python3 -I tools/genbuild.py               write build/genai-atlas-reading-edition_<date>_V<n>.html (n counts up)
  python3 -I tools/genbuild.py --out FILE    write FILE instead (no version counting)
  python3 -I tools/genbuild.py test          the edition tests; the last line says PASSED or names what failed

What the edition holds: a legend, a one-tap contents list, the memory list, the axioms (each in its own light
colour, code always open), the ten layers with every block in order of need, the problems, designs and drills,
the dated Facts and the sources (titles only: no web address). Colours: blue is Logic, amber is Fact, violet is
Story, green is Keep (grey is Derive). Each page is split along its headings (templates/); a block with no page
yet shows its row of blocks.csv. Code sits in boxes with a Copy button; block code opens on a tap, axiom code is
always open. Every section has Expand all and Collapse all. Under each block a box lists the problems, designs
and drills that stand on it.

The tests (`test`), in order:
  1. structure, on the real edition and on a fixture edition built from template-shaped sample pages in a
     temporary folder, so that every renderer is exercised before the real pages exist: one script, no web
     address, no link or src, every link lands, ids unique, a contents link for every axiom and block, the five
     colours, Copy buttons, the problems box under every block, Expand all and Collapse all in every section,
     tables in sideways scrollers, no fixed width wider than the phone;
  2. script syntax: `node --check` on the one script (FAIL if node is not installed);
  3. the phone test: headless Chrome or Chromium at 430 pixels wide with every box opened: no script error, no
     sideways overflow, a contents tap opens its block. FAIL if no such browser is installed: a check that cannot
     run never passes.
Model (read only): aws-atlas-2.0/tools/awsbuild.py. Python standard library only.
"""
import argparse
import html
import json
import os
import pathlib
import re
import shutil
import subprocess
import sys
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import gencheck  # noqa: E402
import gendata as d  # noqa: E402

esc = html.escape
NAME = 'genai-atlas-reading-edition'
PHONE_WIDTH = 430
PHONE_HEIGHT = 932
LABEL_RE = re.compile(r'\[label: (documented|independent|folklore|unknown)\]')
SRC_RE = re.compile(r'\[src: ([^\]]+)\]')
NODE_ID_RE = re.compile(r'(?<![\w/-])((?:A|B|PR|DS|DR)-[A-Za-z0-9]+(?:-[A-Za-z0-9]+)*)(?![\w-])')
COLOURS = ('logic', 'fact', 'story', 'keep', 'derive')


# ------------------------------------------------------------------ context

class Ctx:
    """Everything a renderer needs, read once."""

    def __init__(self, text_dir):
        self.text = pathlib.Path(text_dir)
        self.ax, self.blocks, self.needs = gencheck.load_all()
        self.levels = gencheck.levels_of(self.blocks)
        self.layers = {int(r['layer']): r for r in d.rows('layers.csv')}
        self.sources = {r['source_id']: r for r in d.rows('sources.csv')}
        self.facts = d.rows('facts.csv')
        self.problems = d.rows('problems.csv')
        self.drills = d.rows('drills.csv')
        self.designs = d.rows('designs.csv')
        self.titles = {}
        for rows, key in ((self.problems, 'problem_id'), (self.drills, 'drill_id'), (self.designs, 'design_id')):
            for r in rows:
                self.titles[r[key]] = r['title']
        self.placed = {}
        for r in d.rows('placements.csv'):
            self.placed.setdefault(r['block_id'], []).append(r['problem_id'])
        self.facts_about = {}
        for r in self.facts:
            if r['status'] == 'ok' and r['about']:
                self.facts_about.setdefault(r['about'], []).append(r)
        self.anchors = set(self.ax) | set(self.blocks) | set(self.titles)

    def page(self, name):
        p = self.text / name
        return p if p.exists() else None

    def ordered_blocks(self, n):
        return sorted((k for k, r in self.blocks.items() if r['layer'] == str(n)),
                      key=lambda k: (self.levels.get(k, 0), k))


# ------------------------------------------------------------------ text

def inline(c, s):
    """One paragraph of the pages' Markdown: code, bold, Story labels, source refs (titles, never addresses),
    and links to ids that are in the edition."""
    s = esc(s, quote=False)
    keep = []

    def hold(m):
        keep.append('<code>%s</code>' % m.group(1))
        return '\x00%d\x00' % (len(keep) - 1)
    s = re.sub(r'`([^`]+)`', hold, s)
    s = re.sub(r'\*\*([^*]+)\*\*', r'<b>\1</b>', s)
    s = LABEL_RE.sub(lambda m: '<span class="lab lab-%s">%s</span>' % (m.group(1), m.group(1)), s)

    def src(m):
        names = []
        for sid in [x.strip() for x in m.group(1).split(',') if x.strip()]:
            r = c.sources.get(sid)
            names.append('%s (%s, %s)' % (esc(r['title']), esc(r['by']), esc(r['year'])) if r else esc(sid))
        return '<span class="src">Source: %s</span>' % '; '.join(names)
    s = SRC_RE.sub(src, s)
    s = NODE_ID_RE.sub(lambda m: '<a href="#%s">%s</a>' % (m.group(1), m.group(1)) if m.group(1) in c.anchors
                       else m.group(1), s)
    return re.sub('\x00(\\d+)\x00', lambda m: keep[int(m.group(1))], s)


def code_box(code, open_=False, title='Code'):
    """A code box with a Copy button. open_ is for axiom code, which always shows."""
    inner = '<div class="cd"><button type="button" class="cp">Copy</button><pre><code>%s</code></pre></div>' % esc(code)
    if open_:
        return '<div class="codeopen"><p class="ct">%s</p>%s</div>' % (esc(title), inner)
    return '<details class="code"><summary>%s</summary>%s</details>' % (esc(title), inner)


def md(c, text, open_code=False):
    """The part of Markdown the pages use: headings, paragraphs, lists, tables, fenced code."""
    out, para, items, rows, code = [], [], [], [], None

    def flush():
        if para:
            out.append('<p>%s</p>' % inline(c, ' '.join(para)))
            para.clear()
        if items:
            out.append('<ul>%s</ul>' % ''.join('<li>%s</li>' % inline(c, x) for x in items))
            items.clear()
        if rows:
            cells = [[x.strip() for x in r.strip().strip('|').split('|')] for r in rows
                     if not re.match(r'^\|[\s:|-]+\|?$', r.strip())]
            out.append('<div class="tw"><table>%s</table></div>' % ''.join(
                '<tr>%s</tr>' % ''.join('<td>%s</td>' % inline(c, x) for x in r) for r in cells))
            rows.clear()
    for ln in text.split('\n'):
        if code is not None:
            if ln.startswith('```'):
                out.append(code_box('\n'.join(code), open_=open_code))
                code = None
            else:
                code.append(ln)
        elif ln.startswith('```'):
            flush()
            code = []
        elif ln.startswith('#'):
            flush()
            out.append('<h4>%s</h4>' % inline(c, ln.lstrip('# ')))
        elif ln.startswith('|'):
            if para or items:
                flush()
            rows.append(ln)
        elif ln.startswith('- '):
            if para or rows:
                flush()
            items.append(ln[2:])
        elif not ln.strip():
            flush()
        else:
            para.append(ln.strip())
    if code is not None:
        out.append(code_box('\n'.join(code), open_=open_code))
    flush()
    return ''.join(out)


def split_sections(path):
    """{heading: text} of a page, by the checker's own splitter."""
    _, secs, _, _ = gencheck.split_page(path)
    return secs


def labelled(text, labels):
    """Split 'Logic, Fact and Story' text into (label, text) parts at its **Label** marks."""
    pat = re.compile(r'\*\*(%s)\*\*\s*' % '|'.join(re.escape(x) for x in labels))
    parts, last, lab = [], 0, None
    for m in pat.finditer(text):
        if lab is not None:
            parts.append((lab, text[last:m.start()].strip()))
        lab, last = m.group(1), m.end()
    if lab is not None:
        parts.append((lab, text[last:].strip()))
    return parts


def tag(cls, label, body_html):
    return '<div class="%s"><span class="tag">%s</span> %s</div>' % (cls, esc(label), body_html)


def fact_lines(c, k):
    return ''.join(tag('fact', 'Fact', '%s <small>%s, as of %s</small>' % (inline(c, r['claim']), r['fact_id'], r['as_of']))
                   for r in c.facts_about.get(k, []))


def need_link(c, x):
    if x.startswith('ai/'):
        return '<span class="ext">%s (AI Atlas)</span>' % esc(x)
    if x in c.anchors:
        return '<a href="#%s">%s</a>' % (x, x)
    return esc(x)


def keep_box(c, r):
    if r['keep'] == 'KEEP':
        return tag('keep', 'Keep', 'Hold this one in memory as it is.')
    named = ', '.join(need_link(c, x) for x in d.split_list(r['needs'])) or 'the lines above'
    return tag('derive', 'Derive', 'Work it out again from %s.' % named)


def stand_box(c, k):
    used = c.placed.get(k, [])
    if not used:
        return '<details class="stand"><summary>Problems that stand on it (0)</summary><p>None yet.</p></details>'
    return '<details class="stand"><summary>Problems that stand on it (%d)</summary><ul>%s</ul></details>' % (
        len(used), ''.join('<li>%s %s</li>' % (need_link(c, p), esc(c.titles.get(p, ''))) for p in used))


def class_code(k):
    p = d.ROOT / 'code' / 'atlas' / (d.class_name(k) + '.java')
    if not p.exists():
        return None
    return '\n'.join(p.read_text(encoding='utf-8').splitlines()[1:]).strip('\n')


# ------------------------------------------------------------------ boxes

def axiom_box(c, k, a, i):
    hue = int((i * 137.508 + 20) % 360)
    path = c.page('0-%s.md' % k)
    parts = ['<h3>%s <small>%s · family %s</small> <span class="kd kd-keep">KEEP</span></h3>' % (
        esc(a['name']), k, esc(a['family']))]
    if path:
        s = split_sections(path)
        parts.append(tag('logic', 'Logic', md(c, s.get('The statement') or a['statement'])))
        if s.get('Why it needs nothing earlier'):
            parts.append('<p class="sub">Why it needs nothing earlier</p>' + md(c, s['Why it needs nothing earlier']))
        if s.get('The proof or the check'):
            parts.append(tag('logic', 'Proof', md(c, s['The proof or the check'])))
        parts.append(fact_lines(c, k))
        if s.get('Story'):
            parts.append(tag('story', 'Story', md(c, s['Story'])))
        parts.append(tag('keep', 'Keep', 'Every axiom is held in memory.'))
        if s.get('The code'):
            parts.append(md(c, s['The code'], open_code=True))
        if s.get('Referee'):
            parts.append('<p class="ref"><b>Referee.</b> %s</p>' % inline(c, s['Referee']))
    else:
        kind = a['kind'] or 'Logic'
        parts.append(tag('logic' if kind == 'Logic' else 'fact', kind, inline(c, a['statement'])))
        parts.append(fact_lines(c, k))
        parts.append(tag('keep', 'Keep', 'Every axiom is held in memory.'))
        code = class_code(k)
        if code:
            parts.append(code_box(code, open_=True, title='The code'))
        parts.append('<p class="todo">The page of this axiom is not written yet.</p>')
    return '<div class="ax" style="--h:%d" id="%s">%s</div>' % (hue, k, ''.join(parts))


def block_box(c, k):
    r = c.blocks[k]
    path = c.page('%s-%s.md' % (r['layer'], k))
    sm = '<summary><b>%s</b> <small>%s · level %d</small> <span class="kd kd-%s">%s</span></summary>' % (
        esc(r['name']), k, c.levels.get(k, 0), r['keep'].lower(), r['keep'])
    parts = []
    if path:
        s = split_sections(path)
        if s.get('The pressure'):
            parts.append('<p class="sub">The pressure</p>' + md(c, s['The pressure']))
        if s.get('The block'):
            parts.append(tag('logic', 'The block', md(c, s['The block'])))
        for lab, txt in labelled(s.get('Logic, Fact and Story', ''), ['Logic', 'Fact', 'Story']):
            parts.append(tag(lab.lower(), lab, md(c, txt)))
        parts.append(fact_lines(c, k))
        parts.append(keep_box(c, r))
        for h in ('In numbers', 'In code', 'On the shelf'):
            if s.get(h):
                parts.append('<p class="sub">%s</p>%s' % (h, md(c, s[h])))
        if s.get('Referee'):
            parts.append('<p class="ref"><b>Referee.</b> %s</p>' % inline(c, s['Referee']))
    else:
        parts.append('<p class="sub">The pressure</p><p>%s</p>' % inline(c, r['note']))
        parts.append(fact_lines(c, k))
        parts.append(keep_box(c, r))
        code = class_code(k)
        if code:
            parts.append(code_box(code, title='The code'))
        parts.append('<p class="todo">The page of this block is not written yet.</p>')
    parts.append('<p class="needs"><b>Needs.</b> %s</p>' % (
        ', '.join(need_link(c, x) for x in d.split_list(r['needs'])) or 'nothing'))
    if r['shelf']:
        parts.append('<p class="see"><b>Shelf.</b> %s</p>' % esc(r['shelf']))
    if r['see_also']:
        parts.append('<p class="see">See also (AWS Atlas): %s</p>' % esc(r['see_also'].replace('|', ', ')))
    parts.append(stand_box(c, k))
    return '<details class="bk" id="%s">%s<div class="bb">%s</div></details>' % (k, sm, ''.join(parts))


def problem_box(c, r, key, page_name):
    pid = r[key]
    path = c.page(page_name % pid)
    stands = sorted(b for b, ps in c.placed.items() if pid in ps)
    parts = []
    if path:
        for h, txt in split_sections(path).items():
            parts.append('<p class="sub">%s</p>%s' % (esc(h), md(c, txt)))
    else:
        parts.append('<p>%s</p>' % inline(c, r['prompt']))
    if stands:
        parts.append('<p class="needs"><b>Stands on.</b> %s</p>' % ', '.join(need_link(c, b) for b in stands))
    kind = r.get('kind') or 'design'
    return '<details class="pr" id="%s"><summary><b>%s</b> <small>%s · %s</small></summary><div class="bb">%s</div></details>' % (
        pid, esc(r['title']), pid, esc(kind), ''.join(parts))


def drills_table(c):
    head = '<tr><td><b>Drill</b></td><td><b>Givens</b></td><td><b>Sum</b></td><td><b>Answer</b></td><td><b>On</b></td></tr>'
    body = ''.join('<tr id="%s"><td>%s %s</td><td><code>%s</code></td><td><code>%s</code></td><td>%s %s</td><td>%s</td></tr>' % (
        r['drill_id'], r['drill_id'], esc(r['title']), esc(r['givens'].replace(';', '; ')), esc(r['expr']),
        esc(r['answer']), esc(r['unit']), need_link(c, r['about']) if r['about'] else '') for r in c.drills)
    return '<div class="tw"><table>%s%s</table></div>' % (head, body)


def section(sid, title, inner):
    return ('<section id="%s"><h2>%s</h2><p class="tools"><button type="button" data-a="1" data-s="%s">Expand all</button> '
            '<button type="button" data-a="0" data-s="%s">Collapse all</button></p>%s</section>') % (sid, title, sid, sid, inner)


# ------------------------------------------------------------------ the edition

def build(version, when, text_dir=None):
    c = Ctx(text_dir or (d.ROOT / 'text'))
    toc, out = [], []

    keep = ''.join('<p><b>Layer %d.</b> %s</p>' % (n, ', '.join(
        '<a href="#%s">%s</a>' % (k, esc(c.blocks[k]['name'])) for k in c.ordered_blocks(n)
        if c.blocks[k]['keep'] == 'KEEP') or 'none') for n in range(1, 11))
    toc.append('<li><a href="#memory">The memory list</a></li>')
    out.append(section('memory', 'The memory list', '<details open><summary>Keep these in memory</summary>'
                       '<p>All %d axioms, and these blocks. Everything else can be derived from what it stands on.</p>%s'
                       '</details>' % (len(c.ax), keep)))

    toc.append('<li><a href="#l0">Layer 0 · Axioms</a><ul>%s</ul></li>' % ''.join(
        '<li><a href="#%s">%s</a></li>' % (k, esc(a['name'])) for k, a in c.ax.items()))
    intro = '<p>%s</p>' % inline(c, c.layers.get(0, {}).get('opens_with', ''))
    out.append(section('l0', 'Layer 0 · Axioms',
                       intro + ''.join(axiom_box(c, k, a, i) for i, (k, a) in enumerate(c.ax.items()))))

    for n in range(1, 11):
        ly = c.layers.get(n, {})
        ids = c.ordered_blocks(n)
        toc.append('<li><a href="#l%d">Layer %d · %s</a><ul>%s</ul></li>' % (n, n, esc(ly.get('name', '')), ''.join(
            '<li><a href="#%s">%s</a></li>' % (k, esc(c.blocks[k]['name'])) for k in ids)))
        inner = '<p><b>What broke below.</b> %s</p>' % inline(c, ly.get('breaks_below', ''))
        chapter = c.page('%d-chapter.md' % n)
        if chapter:
            inner += md(c, '\n'.join(ln for ln in chapter.read_text(encoding='utf-8').splitlines()[1:]
                                     if not ln.startswith('# ')))
        inner += ''.join(block_box(c, k) for k in ids)
        out.append(section('l%d' % n, 'Layer %d · %s' % (n, esc(ly.get('name', ''))), inner))

    if c.problems or c.designs:
        toc.append('<li><a href="#problems">Problems and designs</a></li>')
        inner = ''.join(problem_box(c, r, 'problem_id', 'problem-%s.md') for r in c.problems)
        inner += ''.join(problem_box(c, r, 'design_id', 'design-%s.md') for r in c.designs)
        out.append(section('problems', 'Problems and designs', inner))
    if c.drills:
        toc.append('<li><a href="#drills">Drills</a></li>')
        out.append(section('drills', 'Drills', '<p>The checker recomputes every sum.</p>'
                           '<details open><summary>All %d drills</summary>%s</details>' % (len(c.drills), drills_table(c))))
    ok = [r for r in c.facts if r['status'] == 'ok']
    toc.append('<li><a href="#facts">Dated Facts</a></li>')
    rows = ''.join('<tr><td>%s</td><td>%s</td><td>%s</td><td>%s</td></tr>' % (
        r['fact_id'], inline(c, r['claim']), r['as_of'], r['recheck']) for r in ok)
    out.append(section('facts', 'Dated Facts', '<p>A Fact is bound to a date and is read again by its recheck date.</p>'
                       '<details><summary>All %d Facts</summary><div class="tw"><table><tr><td><b>Fact</b></td>'
                       '<td><b>Claim</b></td><td><b>As of</b></td><td><b>Recheck</b></td></tr>%s</table></div></details>'
                       % (len(ok), rows)))
    read = [r for r in c.sources.values() if r['checked'] == 'yes']
    toc.append('<li><a href="#sources">Sources</a></li>')
    out.append(section('sources', 'Sources', '<details><summary>%d sources read</summary><ul>%s</ul></details>' % (
        len(read), ''.join('<li>%s, %s, %s <small>(%s)</small></li>' % (
            esc(r['title']), esc(r['by']), esc(r['year']), esc(r['kind'])) for r in read))))

    head = HEAD % {'ver': version, 'when': when, 'na': len(c.ax), 'nb': len(c.blocks), 'toc': ''.join(toc)}
    return ('<!-- V%d · %s CST -->\n<!DOCTYPE html><html lang="en"><head><meta charset="utf-8">'
            '<meta name="viewport" content="width=device-width, initial-scale=1"><title>Gen AI Atlas V%d</title>'
            '<style>%s</style></head><body><nav id="top"><a href="#toc">Contents</a> <a href="#memory">Keep</a> '
            '<a href="#l0">0</a> %s</nav><main>%s%s</main><script>%s</script></body></html>\n') % (
        version, when, version, CSS, ' '.join('<a href="#l%d">%d</a>' % (n, n) for n in range(1, 11)),
        head, ''.join(out), JS)


HEAD = ('<h1>Gen AI Atlas</h1><p>Reading edition, version %(ver)d, %(when)s CST. %(na)d axioms and %(nb)d blocks.</p>'
        '<p class="legend"><span class="tag t-logic">Logic</span> is true anywhere, and a program checks it. '
        '<span class="tag t-fact">Fact</span> is bound to a model, a library or a date, and carries the date it was read. '
        '<span class="tag t-story">Story</span> says how people came to need the idea, labelled documented, independent, '
        'folklore or unknown. <span class="tag t-keep">Keep</span> means hold it in memory; '
        '<span class="tag t-derive">Derive</span> means work it out again from what it stands on.</p>'
        '<p class="tools"><button type="button" data-a="1">Expand all</button> '
        '<button type="button" data-a="0">Collapse all</button></p>'
        '<details class="toc" id="toc"><summary>Contents</summary><ol>%(toc)s</ol></details>')

CSS = ('*{box-sizing:border-box}html{-webkit-text-size-adjust:100%}'
       'body{margin:0;font:16px/1.5 system-ui,sans-serif;color:#14181f;background:#fff;overflow-wrap:anywhere;'
       'word-break:break-word}'
       'nav{position:sticky;top:0;z-index:2;background:#eef2f7;padding:.45rem .6rem;display:flex;flex-wrap:wrap;gap:.7rem;'
       'border-bottom:1px solid #c9d4e3}nav a{font-weight:600}'
       'main{width:100%;padding:.4rem .6rem 3rem}a{color:#1f4f9e}h1{margin:.5rem 0}'
       'h2{border-bottom:3px solid #2a5db0;margin-top:1.6rem}small{color:#5a6472;font-weight:400}h4{margin:.6rem 0 .2rem}'
       '.toc{border:1px solid #c9d4e3;border-radius:.5rem;padding:.4rem .7rem;margin:.6rem 0}'
       '.toc>summary{font-weight:700;cursor:pointer}.toc ol{padding-left:1.3rem;margin:.3rem 0}'
       '.toc ul{padding-left:1rem;font-size:14px}.toc li{margin:.15rem 0}'
       '.ax{border-left:6px solid hsl(var(--h) 55% 45%);background:hsl(var(--h) 70% 97%);padding:.2rem .6rem;'
       'margin:.7rem 0;border-radius:.3rem}.ax h3{margin:.3rem 0}'
       '.bk,.pr{border:1px solid #c9d4e3;border-radius:.45rem;padding:.3rem .6rem;margin:.45rem 0}'
       '.bk>summary,.pr>summary{cursor:pointer}.bb{padding:.2rem 0}'
       '.tag{display:inline-block;font:700 12px/1.6 system-ui,sans-serif;padding:0 .4rem;border-radius:.3rem;border:1px solid}'
       '.logic,.fact,.story,.keep,.derive{border-left:5px solid;border-radius:.3rem;padding:.25rem .55rem;margin:.4rem 0}'
       '.logic{background:#e9f1fd;border-color:#3f78c8}.logic .tag,.t-logic{background:#d6e5fb;border-color:#3f78c8;color:#163050}'
       '.fact{background:#fff4d6;border-color:#c99a1c}.fact .tag,.t-fact{background:#ffe9ad;border-color:#c99a1c;color:#4d3800}'
       '.story{background:#f2ebfc;border-color:#8a66c7}.story .tag,.t-story{background:#e4d7f8;border-color:#8a66c7;color:#3d2468}'
       '.keep{background:#e7f6ea;border-color:#3d9a56}.keep .tag,.t-keep{background:#cdeed5;border-color:#3d9a56;color:#174a24}'
       '.derive{background:#f1f2f4;border-color:#8a929e}.derive .tag,.t-derive{background:#e1e4e8;border-color:#8a929e;'
       'color:#2e333a}'
       '.logic>p,.fact>p,.story>p,.keep>p,.derive>p{margin:.25rem 0}'
       '.kd{font:700 11px/1.6 system-ui,sans-serif;padding:0 .35rem;border-radius:.3rem}'
       '.kd-keep{background:#cdeed5;color:#174a24}.kd-derive{background:#e1e4e8;color:#2e333a}'
       '.lab{font:700 11px/1.5 system-ui,sans-serif;padding:0 .35rem;border-radius:.3rem;background:#fff;border:1px solid #8a66c7}'
       '.src{color:#5a6472;font-size:14px}.sub{font-weight:700;margin:.6rem 0 .1rem}.todo{color:#5a6472;font-style:italic}'
       '.needs,.see,.ref{margin:.3rem 0}.see,.ext{color:#5a6472}'
       '.stand{background:#f6f8fb;border:1px dashed #9fb0c8;border-radius:.35rem;padding:.25rem .55rem;margin:.5rem 0}'
       '.stand>summary,.code>summary{cursor:pointer}.code{margin:.4rem 0}.code>summary{color:#1f4f9e}'
       '.ct{margin:.4rem 0 .1rem;font-weight:700}'
       '.cd{border:1px solid #c9d4e3;border-radius:.3rem;margin:.3rem 0;background:#f6f8fb}.cd button{float:right;margin:.25rem}'
       'pre{margin:0;padding:.5rem;white-space:pre-wrap;overflow-wrap:anywhere;font:13px/1.4 ui-monospace,monospace}'
       'code{font:14px ui-monospace,monospace;overflow-wrap:anywhere}pre code{font-size:13px}'
       '.tw{overflow-x:auto;max-width:100%}table{border-collapse:collapse}'
       'td{border:1px solid #c9d4e3;padding:.2rem .4rem;vertical-align:top;font-size:14px}'
       'button{font:inherit;padding:.25rem .7rem;border:1px solid #9fb0c8;border-radius:.3rem;background:#fff;color:#14181f}'
       '.tools{margin:.3rem 0}ul{padding-left:1.2rem}')

JS = ("(function(){"
      "function openUp(el){while(el){if(el.tagName==='DETAILS')el.open=true;el=el.parentElement}}"
      "function copy(b){var x=b.parentNode.querySelector('pre').textContent;"
      "function done(ok){b.textContent=ok?'Copied':'Copy failed';setTimeout(function(){b.textContent='Copy'},1500)}"
      "function old(){var t=document.createElement('textarea');t.value=x;t.style.position='fixed';t.style.top='0';"
      "t.style.opacity='0';document.body.appendChild(t);t.select();var ok=false;try{ok=document.execCommand('copy')}catch(e){}"
      "document.body.removeChild(t);done(ok)}"
      "if(navigator.clipboard&&window.isSecureContext){navigator.clipboard.writeText(x).then(function(){done(true)},old)}"
      "else{old()}}"
      "document.addEventListener('click',function(e){var t=e.target;if(!t||!t.closest)return;var b=t.closest('button');"
      "if(b&&b.classList.contains('cp')){copy(b);return}"
      "if(b&&b.dataset.a){var root=b.dataset.s?document.getElementById(b.dataset.s):document;if(!root)return;"
      "var ds=root.querySelectorAll('details');for(var i=0;i<ds.length;i++){ds[i].open=b.dataset.a==='1'}return}"
      "var a=t.closest('a[href^=\"#\"]');if(a){var el=document.getElementById(a.getAttribute('href').slice(1));"
      "if(el){openUp(el);if(el.tagName==='DETAILS')el.open=true}}});"
      "if(location.hash.length>1){var h=document.getElementById(decodeURIComponent(location.hash.slice(1)));"
      "if(h){openUp(h);h.scrollIntoView()}}"
      "})();")


def write(out=None, text_dir=None):
    when = d.now().strftime('%Y-%m-%d %H:%M')
    if out:
        path, version = pathlib.Path(out), 1
    else:
        folder = d.ROOT / 'build'
        folder.mkdir(exist_ok=True)
        version = 1 + max([int(m.group(1)) for p in folder.glob(NAME + '_*_V*.html')
                           for m in [re.search(r'_V(\d+)\.html$', p.name)] if m] or [0])
        path = folder / ('%s_%s_V%d.html' % (NAME, when[:10], version))
    text = build(version, when, text_dir)
    path.write_text(text, encoding='utf-8')
    return path, text


# ------------------------------------------------------------------ the tests

def fixture_pages(folder):
    """Template-shaped sample pages for the first axiom, the first block of layer 1, its chapter and the first
    problem, so that the tests exercise every renderer before the real pages exist. They live only in a temporary
    folder; the words are placeholders, never content."""
    folder = pathlib.Path(folder)
    c = Ctx(folder)
    ax_id = next(iter(c.ax))
    bk_id = c.ordered_blocks(1)[0]
    src = next(iter(c.sources))
    stamp = '<!-- V1 · 2000-01-01 00:00 CST -->'
    long_word = 'averyveryverylongidentifierwithnobreakpoints' * 6
    (folder / ('0-%s.md' % ax_id)).write_text('\n'.join([
        stamp, '# %s · Fixture axiom' % ax_id, '', 'Axiom · family accounting · keep or derive: KEEP', '',
        '## The statement', '', 'A fixture statement with `x = a·b` and a long word %s.' % long_word, '',
        '## Why it needs nothing earlier', '', 'Fixture.', '', '## The proof or the check', '', 'Fixture proof.', '',
        '## Story', '', '[label: documented] A fixture story. [src: %s]' % src, '',
        '## The code', '', '```java', 'public final class Fixture { static int f() { return 1; } // %s' % long_word, '}',
        '```', '', '## Referee', '', '`AxFixture`: fixture.']), encoding='utf-8')
    (folder / ('1-%s.md' % bk_id)).write_text('\n'.join([
        stamp, '# %s · Fixture block' % bk_id, '', 'Layer 1 · level 1 · keep or derive: DERIVE', '',
        '## The pressure', '', 'Fixture pressure.', '', '## The block', '', '**Picture.** A fixture.', '',
        '**Rule.** `y = x` fixture.', '', '**Cost.** none.', '', '**Breaks when.** never.', '', '**Unlocks.** none.', '',
        '## Logic, Fact and Story', '', '**Logic** Fixture logic.', '', '**Fact** none.', '',
        '**Story** [label: unknown] Fixture story.', '', '## In numbers', '', 'Fixture numbers.', '',
        '| a | b | c | d | e | f | g | h |', '|---|---|---|---|---|---|---|---|',
        '| %s | 2 | 3 | 4 | 5 | 6 | 7 | 8 |' % long_word, '', '## In code', '', 'Uses: none', '', '```java',
        'class Fixture {}', '```', '', '## On the shelf', '', 'no NumPy or PyTorch name', '', '## Referee', '',
        'none: cited']), encoding='utf-8')
    (folder / '1-chapter.md').write_text('%s\n# Layer 1 · Fixture\n\nA fixture chapter naming %s.\n' % (stamp, bk_id),
                                         encoding='utf-8')
    if c.problems:
        pid = c.problems[0]['problem_id']
        (folder / ('problem-%s.md' % pid)).write_text('\n'.join([
            stamp, '# %s · Fixture' % pid, '', '## The ask', '', 'Fixture.', '', '## The walk', '', 'Fixture.', '',
            '## The answer', '', '```java', 'import atlas.*;', 'class P {}', '```']), encoding='utf-8')
    return ax_id, bk_id


def structure_problems(text, fixture=False):
    """What breaks METHOD 9 that can be seen in the file itself."""
    bad = []
    if len(re.findall(r'<script\b', text, re.I)) != 1:
        bad.append('there is not exactly one script')
    if re.search(r'https?://|\bwww\.|<link\b|\bsrc\s*=|url\(|@import', text, re.I):
        bad.append('a web address, a link element, a src attribute or a CSS url')
    if '<meta name="viewport" content="width=device-width, initial-scale=1">' not in text:
        bad.append('no phone viewport line')
    if not re.match(r'<!-- V\d+ · \d{4}-\d{2}-\d{2} \d{2}:\d{2} CST -->\n<!DOCTYPE html>', text):
        bad.append('the file does not start with its version and time, then the doctype')
    ids = re.findall(r'\bid="([^"]+)"', text)
    seen, dup = set(), set()
    for i in ids:
        (dup if i in seen else seen).add(i)
    if dup:
        bad.append('ids used twice: ' + ', '.join(sorted(dup)[:8]))
    hrefs = re.findall(r'href="([^"]*)"', text)
    if any(not h.startswith('#') for h in hrefs):
        bad.append('a link that leaves the file')
    lost = sorted({h[1:] for h in hrefs if h.startswith('#') and h[1:] not in seen})
    if lost:
        bad.append('links with no target: ' + ', '.join(lost[:8]))
    toc = re.search(r'<details class="toc" id="toc">(.*?)</details>', text, re.S)
    if not toc:
        bad.append('no contents list')
    else:
        linked = set(re.findall(r'href="#([^"]+)"', toc.group(1)))
        ax, blocks, _ = gencheck.load_all()
        miss = sorted((set(ax) | set(blocks)) - linked)
        if miss:
            bad.append('the contents list misses: ' + ', '.join(miss[:8]))
    if 'href="#toc"' not in text.split('<main>')[0]:
        bad.append('the top bar has no one-tap link to the contents')
    for cls in COLOURS:
        if not re.search(r'\.%s\{background:' % cls, text):
            bad.append('no colour for ' + cls)
    nb, ns = text.count('<details class="bk"'), text.count('<details class="stand">')
    if nb != ns:
        bad.append('%d blocks but %d problems boxes' % (nb, ns))
    for part in text.split('<details class="bk"')[1:]:
        if '<details class="stand">' not in part.split('</section>')[0]:
            bad.append('a block whose problems box is not inside it')
            break
    if text.count('class="cd"') != text.count('class="cp"'):
        bad.append('a code box without a Copy button')
    for sid in re.findall(r'<section id="([^"]+)">', text):
        if 'data-a="1" data-s="%s"' % sid not in text or 'data-a="0" data-s="%s"' % sid not in text:
            bad.append('section %s lacks Expand all or Collapse all' % sid)
    if text.count('<table') != text.count('<div class="tw"><table'):
        bad.append('a table outside a sideways scroller')
    css = re.search(r'<style>(.*?)</style>', text, re.S).group(1)
    wide = [w for w in re.findall(r'width:\s*(\d+)px', css) if int(w) > PHONE_WIDTH - 40]
    if wide:
        bad.append('a fixed width wider than the phone: %spx' % wide[0])
    if fixture:
        for cls in COLOURS:
            if '<div class="%s">' % cls not in text:
                bad.append('the fixture edition shows no %s box' % cls)
        if 'class="codeopen"' not in text:
            bad.append('the fixture axiom code is not shown open')
        if '<details class="code">' not in text:
            bad.append('the fixture block code is not in a box that opens')
        if 'class="lab lab-documented"' not in text or 'class="src">Source:' not in text:
            bad.append('the fixture Story label or source is not shown')
        if re.search(r'\[src:|\[label:', text):
            bad.append('a raw [src: or [label: mark is left in the text')
    return bad


def script_of(text):
    m = re.search(r'<script>(.*?)</script>', text, re.S)
    return m.group(1) if m else ''


def syntax_check(text):
    node = shutil.which('node')
    if not node:
        return False, 'FAIL script syntax: node is not installed, so the script was not checked'
    with tempfile.TemporaryDirectory() as tmp:
        p = pathlib.Path(tmp) / 'edition.js'
        p.write_text(script_of(text), encoding='utf-8')
        r = subprocess.run([node, '--check', str(p)], capture_output=True, text=True, timeout=60)
        if r.returncode:
            return False, 'FAIL script syntax: ' + error_line(r.stderr)
        # Then run it once against a stub page, so that an error on load shows (the phone test is the real one).
        stub = pathlib.Path(tmp) / 'run.js'
        stub.write_text("var calls=[];global.window=global;global.isSecureContext=false;global.navigator={};"
                        "global.location={hash:''};global.document={addEventListener:function(n,f){calls.push(n)},"
                        "getElementById:function(){return null},querySelectorAll:function(){return []}};"
                        "require(%s);if(calls.indexOf('click')<0){throw new Error('no click handler was set')}"
                        % json.dumps(str(p)), encoding='utf-8')
        r = subprocess.run([node, str(stub)], capture_output=True, text=True, timeout=60)
        if r.returncode:
            return False, 'FAIL script run on a stub page: ' + error_line(r.stderr)
    return True, 'OK script syntax (node --check) and a run on a stub page'


def error_line(err):
    lines = [ln.strip() for ln in err.strip().splitlines() if ln.strip()]
    hits = [ln for ln in lines if re.match(r'^\w*Error\b', ln)]
    return (hits or lines or ['node said no'])[0][:200]


BROWSERS = ('chromium', 'chromium-browser', 'google-chrome', 'google-chrome-stable', 'chrome', 'microsoft-edge')

# The phone probe is added inside the one script of a temporary copy, so the copy still has one script.
PROBE_HEAD = "window.__err=[];window.addEventListener('error',function(e){window.__err.push(String(e.message))});"
PROBE_TAIL = ("window.addEventListener('load',function(){var r={};try{"
              "var a=document.querySelector('#toc a[href^=\"#B-\"]');var id=a?a.getAttribute('href').slice(1):'';"
              "if(a)a.click();var el=id?document.getElementById(id):null;r.tap=!!(el&&el.open);"
              "var ds=document.querySelectorAll('details');for(var i=0;i<ds.length;i++)ds[i].open=true;"
              "var w=document.documentElement.clientWidth;r.width=w;r.scroll=document.documentElement.scrollWidth;"
              "var wide=[];var all=document.body.getElementsByTagName('*');for(var j=0;j<all.length;j++){"
              "var bx=all[j].getBoundingClientRect();if(bx.right>w+1&&!all[j].closest('.tw')){"
              "wide.push(all[j].tagName+'.'+all[j].className);if(wide.length>5)break}}r.wide=wide}"
              "catch(x){window.__err.push(String(x))}"
              "r.err=window.__err;var p=document.createElement('pre');p.id='probe';p.textContent=JSON.stringify(r);"
              "document.body.appendChild(p)});")


def find_browser():
    env = os.environ.get('CHROME')
    if env and pathlib.Path(env).exists():
        return env
    for name in BROWSERS:
        p = shutil.which(name)
        if p:
            return p
    return None


def phone_test(text):
    browser = find_browser()
    if not browser:
        return False, ('FAIL phone test: no headless Chrome or Chromium is installed here (looked for %s and $CHROME), '
                       'so the test at %d pixels did not run' % (', '.join(BROWSERS), PHONE_WIDTH))
    probe = text.replace('<script>', '<script>' + PROBE_HEAD, 1).replace('</script>', PROBE_TAIL + '</script>', 1)
    with tempfile.TemporaryDirectory() as tmp:
        page = pathlib.Path(tmp) / 'edition.html'
        page.write_text(probe, encoding='utf-8')
        args = [browser, '--headless=new', '--disable-gpu', '--no-first-run', '--no-default-browser-check',
                '--user-data-dir=' + str(pathlib.Path(tmp) / 'profile'),
                '--window-size=%d,%d' % (PHONE_WIDTH, PHONE_HEIGHT), '--virtual-time-budget=8000', '--dump-dom',
                page.as_uri()]
        if hasattr(os, 'geteuid') and os.geteuid() == 0:
            args.insert(1, '--no-sandbox')
        try:
            r = subprocess.run(args, capture_output=True, text=True, timeout=180)
        except subprocess.TimeoutExpired:
            return False, 'FAIL phone test: the browser did not finish in 180 seconds'
    m = re.search(r'<pre id="probe">(.*?)</pre>', r.stdout, re.S)
    if not m:
        return False, 'FAIL phone test: the browser printed no result (exit %d)' % r.returncode
    res = json.loads(html.unescape(m.group(1)))
    bad = []
    if res.get('err'):
        bad.append('script errors: ' + '; '.join(res['err'][:3]))
    if res.get('scroll', 0) > res.get('width', 0):
        bad.append('sideways overflow: %s wide in a %s window' % (res.get('scroll'), res.get('width')))
    if res.get('wide'):
        bad.append('too wide: ' + ', '.join(res['wide']))
    if not res.get('tap'):
        bad.append('a contents link did not open its block')
    if bad:
        return False, 'FAIL phone test: ' + '; '.join(bad)
    return True, ('OK phone test at %s pixels (%s): no script error, no sideways overflow, a contents tap opens its block'
                  % (res.get('width'), pathlib.Path(browser).name))


def run_tests():
    results = []
    with tempfile.TemporaryDirectory() as tmp:
        _, real = write(pathlib.Path(tmp) / 'edition.html')
        fx = pathlib.Path(tmp) / 'text'
        fx.mkdir()
        fixture_pages(fx)
        _, fake = write(pathlib.Path(tmp) / 'fixture.html', text_dir=fx)
    for name, text, is_fx in (('edition', real, False), ('fixture edition', fake, True)):
        bad = structure_problems(text, fixture=is_fx)
        results.append((not bad, ('OK structure of the %s' % name) if not bad else
                        'FAIL structure of the %s: %s' % (name, '; '.join(bad))))
    results.append(syntax_check(real))
    results.append(phone_test(fake))
    for _, line in results:
        print(line)
    failed = [line for ok, line in results if not ok]
    if failed:
        print('EDITION TESTS FAILED (%d of %d): %s' % (len(failed), len(results), failed[0][:200]))
        return 1
    print('EDITION TESTS PASSED (%d of %d)' % (len(results), len(results)))
    return 0


def main(argv):
    ap = argparse.ArgumentParser()
    ap.add_argument('what', nargs='?', default='build', choices=['build', 'test'])
    ap.add_argument('--out')
    a = ap.parse_args(argv)
    if a.what == 'test':
        return run_tests()
    path, text = write(a.out)
    bad = structure_problems(text)
    for b in bad:
        print('PROBLEM ' + b)
    print('wrote %s (%d KB)%s' % (path if a.out else 'build/' + path.name, len(text.encode()) // 1024,
                                  '' if not bad else ' with %d problems' % len(bad)))
    return 1 if bad else 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
