# V1 · 2026-12-29 13:46 CST
"""How much of what the AI and Gen AI registries started with does the AI book map cover?

Run from anywhere:
    python3 -I atlas-2.0/book-ai/tools/plan_coverage.py [--json OUT.json] [--csv OUT.csv]

It reads the two registries in ai-atlas-2.0, the one-page map of the AI book and the file
that ties the registries to the cards of that map, and prints counts only. Nothing is
changed.

Terms.
  concept     an axiom, or a block marked KEEP. The blocks marked DERIVE are not concepts:
              the registry says they can be derived from the others.
  card        one of the 61 cards of the map: A1 to A32 (AI) and G1 to G29 (Gen AI).
  fit         how well a card houses a concept. F: the card's own line names it. W: the
              card is the natural home but its line does not name it. N: no card.
  item        a course topic, a problem, a design or a drill of the registries.
  needs       for an item: the blocks it is placed on, and everything they stand on.
  open        an item whose every needed concept sits on a written card. Generous counts
              F and W. Strict counts F only.
The file that ties concepts to cards is a judgement, made by reading the card lines. It is
meant to be corrected: change a row in that file and run this program again.
"""
import argparse
import collections
import csv
import json
import pathlib
import re

HERE = pathlib.Path(__file__).resolve()
TOP = HERE.parents[3]
BOOK = HERE.parents[1]
REG = TOP / 'ai-atlas-2.0'
TRACKS = ('ai', 'genai')
CARDS = ['A%d' % i for i in range(1, 33)] + ['G%d' % i for i in range(1, 30)]
STAGES = [('Part A laws', 'A13'), ('Part A ladder', 'A25'), ('Part A beside the ladder', 'A32'),
          ('Part B laws', 'G13'), ('Part B ladder', 'G25'), ('Part B beside the ladder', 'G29')]
# Pages per card, measured on the System Design sample: laws 148 pages for 16, rungs 189 for 12.
LAW_PAGES = 148 / 16
RUNG_PAGES = 189 / 12
FRONT_BACK_PAGES = 16
SHELF_PAGES = 8
COMPACT_PAGES = 3


def rows(path):
    with open(path, encoding='utf-8') as f:
        return list(csv.DictReader(line for line in f if not line.startswith('#')))


def split(cell):
    return [x for x in (cell or '').split('|') if x]


def newest(pattern):
    found = sorted(BOOK.glob(pattern), key=lambda p: int(re.search(r'_V(\d+)', p.name).group(1)))
    return found[-1]


def card_kind(card):
    n = int(card[1:])
    if n <= 13:
        return 'law'
    if n <= 25:
        return 'rung'
    return 'beside'


def card_titles():
    pat = re.compile(r'^\|\s*([AG]\d+)\s*\|\s*([^|]+?)\s*\|')
    out = {}
    for line in newest('AI-BOOK-MAP_*.md').read_text(encoding='utf-8').splitlines():
        m = pat.match(line)
        if m:
            out[m.group(1)] = m.group(2)
    return out


def borrowed():
    """Cards of the algorithms book that the map names as map: entries, and the AI cards that use each."""
    out = collections.OrderedDict()
    for line in newest('AI-BOOK-MAP_*.md').read_text(encoding='utf-8').splitlines():
        if not re.match(r'^\|\s*[AG]\d+\s*\|', line):
            continue
        cells = [c.strip() for c in line.strip().strip('|').split('|')]
        for tok in re.sub(r'\([^)]*\)', '', cells[3]).split(','):
            m = re.match(r'map:\s*(.+)', tok.strip())
            if m:
                out.setdefault(m.group(1).strip(), []).append(cells[0])
    return out


def written_count():
    chapters = BOOK / 'chapters'
    n = 0
    if chapters.is_dir():
        for path in chapters.glob('*.md'):
            for line in path.read_text(encoding='utf-8').splitlines():
                if line.startswith('@@axiom') or line.startswith('@@block'):
                    n += 1
    return n


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--json')
    ap.add_argument('--csv')
    ap.add_argument('--algo-order', help='card order csv written by the algorithms plan program (its --csv option)')
    args = ap.parse_args()

    keep = {}
    needs = {}
    cover = {}
    for track in TRACKS:
        for b in rows(REG / track / 'data' / 'blocks.csv'):
            node = '%s:%s' % (track, b['block_id'])
            keep[node] = b['keep']
            needs[node] = []
            for tok in split(b['needs']):
                needs[node].append(tok.replace('/', ':', 1) if '/' in tok else '%s:%s' % (track, tok))
        for a in rows(REG / track / 'data' / 'axioms.csv'):
            node = '%s:%s' % (track, a['axiom_id'])
            keep[node] = 'AXIOM'
            needs[node] = []
    for r in rows(newest('AI-BLOCK-TO-CARD_*.csv')):
        cover['%s:%s' % (r['track'], r['id'])] = (r['card'], r['fit'])
    concepts = [n for n, k in keep.items() if k in ('KEEP', 'AXIOM')]
    unmapped = [n for n in concepts if n not in cover]

    def closure(nodes):
        seen = set()
        stack = list(nodes)
        while stack:
            n = stack.pop()
            if n in seen or n not in needs:
                continue
            seen.add(n)
            stack.extend(needs[n])
        return seen

    items = []  # (track, kind, id, required concepts)
    for track in TRACKS:
        base = REG / track / 'data'
        placed = collections.defaultdict(set)
        for p in rows(base / 'placements.csv'):
            placed[p['problem_id']].add('%s:%s' % (track, p['block_id']))
        specs = [('problems', [r['problem_id'] for r in rows(base / 'problems.csv')], None),
                 ('designs', [r['design_id'] for r in rows(base / 'designs.csv')], None)]
        drills = rows(base / 'drills.csv')
        for d in drills:
            if d['about']:
                placed[d['drill_id']].add('%s:%s' % (track, d['about']))
        specs.append(('drills', [d['drill_id'] for d in drills], None))
        if (base / 'courses.csv').exists():
            topics = rows(base / 'courses.csv')
            for i, t in enumerate(topics):
                placed['TOPIC-%d' % i] = {'%s:%s' % (track, b) for b in split(t['blocks'])}
            specs.append(('course topics', ['TOPIC-%d' % i for i in range(len(topics))], None))
        for kind, ids, _ in specs:
            for i in ids:
                nodes = placed.get(i, set())
                req = {n for n in closure(nodes) if keep.get(n) in ('KEEP', 'AXIOM')} if nodes else None
                items.append((track, kind, i, req))

    def covered(node, cards, strict):
        c = cover.get(node)
        if not c or c[1] == 'N':
            return False
        if strict and c[1] != 'F':
            return False
        return c[0] == 'front' or c[0] in cards

    def count_open(cards, strict, kind=None, track=None):
        n = 0
        for t, k, _, req in items:
            if req is None or (kind and k != kind) or (track and t != track):
                continue
            if all(covered(x, cards, strict) for x in req):
                n += 1
        return n

    all_cards = set(CARDS)
    summary = {}
    by_fit = collections.Counter(cover[n][1] for n in concepts if n in cover)
    summary['concepts'] = {
        'total': len(concepts), 'unmapped': len(unmapped), 'F': by_fit['F'], 'W': by_fit['W'], 'N': by_fit['N'],
        'axioms': {t: sum(1 for n, k in keep.items() if n.startswith(t + ':') and k == 'AXIOM') for t in TRACKS},
        'keep_blocks': {t: sum(1 for n, k in keep.items() if n.startswith(t + ':') and k == 'KEEP') for t in TRACKS},
        'derive_blocks': {t: sum(1 for n, k in keep.items() if n.startswith(t + ':') and k == 'DERIVE') for t in TRACKS},
    }
    cards_with = collections.Counter(c[0] for n, c in cover.items() if c[1] != 'N')
    titles = card_titles()
    kinds = collections.Counter(card_kind(c) for c in CARDS)
    written = written_count()
    summary['cards'] = {'total': len(CARDS), 'laws': kinds['law'], 'rungs': kinds['rung'], 'beside': kinds['beside'],
                        'written': written, 'no_concept': [c for c in CARDS if cards_with[c] == 0]}
    kinds_out = collections.OrderedDict()
    for t, k, _, req in items:
        row = kinds_out.setdefault((t, k), {'started': 0, 'measurable': 0})
        row['started'] += 1
        row['measurable'] += 0 if req is None else 1
    for (t, k), row in kinds_out.items():
        row['open_all_generous'] = count_open(all_cards, False, k, t)
        row['open_all_strict'] = count_open(all_cards, True, k, t)
        row['open_today'] = count_open(set(CARDS[:written]), False, k, t)
    summary['items'] = [dict(track=t, kind=k, **row) for (t, k), row in kinds_out.items()]
    meas = sum(r['measurable'] for r in kinds_out.values())
    summary['items_total'] = {'started': sum(r['started'] for r in kinds_out.values()), 'measurable': meas,
                              'open_all_generous': sum(r['open_all_generous'] for r in kinds_out.values()),
                              'open_all_strict': sum(r['open_all_strict'] for r in kinds_out.values()),
                              'open_today': sum(r['open_today'] for r in kinds_out.values())}
    stage_end = {c: s for s, c in STAGES}
    curve = []
    order = []
    prev_g = prev_s = 0
    for k, card in enumerate(CARDS, 1):
        cs = set(CARDS[:k])
        g, s = count_open(cs, False), count_open(cs, True)
        order.append({'rank': k, 'card': card, 'title': titles.get(card, ''), 'kind': card_kind(card),
                      'concepts': cards_with[card], 'opens_generous': g - prev_g, 'open_after_generous': g,
                      'opens_strict': s - prev_s, 'open_after_strict': s})
        prev_g, prev_s = g, s
        if card in stage_end:
            taught = sum(1 for n in concepts if n in cover and cover[n][1] != 'N' and (cover[n][0] == 'front' or cover[n][0] in cs))
            curve.append({'after': card, 'stage': stage_end[card], 'cards': k, 'open_generous': g, 'open_strict': s,
                          'concepts_taught': taught})
    summary['curve'] = curve
    summary['order'] = order
    gaps = []
    for n in unmapped + [n for n in concepts if n in cover and cover[n][1] == 'N']:
        need = sum(1 for _, _, _, req in items if req is not None and n in req)
        gaps.append({'concept': n, 'items_needing': need})
    summary['gaps'] = sorted(gaps, key=lambda g: -g['items_needing'])
    summary['unreachable_items'] = meas - summary['items_total']['open_all_generous']
    n_laws, n_rungs, n_beside = kinds['law'], kinds['rung'], kinds['beside']
    full = n_laws * LAW_PAGES + n_rungs * RUNG_PAGES + n_beside * LAW_PAGES
    summary['pages'] = {'law_each': round(LAW_PAGES, 1), 'rung_each': round(RUNG_PAGES, 1),
                        'full': round(full), 'front_back': FRONT_BACK_PAGES, 'shelf': SHELF_PAGES,
                        'full_total': round(full + FRONT_BACK_PAGES + SHELF_PAGES),
                        'compact_total': len(CARDS) * COMPACT_PAGES + FRONT_BACK_PAGES + SHELF_PAGES}
    lend = []
    algo = {}
    if args.algo_order:
        for r in rows(args.algo_order):
            algo[r['name'].lower()] = r
    for name, users in borrowed().items():
        r = algo.get(name.lower())
        lend.append({'name': name, 'used_by': users, 'rank': int(r['rank']) if r else None, 'volume': int(r['volume']) if r else None})
    summary['borrowed'] = sorted(lend, key=lambda x: (x['rank'] is None, x['rank'] or 0))
    print('cards of the algorithms book named by the map and not written:', len(lend))
    print('concepts', summary['concepts']['total'], 'F', by_fit['F'], 'W', by_fit['W'], 'N', by_fit['N'], 'unmapped', len(unmapped))
    print('cards', len(CARDS), 'written', written, 'with no concept', len(summary['cards']['no_concept']))
    print('items', summary['items_total'])
    for c in curve:
        print('after', c['after'], c['cards'], 'cards: open', c['open_generous'], 'generous', c['open_strict'], 'strict')
    print('pages full', summary['pages']['full_total'], 'compact', summary['pages']['compact_total'])
    if args.json:
        pathlib.Path(args.json).write_text(json.dumps(summary, indent=1, ensure_ascii=False), encoding='utf-8')
    if args.csv:
        with open(args.csv, 'w', newline='', encoding='utf-8') as f:
            w = csv.writer(f)
            w.writerow(['rank', 'card', 'title', 'kind', 'concepts', 'opens_generous', 'open_after_generous', 'opens_strict', 'open_after_strict'])
            for o in order:
                w.writerow([o['rank'], o['card'], o['title'], o['kind'], o['concepts'], o['opens_generous'],
                            o['open_after_generous'], o['opens_strict'], o['open_after_strict']])


if __name__ == '__main__':
    main()
