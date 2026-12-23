# V23 · 2026-12-23 10:24 CST
"""awsbuild.py: the reading edition of AWS Atlas 2.0 as one full-width page: the axioms, every layer, the designs, chapter 2 (the ladder of rungs with a small picture of each, and the map of architecture types, a picture of each) and the drills.

  python3 -I tools/awsbuild.py                 write build/aws-atlas-reading-edition_<date>_V<n>.html (n counts up)
  python3 -I tools/awsbuild.py --out FILE      write FILE instead (no version counting)

The page is generated from data/*.csv, data/axiom-code/*.java, referee/*.java and text/*.md; the forces and assumptions table of chapter 2 is read from DESIGN-CH2.md (sections 3 and 4). Never edit it by hand: change the data
or the page text and build again. Colours: blue is Logic (true on any cloud), amber is Fact (AWS, dated), violet is Story (labelled).
"""
import argparse
import datetime
import html
import json
import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import awsdata as d  # noqa: E402
import awspics  # noqa: E402

ROOT = d.ROOT
esc = html.escape
LAYER_HUE = {0: 215, 1: 32, 2: 135, 3: 270, 4: 335, 5: 175, 6: 8, 7: 240, 8: 300, 9: 95}
HUE_DESIGNS = 52
HUE_LADDER = 190
FAMILY_ORDER = ['Quantities', 'Distributed', 'AWS']
FAMILY_NOTE = {
    'Quantities': 'Numbers first: rates, sizes, queues, availability. Every sizing and every availability sum starts here.',
    'Distributed': 'What machines that only talk by messages can and cannot know or agree on.',
    'AWS': 'Facts about the AWS machine itself. Each is dated and has a source row; none is a number to memorise, only a rule to know.',
}


def golden(i):
    return int((i * 137.508 + 20) % 360)


class Ctx:
    pass


def load():
    c = Ctx()
    t = lambda n: d.load(n, optional=True) or []  # noqa: E731
    c.axioms = t('axioms.csv')
    c.ax = {r['axiom_id']: r for r in c.axioms}
    c.apage = {r['axiom_id']: r for r in t('axiom-pages.csv')}
    c.facts = {r['fact_id']: r for r in t('facts.csv')}
    c.src = {r['source_id']: r for r in t('sources.csv')}
    c.blocks = t('blocks.csv')
    c.bl = {r['block_id']: r for r in c.blocks}
    c.layers = {int(r['layer']): r for r in t('layers.csv')}
    c.lenses = {r['lens_id']: r for r in t('lenses.csv')}
    c.drills = {r['drill_id']: r for r in t('drills.csv')}
    titles = {}
    for r in t('problems-leetcode.csv'):
        titles[r['problem_id']] = r['title']
    for r in t('designs.csv'):
        titles[r['design_id']] = r['title']
    for r in c.drills.values():
        titles[r['drill_id']] = r['title']
    for r in t('outages.csv'):
        titles[r['outage_id']] = r['title']
    c.titles = titles
    c.algo = {r['problem_id']: r['algo_block'].strip() for r in t('problems-leetcode.csv') if r.get('algo_block', '').strip()}
    c.ideas = {}
    ip = ROOT.parent / 'atlas-2.0' / 'data' / 'ideas.csv'
    if ip.exists():
        import csv as _csv
        with open(ip, encoding='utf-8', newline='') as _f:
            for r in _csv.DictReader(_f):
                c.ideas[r['idea_id']] = r['name']
    c.designs = t('designs.csv')
    c.dsmap = {r['design_id']: r for r in c.designs}
    c.placed = {}
    c.dblocks = {}
    for r in t('placements.csv'):
        c.placed.setdefault(r['block_id'], []).append(r['problem_id'])
        if r['problem_id'] in c.dsmap:
            c.dblocks.setdefault(r['problem_id'], []).append(r['block_id'])
    idx = d.load('../referee/INDEX.csv', optional=True) or []
    c.referee = {r['axiom_id']: r for r in idx}
    c.blockref = {r['block_id']: r for r in (d.load('../referee/INDEX-blocks.csv', optional=True) or [])}
    c.axcode = {}
    for k in c.ax:
        p = d.DATA / 'axiom-code' / (k + '.java')
        if p.exists():
            c.axcode[k] = '\n'.join(p.read_text(encoding='utf-8').splitlines()[1:]).strip('\n')
    # levels and dependents
    lv = {}

    def level(b, stack=()):
        if b in lv:
            return lv[b]
        if b in stack or b not in c.bl:
            return 0
        ns = d.split_list(c.bl[b]['needs'])
        lv[b] = 1 + max([level(n, stack + (b,)) if n in c.bl else 0 for n in ns] or [0])
        return lv[b]
    for b in c.bl:
        level(b)
    c.level = lv
    c.dep = {}
    for b, r in c.bl.items():
        for n in d.split_list(r['needs']):
            c.dep.setdefault(n, []).append(b)
    c.pages = {}
    tdir = ROOT / 'text'
    for p in sorted(tdir.glob('*.md')) if tdir.is_dir() else []:
        m = re.match(r'^(\d)-(B-[a-z0-9-]+)\.md$', p.name)
        if m and m.group(2) in c.bl:
            c.pages[m.group(2)] = parse_page(p)
    c.dpages = {}
    for p in sorted(tdir.glob('design-DS-*.md')) if tdir.is_dir() else []:
        m = re.match(r'^design-(DS-\d{3})\.md$', p.name)
        if m and m.group(1) in c.dsmap:
            c.dpages[m.group(1)] = parse_page(p)
    # chapter 2: the ladder of rungs and the map of architecture types
    c.rungs = t('rungs.csv')
    c.rung = {r['rung_id']: r for r in c.rungs}
    c.families = t('families.csv')
    c.fam = {r['family_id']: r for r in c.families}
    c.rung_of = {}
    for r in c.rungs:
        for b in d.split_list(r['adds']):
            c.rung_of.setdefault(b, r['rung_id'])
    c.rpages = {}
    for p in sorted(tdir.glob('rung-AR-*.md')) if tdir.is_dir() else []:
        m = re.match(r'^rung-(AR-\d{2})\.md$', p.name)
        if m and m.group(1) in c.rung:
            c.rpages[m.group(1)] = parse_page(p)
    c.rungref = {r['rung_id']: r for r in (d.load('../referee/INDEX-rungs.csv', optional=True) or [])}
    return c


def closure(c, start):
    seen, todo = set(), list(c.dep.get(start, []))
    while todo:
        b = todo.pop()
        if b in seen:
            continue
        seen.add(b)
        todo.extend(c.dep.get(b, []))
    return seen


# ---------------------------------------------------------------------------------------------- small markdown

def inline(c, s):
    s = esc(s)
    s = re.sub(r'`([^`]+)`', r'<code>\1</code>', s)
    s = re.sub(r'\*\*([^*]+)\*\*', r'<b>\1</b>', s)
    s = re.sub(r'\[label: (documented|independent|folklore|unknown)\]', lambda m: '<span class="lab lab-%s">%s</span>' % (m.group(1), m.group(1)), s)
    s = re.sub(r'\[src: ([^\]]+)\]', lambda m: '<span class="src">source: %s</span>' % m.group(1), s)
    def blk_link(m):
        b = m.group(1)
        if b not in c.bl:
            return b
        tag = ''
        cur = getattr(c, 'cur_layer', None)
        if cur is not None and not getattr(c, 'skip_fwd', False) and int(c.bl[b]['layer']) > cur:
            lay = c.bl[b]['layer']
            tag = '<sup class="fwd" title="This block comes later, on layer %s. You do not need it yet.">layer %s</sup>' % (lay, lay)
        return '<a href="#b-%s">%s</a>%s' % (b, b, tag)
    s = re.sub(r'\b(B-[a-z0-9]+(?:-[a-z0-9]+)*)\b', blk_link, s)
    s = re.sub(r'\b([QDM]\d\d)\b', lambda m: '<a href="#ax-%s">%s</a>' % (m.group(1), m.group(1)) if m.group(1) in c.ax else m.group(0), s)
    s = re.sub(r'\b(DR-\d{3})\b', lambda m: '<a href="#dr-%s">%s</a>' % (m.group(1), m.group(1)) if m.group(1) in c.drills else m.group(0), s)
    s = re.sub(r'\b(DS-\d{3})\b', lambda m: '<a href="#ds-%s">%s</a>' % (m.group(1), m.group(1)) if m.group(1) in c.dsmap else m.group(0), s)
    s = re.sub(r'\b(AR-\d{2})\b', lambda m: '<a href="#ar-%s">%s</a>' % (m.group(1), m.group(1)) if m.group(1) in getattr(c, 'rung', {}) else m.group(0), s)
    s = re.sub(r'\b(AF-\d{2})\b', lambda m: '<a href="#af-%s">%s</a>' % (m.group(1), m.group(1)) if m.group(1) in getattr(c, 'fam', {}) else m.group(0), s)
    s = re.sub(r'\b(F\d{3})\b', r'<span class="fid">\1</span>', s)
    return s


def table_html(c, rows):
    cells = [[x.strip() for x in r.strip().strip('|').split('|')] for r in rows]
    body = [r for r in cells[1:] if not all(re.fullmatch(r':?-{3,}:?', x) for x in r)]
    return ('<div class="tw"><table><thead><tr>%s</tr></thead><tbody>%s</tbody></table></div>'
            % (''.join('<th>%s</th>' % inline(c, x) for x in cells[0]),
               ''.join('<tr>%s</tr>' % ''.join('<td>%s</td>' % inline(c, x) for x in r) for r in body)))


def md_html(c, text):
    out, para, ul, tb = [], [], [], []

    def flush():
        if para:
            out.append('<p>%s</p>' % inline(c, ' '.join(para)))
            para.clear()
        if ul:
            out.append('<ul>%s</ul>' % ''.join('<li>%s</li>' % inline(c, x) for x in ul))
            ul.clear()
        if tb:
            out.append(table_html(c, tb))
            tb.clear()
    for ln in text.split('\n'):
        if ln.startswith('|'):
            if para or ul:
                flush()
            tb.append(ln)
        elif ln.startswith('- '):
            if para or tb:
                flush()
            ul.append(ln[2:].strip())
        elif not ln.strip():
            flush()
        else:
            if ul or tb:
                flush()
            para.append(ln.strip())
    flush()
    return ''.join(out)


def parse_page(path):
    lines = path.read_text(encoding='utf-8').splitlines()
    body = lines[1:]
    secs, cur, head = {}, None, []
    for ln in body:
        if ln.startswith('## '):
            cur = ln[3:].strip()
            secs[cur] = []
        elif cur is None:
            head.append(ln)
        else:
            secs[cur].append(ln)
    meta = next((x for x in head if x.startswith('Layer ')), '')
    return {'meta': meta, 'secs': {k: '\n'.join(v).strip() for k, v in secs.items()}}


def split_parts(text, labels):
    """Split text at paragraphs that start with one of the **Label** markers: [(label, text)]."""
    parts, cur = [], None
    for ln in text.split('\n'):
        m = re.match(r'^\*\*(%s)\b[^*]*\*\*\s*(.*)$' % '|'.join(re.escape(x) for x in labels), ln)
        if m:
            cur = [m.group(1), [m.group(2)]]
            parts.append(cur)
        elif cur is not None:
            cur[1].append(ln)
    return [(a, '\n'.join(b).strip()) for a, b in parts]


# ---------------------------------------------------------------------------------------------- pieces

def code_html(code):
    out = []
    for ln in code.split('\n'):
        i = ln.find('//')
        out.append(esc(ln) if i < 0 else esc(ln[:i]) + '<span class="cm">' + esc(ln[i:]) + '</span>')
    return '\n'.join(out)


def code_box(title, code, note='', fixed=True):
    n = len(code.split('\n'))
    head = '<b>%s</b> <small>%d lines%s</small><button type="button" class="cp">Copy</button>' % (esc(title), n, (' · ' + esc(note)) if note else '')
    if fixed:
        return '<div class="cd"><div class="cdh">%s</div><pre class="code">%s</pre></div>' % (head, code_html(code))
    return '<details class="cd more"><summary>%s</summary><pre class="code">%s</pre></details>' % (head, code_html(code))


def chip(text, cls=''):
    return '<span class="chip %s">%s</span>' % (cls, esc(text))


def used_by(c, ids, label_extra=''):
    ids = sorted(set(ids))
    if not ids:
        return ''
    segs = []
    for pid in ids:
        if pid in c.dsmap:
            segs.append('<span class="pu"><a href="#ds-%s"><b>%s</b></a> %s</span>' % (esc(pid), esc(pid), esc(c.titles.get(pid, ''))))
        else:
            segs.append('<span class="pu"><b>%s</b> %s</span>' % (esc(pid), esc(c.titles.get(pid, ''))))
    return ('<details class="more"><summary>The problems that stand on it <small>%d%s</small></summary><p class="used">%s</p></details>'
            % (len(ids), label_extra, ' · '.join(segs)))


def algo_ideas(c, ids):
    """Names of the ideas, in the algorithm Atlas, that the problems on a block rest on."""
    ideas = sorted(set(c.algo[p] for p in ids if p in c.algo and c.algo[p] in c.ideas))
    if not ideas:
        return ''
    shown = ideas[:14]
    segs = ['<span class="pu">%s <small>%s</small></span>' % (esc(c.ideas[i]), esc(i)) for i in shown]
    more = ' · and %d more' % (len(ideas) - len(shown)) if len(ideas) > len(shown) else ''
    return ('<details class="more"><summary>The same ideas in the algorithm Atlas <small>%d</small></summary><p class="used">%s%s</p></details>'
            % (len(ideas), ' · '.join(segs), more))


def axiom_box(c, a, i):
    k = a['axiom_id']
    pg = c.apage.get(k, {})
    kind = a['kind']
    cls = 'logic' if kind == 'Logic' else 'fact'
    kd = pg.get('keep_derive', '')
    chips = [chip(kind, 'k-' + cls)]
    if kd:
        chips.append(chip(kd, 'kd-' + kd.lower()))
    chips.append(chip(a['status'], 'st-' + a['status']))
    parts = []
    if pg.get('math'):
        parts.append('<div class="math">%s</div>' % ''.join('<div>%s</div>' % esc(x) for x in pg['math'].split(' · ')))
    parts.append('<div class="%s"><span class="tag">%s</span> %s</div>' % (cls, kind, esc(a['statement'])))
    if pg.get('breaks_when'):
        parts.append('<p class="breaks"><b>Breaks when.</b> %s</p>' % esc(pg['breaks_when']))
    lab = pg.get('story_label', 'unknown')
    if pg.get('story'):
        srcs = []
        for sid in d.split_list(pg.get('story_src', '')):
            s = c.src.get(sid)
            if s:
                who = ', '.join(x for x in (esc(s['by']), esc(s['year'])) if x)
                srcs.append('%s%s%s' % (esc(s['title']), ' (%s)' % who if who else '', '' if s['checked'] == 'yes' else ' — not read yet'))
        note = ('<p class="src">Source: %s.</p>' % '; '.join(srcs)) if srcs else ''
        parts.append('<details class="story"><summary>Story <span class="lab lab-%s">%s</span></summary><div class="storybox"><p>%s</p>%s</div></details>'
                     % (lab, lab, esc(pg['story']), note))
    else:
        parts.append('<p class="nostory"><span class="lab lab-unknown">unknown</span> No sourced story yet.</p>')
    fl = [f for f in d.split_list(a['facts'])]
    fl += [f for f, r in c.facts.items() if r['axiom'] == k and f not in fl]
    if any(c.facts.get(f) for f in fl):
        parts.append('<p class="meta">Facts behind this axiom and the blocks that stand on it, each with its source and date:</p>')
    for f in fl:
        r = c.facts.get(f)
        if not r:
            continue
        s = c.src.get(r['source_id'], {})
        parts.append('<div class="fact"><span class="tag">Fact</span> %s<div class="meta"><span class="fid">%s</span> · %s · as of %s · recheck %s · %s</div></div>'
                     % (esc(r['claim']), f, esc(s.get('title', r['source_id'])), esc(r['as_of']), esc(r['recheck']), esc(r['status'])))
    if k in c.axcode:
        parts.append(code_box('The code', c.axcode[k]))
    rf = c.referee.get(k)
    if rf:
        p = ROOT / 'referee' / (rf['class'] + '.java')
        if p.exists():
            code = '\n'.join(p.read_text(encoding='utf-8').splitlines()[1:]).strip('\n')
            parts.append(code_box('The referee: %s' % rf['class'], code, '%s checks · %s' % (rf['checks'], rf['status']), fixed=False))
    direct = c.dep.get(k, [])
    allb = set(direct)
    for b in direct:
        allb |= closure(c, b)
    probs = [p for b in allb for p in c.placed.get(b, [])]
    if direct:
        links = ' · '.join('<a href="#b-%s">%s</a>' % (b, esc(c.bl[b]['name'])) for b in direct)
        parts.append('<details class="more"><summary>Used by <small>%d blocks directly · %d blocks in all · %d problems and designs</small></summary><p class="used">%s</p></details>'
                     % (len(direct), len(allb), len(set(probs)), links))
    return ('<details class="box ax" id="ax-%s" open style="--h:%d"><summary class="bt"><span class="tt">%s · %s</span><span class="chips">%s</span></summary><div class="bb">%s</div></details>'
            % (k, golden(i), k, esc(a['name']), ''.join(chips), ''.join(parts)))


def givens_text(g):
    """name=value;name=value  ->  name = value, name = value"""
    return ', '.join(x.strip().replace('=', ' = ') for x in (g or '').split(';') if x.strip())


def drill_box(c, r, usedon, bname, rungs=()):
    links = ' · '.join(['<a href="#b-%s">%s</a>' % (esc(b), esc(bname.get(b, b))) for b in usedon]
                       + ['<a href="#ar-%s">rung %s</a>' % (esc(x), esc(x)) for x in rungs])
    return ('<details class="box drl" id="dr-%s"><summary class="bt"><span class="tt">%s · %s</span><span class="chips">%s</span></summary>'
            '<div class="bb"><p class="dgiv"><b>Given</b> %s</p><p class="dgo"><b>Work out</b> <code>%s</code></p>'
            '<p class="dans"><b>Answer</b> %s %s</p><p class="meta">%s</p>%s</div></details>'
            % (esc(r['drill_id']), esc(r['drill_id']), esc(r['title']), chip(r['unit']), esc(givens_text(r['givens'])), esc(r['expr']),
               esc(r['answer']), esc(r['unit']), esc(r['note']), ('<p class="built">Used on: %s</p>' % links) if links else ''))


def block_box(c, b):
    bid = b['block_id']
    c.cur_layer = int(b['layer'])
    pg = c.pages.get(bid)
    lens = [c.lenses[x]['name'] for x in d.split_list(b['lens']) if x in c.lenses]
    kd = ''
    if pg:
        m = re.search(r'keep or derive: (KEEP|DERIVE)', pg['meta'])
        kd = m.group(1) if m else ''
    chips = [chip('level %d' % c.level.get(bid, 0))]
    if kd:
        chips.append(chip(kd, 'kd-' + kd.lower()))
    chips.append(chip('page' if pg else 'no page yet', 'st-written' if pg else 'st-draft'))
    if c.rungs:
        if bid in c.rung_of:
            chips.append('<a class="chip st-written" href="#ar-%s">rung %s</a>' % (c.rung_of[bid], c.rung_of[bid]))
        else:
            chips.append(chip('beside the ladder', 'st-draft'))
    needs = ' · '.join(('<a href="#ax-%s">%s</a>' % (n, n)) if n in c.ax else ('<a href="#b-%s">%s</a>' % (n, n)) for n in d.split_list(b['needs']))
    body = []
    if pg:
        s = pg['secs']
        if s.get('The pressure'):
            body.append('<div class="pressure"><h5>The pressure</h5>%s</div>' % md_html(c, s['The pressure']))
        if s.get('The block'):
            rows = []
            for lab, txt in split_parts(s['The block'], ['Picture', 'Rule', 'Cost', 'Breaks when', 'Unlocks']):
                c.skip_fwd = lab.startswith('Unlocks')
                rows.append('<div class="part part-%s"><span class="pl">%s</span><div>%s</div></div>' % (lab.split()[0].lower(), esc(lab), md_html(c, txt)))
            c.skip_fwd = False
            body.append('<div class="parts">%s</div>' % ''.join(rows))
        if s.get('Logic, Fact and Story'):
            for lab, txt in split_parts(s['Logic, Fact and Story'], ['Logic', 'Fact', 'Story']):
                cls = {'Logic': 'logic', 'Fact': 'fact', 'Story': 'storybox2'}[lab]
                body.append('<div class="%s"><span class="tag">%s</span> %s</div>' % (cls, lab, inline(c, re.sub(r'^\([^)]*\)\.?\s*', '', txt).replace('\n', ' '))))
        if s.get('On AWS'):
            body.append('<div class="onaws"><h5>On AWS</h5>%s</div>' % md_html(c, s['On AWS']))
        if s.get('In numbers'):
            extra = ''
            for dr in dict.fromkeys(re.findall(r'\bDR-\d{3}\b', s['In numbers'])):
                r = c.drills.get(dr)
                if r:
                    extra += ('<p class="drill"><b>%s</b> · given %s · <code>%s = %s %s</code> <small>(checked by the machine)</small></p>'
                              % (esc(dr), esc(givens_text(r['givens'])), esc(r['expr']), esc(r['answer']), esc(r['unit'])))
            body.append('<div class="nums"><h5>In numbers</h5>%s%s</div>' % (md_html(c, s['In numbers']), extra))
        if s.get('Referee'):
            body.append('<div class="refl"><h5>Referee</h5>%s</div>' % md_html(c, s['Referee']))
        rfb = c.blockref.get(bid)
        if rfb and (ROOT / 'referee' / (rfb['class'] + '.java')).exists():
            code = '\n'.join((ROOT / 'referee' / (rfb['class'] + '.java')).read_text(encoding='utf-8').splitlines()[1:]).strip('\n')
            body.append(code_box('The referee: %s' % rfb['class'], code, '%s checks · %s' % (rfb['checks'], rfb['status']), fixed=False))
    else:
        body.append('<p class="ask">%s</p>' % esc(b['note']))
        body.append('<p class="todo">The page for this block is not written yet.</p>')
    meta = []
    if b['aws']:
        meta.append('<p class="built">AWS pointers: %s</p>' % esc(b['aws'].replace('|', ', ')))
    meta.append('<p class="built">Built from: %s%s</p>' % (needs, (' · lenses: ' + esc(', '.join(lens))) if lens else ''))
    placed = c.placed.get(bid, [])
    ub = used_by(c, placed) + algo_ideas(c, placed)
    c.cur_layer = None
    return ('<details class="box blk" id="b-%s" open><summary class="bt"><span class="tt">%s · %s</span><span class="chips">%s</span></summary><div class="bb">%s%s%s</div></details>'
            % (bid, esc(bid), esc(b['name']), ''.join(chips), ''.join(body), ''.join(meta), ub))


def bold_lead(text, maxw=12):
    """'- Name: reason' becomes '- **Name**: reason' when the part before the first colon is short."""
    out = []
    for ln in text.split('\n'):
        m = re.match(r'^- ([^:*]{2,120}):\s+(.*)$', ln)
        if m and len(m.group(1).split()) <= maxw:
            ln = '- **%s**: %s' % (m.group(1), m.group(2))
        out.append(ln)
    return '\n'.join(out)


def steps_html(c, text):
    """The '### Step N · name' parts of a design page, each with its Pressure, Block, Cost and Next lines."""
    chunks, cur = [], None
    for ln in text.split('\n'):
        if ln.startswith('### '):
            cur = [ln[4:].strip(), []]
            chunks.append(cur)
        elif cur is not None:
            cur[1].append(ln)
    out = []
    for title, lines in chunks:
        rows = []
        for lab, txt in split_parts('\n'.join(lines), ['Pressure', 'Block', 'Cost', 'Next']):
            rows.append('<div class="part part-%s"><span class="pl">%s</span><div>%s</div></div>' % (lab.lower(), esc(lab), md_html(c, txt)))
        out.append('<div class="step"><h4>%s</h4><div class="parts">%s</div></div>' % (inline(c, title), ''.join(rows)))
    return ''.join(out)


def design_box(c, r):
    did = r['design_id']
    pg = c.dpages.get(did)
    layers = [x for x in d.split_list(r['pressure']) if x.isdigit()]
    chips = []
    if layers:
        chips.append(chip('presses layer ' + ', '.join(layers)))
    if r['scale']:
        chips.append(chip(r['scale']))
    chips.append(chip('walkthrough' if pg else 'not written yet', 'st-written' if pg else 'st-draft'))
    body = []
    if pg:
        s = pg['secs']
        plain = [('The ask', 'The ask'), ('Version 1: one machine', 'Version 1: one machine')]
        for key, head in plain:
            if s.get(key):
                body.append('<div class="dsec"><h5>%s</h5>%s</div>' % (esc(head), md_html(c, s[key])))
        if s.get('Then, one pressure at a time'):
            body.append('<div class="dsec"><h5>Then, one pressure at a time</h5>%s</div>' % steps_html(c, s['Then, one pressure at a time']))
        if s.get('The finished picture'):
            body.append('<div class="dsec"><h5>The finished picture</h5>%s</div>' % md_html(c, s['The finished picture']))
        if s.get('Alternatives not taken'):
            body.append('<div class="dsec"><h5>Alternatives not taken</h5>%s</div>' % md_html(c, bold_lead(s['Alternatives not taken'])))
        if s.get('The six lenses, one line each'):
            body.append('<div class="dsec"><h5>The six lenses, one line each</h5>%s</div>' % md_html(c, bold_lead(s['The six lenses, one line each'])))
        if s.get('Referee'):
            body.append('<div class="refl"><h5>Referee</h5>%s</div>' % md_html(c, s['Referee']))
        if s.get('Story'):
            body.append('<div class="storybox2"><span class="tag">Story</span> %s</div>' % inline(c, s['Story'].replace('\n', ' ')))
    else:
        body.append('<p class="ask">%s</p><p class="todo">The walkthrough for this design is not written yet.</p>' % esc(r['prompt']))
    blocks = sorted({b for b in c.dblocks.get(did, []) if b in c.bl}, key=lambda b: (int(c.bl[b]['layer']), b))
    if blocks:
        body.append('<p class="built">Stands on %d blocks: %s</p>' % (len(blocks), ' · '.join('<a href="#b-%s">%s</a>' % (esc(b), esc(b)) for b in blocks)))
        climbed = sorted({c.rung_of[b] for b in blocks if b in c.rung_of})
        if climbed:
            body.append('<p class="built">Climbs rungs of the ladder: %s</p>' % ' · '.join('<a href="#ar-%s">%s</a>' % (x, x) for x in climbed))
    return ('<details class="box dsn" id="ds-%s"%s><summary class="bt"><span class="tt">%s · %s</span><span class="chips">%s</span></summary><div class="bb">%s</div></details>'
            % (did, ' open' if pg else '', esc(did), esc(r['title']), ''.join(chips), ''.join(body)))


# ---------------------------------------------------------------------------------------------- chapter 2: the ladder

CH2_INTRO = [
    'Chapter 1 is a parts list: rules first, then blocks, one at a time. This chapter is the film. One invented product, Notes, keeps growing, from one machine to ten million people a day. At every step you see the design as it stands, the number where it stops working, the rule that says so, the blocks that fix it, and the new trouble the fix brings.',
    'Notes lets people post short notes with an optional photo, follow each other, and read a feed of the latest notes from the people they follow. It is invented, and every figure in this chapter is an assumption of the model, never a measurement and never an AWS limit. Change a figure and the order of the rungs can change, because the ladder is worked out from numbers and not memorised.',
    'A system does not climb because of load alone. Seven forces push it up: load, data, availability, failure, distance, change and cost. Each rung is labelled with the force that binds, because the habit to build is to ask which force binds before reaching for a block.',
    'A layer groups blocks by the pressure that forces them; a rung groups the blocks that a growing system needs at one moment. Every block and every design above now shows the rung it stands on, and the map of architecture types after the rungs says where each type first appears and what to choose instead.',
]
TYPE_GROUPS = [
    ('topology', 'Topology', 'How the machines are arranged.'),
    ('split', 'Code split', 'How the program is cut up.'),
    ('flow', 'Data flow', 'How work and data move between the parts.'),
    ('state', 'State and agreement', 'How copies of the data stay in step.'),
]
RUNG_SECS = ['How we got here', 'The design', 'The numbers', 'What breaks next', 'Alternatives and skips', 'Referee']


def plan_table(prefix):
    """The first table under the heading of DESIGN-CH2.md that starts with `prefix` (for example '3.'); [] when there is none."""
    p = ROOT / 'DESIGN-CH2.md'
    if not p.exists():
        return []
    rows, on = [], False
    for ln in p.read_text(encoding='utf-8').splitlines():
        if ln.startswith('## '):
            if on and rows:
                break
            on = ln.startswith('## ' + prefix)
        elif on and ln.startswith('|'):
            rows.append(ln)
        elif on and rows:
            break
    return rows


def fmt_num(x):
    return '{:,}'.format(int(x)) if str(x).isdigit() else str(x)


def bold_first(text):
    """'- First sentence. Rest.' becomes '- **First sentence.** Rest.' when the first sentence is short."""
    out = []
    for ln in text.split('\n'):
        m = re.match(r'^- (.{3,110}?\.)\s+(.*)$', ln)
        if m and len(m.group(1).split()) <= 16 and '**' not in m.group(1):
            ln = '- **%s** %s' % (m.group(1), m.group(2))
        out.append(ln)
    return '\n'.join(out)


def rung_picture(c, r):
    """The small architecture picture of a rung (drawn by tools/awspics.py) in a figure whose caption names the blocks its parts stand for."""
    names = {k: v['name'] for k, v in c.bl.items()}
    adds = [b for b in d.split_list(r['adds']) if b in c.bl]
    pic = awspics.picture(r['rung_id'], r['name'], adds, names)
    if not pic:
        return ''
    if pic['stray']:
        sys.stderr.write('NOTE: the picture of %s tags blocks that this rung does not add: %s\n' % (r['rung_id'], ', '.join(pic['stray'])))

    def link(b):
        return '<a href="#b-%s">%s</a>' % (esc(b), esc(names[b]))
    first = r['rung_id'] == c.rungs[0]['rung_id']
    cap = 'Thick outline: new at this rung.%s%s Tap a part to open its block.' % (
        '' if first else ' Thin outline: carried up from the rungs below.', ' Italic lines: ideas with no machine of their own.' if pic['notes'] else '')
    extra = ' '.join('<b>%s</b> stands for %s.' % (esc(lab), ', '.join(link(b) for b in ids)) for lab, ids in pic['multi'])
    if pic['left']:
        extra += ' Not drawn: %s.' % ', '.join(link(b) for b in pic['left'])
    return '<figure class="pic">%s<figcaption>%s %s</figcaption></figure>' % (pic['svg'], cap, extra)


def rung_box(c, r):
    rid = r['rung_id']
    pg = c.rpages.get(rid)
    bk = r['breaks_at']
    chips = [chip(r['force'], 'k-logic'), chip(('breaks at ' + fmt_num(bk)) if bk.isdigit() else 'no user count', '' if bk.isdigit() else 'st-draft'),
             chip('page' if pg else 'row only', 'st-written' if pg else 'st-draft')]
    body = [rung_picture(c, r)]
    if pg:
        s = pg['secs']
        for head in RUNG_SECS:
            txt = s.get(head)
            if not txt:
                continue
            if head == 'The numbers':
                extra = ''
                for dr in dict.fromkeys(re.findall(r'\bDR-\d{3}\b', txt)):
                    q = c.drills.get(dr)
                    if q:
                        extra += ('<p class="drill"><b>%s</b> · given %s · <code>%s = %s %s</code> <small>(checked by the machine)</small></p>'
                                  % (esc(dr), esc(givens_text(q['givens'])), esc(q['expr']), esc(q['answer']), esc(q['unit'])))
                body.append('<div class="nums"><h5>%s</h5>%s%s</div>' % (esc(head), md_html(c, txt), extra))
            elif head == 'Referee':
                body.append('<div class="refl"><h5>Referee</h5>%s</div>' % md_html(c, txt))
            else:
                body.append('<div class="dsec"><h5>%s</h5>%s</div>' % (esc(head), md_html(c, bold_first(txt) if head == 'Alternatives and skips' else txt)))
        if s.get('Story'):
            body.append('<div class="storybox2"><span class="tag">Story</span> %s</div>' % inline(c, s['Story'].replace('\n', ' ')))
    else:
        body.append('<p class="ask"><b>Where it stops.</b> %s</p><p class="ask"><b>What it leaves unsolved.</b> %s</p>' % (inline(c, r['limit']), inline(c, r['issue'])))
        if r['note']:
            body.append('<p class="meta">%s</p>' % inline(c, r['note']))
        body.append('<p class="todo">The page for this rung is not written yet.</p>')
    adds = d.split_list(r['adds'])
    body.append('<p class="built">Adds %d blocks: %s</p>' % (len(adds), ' · '.join('<a href="#b-%s">%s</a>' % (esc(b), esc(b)) for b in adds if b in c.bl)))
    fams = [x for x in d.split_list(r['family']) if x in c.fam]
    if fams:
        body.append('<p class="built">Types that enter here: %s</p>' % ' · '.join('<a href="#af-%s">%s</a>' % (x, esc(c.fam[x]['name'])) for x in fams))
    axs = [a for a in d.split_list(r['axioms']) if a in c.ax]
    if axs:
        body.append('<p class="built">Axioms behind it: %s</p>' % ' · '.join('<a href="#ax-%s">%s %s</a>' % (a, a, esc(c.ax[a]['name'])) for a in axs))
    nxt = r['next']
    if nxt in c.rung:
        body.append('<p class="built">Next: <a href="#ar-%s">%s · %s</a></p>' % (nxt, nxt, esc(c.rung[nxt]['name'])))
    rf = c.rungref.get(rid)
    if r['referee'] and rf:
        body.append('<p class="built">Referee: %s, %s checks, %s</p>' % (esc(r['referee']), esc(rf['checks']), esc(rf['status'])))
    return ('<details class="box dsn" id="ar-%s"%s><summary class="bt"><span class="tt">%s · %s</span><span class="chips">%s</span></summary><div class="bb">%s</div></details>'
            % (rid, ' open', esc(rid), esc(r['name']), ''.join(chips), ''.join(body)))


def family_picture(c, f):
    """The small picture of an architecture type (drawn by tools/awspics.py), with a short caption."""
    names = {k: v['name'] for k, v in c.bl.items()}
    pic = awspics.type_picture(f['family_id'], f['name'], d.split_list(f['blocks']), names)
    if not pic:
        return ''
    if pic['stray']:
        sys.stderr.write('NOTE: the picture of %s tags blocks that this type does not list: %s\n' % (f['family_id'], ', '.join(pic['stray'])))
    cap = 'Thick outline: the part that defines this type.%s Tap a part to open its block.' % (' Italic lines: ideas with no machine of their own.' if pic['notes'] else '')
    return '<figure class="pic">%s<figcaption>%s</figcaption></figure>' % (pic['svg'], cap)


def family_box(c, f):
    fid = f['family_id']
    at = f['enters_at']
    chips = [chip(f['group']),
             ('<a class="chip st-written" href="#ar-%s">enters at %s</a>' % (at, at)) if at in c.rung else chip('beside the ladder', 'st-draft'),
             chip({'seed': 'outline', 'drafted': 'draft', 'ok': 'checked'}.get(f['status'], f['status']), 'st-draft' if f['status'] == 'seed' else 'st-written')]
    parts = []
    for lab, key in (('Pressure', 'pressure'), ('Shape', 'shape'), ('Cost', 'costs'), ('Instead', 'instead')):
        if f.get(key):
            parts.append('<div class="part part-%s"><span class="pl">%s</span><div><p>%s</p></div></div>' % (lab.lower(), lab, inline(c, f[key])))
    blocks = [b for b in d.split_list(f['blocks']) if b in c.bl]
    axs = [a for a in d.split_list(f['axioms']) if a in c.ax]
    meta = []
    if blocks:
        meta.append('<p class="built">Blocks inside it: %s</p>' % ' · '.join('<a href="#b-%s">%s</a>' % (esc(b), esc(b)) for b in blocks))
    if axs:
        meta.append('<p class="built">Axioms behind it: %s</p>' % ' · '.join('<a href="#ax-%s">%s</a>' % (a, a) for a in axs))
    if f.get('note'):
        meta.append('<p class="meta">%s</p>' % inline(c, f['note']))
    return ('<details class="box blk" id="af-%s"><summary class="bt"><span class="tt">%s · %s</span><span class="chips">%s</span></summary><div class="bb">%s<div class="parts">%s</div>%s</div></details>'
            % (fid, esc(fid), esc(f['name']), ''.join(chips), family_picture(c, f), ''.join(parts), ''.join(meta)))


def ladder_table(c):
    rows = []
    for r in c.rungs:
        rid = r['rung_id']
        fams = ' · '.join('<a href="#af-%s">%s</a>' % (x, esc(c.fam[x]['name'])) for x in d.split_list(r['family']) if x in c.fam) or 'the same types, hardened'
        rows.append('<tr><td><a href="#ar-%s"><b>%s</b></a></td><td>%s</td><td>%s</td><td style="white-space:nowrap">%s</td><td>%d</td><td>%s</td></tr>'
                    % (rid, esc(rid), esc(r['name']), esc(r['force']), esc(fmt_num(r['breaks_at']) if r['breaks_at'].isdigit() else 'no user count'),
                       len(d.split_list(r['adds'])), fams))
    return ('<div class="tw glance"><table><thead><tr><th>Rung</th><th>The design</th><th>Force that binds</th><th>Breaks at (daily users)</th><th>Blocks added</th><th>Types that enter</th></tr></thead><tbody>%s</tbody></table></div>'
            % ''.join(rows))


def design_ladder_table(c):
    rows = []
    for r in c.designs:
        did = r['design_id']
        climbed = sorted({c.rung_of[b] for b in c.dblocks.get(did, []) if b in c.rung_of})
        if not climbed:
            continue
        rows.append('<tr><td><a href="#ds-%s"><b>%s</b></a> %s</td><td>%s</td><td>%s</td></tr>'
                    % (esc(did), esc(did), esc(r['title']), ' · '.join('<a href="#ar-%s">%s</a>' % (x, x) for x in climbed), '<a href="#ar-%s">%s</a>' % (climbed[-1], climbed[-1])))
    return ('<div class="tw"><table><thead><tr><th>Design</th><th>Rungs its blocks stand on</th><th>Highest</th></tr></thead><tbody>%s</tbody></table></div>' % ''.join(rows)), len(rows)


def ladder_section(c, nav, body, toc, index):
    """Chapter 2: the ladder table, one box per rung, the map of architecture types and the design crosswalk."""
    if not c.rungs:
        return
    body.append('<details class="lay" id="ladder" data-scope open style="--h:%d"><summary class="lh"><h2>Chapter 2 · The ladder</h2><span class="meta">%d rungs · %d pages written · %d architecture types</span>%s</summary>'
                % (HUE_LADDER, len(c.rungs), len(c.rpages), len(c.families), CTL))
    nav.append('<a href="#ladder" style="--h:%d">Ladder</a>' % HUE_LADDER)
    toc.append('<li><a href="#ladder">Chapter 2 · The ladder</a><ul>')
    for para in CH2_INTRO:
        body.append('<p class="pad prose lstory">%s</p>' % inline(c, para))
    ft, at = plan_table('3.'), plan_table('4.')
    if ft and at:
        body.append('<details class="sec" data-scope><summary class="sh"><h3>The model: forces and assumptions</h3><span class="meta">every figure on the rung pages comes from here</span>%s</summary><div class="bb">%s%s</div></details>'
                    % (CTL, table_html(c, ft), table_html(c, at)))
    else:
        print('NOTE: the force and assumption tables of DESIGN-CH2.md were not found; the model section is left out', file=sys.stderr)
    body.append('<details class="sec" data-scope open><summary class="sh"><h3>The rungs at a glance</h3><span class="meta">%d designs, each standing on the one before</span>%s</summary><div class="bb">%s</div></details>'
                % (len(c.rungs), CTL, ladder_table(c)))
    body.append('<details class="sec" data-scope open><summary class="sh"><h3>The rungs, one at a time</h3><span class="meta">%d rungs</span>%s</summary><div class="grid dsg">' % (len(c.rungs), CTL))
    for r in c.rungs:
        body.append(rung_box(c, r))
        index.append({'k': 'r', 'id': r['rung_id'], 't': r['name'], 'h': 'ar-' + r['rung_id']})
        toc.append('<li><a href="#ar-%s">%s · %s</a></li>' % (r['rung_id'], r['rung_id'], esc(r['name'])))
    body.append('</div></details>')
    off = [b['block_id'] for b in c.blocks if b['block_id'] not in c.rung_of]
    if off:
        body.append('<p class="pad prose">Beside the ladder: %d blocks that the growth of Notes does not force. They serve features the plain product does not have, such as search, ranking, nearby places and history, so they hang off the ladder as branches: %s.</p>'
                    % (len(off), ' · '.join('<a href="#b-%s">%s</a>' % (esc(b), esc(b)) for b in off)))
    body.append('<details class="sec" id="types" data-scope open><summary class="sh"><h3>The map of architecture types</h3><span class="meta">%d types in %d groups: the pressure that makes you choose one, its cost, and what to choose instead</span>%s</summary>' % (len(c.families), len(TYPE_GROUPS), CTL))
    toc.append('<li><a href="#types">The map of architecture types</a></li>')
    for key, name, note in TYPE_GROUPS:
        rows = [f for f in c.families if f['group'] == key]
        if not rows:
            continue
        body.append('<details class="sec" data-scope open><summary class="sh"><h3>%s</h3><span class="meta">%d · %s</span>%s</summary><div class="grid blocks">' % (esc(name), len(rows), esc(note), CTL))
        for f in rows:
            body.append(family_box(c, f))
            index.append({'k': 'f', 'id': f['family_id'], 't': f['name'], 'h': 'af-' + f['family_id']})
        body.append('</div></details>')
    body.append('</details>')
    table, n = design_ladder_table(c)
    if n:
        body.append('<details class="sec" data-scope><summary class="sh"><h3>How the designs above climb</h3><span class="meta">%d designs, worked out from the blocks each one stands on</span>%s</summary><div class="bb"><p class="meta">A design that skips a rung simply stands on none of its blocks.</p>%s</div></details>'
                    % (n, CTL, table))
    body.append('</details>')
    toc.append('</ul></li>')


def memo_items(c):
    """Everything with a keep-or-derive flag: [(id, name, first math line, anchor, flag)] for axioms and for blocks that have a page."""
    out = []
    for a in c.axioms:
        pg = c.apage.get(a['axiom_id'])
        if pg and pg.get('keep_derive') in ('KEEP', 'DERIVE'):
            out.append((a['axiom_id'], a['name'], pg['math'].split(' \u00b7 ')[0], 'ax-' + a['axiom_id'], pg['keep_derive']))
    for b in c.blocks:
        pg = c.pages.get(b['block_id'])
        if not pg:
            continue
        m = re.search(r'keep or derive: (KEEP|DERIVE)', pg['meta'])
        rule = ''
        for lab, txt in split_parts(pg['secs'].get('The block', ''), ['Picture', 'Rule', 'Cost', 'Breaks when', 'Unlocks']):
            if lab == 'Rule':
                bl = [x[2:].strip() for x in txt.split('\n') if x.startswith('- ')]
                rule = bl[0] if bl else txt.split('\n')[0]
                break
        if m:
            out.append((b['block_id'], b['name'], re.sub(r'[`*]', '', rule), 'b-' + b['block_id'], m.group(1)))
    return out


def memo_html(c):
    items = memo_items(c)
    keep = [x for x in items if x[4] == 'KEEP']
    der = [x for x in items if x[4] == 'DERIVE']

    def col(lst):
        return ''.join('<label class="mi"><input type="checkbox" data-k="%s"><span><a href="#%s"><b>%s</b> %s</a><code>%s</code></span></label>'
                       % (esc(i), esc(h), esc(i), esc(n), esc(m)) for i, n, m, h, _ in lst)
    return ('<details class="memo" data-scope><summary><b>What to keep in memory, and what to derive</b> <small id="memocount">%d keep · %d derive</small></summary>'
            '<p class="meta">Tick what you can say from memory (the ticks stay in this browser only). <b>Keep</b> means hold it as it is. <b>Derive</b> means you should be able to work it out again from the lines above it.</p>'
            '<p><button type="button" class="gb" id="memocover">Cover the rules</button> <small>Test yourself: cover the rules, say each one aloud, tap its grey bar to check it, then tick it.</small></p>'
            '<div class="memogrid"><div><h3 class="mk">Keep</h3>%s</div><div><h3 class="md">Derive</h3>%s</div></div></details>'
            % (len(keep), len(der), col(keep), col(der)))


def depmap_data(c):
    """What every axiom and block stands on, and what stands on it, read from the needs column alone:
    (direct stands-on, direct built-on-it, all stands-on, all built-on-it), each a dict of id lists in reading order."""
    ids = [a['axiom_id'] for a in c.axioms] + [b['block_id'] for b in c.blocks]
    order = {i: k for k, i in enumerate(ids)}
    up1 = {i: [] for i in ids}
    for b in c.blocks:
        up1[b['block_id']] = d.split_list(b['needs'])
    dn1 = {i: [] for i in ids}
    for b, ns in up1.items():
        for n in ns:
            dn1[n].append(b)

    def walk(start, nxt):
        seen, todo = set(), list(nxt[start])
        while todo:
            x = todo.pop()
            if x not in seen:
                seen.add(x)
                todo.extend(nxt[x])
        return seen

    def fix(group):
        return sorted(group, key=order.get)
    return ({i: fix(up1[i]) for i in ids}, {i: fix(dn1[i]) for i in ids},
            {i: fix(walk(i, up1)) for i in ids}, {i: fix(walk(i, dn1)) for i in ids})


def map_html(c):
    """A folded panel: every axiom and block as a chip in its row; a tap shows what it stands on and what is built on it."""
    flags = {x[0]: x[4] for x in memo_items(c)}
    up1, dn1, up, dn = depmap_data(c)

    def chip(i, label, name, where, anchor):
        kd = flags.get(i, '')
        return ('<button type="button" class="mc%s" data-id="%s" data-h="%s" data-n="%s" data-w="%s" data-k="%s" data-up="%s" data-u1="%s" data-dn="%s" data-d1="%s" aria-pressed="false">%s</button>'
                % ({'KEEP': ' m-keep', 'DERIVE': ' m-der'}.get(kd, ''), esc(i), esc(anchor), esc(name), esc(where), esc(kd),
                   ' '.join(up[i]), ' '.join(up1[i]), ' '.join(dn[i]), ' '.join(dn1[i]), esc(label)))
    rows = []
    for fam in FAMILY_ORDER:
        axs = [a for a in c.axioms if a['family'] == fam]
        if axs:
            rows.append(('Axioms \u00b7 ' + fam, LAYER_HUE[0],
                         [chip(a['axiom_id'], a['axiom_id'] + ' ' + a['name'], a['axiom_id'] + ' \u00b7 ' + a['name'], 'axiom, ' + fam, 'ax-' + a['axiom_id']) for a in axs]))
    for n in range(1, 9):
        L = c.layers.get(n, {})
        bs = [b for b in c.blocks if b['layer'] == str(n)]
        rows.append(('Layer %d \u00b7 %s' % (n, L.get('name', '')), LAYER_HUE[n],
                     [chip(b['block_id'], b['name'], b['name'], 'block %s, layer %d (%s)' % (b['block_id'], n, L.get('name', '')), 'b-' + b['block_id']) for b in bs]))
    links = sum(len(v) for v in up1.values())
    legend = ('<div class="mleg"><span class="mc m-sel">the part you picked</span><span class="mc m-up">what it stands on</span><span class="mc m-dn">what is built on it</span>'
              '<span class="mc m-up m-u1">thick outline: a direct link</span><span class="mc m-keep">keep</span><span class="mc m-der">derive</span></div>')
    return ('<details class="map" id="depmap"><summary><b>The dependency map: what stands on what</b> <small>%d axioms \u00b7 %d blocks \u00b7 %d direct links</small></summary>'
            '<p class="meta">A part is an axiom or a block. A block is built only from parts in its own layer or an earlier one, and every chain of blocks ends in axioms. '
            'Tap a part: blue shows everything it stands on, all the way down; orange shows everything built on it, all the way up; a thick outline marks a direct link. '
            'Tap the same part again, or press Clear, to start over.</p>%s'
            '<p id="mapinfo" class="meta" aria-live="polite">Nothing picked yet. Tap a part.</p><p><button type="button" class="gb mx">Clear</button></p>%s</details>'
            % (len(c.axioms), len(c.blocks), links, legend,
               ''.join('<div class="mrow" style="--h:%d"><h4>%s</h4><div class="mchips">%s</div></div>' % (h, esc(t), ''.join(cs)) for t, h, cs in rows)))


CTL = ('<span class="ctl"><button type="button" data-act="open">Expand all</button>'
       '<button type="button" data-act="close">Collapse all</button></span>')


def build_body(c):
    nav, body, toc, index = [], [], [], []
    # axioms
    body.append('<details class="lay" id="axioms" data-scope open style="--h:%d"><summary class="lh"><h2>The axioms</h2><span class="meta">%d rules that depend on nothing</span>%s</summary>'
                % (LAYER_HUE[0], len(c.axioms), CTL))
    nav.append('<a href="#axioms" style="--h:%d">Axioms</a>' % LAYER_HUE[0])
    toc.append('<li><a href="#axioms">The axioms</a><ul>')
    if c.layers.get(0, {}).get('story'):
        body.append('<p class="pad prose lstory">%s</p>' % inline(c, c.layers[0]['story']))
    i = 0
    for fam in FAMILY_ORDER:
        rows = [a for a in c.axioms if a['family'] == fam]
        if not rows:
            continue
        body.append('<details class="sec" data-scope open><summary class="sh"><h3>%s</h3><span class="meta">%d · %s</span>%s</summary><div class="grid axg">' % (esc(fam), len(rows), esc(FAMILY_NOTE.get(fam, '')), CTL))
        for a in rows:
            body.append(axiom_box(c, a, i))
            index.append({'k': 'a', 'id': a['axiom_id'], 't': a['name'], 'h': 'ax-' + a['axiom_id']})
            toc.append('<li><a href="#ax-%s">%s · %s</a></li>' % (a['axiom_id'], a['axiom_id'], esc(a['name'])))
            i += 1
        body.append('</div></details>')
    body.append('</details>')
    toc.append('</ul></li>')
    # layers
    for n in range(1, 9):
        L = c.layers.get(n, {})
        bs = [b for b in c.blocks if b['layer'] == str(n)]
        pages = sum(1 for b in bs if b['block_id'] in c.pages)
        hue = LAYER_HUE[n]
        body.append('<details class="lay" id="layer-%d" data-scope open style="--h:%d"><summary class="lh"><h2>Layer %d · %s</h2><span class="meta">%d blocks · %d pages written</span>%s</summary>'
                    % (n, hue, n, esc(L.get('name', '')), len(bs), pages, CTL))
        body.append('<p class="pad prose"><b>The pressure.</b> %s. <b>What breaks below.</b> %s.</p>' % (esc(L.get('pressure', '')), esc(L.get('breaks_below', '') or 'nothing yet')))
        if L.get('story'):
            body.append('<p class="pad prose lstory">%s</p>' % inline(c, L['story']))
        body.append('<div class="grid blocks">')
        toc.append('<li><a href="#layer-%d">Layer %d · %s</a><ul>' % (n, n, esc(L.get('name', ''))))
        for b in bs:
            body.append(block_box(c, b))
            index.append({'k': 'b', 'id': b['block_id'], 't': b['name'], 'h': 'b-' + b['block_id'], 'l': n})
            toc.append('<li><a href="#b-%s">%s</a></li>' % (b['block_id'], esc(b['name'])))
            for pid in c.placed.get(b['block_id'], [])[:1]:
                pass
        body.append('</div></details>')
        toc.append('</ul></li>')
        nav.append('<a href="#layer-%d" style="--h:%d">%d</a>' % (n, hue, n))
    # designs: whole systems, each walked up from one machine
    if c.designs:
        written = [r for r in c.designs if r['design_id'] in c.dpages]
        todo = [r for r in c.designs if r['design_id'] not in c.dpages]
        body.append('<details class="lay" id="designs" data-scope open style="--h:%d"><summary class="lh"><h2>The designs</h2><span class="meta">%d designs · %d walkthroughs written</span>%s</summary>'
                    % (HUE_DESIGNS, len(c.designs), len(written), CTL))
        nav.append('<a href="#designs" style="--h:%d">Designs</a>' % HUE_DESIGNS)
        body.append('<p class="pad prose lstory">Every design starts as one machine and is pushed up the same ladder as the layers, one pressure at a time. Each step names the block that answers the pressure, what the answer costs, and what it opens up. Designs whose walkthrough is not written yet show the ask and the blocks they will stand on.</p>')
        toc.append('<li><a href="#designs">The designs</a><ul>')
        for title, rows, op in (('Walkthroughs', written, ' open'), ('Not written yet', todo, '')):
            if not rows:
                continue
            body.append('<details class="sec" data-scope%s><summary class="sh"><h3>%s</h3><span class="meta">%d designs</span>%s</summary><div class="grid dsg">' % (op, title, len(rows), CTL))
            for r in rows:
                body.append(design_box(c, r))
                index.append({'k': 's', 'id': r['design_id'], 't': r['title'], 'h': 'ds-' + r['design_id']})
                if r['design_id'] in c.dpages:
                    toc.append('<li><a href="#ds-%s">%s · %s</a></li>' % (r['design_id'], r['design_id'], esc(r['title'])))
            body.append('</div></details>')
        if todo:
            toc.append('<li>%d more designs, not written yet</li>' % len(todo))
        body.append('</details>')
        toc.append('</ul></li>')
    ladder_section(c, nav, body, toc, index)
    # napkin drills: practice, the answer opens on a tap
    bname = {b['block_id']: b['name'] for b in c.blocks}
    usedon = {}
    for bid, pg in c.pages.items():
        for dr in dict.fromkeys(re.findall(r'\bDR-\d{3}\b', pg['secs'].get('In numbers', ''))):
            usedon.setdefault(dr, []).append(bid)
    usedrung = {}
    for rid, pg in c.rpages.items():
        for dr in dict.fromkeys(re.findall(r'\bDR-\d{3}\b', pg['secs'].get('The numbers', ''))):
            usedrung.setdefault(dr, []).append(rid)
    if c.drills:
        body.append('<details class="lay" id="drills" data-scope open style="--h:%d"><summary class="lh"><h2>Napkin drills</h2><span class="meta">%d sums, grouped by the rule they drill; the answer opens on a tap</span>%s</summary>'
                    % (LAYER_HUE[9], len(c.drills), CTL))
        nav.append('<a href="#drills" style="--h:%d">Drills</a>' % LAYER_HUE[9])
        body.append('<p class="pad prose lstory">Work each sum out on paper first, then tap the box to check. Every answer here is recomputed by the checker from the numbers shown, so a drill that is wrong cannot be saved. Prices and limits in a drill are invented, never real AWS values.</p>')
        toc.append('<li><a href="#drills">Napkin drills</a></li>')
        for a in c.axioms:
            rows = [r for r in c.drills.values() if r['axiom'] == a['axiom_id']]
            if not rows:
                continue
            body.append('<details class="sec" data-scope open><summary class="sh"><h3>%s · %s</h3><span class="meta">%d drills</span>%s</summary><div class="grid dgrid">'
                        % (esc(a['axiom_id']), esc(a['name']), len(rows), CTL))
            for r in sorted(rows, key=lambda x: x['drill_id']):
                body.append(drill_box(c, r, usedon.get(r['drill_id'], []), bname, usedrung.get(r['drill_id'], [])))
                index.append({'k': 'd', 'id': r['drill_id'], 't': r['title'], 'h': 'dr-' + r['drill_id']})
            body.append('</div></details>')
        body.append('</details>')
    seen = set(c.dsmap)
    for bid, ps in c.placed.items():
        for p in ps:
            if p not in seen:
                seen.add(p)
                index.append({'k': 'p', 'id': p, 't': c.titles.get(p, ''), 'h': 'b-' + bid})
    return nav, body, toc, index


def stats(c):
    pages = len(c.pages)
    ok = sum(1 for f in c.facts.values() if f['status'] == 'ok')
    s = '%d axioms · %d blocks (%d pages written) · %d facts ok of %d · %d problems and designs placed on blocks · %d of %d design walkthroughs written · %d napkin drills' % (
        len(c.axioms), len(c.blocks), pages, ok, len(c.facts), len({p for ps in c.placed.values() for p in ps}), len(c.dpages), len(c.designs), len(c.drills))
    if c.rungs:
        s += ' · chapter 2: %d rungs (%d pages written, %d pictures), %d architecture types (%d pictures)' % (
            len(c.rungs), len(c.rpages), sum(1 for r in c.rungs if r['rung_id'] in awspics.PICS), len(c.families),
            sum(1 for f in c.families if f['family_id'] in awspics.TYPES))
    return s


HEAD = '''<section class="hero"><div class="rb"></div><h1>AWS Atlas 2.0 · the axioms, the layers and the ladder</h1>
<p class="meta">Version %VER% · built %WHEN% CST · %STATS%</p>
<p>A few rules that depend on nothing, and every block built only from earlier ones. Read from the first axiom up, or jump: every name is a link, and every box can be folded.</p>
<p><span class="tag" style="background:#e4effc;border-color:#6f9fdc;color:#163050">Logic</span> is true on any cloud, and a machine can check it.
<span class="tag" style="background:#fff4d1;border-color:#e0b020;color:#4a3600">Fact</span> is about AWS, with a source and a date; it can go stale.
<span class="tag" style="background:#efe6fb;border-color:#9b7bd0;color:#3d2468">Story</span> says how people came to need the rule, labelled documented, independent, folklore or unknown. <b>KEEP</b> means hold it in memory; <b>DERIVE</b> means work it out again from what it stands on. A small <sup class="fwd">layer 6</sup> after a block name marks a block that comes later: you do not need it yet.</p>
<p class="meta">Codes you will meet: LC-nnnn is a LeetCode problem that practises the block; DS-nnn is a design walkthrough and DR-nnn a napkin drill (both are links); OU-nnn is an outage record from the Atlas data; Q, D and M codes are axioms. A line that starts with proposed: is a sum worked out on that page that is not yet one of the numbered drills. ⌈x⌉ and ceil(x) both mean x rounded up. A shard, also called a partition (a lane on the log pages), is one piece of split-up data with a machine of its own.</p>
<p>Tap a heading to fold it. Expand all opens everything under that heading; Collapse all folds it. Every code box has a Copy button. After the layers come the designs, whole systems walked up from one machine. Then comes chapter 2, the ladder: one product that grows from one machine to ten million users a rung at a time, with a map of the major architecture types. The last section holds napkin drills: work the sum out first, then tap to check.</p></section>
%MEMO%
<details class="toc"><summary>Contents</summary><ol>%TOC%</ol></details>
'''

TEMPLATE = r'''<!DOCTYPE html>
<html lang="en" data-theme="light"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>AWS Atlas 2.0 · the axioms, the layers and the ladder</title>
<meta name="claude:search" content="A reading edition of a system-design book for Amazon Web Services. It opens with 24 short axioms, each in its own coloured box with the math, when it breaks, a labelled story and a few lines of Java, then climbs through the layers one block at a time. Every box folds, every code box has a Copy button, and there is a search field, a dark theme and a full-screen button. It reads like a textbook with fold-out boxes.">
<style>
:root{--h:210;--bg:#eef2f8;--fg:#18202c;--mut:#566173;--line:#d5dce8;--acc:#1c5fb0;--card:#fff;--code:#fffdf7;--hd:rgba(255,255,255,.95);color-scheme:light}
html[data-theme=dark]{--bg:#10141b;--fg:#e7eaf0;--mut:#9ba6b8;--line:#2a3342;--acc:#8cb9f2;--card:#171d27;--code:#0f131a;--hd:rgba(16,20,27,.95);color-scheme:dark}
*{box-sizing:border-box}
body{margin:0;background:var(--bg);color:var(--fg);font:15px/1.5 Georgia,'Times New Roman',serif;-webkit-text-size-adjust:100%}
[hidden]{display:none!important}[id]{scroll-margin-top:6.3rem}a{color:var(--acc)}
summary{list-style:none;cursor:pointer}summary::-webkit-details-marker{display:none}
summary::before{content:'\25B8';display:inline-block;width:1.05em;flex:none}details[open]>summary::before{content:'\25BE'}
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
html[data-theme=dark] .bar a{background:hsl(var(--h) 30% 20%);border-color:hsl(var(--h) 40% 42%);color:hsl(var(--h) 85% 86%)}
#hits{max-height:40vh;overflow:auto}#hits a{display:block;padding:.25rem .2rem;text-decoration:none}
main{width:100%;max-width:none;margin:0;padding:.5rem .6rem 3rem}
.hero{background:var(--card);border:1px solid var(--line);border-radius:.7rem;overflow:hidden;padding:0 .9rem .5rem}
.rb{height:8px;margin:0 -.9rem .5rem;background:linear-gradient(90deg,hsl(40 85% 58%),hsl(210 80% 58%),hsl(135 60% 46%),hsl(270 70% 62%),hsl(335 78% 62%),hsl(175 65% 44%),hsl(20 85% 58%),hsl(240 70% 62%),hsl(300 65% 60%),hsl(95 60% 48%))}
.hero h1{margin:.2rem 0;font:800 1.55rem/1.2 system-ui,sans-serif}.hero p{margin:.3rem 0;max-width:90rem}
.meta{font:13px system-ui,sans-serif;color:var(--mut)}
.memo{margin:.5rem 0;background:var(--card);border:1.5px solid #6fae7a;border-radius:.55rem;padding:.4rem .7rem}
.memo>summary{font:14px system-ui,sans-serif;color:var(--fg)}.memo>summary b{color:#17582a}html[data-theme=dark] .memo>summary b{color:#9be3ac}
.memogrid{display:grid;grid-template-columns:repeat(auto-fit,minmax(min(100%,22rem),1fr));gap:.6rem}
.memogrid h3{margin:.3rem 0;font:800 1rem system-ui,sans-serif;padding:.2rem .5rem;border-radius:.35rem}.mk{background:#d6f3dc;color:#17582a}.md{background:#e8dcf7;color:#3d2468}
html[data-theme=dark] .mk{background:#173a22;color:#bff0c9}html[data-theme=dark] .md{background:#2a1f3d;color:#dccdf4}
.mi{display:flex;gap:.5rem;align-items:flex-start;padding:.3rem .2rem;border-bottom:1px solid var(--line);font:14px/1.35 system-ui,sans-serif}.mi input{margin-top:.3rem;width:1.1rem;height:1.1rem;flex:none}.mi span{min-width:0}.mi code{display:block;margin-top:.1rem;font-size:12.5px;color:var(--mut);overflow-wrap:anywhere}
.memogrid.cover .mi code{color:transparent;background:var(--line);border-radius:.3rem;cursor:pointer;-webkit-user-select:none;user-select:none}
.memogrid.cover .mi code.rev{color:var(--mut);background:none;-webkit-user-select:text;user-select:text}
.map{margin:.5rem 0;background:var(--card);border:1.5px solid #6f9fdc;border-radius:.55rem;padding:.4rem .7rem}
.map>summary{font:14px system-ui,sans-serif;color:var(--fg)}.map>summary b{color:#163050}html[data-theme=dark] .map>summary b{color:#a9cdf6}
.mrow{margin:.5rem 0}.mrow h4{display:inline-block;margin:.1rem 0 .3rem;padding:.12rem .55rem;border-radius:.3rem;font:700 12.5px system-ui,sans-serif;background:hsl(var(--h) 90% 91%);color:hsl(var(--h) 75% 20%)}
html[data-theme=dark] .mrow h4{background:hsl(var(--h) 30% 20%);color:hsl(var(--h) 85% 86%)}
.mchips,.mleg{display:flex;flex-wrap:wrap;gap:.3rem;align-items:center}.mleg{margin:.4rem 0}
.mc{display:inline-block;font:12.5px/1.25 system-ui,sans-serif;padding:.34rem .55rem;border:1.5px solid var(--line);border-radius:.4rem;background:var(--card);color:var(--fg);text-align:left}
button.mc{-webkit-appearance:none;appearance:none;cursor:pointer}
.mc.m-keep::before,.mc.m-der::before{content:'';display:inline-block;width:.6em;height:.6em;margin-right:.4em;border-radius:50%;background:#4caf6a}.mc.m-der::before{background:#9b7bd0}
.mc.m-up{background:#d4e6fb;border-color:#4a86c7;color:#10253d}.mc.m-dn{background:#ffe6c4;border-color:#d9822b;color:#3d2300}
.mc.m-u1,.mc.m-d1{border-width:3.5px}
.mc.m-sel{background:#ffd966;border-color:#b8860b;color:#2b2000;font-weight:700}
.mc.m-dim{opacity:.3}
html[data-theme=dark] .mc.m-up{background:#14263d;border-color:#6aa6e8;color:#dcebfb}
html[data-theme=dark] .mc.m-dn{background:#3a2412;border-color:#e59a4c;color:#fbe6cf}
html[data-theme=dark] .mc.m-sel{background:#5c4a0d;border-color:#e0b020;color:#fff3c9}
#mapinfo{min-height:2.8em;margin:.4rem 0;font-size:14px;color:var(--fg)}
.toc{margin:.5rem 0;background:var(--card);border:1px solid var(--line);border-radius:.55rem;padding:.4rem .7rem}
.toc>summary{font:700 14px system-ui,sans-serif;color:var(--acc)}
.toc ol{margin:.4rem 0;padding-left:1.4rem;columns:17rem;column-gap:1.4rem;font:14px/1.4 system-ui,sans-serif}.toc li{margin-bottom:.25rem}.toc ul{padding-left:1rem;font-size:13px}
.lay{--c1:hsl(var(--h) 92% 96%);--c2:hsl(var(--h) 85% 90%);--c3:hsl(var(--h) 65% 78%);--c4:hsl(var(--h) 70% 22%);--c5:hsl(var(--h) 80% 38%);--c6:hsl(var(--h) 70% 28%);margin:.8rem 0 1.4rem;border:2px solid var(--c5);border-radius:.75rem;background:var(--c1);padding-bottom:.5rem}
html[data-theme=dark] .lay{--c1:hsl(var(--h) 30% 13%);--c2:hsl(var(--h) 32% 20%);--c3:hsl(var(--h) 30% 31%);--c4:hsl(var(--h) 85% 85%);--c5:hsl(var(--h) 50% 36%);--c6:hsl(var(--h) 55% 28%)}
.lay a{color:var(--c4)}
.lay>.grid,.lay>.sec,.lay>.pad{margin-left:.6rem;margin-right:.6rem}
.lh{display:flex;flex-wrap:wrap;align-items:center;gap:.25rem .7rem;padding:.55rem .75rem;background:var(--c6);color:#fff;border-radius:.55rem .55rem 0 0}
.lay:not([open]){padding-bottom:0}.lay:not([open])>.lh{border-radius:.55rem}
.lh h2{margin:0;font:800 1.3rem/1.2 system-ui,sans-serif}.lh .meta{color:#fff}
.ctl{display:flex;gap:.3rem;margin-left:auto}
.ctl button{font:700 12px system-ui,sans-serif;padding:.24rem .55rem;border-radius:.3rem;cursor:pointer;border:1px solid var(--c5);background:var(--card);color:var(--c4);white-space:nowrap}
.lh .ctl button{background:rgba(0,0,0,.22);border-color:rgba(255,255,255,.65);color:#fff}
.sec{margin-top:.4rem;margin-bottom:.2rem}
.sh{display:flex;flex-wrap:wrap;align-items:center;gap:.2rem .6rem;margin:.3rem 0;padding:.4rem .7rem;background:var(--c2);border-left:8px solid var(--c5);border-radius:.4rem;color:var(--c4)}
.sh h3{margin:0;font:800 1.1rem/1.25 system-ui,sans-serif}.sh .meta{color:var(--c4);opacity:.92}
.prose{margin:.4rem .6rem;font:14px/1.5 system-ui,sans-serif;color:var(--fg)}
.lstory{font:15px/1.55 Georgia,'Times New Roman',serif;background:var(--card);border-left:6px solid var(--c5);border-radius:.4rem;padding:.5rem .75rem;margin:.5rem .6rem}
.grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(min(100%,var(--min,27rem)),1fr));gap:.55rem;align-items:start;margin:.45rem 0}
.blocks{--min:32rem}.axg{--min:28rem}
.box{background:var(--card);border:1px solid var(--c3);border-radius:.55rem;overflow:hidden;min-width:0}
.ax{background:hsl(var(--h) 80% 96%);border:1.5px solid hsl(var(--h) 50% 66%)}
html[data-theme=dark] .ax{background:hsl(var(--h) 22% 15%);border-color:hsl(var(--h) 30% 38%)}
.ax>.bt{background:hsl(var(--h) 70% 86%);color:hsl(var(--h) 70% 18%)}
html[data-theme=dark] .ax>.bt{background:hsl(var(--h) 30% 24%);color:hsl(var(--h) 80% 88%)}
.blk{border-left:5px solid var(--c5)}
.bt{margin:0;padding:.34rem .6rem;font:700 .98rem/1.3 system-ui,sans-serif;display:flex;gap:.1rem .45rem;align-items:baseline;flex-wrap:wrap}.bt .tt{flex:1 1 11rem;min-width:0}
.blk>.bt{background:var(--c3);color:var(--c4)}
.chips{display:flex;gap:.25rem;flex-wrap:wrap;margin-left:auto}
.chip{font:700 10.5px/1 system-ui,sans-serif;padding:.2rem .45rem;border-radius:1rem;white-space:nowrap;background:#e4e8ef;color:#434d5c}
a.chip{text-decoration:none}
figure.pic{margin:.5rem 0;background:var(--card);border:1px solid var(--line);border-radius:.5rem;padding:.3rem .5rem}
figure.pic figcaption{font:12.5px/1.45 system-ui,sans-serif;color:var(--mut)}figure.pic figcaption a{color:var(--acc)}
svg.pic{display:block;width:100%;height:auto;max-width:440px;margin:.3rem auto;font:12px system-ui,sans-serif}
svg.pic text{fill:var(--fg);font:12px system-ui,sans-serif}
svg.pic .pic-bl{font:700 10.5px system-ui,sans-serif;fill:var(--mut)}
svg.pic .pic-n rect{stroke-width:1.2;pointer-events:all}
svg.pic .pic-n.new rect{stroke-width:3}
svg.pic .pic-b{fill:none;stroke:var(--mut);stroke-dasharray:5 4;stroke-width:1.2}
svg.pic .pic-b.new{stroke-width:2.4}
svg.pic .pic-e{stroke:var(--mut);stroke-width:1.5;fill:none}
svg.pic .pic-e.dash{stroke-dasharray:4 3}
svg.pic .pic-ah{fill:var(--mut)}
svg.pic .k-client rect{fill:#eceff4;stroke:#7b8798}
svg.pic .k-app rect{fill:#d6f3dc;stroke:#2f9e5a}
svg.pic .k-data rect{fill:#ffe9a8;stroke:#c9961a}
svg.pic .k-store rect{fill:#d4e6fb;stroke:#4a86c7}
svg.pic .k-edge rect{fill:#d9f2f0;stroke:#2c9a92}
svg.pic .k-cache rect{fill:#efe6fb;stroke:#8a68c4}
svg.pic .k-queue rect{fill:#ffe6c4;stroke:#d9822b}
svg.pic .k-ops rect{fill:#fde1e8;stroke:#c75a78}
svg.pic .k-note rect{fill:none;stroke:none}
svg.pic .k-note text{font-style:italic;fill:var(--mut)}
svg.pic a{cursor:pointer}
html[data-theme=dark] svg.pic .k-client rect{fill:#232b37;stroke:#8c97a8}
html[data-theme=dark] svg.pic .k-app rect{fill:#173a22;stroke:#4fbf80}
html[data-theme=dark] svg.pic .k-data rect{fill:#3a2f0c;stroke:#d8aa35}
html[data-theme=dark] svg.pic .k-store rect{fill:#14263d;stroke:#6aa6e8}
html[data-theme=dark] svg.pic .k-edge rect{fill:#10302d;stroke:#4cc2b8}
html[data-theme=dark] svg.pic .k-cache rect{fill:#2a1f3d;stroke:#a98bde}
html[data-theme=dark] svg.pic .k-queue rect{fill:#3a2412;stroke:#e59a4c}
html[data-theme=dark] svg.pic .k-ops rect{fill:#3a1a20;stroke:#e0809b}
.k-logic{background:#d4e6fb;color:#163050}.k-fact{background:#ffe9a8;color:#4a3600}
.kd-keep{background:#d6f3dc;color:#17582a}.kd-derive{background:#e8dcf7;color:#3d2468}
sup.fwd{font-size:.66em;font-weight:600;background:#fff0c2;color:#6b4a00;border-radius:3px;padding:0 3px;margin-left:2px;white-space:nowrap}
html[data-theme=dark] sup.fwd{background:#4a3d12;color:#f1d98a}
.st-ok,.st-written{background:#d6f3dc;color:#17582a}.st-draft{background:#ffefc2;color:#6f4b00}
html[data-theme=dark] .chip{background:#2c3442;color:#c4cbd8}
.bb{padding:.35rem .6rem .5rem}.bb p{margin:.3rem 0}.bb ul{margin:.3rem 0;padding-left:1.15rem}.bb li{margin:.12rem 0}
.math{margin:.35rem 0;padding:.4rem .6rem;border-left:5px solid hsl(var(--h) 60% 55%);background:hsl(var(--h) 90% 92%);border-radius:.35rem;font:600 14px/1.5 ui-monospace,SFMono-Regular,Menlo,Consolas,monospace;overflow-wrap:anywhere;color:#18202c}
html[data-theme=dark] .math{background:hsl(var(--h) 25% 20%);color:#e7eaf0}
.breaks{border-left:4px solid #d9822b;background:#fff1e0;padding:.3rem .55rem;border-radius:.3rem;color:#5a2e00}
html[data-theme=dark] .breaks{background:#3a2412;color:#f6d3ae}
.built,.used{font:13px/1.45 system-ui,sans-serif;color:var(--mut)}
.fact,.logic,.storybox2{margin:.4rem 0;padding:.3rem .55rem;border-radius:.4rem;border:1px solid var(--fb);background:var(--fbg);color:var(--fc)}
.fact{--fb:#e0b020;--fbg:#fff4d1;--fc:#4a3600}.logic{--fb:#6f9fdc;--fbg:#e4effc;--fc:#163050}.storybox2,.storybox{--fb:#9b7bd0;--fbg:#efe6fb;--fc:#3d2468}
html[data-theme=dark] .fact{--fbg:#3a2f0c;--fc:#f3dc9a}html[data-theme=dark] .logic{--fbg:#14263d;--fc:#cfe0f7}html[data-theme=dark] .storybox2,html[data-theme=dark] .storybox{--fbg:#2a1f3d;--fc:#dccdf4}
.fact .meta{font-size:12px;margin-top:.15rem;color:inherit;opacity:.8}
.tag{font:700 10.5px/1 system-ui,sans-serif;letter-spacing:.04em;text-transform:uppercase;margin-right:.4rem;padding:.14rem .45rem;border-radius:1em;background:var(--card);color:var(--fc);border:1px solid var(--fb)}
details.story{margin:.4rem 0}details.story>summary{font-weight:700;font-family:system-ui,sans-serif;font-size:14px;color:#3d2468}
html[data-theme=dark] details.story>summary{color:#dccdf4}
.storybox{margin:.25rem 0;padding:.3rem .55rem;border-radius:.4rem;border:1px solid var(--fb);background:var(--fbg);color:var(--fc)}
.storybox p{margin:.2rem 0}.nostory{font:13px system-ui,sans-serif;color:var(--mut)}
.lab{font:700 11px system-ui,sans-serif;padding:.05rem .4rem;border-radius:1rem;background:#e4e8ef;color:#434d5c}
.lab-documented{background:#d6f3dc;color:#17582a}.lab-independent{background:#d9e8ff;color:#1b4a8a}.lab-folklore{background:#ffe6c4;color:#78410a}
.src{font:12.5px system-ui,sans-serif;color:var(--mut)}.fid{font:700 11.5px ui-monospace,Menlo,monospace;background:#ffe9a8;color:#4a3600;padding:0 .3rem;border-radius:.25rem}
details.more{margin:.35rem 0}details.more>summary{font:600 13px system-ui,sans-serif;color:var(--mut)}
.pressure,.onaws,.nums,.refl,.dsec{margin:.35rem 0}.pressure h5,.onaws h5,.nums h5,.refl h5,.dsec h5{margin:.1rem 0;font:800 12px system-ui,sans-serif;letter-spacing:.05em;text-transform:uppercase;color:var(--c4)}
.pressure{background:var(--c1);border-left:4px solid var(--c5);padding:.25rem .5rem;border-radius:.3rem}
.parts{display:grid;gap:.25rem;margin:.4rem 0}.part{display:grid;grid-template-columns:6.2rem 1fr;gap:.5rem;padding:.25rem .45rem;background:var(--c1);border-radius:.3rem}
.part p{margin:.1rem 0}.part ul{margin:.1rem 0}.pl{font:800 12px system-ui,sans-serif;text-transform:uppercase;letter-spacing:.04em;color:var(--c4)}
.part-breaks{background:#fff1e0}html[data-theme=dark] .part-breaks{background:#3a2412}
.drill{font:13px system-ui,sans-serif}.drl>.bt{background:var(--c3);color:var(--c4)}.dgrid{--min:22rem}.dgiv,.dgo,.dans{margin:.25rem 0;font:14px/1.45 system-ui,sans-serif}.dans{padding:.25rem .5rem;border-left:4px solid #2f9e5a;background:#e1f5e8;border-radius:.3rem;color:#12452a}html[data-theme=dark] .dans{background:#12301f;color:#bff0c9}.todo{font:13px system-ui,sans-serif;color:#a24b1a}.ask{font:15px/1.45 Georgia,serif}
.pu b{font-family:ui-monospace,Menlo,monospace;font-size:12px}
.dsn{border-left:5px solid var(--c5)}.dsn>.bt{background:var(--c3);color:var(--c4)}.dsg{--min:36rem}
.step{margin:.45rem 0;border:1px solid var(--c3);border-radius:.45rem;background:var(--card);overflow:hidden}
.step>h4{margin:0;padding:.28rem .55rem;font:800 .95rem/1.3 system-ui,sans-serif;background:var(--c2);color:var(--c4)}
.step .parts{margin:.3rem .4rem .4rem}.part-pressure{background:#fff1e0}.part-cost{background:#fdecee}.part-block{background:var(--c2)}
html[data-theme=dark] .part-pressure{background:#3a2412}html[data-theme=dark] .part-cost{background:#3a1a20}
.tw{overflow-x:auto;margin:.4rem 0}.tw table{border-collapse:collapse;width:100%;font:13px/1.4 system-ui,sans-serif}
.tw th,.tw td{border:1px solid var(--c3);padding:.25rem .45rem;text-align:left;vertical-align:top}
.glance th:nth-child(1),.glance td:nth-child(1),.glance th:nth-child(4),.glance td:nth-child(4),.glance th:nth-child(6),.glance td:nth-child(6){white-space:nowrap}.tw th{background:var(--c2);color:var(--c4);font-weight:800}
.cd{margin:.4rem 0;border:1px solid hsl(var(--h) 45% 70%);border-radius:.35rem;overflow:hidden}
.cdh,.cd>summary{display:flex;align-items:center;gap:.4rem;padding:.25rem .5rem;background:hsl(var(--h) 70% 88%);font:700 12.5px system-ui,sans-serif;color:hsl(var(--h) 70% 18%)}
html[data-theme=dark] .cdh,html[data-theme=dark] .cd>summary{background:hsl(var(--h) 30% 24%);color:hsl(var(--h) 80% 88%)}
.cd small{font-weight:600;opacity:.85}.cd.more>summary{color:hsl(var(--h) 70% 18%)}html[data-theme=dark] .cd.more>summary{color:hsl(var(--h) 80% 88%)}
.cp{margin-left:auto;font:700 11.5px system-ui,sans-serif;padding:.2rem .6rem;border-radius:.3rem;border:1px solid hsl(var(--h) 55% 45%);background:var(--card);color:hsl(var(--h) 70% 22%);cursor:pointer}
.cp.ok{background:hsl(var(--h) 55% 30%);color:#fff}html[data-theme=dark] .cp:not(.ok){color:hsl(var(--h) 80% 88%);border-color:hsl(var(--h) 40% 52%)}
pre.code{margin:0;padding:.5rem .6rem;background:var(--code);white-space:pre-wrap;overflow-wrap:anywhere;font:12.5px/1.42 ui-monospace,SFMono-Regular,Menlo,Consolas,monospace;tab-size:4;color:var(--fg)}
pre.code .cm{color:var(--mut)}code{font:.92em ui-monospace,SFMono-Regular,Menlo,Consolas,monospace;overflow-wrap:anywhere}
@media (max-width:600px){main{padding:.35rem .35rem 3rem}.lh h2{font-size:1.15rem}.lay>.grid,.lay>.sec,.lay>.pad{margin-left:.35rem;margin-right:.35rem}.hero{padding:0 .6rem .4rem}.rb{margin:0 -.6rem .4rem}.part{grid-template-columns:1fr}}
</style></head><body id="top" data-scope>
<header>
<div class="r1"><input id="q" type="search" placeholder="Search an axiom, a block, a rung or a problem" autocomplete="off">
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
var IDX=%INDEX%;
var q=document.getElementById('q'),hits=document.getElementById('hits'),root=document.documentElement;
function reveal(t){var d=t.closest('details');while(d){d.open=true;d=d.parentElement?d.parentElement.closest('details'):null;}}
function setAll(sc,open){
  if(open&&sc.tagName==='DETAILS')sc.open=true;
  var ds=sc.querySelectorAll('details');
  for(var i=0;i<ds.length;i++){ds[i].open=open;}
}
function copy(text,btn){
  function done(ok){var o=btn.getAttribute('data-l');if(!o){o=btn.textContent;btn.setAttribute('data-l',o);}
    btn.textContent=ok?'Copied':'Copy failed';btn.classList.toggle('ok',ok);setTimeout(function(){btn.textContent=o;btn.classList.remove('ok');},1300);}
  function legacy(){try{var ta=document.createElement('textarea');ta.value=text;ta.setAttribute('readonly','');
    ta.style.cssText='position:fixed;top:0;left:0;opacity:0';document.body.appendChild(ta);ta.select();ta.setSelectionRange(0,text.length);
    var ok=document.execCommand('copy');document.body.removeChild(ta);done(ok);}catch(e){done(false);}}
  if(navigator.clipboard&&navigator.clipboard.writeText){try{navigator.clipboard.writeText(text).then(function(){done(true);},legacy);}catch(e){legacy();}}else legacy();
}
document.addEventListener('click',function(e){
  var t=e.target;if(!t||!t.closest)return;var b=t.closest('button');
  if(b){
    if(b.classList.contains('cp')){e.preventDefault();var box=b.closest('.cd'),pre=box&&box.querySelector('pre');if(pre)copy(pre.textContent,b);return;}
    var act=b.getAttribute('data-act');
    if(act){e.preventDefault();setAll(b.closest('[data-scope]')||document.body,act==='open');return;}
  }
  var a=t.closest('a[href^="#"]');
  if(a){var el=document.getElementById(decodeURIComponent(a.getAttribute('href').slice(1)));if(el)reveal(el);}
});
q.addEventListener('input',function(){
  var s=q.value.trim().toLowerCase();hits.innerHTML='';if(!s)return;var n=0;
  for(var i=0;i<IDX.length&&n<30;i++){
    var e=IDX[i];var hay=(e.id+' '+e.t).toLowerCase();
    if(hay.indexOf(s)>=0){
      var a=document.createElement('a');a.href='#'+e.h;a.textContent=e.id+' · '+e.t;
      a.onclick=function(){var id=this.getAttribute('href').slice(1);hits.innerHTML='';q.value='';var t=document.getElementById(id);if(t)reveal(t);};
      hits.appendChild(a);n++;
    }
  }
});
function openHash(){var h=location.hash.slice(1);if(!h)return;var t=document.getElementById(decodeURIComponent(h));if(t){reveal(t);t.scrollIntoView();}}
window.addEventListener('hashchange',openHash);openHash();
(function(){
  var KEY='aws-atlas-known',boxes=document.querySelectorAll('.mi input'),cnt=document.getElementById('memocount'),base=cnt?cnt.textContent:'',known={};
  try{known=JSON.parse(localStorage.getItem(KEY)||'{}')||{};}catch(err){known={};}
  function show(){var n=0;for(var i=0;i<boxes.length;i++){if(boxes[i].checked)n++;}if(cnt)cnt.textContent=base+' · '+n+' of '+boxes.length+' known';}
  for(var i=0;i<boxes.length;i++){boxes[i].checked=!!known[boxes[i].getAttribute('data-k')];
    boxes[i].addEventListener('change',function(){if(this.checked)known[this.getAttribute('data-k')]=1;else delete known[this.getAttribute('data-k')];
      try{localStorage.setItem(KEY,JSON.stringify(known));}catch(err){}show();});}
  show();
})();
(function(){
  var cv=document.getElementById('memocover'),mg=document.querySelector('.memogrid');
  if(!cv||!mg)return;
  cv.addEventListener('click',function(){
    var on=mg.classList.toggle('cover'),cs=mg.querySelectorAll('code.rev'),i;
    for(i=0;i<cs.length;i++){cs[i].classList.remove('rev');}
    cv.textContent=on?'Show the rules':'Cover the rules';
  });
  mg.addEventListener('click',function(e){
    var t=e.target;
    if(mg.classList.contains('cover')&&t&&t.tagName==='CODE'){e.preventDefault();t.classList.toggle('rev');}
  });
})();
(function(){
  var mp=document.getElementById('depmap');if(!mp)return;
  var chips=mp.querySelectorAll('button.mc'),info=document.getElementById('mapinfo'),by={},cur='',S=['m-sel','m-up','m-u1','m-dn','m-d1','m-dim'],n;
  for(n=0;n<chips.length;n++){by[chips[n].getAttribute('data-id')]=chips[n];}
  function ids(s){return s?s.split(' '):[];}
  function many(k,one,more){return k+' '+(k===1?one:more);}
  function clear(){
    var i,j;
    for(i=0;i<chips.length;i++){for(j=0;j<S.length;j++){chips[i].classList.remove(S[j]);}chips[i].setAttribute('aria-pressed','false');}
    cur='';info.textContent='Nothing picked yet. Tap a part.';
  }
  function put(list,cls){var i;for(i=0;i<list.length;i++){if(by[list[i]])by[list[i]].classList.add(cls);}}
  function pick(c){
    var id=c.getAttribute('data-id'),i;
    if(id===cur){clear();return;}
    clear();cur=id;
    var up=ids(c.getAttribute('data-up')),dn=ids(c.getAttribute('data-dn')),u1=ids(c.getAttribute('data-u1')),d1=ids(c.getAttribute('data-d1')),mark={};
    mark[id]=1;for(i=0;i<up.length;i++){mark[up[i]]=1;}for(i=0;i<dn.length;i++){mark[dn[i]]=1;}
    for(i=0;i<chips.length;i++){if(!mark[chips[i].getAttribute('data-id')])chips[i].classList.add('m-dim');}
    put(up,'m-up');put(u1,'m-u1');put(dn,'m-dn');put(d1,'m-d1');
    c.classList.add('m-sel');c.setAttribute('aria-pressed','true');
    var kd=c.getAttribute('data-k'),b=document.createElement('b'),a=document.createElement('a'),t=' · '+c.getAttribute('data-w')+(kd?' · '+kd:'')+'. ';
    b.textContent=c.getAttribute('data-n');
    t+=up.length?'It stands on '+many(up.length,'part','parts')+' ('+u1.length+' directly). ':'It stands on nothing. ';
    t+=dn.length?many(dn.length,'block is','blocks are')+' built on it ('+d1.length+' directly). ':'No block is built on it. ';
    a.href='#'+c.getAttribute('data-h');a.textContent='Open its page';
    info.textContent='';info.appendChild(b);info.appendChild(document.createTextNode(t));info.appendChild(a);
  }
  mp.addEventListener('click',function(e){
    var t=e.target,c;if(!t||!t.closest)return;
    c=t.closest('button.mc');if(c&&mp.contains(c)){pick(c);return;}
    c=t.closest('button.mx');if(c&&mp.contains(c)){clear();}
  });
  clear();
})();
var fs=document.getElementById('fs'),de=document.documentElement;
if(document.fullscreenEnabled||document.webkitFullscreenEnabled){fs.hidden=false;
  fs.onclick=function(){try{var on=document.fullscreenElement||document.webkitFullscreenElement,p;
    if(on)p=(document.exitFullscreen||document.webkitExitFullscreen).call(document);else p=(de.requestFullscreen||de.webkitRequestFullscreen).call(de);
    if(p&&p.catch)p.catch(function(){});}catch(err){}};}
var th=document.getElementById('th');
function setTheme(m){root.setAttribute('data-theme',m);th.textContent=m==='dark'?'Light':'Dark';try{localStorage.setItem('aws-atlas-theme',m);}catch(err){}}
var saved='light';try{saved=localStorage.getItem('aws-atlas-theme')||'light';}catch(err){}
setTheme(saved==='dark'?'dark':'light');
th.onclick=function(){setTheme(root.getAttribute('data-theme')==='dark'?'light':'dark');};
})();
</script></body></html>'''


def page(c, version, when):
    nav, body, toc, index = build_body(c)
    head = (HEAD.replace('%VER%', str(version)).replace('%WHEN%', when).replace('%STATS%', esc(stats(c))).replace('%TOC%', '\n'.join(toc)))
    head = head.replace('%MEMO%', memo_html(c) + map_html(c))
    out = TEMPLATE.replace('%NAV%', ''.join(nav)).replace('%HEAD%', head).replace('%BODY%', '\n'.join(body))
    out = out.replace('%INDEX%', json.dumps(index, separators=(',', ':')).replace('</', '<\\/'))
    return '<!-- V%d · %s CST -->\n%s\n' % (version, when, out)


def broken_links(text):
    ids = set(re.findall(r'\bid="([^"]+)"', text))
    return sorted({h for h in re.findall(r'href="#([^"]+)"', text) if h not in ids})


def main(argv):
    ap = argparse.ArgumentParser()
    ap.add_argument('--out')
    a = ap.parse_args(argv)
    c = load()
    when = d.now().strftime('%Y-%m-%d %H:%M')
    if a.out:
        out, ver = pathlib.Path(a.out), 1
    else:
        folder = ROOT / 'build'
        folder.mkdir(exist_ok=True)
        ver = 1 + max([int(m.group(1)) for p in folder.glob('aws-atlas-reading-edition_*_V*.html') for m in [re.search(r'_V(\d+)\.html$', p.name)] if m] or [0])
        out = folder / ('aws-atlas-reading-edition_%s_V%d.html' % (when[:10], ver))
    text = page(c, ver, when)
    out.write_text(text, encoding='utf-8')
    bad = broken_links(text)
    print('wrote %s (%d KB), version %d' % (out, len(text) // 1024, ver))
    print('axioms %d, blocks %d, pages %d' % (len(c.axioms), len(c.blocks), len(c.pages)))
    if bad:
        print('LINKS WITH NO TARGET (%d): %s' % (len(bad), ', '.join(bad[:12])))
        return 1
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
