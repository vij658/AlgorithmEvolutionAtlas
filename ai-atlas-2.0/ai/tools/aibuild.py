# V3 · 2026-12-23 14:21 CST
"""aibuild.py: the reading edition of the AI Atlas, one self-contained HTML file for a phone (METHOD section 9).

  python3 -I tools/aibuild.py                write build/ai-atlas-reading-edition_<date>_V<n>.html (n counts up)
  python3 -I tools/aibuild.py --out FILE     write FILE instead (no version counting)
  python3 -I tools/aibuild.py test           the edition tests (tools/aibuild_test.py): structure, Markdown,
                                             and the headless Chrome phone test at 430 pixels

What is in the file: a contents list that works with one tap; the memory list (KEEP); layer 0 with each axiom in its
own light colour and its code open; layers 1 to 10 with the layer-opening chapter and every block in order of need,
each with its page when one exists, its code in a box that opens, and a box of the problems that stand on it; the
problems, drills and designs; the curriculum lens; the facts and the sources (titles only: no web address). Logic,
Fact, Story and Keep each have their own colour. "Expand all" and "Collapse all" sit on every section. No CDN, no web
address, exactly one script, full width. The builder reads; it never changes a page or a table.
"""
import argparse
import html
import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import aidata as d  # noqa: E402

esc = html.escape
FENCE = re.compile(r'^\s*(```+|~~~+)\s*([A-Za-z0-9_+-]*)\s*$')
ID_RE = re.compile(r'(?<![\w#-])(A-[a-z0-9]+(?:-[a-z0-9]+)*|B-[a-z0-9]+(?:-[a-z0-9]+)*|(?:PR|DR|DS|F)-[A-Z0-9]+-\d{3}|src-[a-z0-9]+(?:-[a-z0-9]+)*)(?![\w-])')
URL_RE = re.compile(r'\b(?:https?|ftp)://[^\s<>()]+|\bwww\.[a-z0-9-]+\.[^\s<>()]+', re.I)
LABELS = ('documented', 'independent', 'folklore', 'unknown')
PART_CLASS = {'logic': 'logic', 'fact': 'fact', 'story': 'story', 'keep': 'keep', 'keep or derive': 'keep'}


# ------------------------------------------------------------------ the tables and the pages

class Atlas:
    """Everything the edition shows, read from one root folder (ai-atlas-2.0/ai, or a test copy)."""

    def __init__(self, root):
        self.root = pathlib.Path(root)
        data = self.root / 'data'
        rows = lambda name: d.rows(name, folder=data)  # noqa: E731
        self.ax = {r['axiom_id']: r for r in rows('axioms.csv')}
        self.blocks = {r['block_id']: r for r in rows('blocks.csv')}
        self.layers = {}
        for r in rows('layers.csv'):
            try:
                self.layers[int(r['layer'])] = r
            except ValueError:
                pass
        self.problems = {r['problem_id']: r for r in rows('problems.csv')}
        self.drills = {r['drill_id']: r for r in rows('drills.csv')}
        self.designs = {r['design_id']: r for r in rows('designs.csv')}
        self.sources = {r['source_id']: r for r in rows('sources.csv')}
        self.facts = {r['fact_id']: r for r in rows('facts.csv')}
        self.courses = rows('courses.csv')
        self.placed = {}
        for r in rows('placements.csv'):
            self.placed.setdefault(r['block_id'], []).append(r['problem_id'])
        self.about = {}
        for r in self.facts.values():
            if r.get('status') == 'ok' and r.get('about'):
                self.about.setdefault(r['about'], []).append(r)
        self.level = self._levels()
        self.unlocks = {}
        for b, r in self.blocks.items():
            for n in d.split_list(r['needs']):
                self.unlocks.setdefault(n, []).append(b)
        self.classes = {d.class_name(k): k for k in list(self.ax) + list(self.blocks)}
        self.anchors = set(self.ax) | set(self.blocks) | set(self.problems) | set(self.drills) | set(self.designs) \
            | set(self.sources) | {f for f, r in self.facts.items() if r.get('status') == 'ok'}

    def _levels(self):
        memo, busy = {}, set()

        def lv(b):
            if b in memo:
                return memo[b]
            if b in busy:          # a cycle: the checker reports it; the edition only needs an order
                return 0
            busy.add(b)
            best = 0
            for n in d.split_list(self.blocks[b]['needs']):
                if n in self.blocks:
                    best = max(best, lv(n))
            busy.discard(b)
            memo[b] = best + 1
            return memo[b]
        for b in self.blocks:
            lv(b)
        return memo

    def layer_of(self, b):
        try:
            return int(self.blocks[b]['layer'])
        except (KeyError, ValueError):
            return None

    def text(self, name):
        p = self.root / 'text' / name
        return p.read_text(encoding='utf-8') if p.is_file() else None

    def java(self, folder, cls):
        p = self.root / folder / (cls + '.java')
        if not p.is_file():
            return None
        return '\n'.join(p.read_text(encoding='utf-8').splitlines()[1:]).strip('\n')

    def src_name(self, sid):
        s = self.sources.get(sid)
        if not s:
            return sid
        title = s.get('title', '').strip() or sid
        tail = ', '.join(x for x in (s.get('by', '').strip(), s.get('year', '').strip()) if x)
        return title + (' (%s)' % tail if tail else '')


def split_page(text):
    """(head before the first '## ', [(heading, body)]) of a page, without its stamp line and its '# ' title."""
    lines = text.splitlines()
    if lines and d.STAMP_RE.search(lines[0]):
        lines = lines[1:]
    head, secs, cur, fence = [], [], None, False
    for ln in lines:
        if FENCE.match(ln):
            fence = not fence
        if not fence and ln.startswith('## '):
            cur = [ln[3:].strip(), []]
            secs.append(cur)
        elif cur is None:
            head.append(ln)
        else:
            cur[1].append(ln)
    while head and not head[0].strip():
        head.pop(0)
    if head and head[0].startswith('# '):
        head = head[1:]
    return '\n'.join(head).strip(), [(h, '\n'.join(b).strip()) for h, b in secs]


# ------------------------------------------------------------------ Markdown: the part our pages use

class Md:
    """Headings, paragraphs, lists (bullet and numbered, with continuation lines), tables, block quotes, bold, italic,
    inline code, fenced code; plus the Atlas marks: [label: x], [src: ids], ids that link, and coloured Logic, Fact,
    Story and Keep paragraphs. Web addresses are dropped: the edition holds none."""

    def __init__(self, atlas=None):
        self.a = atlas

    def inline(self, s):
        keep = []

        def put(h):
            keep.append(h)
            return '\x00%d\x00' % (len(keep) - 1)

        def code_span(m):
            inner = m.group(1)
            k = self.a.classes.get(inner.strip()) if self.a else None
            if k and k in self.a.anchors:
                return put('<a class="cl" href="#%s"><code>%s</code></a>' % (k, esc(inner)))
            return put('<code>%s</code>' % esc(inner))
        s = s.replace('\x00', '')
        s = re.sub(r'`([^`\n]+)`', code_span, s)
        s = re.sub(r'!\[([^\]]*)\]\([^)]*\)', lambda m: m.group(1), s)          # a picture becomes its words
        s = re.sub(r'\[([^\]]+)\]\((?:[^)]*)\)', lambda m: m.group(1), s)       # a link becomes its words
        s = URL_RE.sub(lambda m: put('<span class="nourl">(address in the sources)</span>'), s)
        s = re.sub(r'\[label: (%s)\]' % '|'.join(LABELS),
                   lambda m: put('<span class="lab lab-%s">%s</span>' % (m.group(1), m.group(1))), s)

        def src(m):
            ids = [x.strip() for x in re.split(r'[,;|]', m.group(1)) if x.strip()]
            parts = []
            for i in ids:
                if self.a and i in self.a.sources:
                    parts.append('<a href="#%s">%s</a>' % (esc(i), esc(self.a.src_name(i))))
                else:
                    parts.append(esc(i))
            return put('<span class="src">source: %s</span>' % '; '.join(parts))
        s = re.sub(r'\[src: ([^\]]+)\]', src, s)
        s = esc(s, quote=False)

        def idlink(m):
            k = m.group(1)
            if self.a and k in self.a.anchors:
                return put('<a href="#%s">%s</a>' % (k, k))
            return k
        s = ID_RE.sub(idlink, s)
        s = re.sub(r'\*\*(?=\S)(.+?)(?<=\S)\*\*', r'<b>\1</b>', s)
        s = re.sub(r'(?<![\w*])\*(?=[^\s*])([^*\n]+?)(?<=[^\s*])\*(?![\w*])', r'<i>\1</i>', s)
        for _ in range(3):                                   # pieces can hold pieces (a code span inside a link)
            s = re.sub(r'\x00(\d+)\x00', lambda m: keep[int(m.group(1))], s)
        return s

    def table(self, rows):
        cells = [[c.strip() for c in r.strip().strip('|').split('|')] for r in rows]
        is_rule = lambda r: any(r) and all(re.fullmatch(r':?-+:?', c) for c in r if c)  # noqa: E731
        head = None
        if len(cells) >= 2 and is_rule(cells[1]):
            head, body = cells[0], cells[2:]
        else:
            body = [r for r in cells if not is_rule(r)]
        out = '<div class="tw"><table>'
        if head:
            out += '<thead><tr>%s</tr></thead>' % ''.join('<th>%s</th>' % self.inline(c) for c in head)
        out += '<tbody>%s</tbody></table></div>' % ''.join(
            '<tr>%s</tr>' % ''.join('<td>%s</td>' % self.inline(c) for c in r) for r in body)
        return out

    def para(self, text, cls=''):
        m = re.match(r'^\*\*(Logic|Fact|Story|Keep or derive|Keep)\b[^*]*\*\*', text)
        if m and not cls:
            cls = PART_CLASS[m.group(1).lower()]
        return '<p%s>%s</p>' % (' class="%s"' % cls if cls else '', self.inline(text))

    def render(self, text, code_open=False, code_title='Code', base_cls=''):
        out, para, items, rows, quote = [], [], [], [], []
        kind = ['ul']
        code, lang = None, ''

        def flush():
            if para:
                out.append(self.para(' '.join(para), base_cls))
                para.clear()
            if items:
                out.append('<%s>%s</%s>' % (kind[0], ''.join('<li>%s</li>' % self.inline(x) for x in items), kind[0]))
                items.clear()
            if rows:
                out.append(self.table(rows))
                rows.clear()
            if quote:
                out.append('<blockquote>%s</blockquote>' % self.render('\n'.join(quote)))
                quote.clear()
        for ln in text.split('\n'):
            if code is not None:
                fm = FENCE.match(ln)
                if fm and not fm.group(2):
                    title = code_title if not lang or lang == 'java' else '%s (%s)' % (code_title, lang)
                    out.append(code_box(title, '\n'.join(code), code_open))
                    code = None
                else:
                    code.append(ln)
                continue
            fm = FENCE.match(ln)
            if fm:
                flush()
                code, lang = [], fm.group(2)
                continue
            st = ln.strip()
            hm = re.match(r'^(#{1,6})\s+(.*)$', st)
            om = re.match(r'^(\d+)[.)]\s+(.*)$', st)
            if hm:
                flush()
                level = min(6, len(hm.group(1)) + 2)
                out.append('<h%d>%s</h%d>' % (level, self.inline(hm.group(2).strip()), level))
            elif st.startswith('|'):
                if para or items or quote:
                    flush()
                rows.append(st)
            elif st.startswith('>'):
                if para or items or rows:
                    flush()
                quote.append(re.sub(r'^>\s?', '', st))
            elif re.match(r'^[-*+]\s+', st):
                if para or rows or quote or (items and kind[0] != 'ul'):
                    flush()
                kind[0] = 'ul'
                items.append(re.sub(r'^[-*+]\s+', '', st))
            elif om:
                if para or rows or quote or (items and kind[0] != 'ol'):
                    flush()
                kind[0] = 'ol'
                items.append(om.group(2))
            elif not st:
                flush()
            elif items and ln[:1] in (' ', '\t'):
                items[-1] += ' ' + st                                  # a continuation line of a list item
            else:
                if items or rows or quote:
                    flush()
                para.append(st)
        if code is not None:                                           # an unclosed fence still shows its code
            out.append(code_box(code_title, '\n'.join(code), code_open))
        flush()
        return ''.join(out)


def code_box(title, code, open_=False, ref=False):
    n = len(code.split('\n')) if code else 0
    head = '<span class="ct">%s</span> <small>%d lines</small>' % (esc(title), n)
    btn = '<button type="button" class="cp" aria-label="Copy the code">Copy</button>'
    if open_:
        return '<div class="cd open"><div class="cdh">%s%s</div><pre class="code">%s</pre></div>' % (head, btn, esc(code))
    return ('<details class="cd%s"><summary class="cdh">%s</summary><div class="cdb">%s<pre class="code">%s</pre></div></details>'
            % (' ref' if ref else '', head, btn, esc(code)))


def chip(text, cls=''):
    return '<span class="chip %s">%s</span>' % (cls, esc(text)) if text else ''


# ------------------------------------------------------------------ the parts of the edition

CTL = ('<p class="ctl"><button type="button" data-act="open">Expand all</button> '
       '<button type="button" data-act="close">Collapse all</button></p>')


def section(sid, title, body):
    return '<section id="%s" class="sec"><h2>%s</h2>%s%s</section>' % (sid, esc(title), CTL, body)


def hue(i):
    """A light colour per axiom: the golden angle spreads the hues so neighbours differ."""
    return int((i * 137.508 + 205) % 360)


def page_sections(a, md, secs, code_open, code_title):
    out = []
    for head, body in secs:
        if not body:
            continue
        h = head.lower()
        cls = 'story' if h == 'story' else 'keep' if h.startswith('keep') else ''
        out.append('<div class="ps ps-%s"><h4>%s</h4>%s</div>' % (
            re.sub(r'[^a-z0-9]+', '-', h).strip('-'), md.inline(head),
            md.render(body, code_open=code_open, code_title=code_title, base_cls=cls)))
    return ''.join(out)


def facts_box(a, md, k):
    return ''.join('<p class="fact"><span class="tag">Fact</span> %s <small>%s, as of %s; %s</small></p>' % (
        md.inline(r['claim']), '<a href="#%s">%s</a>' % (r['fact_id'], r['fact_id']), esc(r['as_of']),
        md.inline('[src: %s]' % r['source_id']) if r.get('source_id') else 'no source') for r in a.about.get(k, []))


META_RE = re.compile(r'^(Axiom · family [^\n]*|Layer \d+ · level \d+[^\n]*)$')


def page_meta(head):
    """(keep or derive from the page's meta line, the head without that line: the chips already show it)."""
    m = re.search(r'keep or derive: (KEEP|DERIVE)', head or '')
    rest = '\n'.join(ln for ln in (head or '').splitlines() if not META_RE.match(ln.strip())).strip()
    return (m.group(1) if m else ''), rest


def keep_chip(v):
    v = (v or '').strip().upper()
    return chip(v, 'kd-' + v.lower()) if v in ('KEEP', 'DERIVE') else ''


def problems_box(a, k):
    used = sorted(set(a.placed.get(k, [])))
    if not used:
        return ('<details class="pb"><summary>Problems that stand on it <small>0</small></summary>'
                '<p class="none">None placed yet.</p></details>')
    li = []
    for p in used:
        r = a.problems.get(p) or a.designs.get(p) or a.drills.get(p) or {}
        name = '<a href="#%s">%s</a>' % (p, p) if p in a.anchors else esc(p)
        li.append('<li>%s %s</li>' % (name, esc(r.get('title', ''))))
    return ('<details class="pb"><summary>Problems that stand on it <small>%d</small></summary><ul>%s</ul></details>'
            % (len(used), ''.join(li)))


def axiom_box(a, md, k, i):
    r = a.ax[k]
    cls = d.class_name(k)
    page = a.text('0-%s.md' % k)
    kind = r.get('kind', '')
    chips = [chip(kind, 'k-' + kind.lower()), chip(r.get('family', ''), 'fam'), chip('KEEP', 'kd-keep')]
    body = ['<p class="stmt %s">%s</p>' % ({'Logic': 'logic', 'Fact': 'fact'}.get(kind, ''), md.inline(r.get('statement', '')))]
    body.append(facts_box(a, md, k))
    in_page = False
    if page:
        head, secs = split_page(page)
        in_page = any(FENCE.match(ln) for _, b in secs for ln in b.splitlines())
        _, head = page_meta(head)
        if head:
            body.append('<div class="meta">%s</div>' % md.render(head))
        body.append(page_sections(a, md, secs, True, 'The code: ' + cls))
    else:
        body.append('<p class="todo">The page for this axiom is not written yet.</p>')
    code = a.java('code/atlas', cls)
    if code and not in_page:
        body.append(code_box('The code: %s' % cls, code, open_=True))
    ref = a.java('referee', d.referee_name(k))
    if ref:
        body.append(code_box('The referee: %s' % d.referee_name(k), ref, ref=True))
    return ('<article class="ax" id="%s" style="--h:%d"><h3><span class="nm">%s</span> <small>%s</small></h3>'
            '<p class="chips">%s</p>%s</article>' % (k, hue(i), esc(r.get('name', '')), k, ''.join(chips), ''.join(body)))


def block_box(a, md, k):
    r = a.blocks[k]
    cls = d.class_name(k)
    page = a.text('%s-%s.md' % (r['layer'], k))
    kd = page_meta(split_page(page)[0])[0] if page else ''
    chips = [chip('level %d' % a.level.get(k, 0), 'lv'), keep_chip(kd or r.get('keep')),
             chip('page' if page else 'no page yet', 'st-page' if page else 'st-none')]
    needs = ' · '.join('<a href="#%s">%s</a>' % (n, n) if n in a.anchors else esc(n) for n in d.split_list(r['needs'])) or 'nothing'
    unl = sorted(a.unlocks.get(k, []), key=lambda x: (a.layer_of(x) or 0, a.level.get(x, 0), x))
    body = ['<p class="built">Built from: %s</p>' % needs]
    if unl:
        body.append('<p class="built">Unlocks: %s</p>' % ' · '.join('<a href="#%s">%s</a>' % (x, x) for x in unl))
    body.append(facts_box(a, md, k))
    if page:
        head, secs = split_page(page)
        _, head = page_meta(head)
        if head:
            body.append('<div class="meta">%s</div>' % md.render(head))
        body.append(page_sections(a, md, secs, False, 'The code: ' + cls))
    else:
        body.append('<p class="note">%s</p>' % md.inline(r.get('note', '')))
        body.append('<p class="todo">The page for this block is not written yet.</p>')
        code = a.java('code/atlas', cls)
        if code:
            body.append(code_box('The code: %s' % cls, code))
    if r.get('shelf'):
        body.append('<p class="shelf"><span class="tag">On the shelf</span> %s</p>' % md.inline(r['shelf']))
    ref = a.java('referee', d.referee_name(k))
    if ref:
        body.append(code_box('The referee: %s' % d.referee_name(k), ref, ref=True))
    body.append(problems_box(a, k))
    return ('<details class="bk" id="%s"><summary><span class="tt"><b>%s</b> · %s</span> <span class="chips">%s</span></summary>'
            '<div class="bb">%s</div></details>' % (k, k, esc(r.get('name', '')), ''.join(chips), ''.join(body)))


def blocks_of(a, n):
    return sorted((k for k in a.blocks if a.layer_of(k) == n), key=lambda k: (a.level.get(k, 0), k))


def drill_value(r):
    try:
        v = d.safe_eval(r['expr'], d.parse_givens(r['givens']))
        return ('%.6g' % v) if isinstance(v, float) else str(v)
    except Exception:
        return None


def problems_part(a, md):
    out, stands = [], {}
    for b, ps in a.placed.items():
        for p in ps:
            stands.setdefault(p, []).append(b)

    def on(k):
        return ' · '.join('<a href="#%s">%s</a>' % (b, b) for b in sorted(stands.get(k, [])) if b in a.anchors)
    if a.problems:
        out.append('<h3>Problems</h3>')
    for k in sorted(a.problems):
        r = a.problems[k]
        page = a.text('problem-%s.md' % k)
        body = page_sections(a, md, split_page(page)[1], False, 'The Java') if page else '<p>%s</p>' % md.inline(r.get('prompt', ''))
        out.append('<details class="pr" id="%s"><summary><b>%s</b> · %s %s</summary>'
                   '<div class="bb"><p class="built">Stands on: %s</p>%s</div></details>' % (
                       k, k, esc(r.get('title', '')), chip(r.get('kind', ''), 'lv'), on(k) or 'no block yet', body))
    if a.drills:
        out.append('<h3>Drills</h3><p>Every drill is a sum that the checker recomputes from its givens.</p>')
    for k in sorted(a.drills):
        r = a.drills[k]
        v = drill_value(r)
        about = r.get('about', '')
        out.append('<details class="dr" id="%s"><summary><b>%s</b> · %s</summary><div class="bb">'
                   '<p>Given %s: <code>%s = %s %s</code></p><p class="logic"><span class="tag">Logic</span> recomputed here: %s</p>'
                   '<p class="built">About: %s</p></div></details>' % (
                       k, k, esc(r.get('title', '')), esc(r.get('givens', '').replace(';', '; ') or 'nothing'), esc(r.get('expr', '')),
                       esc(r.get('answer', '')), esc(r.get('unit', '')), esc(v) if v is not None else 'not computable here',
                       md.inline(about) if about else 'none'))
    if a.designs:
        out.append('<h3>Designs and cases</h3>')
    for k in sorted(a.designs):
        r = a.designs[k]
        page = a.text('design-%s.md' % k)
        body = page_sections(a, md, split_page(page)[1], False, 'The Java') if page else '<p>%s</p>' % md.inline(r.get('prompt', ''))
        out.append('<details class="ds" id="%s"><summary><b>%s</b> · %s</summary><div class="bb">%s%s</div></details>' % (
            k, k, esc(r.get('title', '')), '<p class="built">Stands on: %s</p>' % on(k) if on(k) else '', body))
    return ''.join(out) or '<p>No problems yet.</p>'


def courses_part(a, md):
    order, by = [], {}
    for r in a.courses:
        c = r.get('course_id', '')
        if c not in by:
            order.append(c)
            by[c] = []
        by[c].append(r)
    out = []
    for c in order:
        rs = by[c]
        li = []
        for r in rs:
            links = ' · '.join('<a href="#%s">%s</a>' % (x, x) if x in a.anchors else esc(x) for x in d.split_list(r.get('blocks', '')))
            li.append('<li>%s: %s</li>' % (esc(r.get('topic', '')), links or '<span class="gap">no block yet</span>'))
        out.append('<details class="co"><summary><b>%s</b> <small>%s · %d topics</small></summary><ul>%s</ul></details>' % (
            esc(rs[0].get('title', c)), esc(rs[0].get('kind', '')), len(rs), ''.join(li)))
    if not out:
        return '<p>No course rows yet.</p>'
    return ('<p>The courses of the degree, as the official pages list them, mapped to the blocks they need. The curriculum is '
            'a lens: it never sets the order of the tree.</p>' + ''.join(out))


def facts_part(a, md):
    ok = [r for _, r in sorted(a.facts.items()) if r.get('status') == 'ok']
    rows = ''.join('<p class="fact" id="%s"><span class="tag">Fact</span> <b>%s</b> %s <small>as of %s; read again by %s; %s</small></p>' % (
        r['fact_id'], r['fact_id'], md.inline(r['claim']), esc(r['as_of']), esc(r.get('recheck', '')),
        md.inline('[src: %s]' % r['source_id']) if r.get('source_id') else 'no source') for r in ok)
    src = ''.join('<li id="%s"><b>%s</b> %s <small>%s%s</small></li>' % (
        k, k, esc(a.src_name(k)), esc(r.get('kind', '')),
        (', read %s' % esc(r['as_of'])) if r.get('checked') == 'yes' and r.get('as_of') else ', listed, not read')
        for k, r in sorted(a.sources.items()))
    return ('<p>Facts change: each one carries the day it was read and the day it must be read again. The web addresses live '
            'in the sources table of the repository, not here.</p>%s<details class="sr"><summary><b>Sources</b> <small>%d</small></summary>'
            '<ul>%s</ul></details>' % (rows or '<p>No facts yet.</p>', len(a.sources), src))


def memory_part(a):
    out = ['<p class="keep"><span class="tag">Keep</span> Hold these in memory; derive the rest when you need it.</p>',
           '<p><b>Layer 0.</b> All %d axioms: %s.</p>' % (len(a.ax), ' · '.join('<a href="#%s">%s</a>' % (k, esc(r['name'])) for k, r in a.ax.items()))]
    for n in range(1, 11):
        ks = [k for k in blocks_of(a, n) if a.blocks[k].get('keep', '').upper() == 'KEEP']
        out.append('<p><b>Layer %d.</b> %s</p>' % (n, ' · '.join('<a href="#%s">%s</a>' % (k, esc(a.blocks[k]['name'])) for k in ks) or 'none'))
    return ''.join(out)


def contents_part(a):
    li = ['<li><a href="#s-memory">Memory list</a></li>',
          '<li><a href="#l0">Layer 0 · Axioms</a> <small>%d</small><details class="toc"><summary>the axioms</summary><p>%s</p></details></li>' % (
              len(a.ax), ' · '.join('<a href="#%s">%s</a>' % (k, esc(r['name'])) for k, r in a.ax.items()) or 'none yet')]
    for n in range(1, 11):
        ks = blocks_of(a, n)
        li.append('<li><a href="#l%d">Layer %d · %s</a> <small>%d</small><details class="toc"><summary>the blocks</summary><p>%s</p></details></li>' % (
            n, n, esc(a.layers.get(n, {}).get('name', '')), len(ks),
            ' · '.join('<a href="#%s">%s</a>' % (k, esc(a.blocks[k]['name'])) for k in ks) or 'none yet'))
    li += ['<li><a href="#s-problems">Problems, drills and designs</a></li>', '<li><a href="#s-courses">The curriculum lens</a></li>',
           '<li><a href="#s-facts">Facts and sources</a></li>']
    return '<ol class="contents">%s</ol>' % ''.join(li)


def build(a, version, when):
    md = Md(a)
    nav = ['<a href="#s-contents">Contents</a>', '<a href="#s-memory">Keep</a>', '<a href="#l0">0</a>']
    nav += ['<a href="#l%d">%d</a>' % (n, n) for n in range(1, 11)]
    nav += ['<a href="#s-problems">Problems</a>', '<a href="#s-facts">Facts</a>']
    pages = len(list((a.root / 'text').glob('*.md'))) if (a.root / 'text').is_dir() else 0
    parts = ['<header class="hero"><h1>AI Atlas</h1><p>Reading edition, version %d, %s CST. %d axioms, %d blocks, %d pages, '
             '%d problems, %d drills, %d designs.</p><p class="legend">%s %s %s %s</p>'
             '<p class="ctl"><button type="button" data-act="open" data-scope="all">Expand everything</button> '
             '<button type="button" data-act="close" data-scope="all">Collapse everything</button></p></header>' % (
                 version, esc(when), len(a.ax), len(a.blocks), pages, len(a.problems), len(a.drills), len(a.designs),
                 '<span class="logic sw">Logic: true anywhere, checked by code</span>',
                 '<span class="fact sw">Fact: read in a source, dated</span>',
                 '<span class="story sw">Story: how the idea arrived</span>',
                 '<span class="keep sw">Keep: hold in memory</span>')]
    parts.append(section('s-contents', 'Contents', contents_part(a)))
    parts.append(section('s-memory', 'Memory list (KEEP)', memory_part(a)))
    ax_html = ''.join(axiom_box(a, md, k, i) for i, k in enumerate(a.ax))
    parts.append(section('l0', 'Layer 0 · Axioms', '<p class="opens">%s</p>%s' % (
        md.inline(a.layers.get(0, {}).get('opens_with', '')), ax_html or '<p>No axioms yet.</p>')))
    for n in range(1, 11):
        ly = a.layers.get(n, {})
        intro = []
        if ly.get('breaks_below'):
            intro.append('<p class="broke"><b>What broke below.</b> %s</p>' % md.inline(ly['breaks_below']))
        if ly.get('opens_with'):
            intro.append('<p class="opens"><b>What this layer brings.</b> %s</p>' % md.inline(ly['opens_with']))
        chap = a.text('%d-chapter.md' % n)
        if chap:
            head, secs = split_page(chap)
            intro.append('<div class="chap">%s%s</div>' % (md.render(head), page_sections(a, md, secs, False, 'Code')))
        ks = blocks_of(a, n)
        parts.append(section('l%d' % n, 'Layer %d · %s' % (n, ly.get('name', '')),
                             ''.join(intro) + (''.join(block_box(a, md, k) for k in ks) or '<p>No blocks yet.</p>')))
    parts.append(section('s-problems', 'Problems, drills and designs', problems_part(a, md)))
    parts.append(section('s-courses', 'The curriculum lens', courses_part(a, md)))
    parts.append(section('s-facts', 'Facts and sources', facts_part(a, md)))
    return ('<!-- V%d · %s CST -->\n<!DOCTYPE html>\n<html lang="en"><head><meta charset="utf-8">'
            '<meta name="viewport" content="width=device-width, initial-scale=1">'
            '<title>AI Atlas · reading edition V%d</title><style>%s</style></head>'
            '<body><nav class="top">%s</nav><main>%s</main><script>%s</script></body></html>\n') % (
        version, when, version, CSS, ' '.join(nav), ''.join(parts), JS)


CSS = '''
*{box-sizing:border-box}html{-webkit-text-size-adjust:100%}
body{margin:0;font:16px/1.55 system-ui,-apple-system,"Segoe UI",Roboto,sans-serif;color:#15191f;background:#fff;overflow-wrap:anywhere}
nav.top{position:sticky;top:0;z-index:5;background:#eef2f7;border-bottom:1px solid #c9d4e3;padding:.35rem .5rem;display:flex;flex-wrap:wrap;gap:.25rem .7rem;font-size:15px}
nav.top a{text-decoration:none;color:#1d4f9c;padding:.1rem .15rem}
main{width:100%;padding:.4rem .6rem 4rem}
h1{margin:.4rem 0}h2{border-bottom:3px solid #2a5db0;margin:1.6rem 0 .4rem;font-size:1.3rem}h3{margin:.9rem 0 .3rem}
h4{margin:.6rem 0 .2rem;font-size:1rem;color:#2b3440}h5,h6{margin:.5rem 0 .2rem;font-size:.95rem}
small{color:#5a6472;font-weight:400}a{color:#1d4f9c}
section,article,details,li{scroll-margin-top:3.2rem}
p{margin:.35rem 0}ul,ol{margin:.3rem 0;padding-left:1.3rem}li{margin:.15rem 0}
.ctl{margin:.2rem 0 .5rem}
button{font:inherit;font-size:15px;padding:.25rem .7rem;border:1px solid #9fb0c8;border-radius:.35rem;background:#f4f7fb;color:#15191f}
.legend{display:flex;flex-wrap:wrap;gap:.3rem}.sw{padding:.1rem .45rem;border-radius:.3rem;font-size:14px}
.chip{display:inline-block;font-size:12.5px;padding:0 .4rem;margin:.1rem .2rem .1rem 0;border-radius:1rem;border:1px solid #c9d4e3;background:#f6f8fb;color:#2b3440;font-weight:500}
.k-logic{background:#e3edfb;border-color:#9dbbe8}.k-fact{background:#fff1cc;border-color:#e2c16a}
.kd-keep{background:#ddf3e2;border-color:#86c79a;color:#14532d}.kd-derive{background:#eceff3;border-color:#b9c2cf}
.st-page{background:#e3edfb}.st-none{background:#fbeaea;border-color:#e3b3b3}
.logic{background:#e9f1fc;border-left:4px solid #3b74c9;padding:.25rem .55rem;border-radius:.25rem}
.fact{background:#fff6dc;border-left:4px solid #d39e17;padding:.25rem .55rem;border-radius:.25rem}
.story{background:#f6ecf8;border-left:4px solid #9a4fb0;padding:.25rem .55rem;border-radius:.25rem}
.keep{background:#e6f6ea;border-left:4px solid #2f9a55;padding:.25rem .55rem;border-radius:.25rem}
.tag{font-size:12px;font-weight:600;text-transform:uppercase;letter-spacing:.03em;margin-right:.3rem;color:#3a4250}
.lab{font-size:12px;padding:0 .35rem;border-radius:.25rem;border:1px solid #c9b2d4;background:#fff}
.lab-unknown{border-color:#d8a0a0}.src{font-size:14px;color:#4a5160}.nourl{color:#5a6472;font-style:italic}
.ax{border-left:7px solid hsl(var(--h) 55% 45%);background:hsl(var(--h) 75% 96.5%);padding:.3rem .65rem .5rem;margin:.8rem 0;border-radius:.3rem}
.ax h3 small{display:block}.stmt{font-size:1.02rem}
details{margin:.4rem 0}summary{cursor:pointer;padding:.2rem 0}
.bk,.pr,.dr,.ds,.co{border:1px solid #c9d4e3;border-radius:.4rem;padding:.2rem .6rem;margin:.45rem 0;background:#fff}
.bb{padding:.1rem 0 .3rem}.built,.note{margin:.25rem 0;color:#2b3440}.todo,.none,.gap{color:#8a4b4b;font-style:italic}
.shelf{background:#f3f4f6;padding:.25rem .55rem;border-radius:.25rem}
.pb{border:1px dashed #9fb0c8;border-radius:.35rem;padding:.1rem .55rem;background:#f8fafc}
.cd{border:1px solid #c9d4e3;border-radius:.35rem;margin:.45rem 0;background:#f6f8fb}
.cdh{display:flex;flex-wrap:wrap;align-items:center;gap:.3rem;padding:.25rem .5rem;font-size:14px}
details.cd>summary.cdh{display:list-item}.cd.open .cdh{border-bottom:1px solid #dbe3ee}
.cdh .ct{font-weight:600}.cdb .cp{margin:.3rem .5rem 0;display:block}.cd.open .cp{margin-left:auto}
pre{margin:0;padding:.5rem .6rem;white-space:pre-wrap;overflow-wrap:anywhere;word-break:break-word;font:13px/1.45 ui-monospace,SFMono-Regular,Menlo,Consolas,monospace;tab-size:4}
code{font:.9em ui-monospace,SFMono-Regular,Menlo,Consolas,monospace;background:#f1f3f7;padding:0 .2rem;border-radius:.2rem}
.tw{overflow-x:auto;max-width:100%;margin:.4rem 0}table{border-collapse:collapse;font-size:14.5px}
th,td{border:1px solid #c9d4e3;padding:.25rem .45rem;vertical-align:top;text-align:left}th{background:#eef2f7}
blockquote{margin:.4rem 0;padding:.1rem .7rem;border-left:4px solid #c9d4e3;color:#3a4250}
.contents li{margin:.3rem 0}.toc{margin:.1rem 0 .1rem .2rem}.ps{margin:.4rem 0}.meta{color:#3a4250}
'''

JS = r'''(function(){
function openUp(el){while(el){if(el.tagName==='DETAILS'){el.open=true}el=el.parentElement}}
function scope(b){if(b.getAttribute('data-scope')==='all'){return document}return b.closest('section')||document}
function copyText(b){var box=b.closest('.cd');var pre=box?box.querySelector('pre'):null;if(!pre){return}var t=pre.textContent;
function done(ok){b.textContent=ok?'Copied':'Copy failed';setTimeout(function(){b.textContent='Copy'},1600)}
function fallback(){try{var ta=document.createElement('textarea');ta.value=t;ta.setAttribute('readonly','');ta.style.position='fixed';ta.style.top='0';ta.style.left='0';ta.style.opacity='0';document.body.appendChild(ta);ta.select();var ok=document.execCommand('copy');document.body.removeChild(ta);done(ok)}catch(err){done(false)}}
if(navigator.clipboard&&navigator.clipboard.writeText){navigator.clipboard.writeText(t).then(function(){done(true)},fallback)}else{fallback()}}
document.addEventListener('click',function(e){var t=e.target;if(!t||!t.closest){return}
var b=t.closest('button');
if(b&&b.classList.contains('cp')){e.preventDefault();copyText(b);return}
if(b&&b.hasAttribute('data-act')){var on=b.getAttribute('data-act')==='open';var ds=scope(b).querySelectorAll('details');for(var i=0;i<ds.length;i++){ds[i].open=on}return}
var a=t.closest('a[href^="#"]');if(a){var el=document.getElementById(decodeURIComponent(a.getAttribute('href').slice(1)));if(el){openUp(el)}}});
function fromHash(){if(!location.hash){return}var el=document.getElementById(decodeURIComponent(location.hash.slice(1)));if(el){openUp(el);el.scrollIntoView()}}
window.addEventListener('hashchange',fromHash);fromHash();
})();'''


def next_path(root, when):
    folder = pathlib.Path(root) / 'build'
    folder.mkdir(exist_ok=True)
    version = 1 + max([int(m.group(1)) for p in folder.glob('ai-atlas-reading-edition_*_V*.html')
                       for m in [re.search(r'_V(\d+)\.html$', p.name)] if m] or [0])
    return folder / ('ai-atlas-reading-edition_%s_V%d.html' % (when[:10], version)), version


def write(out=None, root=None):
    root = pathlib.Path(root or d.ROOT)
    when = d.now().strftime('%Y-%m-%d %H:%M')
    if out:
        path, version = pathlib.Path(out), 1
    else:
        path, version = next_path(root, when)
    text = build(Atlas(root), version, when)
    path.write_text(text, encoding='utf-8')
    return path, text


def main(argv):
    ap = argparse.ArgumentParser(description='The reading edition of the AI Atlas.')
    ap.add_argument('what', nargs='?', default='build', choices=['build', 'test'])
    ap.add_argument('--out')
    ap.add_argument('--root', help='another root folder (the tests use a copy)')
    a = ap.parse_args(argv)
    import aibuild_test
    if a.what == 'test':
        return aibuild_test.main([])
    path, text = write(a.out, a.root)
    bad = aibuild_test.structure_problems(text, Atlas(a.root or d.ROOT))
    print('wrote %s (%d KB)' % (path, len(text.encode()) // 1024))
    for b in bad:
        print('PROBLEM ' + b)
    return 1 if bad else 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
