#!/usr/bin/env python3
# V2 · 2026-12-20 17:28 CST
"""layers/build.py: the book "The Axioms and the Layers" as one self-contained HTML page.

It reads the tree from data/ideas.csv and data/placements.csv (blocks, their parents, the problems placed on them),
the story of each layer from layers/text/layer-N.md, and the code from layers/java/LayerN.java and LayerNProblems.java.
Standard library only; no CDN, no scripts from outside the page.

  python3 -I layers/build.py                 write views/axioms-and-layers.html
  python3 -I layers/build.py --out FILE      write FILE instead
  python3 -I layers/build.py --split         write an index page plus one page per layer beside it

When the single page would pass 12 MB (SPLIT_AT), it is split the same way without being asked: the index keeps the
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
SPLIT_AT = 12_000_000         # bytes; above this the book is written as an index and one page per layer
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
    while text.startswith('<!--'):                       # a version and timestamp line may come first
        text = text.split('-->', 1)[1].lstrip('\n')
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


def md_chunk(chunk):
    out, para, items = [], [], []

    def flush():
        if para:
            out.append('<p>' + inline(' '.join(para)) + '</p>')
            para.clear()
        if items:
            out.append('<ul>' + ''.join('<li>' + inline(x) + '</li>' for x in items) + '</ul>')
            items.clear()

    for line in chunk.splitlines():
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


LABEL = re.compile(r'^\*\*([^*]+?)\.\*\*\s*')


def md_html(text, story_open=False):
    """Paragraphs and bullets. A paragraph that starts **Fact ...**, **Logic ...** or **How people came to need it.**
    becomes a box of its own: facts depend on the language, logic holds in any language, the story folds."""
    out = []
    for chunk in re.split(r'\n[ \t]*\n', text.strip('\n')):
        c = chunk.strip()
        if not c:
            continue
        kind = 'fact' if c.startswith('**Fact') else 'logic' if c.startswith('**Logic') else 'story' if c.startswith('**How people came') else ''
        m = LABEL.match(c) if kind else None
        if not m:
            out.append(md_chunk(c))
            continue
        label, body = m.group(1), md_chunk(c[m.end():])
        if kind == 'story':
            out.append(f'<details class="story"{" open" if story_open else ""}><summary>{inline(label)}</summary>{body}</details>')
        else:
            body = body.replace('<p>', f'<p><b class="tag">{inline(label)}</b> ', 1)
            out.append(f'<div class="{kind}">{body}</div>')
    return '\n'.join(out)


# ---------------------------------------------------------------- the page

def slug(name):
    return re.sub(r'[^a-z0-9]+', '-', name.lower()).strip('-')


def layer_label(n):
    return LAYER_NAMES.get(n, f'Layer {n}')


def layer_head(n, title):
    """'Layer 3: Title'; for the axioms the title already says it, so it stands alone."""
    lab = layer_label(n)
    if not title:
        return lab
    return title if title.lower().removeprefix('the ') == lab.lower() else f'{lab}: {title}'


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


HUES = [40, 210, 135, 270, 335, 175, 20, 240, 300, 95]       # one colour per layer: axioms gold, then blue, green, purple...
CTL = ('<span class="ctl"><button type="button" data-act="open">Expand all</button>'
       '<button type="button" data-act="close">Collapse all</button></span>')


def hue(n):
    return HUES[n] if n < len(HUES) else (n * 47) % 360


def code_box(lines, defs, here, open_=False):
    """The code in a box that folds. Its Copy button sits on the title strip, so it works while the box is folded."""
    return (f'<details class="cd"{" open" if open_ else ""}><summary>The code <small>{len(lines)} lines</small>'
            '<button class="cp" type="button">Copy</button></summary>' + code_html(lines, defs, here) + '</details>')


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
        nav.append(f'<a href="#layer-{n}"{cls} style="--h:{hue(n)}">{"Axioms" if n == 0 else "L" + str(n)}</a>')
    toc = ['<details class="toc"><summary>Contents</summary><ol start="0">']
    for n in range(nlayers):
        t = texts.get(n)
        title = t['meta'].get('title', '') if t else ''
        state = '' if n in written else ' <i>(not written yet)</i>'
        toc.append(f'<li><a href="#layer-{n}">{html.escape(layer_head(n, title))}</a>{state}'
                   f' <small>{len(by_layer[n])} blocks · {len(plist[n])} problems</small>')
        if n in written:
            toc.append('<ul>' + ''.join(f'<li><a href="#b-{b["id"]}">{html.escape(b["name"])}</a></li>'
                                        for b in sorted(by_layer[n], key=lambda b: order_key(b, texts.get(n)))) + '</ul>')
        toc.append('</li>')
    toc.append('</ol></details>')

    def note(heading, inner):
        return f'<section class="box note"><h3 class="nt">{heading}</h3><div class="bb">{inner}</div></section>'

    for n in range(nlayers):
        t = texts.get(n)
        bl = sorted(by_layer[n], key=lambda b: order_key(b, t))
        ps = sorted(plist[n], key=lambda p: (DELTA_ORDER.get(p['delta'], 9), p['id']))
        title = t['meta'].get('title', '') if t else ''
        secs = t['sections'] if t else {}
        h = [f'<details class="lay" id="layer-{n}" data-scope open style="--h:{hue(n)}"><summary class="lh">'
             f'<h2>{html.escape(layer_head(n, title))}</h2>'
             f'<span class="meta">{len(bl)} blocks · {len(ps)} problems</span>{CTL}</summary>']
        if n not in written:
            h.append('<p class="todo pad">This layer is not written yet. Its blocks are listed with their meaning from the tree.</p>')

        # the layer's own words, as boxes side by side
        lower = sorted({q for b in bl for q in b['needs']}, key=lambda q: (blocks[q]['layer'], blocks[q]['name'].lower()))
        intro = []
        if secs.get('Model card'):
            intro.append(note('Model card', md_html(secs['Model card'])))
        inhand = md_html(secs.get('In hand', '')) + ('<p class="links">' + ' · '.join(blink(q) for q in lower) + '</p>' if lower else '')
        if inhand.strip():
            intro.append(note('In hand from below', inhand))
        if secs.get('The new move'):
            intro.append(note('The new move, and the wall below', md_html(secs['The new move'])))
        if intro:
            h.append('<div class="grid intro">' + ''.join(intro) + '</div>')

        # the blocks (for layer 0, the axioms): one box each; an axiom's code is open, every other block's code folds
        h.append(f'<details class="sec" id="layer-{n}-blocks" data-scope open><summary class="sh">'
                 f'<h3>{"The axioms" if n == 0 else "The blocks"}</h3><span class="meta">{len(bl)} in this layer</span>{CTL}</summary>')
        if secs.get('The blocks'):
            h.append('<div class="prose">' + md_html(secs['The blocks']) + '</div>')
        h.append('<div class="grid blocks">')
        for bi, b in enumerate(bl):
            h.append(f'<article class="box blk" id="b-{b["id"]}" style="--t:{round((bi * 137.508) % 360)}"><h4 class="bt"><span>{html.escape(b["name"])}</span>'
                     f'<small>{b["id"]} · {b["kind"]}</small></h4><div class="bb">')
            if b['needs']:
                h.append('<p class="built">Built from: ' + ' · '.join(blink(q) for q in b['needs']) + '</p>')
                if b['glue']:
                    h.append(f'<p class="glue">The glue: {inline(b["glue"])}</p>')
            prose = t['blocks'].get(b['id']) if t else None
            h.append(md_html(prose, story_open=(n == 0)) if prose else f'<p>{inline(b["means"])}</p>')
            s = block_methods.get(b['id'])
            if s:
                h.append(code_box(s['lines'], defs, 'b-' + b['id'], open_=(n == 0)))
            ub = used_by.get(b['id'], [])
            pr = probs_of.get(b['id'], [])
            if ub or pr:
                seg = []
                if ub:
                    seg.append('Blocks: ' + ' · '.join(blink(q) for q in sorted(ub, key=lambda q: (blocks[q]['layer'], q))))
                if pr:
                    seg.append('Problems: ' + ' '.join(plink(x) for x in sorted(pr)[:60]) + (f' and {len(pr) - 60} more' if len(pr) > 60 else ''))
                counts = ' · '.join(x for x in (f'{len(ub)} blocks' if ub else '', f'{len(pr)} problems' if pr else '') if x)
                h.append(f'<details class="more"><summary>Used by <small>{counts}</small></summary><p class="used">' + '<br>'.join(seg) + '</p></details>')
            h.append('</div></article>')
            index.append({'k': 'b', 'id': b['id'], 't': b['name'], 'l': n})
        h.append('</div></details>')

        # the problems, in groups by what they add on top of their block
        h.append(f'<details class="sec" id="layer-{n}-problems" data-scope open><summary class="sh">'
                 f'<h3>The problems that stand on it</h3><span class="meta">{len(ps)} in this layer</span>{CTL}</summary>')
        if secs.get('The problems'):
            h.append('<div class="prose">' + md_html(secs['The problems']) + '</div>')
        psec = {s['key']: s for s in parsed.get((n, True), {'sections': []})['sections'] if s['kind'] == 'problem'}
        per = collections.Counter(p['delta'] for p in ps)
        cur = None
        for p in ps:
            if p['delta'] != cur:
                if cur is not None:
                    h.append('</div></details>')
                cur = p['delta']
                h.append(f'<details class="grp" data-scope open><summary class="dl"><h4>{html.escape(cur)}</h4>'
                         f'<span class="meta">{per[cur]} problems</span>{CTL}</summary><div class="grid probs">')
            s = psec.get(str(p['id']))
            tag = 'premium' if p['premium'] else ('title only' if p['id'] in tonly else '')
            chips = f'<span class="chip d-{html.escape(p["diff"]).lower()}">{html.escape(p["diff"])}</span>'
            if tag:
                chips += f'<span class="chip {"tg-premium" if p["premium"] else "tg-title"}">{tag}</span>'
            h.append(f'<article class="box prob" id="p-{p["id"]}"><h5 class="pt"><span>{p["id"]}. {html.escape(p["title"])}</span>'
                     f'<span class="chips">{chips}</span></h5><div class="bb">')
            h.append('<p class="built">Stands on: ' + blink(p['main']) + (' · also ' + ' · '.join(blink(a) for a in p['also']) if p['also'] else '') + '</p>')
            if p['premium']:
                h.append(practice_line(p))
            if s and s['ask']:
                h.append(f'<p class="ask">{inline(s["ask"])}</p>')
            if s and s['methods']:
                h.append(code_box(s['lines'], defs, 'p-' + str(p['id'])))
            elif n in written and not tag:
                h.append('<p class="todo">Not written yet.</p>')
            for d in (s['doubts'] if s else []):
                h.append(f'<p class="doubt">Doubt: {inline(d)}</p>')
            h.append('</div></article>')
            index.append({'k': 'p', 'id': p['id'], 't': p['title'], 'l': n})
        if cur is not None:
            h.append('</div></details>')
        h.append('</details>')

        if secs.get('Where it leads'):
            h.append('<div class="grid intro">' + note('Where it leads', md_html(secs['Where it leads'])) + '</div>')
        prev = f'<a href="#layer-{n - 1}">&larr; {layer_label(n - 1)}</a>' if n > 0 else '<span></span>'
        nxt = f'<a href="#layer-{n + 1}">{layer_label(n + 1)} &rarr;</a>' if n + 1 < nlayers else '<span></span>'
        h.append(f'<nav class="pn">{prev}<a href="#top">top</a>{nxt}</nav></details>')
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


HEAD = '''<section class="hero"><div class="rb"></div><h1>The Axioms and the Layers</h1>
<p class="meta">%STATS%</p>
<p>Twenty-four axioms, and every other block built one layer above the highest block it needs. Read from the first axiom to the top layer, or jump: every call in the code links back to where it is defined.</p>
<p>Premium problems, the ones LeetCode locks, have a number and a title here and no statement and no code. Under each one the book names free problems with code to practice instead. Many premium problems can also be found by title on LintCode, free to read there without an account; its version can differ a little.</p>
<p>Click or tap a heading to fold it. Expand all opens everything under that heading, and Collapse all closes its code boxes. Every code box has a Copy button.</p></section>
%TOC%
'''

TEMPLATE = r'''<!DOCTYPE html>
<html lang="en" data-theme="light"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>The Axioms and the Layers</title>
<style>
:root{--h:210;--bg:#eef2f8;--fg:#18202c;--mut:#566173;--line:#d5dce8;--acc:#1c5fb0;--card:#fff;--code:#fffdf7;--hd:rgba(255,255,255,.95);--gbg:#fff4d1;--gbd:#e8b923;--gfg:#5c4300;color-scheme:light}
html[data-theme=dark]{--bg:#10141b;--fg:#e7eaf0;--mut:#9ba6b8;--line:#2a3342;--acc:#8cb9f2;--card:#171d27;--code:#0f131a;--hd:rgba(16,20,27,.95);--gbg:#3a2f0c;--gbd:#8a6d12;--gfg:#f3dc9a;color-scheme:dark}
*{box-sizing:border-box}
body{margin:0;background:var(--bg);color:var(--fg);font:15px/1.5 Georgia,'Times New Roman',serif;-webkit-text-size-adjust:100%}
[hidden]{display:none!important}
[id]{scroll-margin-top:6.3rem}
a{color:var(--acc)}
summary{list-style:none;cursor:pointer}summary::-webkit-details-marker{display:none}
summary::before{content:'\25B8';display:inline-block;width:1.05em;flex:none}
details[open]>summary::before{content:'\25BE'}
small{font:12px system-ui,sans-serif}
header{position:sticky;top:0;z-index:30;background:var(--hd);border-bottom:1px solid var(--line);padding:.35rem .5rem .3rem;font:13px system-ui,sans-serif;-webkit-backdrop-filter:blur(6px);backdrop-filter:blur(6px)}
.r1{display:flex;gap:.3rem;align-items:center}
.r1 input{flex:1 1 6rem;min-width:0;padding:.4rem .6rem;font:14px system-ui,sans-serif;border:1px solid var(--line);border-radius:.4rem;background:var(--card);color:var(--fg)}
.gb{flex:none;padding:.4rem .6rem;border-radius:.4rem;border:1.5px solid var(--acc);background:var(--card);color:var(--acc);font:700 12.5px system-ui,sans-serif;cursor:pointer;white-space:nowrap}
.gb:hover{background:var(--acc);color:#fff}
.r2{display:flex;gap:.3rem;align-items:center;overflow-x:auto;white-space:nowrap;margin-top:.3rem;padding-bottom:2px;-webkit-overflow-scrolling:touch}
.gbs{position:sticky;left:0;z-index:2;display:flex;gap:.3rem;flex:none;padding-right:.35rem;background:var(--hd)}
.bar{display:flex;gap:.3rem}
.bar a{flex:none;padding:.2rem .7rem;border-radius:1rem;text-decoration:none;font:700 13px system-ui,sans-serif;background:hsl(var(--h) 90% 91%);border:1.5px solid hsl(var(--h) 60% 60%);color:hsl(var(--h) 75% 20%)}
.bar a.dim{opacity:.5}
html[data-theme=dark] .bar a{background:hsl(var(--h) 30% 20%);border-color:hsl(var(--h) 40% 42%);color:hsl(var(--h) 85% 86%)}
#hits{max-height:40vh;overflow:auto}#hits a{display:block;padding:.25rem .2rem;text-decoration:none}
main{width:100%;max-width:none;margin:0;padding:.5rem .6rem 3rem}
.hero{background:var(--card);border:1px solid var(--line);border-radius:.7rem;overflow:hidden;padding:0 .9rem .5rem}
.rb{height:8px;margin:0 -.9rem .5rem;background:linear-gradient(90deg,hsl(40 85% 58%),hsl(210 80% 58%),hsl(135 60% 46%),hsl(270 70% 62%),hsl(335 78% 62%),hsl(175 65% 44%),hsl(20 85% 58%),hsl(240 70% 62%),hsl(300 65% 60%),hsl(95 60% 48%))}
.hero h1{margin:.2rem 0;font:800 1.55rem/1.2 system-ui,sans-serif}
.hero p{margin:.3rem 0;max-width:90rem}
.meta{font:13px system-ui,sans-serif;color:var(--mut)}
.toc{margin:.5rem 0;background:var(--card);border:1px solid var(--line);border-radius:.55rem;padding:.4rem .7rem}
.toc>summary{font:700 14px system-ui,sans-serif;color:var(--acc)}
.toc ol{margin:.4rem 0;padding-left:1.4rem;columns:17rem;column-gap:1.4rem;font:14px/1.4 system-ui,sans-serif}
.toc li{margin-bottom:.25rem}.toc ul{padding-left:1rem;font-size:13px}
.lay{--c1:hsl(var(--h) 92% 96%);--c2:hsl(var(--h) 85% 90%);--c3:hsl(var(--h) 65% 78%);--c4:hsl(var(--h) 70% 22%);--c5:hsl(var(--h) 62% 38%);margin:.8rem 0 1.4rem;border:2px solid var(--c5);border-radius:.75rem;background:var(--c1);padding-bottom:.5rem}
html[data-theme=dark] .lay{--c1:hsl(var(--h) 30% 13%);--c2:hsl(var(--h) 32% 20%);--c3:hsl(var(--h) 30% 31%);--c4:hsl(var(--h) 85% 85%);--c5:hsl(var(--h) 50% 36%)}
.lay a{color:var(--c4)}.lay a.call{text-decoration:none;border-bottom:1px dotted var(--c5)}
.lay>.grid,.lay>.sec,.lay>.pn,.lay>.pad{margin-left:.6rem;margin-right:.6rem}
.lh{display:flex;flex-wrap:wrap;align-items:center;gap:.25rem .7rem;padding:.55rem .75rem;background:var(--c5);color:#fff;border-radius:.55rem .55rem 0 0}
.lay:not([open]){padding-bottom:0}.lay:not([open])>.lh{border-radius:.55rem}
.lh h2{margin:0;font:800 1.3rem/1.2 system-ui,sans-serif}
.lh .meta{color:rgba(255,255,255,.88)}
.ctl{display:flex;gap:.3rem;margin-left:auto}
.ctl button{font:700 12px system-ui,sans-serif;padding:.24rem .55rem;border-radius:.3rem;cursor:pointer;border:1px solid var(--c5);background:var(--card);color:var(--c4);white-space:nowrap}
.lh .ctl button{background:rgba(255,255,255,.2);border-color:rgba(255,255,255,.65);color:#fff}
.ctl button:hover{filter:brightness(.93)}
.sec{margin-top:.4rem;margin-bottom:.2rem}
.sh{display:flex;flex-wrap:wrap;align-items:center;gap:.2rem .6rem;margin:.3rem 0;padding:.4rem .7rem;background:var(--c2);border-left:8px solid var(--c5);border-radius:.4rem;color:var(--c4)}
.sh h3{margin:0;font:800 1.1rem/1.25 system-ui,sans-serif}
.sh .meta{color:var(--c4);opacity:.75}
.dl{display:flex;flex-wrap:wrap;align-items:center;gap:.2rem .6rem;margin:.5rem 0 .1rem;padding:.2rem .1rem;border-bottom:2.5px solid var(--c3);color:var(--c4)}
.dl h4{margin:0;font:800 .98rem system-ui,sans-serif;text-transform:capitalize}
.dl .meta{color:var(--c4);opacity:.75}
.prose{margin:.2rem .3rem}.prose p{margin:.3rem 0}
.grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(min(100%,var(--min,27rem)),1fr));gap:.55rem;align-items:start;margin:.45rem 0}
.blocks{--min:30rem}.probs{--min:26rem}.intro{--min:22rem}
.box{background:var(--card);border:1px solid var(--c3);border-radius:.55rem;overflow:hidden;min-width:0}
.blk{border-left:5px solid var(--c5)}
.prob{content-visibility:auto;contain-intrinsic-size:auto 120px}
.bt,.pt,.nt{margin:0;padding:.32rem .6rem;font:700 .98rem/1.3 system-ui,sans-serif;color:var(--c4);display:flex;gap:.5rem;align-items:baseline;justify-content:space-between}
.bt{background:var(--c3)}.pt,.nt{background:var(--c2)}
.bt small,.pt small{font-weight:600;opacity:.8;white-space:nowrap}
.bb{padding:.35rem .6rem .5rem}.bb p{margin:.3rem 0}.bb ul{margin:.3rem 0;padding-left:1.15rem}.bb li{margin:.12rem 0}
.built,.glue,.used,.links,.twin{font:13px/1.45 system-ui,sans-serif;color:var(--mut)}
.links{max-height:9rem;overflow:auto}
.twin{background:var(--gbg);border-left:4px solid var(--gbd);color:var(--gfg);padding:.3rem .5rem;border-radius:.3rem}.twin a{color:inherit;font-weight:700}
.blk{background:hsl(var(--t,var(--h)) 85% 96%)}html[data-theme=dark] .blk{background:hsl(var(--t,var(--h)) 22% 15%)}
.fact,.logic{margin:.4rem 0;padding:.3rem .55rem;border-radius:.4rem;border:1px solid var(--fb);background:var(--fbg);color:var(--fc)}
.fact{--fb:#e0b020;--fbg:#fff4d1;--fc:#4a3600}.logic{--fb:#6f9fdc;--fbg:#e4effc;--fc:#163050}
html[data-theme=dark] .fact{--fbg:#3a2f0c;--fc:#f3dc9a}html[data-theme=dark] .logic{--fbg:#14263d;--fc:#cfe0f7}
.fact p,.logic p{margin:.15rem 0}
.tag{font:700 10.5px/1 system-ui,sans-serif;letter-spacing:.04em;text-transform:uppercase;margin-right:.4rem;padding:.14rem .45rem;border-radius:1em;background:var(--card);color:var(--fc);border:1px solid var(--fb)}
details.story{margin:.4rem 0}details.story>summary{cursor:pointer;font-weight:700}
details.more{margin:.35rem 0}details.more>summary{cursor:pointer;font:600 13px system-ui,sans-serif;color:var(--mut)}
.ask{font:15px/1.45 Georgia,serif}
.todo,.doubt{font:13px system-ui,sans-serif;color:#a24b1a}html[data-theme=dark] .todo,html[data-theme=dark] .doubt{color:#f0a070}
.chips{display:flex;gap:.25rem;flex:none}
.chip{font:700 11px/1 system-ui,sans-serif;padding:.2rem .45rem;border-radius:1rem;white-space:nowrap}
.d-easy{background:#d6f3dc;color:#17582a}.d-medium{background:#ffefc2;color:#6f4b00}.d-hard{background:#fcd9d9;color:#86191b}
.tg-premium{background:#ffe08a;color:#5c4000;border:1px solid #e0b436}.tg-title{background:#e4e8ef;color:#434d5c}
html[data-theme=dark] .d-easy{background:#1d4a2a;color:#bfeacb}html[data-theme=dark] .d-medium{background:#4a3a0c;color:#f6dc94}html[data-theme=dark] .d-hard{background:#561f22;color:#f6c3c3}
html[data-theme=dark] .tg-premium{background:#5a4510;color:#ffe08a;border-color:#8a6d12}html[data-theme=dark] .tg-title{background:#2c3442;color:#c4cbd8}
.cd{margin:.4rem 0}
.cd>summary{display:flex;align-items:center;gap:.4rem;padding:.25rem .5rem;background:var(--c2);border:1px solid var(--c3);border-radius:.35rem;font:700 12.5px system-ui,sans-serif;color:var(--c4)}
.cd[open]>summary{border-radius:.35rem .35rem 0 0}
.cd>summary small{font-weight:600;opacity:.75}
.cp{margin-left:auto;font:700 11.5px system-ui,sans-serif;padding:.2rem .6rem;border-radius:.3rem;border:1px solid var(--c5);background:var(--card);color:var(--c4);cursor:pointer}
.cp.ok{background:var(--c5);color:#fff}
pre.code{margin:0;padding:.5rem .6rem;background:var(--code);border:1px solid var(--c3);border-top:0;border-radius:0 0 .35rem .35rem;white-space:pre-wrap;overflow-wrap:anywhere;font:12.5px/1.42 ui-monospace,SFMono-Regular,Menlo,Consolas,monospace;tab-size:4;color:var(--fg)}
pre.code .cm{color:var(--mut)}
code{font:.92em ui-monospace,SFMono-Regular,Menlo,Consolas,monospace}
sup{font-size:.65em;color:var(--mut)}
.lab{font:700 11px system-ui,sans-serif;padding:.05rem .4rem;border-radius:1rem;background:#e4e8ef;color:#434d5c}
.lab-documented{background:#d6f3dc;color:#17582a}.lab-independent{background:#d9e8ff;color:#1b4a8a}.lab-folklore{background:#ffe6c4;color:#78410a}
.src{font:13px system-ui,sans-serif;color:var(--mut)}
.pn{display:flex;justify-content:space-between;gap:.5rem;margin-top:.9rem;margin-bottom:.2rem;font:700 14px system-ui,sans-serif}
.pn a{padding:.3rem .85rem;border-radius:1rem;background:var(--c2);border:1.5px solid var(--c3);text-decoration:none;color:var(--c4)}
@media (max-width:600px){main{padding:.35rem .35rem 3rem}.lh h2{font-size:1.15rem}.lay>.grid,.lay>.sec,.lay>.pn,.lay>.pad{margin-left:.35rem;margin-right:.35rem}.hero{padding:0 .6rem .4rem}.rb{margin:0 -.6rem .4rem}}
</style></head><body id="top" data-scope>
<header>
<div class="r1"><input id="q" type="search" placeholder="Search a problem number or title" autocomplete="off">
<button class="gb" type="button" id="fs" hidden>Full screen</button><button class="gb" type="button" id="th">Dark</button></div>
<div class="r2"><span class="gbs"><button class="gb" type="button" data-act="open">Expand all</button><button class="gb" type="button" data-act="close">Collapse all</button></span><span class="bar">%NAV%</span></div>
<div id="hits"></div>
</header>
<main>
%HEAD%
%BODY%
</main>
<script>
(function(){
var IDX=%INDEX%,FILES=%FILES%;
var q=document.getElementById('q'),hits=document.getElementById('hits'),root=document.documentElement;
function reveal(t){
  var d=t.closest('details');
  while(d){d.open=true;d=d.parentElement?d.parentElement.closest('details'):null;}
  if(t.classList&&t.classList.contains('box')){var c=t.querySelector('details.cd');if(c)c.open=true;}
}
function setAll(sc,open){
  if(open&&sc.tagName==='DETAILS')sc.open=true;
  var ds=sc.querySelectorAll('details');
  for(var i=0;i<ds.length;i++){var d=ds[i];if(open)d.open=true;else if(d.classList.contains('cd'))d.open=false;}
}
function copy(text,btn){
  function done(ok){
    var o=btn.getAttribute('data-l');if(!o){o=btn.textContent;btn.setAttribute('data-l',o);}
    btn.textContent=ok?'Copied':'Copy failed';btn.classList.toggle('ok',ok);
    setTimeout(function(){btn.textContent=o;btn.classList.remove('ok');},1300);
  }
  function legacy(){
    try{
      var ta=document.createElement('textarea');ta.value=text;ta.setAttribute('readonly','');
      ta.style.cssText='position:fixed;top:0;left:0;opacity:0';document.body.appendChild(ta);
      ta.select();ta.setSelectionRange(0,text.length);var ok=document.execCommand('copy');
      document.body.removeChild(ta);done(ok);
    }catch(e){done(false);}
  }
  if(navigator.clipboard&&navigator.clipboard.writeText){
    try{navigator.clipboard.writeText(text).then(function(){done(true);},legacy);}catch(e){legacy();}
  }else legacy();
}
document.addEventListener('click',function(e){
  var t=e.target;if(!t||!t.closest)return;
  var b=t.closest('button');
  if(b){
    if(b.classList.contains('cp')){
      e.preventDefault();var d=b.closest('details'),pre=d&&d.querySelector('pre');
      if(pre)copy(pre.textContent,b);return;
    }
    var act=b.getAttribute('data-act');
    if(act){e.preventDefault();setAll(b.closest('[data-scope]')||document.body,act==='open');return;}
  }
  var a=t.closest('a[href^="#"]');
  if(a){var el=document.getElementById(decodeURIComponent(a.getAttribute('href').slice(1)));if(el)reveal(el);}
});
q.addEventListener('input',function(){
  var s=q.value.trim().toLowerCase();hits.innerHTML='';if(!s)return;var n=0;
  for(var i=0;i<IDX.length&&n<30;i++){
    var e=IDX[i];var hay=(e.k==='p'?String(e.id)+' ':'')+e.t.toLowerCase();
    if((e.k==='p'&&String(e.id)===s)||hay.indexOf(s)>=0){
      var a=document.createElement('a');
      a.href=(FILES[e.l]&&location.pathname.split('/').pop()!==FILES[e.l]?FILES[e.l]:'')+(e.k==='p'?'#p-':'#b-')+e.id;
      a.textContent=(e.k==='p'?e.id+'. ':'')+e.t+' (layer '+e.l+')';
      a.onclick=function(){
        var id=this.getAttribute('href').split('#')[1];hits.innerHTML='';q.value='';
        var t=document.getElementById(id);if(t)reveal(t);
      };
      hits.appendChild(a);n++;
    }
  }
});
function openHash(){var h=location.hash.slice(1);if(!h)return;var t=document.getElementById(decodeURIComponent(h));if(t){reveal(t);t.scrollIntoView();}}
window.addEventListener('hashchange',openHash);openHash();
var fs=document.getElementById('fs'),de=document.documentElement;
if(document.fullscreenEnabled||document.webkitFullscreenEnabled){
  fs.hidden=false;
  fs.onclick=function(){
    try{
      var on=document.fullscreenElement||document.webkitFullscreenElement,p;
      if(on)p=(document.exitFullscreen||document.webkitExitFullscreen).call(document);
      else p=(de.requestFullscreen||de.webkitRequestFullscreen).call(de);
      if(p&&p.catch)p.catch(function(){});
    }catch(err){}
  };
}
var th=document.getElementById('th');
function setTheme(m){root.setAttribute('data-theme',m);th.textContent=m==='dark'?'Light':'Dark';try{localStorage.setItem('atlas-theme',m);}catch(err){}}
var saved='light';try{saved=localStorage.getItem('atlas-theme')||'light';}catch(err){}
setTheme(saved==='dark'?'dark':'light');
th.onclick=function(){setTheme(root.getAttribute('data-theme')==='dark'?'light':'dark');};
})();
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
