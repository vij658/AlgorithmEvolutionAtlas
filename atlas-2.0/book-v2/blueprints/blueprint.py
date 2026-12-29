# V14 · 2026-12-29 04:21 CST
"""Blueprints: one PDF per track, the whole table of contents and one sentence on every line.

    python3 -I blueprints/blueprint.py algorithms|system-design|ai|genai|all  [--out DIR] [--version N]

Run from inside atlas-2.0/book-v2. Reads the registry and the books (read only) and the one-line files in this folder.
The look is the look of the books: page of a 13.3 inch e-ink tablet (8 by 10.65 inches), strong colours, dark outlines.
Every PDF starts with its version and a timestamp, and the name carries the date and the version.
"""
import csv
import html
import pathlib
import re
import shlex
import subprocess
import sys
import datetime

HERE = pathlib.Path(__file__).resolve().parent
BOOKV2 = HERE.parent
ATLAS = BOOKV2.parent                      # atlas-2.0
REPO = ATLAS.parent
CHROME = '/usr/bin/google-chrome'
OUT = pathlib.Path('/home/claude/atlas2-staging/editions/blueprints')

# strong fill, dark outline: the same pairs as style/book.css
COL = {
    'orange': ('#f5ae55', '#8f4a00'), 'blue': ('#7db1f2', '#123f8c'), 'green': ('#8fd36a', '#1f5f0b'),
    'pink': ('#ec92cd', '#800f67'), 'teal': ('#63d0c2', '#0b5f57'), 'lilac': ('#b7a0ef', '#43229a'),
    'yellow': ('#f5d03c', '#735b00'), 'grey': ('#c6c6c6', '#2e2e2e'), 'tan': ('#dbb66e', '#6b4a0f'),
}


def esc(s):
    return html.escape(str(s), quote=True)


def csv_rows(path):
    with open(path, encoding='utf-8') as f:
        return list(csv.DictReader(line for line in f if not line.startswith('#')))


def now_stamp():
    t = datetime.datetime.now(datetime.timezone(datetime.timedelta(hours=-6)))
    return t.strftime('%Y-%m-%d %H:%M CST'), t.strftime('%Y-%m-%d')


# ---------------------------------------------------------------------------------------------------------------
# the page

CSS = """
@page { size: 8in 10.65in; }
html { font-size: 10pt; }
body { font-family: Georgia, 'Gelasio', 'DejaVu Serif', serif; color: #111; line-height: 1.34; margin: 0;
       -webkit-print-color-adjust: exact; print-color-adjust: exact; }
h1, h2, h3, .kick, .n, .vline, .meta, .legend, .count { font-family: 'Fira Sans', 'DejaVu Sans', Arial, sans-serif; }
.vline { font-size: 8pt; color: #222; margin: 0 0 .5em; }
.title { border: 3px solid #333; border-radius: .5em; padding: .55em .9em .65em; margin: 0 0 .8em; }
.title .kick { font-size: .72em; letter-spacing: .09em; text-transform: uppercase; color: #222; }
.title h1 { font-size: 1.95em; line-height: 1.12; margin: .08em 0 .12em; }
.title .sub { font-size: 1.02em; margin: 0; color: #111; }
.facts { display: flex; flex-wrap: wrap; gap: .35em .45em; margin: .55em 0 .1em; }
.count { font-size: .78em; border: 1.5px solid #333; border-radius: .7em; padding: .05em .65em; background: #fff; }
.about { margin: .2em 0 .7em; font-size: .95em; }
.about p { margin: .3em 0; }
.legend { font-size: .72em; color: #222; margin: .1em 0 .6em; }
h2.band { font-size: 1.12em; margin: 1.15em 0 .25em; padding: .28em .7em; border: 2.5px solid #333; border-radius: .35em;
          break-after: avoid; page-break-after: avoid; display: flex; justify-content: space-between; align-items: baseline; gap: .8em; }
h2.band .cnt { font-size: .72em; font-weight: normal; white-space: nowrap; }
.lead { margin: .15em 0 .35em; font-style: italic; font-size: .96em; break-after: avoid; page-break-after: avoid; }
h3.grp { font-size: .86em; letter-spacing: .06em; text-transform: uppercase; margin: .8em 0 .1em; padding-bottom: .1em;
         border-bottom: 2px solid #333; break-after: avoid; page-break-after: avoid; }
.e { display: grid; grid-template-columns: 2.7em 1fr; column-gap: .45em; padding: .13em 0 .14em; border-bottom: 1px dotted #888;
     break-inside: avoid; page-break-inside: avoid; }
.e .n { text-align: right; font-size: .74em; color: #333; padding-top: .28em; white-space: nowrap; }
.e .t b { font-family: 'Fira Sans', 'DejaVu Sans', Arial, sans-serif; font-weight: 700; font-size: .96em; }
.e .meta { font-size: .72em; color: #333; white-space: normal; }
.e .mk { font-family: 'Fira Sans', 'DejaVu Sans', sans-serif; font-size: .72em; font-weight: 700; border: 1.5px solid #333; border-radius: .5em;
         padding: 0 .35em; margin-left: .35em; background: #fff; white-space: nowrap; }
.e.dim .t { color: #222; }
.note { font-size: .88em; border-left: 6px solid #333; padding: .1em .7em; margin: .5em 0; background: #e2e2e2; }
"""


def entry(e):
    """One line of the contents: number, title, one sentence, a small note."""
    n = esc(e.get('n', ''))
    t = esc(e['t'])
    s = esc(e.get('s', ''))
    mk = ''.join(f'<span class="mk">{esc(m)}</span>' for m in e.get('mk', []))
    meta = f' <span class="meta">{esc(e["meta"])}</span>' if e.get('meta') else ''
    sent = f' &ndash; {s}' if s else ''
    return f'<div class="e"><div class="n">{n}</div><div class="t"><b>{t}</b>{sent}{meta}{mk}</div></div>'


def section(sec, ident):
    fill, line = COL[sec.get('color', 'grey')]
    cnt = f'<span class="cnt">{esc(sec["count"])}</span>' if sec.get('count') else ''
    out = [f'<h2 class="band" id="{ident}" style="background:{fill};border-color:{line}"><span>{esc(sec["title"])}</span>{cnt}</h2>']
    if sec.get('lead'):
        out.append(f'<p class="lead">{esc(sec["lead"])}</p>')
    for g in sec.get('groups', []):
        if g.get('title'):
            out.append(f'<h3 class="grp" style="border-color:{line}">{esc(g["title"])}</h3>')
        if g.get('lead'):
            out.append(f'<p class="lead">{esc(g["lead"])}</p>')
        out.extend(entry(e) for e in g['entries'])
    return '\n'.join(out)


def page_html(doc, stamp):
    fill, line = COL[doc.get('color', 'yellow')]
    facts = ''.join(f'<span class="count">{esc(f)}</span>' for f in doc.get('facts', []))
    about = ''.join(f'<p>{esc(p)}</p>' for p in doc.get('about', []))
    body = [
        f'<div class="vline">V{doc["version"]} · {esc(stamp)}</div>',
        f'<div class="title" style="background:{fill};border-color:{line}"><div class="kick">{esc(doc["kick"])}</div>'
        f'<h1>{esc(doc["title"])}</h1><p class="sub">{esc(doc["sub"])}</p><div class="facts">{facts}</div></div>',
        f'<div class="about">{about}</div>',
    ]
    if doc.get('legend'):
        body.append(f'<p class="legend">{esc(doc["legend"])}</p>')
    for i, sec in enumerate(doc['sections']):
        body.append(section(sec, f's{i + 1}'))
    for p in doc.get('closing', []):
        body.append(f'<p class="note">{esc(p)}</p>')
    return f'<!DOCTYPE html><html lang="en"><head><meta charset="utf-8"><title>{esc(doc["title"])}</title><style>{CSS}</style></head><body>' + '\n'.join(body) + '</body></html>'


def render_pdf(html_path, pdf_path, short, ver, stamp):
    from playwright.sync_api import sync_playwright
    style = "font:7pt 'Fira Sans','DejaVu Sans',sans-serif;color:#555;width:100%;padding:0 .55in;"
    head = f'<div style="{style}display:flex;justify-content:space-between"><span>{esc(short)}</span><span>{ver} · {esc(stamp)}</span></div>'
    foot = f'<div style="{style}text-align:center;font-size:8pt"><span class="pageNumber"></span></div>'
    with sync_playwright() as p:
        b = p.chromium.launch(args=['--no-sandbox'], executable_path=CHROME)
        pg = b.new_page(viewport={'width': 662, 'height': 912})
        pg.emulate_media(media='print')
        pg.goto('file://' + str(html_path), wait_until='load', timeout=0)
        pg.pdf(path=str(pdf_path), width='8in', height='10.65in', print_background=True, display_header_footer=True,
               header_template=head, footer_template=foot, tagged=False,
               margin={'top': '0.55in', 'bottom': '0.6in', 'left': '0.55in', 'right': '0.55in'})
        b.close()


def bookmarks(pdf_path, doc, stamp):
    """Chrome writes the anchors of the page as named destinations; use them for the bookmarks."""
    import pikepdf
    from pikepdf import OutlineItem
    with pikepdf.open(pdf_path, allow_overwriting_input=True) as pdf:
        pages = {pg.objgen: i for i, pg in enumerate(pdf.pages)}
        raw = {}
        dests = pdf.Root.get('/Dests')
        if dests is not None:
            for k in dests.keys():
                raw[str(k).lstrip('/')] = dests[k]
        names = pdf.Root.get('/Names')
        if names is not None and '/Dests' in names:
            def walk(node):
                if '/Names' in node:
                    arr = node['/Names']
                    for i in range(0, len(arr), 2):
                        raw[str(arr[i])] = arr[i + 1]
                for kid in node.get('/Kids', []):
                    walk(kid)
            walk(names['/Dests'])
        where = {}
        for name, d in raw.items():
            if isinstance(d, pikepdf.Dictionary):
                d = d['/D']
            try:
                where[name] = pages[d[0].objgen]
            except Exception:
                pass
        with pdf.open_outline() as o:
            o.root.append(OutlineItem('Title', 0))
            for i, sec in enumerate(doc['sections']):
                p = where.get(f's{i + 1}')
                if p is not None:
                    o.root.append(OutlineItem(sec['title'], p))
        pdf.docinfo['/Title'] = f'{doc["title"]} (V{doc["version"]})'
        pdf.docinfo['/Subject'] = f'V{doc["version"]} · {stamp}'
        pdf.docinfo['/Author'] = 'Algorithm Evolution Atlas'
        pdf.save(pdf_path)
    return where


# ---------------------------------------------------------------------------------------------------------------
# the algorithms track: the book (read only) and the registry tree

def book_items():
    """Everything the book's chapter files declare, in book order."""
    out = {'part': [], 'axiom': [], 'shelf': [], 'problem': [], 'block': [], 'chapter': []}
    cur_part = None
    for f in sorted((BOOKV2 / 'chapters').glob('*.md')):
        in_code = False
        for line in f.read_text(encoding='utf-8').splitlines():
            if line.startswith('```'):
                in_code = not in_code
            if in_code or not line.startswith('@@'):
                continue
            try:
                tok = shlex.split(line)
            except ValueError:
                continue
            kind = tok[0][2:]
            if kind == 'part':
                cur_part = {'key': tok[1], 'title': tok[2], 'color': tok[3]}
                out['part'].append(cur_part)
            elif kind == 'axiom':          # @@axiom N key "Title" ID "line"
                out['axiom'].append({'n': int(tok[1]), 'key': tok[2], 'title': tok[3], 'id': tok[4], 'line': tok[5], 'part': cur_part})
            elif kind == 'shelf':          # @@shelf N key "Title" "line"
                out['shelf'].append({'n': int(tok[1]), 'key': tok[2], 'title': tok[3], 'line': tok[4]})
            elif kind == 'problem':        # @@problem N LC key "Title" "line" stands=...
                stands = [t for t in tok[6:] if t.startswith('stands=')]
                out['problem'].append({'n': int(tok[1]), 'lc': tok[2], 'key': tok[3], 'title': tok[4], 'line': tok[5],
                                       'stands': stands[0][7:].split(',') if stands else []})
            elif kind == 'block':          # @@block N key "Title" ID "line" needs=...
                out['block'].append({'n': int(tok[1]), 'key': tok[2], 'title': tok[3], 'id': tok[4], 'line': tok[5]})
            elif kind == 'chapter':
                out['chapter'].append({'key': tok[1], 'title': tok[2], 'color': tok[3] if len(tok) > 3 else 'yellow'})
    return out


TREE_RE = re.compile(r'^- \*\*(?P<name>.+?)\*\* `(?P<id>I-[A-Z0-9]+)` \((?P<kind>[a-z]+); (?P<np>\d+) problem\(s\)\)')

# blocks the registry holds without a sentence of their own yet
MISSING = {
    'I-A0322': 'Always hang the shorter of two trees under the taller one when joining groups, so the trees stay shallow.',
    'I-A0125': 'Run a slow and a fast pointer along a chain: if they ever meet, the chain loops back on itself.',
    'I-A0241': 'Rebalance a search tree after an insert or a delete by turning a node and its child, so that heights differ by at most one.',
    'I-A0324': 'Grow a spanning tree of least total length from one node, always adding the cheapest edge that reaches a new node, using a heap.',
    'I-A0270': 'Colour nodes white, grey or black during a depth-first search: meeting a grey node means a cycle.',
    'I-A0361': 'Find a path through every node exactly once with a table over the set of nodes visited and the last one.',
    'I-A0296': 'Relax the edges in topological order, so each node\'s shortest distance is final when it is reached.',
    'I-A0478': 'Cut a polygon into triangles at the least total cost with a table over stretches, as in matrix chain multiplication.',
    'I-A0306': 'The same sweep as the shortest path in a DAG, keeping the largest total instead of the smallest.',
    'I-A0393': 'Count the ways to make a total from coin values with a table over totals that adds one coin value at a time.',
    'I-A0431': 'Count the paths that leave a grid within a given number of moves: a table over the move count and the cell.',
    'I-A0496': 'Count the ways to tile a board with dominoes row by row, with a bitmask of the cells of the row already filled.',
}


def registry_tree():
    """The registry as the layers book sees it: ({layer: [block]}, problems per layer). Read only."""
    import importlib.util
    sys.path.insert(0, str(ATLAS / 'layers'))
    spec = importlib.util.spec_from_file_location('layers_build', ATLAS / 'layers' / 'build.py')
    lb = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(lb)
    blocks, problems = lb.load_tree(ATLAS)
    tmp = pathlib.Path('/tmp/blueprint-tree.txt')
    subprocess.run([sys.executable, '-I', str(ATLAS / 'tools' / 'walk.py'), 'tree', '--out', str(tmp)], check=True,
                   cwd=str(ATLAS), capture_output=True)
    np_ = {}
    for line in tmp.read_text(encoding='utf-8').splitlines():
        m = TREE_RE.match(line)
        if m:
            np_[m.group('id')] = int(m.group('np'))
    cats = {r['idea_id']: r['category'] for r in csv_rows(ATLAS / 'data' / 'ideas.csv')}
    layers = {}
    for b in sorted(blocks.values(), key=lambda b: (b['layer'], -np_.get(b['id'], 0), b['name'].lower())):
        means = b['means'].strip() or MISSING.get(b['id'], '')
        layers.setdefault(b['layer'], []).append({'id': b['id'], 'name': b['name'], 'kind': b['kind'], 'np': np_.get(b['id'], 0),
                                                  'means': means, 'cat': cats.get(b['id']) or 'Miscellaneous'})
    counts = {}
    for p in problems.values():
        counts[p['layer']] = counts.get(p['layer'], 0) + 1
    return layers, counts, len(problems)


def first_sentence(s, limit=190):
    s = ' '.join(s.split())
    s = re.sub(r'\s*(Anchors?|Referee|Source|Sources):.*', '', s)
    if len(s) <= limit:
        return s
    cut = s[:limit]
    for sep in ('. ', '; ', ': ', ', '):
        i = cut.rfind(sep)
        if i > 70:
            return cut[:i].rstrip(' ,;:') + '.'
    return cut.rsplit(' ', 1)[0] + ' …'


LAYER_LINES = {
    0: 'The few rules that depend on nothing: every other block is made from these and nothing else.',
    1: 'Small tools made only from axioms: a running total, a digit peel, a lookup table, a sorted row.',
    2: 'Layer 1 tools bolted together: prefix sums, two pointers, stacks, queues, trees, graphs, heaps and tries.',
    3: 'A structure rides along the pass: windows, monotonic stacks, traversals, backtracking and the first tables of dynamic programming.',
    4: 'Whole tables and whole searches used as one part, where most interview questions first become answerable.',
    5: 'A finished dish becomes an ingredient: hard questions turn into two familiar moves in a row.',
    6: 'House dishes: well-known problems that are also the building blocks of harder ones.',
    7: 'Roads with lengths, and stops that are whole situations instead of places.',
    8: 'The search state grows: how many stops so far, which keys are held, or how two walkers move together.',
    9: 'The tops of the towers: the gentlest climb, the cheapest way down, and which patterns a code can take.',
}
LAYER_NAMES = {0: 'The axioms', 1: 'The first tools', 2: 'Tools made from tools', 3: 'Machines with moving parts',
               4: 'Tools that answer whole questions', 5: 'Tools stacked two deep', 6: 'Problems with a name of their own',
               7: 'Searches over states and weights', 8: 'States that carry more than a place', 9: 'The last turn of each rule'}
LAYER_COLOR = {1: 'tan', 2: 'orange', 3: 'green', 4: 'pink', 5: 'teal', 6: 'lilac', 7: 'blue', 8: 'yellow', 9: 'grey'}


CAT_ORDER = ['Building blocks', 'Math & Number Theory', 'Bit Manipulation', 'Hashing', 'Array Manipulation', 'Strings',
             'Searching & Sorting', 'Linked Lists', 'Stacks & Queues', 'Trees', 'Heaps & Priority Queues', 'Graphs', 'Backtracking',
             'Greedy', 'Dynamic Programming', 'Divide & Conquer', 'Advanced Data Structures', 'Randomized Algorithms',
             'Concurrency & System Design', 'Miscellaneous']


def plural(n, word):
    return f'{n} {word}' if n == 1 else f'{n} {word}s'


def algorithms(version, stamp):
    bk = book_items()
    layers, counts, nprob = registry_tree()
    nblocks = sum(len(v) for v in layers.values())
    in_book = {b['id'] for b in bk['block']}
    by_id = {b['id']: b for bs in layers.values() for b in bs}
    ax_title = {a['key']: a['title'] for a in bk['axiom']}

    secs = []
    # Layer 0: the 27 axioms of the book, by the book's six parts
    groups = []
    parts = [p for p in bk['part'] if p['key'] in ('numbers', 'writing', 'deciding', 'flow', 'memory', 'reasoning')]
    for p in parts:
        ents = []
        for a in bk['axiom']:
            if a['part'] and a['part']['key'] == p['key']:
                reg = by_id.get(a['id'])
                ents.append({'n': a['n'], 't': a['title'], 's': a['line'], 'meta': f'{plural(reg["np"], "problem")} stand{"s" if reg["np"] == 1 else ""} on it' if reg and reg['np'] else ''})
        groups.append({'title': p['title'], 'entries': ents})
    secs.append({'title': 'Layer 0 · The axioms', 'count': f'{len(bk["axiom"])} axioms', 'color': 'yellow', 'lead': LAYER_LINES[0], 'groups': groups})
    # the interludes and the maths shelf
    secs.append({'title': 'Between the axioms and the blocks: two interludes and the maths shelf', 'count': f'{len(bk["shelf"])} maths cards',
                 'color': 'yellow',
                 'lead': 'Code is a way of doing maths with a machine; the shelf holds the maths tools a programmer picks up again and again.',
                 'groups': [
                     {'title': 'Interludes', 'entries': [
                         {'n': 'A', 't': 'Meet the containers', 's': 'Array, list, set, map, stack and queue: ready-made arrangements of boxes, each with a promise about what it answers fast.'},
                         {'n': 'B', 't': 'Same or different?', 's': 'Three questions that sound alike: the same box, the same content, which comes first, and the tool each language has for each.'}]},
                     {'title': 'The maths shelf', 'entries': [{'n': f'M{s["n"]:02d}', 't': s['title'], 's': s['line']} for s in bk['shelf']]}]})
    # problems that stand on the axioms alone
    pe = []
    for p in bk['problem']:
        on = ' · '.join(ax_title.get(k[3:], k[3:]) if k.startswith('ax:') else k[3:].title() for k in p['stands'])
        pe.append({'n': f'P{p["n"]}', 't': p['title'], 's': p['line'], 'meta': f'LeetCode {p["lc"]} · stands on {on}'})
    secs.append({'title': 'Problems that stand on the axioms alone', 'count': f'{len(bk["problem"])} written · {counts.get(0, 0)} in the Atlas',
                 'color': 'grey', 'lead': 'Each problem is read through the axioms it stands on, and nothing else.', 'groups': [{'entries': pe}]})
    # layers 1 to 9
    for n in range(1, 10):
        by_cat = {}
        for b in layers[n]:
            mk = ['card'] if b['id'] in in_book else []
            by_cat.setdefault(b['cat'], []).append({'n': b['id'][2:], 't': b['name'][:1].upper() + b['name'][1:], 's': first_sentence(b['means']),
                                                    'meta': plural(b['np'], 'problem') if b['np'] else '', 'mk': mk})
        groups = [{'title': f'{c} · {len(by_cat[c])}', 'entries': by_cat[c]} for c in CAT_ORDER if c in by_cat]
        assert sum(len(g['entries']) for g in groups) == len(layers[n])
        secs.append({'title': f'Layer {n} · {LAYER_NAMES[n]}', 'count': f'{plural(len(layers[n]), "block")} · {plural(counts.get(n, 0), "problem")}',
                     'color': LAYER_COLOR[n], 'lead': LAYER_LINES[n], 'groups': groups})
    return {
        'version': version, 'kick': 'Atlas 2.0 · track 1 · blueprint', 'title': 'Algorithms: the whole contents list',
        'sub': 'Axioms first, then ten layers of blocks, each block made only from the ones below it.', 'color': 'yellow',
        'facts': [f'{len(bk["axiom"])} axioms', f'{len(bk["shelf"])} maths cards', f'{nblocks - len(layers[0])} blocks in layers 1 to 9',
                  f'{nprob:,} problems placed', '10 layers'],
        'about': ['This is the plan of the whole track, with one sentence on every line. The book is read in this order: the axioms, a small maths shelf, problems that need nothing more, then the layers, one at a time.',
                  'The registry is the map, and the book is the reading. The axioms, the maths shelf and 14 problems are written. Layer 1 has eleven full cards and a page for the rest. Layers 2 to 9 are the plan, and they are written when you say go.'],
        'legend': '"card" marks a block that has a full card in the book. "n problems" counts the problems of the whole Atlas that stand on the block, directly or through blocks built on it.',
        'sections': secs,
    }


# ---------------------------------------------------------------------------------------------------------------
# the system design track: the book (read only) and the atlas behind it (aws-atlas-2.0, read only)

AWS = REPO / 'aws-atlas-2.0' / 'data'

SD_RUNGS_WRITTEN = {'AR-00', 'AR-01', 'AR-02', 'AR-03', 'AR-04', 'AR-05', 'AR-06', 'AR-07', 'AR-08', 'AR-09', 'AR-10', 'AR-11'}        # rungs that are in the book (their AWS ids)

SD_RUNGS = {
    'AR-00': 'Everything on one machine: size it with arithmetic first, and the one disk fills long before the processor is busy.',
    'AR-01': 'Split the program from the database and keep photos in object storage; two halves in series are less available than one, so copies come next.',
    'AR-02': 'Several identical program servers behind a balancer, with health checks and autoscaling; the one database is now the part that cannot be split.',
    'AR-03': 'Caches and read replicas answer the repeat reads; copies in one zone fail together, so they do not buy more nines.',
    'AR-04': 'Spread the copies over zones with spare room for a lost zone; the rows no longer fit on one machine.',
    'AR-05': 'Place rows over many shards by a function of the key and keep a map of who holds what; a feed that asks every shard gets slower with each shard.',
    'AR-06': 'Fill each feed when a post is written, through queues and logs: reads get cheap, writes get heavy, and items arrive twice, late or out of order.',
    'AR-07': 'Timeouts, retries with jitter, breakers, bulkheads and load shedding for the parts that fail slowly and silently.',
    'AR-08': 'Leaders, leases, replicated logs, quorums and sagas, so that two leaders or a half-finished operation never leave two answers.',
    'AR-09': 'Copy the stack into cells and split it into owned services, so that one bad release or noisy customer reaches only a slice.',
    'AR-10': 'Send users to the nearest healthy Region and plan for losing a whole one; distance cannot be bought away.',
    'AR-11': 'The bill is price times quantity over everything metered, and capacity plans and game days test a design that is only right on paper.',
}

SD_SHELF = {
    'M01': 'A Region holds several zones: separate groups of data centres far enough apart not to fail together, joined by fast links.',
    'M02': 'Durability is the chance that stored data is never lost; availability is the chance that you can reach it now, and the two numbers differ.',
    'M03': 'The provider secures the cloud itself; you secure what you put in it.',
    'M04': 'A request is allowed only when some policy allows it, and one explicit deny overrides every allow.',
    'M05': 'Every call is authenticated, authorised and metered, and quotas and rate limits can throttle a caller.',
    'M06': 'Cost is price times quantity over everything metered: compute time, storage held, requests and data moved.',
    'M07': 'The control plane creates and changes resources and the data plane does the running work, so depend on the data plane in a crisis.',
    'M08': 'Rely on what a service documents and nothing more: a queue that may deliver twice means a consumer that copes with twice.',
}

SD_DESIGNS = [
    ('URL shortener', 'Turn long web addresses into short ones and send each visitor to the right page; reads outnumber writes a hundred to one.'),
    ('API rate limiter', 'Stop a caller from going over an agreed request rate even though its requests land on many servers at once.'),
    ('News feed', 'Show each person the latest posts of the people they follow, while a few accounts have millions of followers.'),
    ('Chat service', 'Deliver messages in order, including to devices that are offline right now, while servers come and go.'),
    ('A hot partition', 'One key takes most of the traffic, so more shards change nothing until that key is spread or cached.'),
    ('A retry storm', 'A slow service makes callers retry, the retries add load, and the load makes more calls slow.'),
    ('Two primaries after a network split', 'Both halves of a cut database elect a leader and accept writes, and the two histories must be merged or one thrown away.'),
    ('Serving a model under load', 'A language model server must meet a latency target while requests of very different lengths share its memory and compute.'),
]

SD_SERVING = [
    ('Requests in flight', 'Little\'s law again: the number of requests inside the server is the arrival rate times the time each one stays.'),
    ('Memory per request', 'Each request keeps a cache that grows with every token, so memory, not compute, often sets how many requests fit.'),
    ('Batching', 'Serving several requests together makes each step cheaper per request but makes every request wait for the others.'),
    ('Tokens per second, and the machines needed', 'Turn tokens per second, cache size and the price of a machine-hour into the number of machines a given load needs.'),
]

SD_LAYER_LINES = {
    1: 'Sizing, a request and its reply, and what a single server holds.',
    2: 'A fleet of identical servers behind a balancer.',
    3: 'Caches, replicas and edge copies of data.',
    4: 'Partitions, shard maps and the keys that spread work.',
    5: 'Queues, logs and work that happens later.',
    6: 'Timeouts, retries, zones and recovery.',
    7: 'Leaders, consensus and sagas.',
    8: 'Watching, releasing, securing and paying for a system.',
}


def sd_laws():
    laws = []
    for f in sorted((ATLAS / 'book-sd' / 'chapters').glob('*.md')):
        in_code = False
        for line in f.read_text(encoding='utf-8').splitlines():
            if line.startswith('```'):
                in_code = not in_code
            if in_code or not line.startswith('@@axiom'):
                continue
            tok = shlex.split(line)
            laws.append({'n': int(tok[1]), 'title': tok[3], 'tag': tok[4], 'line': tok[5]})
    return laws


def system_design(version, stamp):
    laws = {l['n']: l for l in sd_laws()}
    blocks = csv_rows(AWS / 'blocks.csv')
    designs = csv_rows(AWS / 'designs.csv')
    families = csv_rows(AWS / 'families.csv')
    rungs = csv_rows(AWS / 'rungs.csv')
    layers = {r['layer']: r for r in csv_rows(AWS / 'layers.csv')}
    bname = {b['block_id']: b['name'] for b in blocks}
    rung_of = {}
    for r in rungs:
        for b in r['adds'].split('|'):
            rung_of.setdefault(b, r['rung_id'])

    def law_entry(n, written=True):
        l = laws.get(n)
        return {'n': f'{n}', 't': l['title'], 's': l['line'], 'meta': l['tag'], 'mk': ['written']}

    secs = []
    secs.append({'title': 'Part 1 · Numbers you can feel', 'count': '8 laws · written', 'color': 'orange',
                 'lead': 'The arithmetic every design starts from: rates, delays, queues, uptime and speed-up, each checked by a program.',
                 'groups': [{'entries': [law_entry(n) for n in range(1, 9)]}]})
    p2 = [law_entry(n) for n in range(9, 17)]
    secs.append({'title': 'Part 2 · How machines that only talk behave', 'count': '8 laws · written', 'color': 'green',
                 'lead': 'What changes when the parts are separate machines that can only send each other messages.', 'groups': [{'entries': p2}]})
    ladder = []
    for r in rungs:
        adds = ' · '.join(bname.get(b, b) for b in r['adds'].split('|') if b)
        entry = {'n': str(int(r['rung_id'][3:]) + 1), 't': r['name'], 's': SD_RUNGS[r['rung_id']], 'meta': f'adds: {adds}'}
        if r['rung_id'] in SD_RUNGS_WRITTEN:
            entry['mk'] = ['written']
        ladder.append(entry)
    done = len(SD_RUNGS_WRITTEN)
    secs.append({'title': 'Part 3 · The ladder', 'count': f'{len(rungs)} rungs · ' + (f'{done} written' if done < len(rungs) else 'written'), 'color': 'blue',
                 'lead': 'Each rung is added only because the one before it runs out at a number the reader has just computed.',
                 'groups': [{'entries': ladder}]})
    secs.append({'title': 'Part 4 · Designs', 'count': f'{len(SD_DESIGNS)} designs · planned', 'color': 'pink',
                 'lead': 'Complete designs that stand only on laws and rungs already met; each starts with its sizing. A first list, which you may change.',
                 'groups': [{'entries': [{'n': str(i + 1), 't': t, 's': s} for i, (t, s) in enumerate(SD_DESIGNS)]}]})
    secs.append({'title': 'Part 5 · The arithmetic of serving a language model', 'count': f'{len(SD_SERVING)} cards · optional', 'color': 'lilac',
                 'lead': 'The same laws applied to model serving; whether it teaches or only points elsewhere is decided later.',
                 'groups': [{'entries': [{'n': str(i + 1), 't': t, 's': s} for i, (t, s) in enumerate(SD_SERVING)]}]})
    secs.append({'title': 'The shelf · eight dated facts about one cloud', 'count': '8 facts', 'color': 'tan',
                 'lead': 'Each fact carries its date, because facts go out of date and laws do not.',
                 'groups': [{'entries': [{'n': r['axiom_id'], 't': r['name'], 's': SD_SHELF[r['axiom_id']]} for r in csv_rows(AWS / 'axioms.csv') if r['axiom_id'].startswith('M')]}]})
    # behind the book
    gnames = {'topology': 'Topology: how the machines are laid out', 'split': 'Split: how the program is cut up',
              'flow': 'Flow: how work and data move', 'state': 'State: how copies of data are kept'}
    fam_groups = []
    for g in ('topology', 'split', 'flow', 'state'):
        ents = [{'n': f['family_id'], 't': f['name'], 's': first_sentence(f['shape']), 'meta': f'enters at rung {int(f["enters_at"][3:]) + 1}' if f['enters_at'] else ''}
                for f in families if f['group'] == g]
        fam_groups.append({'title': f'{gnames[g]} · {len(ents)}', 'entries': ents})
    secs.append({'title': 'Behind the book · architecture families', 'count': f'{len(families)} families', 'color': 'teal',
                 'lead': 'The main kinds of system design solution, each with the rung where it first appears.', 'groups': fam_groups})
    blk_groups = []
    for n in range(1, 9):
        ents = [{'n': b['block_id'][2:8] if False else '', 't': b['name'], 's': first_sentence(b['note'], 200),
                 'meta': f'rung {int(rung_of[b["block_id"]][3:]) + 1}' if b['block_id'] in rung_of else ''}
                for b in blocks if b['layer'] == str(n)]
        blk_groups.append({'title': f'{layers[str(n)]["name"]} · {len(ents)}', 'lead': SD_LAYER_LINES[n], 'entries': ents})
    secs.append({'title': 'Behind the book · the blocks', 'count': f'{len(blocks)} blocks in 8 layers', 'color': 'grey',
                 'lead': 'The building blocks that designs are made of. About a third appear in the cards, just in time; the rest are for lookup.',
                 'groups': blk_groups})
    dents = [{'n': d['design_id'][3:], 't': d['title'], 's': first_sentence(d['prompt'], 200)} for d in designs]
    secs.append({'title': 'Behind the book · design prompts', 'count': f'{len(designs)} prompts', 'color': 'pink',
                 'lead': 'The pool the designs of Part 4 are drawn from, one task each.', 'groups': [{'entries': dents}]})
    return {
        'version': version, 'kick': 'Atlas 2.0 · track 2 · blueprint', 'title': 'System design: the whole contents list',
        'sub': 'Numbers you can feel, how machines that only talk behave, then a ladder of designs added one rung at a time.', 'color': 'orange',
        'facts': ['16 laws', f'{len(rungs)} rungs', f'{len(families)} architecture families', f'{len(blocks)} blocks', f'{len(designs)} design prompts', '8 dated cloud facts'],
        'about': ['The book is written in the style of the algorithms book: laws first, as numbers you can derive and check by running a program, then the designs that follow from them. Nothing asks you to memorise. What expires (names, limits, prices) sits in small dated boxes and in lookup tables.',
                  'All sixteen laws are written, and so are ' + (f'{len(SD_RUNGS_WRITTEN)} of the {len(rungs)} rungs. The rest of the ladder, the designs and the serving part are the plan.' if len(SD_RUNGS_WRITTEN) < len(rungs) else 'all the rungs. The designs and the serving part are the plan.') + ' The lists at the end are the atlas behind the book: the kinds of architecture, the blocks and the design prompts that the cards draw from.'],
        'legend': '"written" marks a law or a rung that is in the book. The code after a law (Q01, D06) is its id in the atlas. "adds" lists the blocks that a rung brings in. "rung n" says where a block or family first appears.',
        'sections': secs,
    }


# ---------------------------------------------------------------------------------------------------------------

# the AI and Gen AI tracks (ai-atlas-2.0, read only): axioms, layers of blocks marked keep or derive, designs

AI_COLOR = ['yellow', 'tan', 'orange', 'green', 'pink', 'teal', 'lilac', 'blue', 'grey', 'orange', 'pink']

AI_CFG = {
    'ai': {
        'dir': 'ai', 'lines': 'lines-ai.csv', 'num': 3, 'color': 'teal',
        'title': 'AI: the whole contents list',
        'sub': 'Twenty axioms, then ten layers of blocks, each marked keep or derive, then the designs that use them.',
        'families': {'vectors': 'Vectors and slopes', 'chance': 'Chance and surprise', 'machine': 'The machine, the data and the search'},
        'leads': [
            'The laws every later block rests on; they depend on nothing.',
            'Guessing gives no way to get better, so the guess gets knobs, one number that says how wrong it is, and a step downhill.',
            'One input and one example at a time is not enough, so: vectors and matrices, classes, and honest scoring.',
            'No straight line splits XOR or a ring, so the line is bent in three ways: new features, cuts of the space, and layers of nonlinearities.',
            'A dense network forgets where things are and cannot find similar items, so weights are shared, vectors are learned, and vectors are searched.',
            'A point prediction does not say how sure it is, so models of probability come in, with exact and sampled inference.',
            'Predicting is not acting, so: search, bandits, Markov decisions, and learning from rewards.',
            'A learned policy cannot promise that a rule holds, so: logic, satisfiability, constraints and knowledge.',
            'Step sizes were guessed and constraints ignored, so: convexity, duality, and learning one example at a time with a regret bound.',
            'Text is a long sequence of symbols with few repeats, so: tokens, n-grams, word vectors, and labels over sequences.',
            'A model that is good on its test set can fail in the world, so: calibration, fairness, privacy, robustness, and whole-system designs.',
        ],
        'lanes': {
            '2a': 'Many features, many examples, honest scoring', '2b': 'Classes, probabilities and counting errors',
            '3a': 'Bending without a network, and how many examples that needs', '3b': 'Layers of nonlinearities', '3c': 'Training deep networks well',
            '4a': 'Sharing weights over places, steps and nodes', '4b': 'Learned vectors, and searching and squeezing them',
            '5a': 'Sampling and Markov chains', '5b': 'Beliefs and models of probability',
            '6a': 'Search, planning and bandits', '6b': 'Markov decisions and learning from rewards',
        },
        'about': [
            'The track starts from twenty axioms in three families and builds ten layers of blocks on them. Each layer opens with a pressure: something the layers before it cannot do, which is why its blocks exist. The order here is the order of reading.',
            'Every block is marked. Keep means a basic move to hold in memory, because much else is built from it. Derive means that you can rebuild it from the kept blocks and the axioms, so there is no need to memorise it.',
        ],
        'legend': 'Each line is a block, numbered inside its layer. "keep" is held in memory; "derive" is rebuilt from the kept blocks and the axioms. Where a layer has strands, each strand has its own heading.',
        'designs_lead': 'Whole tasks that need several layers at once. The number at the end of each line says which layers it draws on.',
    },
}


AI_CFG['genai'] = {
    'dir': 'genai', 'lines': 'lines-genai.csv', 'num': 4, 'color': 'lilac',
    'title': 'Gen AI: the whole contents list',
    'sub': 'Fifteen axioms, then ten layers from text as numbers to whole products, each block marked keep or derive, then the designs.',
    'families': {'accounting': 'Accounting: bytes, work, sharing and cost', 'language': 'Language: sequences, tokens and choice',
                 'scale': 'Scale and preference: fits and proxies'},
    'leads': [
        'The laws of counting, of sequences and of preference that every later block rests on.',
        'A model can only compute with numbers and text is not numbers, so pieces of text get ids and vectors, and guessing the next piece becomes a score.',
        'A fixed window forgets what was said before it, so every position asks every earlier one what it holds, and stacks of that make the model.',
        'A model with random weights says nothing and one machine cannot hold the work, so: one objective over much text, then memory, precision and many machines.',
        'A model that continues text does not yet do what it is asked, so: examples of answers, small added weights, then judgements between answers.',
        'Each new token costs a full pass and users wait, so keep what was computed, share the machine between requests, and spend fewer bytes.',
        'The model knows only what its weights hold and its window shows, so find the right passages and put them in front of it, with citations.',
        'An answer in words changes nothing in the world, so: calls to programs, a loop that reads the results, memory and limits.',
        'Nobody knows whether it works and text from outside can steer it, so: held-out tests with error bars, judges that are themselves judged, and narrow permissions.',
        'Pictures and sound are not tokens, so they are cut into pieces, noise is learned and removed, and a space is shared with words.',
        'The parts work alone and a product needs them together, so: choose, combine, watch, and degrade safely, then walk whole systems.',
    ],
    'lanes': {
        '1a': 'Tokens, vectors and the window', '1b': 'Next-token models and how to choose a token',
        '2a': 'Attention and where each token sits', '2b': 'The rest of the block, the stack and what it costs',
        '3a': 'The objective, the data and a safe step', '3b': 'Memory, precision, many machines and long runs',
        '4a': 'Showing what is wanted: prompts, examples, adapters', '4b': 'Judgements between answers, and rewards',
        '5a': 'One request: the cache, the bytes and faster decoding', '5b': 'Many requests: batches, waits and cost',
        '6a': 'Finding passages: vectors, pieces and indexes', '6b': 'Using what was found: ranking, answering, citing, access',
        '7a': 'Calling programs, and loops that stay safe', '7b': 'Plans, checks, memory and delegation',
        '8a': 'Testing: cases, error bars and judges', '8b': 'Guarding: false claims, steering, leaks and watching',
        '9a': 'Pictures: patches, codes and denoising', '9b': 'Words with pictures, sound and video',
    },
    'about': [
        'The track starts from fifteen axioms in three families and builds ten layers of blocks on them. Layers 1 to 4 turn text into numbers and build and train the model, layer 5 serves it, layers 6 to 8 ground it in documents, let it act and judge it, layer 9 widens it to pictures and sound, and layer 10 puts the parts together. Each layer opens with a pressure: something the layers before it cannot do, which is why its blocks exist.',
        'Every block is marked. Keep means a basic move to hold in memory, because much else is built from it. Derive means that you can rebuild it from the kept blocks and the axioms, so there is no need to memorise it.',
    ],
    'legend': 'Each line is a block, numbered inside its layer. "keep" is held in memory; "derive" is rebuilt from the kept blocks and the axioms. Where a layer has strands, each strand has its own heading.',
    'designs_lead': 'Whole tasks that need several layers at once. The number at the end of each line says which layers it draws on.',
}


def ai_track(key, version, stamp):
    cfg = AI_CFG[key]
    data = REPO / 'ai-atlas-2.0' / cfg['dir'] / 'data'
    said = {r['id']: r['line'] for r in csv_rows(HERE / cfg['lines'])}
    axioms = csv_rows(data / 'axioms.csv')
    layers = {int(r['layer']): r for r in csv_rows(data / 'layers.csv')}
    blocks = csv_rows(data / 'blocks.csv')
    designs = csv_rows(data / 'designs.csv')
    have = {a['axiom_id'] for a in axioms} | {b['block_id'] for b in blocks}
    if set(said) != have:
        miss, extra = sorted(have - set(said)), sorted(set(said) - have)
        raise SystemExit(f'{cfg["lines"]} does not match the data: {len(miss)} missing {miss[:4]}, {len(extra)} extra {extra[:4]}')
    nk = sum(1 for b in blocks if b['keep'].upper().startswith('K'))
    nd = len(blocks) - nk
    secs, groups, n, fams = [], [], 0, []
    for a in axioms:
        if a['family'] not in fams:
            fams.append(a['family'])
    for fam in fams:
        ents = []
        for a in axioms:
            if a['family'] == fam:
                n += 1
                ents.append({'n': str(n), 't': a['name'], 's': said[a['axiom_id']]})
        groups.append({'title': f'{cfg["families"][fam]} · {len(ents)}', 'entries': ents})
    secs.append({'title': 'Layer 0 · ' + layers[0]['name'], 'count': f'{len(axioms)} axioms', 'color': AI_COLOR[0],
                 'lead': cfg['leads'][0], 'groups': groups})
    for L in range(1, max(layers) + 1):
        lb = [b for b in blocks if int(b['layer']) == L]
        lanes = sorted({b['lane'] for b in lb})
        groups, i = [], 0
        for lane in lanes:
            ents = []
            for b in (x for x in lb if x['lane'] == lane):
                i += 1
                isk = b['keep'].upper().startswith('K')
                ents.append({'n': str(i), 't': b['name'], 's': said[b['block_id']], 'mk': ['keep'] if isk else [], 'meta': '' if isk else 'derive'})
            g = {'entries': ents}
            if len(lanes) > 1:
                g['title'] = f'{cfg["lanes"][lane]} · {len(ents)}'
            groups.append(g)
        k = sum(1 for b in lb if b['keep'].upper().startswith('K'))
        secs.append({'title': f'Layer {L} · {layers[L]["name"]}', 'count': f'{len(lb)} blocks · {k} to keep',
                     'color': AI_COLOR[L % len(AI_COLOR)], 'lead': cfg['leads'][L], 'groups': groups})
    dents = []
    for i, d in enumerate(designs):
        ls = [x for x in re.split(r'[^0-9]+', d['layers']) if x]
        meta = (('layer ' if len(ls) == 1 else 'layers ') + ', '.join(ls)) if ls else ''
        dents.append({'n': str(i + 1), 't': d['title'], 's': first_sentence(d['prompt'], 260), 'meta': meta})
    secs.append({'title': 'Design tasks', 'count': f'{len(designs)} designs', 'color': 'orange', 'lead': cfg['designs_lead'],
                 'groups': [{'entries': dents}]})
    return {
        'version': version, 'kick': f'Atlas 2.0 · track {cfg["num"]} · blueprint', 'title': cfg['title'], 'sub': cfg['sub'],
        'color': cfg['color'],
        'facts': [f'{len(axioms)} axioms', f'{max(layers)} layers', f'{len(blocks)} blocks', f'{nk} to keep', f'{nd} to derive', f'{len(designs)} designs'],
        'about': cfg['about'], 'legend': cfg['legend'], 'sections': secs,
    }


TRACKS = {'algorithms': algorithms, 'system-design': system_design,
          'ai': lambda v, s: ai_track('ai', v, s), 'genai': lambda v, s: ai_track('genai', v, s)}


def main(argv):
    names = [a for a in argv if not a.startswith('--')]
    out = OUT
    version = 1
    for i, a in enumerate(argv):
        if a == '--out':
            out = pathlib.Path(argv[i + 1])
        if a == '--version':
            version = int(argv[i + 1])
    names = [n for n in names if n not in (str(out), str(version))]
    if not names or names == ['all']:
        names = list(TRACKS)
    out.mkdir(parents=True, exist_ok=True)
    stamp, day = now_stamp()
    for name in names:
        doc = TRACKS[name](version, stamp)
        label = {'algorithms': 'Algorithms', 'system-design': 'System-Design', 'ai': 'AI', 'genai': 'Gen-AI'}[name]
        base = f'Atlas-2.0_Blueprint_{label}_{day}_V{version}'
        h = out / (base + '.html')
        h.write_text(page_html(doc, stamp), encoding='utf-8')
        pdf = out / (base + '.pdf')
        render_pdf(h, pdf, f'Atlas 2.0 · {label} blueprint', f'V{version}', stamp)
        bookmarks(pdf, doc, stamp)
        h.unlink()
        print('wrote', pdf)


if __name__ == '__main__':
    main(sys.argv[1:])
