#!/usr/bin/env python3
"""roadplan.py: derive the Road's stops from the tree (called by `road.py plan`).

The tree says what must exist before what. The book's order says what a learner wants first. A block is taught when the first
problem that needs it comes up in the book's order (the walk's own queue order), so the Road order is the tree's order, with no block
before the blocks it is built from. Blocks first needed by the same problem form one unit; consecutive units of one family (the old
Algorithms 1000 category and subcategory) form a stop, at most six blocks, a unit is never split. A problem is unlocked at the stop of
the latest block it needs. Stops that already have a chapter keep their place and their row; everything after them is derived again.

Nothing here judges: the order, the groups, the builds_on lists and the problem lists are computed. A person or Duet writes the chapters.
"""
import collections
import csv
import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parent
ROOT = HERE.parent
sys.path.insert(0, str(HERE))
import atlas  # noqa: E402
import walk  # noqa: E402

MAX_BLOCKS = 6        # blocks in one stop
MAX_PROBLEMS = 25     # problems named in one stop (the registry keeps every placement)
ACT_SIZE = 12         # stops in an act, about
ROW_COLS = ['step', 'slug', 'title', 'act', 'book', 'builds_on', 'ideas', 'problems', 'wall', 'turn']
ACT_COLS = ['act', 'title', 'question', 'overture']
CONF_RANK = {'high': 0, 'medium': 1, 'low': 2}
DELTA_RANK = {'anchor': 0, 'structure': 1, 'constraint': 2, 'combo': 3}


def slugify(text):
    return re.sub(r'[^a-z0-9]+', '-', text.lower()).strip('-')[:36].strip('-') or 'stop'


def read(rel):
    p = ROOT / rel
    if not p.exists():
        return []
    with open(p, encoding='utf8', newline='') as f:
        return list(csv.DictReader(f))


def derive(written_slugs):
    """(rows, acts) for the whole Road: the stops with a chapter first, in their order, then the derived ones."""
    w = walk.Walk()
    ideas = {i: r for i, r in w.ideas.items() if not r['merged_into']}
    live = w.live
    old = read('data/road.csv')
    keep = [r for r in old if r['slug'] in written_slugs]
    if [r['slug'] for r in keep] != [r['slug'] for r in old[:len(keep)]]:
        raise SystemExit('STOP: the written chapters are not the first stops of data/road.csv, so the plan cannot keep their places. Ask the lead.')

    def parents(i):
        return [live(p) for p in atlas.split(ideas[i]['needs']) if live(p) in ideas]

    memo = {}

    def closure(i):
        if i not in memo:
            s = {i}
            for p in parents(i):
                s |= closure(p)
            memo[i] = s
        return memo[i]

    covered = set()
    for r in keep:
        for i in r['ideas'].split():
            if live(i) in ideas:
                covered |= closure(live(i))
    rk = w.ranks()
    first = {str(n): k for k, n in enumerate(walk.FIRST)}

    def pkey(pid):
        r = w.lc[pid]
        where = rk[pid] + (walk.DIFF_WAIT.get(r['difficulty'], 15) if rk[pid] < walk.NO_RANK else 0)
        return (0 if pid in first else 1, first.get(pid, 0), where, walk.DIFF_RANK.get(r['difficulty'], 4), int(pid))

    key, reach, need = {}, collections.Counter(), {}
    for pid, p in w.walked.items():
        blocks = {live(p['idea_id'])} | {live(x) for x in atlas.split(p['also_needs'])}
        cl = set()
        for b in blocks:
            if b in ideas:
                cl |= closure(b)
        need[pid] = cl
        k = pkey(pid)
        for b in cl:
            reach[b] += 1
            if b not in key or k < key[b]:
                key[b] = k
    order = sorted((b for b in key if ideas[b]['kind'] != 'foundation' and b not in covered), key=lambda b: (key[b], w.level(b), ideas[b]['name']))
    pos = {b: n for n, b in enumerate(order)}
    kids = collections.defaultdict(list)
    for b in order:
        for p in parents(b):
            kids[p].append(b)

    def family(b, seen=()):
        r = ideas[b]
        if r['category_no'] not in ('', '0'):
            return (r['category'], r['subcategory'])
        for k in sorted((k for k in kids[b] if k not in seen), key=lambda k: pos[k]):
            f = family(k, seen + (b,))
            if f:
                return f
        return None

    fam = {b: family(b) or ('Foundations', 'Foundations') for b in order}
    # units: consecutive blocks first needed by the same problem; stops: consecutive units of one family
    units, cur = [], []
    for b in order:
        if cur and key[cur[-1]] != key[b]:
            units.append(cur)
            cur = []
        cur.append(b)
    if cur:
        units.append(cur)
    stops = []
    for u in units:
        f = collections.Counter(fam[b] for b in u).most_common(1)[0][0]
        if stops and stops[-1]['fam'] == f and len(stops[-1]['blocks']) + len(u) <= MAX_BLOCKS:
            stops[-1]['blocks'] += u
        else:
            stops.append({'fam': f, 'blocks': list(u)})
    where = {b: n for n, s in enumerate(stops) for b in s['blocks']}
    listed = {x for r in keep for x in r['problems'].split()}
    pro = collections.defaultdict(list)
    for pid, cl in need.items():
        mine = [where[b] for b in cl if b in where]
        if mine and pid not in listed:
            pro[max(mine)].append(pid)
    base = len(keep)
    used = {r['slug'] for r in keep}
    rows = [dict(r) for r in keep]
    for n, s in enumerate(stops):
        head = max(s['blocks'], key=lambda b: (reach[b], -pos[b]))
        title = ideas[head]['name'][:1].upper() + ideas[head]['name'][1:]
        slug, k = slugify(title), 2
        while slug in used:
            slug, k = f'{slugify(title)[:32]}-{k}', k + 1
        used.add(slug)
        s['slug'], s['title'], s['head'] = slug, title, head
    for n, s in enumerate(stops):
        par = []
        for b in s['blocks']:
            for p in parents(b):
                if ideas[p]['kind'] == 'foundation':
                    continue
                if p in where and where[p] != n:
                    par.append(stops[where[p]]['slug'])
                elif p in covered:
                    for r in keep:
                        if any(p in closure(live(i)) for i in r['ideas'].split() if live(i) in ideas):
                            par.append(r['slug'])
                            break
        par = [x for x in dict.fromkeys(par)]
        pids = sorted(pro[n], key=lambda p: (DELTA_RANK.get(w.walked[p]['delta'], 4) if w.walked[p]['idea_id'] in s['blocks'] else 9,
                                              CONF_RANK.get(w.walked[p]['confidence'], 3), int(p)))[:MAX_PROBLEMS]
        s['row'] = {'step': str(base + n + 1), 'slug': s['slug'], 'title': s['title'], 'act': '', 'book': '', 'builds_on': ' '.join(par),
                    'ideas': ' '.join(s['blocks']), 'problems': ' '.join(pids), 'wall': '', 'turn': ideas[s['head']]['note']}
    # acts: chunks of about ACT_SIZE stops; a boundary moves to the nearest change of category within three stops.
    # An act that has a written stop is kept as it is (its title, question and overture may have been written), and the stops after the
    # last written one first fill that act up to ACT_SIZE; the acts after it are numbered on from the highest act in use.
    old_acts = read('data/road-acts.csv')
    used = {r['act'] for r in keep}
    acts = [a for a in old_acts if a['act'] == '1' or a['act'] in used]
    top = max([int(a['act']) for a in acts] + [1])
    open_act = keep[-1]['act'] if keep and keep[-1]['act'] not in ('', '1') else None
    head = max(0, ACT_SIZE - sum(1 for r in keep if r['act'] == open_act)) if open_act else 0
    for s in stops[:head]:
        s['row']['act'] = open_act
    rest = stops[head:]
    bounds, n_all = [], len(rest)
    k = ACT_SIZE
    while k < n_all - ACT_SIZE // 2:
        best = min(range(max(1, k - 3), min(n_all - 1, k + 3) + 1), key=lambda j: (rest[j]['fam'][0] == rest[j - 1]['fam'][0], abs(j - k)))
        bounds.append(best)
        k = best + ACT_SIZE
    cuts = [0] + bounds + [n_all]
    seen_cat = collections.Counter(a['title'].split(' (')[0] for a in acts)
    for a0, a1 in zip(cuts, cuts[1:]):
        chunk = rest[a0:a1]
        if not chunk:
            continue
        cat = collections.Counter(s['fam'][0] for s in chunk).most_common(1)[0][0]
        seen_cat[cat] += 1
        top += 1
        no = str(top)
        acts.append({'act': no, 'title': cat + (f' ({seen_cat[cat]})' if seen_cat[cat] > 1 else ''),
                     'question': f'What does {cat.lower()} add to what we already know?', 'overture': ''})
        for s in chunk:
            s['row']['act'] = no
    rows += [s['row'] for s in stops]
    return rows, acts, {'blocks': len(order), 'units': len(units), 'stops': len(stops), 'kept': len(keep), 'problems': sum(len(s['row']['problems'].split()) for s in stops)}


def write_csv(rel, cols, rows):
    p = ROOT / rel
    with open(p, 'w', encoding='utf8', newline='') as f:
        wr = csv.DictWriter(f, fieldnames=cols, lineterminator='\n')
        wr.writeheader()
        wr.writerows(rows)


def cmd_plan(a):
    written = {f.stem for f in (ROOT / 'road').glob('*.md')} if (ROOT / 'road').exists() else set()
    rows, acts, st = derive(written)
    print(f"plan: {st['blocks']} blocks in {st['units']} units make {st['stops']} new stops after the {st['kept']} written; {st['problems']} problems named; {len(acts)} acts")
    if a.dry:
        for r in rows[st['kept']:st['kept'] + a.show]:
            print(f"  {r['step']:>3} act {r['act']:<2} {r['slug']:<34} builds on: {r['builds_on'] or '-'} | {len(r['ideas'].split())} blocks, {len(r['problems'].split())} problems")
        return 0
    old_rows, old_acts = read('data/road.csv'), read('data/road-acts.csv')
    write_csv('data/road.csv', ROW_COLS, rows)
    write_csv('data/road-acts.csv', ACT_COLS, acts)
    import road                                            # the order file must pass its own gate; if it does not, the old files come back
    errs, by = road.check_order(road.load_road())
    if errs:
        write_csv('data/road.csv', ROW_COLS, old_rows)
        write_csv('data/road-acts.csv', ACT_COLS, old_acts)
        print('STOP the derived Road fails its own order check, so nothing was written: ' + errs[0])
        return 1
    print('wrote data/road.csv and data/road-acts.csv')
    return 0
