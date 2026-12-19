#!/usr/bin/env python3
"""layers/build.py: the book "The Axioms and the Layers" as one self-contained HTML page.

It reads the tree from data/ideas.csv and data/placements.csv (blocks, their parents, the problems placed on them),
the story of each layer from layers/text/layer-N.md, and the code from layers/java/LayerN.java and LayerNProblems.java.
Standard library only; no CDN, no scripts from outside the page.

  python3 -I layers/build.py                 write views/axioms-and-layers.html
  python3 -I layers/build.py --out FILE      write FILE instead
  python3 -I layers/build.py --split         write an index page plus one page per layer beside it

When the single page would pass 6 MB (SPLIT_AT), it is split the same way without being asked: the index keeps the
title and the contents, each layer gets its own page (FILE stem + "-L<n>.html"), and every link between pages is
relative, so the folder still opens with no server and no network. --single keeps one page whatever its size.

layers/gate.py imports this file for the tree and the Java parser, so both see the same book.
"""
import argparse
import collections
import csv
import datetime
import html
import json
import pathlib
import re

HERE = pathlib.Path(__file__).resolve().parent
ROOT = HERE.parent
SPLIT_AT = 6_000_000          # bytes; above this the book is written as an index and one page per layer
DELTA_ORDER = {'anchor': 0, 'constraint': 1, 'structure': 2, 'combo': 3}
LAYER_NAMES = {0: 'Axioms'}


# ---------------------------------------------------------------- the tree

def split(s):
    return [x for x in (s or '').split('|') if x]


def rows(path):
    with open(path, newline='', encoding='utf-8') as f:
        return list(csv.DictReader(f))


def load_tree(root=ROOT):
    """Blocks in use (with every block under them, and the axioms) and walked problems, each with its layer."""
    ideas = {r['idea_id']: r for r in rows(root / 'data' / 'ideas.csv')}

    def canon(i):
        seen = set()
        while i in ideas and ideas[i]['merged_into'] and i not in seen:
            seen.add(i)
            i = ideas[i]['merged_into']
        return i

    memo, onpath = {}, set()

    def level(i):
        if i in memo:
            return memo[i]
        if i in onpath:
            return 0
        onpath.add(i)
        ps = [canon(p) for p in split(ideas[i]['needs']) if canon(p) in ideas and canon(p) != i]
        v = 1 + max(level(p) for p in ps) if ps else 0
        onpath.discard(i)
        memo[i] = v
        return v

    lc = {r['id']: r for r in rows(root / 'data' / 'leetcode-problems.csv')}
    walked = {}
    for p in rows(root / 'data' / 'placements.csv'):
        if p['by'].startswith('walk') and p['problem_id'] in lc:
            walked.setdefault(p['problem_id'], p)
    used = set()
    for p in walked.values():
        used.add(canon(p['idea_id']))
        used.update(canon(x) for x in split(p['also_needs']))
    clos = set()
    todo = list(used) + [i for i, r in ideas.items() if r['kind'] == 'foundation' and not r['merged_into']]
    while todo:
        x = todo.pop()
        if x in clos or x not in ideas:
            continue
        clos.add(x)
        todo.extend(canon(q) for q in split(ideas[x]['needs']))
    blocks = {}
    for i in clos:
        r = ideas[i]
        blocks[i] = {'id': i, 'name': r['name'], 'kind': r['kind'], 'layer': level(i), 'means': r['note'], 'glue': r['glue'],
                     'needs': [canon(x) for x in split(r['needs']) if canon(x) in ideas]}
    problems = {}
    for pid, p in walked.items():
        main = canon(p['idea_id'])
        also = [canon(x) for x in split(p['also_needs'])]
        also = [a for a in dict.fromkeys(also) if a != main]
        l = lc[pid]
        problems[int(pid)] = {'id': int(pid), 'title': l['title'], 'slug': l['slug'], 'diff': l['difficulty'],
                              'premium': l['premium'] == 'yes', 'main': main, 'also': also, 'delta': p['delta'],
                              'layer': max(blocks[b]['layer'] for b in [main] + also)}
    return blocks, problems


def title_only(root=ROOT):
    path = root / 'layers' / 'title-only.csv'
    return {int(r['problem_id']): r['why'] for r in rows(path)} if path.exists() else {}


# ---------------------------------------------------------------- premium problems: what to practise instead
# A premium problem has a number and a title in the book, and no statement and no code (CLAUDE.md rule 6, and the gate).
# Under each one the book names free problems with code that use the same blocks. layers/premium.py helps a session
# choose them by idea and checks what it wrote into layers/premium-practice.csv.

def coded_problems(parsed):
    """Numbers of the problems that have at least one method in the Java files."""
    return {int(s['key']) for pj in parsed.values() for s in pj['sections']
            if s['kind'] == 'problem' and s['methods'] and s['key'].isdigit()}


def free_by_block(problems, coded):
    """block -> [(0 if it is the problem's main block, 1 if an also block, problem)] for free problems with code."""
    out = collections.defaultdict(list)
    for p in problems.values():
        if not p['premium'] and p['id'] in coded:
            out[p['main']].append((0, p))
            for a in p['also']:
                out[a].append((1, p))
    return out


def nearest_free(free_on, p, k=3):
    """Up to k free problems with code on p's main block: main block before also block, the same step first,
    nearest difficulty, lowest number."""
    rank = {'easy': 0, 'medium': 1, 'hard': 2}
    key = lambda t: (t[0], t[1]['delta'] != p['delta'],
                     abs(rank.get(t[1]['diff'].lower(), 1) - rank.get(p['diff'].lower(), 1)), t[1]['id'])
    return [q for _, q in sorted(free_on.get(p['main'], []), key=key)[:k]]


def premium_practice(root=ROOT):
    """{premium problem number: ([practice problem numbers], why, recall)} from layers/premium-practice.csv, only the rows that have practice."""
    path = root / 'layers' / 'premium-practice.csv'
    out = {}
    if path.exists():
        for r in rows(path):
            ids = [int(x) for x in re.split(r'[;\s]+', (r.get('practice') or '').strip()) if x.isdigit()]
            if (r.get('problem_id') or '').strip().isdigit() and ids:
                out[int(r['problem_id'])] = (ids, (r.get('why') or '').strip(), (r.get('recall') or '').strip())
    return out


# ---------------------------------------------------------------- the Java

TAG = re.compile(r'^\s*// @(block|problem) (\S+) (.*)$')
METHOD = re.compile(r'^\s*public static (?:<[^>]+>\s+)?(?:final\s+)?(?:class\s+(\w+)|[\w\[\]<>,.? ]+?\s+(\w+)\s*\()')
FIELD = re.compile(r'^\s*public static final [\w\[\]<>]+ (\w+ = [^;]*)')
CALL = re.compile(r'\bLayer(\d+)(Problems)?\.(?:<[^()]*?>)?(\w+)')          # also Layer1.<Integer>name
CALL_ESC = re.compile(r'\bLayer(\d+)(Problems)?\.(?:&lt;.*?&gt;)?(\w+)')         # the same, after html escaping


def strip_comments_and_strings(line):
    out, i, n = [], 0, len(line)
    while i < n:
        c = line[i]
        if line.startswith('//', i):
            break
        if c in '"\'':
            q, j = c, i + 1
            while j < n and line[j] != q:
                j += 2 if line[j] == '\\' else 1
            out.append(q + q)
            i = j + 1
            continue
        out.append(c)
        i += 1
    return ''.join(out)


def parse_java(path):
    """Sections of a layer file: each @block or @problem tag with its lines, methods and calls, plus the checks."""
    lines = path.read_text(encoding='utf-8').splitlines()
    sections, cur, checks_at = [], None, None
    for no, line in enumerate(lines, 1):
        if line.strip().startswith('// ---- the checks'):
            checks_at = no
            cur = None
            continue
        if line.strip().startswith('// ===='):
            cur = None
            continue
        m = TAG.match(line)
        if m and checks_at is None:
            kind, key, rest = m.groups()
            cur = {'kind': kind, 'key': key, 'title': rest.strip(), 'start': no, 'lines': [], 'methods': [], 'calls': [],
                   'ask': '', 'doubts': [], 'nocode': '', 'defs': {}}
            if kind == 'problem':
                tm = re.match(r'(.*?)\s*\((premium|title only)[^)]*\)\s*$', rest)
                if tm:
                    cur['title'], cur['nocode'] = tm.group(1).strip(), tm.group(2)
            sections.append(cur)
            continue
        if cur is None:
            continue
        cur['lines'].append((no, line))
        s = line.strip()
        if s.startswith('// asks:'):
            cur['ask'] = s[len('// asks:'):].strip()
        elif s.startswith('// doubt:'):
            cur['doubts'].append(s[len('// doubt:'):].strip())
        fm = FIELD.match(line)
        if fm:
            for name in re.findall(r'(?:^|,\s*)(\w+) =', fm.group(1)):
                if name not in cur['methods']:
                    cur['methods'].append(name)
                    cur['defs'][name] = no
        mm = METHOD.match(line)
        if mm and not fm:
            name = mm.group(1) or mm.group(2)
            if name not in cur['methods']:
                cur['methods'].append(name)
                cur['defs'][name] = no
        for c in CALL.finditer(strip_comments_and_strings(line)):
            cur['calls'].append((no, int(c.group(1)), bool(c.group(2)), c.group(3)))
    for s in sections:                       # drop trailing blank lines
        while s['lines'] and not s['lines'][-1][1].strip():
            s['lines'].pop()
    checks = lines[checks_at:] if checks_at else []
    return {'sections': sections, 'checks': checks, 'checks_at': checks_at, 'lines': lines}


def java_files(root=ROOT):
    out = {}
    for p in sorted((root / 'layers' / 'java').glob('Layer*.java')):
        m = re.fullmatch(r'Layer(\d+)(Problems)?\.java', p.name)
        if m:
            out[(int(m.group(1)), bool(m.group(2)))] = p
    return out


# ---------------------------------------------------------------- the text

def parse_md(path):
    """Front matter, then ## sections, with ### block sections kept apart under their id."""
    text = path.read_text(encoding='utf-8')
    meta = {}
    if text.startswith('---'):
        head, text = text[3:].split('\n---', 1)
        for line in head.strip().splitlines():
            if ':' in line:
                k, v = line.split(':', 1)
                meta[k.strip()] = v.strip()
    secs, blocks, order = collections.OrderedDict(), {}, []
    cur_sec, cur_block = None, None
    for line in text.splitlines():
        if line.startswith('## '):
            cur_sec, cur_block = line[3:].strip(), None
            secs[cur_sec] = []
            continue
        if line.startswith('### '):
            key = line[4:].split(' ', 1)[0]
            cur_block = key
            blocks[key] = []
            order.append(key)
            continue
        if cur_block is not None:
            blocks[cur_block].append(line)
        elif cur_sec is not None:
            secs[cur_sec].append(line)
    return {'meta': meta, 'sections': {k: '\n'.join(v).strip() for k, v in secs.items()},
            'blocks': {k: '\n'.join(v).strip() for k, v in blocks.items()}, 'order': order}


def inline(s):
    s = html.escape(s, quote=False)
    s = re.sub(r'`([^`]+)`', r'<code>\1</code>', s)
    s = re.sub(r'\*\*([^*]+)\*\*', r'<b>\1</b>', s)
    s = re.sub(r'\[label: (\w+)\]', r'<span class="lab lab-\1">\1</span>', s)
    s = re.sub(r'\[src: ([^\]]+)\]', r'<span class="src">source: \1</span>', s)
    return s


def md_html(text):
    out, para, items = [], [], []

    def flush():
        if para:
            out.append('<p>' + inline(' '.join(para)) + '</p>')
            para.clear()
        if items:
            out.append('<ul>' + ''.join('<li>' + inline(x) + '</li>' for x in items) + '</ul>')
            items.clear()

    for line in text.splitlines():
        s = line.strip()
        if not s:
            flush()
        elif s.startswith('- '):
            if para:
                flush()
            items.append(s[2:])
        else:
            if items:
                flush()
            para.append(s)
    flush()
    return '\n'.join(out)


# ---------------------------------------------------------------- the page

def slug(name):
    return re.sub(r'[^a-z0-9]+', '-', name.lower()).strip('-')


def layer_label(n):
    return LAYER_NAMES.get(n, f'Layer {n}')


def code_html(lines, defs, here):
    """Escape the code and turn every LayerN.name into a link to where it is defined."""
    out = []
    for _, line in lines:
        esc = html.escape(line, quote=False)

        def link(m):
            key = (int(m.group(1)), bool(m.group(2)), m.group(3))
            target = defs.get(key)
            text = m.group(0)
            return f'<a class="call" href="#{target}">{text}</a>' if target and target != here else text
        esc = CALL_ESC.sub(link, esc)
        esc = re.sub(r'(//[^\n]*)$', r'<span class="cm">\1</span>', esc) if '"' not in esc.split('//')[0] else esc
        out.append(esc)
    return '<pre class="code"><code>' + '\n'.join(out) + '</code></pre>'


def build_parts(root=ROOT):
    blocks, problems = load_tree(root)
    tonly = title_only(root)
    files = java_files(root)
    parsed = {k: parse_java(p) for k, p in files.items()}
    texts = {}
    for p in sorted((root / 'layers' / 'text').glob('layer-*.md')):
        m = re.fullmatch(r'layer-(\d+)\.md', p.name)
        if m:
            texts[int(m.group(1))] = parse_md(p)
    nlayers = 1 + max(b['layer'] for b in blocks.values())
    written = sorted(set(texts) | {k[0] for k in files})

    # where every method is defined: (layer, problems?, name) -> anchor
    defs, block_methods = {}, {}
    coded = coded_problems(parsed)
    for (n, isp), pj in parsed.items():
        for s in pj['sections']:
            anchor = ('b-' if s['kind'] == 'block' else 'p-') + s['key']
            for name in s['methods']:
                defs[(n, isp, name)] = anchor
            if s['kind'] == 'block':
                block_methods[s['key']] = s
    used_by = collections.defaultdict(list)
    for b in blocks.values():
        for q in b['needs']:
            used_by[q].append(b['id'])
    probs_of = collections.defaultdict(list)
    for p in problems.values():
        probs_of[p['main']].append(p['id'])
        for a in p['also']:
            probs_of[a].append(p['id'])
    by_layer = collections.defaultdict(list)
    for b in blocks.values():
        by_layer[b['layer']].append(b)
    plist = collections.defaultdict(list)
    for p in problems.values():
        plist[p['layer']].append(p)

    # A premium problem has a title and a place on the tree, and no statement and no code here.
    # What to practise instead: the rows a session curated in layers/premium-practice.csv, else the nearest free
    # problems with code on the same main block, then ones that also use it.
    free_on = free_by_block(problems, coded)
    curated = premium_practice(root)

    def practice_line(p, k=3):
        c = curated.get(p['id'])
        ids = [i for i in (c[0] if c else []) if i in problems][:k]
        if ids:
            links = ' &middot; '.join(f'<a href="#p-{i}">{i} {html.escape(problems[i]["title"])}</a>' for i in ids)
            if c[2] == 'well':       # the session could state the problem from its title: its sentence is shown
                return f'<p class="twin">Practice instead: {links}. {html.escape(c[1])}</p>'
            return f'<p class="twin">Practice instead (a looser match): {links}.</p>'
        near = nearest_free(free_on, p, k)
        if not near:
            return '<p class="twin">No free problem with code uses this block. Practice the block itself, through the link above.</p>'
        return ('<p class="twin">Free problems with code that use the same block: '
                + ' &middot; '.join(f'<a href="#p-{q["id"]}">{q["id"]} {html.escape(q["title"])}</a>' for q in near) + '</p>')

    def blink(i):
        b = blocks.get(i)
        if not b:
            return html.escape(i)
        return f'<a href="#b-{i}">{html.escape(b["name"])}</a><sup>L{b["layer"]}</sup>'

    def plink(pid):
        p = problems[pid]
        return f'<a href="#p-{pid}">{pid}</a>'

    nav, body, index = [], [], []
    for n in range(nlayers):
        cls = '' if n in written else ' class="dim"'
        nav.append(f'<a href="#layer-{n}"{cls}>{"Axioms" if n == 0 else "L" + str(n)}</a>')
    toc = ['<details class="toc"><summary>Contents</summary><ol start="0">']
    for n in range(nlayers):
        t = texts.get(n)
        title = t['meta'].get('title', '') if t else ''
        state = '' if n in written else ' <i>(not written yet)</i>'
        toc.append(f'<li><a href="#layer-{n}">{layer_label(n)}{": " + html.escape(title) if title else ""}</a>{state}'
                   f' <small>{len(by_layer[n])} blocks · {len(plist[n])} problems</small>')
        if n in written:
            toc.append('<ul>' + ''.join(f'<li><a href="#b-{b["id"]}">{html.escape(b["name"])}</a></li>'
                                        for b in sorted(by_layer[n], key=lambda b: order_key(b, texts.get(n)))) + '</ul>')
        toc.append('</li>')
    toc.append('</ol></details>')

    for n in range(nlayers):
        t = texts.get(n)
        bl = sorted(by_layer[n], key=lambda b: order_key(b, t))
        ps = sorted(plist[n], key=lambda p: (DELTA_ORDER.get(p['delta'], 9), p['id']))
        title = t['meta'].get('title', '') if t else ''
        h = [f'<section class="layer" id="layer-{n}"><h2>{layer_label(n)}{": " + html.escape(title) if title else ""}</h2>']
        h.append(f'<p class="meta">{len(bl)} blocks · {len(ps)} problems</p>')
        if n not in written:
            h.append('<p class="todo">This layer is not written yet. Its blocks are listed with their meaning from the tree.</p>')
        secs = t['sections'] if t else {}
        card = secs.get('Model card', '')
        if card:
            h.append('<div class="card"><h3>Model card</h3>' + md_html(card) + '</div>')
        lower = sorted({q for b in bl for q in b['needs']}, key=lambda q: (blocks[q]['layer'], blocks[q]['name'].lower()))
        if secs.get('In hand') or n:
            h.append('<h3>In hand from below</h3>' + md_html(secs.get('In hand', '')))
            if lower:
                h.append('<p class="links">' + ' · '.join(blink(q) for q in lower) + '</p>')
        if secs.get('The new move'):
            h.append('<h3>The new move, and the wall below</h3>' + md_html(secs['The new move']))
        h.append('<h3>The blocks</h3>' + md_html(secs.get('The blocks', '')))
        for b in bl:
            h.append(f'<article class="block" id="b-{b["id"]}"><h4>{html.escape(b["name"])} <small>{b["id"]} · {b["kind"]}</small></h4>')
            if b['needs']:
                h.append('<p class="built">Built from: ' + ' · '.join(blink(q) for q in b['needs']) + '</p>')
                if b['glue']:
                    h.append(f'<p class="glue">The glue: {inline(b["glue"])}</p>')
            prose = t['blocks'].get(b['id']) if t else None
            h.append(md_html(prose) if prose else f'<p>{inline(b["means"])}</p>')
            s = block_methods.get(b['id'])
            if s:
                h.append('<details class="src" open><summary>The code</summary>' + code_html(s['lines'], defs, 'b-' + b['id']) + '</details>')
            ub = used_by.get(b['id'], [])
            pr = probs_of.get(b['id'], [])
            if ub or pr:
                h.append('<p class="used">Used by: ' + ' · '.join(blink(q) for q in sorted(ub, key=lambda q: (blocks[q]['layer'], q)))
                         + (('<br>Problems: ' + ' '.join(plink(x) for x in sorted(pr)[:60]) + (f' and {len(pr) - 60} more' if len(pr) > 60 else '')) if pr else '')
                         + '</p>')
            h.append('</article>')
            index.append({'k': 'b', 'id': b['id'], 't': b['name'], 'l': n})
        h.append(f'<h3 id="layer-{n}-problems">The problems that stand on it</h3>' + md_html(secs.get('The problems', '')))
        psec = {s['key']: s for s in parsed.get((n, True), {'sections': []})['sections'] if s['kind'] == 'problem'}
        cur = None
        for p in ps:
            if p['delta'] != cur:
                cur = p['delta']
                h.append(f'<h4 class="delta">{html.escape(cur)}</h4>')
            s = psec.get(str(p['id']))
            tag = 'premium' if p['premium'] else ('title only' if p['id'] in tonly else '')
            h.append(f'<article class="prob" id="p-{p["id"]}"><h5>{p["id"]}. {html.escape(p["title"])} <small>{p["diff"]}{" · " + tag if tag else ""}</small></h5>')
            h.append('<p class="built">Stands on: ' + blink(p['main']) + (' · also ' + ' · '.join(blink(a) for a in p['also']) if p['also'] else '') + '</p>')
            if p['premium']:
                h.append(practice_line(p))
            if s and s['ask']:
                h.append(f'<p class="ask">{inline(s["ask"])}</p>')
            if s and s['methods']:
                h.append('<details class="src"><summary>The code</summary>' + code_html(s['lines'], defs, 'p-' + str(p['id'])) + '</details>')
            elif n in written and not tag:
                h.append('<p class="todo">Not written yet.</p>')
            for d in (s['doubts'] if s else []):
                h.append(f'<p class="doubt">Doubt: {inline(d)}</p>')
            h.append('</article>')
            index.append({'k': 'p', 'id': p['id'], 't': p['title'], 'l': n})
        if secs.get('Where it leads'):
            h.append('<h3>Where it leads</h3>' + md_html(secs['Where it leads']))
        prev = f'<a href="#layer-{n - 1}">&larr; {layer_label(n - 1)}</a>' if n > 0 else '<span></span>'
        nxt = f'<a href="#layer-{n + 1}">{layer_label(n + 1)} &rarr;</a>' if n + 1 < nlayers else '<span></span>'
        h.append(f'<nav class="pn">{prev}<a href="#top">top</a>{nxt}</nav></section>')
        body.append('\n'.join(h))

    done = sum(1 for n in written)
    stats = (f'{len(blocks)} blocks in {nlayers} layers · {len(problems)} problems · '
             f'{done} of {nlayers} layers written · built {datetime.date.today().isoformat()}')
    return {'nav': nav, 'toc': toc, 'body': body, 'stats': stats, 'index': index}


def page_html(nav, head, body, index, files=None):
    page = TEMPLATE.replace('%NAV%', ''.join(nav)).replace('%HEAD%', head).replace('%BODY%', body)
    page = page.replace('%INDEX%', json.dumps(index, separators=(',', ':')))
    return page.replace('%FILES%', json.dumps(files or {}, separators=(',', ':')))


def one_page(parts):
    head = HEAD.replace('%STATS%', html.escape(parts['stats'])).replace('%TOC%', '\n'.join(parts['toc']))
    return page_html(parts['nav'], head, '\n'.join(parts['body']), parts['index'])


def split_pages(parts, index_name):
    """{file name: html}: the index page with the contents, then one page per layer, links rewritten between them."""
    stem = index_name[:-5] if index_name.endswith('.html') else index_name
    names = {n: f'{stem}-L{n}.html' for n in range(len(parts['body']))}
    pages = {index_name: HEAD.replace('%STATS%', html.escape(parts['stats'])).replace('%TOC%', '\n'.join(parts['toc']))}
    for n, b in enumerate(parts['body']):
        pages[names[n]] = b
    home = {}                                           # anchor id -> the page that holds it
    for name, text in pages.items():
        for i in re.findall(r'\bid="([^"]+)"', text):
            home.setdefault(i, name)
    nav = ''.join(parts['nav'])

    def relink(text, here):
        def fix(m):
            where = home.get(m.group(1))
            return m.group(0) if where in (None, here) else f'href="{where}#{m.group(1)}"'
        return re.sub(r'href="#([^"]+)"', fix, text)

    back = f'<p class="meta"><a href="{index_name}">The Axioms and the Layers</a> · {html.escape(parts["stats"])}</p>'
    out = {}
    for name, text in pages.items():
        head, body = (text, '') if name == index_name else (back, text)
        out[name] = relink(page_html([nav], head, body, parts['index'], {str(n): f for n, f in names.items()}), name)
    return out


def build(root=ROOT):
    """The whole book as one page (the form gate.py and older callers expect)."""
    return one_page(build_parts(root))


def order_key(b, t):
    if t and b['id'] in t['order']:
        return (0, t['order'].index(b['id']), '')
    return (1, 0, b['name'].lower())


HEAD = '''<h1>The Axioms and the Layers</h1>
<p class="meta">%STATS%</p>
<p>Twenty-four axioms, and every other block built one layer above the highest block it needs. Read from the first axiom to the top layer, or jump: every call in the code links back to where it is defined.</p>
<p>Premium problems, the ones LeetCode locks, have a number and a title here and no statement and no code. Under each one the book names free problems with code to practice instead. Many premium problems can also be found by title on LintCode, free to read there without an account; its version can differ a little.</p>
%TOC%
'''

TEMPLATE = r'''<!DOCTYPE html>
<html lang="en"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>The Axioms and the Layers</title>
<style>
:root{--bg:#fbfaf7;--fg:#1d1d1b;--mut:#6b6a66;--line:#e3e0d8;--acc:#2f5d8a;--card:#f1eee6;--code:#f5f3ee}
@media (prefers-color-scheme:dark){:root{--bg:#161615;--fg:#e9e7e1;--mut:#a09d95;--line:#33322f;--acc:#8fb7e0;--card:#22211f;--code:#1e1e1c}}
*{box-sizing:border-box}body{margin:0;background:var(--bg);color:var(--fg);font:17px/1.6 Georgia,serif}
header{position:sticky;top:0;z-index:5;background:var(--bg);border-bottom:1px solid var(--line);padding:.4rem .6rem}
header .bar{display:flex;gap:.35rem;overflow-x:auto;white-space:nowrap;font:14px system-ui,sans-serif}
header .bar a{padding:.2rem .5rem;border:1px solid var(--line);border-radius:1rem;text-decoration:none;color:var(--acc)}
header .bar a.dim{color:var(--mut)}
header input{width:100%;margin-top:.35rem;padding:.4rem .6rem;font:15px system-ui,sans-serif;border:1px solid var(--line);border-radius:.4rem;background:var(--bg);color:var(--fg)}
#hits{font:14px system-ui,sans-serif;max-height:40vh;overflow:auto}#hits a{display:block;padding:.15rem 0}
main{max-width:46rem;margin:0 auto;padding:0 1rem 4rem}
h1{font-size:1.7rem;margin:1.2rem 0 .2rem}h2{font-size:1.45rem;margin-top:2.5rem;border-top:3px double var(--line);padding-top:1rem}
h3{font-size:1.15rem;margin-top:1.8rem}h4{font-size:1.05rem;margin:.2rem 0}h5{font-size:1rem;margin:.1rem 0}
small,.meta,.built,.glue,.used,.links,.twin{font:14px/1.5 system-ui,sans-serif;color:var(--mut)}
a{color:var(--acc)}sup{font-size:.65em;color:var(--mut)}
.card{background:var(--card);border-radius:.6rem;padding:.4rem 1rem;margin:1rem 0}.card ul{padding-left:1.1rem}
.block{border-left:3px solid var(--line);padding:.2rem 0 .2rem .8rem;margin:1.4rem 0}
.prob{border-bottom:1px solid var(--line);padding:.5rem 0}.prob .ask,.prob .twin{margin:.2rem 0}
.delta{text-transform:capitalize;font:600 14px system-ui,sans-serif;color:var(--mut);margin-top:1.2rem}
pre.code{background:var(--code);border:1px solid var(--line);border-radius:.4rem;padding:.6rem;overflow-x:auto;font:13px/1.45 ui-monospace,Menlo,Consolas,monospace}
pre.code .cm{color:var(--mut)}a.call{text-decoration:none;border-bottom:1px dotted var(--acc)}
code{font:.9em ui-monospace,Menlo,Consolas,monospace}
details summary{cursor:pointer;font:14px system-ui,sans-serif;color:var(--acc)}
.lab{font:12px system-ui,sans-serif;padding:0 .35rem;border-radius:.6rem;background:var(--card);color:var(--mut)}
.src{font:13px system-ui,sans-serif;color:var(--mut)}
.todo,.doubt{font:14px system-ui,sans-serif;color:#a0522d}
nav.pn{display:flex;justify-content:space-between;margin:2rem 0;font:15px system-ui,sans-serif}
.toc ol,.toc ul{padding-left:1.2rem}.toc ul{font-size:.92em}
</style></head><body id="top">
<header><div class="bar">%NAV%</div><input id="q" type="search" placeholder="Search a problem number or a title" autocomplete="off"><div id="hits"></div></header>
<main>
%HEAD%
%BODY%
</main>
<script>
var IDX=%INDEX%,FILES=%FILES%;var q=document.getElementById('q'),hits=document.getElementById('hits');
q.addEventListener('input',function(){var s=q.value.trim().toLowerCase();hits.innerHTML='';if(!s)return;var n=0;
for(var i=0;i<IDX.length&&n<30;i++){var e=IDX[i];var hay=(e.k=='p'?String(e.id)+' ':'')+e.t.toLowerCase();
if(e.k=='p'&&String(e.id)===s||hay.indexOf(s)>=0){var a=document.createElement('a');a.href=(FILES[e.l]&&location.pathname.split('/').pop()!==FILES[e.l]?FILES[e.l]:'')+(e.k=='p'?'#p-':'#b-')+e.id;
a.textContent=(e.k=='p'?e.id+'. ':'')+e.t+' (layer '+e.l+')';a.onclick=function(){hits.innerHTML='';q.value='';
var t=document.querySelector(this.getAttribute('href'));if(t){var d=t.closest('details');if(d)d.open=true;}};hits.appendChild(a);n++;}}});
function openHash(){var h=location.hash.slice(1);if(!h)return;var t=document.getElementById(h);if(t){var d=t.closest('details');if(d)d.open=true;t.scrollIntoView();}}
window.addEventListener('hashchange',openHash);openHash();
</script></body></html>'''


def main():
    ap = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    ap.add_argument('--out', default=str(ROOT / 'views' / 'axioms-and-layers.html'))
    g = ap.add_mutually_exclusive_group()
    g.add_argument('--split', action='store_true', help='an index page plus one page per layer')
    g.add_argument('--single', action='store_true', help='one page, whatever its size')
    a = ap.parse_args()
    parts = build_parts()
    out = pathlib.Path(a.out)
    out.parent.mkdir(parents=True, exist_ok=True)
    page = one_page(parts)
    size = len(page.encode('utf-8'))
    if a.single or (not a.split and size <= SPLIT_AT):
        out.write_text(page, encoding='utf-8')
        print(f'wrote {out} ({size // 1024} KB)')
        return
    pages = split_pages(parts, out.name)
    for name, text in pages.items():
        (out.parent / name).write_text(text, encoding='utf-8')
    big = max(len(t.encode('utf-8')) for t in pages.values())
    why = 'asked' if a.split else f'one page would be {size // 1024} KB'
    print(f'wrote {out} and {len(pages) - 1} layer pages beside it ({why}; largest page {big // 1024} KB)')


if __name__ == '__main__':
    main()
