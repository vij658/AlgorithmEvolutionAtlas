#!/usr/bin/env python3
"""atlas.py: the one command a session needs. It keeps the Atlas consistent so no session has to remember it.

  python3 -I tools/atlas.py next STAGE [-n N] [--any] [--proposal NAME]    what to work on next: skeleton | card | verify | fix | redo
  python3 -I tools/atlas.py pack IDEA [--hash]           the context pack for one idea; read this and nothing else
  python3 -I tools/atlas.py index [--cat N]                  every idea id and name, grouped by subcategory (about 10 tokens each)
  python3 -I tools/atlas.py find WORDS...                   look an idea up by words (ids and names only)
  python3 -I tools/atlas.py candidates D01|D02|D09 [--size N]   the next open items with their likely ideas (ranked by code, judged by you)
  python3 -I tools/atlas.py needs IDEA PARENT... --glue TEXT     set an idea's parents (A + B = C); also --none, --batch FILE.csv
  python3 -I tools/atlas.py needs --batch FILE.csv --propose NAME    keep a pass as a proposal; then --compare A B, or --merge A B (applies what both agree on)
  python3 -I tools/atlas.py link IDEA DIM ITEM [--role R --match M --confidence C --by WHO]    or --batch FILE.csv, or --none DIM ITEM...
  python3 -I tools/atlas.py place IDEA PROBLEM DELTA [--also IDS]      put a LeetCode problem under an idea (delta: anchor|constraint|structure|combo); or --batch FILE.csv, or --none PROBLEM...
  python3 -I tools/atlas.py place --drop PROBLEM [IDEA] --note WHY      take a placement back (a checker found it wrong); cards that used it go stale
  python3 -I tools/atlas.py merge DUPLICATE KEEP [--note TEXT]     two ideas are one: keep one, nothing is deleted
  python3 -I tools/atlas.py gate [CARD...] [--all] [--example] [--public]      check a card, or everything
  python3 -I tools/atlas.py verify IDEA ok|fail [--note TEXT]     a fresh session checked the card; ok marks it verified
  python3 -I tools/atlas.py log IDEA STAGE RESULT [--note TEXT]     record that a stage ran
  python3 -I tools/atlas.py status                       where the work stands
  python3 -I tools/atlas.py seed                         add missing seed rows from the extracted inputs (never overwrites)

Files it reads and writes (all under data/): ideas.csv, idea-links.csv, placements.csv, pipeline.csv (the ledger, append-only),
and one card per idea in ideas/<id>.md. Nothing is ever deleted: a duplicate idea gets merged_into, it keeps its row and id.
Sizes in tokens are estimates (about 4 characters each); real cost comes from the usage screen.
"""
import argparse
import collections
import csv
import datetime
import functools
import hashlib
import os
import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import dims  # noqa: E402

IDEA_COLS = ['idea_id', 'name', 'kind', 'category_no', 'category', 'subcategory', 'origin', 'needs', 'glue', 'merged_into', 'note']
LINK_COLS = ['idea_id', 'dim', 'item_id', 'role', 'match', 'confidence', 'by']
PLACE_COLS = ['problem_id', 'idea_id', 'delta', 'also_needs', 'confidence', 'by']
LEDGER_COLS = ['date', 'idea_id', 'stage', 'result', 'pack_hash', 'tokens_est', 'session', 'note']
NONE_COLS = ['dim', 'item_id', 'by', 'date', 'note']
LINKS_PUBLIC = 'data/idea-links.csv'
LINKS_PRIVATE = 'data/idea-links-private.csv'
KINDS = {'unknown', 'idea', 'structure', 'technique', 'problem', 'foundation', 'system'}
ROLES = {'is', 'names', 'uses', 'part-of'}
MATCHES = {'seed', 'exact-title', 'exact-name', 'judged', 'review'}
CONFIDENCE = {'high', 'medium', 'low', 'review'}
DELTAS = {'anchor', 'constraint', 'structure', 'combo'}
STAGES = ['seed', 'resolve', 'skeleton', 'card', 'verify', 'publish']
RESULTS = {'ok', 'fail', 'skip', 'none'}
SECTIONS = ['Need', 'Wall', 'Fix', 'Invariant', 'Cost', 'Cues', 'Problems', 'History', 'Dimensions']
HISTORY_LABELS = {'documented', 'independent', 'folklore', 'unknown'}
MAX_WORDS = 650
MAX_QUOTE_WORDS = 15
RULES = ('Write data/ideas/<id>.md from templates/card.md. Sections: Need, Wall (with a number), Fix, Invariant, Cost, Cues, Problems '
         '(LC | Title | Delta | Why), History (each bullet ends [label: documented|independent|folklore|unknown] and has [src: ...] '
         'unless unknown), Dimensions (one "- Dxx: ..." bullet for each HIT dimension above that is more than a plain seed). '
         'Own words, at most 650 words, no quotation of 16 words or more, no problem statements. Then gate, then log.')


def die(msg):
    print('ERROR:', msg)
    raise SystemExit(1)


def split(v):
    return [x for x in (v or '').split('|') if x]


def norm(t):
    t = t.lower().replace('&', 'and')
    t = re.sub(r'\([^)]*\)', ' ', t)
    return re.sub(r'[^a-z0-9]+', ' ', t).strip()


def tokens(text):
    return max(1, round(len(text) / 4))


def rows(root, rel):
    p = dims.find(root, rel)
    return dims.read_csv(p) if p else []


def save(root, rel, cols, data):
    p = pathlib.Path(root) / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    tmp = p.with_name(p.name + '.tmp')
    with open(tmp, 'w', newline='', encoding='utf8') as f:
        w = csv.DictWriter(f, fieldnames=cols, lineterminator='\n')
        w.writeheader()
        for r in data:
            w.writerow({c: r.get(c, '') for c in cols})
    os.replace(tmp, p)


def save_links(ctx):
    """Links to private inputs live in their own file, so the public file can never carry them."""
    for r in ctx.links:
        r['_src'] = 'prv' if ctx.dimrow.get(r['dim'], {}).get('visibility') == 'private' else 'pub'
    save(ctx.root, LINKS_PUBLIC, LINK_COLS, [r for r in ctx.links if r['_src'] == 'pub'])
    prv = [r for r in ctx.links if r['_src'] == 'prv']
    found = dims.find(ctx.root, LINKS_PRIVATE)
    if prv or found:
        rel = str(found.relative_to(ctx.root)) if found else (f'private/{LINKS_PRIVATE}' if (ctx.root / 'private').is_dir() else LINKS_PRIVATE)
        save(ctx.root, rel, LINK_COLS, prv)


def canon(ideas, i):
    seen = set()
    while i in ideas and ideas[i]['merged_into'] and i not in seen:
        seen.add(i)
        i = ideas[i]['merged_into']
    return i


def levels(ideas):
    """Level = 1 + the deepest parent; an idea with no parents is level 0. Returns (levels, ids found in a cycle)."""
    memo, onpath, cyc = {}, set(), set()

    def go(i):
        if i in memo:
            return memo[i]
        if i in onpath:
            cyc.add(i)
            return 0
        onpath.add(i)
        ps = [canon(ideas, p) for p in split(ideas[i]['needs']) if canon(ideas, p) in ideas and canon(ideas, p) != i]
        v = 1 + max(go(p) for p in ps) if ps else 0
        onpath.discard(i)
        memo[i] = v
        return v

    for i in ideas:
        go(i)
    return memo, sorted(cyc)


class Ctx:
    """Everything one command needs, loaded once and indexed lazily."""

    def __init__(self, root):
        self.root = pathlib.Path(root).resolve()
        self.reg = []
        for _, p in dims.registries(self.root):
            self.reg += dims.read_csv(p)
        self.dimrow = {r['id']: r for r in self.reg}
        self.ideas = {r['idea_id']: r for r in rows(self.root, 'data/ideas.csv')}
        self.links = [dict(r, _src='pub') for r in rows(self.root, LINKS_PUBLIC)] + \
                     [dict(r, _src='prv') for r in rows(self.root, LINKS_PRIVATE)]
        self.place = rows(self.root, 'data/placements.csv')
        self.ledger = rows(self.root, 'data/pipeline.csv')
        self.nones = rows(self.root, 'data/link-none.csv')
        self.lc = {r['id']: r for r in rows(self.root, 'data/leetcode-problems.csv')}

    @functools.cached_property
    def ids(self):
        out = {}
        for dim, sources in dims.ID_SOURCES.items():
            got = set()
            for rel, col in sources:
                got |= {r[col] for r in rows(self.root, rel)}
            if got:
                out[dim] = got
        tags = {'tag:' + t for r in self.lc.values() for t in r['tags'].split('; ') if t}
        if tags:
            out['D02'] = tags
        return out

    @functools.cached_property
    def lv(self):
        return levels(self.ideas)

    @functools.cached_property
    def by_idea(self):
        d = collections.defaultdict(list)
        for l in self.links:
            d[canon(self.ideas, l['idea_id'])].append(l)
        return d

    @functools.cached_property
    def tagidx(self):
        d = collections.defaultdict(list)
        for r in self.lc.values():
            for t in r['tags'].split('; '):
                if t:
                    d[t].append(r)
        return d

    @functools.cached_property
    def chapters(self):
        return {r['label']: r for r in rows(self.root, 'data/atlas-chapters.csv')}

    @functools.cached_property
    def sections(self):
        return {r['section']: r for r in rows(self.root, 'data/atlas-sections.csv')}

    @functools.cached_property
    def variants(self):
        return {r['line']: r for r in rows(self.root, 'data/atlas-variants.csv')}

    @functools.cached_property
    def aprob(self):
        return {r['line']: r for r in rows(self.root, 'data/atlas-problems.csv')}

    @functools.cached_property
    def ch_problems(self):
        d = collections.defaultdict(list)
        for r in self.aprob.values():
            d[r['chapter']].append(r)
        return d

    @functools.cached_property
    def xw(self):
        return {r['from_id']: r['to_id'] for r in rows(self.root, 'data/crosswalk-atlas-lc.csv')}

    @functools.cached_property
    def edges(self):
        d = collections.defaultdict(list)
        for r in rows(self.root, 'data/atlas-edges.csv'):
            if r['kind'] in ('came_from', 'leads_to'):
                for ref in r['refs'].split():
                    d[(r['chapter'], r['kind'])].append(ref)
        return d

    def done(self, stage):
        return {r['idea_id'] for r in self.ledger if r['stage'] == stage and r['result'] in ('ok', 'none')}

    def card_path(self, iid):
        return self.root / 'data' / 'ideas' / f'{iid}.md'

    def hit_dims(self, iid, strict=True):
        """Dimensions with a link to this idea. With strict, a plain seed self-link does not count."""
        return sorted({l['dim'] for l in self.by_idea.get(iid, []) if not (strict and l['match'] == 'seed')})


# ---------------------------------------------------------------- cards

def read_card(path):
    text = pathlib.Path(path).read_text(encoding='utf8')
    m = re.match(r'---\n(.*?)\n---\n(.*)\Z', text, re.S)
    if not m:
        return None, {}, text
    fm = {}
    for ln in m.group(1).splitlines():
        k, _, v = ln.partition(':')
        if k.strip():
            fm[k.strip()] = v.strip()
    secs, cur = {}, None
    for ln in m.group(2).splitlines():
        h = re.match(r'##\s+(.+?)\s*$', ln)
        if h:
            cur = h.group(1).strip()
            secs[cur] = []
        elif cur is not None:
            secs[cur].append(ln)
    return fm, {k: '\n'.join(v).strip() for k, v in secs.items()}, m.group(2)


def card_fix(ctx, iid):
    p = ctx.card_path(iid)
    if not p.exists():
        return ''
    _, secs, _ = read_card(p)
    first = re.split(r'(?<=[.!?])\s', secs.get('Fix', '').strip())[0]
    return first[:170]


def table_rows(text):
    out = []
    for ln in text.splitlines():
        ln = ln.strip()
        if not ln.startswith('|'):
            continue
        cells = [c.strip() for c in ln.strip('|').split('|')]
        if all(re.fullmatch(r':?-{2,}:?', c) for c in cells if c):
            continue
        out.append(cells)
    return out


# ---------------------------------------------------------------- pack

def fmt_default(ctx, mine):
    return ', '.join(l['item_id'] for l in mine[:6]) + (f' (+{len(mine) - 6} more)' if len(mine) > 6 else '')


def short_problem(r):
    return f"#{r['id']} {r['title']} ({r['difficulty'][0]}{'*' if r['premium'] == 'yes' else ''})"


def fmt_d01(ctx, mine):
    shown = [ctx.lc[l['item_id']] for l in mine[:6] if l['item_id'] in ctx.lc]
    return ('; '.join(short_problem(r) for r in shown) + (f' (+{len(mine) - len(shown)} more)' if len(mine) > len(shown) else '')
            + (' [* premium: title only, never copy its statement]' if any(r['premium'] == 'yes' for r in shown) else ''))


def fmt_d02(ctx, mine):
    out = []
    for l in mine[:3]:
        tag = l['item_id'][4:]
        ps = ctx.tagidx.get(tag, [])
        by = collections.Counter(p['difficulty'][0] for p in ps)
        rank = {'E': 0, 'M': 1, 'H': 2}
        ex = sorted(ps, key=lambda p: (rank[p['difficulty'][0]], int(p['id'])))
        pick = [p for p in ex if p['difficulty'][0] == 'E'][:2] + [p for p in ex if p['difficulty'][0] == 'M'][:3] + [p for p in ex if p['difficulty'][0] == 'H'][:1]
        out.append(f"tag \"{tag}\" on {len(ps)} problems (E {by['E']}, M {by['M']}, H {by['H']}), e.g. " + '; '.join(short_problem(p) for p in pick))
    return ' | '.join(out)


def fmt_d03(ctx, mine):
    out = []
    for l in mine[:2]:
        r = next((x for x in ctx.ideas.values() if x['origin'] == 'D03:' + l['item_id']), None)
        out.append(f"{l['item_id']}" + (f" in category {r['category_no']} {r['category']} > {r['subcategory']}" if r else ''))
    return '; '.join(out)


def chapter_lc(ctx, ch, only=None, limit=8):
    """Canonical problems of a chapter that match a LeetCode problem, as "#id Title [labels]"."""
    out, seen = [], set()
    for p in ctx.ch_problems.get(ch, []):
        lc = ctx.xw.get(p['line'])
        pats = p['patterns'].split()
        if not lc or lc in seen or lc not in ctx.lc or (only and not set(pats) & set(only)):
            continue
        seen.add(lc)
        lab = ' '.join([f'P{x}' for x in pats[:2]] + [f'B{x}' for x in p['blind'].split()[:1]])
        out.append(f"#{lc} {ctx.lc[lc]['title']}" + (f' [{lab}]' if lab else ''))
    return out[:limit], max(0, len(out) - limit)


def fmt_d09(ctx, mine):
    out = []
    covered = {ctx.variants[l['item_id']]['chapter'] for l in mine if l['item_id'] in ctx.variants}
    for l in mine[:3]:
        it = l['item_id']
        if it in ctx.chapters:
            c = ctx.chapters[it]
            sec = ctx.sections.get(c['section'], {})
            probs = ctx.ch_problems.get(it, [])
            shown, more = ([], 0) if it in covered else chapter_lc(ctx, it)
            cf = ' '.join(ctx.edges.get((it, 'came_from'), [])) or '-'
            lt = ' '.join(ctx.edges.get((it, 'leads_to'), [])) or '-'
            out.append(f"Ch.{it} {c['title']} [{c['section']} {sec.get('name', '').title()}]; came from {cf}; leads to {lt}; "
                       f"{len(probs)} canonical problems" + (': ' + '; '.join(shown) + (f' (+{more} more)' if more else '') if shown else ''))
        elif it in ctx.variants:
            v = ctx.variants[it]
            shown, more = chapter_lc(ctx, v['chapter'], only=v['patterns'].split(), limit=6)
            out.append(f"variant {it} {v['name']} in Ch.{v['chapter']}" + (f" (Pattern {v['patterns']})" if v['patterns'] else '')
                       + ('; its canonical problems: ' + '; '.join(shown) + (f' (+{more} more)' if more else '') if shown else ''))
        elif it in ctx.aprob:
            p = ctx.aprob[it]
            out.append(f"canonical problem {it} {p['title']} in Ch.{p['chapter']}")
    return ' | '.join(out) + (f' (+{len(mine) - 3} more)' if len(mine) > 3 else '')


FORMATTERS = {'D01': fmt_d01, 'D02': fmt_d02, 'D03': fmt_d03, 'D09': fmt_d09}


def why_unknown(d):
    if d['visibility'] == 'notes-only':
        return 'notes only, no rows'
    if d['check'] == 'external':
        return 'lives in another repository, not extracted'
    return 'registered, not extracted'


def dim_line(ctx, d, mine):
    """One line for a dimension that has rows to look at. Returns None for one that is silent (grouped by the caller)."""
    head = f"{d['id']} {d['name']}"
    if mine:
        return f"{head}: HIT {len(mine)} - {FORMATTERS.get(d['id'], fmt_default)(ctx, mine)}"
    if d['id'] in ctx.ids:
        return f'{head}: none linked yet'
    return None


def item_fp(ctx, dim, item):
    """What a linked item says, as text. A change here changes the hash of every idea linked to it."""
    if dim == 'D01' and item in ctx.lc:
        r = ctx.lc[item]
        return f"{r['id']}|{r['title']}|{r['difficulty']}|{r['premium']}"
    if dim == 'D02':
        return item
    if dim == 'D03':
        r = next((x for x in ctx.ideas.values() if x['origin'] == 'D03:' + item), None)
        return f"{item}|{r['name']}|{r['category_no']}|{r['subcategory']}" if r else item
    if dim == 'D09':
        if item in ctx.chapters:
            c = ctx.chapters[item]
            pr = sorted(f"{p['title']}|{p['patterns']}|{p['blind']}|{p['foundation']}|{ctx.xw.get(p['line'], '')}" for p in ctx.ch_problems.get(item, []))
            return (f"{item}|{c['title']}|{c['section']}|{c['family']}|{' '.join(ctx.edges.get((item, 'came_from'), []))}|"
                    f"{' '.join(ctx.edges.get((item, 'leads_to'), []))}|" + ';'.join(pr))
        if item in ctx.variants:
            v = ctx.variants[item]
            return f"{item}|{v['name']}|{v['patterns']}"
        if item in ctx.aprob:
            p = ctx.aprob[item]
            return f"{item}|{p['title']}|{p['patterns']}|{p['blind']}|{ctx.xw.get(item, '')}"
    return f'{dim}|{item}'


def placed(ctx, iid):
    """The placements of an idea, merged duplicates included, in teaching order: anchors first, then by problem number."""
    order = {d: n for n, d in enumerate(('anchor', 'constraint', 'structure', 'combo'))}
    mine = [x for x in ctx.place if canon(ctx.ideas, x['idea_id']) == iid]
    return sorted(mine, key=lambda x: (order.get(x['delta'], 9), int(x['problem_id']) if x['problem_id'].isdigit() else 10**9, x['problem_id']))


def placed_text(ctx, pl):
    """One placement as the pack prints it: number, title, difficulty, delta, and a mark when nobody has checked it."""
    r = ctx.lc.get(pl['problem_id'])
    what = f"#{pl['problem_id']} {r['title']} ({r['difficulty'][:1]}{', premium' if r['premium'] == 'yes' else ''})" if r else f"#{pl['problem_id']}"
    return f"{what} {pl['delta']}" + (f" [{pl['confidence']}]" if pl['confidence'] in ('low', 'review') else '')


def evidence(ctx, iid):
    """Everything a card is built from, as text lines. The hash of these lines is the pack hash, so a card goes out of date
    when (and only when) one of its real inputs changes, never because the pack was formatted differently."""
    r = ctx.ideas[iid]
    lvmap, _ = ctx.lv
    sk = ctx.done('skeleton')
    ev = [f"idea|{r['name']}|{r['kind']}|{r['category_no']}|{r['subcategory']}|{r['origin']}|{r['merged_into']}",
          f"level|{lvmap[iid] if iid in sk else '?'}|{'done' if iid in sk else 'open'}|{r['needs']}|{r['glue']}"]
    for p in split(r['needs']):
        q = canon(ctx.ideas, p)
        ev.append(f"parent|{q}|{ctx.ideas[q]['name']}|{card_fix(ctx, q)}")
    for l in sorted(ctx.by_idea.get(iid, []), key=lambda x: (x['dim'], x['item_id'])):
        if ctx.dimrow.get(l['dim'], {}).get('visibility') == 'private':
            continue
        ev.append(f"link|{l['dim']}|{l['item_id']}|{l['role']}|{item_fp(ctx, l['dim'], l['item_id'])}")
    for pl in sorted(placed(ctx, iid), key=lambda x: x['problem_id']):
        ev.append(f"place|{pl['problem_id']}|{pl['delta']}")
    return ev


def build_pack(ctx, iid):
    """The one thing a session reads for an idea. Its hash is the hash of the evidence (see evidence()), not of this text,
    so a change in how the pack is printed never makes a card look out of date."""
    ideas = ctx.ideas
    r = ideas[iid]
    lvmap, _ = ctx.lv
    sk = ctx.done('skeleton')
    core = [f"IDEA {iid} | {r['name']} | kind {r['kind']} | level {lvmap[iid] if iid in sk else '?'} | origin {r['origin']}"]
    if r['merged_into']:
        core.append(f"MERGED into {r['merged_into']} ({ideas[r['merged_into']]['name']}): work on that idea instead")
    core.append(f"WHERE category {r['category_no']} {r['category']} > {r['subcategory']}")
    ps = split(r['needs'])
    if ps:
        for p in ps:
            q = ideas.get(canon(ideas, p))
            if q:
                fx = card_fix(ctx, q['idea_id'])
                core.append(f"PARENT {q['idea_id']} {q['name']} (level {lvmap.get(q['idea_id'], '?')}); "
                            + (f'card yes, Fix: {fx}' if fx else 'no card yet'))
        core.append(f"GLUE {r['glue'] or '(not written)'}")
    elif iid in sk:
        core.append('PARENTS none: a foundation idea')
    else:
        core.append('PARENTS not decided yet (skeleton stage not done)')
    core.append('DIMENSIONS (HIT = linked rows; none linked yet = rows exist, nothing linked; unknown is not no)')
    mine_all = ctx.by_idea.get(iid, [])
    priv_lines = []

    def lines_for(group, sink):
        silent, absent = collections.defaultdict(list), []
        for d in group:
            ln = dim_line(ctx, d, [l for l in mine_all if l['dim'] == d['id']])
            if ln:
                sink.append(ln)
            elif d['status'] == 'planned':
                absent.append(d['id'])
            else:
                silent[why_unknown(d)].append(d['id'])
        if silent:
            sink.append('UNKNOWN, not extracted so silent: ' + '; '.join(f"{why}: {' '.join(ids)}" for why, ids in silent.items()))
        if absent:
            sink.append('NOT SUPPLIED YET: ' + ', '.join(absent))

    lines_for([d for d in ctx.reg if d['visibility'] != 'private'], core)
    lines_for([d for d in ctx.reg if d['visibility'] == 'private'], priv_lines)
    plc = placed(ctx, iid)
    if plc:
        core.append(f'PLACED PROBLEMS {len(plc)}: ' + '; '.join(placed_text(ctx, p) for p in plc[:10]) + (f'; and {len(plc) - 10} more' if len(plc) > 10 else '')
                    + ('  ([low] and [review] mean no one has checked the placement: use with care)' if any(p['confidence'] in ('low', 'review') for p in plc[:10]) else ''))
    h = hashlib.sha256('\n'.join(evidence(ctx, iid)).encode('utf8')).hexdigest()[:12]
    extra = []
    sib = [x['name'][:34] for x in ideas.values() if x['category_no'] == r['category_no'] and x['subcategory'] == r['subcategory']
           and x['idea_id'] != iid and not x['merged_into']]
    extra.append(f'SIBLINGS {len(sib)}: ' + '; '.join(sib[:20]))
    used = [x['idea_id'] for x in ideas.values() if iid in split(x['needs'])]
    if used:
        extra.append(f"USED BY {len(used)}: " + ', '.join(used[:6]))
    if priv_lines:
        extra.append('PRIVATE inputs (shown to help you; never put them in the public card, write them in private/ideas/' + iid + '.md):')
        extra += ['  ' + x for x in priv_lines]
    cp = ctx.card_path(iid)
    extra.append(f"CARD {'exists at ' + str(cp.relative_to(ctx.root)) if cp.exists() else 'not written yet'}; rules: CLAUDE.md and templates/card.md")
    body = '\n'.join(core + extra)
    return f'PACK {iid} hash {h} about {tokens(body) + 8} tokens\n' + body, h, tokens(body) + 8


# ---------------------------------------------------------------- gate

def integrity(ctx):
    errs, warns = [], []
    ideas = ctx.ideas
    for i, r in ideas.items():
        if r['kind'] not in KINDS:
            errs.append(f"ideas.csv {i}: kind '{r['kind']}' is not one of {sorted(KINDS)}")
        ps = split(r['needs'])
        for p in ps:
            if p == i:
                errs.append(f'ideas.csv {i}: needs itself')
            elif p not in ideas:
                errs.append(f'ideas.csv {i}: needs {p}, which is not an idea')
        if len(ps) >= 2 and not r['glue'].strip():
            errs.append(f'ideas.csv {i}: two or more parents but no glue')
        if r['merged_into'] and r['merged_into'] not in ideas:
            errs.append(f"ideas.csv {i}: merged_into {r['merged_into']} is not an idea")
    _, cyc = ctx.lv
    if cyc:
        errs.append(f'ideas.csv: the needs graph has a cycle through {cyc[:6]}')
    seen = set()
    for n, l in enumerate(ctx.links, 2):
        k = (l['idea_id'], l['dim'], l['item_id'])
        tag = f'idea-links.csv line {n}'
        if k in seen:
            errs.append(f'{tag}: duplicate link {k}')
        seen.add(k)
        if l['idea_id'] not in ideas:
            errs.append(f"{tag}: {l['idea_id']} is not an idea")
        if l['dim'] not in ctx.dimrow:
            errs.append(f"{tag}: {l['dim']} is not a registered dimension")
        elif l.get('_src') == 'pub' and ctx.dimrow[l['dim']]['visibility'] == 'private':
            errs.append(f"{tag}: a link to the private input {l['dim']} is in the public file; links to private inputs belong in {LINKS_PRIVATE}")
        elif l['dim'] in ctx.ids and l['item_id'] not in ctx.ids[l['dim']]:
            errs.append(f"{tag}: {l['dim']} has no item {l['item_id']}")
        for col, ok in (('role', ROLES), ('match', MATCHES), ('confidence', CONFIDENCE)):
            if l[col] not in ok:
                errs.append(f"{tag}: {col} '{l[col]}' is not one of {sorted(ok)}")
    for n, p in enumerate(ctx.place, 2):
        if p['problem_id'] not in ctx.lc:
            errs.append(f"placements.csv line {n}: LeetCode has no problem {p['problem_id']}")
        if p['idea_id'] not in ideas:
            errs.append(f"placements.csv line {n}: {p['idea_id']} is not an idea")
        if p['delta'] not in DELTAS:
            errs.append(f"placements.csv line {n}: delta '{p['delta']}' is not one of {sorted(DELTAS)}")
    for n, l in enumerate(ctx.ledger, 2):
        if l['idea_id'] not in ideas:
            errs.append(f"pipeline.csv line {n}: {l['idea_id']} is not an idea")
        if l['stage'] not in STAGES or l['result'] not in RESULTS:
            errs.append(f"pipeline.csv line {n}: stage '{l['stage']}' or result '{l['result']}' is not allowed")
    return errs, warns


def gate_card(ctx, path, example=False, public=False):
    errs, warns = [], []
    path = pathlib.Path(path)
    nm = path.name
    try:
        fm, secs, body = read_card(path)
    except OSError as e:
        return [f'{nm}: cannot read it ({e})'], []
    if fm is None:
        return [f'{nm}: no front matter (a --- block with id, name, pack_hash, status, date)'], []
    for k in ('id', 'name', 'pack_hash', 'status', 'date'):
        if not fm.get(k):
            errs.append(f'{nm}: front matter lacks {k}')
    iid = fm.get('id', '')
    if not example and path.stem != iid:
        errs.append(f'{nm}: the file must be named {iid}.md')
    if fm.get('status') not in ('draft', 'verified'):
        errs.append(f"{nm}: status must be draft or verified, not '{fm.get('status')}'")
    if fm.get('status') == 'verified' and not example:
        seen_ok = [r for r in ctx.ledger if r['idea_id'] == iid and r['stage'] == 'verify' and r['result'] == 'ok']
        if not seen_ok:
            errs.append(f'{nm}: status is verified but the ledger has no "verify ok" row; use: atlas.py verify {iid} ok')
        elif not public and iid in ctx.ideas and seen_ok[-1]['pack_hash'] != build_pack(ctx, iid)[1]:
            errs.append(f'{nm}: it was verified against an older pack; check it again with: atlas.py verify {iid} ok')
    if fm.get('date') and not re.fullmatch(r'\d{4}-\d{2}-\d{2}', fm['date']):
        errs.append(f'{nm}: date must look like 2026-12-14')
    idea = ctx.ideas.get(iid)
    if not idea:
        errs.append(f'{nm}: {iid} is not an idea in data/ideas.csv')
    else:
        if idea['merged_into']:
            errs.append(f"{nm}: {iid} was merged into {idea['merged_into']}; write that card instead")
        if fm.get('name') != idea['name']:
            errs.append(f"{nm}: name must be exactly '{idea['name']}'")
    for s in SECTIONS:
        if s not in secs:
            errs.append(f'{nm}: missing section "## {s}"')
        elif len(secs[s].split()) < 3:
            errs.append(f'{nm}: section "{s}" is empty')
    for s in secs:
        if s not in SECTIONS:
            warns.append(f'{nm}: extra section "{s}" is not part of the card')
    if 'Wall' in secs and not re.search(r'\d', secs['Wall']):
        errs.append(f'{nm}: the Wall needs a number (n, a step count, a size); say how big it gets and where the old way breaks')
    words = len(body.split())
    if words > MAX_WORDS:
        errs.append(f'{nm}: {words} words, the limit is {MAX_WORDS}')
    for a, b in re.findall(r'“([^”]+)”|"([^"\n]+)"', body):
        q = a or b
        if len(q.split()) > MAX_QUOTE_WORDS:
            errs.append(f'{nm}: a quotation of {len(q.split())} words ("{q[:40]}..."); quote at most {MAX_QUOTE_WORDS}, or put it in your own words')
    prows = table_rows(secs.get('Problems', ''))
    if prows and prows[0][0].lower() in ('lc', 'id', '#', 'problem'):
        prows = prows[1:]
    if not prows:
        warns.append(f'{nm}: no problem is placed on this card')
    for c in prows:
        pid = re.sub(r'^(LC|#)\s*', '', c[0], flags=re.I)
        if len(c) < 4:
            errs.append(f'{nm}: a Problems row needs LC | Title | Delta | Why, got {c}')
        elif pid not in ctx.lc:
            errs.append(f'{nm}: LeetCode has no problem number {pid}')
        else:
            if ctx.lc[pid]['title'].lower() != c[1].lower():
                errs.append(f"{nm}: problem {pid} is called '{ctx.lc[pid]['title']}', not '{c[1]}'")
            if c[2] not in DELTAS:
                errs.append(f"{nm}: problem {pid} has delta '{c[2]}', which is not one of {sorted(DELTAS)}")
            if len(c[3].split()) < 2:
                errs.append(f'{nm}: problem {pid} needs a reason in the last column')
            for pl in (placed(ctx, iid) if idea else []):
                if pl['problem_id'] == pid and pl['confidence'] in ('low', 'review'):
                    warns.append(f"{nm}: problem {pid} is placed under this idea with {pl['confidence']} confidence; a checker must confirm it fits (or drop it with: atlas.py place --drop {pid} {iid} --note WHY)")
    bullets = [b for b in secs.get('History', '').splitlines() if b.startswith('- ')]
    if not bullets:
        errs.append(f'{nm}: History needs at least one bullet (say "unknown" if nothing is documented)')
    for b in bullets:
        m = re.search(r'\[label:\s*(\w+)\]', b)
        if not m or m.group(1) not in HISTORY_LABELS:
            errs.append(f"{nm}: a History bullet lacks [label: {'|'.join(sorted(HISTORY_LABELS))}]: {b[:60]}")
        elif m.group(1) in ('documented', 'independent') and not re.search(r'\[src:\s*[^\]]{4,}\]', b):
            errs.append(f'{nm}: a {m.group(1)} History bullet needs [src: ...]: {b[:60]}')
    dimb = dict(re.findall(r'^- ([DP]\d+):\s*(.+)$', secs.get('Dimensions', ''), re.M))
    for d in dimb:
        if d not in ctx.dimrow:
            warns.append(f'{nm}: Dimensions mentions {d}, which is not in this tree\'s registry')
    low = body.lower()
    for d in ctx.reg:
        if d['visibility'] != 'private':
            continue
        nm_ = re.sub(r'\s*\([^)]*\)', '', d['name']).strip().lower()
        if re.search(r'\b' + re.escape(d['id'].lower()) + r'\b', low) or (len(nm_) >= 6 and nm_ in low):
            errs.append(f"{nm}: it mentions the private input {d['id']} {nm_}; move that to private/ideas/{iid}.md")
    if not example and idea:
        for d in ctx.hit_dims(iid):
            if d in ctx.dimrow and ctx.dimrow[d]['visibility'] == 'private':
                side = ctx.root / 'private' / 'ideas' / f'{iid}.md'
                if not side.exists() or f'- {d}:' not in side.read_text(encoding='utf8'):
                    errs.append(f'{nm}: the pack has a private hit on {d}; add "- {d}: ..." to private/ideas/{iid}.md (not to this card)')
                continue
            if d in ctx.dimrow and (d not in dimb or len(dimb[d].split()) < 3):
                errs.append(f'{nm}: the pack has a {d} hit; add a "- {d}: ..." bullet to Dimensions (what it says, or why you set it aside)')
        _, h, _ = build_pack(ctx, iid)
        if fm.get('pack_hash') != h:
            msg = f"{nm}: pack_hash {fm.get('pack_hash')} is not the current pack ({h}); the inputs changed, so read the pack again and revise"
            (warns if public else errs).append(msg)
    return errs, warns


def report(errs, warns):
    for w in warns:
        print('warning:', w)
    for e in errs:
        print('ERROR:', e)


def cmd_gate(ctx, a):
    errs, warns = [], []
    files = [pathlib.Path(f) for f in a.cards]
    if a.all or not files:
        e, w = integrity(ctx)
        errs += e
        warns += w
        cdir = ctx.root / 'data' / 'ideas'
        files = sorted(cdir.glob('I-*.md')) if cdir.exists() else []
        for f in files:
            e, w = gate_card(ctx, f, public=True)
            errs += e
            warns += w
        stale = sum(1 for w in warns if 'is not the current pack' in w)
        rc = dims.check(ctx.root)
        report(errs, warns)
        print(f'{len(ctx.ideas)} ideas, {len(ctx.links)} links, {len(files)} cards ({stale} stale), {len(errs)} error(s)')
        return 1 if errs or rc else 0
    for f in files:
        e, w = gate_card(ctx, f, example=a.example, public=a.public)
        errs += e
        warns += w
    report(errs, warns)
    print(f'{len(files)} card(s) checked, {len(errs)} error(s)' + ('' if errs else ': pass'))
    return 1 if errs else 0


# ---------------------------------------------------------------- the other verbs

def cmd_pack(ctx, a):
    if a.idea not in ctx.ideas:
        die(f'{a.idea} is not an idea (ids look like I-A0009)')
    text, h, _ = build_pack(ctx, a.idea)
    print(h if a.hash else text)
    return 0


def append_ledger(ctx, iid, stage, result, note='', session='', extra_tokens=0):
    _, h, t = build_pack(ctx, iid)
    row = {'date': datetime.date.today().isoformat(), 'idea_id': iid, 'stage': stage, 'result': result,
           'pack_hash': h, 'tokens_est': t + extra_tokens, 'session': session, 'note': note}
    ctx.ledger.append(row)
    save(ctx.root, 'data/pipeline.csv', LEDGER_COLS, ctx.ledger)


def cmd_log(ctx, a):
    if a.idea not in ctx.ideas:
        die(f'{a.idea} is not an idea')
    if a.stage not in STAGES or a.result not in RESULTS:
        die(f'stage is one of {STAGES}; result is one of {sorted(RESULTS)}')
    extra = tokens(ctx.card_path(a.idea).read_text(encoding='utf8')) if a.stage in ('card', 'verify') and ctx.card_path(a.idea).exists() else 0
    append_ledger(ctx, a.idea, a.stage, a.result, a.note or '', a.session or '', extra)
    print(f'logged {a.idea} {a.stage} {a.result}')
    return 0


def card_state(ctx, iid):
    p = ctx.card_path(iid)
    if not p.exists():
        return None
    fm, _, _ = read_card(p)
    return fm or {}


def queue(ctx, stage, proposal=None, any_parents=False):
    """What waits for a stage, in the order to work on it. This is the one definition: `next` prints it and tools/job.py serves it.
    Returns {'ids': [...], 'note': {id: why}, 'old': [...], 'held': n, 'group': [...]}:
      note   why a card failed its check (stage fix)
      old    drafts written against older inputs (stage verify); they wait in redo, not here
      held   ideas already in the named proposal (stage skeleton)
      group  the ideas of the first waiting subcategory (stage skeleton): one batch never crosses a subcategory"""
    ideas = ctx.ideas
    live = [i for i, r in ideas.items() if not r['merged_into']]
    lvmap, _ = ctx.lv
    sk = ctx.done('skeleton')
    q = {'ids': [], 'note': {}, 'old': [], 'held': 0, 'group': []}
    if stage == 'skeleton':
        held = set(load_proposal(ctx, proposal, must_exist=False)) if proposal else set()
        q['held'] = len(held)
        q['ids'] = [i for i in live if i not in sk and i not in held]
        if q['ids']:
            first = ideas[q['ids'][0]]
            q['group'] = [i for i in q['ids'] if ideas[i]['category_no'] == first['category_no'] and ideas[i]['subcategory'] == first['subcategory']]
    elif stage == 'card':
        todo = [i for i in live if i in sk and not ctx.card_path(i).exists()]
        if not any_parents:
            todo = [i for i in todo if all(ctx.card_path(canon(ideas, p)).exists() for p in split(ideas[i]['needs']))]
        q['ids'] = sorted(todo, key=lambda i: (lvmap[i], i))
    elif stage in ('verify', 'fix'):
        last = {}
        for r in ctx.ledger:
            if r['stage'] in ('card', 'verify'):
                last[r['idea_id']] = r
        failed = [i for i, r in last.items() if r['stage'] == 'verify' and r['result'] == 'fail' and i in ideas]
        if stage == 'fix':
            q['ids'] = failed
            q['note'] = {i: last[i]['note'] for i in failed}
        else:
            # a card that failed its check waits in fix until it is rewritten; it is not offered to a checker again before that.
            # Any other draft waits for a check, even one whose earlier version once passed: verify ok flips the status to
            # verified, so a card that reads draft again was rewritten after that check and its current text is unchecked.
            drafts = [i for i in live if card_state(ctx, i) is not None and card_state(ctx, i).get('status') == 'draft' and i not in failed]
            q['old'] = [i for i in drafts if card_state(ctx, i).get('pack_hash') != build_pack(ctx, i)[1]]
            q['ids'] = [i for i in drafts if i not in q['old']]
    elif stage == 'redo':
        q['ids'] = [i for i in live if card_state(ctx, i) is not None and card_state(ctx, i).get('pack_hash') != build_pack(ctx, i)[1]]
    else:
        die('stage is skeleton, card, verify, fix or redo')
    return q


def cmd_next(ctx, a):
    ideas = ctx.ideas
    lvmap, _ = ctx.lv
    sk = ctx.done('skeleton')
    q = queue(ctx, a.stage, a.proposal, a.any)
    if a.stage == 'skeleton':
        if a.proposal and not q['held']:
            print(f'(proposal {a.proposal} has no rows yet, so every idea without a skeleton is still open; check the spelling if you expected rows)')
        if not q['ids']:
            print('nothing left for skeleton')
            return 0
        first = ideas[q['ids'][0]]
        grp = q['group']
        print(f"batch: category {first['category_no']} {first['category']} > {first['subcategory']} ({len(grp)} left here, {len(q['ids'])} in all)")
        pick = grp[:a.n]
    elif a.stage == 'card':
        pick = q['ids'][:a.n]
        print(f"{len(q['ids'])} idea(s) ready for a card" + ('' if a.any else ' (parents already have cards; --any ignores that)'))
    elif a.stage == 'verify':
        pick = q['ids'][:a.n]
        print(f'{len(pick)} card(s) waiting for a fresh-session check (showing up to {a.n})')
        old = q['old']
        if old:
            print(f'  {len(old)} more draft(s) are out of date and wait in "next redo", not here: ' + ', '.join(old[:6]) + (' ...' if len(old) > 6 else ''))
    elif a.stage == 'fix':
        pick = q['ids'][:a.n]
        print(f"{len(q['ids'])} card(s) failed their check and wait for a fix (showing up to {a.n})")
        for i in pick:
            print(f"  why: {q['note'][i]}")
    else:
        pick = q['ids'][:a.n]
        print(f"{len(q['ids'])} card(s) are stale because an input changed")
    for i in pick:
        r = ideas[i]
        extra = f'  {link_summary(ctx, i)}' if a.stage == 'skeleton' else ''
        print(f"{i}  {r['name']}  (level {lvmap[i] if i in sk else '?'}; category {r['category_no']} > {r['subcategory']}){extra}")
    return 0


def link_summary(ctx, iid):
    """One short line of what is linked to an idea, plus ideas the table of contents says came before it. A hint, not an answer."""
    bits, hint = [], []
    for l in sorted(ctx.by_idea.get(iid, []), key=lambda x: (x['dim'], x['item_id'])):
        if l['dim'] == 'D03' or ctx.dimrow.get(l['dim'], {}).get('visibility') == 'private':
            continue
        if l['dim'] == 'D01':
            bits.append(f"#{l['item_id']}")
        elif l['dim'] == 'D02':
            bits.append(l['item_id'][4:])
        else:
            bits.append(f"{l['dim']}:{l['item_id']}")
            ch = l['item_id'].split('.')[0] if l['item_id'] in ctx.variants or l['item_id'] in ctx.aprob else l['item_id']
            for prev in ctx.edges.get((ch, 'came_from'), [])[:2]:
                for other in ctx.links:
                    if other['dim'] == 'D09' and other['item_id'] == prev and canon(ctx.ideas, other['idea_id']) != iid:
                        hint.append(canon(ctx.ideas, other['idea_id']))
    out = ('[' + '; '.join(bits[:6]) + ']') if bits else ''
    if hint:
        out += ' toc-hint: ' + ' '.join(sorted(set(hint))[:3])
    return out


def cmd_index(ctx, a):
    last = None
    for i, r in ctx.ideas.items():
        if r['merged_into'] or (a.cat and str(r['category_no']) != str(a.cat)):
            continue
        if (r['category_no'], r['subcategory']) != last:
            last = (r['category_no'], r['subcategory'])
            print(f"# {r['category_no']} {r['category']} > {r['subcategory']}")
        print(f"{i} {r['name']}")
    return 0


def apply_needs(ctx, updates, note=''):
    """updates: {idea_id: (parents, glue)}. Validates the whole change, then writes it, or writes nothing."""
    for i, (ps, glue) in updates.items():
        if i not in ctx.ideas:
            die(f'{i} is not an idea')
        if ctx.ideas[i]['merged_into']:
            die(f"{i} was merged into {ctx.ideas[i]['merged_into']}; set the parents there")
        ps2 = []
        for p in ps:
            if p not in ctx.ideas:
                die(f'{i}: parent {p} is not an idea')
            c = canon(ctx.ideas, p)
            if c == i:
                die(f'{i}: an idea cannot need itself')
            if c not in ps2:
                ps2.append(c)
        if len(ps2) >= 2 and not glue.strip():
            die(f'{i}: two or more parents need a glue (the one new thing that joins them)')
        ctx.ideas[i]['needs'] = '|'.join(ps2)
        ctx.ideas[i]['glue'] = glue.strip()
    _, cyc = levels(ctx.ideas)
    if cyc:
        die(f'that would make a cycle through {cyc[:6]}; nothing was written')
    save(ctx.root, 'data/ideas.csv', IDEA_COLS, list(ctx.ideas.values()))
    ctx.__dict__.pop('lv', None)
    for i in updates:
        append_ledger(ctx, i, 'skeleton', 'ok', note or ('needs set' if ctx.ideas[i]['needs'] else 'foundation'))


PROPOSAL_COLS = ['idea_id', 'needs', 'glue']
DISPUTE_COLS = ['idea_id', 'a_needs', 'a_glue', 'b_needs', 'b_glue']


def proposal_path(name):
    if not re.fullmatch(r'[A-Za-z0-9_-]+', name):
        die('a proposal name uses letters, digits, - and _ only')
    return f'data/proposals/needs-{name}.csv'


def load_proposal(ctx, name, must_exist=True):
    r = rows(ctx.root, proposal_path(name))
    if not r and must_exist:
        die(f'no proposal called {name} (data/proposals/needs-{name}.csv)')
    return {x['idea_id']: x for x in r}


def check_rows(ctx, batch):
    """The same checks a real change gets, without making the change."""
    for i, (ps, glue) in batch.items():
        if i not in ctx.ideas:
            die(f'{i} is not an idea')
        for p in ps:
            if p not in ctx.ideas:
                die(f'{i}: parent {p} is not an idea')
            if canon(ctx.ideas, p) == i:
                die(f'{i}: an idea cannot need itself')
        if len(set(ps)) >= 2 and not glue.strip():
            die(f'{i}: two or more parents need a glue')
    trial = {k: dict(v) for k, v in ctx.ideas.items()}
    for i, (ps, glue) in batch.items():
        trial[i]['needs'] = '|'.join(ps)
    _, cyc = levels(trial)
    if cyc:
        die(f'these rows make a cycle through {cyc[:6]}; nothing was written')


def cmd_needs(ctx, a):
    if a.compare or a.merge:
        A, B = load_proposal(ctx, (a.compare or a.merge)[0]), load_proposal(ctx, (a.compare or a.merge)[1])
        gone = sorted(i for i in set(A) | set(B) if i in ctx.ideas and ctx.ideas[i]['merged_into'])
        for i in gone:
            A.pop(i, None)
            B.pop(i, None)
        if gone:
            print(f"ignored the rows of {len(gone)} idea(s) merged away since the passes ran: {', '.join(gone[:6])}" + (' ...' if len(gone) > 6 else ''))
        both = sorted(set(A) & set(B))
        same = [i for i in both if set(split(A[i]['needs'])) == set(split(B[i]['needs']))]
        diff = [i for i in both if i not in same]
        print(f'in both {len(both)}; same parents {len(same)} ({round(100 * len(same) / len(both)) if both else 0}%); '
              f'different {len(diff)}; only in the first {len(set(A) - set(B))}; only in the second {len(set(B) - set(A))}')
        for i in diff[:25]:
            print(f"  {i} {ctx.ideas[i]['name'][:40]}: first [{A[i]['needs'].replace('|', ' ')}] second [{B[i]['needs'].replace('|', ' ')}]")
        if len(diff) > 25:
            print(f'  ... and {len(diff) - 25} more in data/proposals/needs-disputed.csv' if a.merge else f'  ... and {len(diff) - 25} more')
        if a.merge:
            apply_needs(ctx, {i: (split(A[i]['needs']), A[i]['glue']) for i in same}, note='agreed by two blind passes')
            save(ctx.root, 'data/proposals/needs-disputed.csv', DISPUTE_COLS,
                 [{'idea_id': i, 'a_needs': A[i]['needs'], 'a_glue': A[i]['glue'], 'b_needs': B[i]['needs'], 'b_glue': B[i]['glue']} for i in diff])
            print(f'applied {len(same)} agreed idea(s); {len(diff)} disputed idea(s) wait for a decision (next skeleton lists them)')
        return 0
    updates = {}
    if a.batch:
        for r in dims.read_csv(a.batch):
            updates[r['idea_id']] = (split(r['needs']), r.get('glue', ''))
    else:
        if not a.idea:
            die('give an idea, its parents and --glue, or --none, or --batch FILE.csv')
        if not a.parents and not a.none:
            die('give the parents, or --none for a foundation idea')
        updates[a.idea] = ([] if a.none else a.parents, a.glue or '')
    if a.propose:
        check_rows(ctx, updates)
        cur = {x['idea_id']: x for x in rows(ctx.root, proposal_path(a.propose))}
        for i, (ps, glue) in updates.items():
            cur[i] = {'idea_id': i, 'needs': '|'.join(ps), 'glue': glue.strip()}
        save(ctx.root, proposal_path(a.propose), PROPOSAL_COLS, [cur[k] for k in sorted(cur)])
        print(f'{len(updates)} idea(s) added to proposal {a.propose}; nothing in ideas.csv changed')
        return 0
    apply_needs(ctx, updates)
    print(f'{len(updates)} idea(s) updated')
    return 0


def cmd_place(ctx, a):
    if a.none:
        return set_aside(ctx, 'D01', a.none, a.by, a.note)
    if a.drop:
        return drop_placement(ctx, a)
    new = dims.read_csv(a.batch) if a.batch else [{'problem_id': a.problem, 'idea_id': a.idea, 'delta': a.delta,
                                                    'also_needs': a.also or '', 'confidence': a.confidence, 'by': a.by}]
    if not a.batch and not (a.idea and a.problem and a.delta):
        die('give IDEA PROBLEM DELTA, or --batch FILE.csv')
    have = {(p['problem_id'], p['idea_id']) for p in ctx.place}
    add = []
    for r in new:
        iid = canon(ctx.ideas, r['idea_id'])
        k = (r['problem_id'], iid)
        if k in have:
            continue
        have.add(k)
        add.append({**{c: r.get(c, '') for c in PLACE_COLS}, 'idea_id': iid})
    ctx.place.extend(add)
    errs, _ = integrity(ctx)
    bad = [e for e in errs if 'placements.csv' in e]
    if bad:
        for e in bad[:8]:
            print('ERROR:', e)
        die('nothing was written')
    save(ctx.root, 'data/placements.csv', PLACE_COLS, ctx.place)
    print(f'{len(add)} placement(s) added, {len(new) - len(add)} already there')
    return 0


def drop_placement(ctx, a):
    """A checker found a placement wrong. Take it back, say why in the ledger, and let the cards that used it go stale."""
    if not a.note:
        die('say why with --note, so the next session knows what was wrong')
    want = canon(ctx.ideas, a.idea) if a.idea else None
    if a.idea and a.idea not in ctx.ideas:
        die(f'{a.idea} is not an idea')
    gone = [x for x in ctx.place if x['problem_id'] == a.drop and (want is None or canon(ctx.ideas, x['idea_id']) == want)]
    if not gone:
        die(f'problem {a.drop} has no placement' + (f' under {a.idea}' if a.idea else ''))
    ctx.place[:] = [x for x in ctx.place if x not in gone]
    save(ctx.root, 'data/placements.csv', PLACE_COLS, ctx.place)
    for x in gone:
        append_ledger(ctx, canon(ctx.ideas, x['idea_id']), 'resolve', 'skip', f"dropped the placement of #{a.drop}: {a.note}", a.session or '')
    print(f"dropped {len(gone)} placement(s) of #{a.drop}; cards that used them are now stale (see: next redo)")
    return 0


def confirm_placements(ctx, iid, path):
    """A checker passed the card, which includes the problems it features: those placements are no longer unchecked."""
    _, secs, _ = read_card(path)
    rows_ = table_rows(secs.get('Problems', ''))
    if rows_ and rows_[0][0].lower() in ('lc', 'id', '#', 'problem'):
        rows_ = rows_[1:]
    featured = {re.sub(r'^(LC|#)\s*', '', c[0], flags=re.I) for c in rows_}
    n = 0
    for x in ctx.place:
        if canon(ctx.ideas, x['idea_id']) == iid and x['problem_id'] in featured and x['confidence'] in ('low', 'review'):
            x['confidence'], x['by'] = 'high', 'verify'
            n += 1
    if n:
        save(ctx.root, 'data/placements.csv', PLACE_COLS, ctx.place)
    return n


def cmd_verify(ctx, a):
    """Record a fresh-session check. ok flips the card to verified (after the gate passes); fail keeps it a draft and queues it."""
    iid = a.idea
    if iid not in ctx.ideas:
        die(f'{iid} is not an idea')
    path = ctx.card_path(iid)
    if not path.exists():
        die(f'{iid} has no card to verify')
    if a.result not in ('ok', 'fail'):
        die('result is ok or fail')
    if a.result == 'fail' and not a.note:
        die('say what is wrong with --note, so the next session can fix it')
    if a.result == 'ok':
        errs, warns = gate_card(ctx, path)
        errs = [e for e in errs if 'status is verified' not in e and 'verified against an older pack' not in e]
        if errs:
            report(errs, warns)
            die('the card does not pass the gate, so it cannot be marked verified')
        text = path.read_text(encoding='utf8')
        new = re.sub(r'^status:.*$', 'status: verified', text, count=1, flags=re.M)
        tmp = path.with_name(path.name + '.tmp')
        tmp.write_text(new, encoding='utf8')
        os.replace(tmp, path)
        confirmed = confirm_placements(ctx, iid, path)
    append_ledger(ctx, iid, 'verify', a.result, a.note or '', a.session or '', tokens(path.read_text(encoding='utf8')))
    print(f'{iid} verify {a.result}' + (': card is now verified' + (f'; {confirmed} unchecked placement(s) on it are now confirmed' if confirmed else '') if a.result == 'ok' else ': card stays a draft and waits in "next fix"'))
    return 0


def cmd_merge(ctx, a):
    dupe, into = a.dupe, a.into
    for i in (dupe, into):
        if i not in ctx.ideas:
            die(f'{i} is not an idea')
    target = canon(ctx.ideas, into)
    if target == dupe:
        die('that would merge an idea into itself')
    if ctx.ideas[dupe]['merged_into']:
        die(f"{dupe} was already merged into {ctx.ideas[dupe]['merged_into']}")
    if ctx.card_path(dupe).exists():
        die(f'{dupe} already has a card. Fold what it says into the card for {target} by hand, move it out of data/ideas/, then merge')
    ctx.ideas[dupe]['merged_into'] = target
    ctx.ideas[dupe]['note'] = (ctx.ideas[dupe]['note'] + ' ' + (a.note or '')).strip()
    for r in ctx.ideas.values():
        if dupe in split(r['needs']):
            ps = []
            for p in split(r['needs']):
                p = target if p == dupe else p
                if p != r['idea_id'] and p not in ps:
                    ps.append(p)
            r['needs'] = '|'.join(ps)
    ctx.ideas[dupe]['needs'] = ''
    ctx.ideas[dupe]['glue'] = ''
    _, cyc = levels(ctx.ideas)
    if cyc:
        die(f'that merge would make a cycle through {cyc[:6]}; nothing was written')
    save(ctx.root, 'data/ideas.csv', IDEA_COLS, list(ctx.ideas.values()))
    ctx.ledger.append({'date': datetime.date.today().isoformat(), 'idea_id': dupe, 'stage': 'resolve', 'result': 'ok',
                       'pack_hash': '', 'tokens_est': 0, 'session': a.session or '', 'note': f'merged into {target}. {a.note or ""}'.strip()})
    save(ctx.root, 'data/pipeline.csv', LEDGER_COLS, ctx.ledger)
    print(f'{dupe} is now merged into {target}; its links and the ideas that needed it follow')
    return 0


STOP = set('a an the of in to for with and or by on at from using via as is are be its it into over under up down per than then that this these those'.split())
SYN = {'mono': 'monotonic', 'freq': 'frequency', 'dp': 'dynamic programming', 'bfs': 'breadth first search', 'dfs': 'depth first search',
       'bst': 'binary search tree', 'lca': 'lowest common ancestor', 'kmp': 'knuth morris pratt', 'mst': 'minimum spanning tree',
       'ds': 'data structure', 'sqrt': 'square root', 'bit': 'bit binary indexed tree fenwick', 'pq': 'priority queue', 'heap': 'heap priority queue',
       'union': 'union find disjoint set', 'dsu': 'union find disjoint set', 'trie': 'trie prefix tree', 'rolling': 'rolling hash'}


def stem(w):
    if len(w) > 5 and w.endswith('ing'):
        return w[:-3]
    if len(w) > 4 and w.endswith('es'):
        return w[:-2]
    if len(w) > 3 and w.endswith('s') and not w.endswith('ss'):
        return w[:-1]
    return w


def words(text):
    out = []
    for w in re.findall(r'[a-z0-9]+', text.lower().replace('+', ' plus ')):
        for x in SYN.get(w, w).split():
            if x not in STOP:
                out.append(stem(x))
    return set(out)


def idea_words(ctx):
    if 'iw' not in ctx.__dict__:
        ctx.iw = {i: (words(r['name']), words(r['subcategory'] + ' ' + r['category'])) for i, r in ctx.ideas.items() if not r['merged_into']}
    return ctx.iw


def score(item_w, ctx, extra=None):
    """Rank ideas for a set of item words. extra: {idea_id: bonus} from links the item already has through other inputs."""
    out = []
    for i, (nw, sw) in idea_words(ctx).items():
        inter = len(item_w & nw)
        sc = inter / ((len(item_w) * len(nw)) ** 0.5) if inter and item_w and nw else 0.0
        if inter and (item_w <= nw or nw <= item_w):
            sc += 0.1
        if item_w & sw:
            sc += 0.15 * len(item_w & sw) / len(item_w)
        sc += (extra or {}).get(i, 0.0)
        if sc > 0:
            out.append((sc, i))
    out.sort(key=lambda x: (-x[0], x[1]))
    return out


def cmd_find(ctx, a):
    q = words(' '.join(a.words))
    hits = score(q, ctx)[:a.top]
    for sc, i in hits:
        r = ctx.ideas[i]
        print(f"{i}  {r['name']}  ({r['category_no']} {r['subcategory']})")
    if not hits:
        print('nothing close; try another word')
    return 0


def open_items(ctx, dim):
    """Items of a dimension that no idea is linked to yet and nobody has set aside."""
    linked = {(l['dim'], l['item_id']) for l in ctx.links}
    none = {(n['dim'], n['item_id']) for n in ctx.nones}
    if dim == 'D02':
        items = sorted(ctx.ids.get('D02', []))
    elif dim == 'D09':
        items = list(ctx.chapters) + list(ctx.variants)
    elif dim == 'D01':
        placed = {p['problem_id'] for p in ctx.place}
        items = [i for i, r in ctx.lc.items() if r['kind'] == 'algo' and i not in placed]
    else:
        die('candidates works for D01 (problems), D02 (tags) and D09 (chapters and variants)')
    return [i for i in items if (dim, i) not in linked and (dim, i) not in none]


def cmd_candidates(ctx, a):
    dim = a.dim
    todo = open_items(ctx, dim)
    batch = todo[:a.size]
    print(f'{dim}: {len(todo)} open, showing {len(batch)}. For each: link or place the ideas it really belongs to, or set it aside with --none.')
    tag_links = collections.defaultdict(set)
    for l in ctx.links:
        if l['dim'] == 'D02':
            tag_links[l['item_id']].add(canon(ctx.ideas, l['idea_id']))
    ch_links = collections.defaultdict(set)
    for l in ctx.links:
        if l['dim'] == 'D09':
            ch_links[l['item_id']].add(canon(ctx.ideas, l['idea_id']))
    for it in batch:
        if dim == 'D02':
            n = len(ctx.tagidx.get(it[4:], []))
            top = score(words(it[4:]), ctx)[:a.top]
            print(f'{it} ({n} problems)  ->  ' + ' | '.join(f"{i} {ctx.ideas[i]['name'][:44]}" for _, i in top))
        elif dim == 'D09':
            if it in ctx.chapters:
                c = ctx.chapters[it]
                label, text = f"Ch.{it} {c['title']}", c['title']
            else:
                v = ctx.variants[it]
                label, text = f"variant {it} {v['name']} (Ch.{v['chapter']})", v['name'] + ' ' + ctx.chapters.get(v['chapter'], {}).get('title', '')
            top = score(words(text), ctx)[:a.top]
            print(f'{label}  ->  ' + ' | '.join(f"{i} {ctx.ideas[i]['name'][:44]}" for _, i in top))
        else:
            r = ctx.lc[it]
            bonus = collections.defaultdict(float)
            for t in r['tags'].split('; '):
                for i in tag_links.get('tag:' + t, ()):
                    bonus[i] += 0.5
            for line, lc in ctx.xw.items():
                if lc == it and line in ctx.aprob:
                    ch = ctx.aprob[line]['chapter']
                    for i in ch_links.get(ch, ()):
                        bonus[i] += 0.5
                    for v in ctx.variants.values():
                        if v['chapter'] == ch and set(v['patterns'].split()) & set(ctx.aprob[line]['patterns'].split()):
                            for i in ch_links.get(v['line'], ()):
                                bonus[i] += 0.8
            top = score(words(r['title']), ctx, bonus)[:a.top]
            print(f"#{it} {r['title']} ({r['difficulty'][0]}{'*' if r['premium'] == 'yes' else ''}) [{r['tags'] or 'untagged'}]  ->  "
                  + ' | '.join(f"{i} {ctx.ideas[i]['name'][:40]}" for _, i in top))
    return 0


def set_aside(ctx, dim, items, by, note):
    have = {(n['dim'], n['item_id']) for n in ctx.nones}
    add = []
    for it in items:
        if dim in ctx.ids and it not in ctx.ids[dim] and not (dim == 'D01' and it in ctx.lc):
            die(f'{dim} has no item {it}')
        if (dim, it) not in have:
            have.add((dim, it))
            add.append({'dim': dim, 'item_id': it, 'by': by, 'date': datetime.date.today().isoformat(), 'note': note or ''})
    ctx.nones.extend(add)
    save(ctx.root, 'data/link-none.csv', NONE_COLS, ctx.nones)
    print(f'{len(add)} item(s) set aside as having no idea: they will not come up again')


def cmd_link(ctx, a):
    if a.none:
        return set_aside(ctx, a.none[0], a.none[1:], a.by, a.note)
    new = []
    if a.batch:
        new = dims.read_csv(a.batch)
    else:
        if not (a.idea and a.dim and a.item):
            die('give IDEA DIM ITEM, or --batch FILE.csv')
        new = [{'idea_id': a.idea, 'dim': a.dim, 'item_id': a.item, 'role': a.role, 'match': a.match,
                'confidence': a.confidence, 'by': a.by}]
    have = {(l['idea_id'], l['dim'], l['item_id']) for l in ctx.links}
    add = []
    for r in new:
        k = (r['idea_id'], r['dim'], r['item_id'])
        if k in have:
            continue
        have.add(k)
        add.append({c: r.get(c, '') for c in LINK_COLS})
    ctx.links.extend(add)
    errs, _ = integrity(ctx)
    bad = [e for e in errs if 'idea-links.csv' in e]
    if bad:
        for e in bad[:8]:
            print('ERROR:', e)
        die('nothing was written')
    save_links(ctx)
    print(f'{len(add)} link(s) added, {len(new) - len(add)} already there')
    return 0


def cmd_status(ctx, a):
    ideas = ctx.ideas
    live = [i for i, r in ideas.items() if not r['merged_into']]
    lvmap, cyc = ctx.lv
    sk = ctx.done('skeleton')
    cards = sorted((ctx.root / 'data' / 'ideas').glob('I-*.md')) if (ctx.root / 'data' / 'ideas').exists() else []
    print(f"ideas {len(ideas)} ({len(ideas) - len(live)} merged away); kinds {dict(collections.Counter(ideas[i]['kind'] for i in live))}")
    print(f"skeleton done {len(sk)}; parents set on {sum(1 for i in live if ideas[i]['needs'])}; levels {dict(sorted(collections.Counter(lvmap[i] for i in sk).items()))}"
          + (f'; CYCLE {cyc}' if cyc else ''))
    st = collections.Counter((read_card(c)[0] or {}).get('status', '?') for c in cards)
    print(f"cards {len(cards)} {dict(st)}; verify logged {len(ctx.done('verify'))}")
    per = collections.Counter()
    for l in ctx.links:
        per[l['dim']] += 1
    cover = {d: len({l['idea_id'] for l in ctx.links if l['dim'] == d}) for d in per}
    print('ideas with at least one link, by dimension: ' + ', '.join(f'{d} {n}' for d, n in sorted(cover.items())))
    today = datetime.date.today().isoformat()
    t = [r for r in ctx.ledger if r['date'] == today]
    print(f"ledger {len(ctx.ledger)} rows; today {len(t)} rows; pack and card sizes logged today add up to about {sum(int(r['tokens_est'] or 0) for r in t)} tokens (an estimate, not billing)")
    return 0


def cmd_seed(ctx, a):
    root = ctx.root
    a1000 = rows(root, 'data/a1000-items.csv')
    if not a1000:
        die('data/a1000-items.csv is missing; extract it first (tools/extract_a1000.py)')
    xw = {r['from_id'] for r in rows(root, 'data/crosswalk-a1000-lc.csv')}
    have = set(ctx.ideas)
    for r in a1000:
        iid = 'I-A' + r['item_id'][-4:]
        if iid not in have:
            ctx.ideas[iid] = {'idea_id': iid, 'name': r['name'], 'kind': 'problem' if r['item_id'] in xw else 'unknown',
                              'category_no': r['category_no'], 'category': r['category'], 'subcategory': r['subcategory'],
                              'origin': 'D03:' + r['item_id'], 'needs': '', 'glue': '', 'merged_into': '', 'note': ''}
    seen = {(l['idea_id'], l['dim'], l['item_id']) for l in ctx.links}
    n = collections.Counter()

    def add(i, d, it, role, match, conf):
        if (i, d, it) not in seen:
            seen.add((i, d, it))
            ctx.links.append({'idea_id': i, 'dim': d, 'item_id': it, 'role': role, 'match': match, 'confidence': conf, 'by': 'seed'})
            n[d] += 1

    tagn = {norm(t[4:]): t for t in ctx.ids.get('D02', [])}
    chn = collections.defaultdict(list)
    for c in ctx.chapters.values():
        chn[norm(c['title'].split(' — ')[0])].append(c['label'])
    varn = collections.defaultdict(list)
    for v in ctx.variants.values():
        varn[norm(v['name'])].append(v['line'])
    lcx = {r['from_id']: r['to_id'] for r in rows(root, 'data/crosswalk-a1000-lc.csv')}
    for i, r in list(ctx.ideas.items()):
        if not r['origin'].startswith('D03:'):
            continue
        item = r['origin'][4:]
        add(i, 'D03', item, 'is', 'seed', 'high')
        if item in lcx:
            add(i, 'D01', lcx[item], 'is', 'exact-title', 'high')
        k = norm(r['name'])
        if k in tagn:
            add(i, 'D02', tagn[k], 'names', 'exact-name', 'high')
        for lab in chn.get(k, []):
            add(i, 'D09', lab, 'names', 'exact-name', 'high')
        for line in varn.get(k, []):
            add(i, 'D09', line, 'names', 'exact-name', 'high')
    ctx.links.sort(key=lambda l: (l['idea_id'], l['dim'], l['item_id']))
    save(root, 'data/ideas.csv', IDEA_COLS, list(ctx.ideas.values()))
    save_links(ctx)
    print(f'ideas {len(ctx.ideas)} ({len(ctx.ideas) - len(have)} new); links added: ' + (', '.join(f'{d} {c}' for d, c in sorted(n.items())) or 'none'))
    return 0


def make_parser():
    ap = argparse.ArgumentParser(prog='atlas.py', description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter, allow_abbrev=False)
    ap.add_argument('--root', default=str(HERE.parent))
    sp = ap.add_subparsers(dest='cmd', required=True)
    p = sp.add_parser('index')
    p.add_argument('--cat')
    p = sp.add_parser('next')
    p.add_argument('--proposal', metavar='NAME')
    p.add_argument('stage')
    p.add_argument('-n', type=int, default=1)
    p.add_argument('--any', action='store_true')
    p = sp.add_parser('pack')
    p.add_argument('idea')
    p.add_argument('--hash', action='store_true')
    p = sp.add_parser('needs')
    p.add_argument('idea', nargs='?')
    p.add_argument('parents', nargs='*')
    p.add_argument('--glue')
    p.add_argument('--none', action='store_true')
    p.add_argument('--batch')
    p.add_argument('--propose', metavar='NAME')
    p.add_argument('--compare', nargs=2, metavar=('FIRST', 'SECOND'))
    p.add_argument('--merge', nargs=2, metavar=('FIRST', 'SECOND'))
    p = sp.add_parser('find')
    p.add_argument('words', nargs='+')
    p.add_argument('--top', type=int, default=8)
    p = sp.add_parser('candidates')
    p.add_argument('dim')
    p.add_argument('--size', type=int, default=15)
    p.add_argument('--top', type=int, default=8)
    p = sp.add_parser('link')
    p.add_argument('--none', nargs='+', metavar=('DIM', 'ITEM'))
    p.add_argument('--note')
    p.add_argument('idea', nargs='?')
    p.add_argument('dim', nargs='?')
    p.add_argument('item', nargs='?')
    p.add_argument('--role', default='names')
    p.add_argument('--match', default='judged')
    p.add_argument('--confidence', default='medium')
    p.add_argument('--by', default='session')
    p.add_argument('--batch')
    p = sp.add_parser('gate')
    p.add_argument('cards', nargs='*')
    p.add_argument('--all', action='store_true')
    p.add_argument('--example', action='store_true')
    p.add_argument('--public', action='store_true')
    p = sp.add_parser('log')
    p.add_argument('idea')
    p.add_argument('stage')
    p.add_argument('result')
    p.add_argument('--note')
    p.add_argument('--session')
    p = sp.add_parser('place')
    p.add_argument('--none', nargs='+', metavar='PROBLEM')
    p.add_argument('--drop', metavar='PROBLEM')
    p.add_argument('--session')
    p.add_argument('--note')
    p.add_argument('idea', nargs='?')
    p.add_argument('problem', nargs='?')
    p.add_argument('delta', nargs='?')
    p.add_argument('--also')
    p.add_argument('--confidence', default='medium')
    p.add_argument('--by', default='session')
    p.add_argument('--batch')
    p = sp.add_parser('verify')
    p.add_argument('idea')
    p.add_argument('result')
    p.add_argument('--note')
    p.add_argument('--session')
    p = sp.add_parser('merge')
    p.add_argument('dupe')
    p.add_argument('into')
    p.add_argument('--note')
    p.add_argument('--session')
    sp.add_parser('status')
    sp.add_parser('seed')
    return ap


def main(argv=None):
    a = make_parser().parse_args(argv)
    ctx = Ctx(a.root)
    return {'next': cmd_next, 'pack': cmd_pack, 'needs': cmd_needs, 'link': cmd_link, 'gate': cmd_gate,
            'log': cmd_log, 'status': cmd_status, 'seed': cmd_seed, 'merge': cmd_merge, 'place': cmd_place, 'verify': cmd_verify, 'index': cmd_index, 'find': cmd_find, 'candidates': cmd_candidates}[a.cmd](ctx, a)


if __name__ == '__main__':
    try:
        sys.exit(main())
    except SystemExit as e:
        sys.exit(e.code)
