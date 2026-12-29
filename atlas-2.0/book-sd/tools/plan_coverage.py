# V1 · 2026-12-29 13:35 CST
"""How much of the System Design Atlas does the written book cover?

Run from anywhere:
    python3 -I atlas-2.0/book-sd/tools/plan_coverage.py [--json OUT.json]

It reads the registry in aws-atlas-2.0/data and the chapter files of this book, and
prints counts only. Nothing in the registry or the book is changed.

Terms.
  law         an axiom of kind quantity (Q) or distributed (D). Each has a card.
  fact        an axiom of kind M: one of the dated facts for the shelf.
  piece       a block of the registry. A piece is taught when it is added by a rung that
              has a card in the book.
  start item  a design, a design problem, a drill or an outage that the registry has
              placed on pieces.
  open        a start item whose every needed piece (its placed pieces and all of their
              ancestors) is taught.
"""
import argparse
import collections
import csv
import itertools
import json
import pathlib
import re

HERE = pathlib.Path(__file__).resolve()
TOP = HERE.parents[3]
DATA = TOP / 'aws-atlas-2.0' / 'data'
CHAPTERS = HERE.parents[1] / 'chapters'

# The three cards that would close the gap, as a plan. Each lists registry piece ids.
GROUPS = [
    ('Indexes', ['B-ranked-index', 'B-prefix-index', 'B-interval-index', 'B-location-index', 'B-inverted-index']),
    ('Time and versions', ['B-time-window', 'B-running-aggregate', 'B-versioned-store']),
    ('Order and chance', ['B-dependency-order', 'B-random-choice']),
]
# The first list of designs on the plan page of the book.
PART4 = ['DS-001', 'DS-002', 'DS-004', 'DS-005', 'DS-053', 'DS-054', 'DS-078', 'DS-087']
# Pages measured on the seventh sample (353 pages): 16 laws on 148 pages, 12 rungs on 189.
LAW_PAGES = 148 / 16
RUNG_PAGES = 189 / 12
SAMPLE_PAGES = 353


def rows(name):
    with open(DATA / name, encoding='utf-8') as f:
        return list(csv.DictReader(line for line in f if not line.startswith('#')))


def split(cell):
    return [x for x in (cell or '').split('|') if x]


def written_ids():
    """Registry ids of the laws and rungs that have a card in the chapter files."""
    pat = re.compile(r'^@@(axiom|block)\s+(\d+)\s+(\S+)\s+"[^"]*"\s+(\S+)')
    out = {'axiom': set(), 'block': set()}
    for path in sorted(CHAPTERS.glob('*.md')):
        for line in path.read_text(encoding='utf-8').splitlines():
            m = pat.match(line)
            if m:
                out[m.group(1)].add(m.group(4))
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--json')
    args = ap.parse_args()

    blocks = {b['block_id']: b for b in rows('blocks.csv')}
    rungs = rows('rungs.csv')
    axioms = rows('axioms.csv')
    placements = rows('placements.csv')
    designs = {d['design_id']: d for d in rows('designs.csv')}
    facts = rows('facts.csv')
    wr = written_ids()

    laws = [a['axiom_id'] for a in axioms if a['axiom_id'][0] in 'QD']
    shelf = [a for a in axioms if a['axiom_id'][0] == 'M']
    laws_written = [a for a in laws if a in wr['axiom']]
    rungs_written = [r for r in rungs if r['rung_id'] in wr['block']]
    taught = set()
    for r in rungs_written:
        taught |= set(split(r['adds']))
    on_any_rung = set()
    for r in rungs:
        on_any_rung |= set(split(r['adds']))
    rung_axioms = set()
    for r in rungs_written:
        rung_axioms |= set(split(r['axioms']))
    missing = [b for b in blocks if b not in taught]
    grouped = [b for _, ids in GROUPS for b in ids]
    ungrouped = [b for b in missing if b not in grouped]
    stale = [b for b in grouped if b not in missing]

    by_item = collections.defaultdict(set)
    for p in placements:
        by_item[p['problem_id']].add(p['block_id'])

    def ancestors(b, seen):
        for x in split(blocks[b]['needs']):
            if x in blocks and x not in seen:
                seen.add(x)
                ancestors(x, seen)
        return seen

    def closure(item):
        s = set(by_item[item])
        for b in list(s):
            ancestors(b, s)
        return s

    def axioms_of(item):
        out = set()
        for b in closure(item):
            out |= {x for x in split(blocks[b]['needs']) if x not in blocks}
        return out

    kinds = collections.OrderedDict()
    kinds['designs'] = (list(designs), 'designs.csv')
    kinds['design problems'] = ([r['problem_id'] for r in rows('problems-leetcode.csv')], 'problems-leetcode.csv')
    kinds['drills'] = ([r['drill_id'] for r in rows('drills.csv')], 'drills.csv')
    first_col = lambda r: r[list(r.keys())[0]]  # noqa: E731
    kinds['outages'] = ([first_col(r) for r in rows('outages.csv')], 'outages.csv')
    started = {k: len(v[0]) for k, v in kinds.items()}
    placed = {k: [i for i in v[0] if i in by_item] for k, v in kinds.items()}

    def open_count(taught_set, kind=None):
        total = 0
        for k, ids in placed.items():
            if kind is not None and k != kind:
                continue
            total += sum(1 for i in ids if closure(i) <= taught_set)
        return total

    now = {k: open_count(taught, k) for k in kinds}

    # Best order of the cards: the one that opens the most start items early.
    best = None
    for order in itertools.permutations(range(len(GROUPS))):
        t = set(taught)
        steps = []
        cur = open_count(t)
        for g in order:
            t |= set(GROUPS[g][1])
            n = open_count(t)
            steps.append(n - cur)
            cur = n
        key = tuple(steps)
        if best is None or key > best[0]:
            best = (key, order)
    order = best[1]
    cards = []
    t = set(taught)
    prev = dict(now)
    for g in order:
        t |= set(GROUPS[g][1])
        cur = {k: open_count(t, k) for k in kinds}
        unlocked = [i for i in placed['designs'] if closure(i) <= t and not closure(i) <= (t - set(GROUPS[g][1]))]
        cards.append({
            'name': GROUPS[g][0],
            'pieces': [blocks[b]['name'] for b in GROUPS[g][1]],
            'layers': sorted({blocks[b]['layer'] for b in GROUPS[g][1]}),
            'opens': {k: cur[k] - prev[k] for k in kinds},
            'open_after': sum(cur.values()),
            'designs_unlocked': [designs[i]['title'] for i in unlocked],
        })
        prev = cur

    # Shelf facts: which rungs use them, how many designs need them, how many checked facts back them.
    need = collections.Counter()
    for d in placed['designs']:
        for a in axioms_of(d):
            if a[0] == 'M':
                need[a] += 1
    backing = collections.Counter(f['axiom'] for f in facts if f['axiom'].startswith('M'))
    dated = [f['as_of'] for f in facts if f['axiom'].startswith('M') and f['as_of']]
    shelf_rows = [{'id': a['axiom_id'], 'name': a['name'], 'used_in_rungs': a['axiom_id'] in rung_axioms,
                   'designs_needing': need.get(a['axiom_id'], 0), 'backing_facts': backing.get(a['axiom_id'], 0)}
                  for a in shelf]
    not_in_rungs = [s['id'] for s in shelf_rows if not s['used_in_rungs']]
    designs_need_unused_fact = sum(1 for d in placed['designs'] if any(a[0] == 'M' and a not in rung_axioms for a in axioms_of(d)))

    part4 = []
    for d in PART4:
        miss = [blocks[b]['name'] for b in closure(d) if b not in taught]
        part4.append({'id': d, 'title': designs[d]['title'], 'needs_pieces_not_taught': miss,
                      'facts_needed': sorted(a for a in axioms_of(d) if a[0] == 'M')})

    by_layer = {}
    for b in blocks.values():
        row = by_layer.setdefault(b['layer'], [0, 0])
        row[0] += 1
        row[1] += 1 if b['block_id'] in taught else 0

    n_cards_left = len(GROUPS) + 1 + len(PART4)
    n_cards_written = len(laws_written) + len(rungs_written)
    pages_now = SAMPLE_PAGES
    pages_cards = round(10 * 3)
    pages_shelf = 16
    pages_designs = round(len(PART4) * RUNG_PAGES)
    summary = {
        'laws': {'registry': len(laws), 'written': len(laws_written)},
        'rungs': {'registry': len(rungs), 'written': len(rungs_written)},
        'pieces': {'registry': len(blocks), 'taught': len(taught), 'missing': len(missing),
                   'on_a_rung_in_registry': len(on_any_rung), 'ungrouped': len(ungrouped), 'stale_in_groups': len(stale)},
        'pieces_by_layer': by_layer,
        'missing_pieces': [{'name': blocks[b]['name'], 'layer': blocks[b]['layer']} for b in missing],
        'shelf': shelf_rows,
        'shelf_not_used_in_rungs': not_in_rungs,
        'designs_needing_unused_fact': designs_need_unused_fact,
        'shelf_backing_facts': sum(backing.values()),
        'shelf_backing_dates': [min(dated), max(dated)] if dated else [],
        'started': started,
        'placed': {k: len(v) for k, v in placed.items()},
        'open_now': now,
        'open_now_total': sum(now.values()),
        'placed_total': sum(len(v) for v in placed.values()),
        'cards': cards,
        'part4': part4,
        'cards_written': n_cards_written,
        'cards_left': n_cards_left,
        'cards_total': n_cards_written + n_cards_left,
        'pages': {'law_each': round(LAW_PAGES, 1), 'rung_each': round(RUNG_PAGES, 1), 'now': pages_now,
                  'three_cards': pages_cards, 'shelf': pages_shelf, 'designs': pages_designs,
                  'plan_page_update': 2, 'total': pages_now + pages_cards + pages_shelf + pages_designs + 2},
    }
    print('laws written', summary['laws'])
    print('rungs written', summary['rungs'])
    print('pieces', summary['pieces'])
    print('start items placed', summary['placed_total'], 'of', sum(started.values()), 'open now', summary['open_now_total'])
    for c in cards:
        print('card', c['name'], 'pieces', len(c['pieces']), 'opens', sum(c['opens'].values()), 'open after', c['open_after'])
    print('shelf facts not used in any written rung', len(not_in_rungs), 'designs that need one', designs_need_unused_fact)
    print('cards written', n_cards_written, 'left', n_cards_left, 'pages in all', summary['pages']['total'])
    if args.json:
        pathlib.Path(args.json).write_text(json.dumps(summary, indent=1, ensure_ascii=False), encoding='utf-8')


if __name__ == '__main__':
    main()
