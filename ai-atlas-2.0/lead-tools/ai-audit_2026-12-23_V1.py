# V1 · 2026-12-23 13:43 CST
# The lead's audit of the tables of the AI track (read-only; it writes nothing).
# Usage, from a clone of atlas-2-0 or of the line:  python3 -I ai-atlas-2.0/lead-tools/ai-audit_2026-12-23_V1.py ai-atlas-2.0/ai/data
# It reads axioms, blocks, courses, placements, problems, facts, designs and drills (and ORDERS.md next to the data folder)
# and prints counts and lists: unknown ids, needs that point up, needs across lanes, depth, blocks nobody uses,
# KEEP and DERIVE counts, course rows with no block, and (section 10) the needs each lane seat should have,
# derived from blocks.csv, beside the longest chain of the board as written.
import csv
import os
import re
import sys
from collections import defaultdict, Counter

D = sys.argv[1]


def rows(name):
    with open('%s/%s' % (D, name), encoding='utf-8') as f:
        lines = [l for l in f if not l.startswith('#')]
    return list(csv.DictReader(lines))


ax = rows('axioms.csv')
bl = rows('blocks.csv')
co = rows('courses.csv')
pl = rows('placements.csv')
pr = rows('problems.csv')
fa = rows('facts.csv')
dg = rows('designs.csv')
dr = rows('drills.csv')

A = {r['axiom_id']: r for r in ax}
B = {r['block_id']: r for r in bl}
order = {r['block_id']: i for i, r in enumerate(bl)}
print('axioms %d blocks %d course-rows %d placements %d problems %d facts %d designs %d drills %d' %
      (len(ax), len(bl), len(co), len(pl), len(pr), len(fa), len(dg), len(dr)))

needs = {}
bad = []
for r in bl:
    ns = [n for n in r['needs'].split('|') if n]
    needs[r['block_id']] = ns
    for n in ns:
        if n not in A and n not in B:
            bad.append((r['block_id'], n))
print('1. needs naming an unknown id:', bad or 'none')

up = []
cross = []
later_in_file = []
for r in bl:
    b = r['block_id']
    for n in needs[b]:
        if n in B:
            if int(B[n]['layer']) > int(r['layer']):
                up.append((b, n))
            elif int(B[n]['layer']) == int(r['layer']) and B[n]['lane'] != r['lane']:
                cross.append((b, r['lane'], n, B[n]['lane']))
            if order[n] > order[b]:
                later_in_file.append((b, n))
print('2a. needs on a HIGHER layer:', up or 'none')
print('2b. same-layer needs across lanes (block, its lane, need, lane of need):')
for c in cross:
    print('   ', c)
if not cross:
    print('    none')
print('2c. needs listed after the block in the file (order only):', later_in_file or 'none')

depth = {}


def dep(b, stack=()):
    if b in depth:
        return depth[b]
    if b in stack:
        raise SystemExit('CYCLE at ' + b)
    d = 0
    for n in needs[b]:
        if n in B:
            d = max(d, dep(n, stack + (b,)) + 1)
    depth[b] = d
    return d


for b in B:
    dep(b)
byl = defaultdict(list)
for b, d in depth.items():
    byl[int(B[b]['layer'])].append(d)
print('3. depth (longest chain of blocks beneath) per layer, min-max:',
      ', '.join('L%d %d-%d' % (l, min(v), max(v)) for l, v in sorted(byl.items())), '; deepest overall', max(depth.values()))

inb = Counter()
for b, ns in needs.items():
    for n in ns:
        inb[n] += 1
placed = set(r['block_id'] for r in pl)
coursed = set()
for r in co:
    for x in r['blocks'].split('|'):
        if x:
            coursed.add(x)
leaf = [b for b in B if inb[b] == 0]
print('4a. blocks that no other block needs: %d' % len(leaf))
dead = [b for b in leaf if b not in placed and b not in coursed]
print('4b. of those, not placed by a problem and not named by a course row: %d' % len(dead))
for b in dead:
    print('    ', b, 'layer', B[b]['layer'], B[b]['keep'])
print('4c. axioms nobody needs:', [a for a in A if inb[a] == 0] or 'none')
print('4d. axiom use counts:', ', '.join('%s %d' % (a.replace('A-', ''), inb[a]) for a in sorted(A, key=lambda x: -inb[x])))
print('4e. blocks named by no course row: %d of %d' % (len([b for b in B if b not in coursed]), len(B)))

kc = Counter(r['keep'] for r in bl)
print('5. KEEP/DERIVE:', dict(kc))
kl = defaultdict(Counter)
for r in bl:
    kl[int(r['layer'])][r['keep']] += 1
print('   per layer:', ', '.join('L%d K%d/D%d' % (l, kl[l]['KEEP'], kl[l]['DERIVE']) for l in sorted(kl)))
print('   axiom kinds:', dict(Counter(r['kind'] for r in ax)))

cache = {}


def anc(b):
    if b in cache:
        return cache[b]
    s = set()
    for n in needs.get(b, []):
        s.add(n)
        if n in B:
            s |= anc(n)
    cache[b] = s
    return s


red = 0
for b in B:
    for n in needs[b]:
        if any(m != n and n in anc(m) for m in needs[b]):
            red += 1
print('6. needs implied by another listed need (harmless): %d' % red)

cnt = Counter((r['layer'], r['lane']) for r in bl)
print('7. blocks per layer/lane:', ', '.join('%s/%s %d' % (l, ln, c) for (l, ln), c in sorted(cnt.items(), key=lambda x: (int(x[0][0]), x[0][1]))))

print('8. course rows with no block:')
none8 = 0
for r in co:
    if not r['blocks']:
        none8 += 1
        print('    %-34s | %s | %s' % (r['title'][:34], r['topic'], r['note']))
if not none8:
    print('    none')
print('9. problems:', ', '.join('%s(L%s)' % (r['problem_id'], r['layer']) for r in pr))


# 10. the needs each lane seat should have, from blocks.csv
def lnum(x):
    return int(re.sub(r'\D', '', x))


lane = {r['block_id']: r['lane'] for r in bl}
lanes = sorted(set(lane.values()), key=lambda x: (lnum(x), x))
real = {l: set() for l in lanes}
for r in bl:
    for n in needs[r['block_id']]:
        if n in lane and lane[n] != r['lane']:
            real[r['lane']].add(lane[n])


def chain(g):
    memo = {}

    def d(x):
        if x not in memo:
            memo[x] = 1 + max([d(y) for y in g[x] if y in g] or [0])
        return memo[x]
    return {x: d(x) for x in g}


dd = chain(real)
print('10. needs of each lane seat derived from blocks.csv (every lane seat also needs X1 X2 X3):')
for l in lanes:
    print('    L%-3s needs %s' % (l, ' '.join('L' + m for m in sorted(real[l], key=lambda x: (lnum(x), x))) or '(no other lane)'))
print('    longest chain of lane seats, derived: %d' % max(dd.values()))
op = os.path.join(D, '..', 'ORDERS.md')
if os.path.exists(op):
    seats = {}
    for ln in open(op, encoding='utf-8'):
        c = [x.strip() for x in ln.strip().strip('|').split('|')]
        if len(c) == 5 and re.fullmatch(r'L\d+[abc]?', c[0]):
            seats[c[0]] = set(re.split(r'[ ,]+', c[2].strip()))
    if seats:
        bd = chain({k: [n for n in v if n in seats] for k, v in seats.items()})
        print('    longest chain of lane seats, board as written in ORDERS.md: %d' % max(bd.values()))
        def reach(k, seen=None):
            seen = set() if seen is None else seen
            for n in seats.get(k, set()):
                if n not in seen:
                    seen.add(n)
                    reach(n, seen)
            return seen
        miss = []
        for l in lanes:
            have = reach('L' + l)
            for m in real[l]:
                if 'L' + m not in have:
                    miss.append(('L' + l, 'L' + m))
        print('    derived needs the board does not reach (seat, need) -- must be empty:', miss or 'none')
