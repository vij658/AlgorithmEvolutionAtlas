# V1 · 2026-12-29 13:28 CST
"""How much of the algorithm Atlas does the written book cover?

Run from anywhere:
    python3 -I atlas-2.0/book-v2/tools/plan_coverage.py [--json OUT.json] [--csv OUT.csv]

It reads the registry through atlas-2.0/tools/atlas.py and the chapter files of this
book, and prints counts only. Nothing in the registry or the book is changed.

Terms.
  concept      an idea of kind technique, structure, idea or foundation. These are the
               cards of the whole book. Ideas of kind problem or unknown are named
               worked examples; they are not cards.
  needs        for a problem: its placed idea, the other ideas it lists, and every
               ancestor of those through the parents of each idea.
  written      a concept that has a card in the chapters of this book.
  supported    a problem whose every needed concept is written.
  mappable     a problem whose needed ideas all have their parents set. The others are
               held back by ideas that still lack a place in the graph.
"""
import argparse
import collections
import csv
import datetime
import json
import pathlib
import re
import sys
from zoneinfo import ZoneInfo

HERE = pathlib.Path(__file__).resolve().parent
BOOK = HERE.parent
ATLAS = BOOK.parent
sys.path.insert(0, str(ATLAS / 'tools'))
import atlas  # noqa: E402

CONCEPT_KINDS = {'technique', 'structure', 'idea', 'foundation'}

# A block card of the book that stands for a second registry idea as well.
ALSO_COVERED = {'I-W0012': ['I-W0009']}

# The standard Blind 75, by LeetCode number. Numbers only; every title was matched
# against data/leetcode-problems.csv when this list was first checked.
BLIND75 = [1, 121, 217, 238, 53, 152, 153, 33, 15, 11,
           371, 191, 338, 268, 190,
           70, 322, 300, 1143, 139, 377, 198, 213, 91, 62, 55,
           133, 207, 417, 200, 128, 269, 261, 323,
           57, 56, 435, 252, 253,
           206, 141, 21, 23, 19, 143,
           73, 54, 48, 79,
           3, 424, 76, 242, 49, 20, 125, 5, 647, 271,
           104, 100, 226, 124, 102, 297, 572, 105, 98, 230, 235, 208, 211, 212,
           347, 295]


def clock():
    """Chicago time, one minute behind the clock, written the way stamp.py writes it."""
    t = datetime.datetime.now(ZoneInfo('America/Chicago')) - datetime.timedelta(minutes=1)
    return t.strftime('%Y-%m-%d %H:%M') + (' CST' if not t.dst() else ' CDT')


def rows(path):
    with open(path, encoding='utf-8') as f:
        return list(csv.DictReader(line for line in f if not line.startswith('#')))


def written_ids():
    """Registry ids that have a card in this book's chapters."""
    ax, bl = [], []
    for f in sorted((BOOK / 'chapters').glob('*.md')):
        t = f.read_text(encoding='utf-8')
        ax += re.findall(r'^@@axiom \d+ \w+ "[^"]+" (I-[A-Z]\d{4}) ', t, re.M)
        bl += re.findall(r'^@@block \d+ \w+ "[^"]+" (I-[A-Z]\d{4}) ', t, re.M)
    w = set(ax) | set(bl)
    for k, extra in ALSO_COVERED.items():
        if k in w:
            w |= set(extra)
    return w, len(ax), len(bl)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--json')
    ap.add_argument('--csv')
    a = ap.parse_args()

    ctx = atlas.Ctx(str(ATLAS))
    ideas = ctx.ideas

    def canon(i):
        return atlas.canon(ideas, i)

    split = atlas.split
    skeleton = set(ctx.done('skeleton'))
    lv, cycles = ctx.lv
    live = {i for i, r in ideas.items() if not r['merged_into']}

    def parents(i):
        return [canon(p) for p in split(ideas[i]['needs']) if canon(p) in ideas and canon(p) != i]

    memo = {}

    def ancestors(i):
        if i in memo:
            return memo[i]
        s = set()
        for p in parents(i):
            s.add(p)
            s |= ancestors(p)
        memo[i] = s
        return s

    req = collections.defaultdict(set)
    for r in ctx.place:
        for x in [r['idea_id']] + split(r['also_needs']):
            x = canon(x)
            if x in ideas:
                req[r['problem_id']].add(x)
    for p in list(req):
        for x in list(req[p]):
            req[p] |= ancestors(x)

    algo = {k for k, r in ctx.lc.items() if r['kind'] == 'algo'}
    is_concept = lambda i: ideas[i]['kind'] in CONCEPT_KINDS  # noqa: E731
    mappable = sorted(p for p in req if not (req[p] - skeleton))
    blocked = sorted(p for p in req if req[p] - skeleton)
    creq = {p: {i for i in req[p] if is_concept(i)} for p in mappable}
    needed = set().union(*creq.values())
    W, n_ax, n_bl = written_ids()
    inv = collections.defaultdict(set)
    for p in mappable:
        for i in creq[p]:
            inv[i].add(p)
    cparents = lambda i: [q for q in parents(i) if is_concept(q)]  # noqa: E731

    def greedy(targets, start):
        done = set(start)
        miss = {p: set(creq[p]) - done for p in mappable}
        sup = sum(1 for p in mappable if not miss[p])
        cand = set().union(*[creq[p] for p in targets]) - done
        out = []
        while cand:
            avail = [i for i in cand if all(q in done for q in cparents(i))]
            if not avail:
                break
            best, bk = None, None
            for i in avail:
                s = sum(1.0 / len(miss[p]) for p in inv[i] if p in targets and i in miss[p])
                key = (s, -lv[i], i)
                if bk is None or key > bk:
                    best, bk = i, key
            done.add(best)
            cand.discard(best)
            for p in inv[best]:
                if best in miss[p]:
                    miss[p].discard(best)
                    if not miss[p]:
                        sup += 1
            out.append((best, sup))
        return out, done

    everything = set(mappable)
    greedy_order, _ = greedy(everything, W)
    blind = {str(n) for n in BLIND75 if str(n) in creq}
    blind_order, done_after_blind = greedy(blind, W)
    rest_order, _ = greedy(everything, done_after_blind)
    plan = blind_order + rest_order            # the recommended order
    total = len(mappable)

    def reach(order, share):
        for k, (_, s) in enumerate(order, 1):
            if s >= share * total - 1e-9:
                return k, s
        return None

    # volumes of the recommended order
    k90 = reach(plan, 0.90)[0]
    k95 = reach(plan, 0.95)[0]
    vol_of = {}
    for k, (i, s) in enumerate(plan, 1):
        vol_of[i] = 2 if k <= len(blind_order) else (3 if k <= k90 else (4 if k <= k95 else 5))
    vols = []
    for v in (2, 3, 4, 5):
        ks = [k for k, (i, s) in enumerate(plan, 1) if vol_of[i] == v]
        vols.append({'volume': v, 'cards': len(ks), 'first': ks[0], 'last': ks[-1], 'supported_after': plan[ks[-1] - 1][1],
                     'levels': dict(sorted(collections.Counter(lv[plan[k - 1][0]] for k in ks).items()))})

    by_level = {}
    for L in range(10):
        n = [i for i in needed if lv[i] == L]
        by_level[L] = {'concepts_needed': len(n), 'written': len([i for i in n if i in W]), 'left': len([i for i in n if i not in W])}

    # starting sets
    ap_rows = rows(ATLAS / 'data' / 'atlas-problems.csv')
    xw = {r['from_id']: r['to_id'] for r in rows(ATLAS / 'data' / 'crosswalk-atlas-lc.csv') if r['to_dim'] == 'D01'}
    first_book = {xw[r['line']] for r in ap_rows if r['line'] in xw}

    def stats(S):
        placed = [p for p in S if p in req]
        ok = [p for p in placed if p in creq]
        need = set().union(*[creq[p] for p in ok]) if ok else set()
        cum, curve = 0, []
        dep = collections.Counter(max(lv[i] for i in req[p]) for p in ok)
        for L in range(10):
            cum += dep.get(L, 0)
            curve.append(cum)
        return {'size': len(S), 'placed': len(placed), 'mappable': len(ok), 'held_back': len(placed) - len(ok),
                'concepts_needed': len(need), 'written': len(need & W), 'left': len(need - W),
                'supported_now': len([p for p in ok if creq[p] <= W]), 'by_deepest_level_cumulative': curve}

    sets = {'blind75': stats({str(n) for n in BLIND75}), 'first_book_lines': stats(first_book), 'all_algorithmic': stats(algo)}

    blockers = collections.Counter()
    for p in blocked:
        for i in req[p] - skeleton:
            blockers[i] += 1
    d3 = {i for i in live if ideas[i]['origin'].startswith('D03')}
    all_needed = set().union(*req.values())
    level0_odd = sorted(i for i in skeleton if lv[i] == 0 and ideas[i]['kind'] != 'foundation')

    layer_by_layer = []
    for k in range(1, 10):
        have = W | {i for i in needed if lv[i] <= k}
        layer_by_layer.append({'layer': k, 'cards_so_far': len(have - W), 'open': len([p for p in mappable if creq[p] <= have])})

    curve_points = {}
    for k in (25, 50, 92, 100, 122, 150, 200, 250, 300, 359):
        if k <= len(plan):
            curve_points[k] = {'recommended': plan[k - 1][1], 'coverage_first': greedy_order[k - 1][1]}

    summary = {
        'ideas_live': len(live), 'skeleton_done': len(skeleton & live), 'cycles': len(cycles),
        'algo_problems': len(algo), 'algo_placed': len(set(req) & algo), 'mappable': total, 'held_back': len(blocked),
        'ideas_needed_all_kinds': len(all_needed), 'ideas_needed_without_place': len(all_needed - skeleton),
        'concepts_in_all_needed': len([i for i in all_needed if is_concept(i)]),
        'variants_in_all_needed': len([i for i in all_needed if not is_concept(i)]),
        'concepts_needed': len(needed), 'concepts_written': len(needed & W), 'concepts_left': len(needed - W),
        'written_ids': len(W), 'book_axiom_cards_with_id': n_ax, 'book_block_cards': n_bl,
        'supported_now': len([p for p in mappable if creq[p] <= W]),
        'by_level': by_level, 'sets': sets,
        'plan_cards': len(plan), 'blind_cards': len(blind_order),
        'reach_recommended': {str(int(s * 100)): reach(plan, s) for s in (0.5, 0.75, 0.9, 0.95, 1.0)},
        'reach_coverage_first': {str(int(s * 100)): reach(greedy_order, s) for s in (0.5, 0.75, 0.9, 0.95, 1.0)},
        'volumes': vols, 'curve_points': curve_points, 'layer_by_layer': layer_by_layer,
        'blockers': [(i, ideas[i]['name'], ideas[i]['kind'], n) for i, n in blockers.most_common()],
        'a1000_ideas': len(d3), 'a1000_needed_by_a_problem': len(d3 & all_needed), 'a1000_not_needed': len(d3 - all_needed),
        'a1000_not_needed_with_place': len((d3 - all_needed) & skeleton),
        'other_problem_kinds': dict(collections.Counter(r['kind'] for r in ctx.lc.values() if r['kind'] != 'algo')),
        'level0_not_foundation': [(i, ideas[i]['name'], ideas[i]['kind']) for i in level0_odd],
        'blind_held_back': sorted(p for p in {str(n) for n in BLIND75} if p in req and p not in creq),
        'blind_open_now': sorted(p for p in blind if creq[p] <= W),
        'level0_odd_problems_affected': len([p for p in req if req[p] & set(level0_odd)]),
    }
    print(json.dumps({k: v for k, v in summary.items() if k not in ('blockers', 'by_level', 'sets', 'curve_points', 'volumes')}, indent=1)[:3000])
    print('by level', json.dumps(by_level))
    for k, v in sets.items():
        print(k, json.dumps(v))
    print('volumes', json.dumps(vols))
    print('curve', json.dumps(curve_points))
    if a.json:
        pathlib.Path(a.json).write_text(json.dumps({'summary': summary, 'plan': [(i, s) for i, s in plan], 'coverage_first': [(i, s) for i, s in greedy_order]}), encoding='utf-8')
    if a.csv:
        with open(a.csv, 'w', encoding='utf-8', newline='') as f:
            f.write(f'# V1 · {clock()}\n')
            w = csv.writer(f)
            w.writerow(['rank', 'volume', 'idea_id', 'name', 'kind', 'level', 'stands_on', 'problems_supported_after', 'share_after_percent'])
            for k, (i, s) in enumerate(plan, 1):
                w.writerow([k, vol_of[i], i, ideas[i]['name'], ideas[i]['kind'], lv[i], '; '.join(ideas[q]['name'] for q in cparents(i)), s, round(100.0 * s / total, 1)])


if __name__ == '__main__':
    main()
