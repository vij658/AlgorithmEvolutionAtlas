#!/usr/bin/env python3
"""walk.py: the Walk. The Atlas is built by walking the problems one at a time and finding what each one stands on.

The idea is the one physics uses. A few axioms depend on nothing (add, compare, a loop, a numbered box). Every other
building block is made from earlier blocks, is written down once, and is reused, never re-derived. A solved problem
can become a block of bigger problems. Nothing is scanned and sorted into piles: for each problem we ask "what must
already exist to solve this?". A block that exists is linked. One that does not is created, and the same question is
asked of it, down to something that needs nothing: an axiom. The tree grows as the walk goes.

  python3 -I tools/walk.py start                  begin a walk session (Duet): makes its own branch, prints the rules and the first problems
  python3 -I tools/walk.py next [-n N]            the next N problems to walk, each with what the registry already knows
  python3 -I tools/walk.py find WORDS...          look up existing blocks before making a new one (every block shows what it means)
  python3 -I tools/walk.py show ID                one block: what it is built from all the way down, and what uses it
  python3 -I tools/walk.py axioms                 the axioms: blocks that depend on nothing
  python3 -I tools/walk.py apply FILE [--dry]     check a round file, and write it if every line is right (all or nothing)
  python3 -I tools/walk.py status                 where the walk stands
  python3 -I tools/walk.py check                  every block a walked problem uses must stand on axioms
  python3 -I tools/walk.py tree [--out FILE]      the layers: axioms first, then what is built on them
  python3 -I tools/walk.py finish                 report, commit and push the session's own branch
  python3 -I tools/walk.py review --head REF      (the lead) what a walk branch added, to read before folding it

A round file is plain lines, fields separated by |  (no | inside a field). See duet/WALK.md for the rules and examples:

  BLOCK new:carry-add | carry add | technique | I-L0001 I-L0010 | repeat a column step | Add two long numbers column by column, carrying the spill.
  PROBLEM 415 | new:carry-add | anchor | I-L0003 | high | digits arrive as characters
  DECOMPOSE I-A0711 | I-L0001 I-L0010 | the spill moves to the next column
  REVISE I-A0123 | I-L0004 | | the old parents were only the same category
  MEANS I-A0641 | Remember what you have seen so one pass can answer 'have I seen the partner of this?'
  KIND I-A0641 | technique
  RENAME I-A0654 | hash table | the old name was a problem title            (the lead only)
  REMEAN I-A0654 | A new one-sentence meaning. | the first one was wrong     (the lead only)

The code counts, checks and decides what is allowed; the session judges what each problem stands on.
Every round that is applied is also kept as a text file in data/walk-rounds/, so the whole registry can be replayed.
Nothing here ever pushes main or atlas-2-0, and nothing is ever forced.
"""
import argparse
import collections
import contextlib
import csv
import datetime
import io
import math
import pathlib
import re
import shutil
import subprocess
import sys
import types

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import atlas  # noqa: E402
import check_job  # noqa: E402
import status_md  # noqa: E402

ROOT = HERE.parent
BASE = 'atlas-2-0'
KEY = '8'
BRANCH_RE = re.compile(r'duet-job-8-\d{8}-\d{4}(-r\d+)?')
ROUNDS_DIR = 'data/walk-rounds'
KINDS = ['foundation', 'idea', 'structure', 'technique', 'problem', 'system']
DELTAS = sorted(atlas.DELTAS)
CONF = ('high', 'medium', 'low')
MAX_PROBLEMS = 15           # in one round file
MAX_ALSO = 4
MAX_PARENTS = 4
MAX_FOUNDATIONS = 3         # new axioms in one round file; every one is read by the lead
MAX_MEANS = 200
MAX_GLUE = 140
MAX_NAME = 60
ROUNDS_PER_SESSION = 8
NEXT_N = 12
HOLD_MAX_MIN = 45        # a HOLD on the walk lapses this many minutes after the board was last updated: a lead who has gone away cannot strand Duet
LEAD_PATIENCE_MIN = 12   # an unfolded walk branch older than this means the lead is away: the next walk continues from it (a chain)
BLOCK_CATEGORY = ('0', 'Building blocks')
NEAR = 0.60                 # word overlap (Jaccard) at which a new block is refused unless the line says it is distinct

# The first problems walked: each is solved by an axiom or two, climbing from one add to long arithmetic to boxes.
FIRST = [2235, 2469, 1281, 1342, 1523, 2413, 258, 1295, 9, 7, 66, 67, 415, 989, 43, 50, 69, 367, 29, 204, 1071, 1979, 13, 1672, 1480, 1929,
         1920, 1470, 344, 125]
DIFF_RANK = {'Easy': 1, 'Medium': 2, 'Hard': 3}
# A harder problem waits a few chapters behind an easy one: it leans on more, and the chapters in between teach what it leans on.
DIFF_WAIT = {'Easy': 0, 'Medium': 6, 'Hard': 15}
NO_RANK = 500.0
# Where a technique tag first matters in the book's chapter order (data/atlas-chapters.csv). A problem is walked once everything it
# leans on exists, so it waits for its latest tag: a sieve helping inside a Dijkstra problem is a Dijkstra problem.
TAG_RANK = {
    'Math': 7, 'Simulation': 26, 'Array': 18, 'Inplace': 18, 'String': 19, 'Linked List': 21, 'Doubly Linked List': 21, 'Stack': 22, 'Deque': 23,
    'Freq Table': 24, 'Counting': 24, 'Brute Force': 25, 'Linear Search': 25, 'Precompute': 27, 'Prefix Sum': 27, 'Difference Array': 28,
    'Memoization': 30, 'Binary Search': 31, 'Divide and Conquer': 32, 'Merge Sort': 33, 'Quick Select': 34, 'Median': 34, 'Two Pointers': 36,
    'Sliding Window': 37, 'Hash': 39, 'Hash Table': 40, 'Rolling Hash': 41, 'Rabin-Karp Algorithm': 41, 'Sorted List': 42, 'Ordered Set': 42,
    'OrderedDict': 42, 'Coordinate Compression': 42, 'Mono Stack': 43, 'Mono Deque': 44, 'Heap': 45, 'Tree': 47, 'BST': 48, 'Trie': 54,
    'BIT': 55, 'Fenwick Tree': 55, 'Segment Tree': 56, 'Sparse Table': 56, 'RMQ': 56, 'Binary Lifting': 56, 'Graph': 57, 'DFS': 58, 'Flood Fill': 58,
    'BFS': 59, 'Bi-BFS': 59, '0-1 BFS': 59, 'Union Find': 60, 'LCA': 61, "Tarjan's Offline LCA Algorithm": 61, 'Topological Sort': 63,
    "Dijkstra's Algorithm": 64, 'Floyd-Warshall Algorithm': 64, 'A* Search Algorithm': 64, 'MST': 65, "Kruskal's Algorithm": 65, 'Backtracking': 68,
    'Backtracing': 68, 'Pruning': 68, 'DP': 71, "Kadane's Algorithm": 72, 'Knapsack DP': 73, 'Tree DP': 76, 'Bitmasks': 78, 'Bit Manipulation': 80,
    'Submask Enumeration': 81, 'Sort': 83, 'Counting Sort': 87, 'Bucket Sort': 87, 'Linear Sieve of Eratosthenes': 3, 'Sieve of Eratosthenes': 3,
    'Number Theory': 92, 'Combinatorics': 93, 'Binomial Coefficients': 93, 'Fast Exponentiation': 94, 'Matrix Exponentiation': 94, 'KMP Algorithm': 112,
    'Z-Function': 113, 'Aho-Corasick Automata': 115, "Manacher's Algorithm": 116, 'Greedy': 117, 'Line Sweep': 118, 'Constructive Algorithms': 118,
}


def die(msg):
    print('STOP ' + msg)
    raise SystemExit(1)


_TREE = None


def tree():
    """(top of the repository, the Atlas folder relative to it as 'atlas-2.0/' or '' when the Atlas is the top)."""
    global _TREE
    if _TREE is None:
        try:
            _TREE = check_job.layout(ROOT)
        except SystemExit:
            die('This folder is not inside a git repository. Open the repository from GitHub first.')
    return _TREE


def git(*args, ok=False, timeout=120):
    try:
        p = subprocess.run(['git', '-C', str(ROOT), *args], capture_output=True, text=True, timeout=timeout)
    except subprocess.TimeoutExpired:
        if ok:
            return ''
        die('git ' + ' '.join(args) + ' timed out')
    if p.returncode and not ok:
        die('git ' + ' '.join(args) + ' failed: ' + ((p.stderr or p.stdout).strip().splitlines() or ['?'])[-1][:200])
    return p.stdout


def git_ok(*args):
    return subprocess.run(['git', '-C', str(ROOT), *args], capture_output=True, text=True).returncode == 0


def current_branch():
    return git('rev-parse', '--abbrev-ref', 'HEAD', ok=True).strip()


def ident():
    return [] if git('config', 'user.email', ok=True).strip() else ['-c', 'user.name=Claude Duet', '-c', 'user.email=duet@users.noreply.github.com']


def push_branch(branch):
    if not BRANCH_RE.fullmatch(branch):
        return False, f'{branch} is not a walk branch; refusing to push it'
    ref = f'refs/heads/{branch}'
    try:
        p = subprocess.run(['git', '-C', str(ROOT), 'push', 'origin', f'{ref}:{ref}'], capture_output=True, text=True, timeout=300)
    except subprocess.TimeoutExpired:
        return False, 'the push timed out'
    if p.returncode:
        return False, ((p.stderr or '').strip().splitlines() or ['the push failed'])[-1][:200]
    return True, ''


# ---------------------------------------------------------------- what the registry knows

def grounded_bad(ideas, i, seen=None):
    """Blocks under i (and i itself) that are not axioms and have no parents: the chain stops short of an axiom."""
    seen = set() if seen is None else seen
    bad, todo = [], [atlas.canon(ideas, i)]
    while todo:
        x = todo.pop()
        if x in seen or x not in ideas:
            continue
        seen.add(x)
        r = ideas[x]
        if r['kind'] == 'foundation':
            continue
        ps = atlas.split(r['needs'])
        if not ps:
            bad.append(x)
        todo.extend(atlas.canon(ideas, p) for p in ps)
    return bad


def closure(ideas, i):
    out, todo, seen = [], [atlas.canon(ideas, i)], set()
    while todo:
        x = todo.pop()
        if x in seen or x not in ideas:
            continue
        seen.add(x)
        out.append(x)
        todo.extend(atlas.canon(ideas, p) for p in atlas.split(ideas[x]['needs']))
    return out


def chapter_num(label):
    try:
        return float(label)
    except (TypeError, ValueError):
        return 1000.0


class Walk:
    def __init__(self, root=ROOT):
        self.root = pathlib.Path(root)
        self.ctx = atlas.Ctx(self.root)
        self.ideas = self.ctx.ideas
        self.lc = self.ctx.lc
        self._rank = None

    @property
    def walked(self):
        out = {}
        for p in self.ctx.place:
            if p['by'].startswith('walk'):
                out.setdefault(p['problem_id'], p)
        return out

    def live(self, i):
        return atlas.canon(self.ideas, i)

    def level(self, i):
        return self.ctx.lv[0].get(self.live(i), 0)

    def short(self, i):
        i = self.live(i)
        r = self.ideas[i]
        tag = 'axiom' if r['kind'] == 'foundation' else (f'level {self.level(i)}' if atlas.split(r['needs']) else 'no parents yet')
        return f"{i} {r['name']} [{tag}]"

    def book_line(self):
        rev = {}
        for r in atlas.rows(self.root, 'data/crosswalk-atlas-lc.csv'):
            if r['from_dim'] == 'D09' and r['to_dim'] == 'D01':
                rev.setdefault(r['to_id'], r['from_id'])
        return rev

    def chapter_of_item(self, item):
        c = self.ctx
        if item in c.chapters:
            return item
        if item in c.aprob:
            return c.aprob[item]['chapter']
        head = item.split('.')[0]
        return head if head in c.chapters else None

    def ranks(self):
        """Where each problem belongs in the book's order: the chapter that lists it, else its latest tag, else its old placement."""
        if self._rank is not None:
            return self._rank
        c = self.ctx
        rev = self.book_line()
        idea_chapter = collections.defaultdict(list)
        for l in c.links:
            if l['dim'] == 'D09':
                ch = self.chapter_of_item(l['item_id'])
                if ch:
                    idea_chapter[l['idea_id']].append(chapter_num(ch))
        old = collections.defaultdict(list)
        for p in c.place:
            if not p['by'].startswith('walk') and idea_chapter.get(p['idea_id']):
                old[p['problem_id']].append(min(idea_chapter[p['idea_id']]))
        out = {}
        for pid, r in self.lc.items():
            line = rev.get(pid)
            if line and line in c.aprob:
                out[pid] = chapter_num(c.aprob[line]['chapter'])
                continue
            tags = [TAG_RANK[t] for t in r['tags'].split('; ') if t in TAG_RANK]
            if tags:
                out[pid] = float(max(tags))
            elif old.get(pid):
                out[pid] = min(old[pid])
            else:
                out[pid] = NO_RANK
        self._rank = out
        return out

    def queue(self):
        """The problems still to walk, in order: the first thirty, then by the book's chapter order, with Medium and Hard problems waiting a few chapters behind Easy ones."""
        done = self.walked
        first = {str(n): k for k, n in enumerate(FIRST)}
        rk = self.ranks()
        todo = [r for r in self.lc.values() if r['kind'] == 'algo' and r['id'] not in done]
        def where(r):
            return rk[r['id']] + (DIFF_WAIT.get(r['difficulty'], 15) if rk[r['id']] < NO_RANK else 0)
        return sorted(todo, key=lambda r: (0 if r['id'] in first else 1, first.get(r['id'], 0), where(r), DIFF_RANK.get(r['difficulty'], 4), int(r['id'])))


# ---------------------------------------------------------------- next, find, show, axioms

def used_names(w, ids):
    return ', '.join(w.ideas[w.live(p)]['name'] for p in ids)


def problem_pack(w, r, rev, tagged):
    ctx = w.ctx
    tags = [t for t in r['tags'].split('; ') if t]
    lines = [f"LC {r['id']} · {r['title']} · {r['difficulty']}" + (' · premium: use the title only, never the statement' if r['premium'] == 'yes' else ''),
             '  tags: ' + ('; '.join(tags) if tags else 'none recorded')]
    line = rev.get(r['id'])
    if line and line in ctx.aprob:
        ch = ctx.chapters.get(ctx.aprob[line]['chapter'], {})
        lines.append(f"  the book lists it at {line}, chapter {ctx.aprob[line]['chapter']}: {ch.get('title', '?').split(' — ')[0]}")
    old = [p for p in ctx.place if p['problem_id'] == r['id'] and not p['by'].startswith('walk')]
    if old:
        lines.append('  an earlier, rougher pass put it under (may be wrong): ' + '; '.join(f"{w.short(p['idea_id'])} {p['delta']}" for p in old[:3]))
    show = [i for _, i in search(w, r['title'] + ' ' + ' '.join(tags), floor=0.25)][:6]
    if show:
        lines.append('  blocks with similar words: ' + ' · '.join(w.short(i) for i in show))
    used, near = collections.Counter(), []
    for t in tags:
        for pid in tagged.get(t, []):
            used[w.live(w.walked[pid]['idea_id'])] += 1
            if len(near) < 2 and pid not in [n[0] for n in near]:
                near.append((pid, w.live(w.walked[pid]['idea_id'])))
    if used:
        lines.append('  walked problems with the same tags stand on: ' + ' · '.join(f'{w.short(i)} x{n}' for i, n in used.most_common(3)))
    if near:
        lines.append('  e.g. ' + '; '.join(f"LC {pid} {w.lc[pid]['title']} -> {w.ideas[m]['name']}" for pid, m in near))
    return '\n'.join(lines)


def cmd_next(a):
    w = Walk()
    todo = w.queue()
    if a.lc:
        todo = [w.lc[x] for x in a.lc if x in w.lc]
    if not todo:
        print('STOP the queue is empty: every algorithm problem is walked.')
        return 0
    rev = w.book_line()
    tagged = collections.defaultdict(list)
    for pid in w.walked:
        for t in w.lc.get(pid, {}).get('tags', '').split('; '):
            if t:
                tagged[t].append(pid)
    n = min(a.n, MAX_PROBLEMS)
    print(f'NEXT {min(n, len(todo))} of {len(todo)} problems left to walk. For each, ask what must already exist to solve it. Look blocks up with `find`, '
          f'write the round file (rules and examples: duet/WALK.md), check it with `apply FILE --dry`, then run `apply FILE`.\n')
    for r in todo[:n]:
        print(problem_pack(w, r, rev, tagged) + '\n')
    return 0


def search(w, text, floor=0.0):
    """Blocks that look like the text, best first: words in a block's name count most, words in its meaning less, and a word that
    appears in many names ("number", "array") counts for little. A block that stands on something comes before one that does not."""
    q = atlas.words(text)
    docs = {}
    for i, r in w.ideas.items():
        if r['merged_into']:
            continue
        docs[i] = (atlas.words(r['name']), atlas.words(r['note'] + ' ' + r['glue']) if r['note'] else set(), atlas.words(r['subcategory'] + ' ' + r['category']))
    df = collections.Counter()
    for nw, mw, sw in docs.values():
        df.update(nw | mw | sw)
    n = len(docs) or 1
    idf = {x: math.log((n + 1) / (df[x] + 1)) + 1 for x in q if df[x]}
    if not idf:
        return []
    top = 3 * sum(idf.values())
    out = []
    for i, (nw, mw, sw) in docs.items():
        sc = sum(3 * idf[x] for x in idf if x in nw) + sum(idf[x] for x in idf if x in mw and x not in nw) + sum(0.5 * idf[x] for x in idf if x in sw and x not in nw and x not in mw)
        if not sc:
            continue
        sc /= top
        if nw and set(idf) >= nw:
            sc += 0.1
        if w.ideas[i]['kind'] == 'foundation' or atlas.split(w.ideas[i]['needs']):
            sc += 0.03
        if sc >= floor:
            out.append((sc, i))
    out.sort(key=lambda x: (-x[0], x[1]))
    return out


def cmd_find(a):
    w = Walk()
    show = [i for _, i in search(w, ' '.join(a.words))][:a.top]
    for i in show:
        r = w.ideas[i]
        print(f"{w.short(i)}  built from: {used_names(w, atlas.split(r['needs'])) or '-'}" + (f"\n    means: {r['note']}" if r['note'] and not r['merged_into'] else ''))
    if not show:
        print('nothing close; try other words, then make a new block only if it is really missing')
    return 0


def cmd_show(a):
    w = Walk()
    if a.id not in w.ideas:
        die(f'{a.id} is not a block. Look it up with: python3 -I tools/walk.py find WORDS')
    i = w.live(a.id)
    r = w.ideas[i]
    print(w.short(i) + f"  ({r['kind']}; made in {r['origin'] or '?'})")
    print('  means: ' + (r['note'] or '(not written yet)'))
    ps = atlas.split(r['needs'])
    if ps:
        print('  built from: ' + used_names(w, ps) + (f"\n  glue: {r['glue']}" if r['glue'] else ''))

    def down(x, depth, seen):
        for p in atlas.split(w.ideas[x]['needs']):
            p = w.live(p)
            mark = ' (above)' if p in seen else ''
            print('    ' + '  ' * depth + f"- {w.short(p)}{mark}")
            if p not in seen:
                seen.add(p)
                down(p, depth + 1, seen)
    if ps:
        print('  all the way down:')
        down(i, 0, {i})
    users = [(pid, 'main') for pid, p in w.walked.items() if w.live(p['idea_id']) == i]
    users += [(pid, 'also') for pid, p in w.walked.items() if i in [w.live(x) for x in atlas.split(p['also_needs'])]]
    kids = sorted(j for j, rr in w.ideas.items() if i in [w.live(x) for x in atlas.split(rr['needs'])] and not rr['merged_into'])
    if kids:
        print('  blocks built on it: ' + ', '.join(f"{j} {w.ideas[j]['name']}" for j in kids[:12]) + (f' (and {len(kids) - 12} more)' if len(kids) > 12 else ''))
    if users:
        print('  walked problems that use it: ' + ', '.join(f"LC {pid} {w.lc[pid]['title']} ({how})" for pid, how in sorted(users, key=lambda x: int(x[0]))[:12])
              + (f' (and {len(users) - 12} more)' if len(users) > 12 else ''))
    return 0


def cmd_axioms(a):
    w = Walk()
    ax = sorted(i for i, r in w.ideas.items() if r['kind'] == 'foundation' and not r['merged_into'])
    print(f'{len(ax)} axioms: they depend on nothing. Never make a block that is one of these again.')
    for i in ax:
        print(f"  {i} {w.ideas[i]['name']}: {w.ideas[i]['note']}")
    return 0


# ---------------------------------------------------------------- apply: check a round file, write it all or nothing

def parse(text):
    ops, errs = [], []
    shape = {'BLOCK': (6, 7), 'PROBLEM': (5, 6), 'DECOMPOSE': (3, 3), 'REVISE': (4, 4), 'MEANS': (2, 2), 'KIND': (2, 2), 'RENAME': (3, 3), 'REMEAN': (3, 3)}
    for n, raw in enumerate(text.splitlines(), 1):
        ln = raw.strip()
        if not ln or ln.startswith('#'):
            continue
        m = re.match(r'(BLOCK|PROBLEM|DECOMPOSE|REVISE|MEANS|KIND|RENAME|REMEAN)\s+(.*)$', ln)
        if not m:
            errs.append(f'line {n}: a line must start with BLOCK, PROBLEM, DECOMPOSE, REVISE, MEANS or KIND, not: {ln[:40]}')
            continue
        verb, rest = m.groups()
        f = [x.strip() for x in rest.split('|')]
        lo, hi = shape[verb]
        if not lo <= len(f) <= hi:
            errs.append(f'line {n}: {verb} needs {lo if lo == hi else f"{lo} or {hi}"} fields separated by | but has {len(f)} (a | inside a field is not allowed)')
            continue
        ops.append({'verb': verb, 'f': f, 'n': n})
    return ops, errs


def refs(text):
    return [x for x in re.split(r'[\s,]+', text.strip()) if x]


def check_round(w, text, by, lead=False, redo=False):
    """Returns (errors, plan). The plan holds everything to write; nothing is written here."""
    ops, errs = parse(text)
    ideas = {i: dict(r) for i, r in w.ideas.items()}
    walked = w.walked
    prefix = 'L' if lead else 'W'
    top = max([int(i[3:]) for i in ideas if re.fullmatch(rf'I-{prefix}\d{{4}}', i)] or [0])
    handles = {}
    blocks = [o for o in ops if o['verb'] == 'BLOCK']
    for o in blocks:
        h = o['f'][0]
        if not re.fullmatch(r'new:[a-z0-9]+(-[a-z0-9]+)*', h):
            errs.append(f"line {o['n']}: the handle {h!r} must look like new:carry-add (lowercase letters, digits, dashes)")
        elif h in handles:
            errs.append(f"line {o['n']}: the handle {h} is defined twice")
        else:
            top += 1
            handles[h] = f'I-{prefix}{top:04d}'
    used_handles = set()

    def resolve(x, n, what):
        if x in handles:
            used_handles.add(x)
            return handles[x]
        if x.startswith('new:'):
            errs.append(f'line {n}: {what} {x} has no BLOCK line in this file')
            return None
        if x not in ideas:
            errs.append(f'line {n}: {what} {x} is not a block. Look it up with: python3 -I tools/walk.py find WORDS')
            return None
        return atlas.canon(ideas, x)

    norm_names = {atlas.norm(r['name']): i for i, r in ideas.items() if not r['merged_into']}
    name_words = {i: atlas.words(r['name']) for i, r in ideas.items() if not r['merged_into']}
    title_keys = {atlas.norm(r['title']): pid for pid, r in w.lc.items()}
    new_rows, changed, newfound = {}, {}, 0
    for o in blocks:
        n, (h, name, kind, needs, glue, means, *rest) = o['n'], o['f']
        iid = handles.get(h)
        if iid is None:
            continue
        if not name or len(name) > MAX_NAME:
            errs.append(f'line {n}: the name must be 1 to {MAX_NAME} characters')
        if kind not in KINDS:
            errs.append(f"line {n}: kind {kind!r} is not one of {', '.join(KINDS)}")
        if not means or len(means) > MAX_MEANS:
            errs.append(f'line {n}: say what {name or "it"} means in one sentence of at most {MAX_MEANS} characters (the mental model, not code)')
        if len(glue) > MAX_GLUE:
            errs.append(f'line {n}: the glue is longer than {MAX_GLUE} characters')
        ps = list(dict.fromkeys(x for x in (resolve(t, n, 'parent') for t in refs(needs)) if x))
        if kind == 'foundation':
            newfound += 1
            if refs(needs):
                errs.append(f'line {n}: an axiom depends on nothing. Leave the parents empty, or it is not an axiom: change the kind')
        else:
            if not refs(needs):
                errs.append(f'line {n}: {name}: a block that is not an axiom must say what it is built from (the parents field is empty)')
            if len(ps) >= 2 and not glue:
                errs.append(f'line {n}: {name}: two or more parents need a glue, the one new thing that joins them')
            if len(ps) > MAX_PARENTS:
                errs.append(f'line {n}: {name}: {len(ps)} parents; at most {MAX_PARENTS}. A block built from more is two blocks: make the middle one first')
        key = atlas.norm(name)
        if key in title_keys:
            errs.append(f"line {n}: {name!r} is the title of LC {title_keys[key]}. A block is an idea, not a problem: name what the idea does (\"reverse the digits\", not \"Reverse Integer\")")
        elif key in norm_names:
            errs.append(f"line {n}: {name!r} already exists as {norm_names[key]}. Use it; do not make a second one")
        else:
            distinct = set(refs(rest[0])) if rest else set()
            ww = atlas.words(name)
            for i2, nw in name_words.items():
                inter = len(ww & nw)
                jac = inter / len(ww | nw) if ww | nw else 0
                if ww and nw and i2 not in distinct and (jac >= NEAR or (inter == min(len(ww), len(nw)) >= 2 and jac >= 0.5)):
                    errs.append(f"line {n}: {name!r} is very close to {w.short(i2)}. Use that block, or add its id as the 7th field (distinct) if they really differ")
                    break
        new_rows[iid] = {'idea_id': iid, 'name': name, 'kind': kind if kind in KINDS else 'idea', 'category_no': BLOCK_CATEGORY[0], 'category': BLOCK_CATEGORY[1],
                         'subcategory': 'Axioms' if kind == 'foundation' else 'Blocks', 'origin': 'lead', 'needs': '|'.join(ps), 'glue': glue,
                         'merged_into': '', 'note': means}
        ideas[iid] = dict(new_rows[iid])
        norm_names[key] = iid
        name_words[iid] = atlas.words(name)
    if newfound > MAX_FOUNDATIONS and not lead:
        errs.append(f'{newfound} new axioms in one file; at most {MAX_FOUNDATIONS}. An axiom is rare: most things that feel like one are built on something. Recheck.')
    for o in ops:
        n, f = o['n'], o['f']
        if o['verb'] in ('DECOMPOSE', 'REVISE'):
            iid = resolve(f[0], n, 'block')
            ps = list(dict.fromkeys(x for x in (resolve(t, n, 'parent') for t in refs(f[1])) if x))
            glue = f[2]
            if iid is None:
                continue
            if iid in new_rows:
                errs.append(f'line {n}: {iid} is new in this file; give its parents on its BLOCK line')
                continue
            if ideas[iid]['kind'] == 'foundation':
                errs.append(f'line {n}: {iid} is an axiom, so it has no parents')
            if o['verb'] == 'DECOMPOSE' and atlas.split(w.ideas[iid]['needs']):
                errs.append(f"line {n}: {iid} already has parents ({w.ideas[iid]['needs'].replace('|', ' ')}). To change them use REVISE with the reason")
            if o['verb'] == 'REVISE' and not f[3]:
                errs.append(f'line {n}: REVISE needs the reason in the last field')
            if not ps:
                errs.append(f'line {n}: {iid} needs at least one parent')
            if len(ps) >= 2 and not glue:
                errs.append(f'line {n}: two or more parents need a glue')
            if len(ps) > MAX_PARENTS:
                errs.append(f'line {n}: {len(ps)} parents; at most {MAX_PARENTS}')
            if iid in ps:
                errs.append(f'line {n}: {iid} cannot need itself')
            ideas[iid]['needs'] = '|'.join(ps)
            ideas[iid]['glue'] = glue
            changed[iid] = ('revised: ' + f[3]) if o['verb'] == 'REVISE' else 'parents set'
        elif o['verb'] == 'KIND':
            iid = resolve(f[0], n, 'block')
            if iid is None:
                continue
            if iid in new_rows:
                errs.append(f'line {n}: {iid} is new; its kind is on its BLOCK line')
            elif f[1] not in KINDS or f[1] == 'foundation':
                errs.append(f"line {n}: kind {f[1]!r} must be one of {', '.join(k for k in KINDS if k != 'foundation')} (an axiom is made only by a BLOCK line)")
            elif ideas[iid]['kind'] != 'unknown' and not lead:
                errs.append(f"line {n}: {iid} is already a {ideas[iid]['kind']}. A kind is set once; if it is wrong, say so in /tmp/unsure.txt")
            elif ideas[iid]['kind'] == 'foundation':
                errs.append(f'line {n}: {iid} is an axiom')
            else:
                ideas[iid]['kind'] = f[1]
                changed.setdefault(iid, 'kind set')
        elif o['verb'] in ('RENAME', 'REMEAN'):
            if not lead:
                errs.append(f"line {n}: {o['verb']} is for the lead only. If a name or a meaning is wrong, say so in /tmp/unsure.txt")
                continue
            iid = resolve(f[0], n, 'block')
            if iid is None:
                continue
            if iid in new_rows:
                errs.append(f'line {n}: {iid} is new in this file; correct its BLOCK line instead')
            elif not f[2]:
                errs.append(f"line {n}: {o['verb']} needs the reason in the last field")
            elif o['verb'] == 'REMEAN':
                if not f[1] or len(f[1]) > MAX_MEANS:
                    errs.append(f'line {n}: one sentence of at most {MAX_MEANS} characters')
                else:
                    ideas[iid]['note'] = f[1]
                    changed[iid] = (changed[iid] + '; ' if iid in changed else '') + 'meaning rewritten: ' + f[2]
            else:
                new_name, key = f[1], atlas.norm(f[1])
                if not new_name or len(new_name) > MAX_NAME:
                    errs.append(f'line {n}: a name of 1 to {MAX_NAME} characters')
                elif key in title_keys:
                    errs.append(f'line {n}: {new_name!r} is the title of LC {title_keys[key]}. A block is an idea, not a problem')
                elif norm_names.get(key, iid) != iid:
                    errs.append(f'line {n}: {new_name!r} already exists as {norm_names[key]}')
                else:
                    for k in [k for k, v in norm_names.items() if v == iid]:
                        del norm_names[k]
                    norm_names[key] = iid
                    name_words[iid] = atlas.words(new_name)
                    ideas[iid]['name'] = new_name
                    changed[iid] = (changed[iid] + '; ' if iid in changed else '') + 'renamed: ' + f[2]
        elif o['verb'] == 'MEANS':
            iid = resolve(f[0], n, 'block')
            if iid is None:
                continue
            if iid in new_rows:
                errs.append(f'line {n}: {iid} is new; its meaning is on its BLOCK line')
            elif ideas[iid]['note']:
                errs.append(f"line {n}: {iid} already means: {ideas[iid]['note'][:70]}. A meaning is written once; if it is wrong, say so in /tmp/unsure.txt")
            elif not f[1] or len(f[1]) > MAX_MEANS:
                errs.append(f'line {n}: one sentence of at most {MAX_MEANS} characters')
            else:
                ideas[iid]['note'] = f[1]
                changed.setdefault(iid, 'meaning written')
    _, cyc = atlas.levels(ideas)
    if cyc:
        errs.append(f'this would make a cycle through {cyc[:5]}: a block cannot depend, even far down, on something that is built from it')
    probs = [o for o in ops if o['verb'] == 'PROBLEM']
    if len(probs) > MAX_PROBLEMS:
        errs.append(f'{len(probs)} problems in one file; at most {MAX_PROBLEMS}')
    seen, place, first_use = set(), [], {}
    for o in probs:
        n, (pid, main, delta, also, conf, *note) = o['n'], o['f']
        if pid not in w.lc or w.lc[pid]['kind'] != 'algo':
            errs.append(f'line {n}: LC {pid} is not an algorithm problem in the list')
            continue
        if pid in walked and not redo:
            errs.append(f"line {n}: LC {pid} is already walked (to {walked[pid]['idea_id']})")
        if pid in seen:
            errs.append(f'line {n}: LC {pid} twice in one file')
        seen.add(pid)
        m = resolve(main, n, 'main block')
        al = list(dict.fromkeys(x for x in (resolve(t, n, 'also block') for t in refs(also)) if x))
        if delta not in DELTAS:
            errs.append(f"line {n}: delta {delta!r} is not one of {', '.join(DELTAS)}")
        if conf not in CONF:
            errs.append(f"line {n}: confidence {conf!r} is not one of {', '.join(CONF)}")
        if conf == 'high' and note and note[0].lower().startswith('title only'):
            errs.append(f"line {n}: LC {pid}: a note that says title only cannot be confidence high. Use medium if you reasoned from the title and tags, low if it is a guess")
        if len(al) > MAX_ALSO:
            errs.append(f'line {n}: at most {MAX_ALSO} also-blocks; a problem that needs more is really a new block built from them')
        if m and m in al:
            errs.append(f'line {n}: the main block is also in the also list')
        if m and ideas[m]['kind'] == 'foundation' and w.lc[pid]['difficulty'] != 'Easy':
            errs.append(f"line {n}: LC {pid} is {w.lc[pid]['difficulty']} and is not solved by one axiom. Name the block it is built from, and make that block if it does not exist")
        if m:
            for x in [m] + al:
                first_use.setdefault(x, pid)
            place.append({'problem_id': pid, 'idea_id': m, 'delta': delta, 'also_needs': '|'.join(al), 'confidence': conf, 'by': by})
    if not lead:
        for h in handles:
            if h not in used_handles:
                errs.append(f'{h} is defined but no problem and no other block uses it')
    for x, pid in first_use.items():
        if x in ideas and not ideas[x]['note']:
            errs.append(f"LC {pid}: block {x} {ideas[x]['name']} has no meaning yet. Add a line: MEANS {x} | one sentence on what it means")

    order = {o['f'][0]: k for k, o in enumerate(probs)}
    above = collections.defaultdict(set)
    for j in set(new_rows) | set(changed):
        for p in atlas.split(ideas[j]['needs']):
            above[atlas.canon(ideas, p)].add(j)

    def origin_of(iid):
        """The first problem in this file that needs the block, directly or through a block built on it."""
        seen, todo, found = set(), [iid], []
        while todo:
            x = todo.pop()
            if x in seen:
                continue
            seen.add(x)
            if x in first_use:
                found.append(first_use[x])
            todo.extend(above.get(x, ()))
        return 'walk:LC-' + min(found, key=lambda pid: order.get(pid, 0)) if found else ('walk:LC-' + probs[0]['f'][0] if probs else 'lead')

    for iid, r in new_rows.items():
        r['origin'] = origin_of(iid)
    used = set(first_use) | set(new_rows) | set(changed)
    hard = bool(errs)
    for u in sorted(used):
        if ideas[u]['kind'] == 'unknown':
            errs.append(f"block {u} {ideas[u]['name']} has no kind yet. Add a line: KIND {u} | {'/'.join(k for k in KINDS if k != 'foundation')}  (pick one)")
    bad, seen_g = [], set()
    for u in sorted(used):
        bad.extend(grounded_bad(ideas, u, seen_g))
    if bad and not hard:
        errs.append('these blocks stand on nothing yet. Give each its parents with DECOMPOSE (or make it an axiom if it truly depends on nothing): '
                    + '; '.join(f"{b} {ideas[b]['name']}" for b in bad[:10]) + (f' (and {len(bad) - 10} more)' if len(bad) > 10 else ''))
    stats = {'uses': len(first_use), 'new_used': sum(1 for x in first_use if x in new_rows)}
    return errs, {'ideas': ideas, 'new': new_rows, 'changed': changed, 'place': place, 'handles': handles, 'stats': stats,
                  'redo': {p['problem_id'] for p in place} if redo else set()}


def write_plan(w, plan, by):
    ctx, root = w.ctx, w.root
    rows = list(ctx.ideas.values())
    for i, r in plan['ideas'].items():
        if i in ctx.ideas:
            ctx.ideas[i].update({k: r[k] for k in ('name', 'needs', 'glue', 'note', 'kind')})
    rows += [plan['new'][i] for i in plan['new']]
    atlas.save(root, 'data/ideas.csv', atlas.IDEA_COLS, rows)
    if plan['redo']:
        ctx.place[:] = [p for p in ctx.place if not (p['problem_id'] in plan['redo'] and p['by'].startswith('walk'))]
    have = {(p['problem_id'], p['idea_id']): p for p in ctx.place}
    for p in plan['place']:
        k = (p['problem_id'], p['idea_id'])
        row = {c: p.get(c, '') for c in atlas.PLACE_COLS}
        if k in have:
            have[k].update(row)
        else:
            ctx.place.append(row)
            have[k] = row
    atlas.save(root, 'data/placements.csv', atlas.PLACE_COLS, ctx.place)
    today = datetime.date.today().isoformat()
    led = []
    for i, r in plan['new'].items():
        led.append({'date': today, 'idea_id': i, 'stage': 'skeleton', 'result': 'ok', 'pack_hash': '', 'tokens_est': 0, 'session': by,
                    'note': 'walk: new axiom' if r['kind'] == 'foundation' else 'walk: new block'})
    for i, why in plan['changed'].items():
        if i not in plan['new'] and any(k in why for k in ('parents set', 'revised', 'renamed', 'meaning rewritten')):
            led.append({'date': today, 'idea_id': i, 'stage': 'skeleton', 'result': 'ok', 'pack_hash': '', 'tokens_est': 0, 'session': by, 'note': 'walk: ' + why[:120]})
    if led:
        ctx.ledger.extend(led)
        atlas.save(root, 'data/pipeline.csv', atlas.LEDGER_COLS, ctx.ledger)


FILES = ('data/ideas.csv', 'data/placements.csv', 'data/pipeline.csv')


def round_stamp(branch, lead):
    return ('lead-' + datetime.datetime.now(datetime.timezone.utc).strftime('%Y%m%d')) if lead else branch[len('duet-job-8-'):]


def archive_name(stamp):
    d = ROOT / ROUNDS_DIR
    n = len(list(d.glob(f'{stamp}-r[0-9][0-9].txt'))) + 1 if d.exists() else 1
    return f'{ROUNDS_DIR}/{stamp}-r{n:02d}.txt', n


def cmd_apply(a):
    w = Walk()
    src = pathlib.Path(a.file)
    if not src.exists():
        die(f'{a.file} does not exist')
    branch = current_branch() if not a.no_git else ''
    on_walk = bool(BRANCH_RE.fullmatch(branch))
    if (a.lead or a.redo) and on_walk:
        die('--lead and --redo are for the lead only. A walk session runs `apply FILE` without them.')
    if a.redo and not a.lead:
        die('--redo goes with --lead and is for the lead only.')
    if not a.dry and not a.lead and not on_walk and not a.no_git:
        die(f'You are on {branch or "no branch"}. A walk is written on its own branch: run `python3 -I tools/walk.py start` first.')
    by = 'walk-lead' if a.lead else 'walk'
    errs, plan = check_round(w, src.read_text(encoding='utf8'), by, lead=a.lead, redo=a.redo)
    if errs:
        for e in errs[:14]:
            print('ERROR:', e)
        if len(errs) > 14:
            print(f'... and {len(errs) - 14} more')
        print('Nothing was written. Fix the file and run apply again.')
        return 1
    nb, nf = len(plan['new']), sum(1 for r in plan['new'].values() if r['kind'] == 'foundation')
    npr, nd = len(plan['place']), sum(1 for i in plan['changed'] if i not in plan['new'])
    st = plan['stats']
    reused = f"reused {st['uses'] - st['new_used']} of {st['uses']} blocks used"
    if a.dry:
        print(f'OK (dry run): {npr} problem(s), {nb} new block(s) ({nf} axiom), {nd} block(s) decomposed, revised or given a meaning; {reused}. Nothing was written.')
        return 0
    snap = {rel: (ROOT / rel).read_bytes() for rel in FILES}
    write_plan(w, plan, by)
    w3 = Walk()
    errs2, _ = atlas.integrity(w3.ctx)
    if errs2:
        for rel, data in snap.items():
            (ROOT / rel).write_bytes(data)
        for e in errs2[:6]:
            print('ERROR:', e)
        die('the registry failed its own check after this round, so the round was undone')
    done, total = len(w3.walked), sum(1 for r in w3.lc.values() if r['kind'] == 'algo')
    print(f'DONE  problems walked +{npr} (now {done} of {total}) · new blocks +{nb} ({nf} axiom) · decomposed or given a meaning {nd} · {reused}')
    for i, r in plan['new'].items():
        print(f"  + {i} {r['name']} [{r['kind']}, level {w3.level(i)}] {r['origin']}")
    if a.no_git:
        return 0
    stamp = round_stamp(branch, a.lead)
    rel, n_round = archive_name(stamp)
    (ROOT / rel).parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(src, ROOT / rel)
    if not on_walk:
        print(f'KEPT  the round is saved as {rel}; commit it with the data files')
        return 0
    git('add', '--', *FILES, rel)
    git(*ident(), 'commit', '-q', '-m', f'walk: {npr} problems, {nb} new blocks ({nf} axioms), {nd} decomposed or given a meaning')
    ok, msg = push_branch(branch)
    print('SAVED committed' + (f' and pushed {branch}' if ok else f' (the push did not work: {msg}; it is tried again at finish)'))
    if n_round >= ROUNDS_PER_SESSION:
        print(f'STOP  {n_round} rounds done. Write /tmp/unsure.txt (up to 8 lines: item | what you doubt | why), then run: python3 -I tools/walk.py finish')
    else:
        print(f'LEFT  {len(w3.queue())} problems · round {n_round} of {ROUNDS_PER_SESSION} done')
        print(f'NEXT  python3 -I tools/walk.py next -n {NEXT_N}')
    return 0


# ---------------------------------------------------------------- review (the lead reads a walk branch before folding it)

def rows_at(ref, rel):
    top, prefix = tree()
    p = subprocess.run(['git', '-C', str(top), 'show', f'{ref}:{prefix}{rel}'], capture_output=True, text=True)
    if p.returncode:
        die(f'cannot read {rel} at {ref}: {p.stderr.strip()[:120]}')
    return list(csv.DictReader(io.StringIO(p.stdout)))


def cmd_review(a):
    old_i = {r['idea_id']: r for r in rows_at(a.base, 'data/ideas.csv')}
    new_i = {r['idea_id']: r for r in rows_at(a.head, 'data/ideas.csv')}
    whole = lambda r: tuple(r[c] for c in atlas.PLACE_COLS)
    old_p = {whole(r) for r in rows_at(a.base, 'data/placements.csv')}
    place = [r for r in rows_at(a.head, 'data/placements.csv') if r['by'].startswith('walk') and whole(r) not in old_p]
    lc = {r['id']: r for r in csv.DictReader(open(ROOT / 'data' / 'leetcode-problems.csv', newline='', encoding='utf8'))}
    lvmap, _ = atlas.levels(new_i)
    names = lambda ids: ', '.join(new_i[atlas.canon(new_i, x)]['name'] for x in atlas.split(ids)) or '-'
    fresh = [i for i in new_i if i not in old_i]
    parented = [i for i in new_i if i in old_i and not old_i[i]['needs'] and new_i[i]['needs']]
    revised = [i for i in new_i if i in old_i and old_i[i]['needs'] and old_i[i]['needs'] != new_i[i]['needs']]
    kinded = [i for i in new_i if i in old_i and old_i[i]['kind'] != new_i[i]['kind']]
    near = types.SimpleNamespace(ideas={i: r for i, r in new_i.items() if i not in fresh})
    print(f'REVIEW {a.head} against {a.base}')
    print(f'  problems walked +{len(place)} · new blocks +{len(fresh)} ({sum(1 for i in fresh if new_i[i]["kind"] == "foundation")} axioms) · old ideas given parents {len(parented)} · parents revised {len(revised)} · kinds set {len(kinded)}')
    if fresh:
        print('NEW BLOCKS (judge the names, the parents and the glue; a name close to an existing block is a possible duplicate)')
        for i in fresh:
            r = new_i[i]
            print(f"  {i} {r['name']} [{r['kind']}, layer {lvmap.get(i, 0)}] built from: {names(r['needs'])}" + (f" | glue: {r['glue']}" if r['glue'] else ''))
            print(f"      means: {r['note']}")
            close = [(s, j) for s, j in search(near, r['name'] + ' ' + r['note'], floor=0.45) if j != i][:2]
            if close:
                print('      close to: ' + '; '.join(f"{j} {near.ideas[j]['name']} ({s:.2f})" for s, j in close))
    if parented:
        print('OLD IDEAS GIVEN PARENTS')
        for i in parented:
            r = new_i[i]
            print(f"  {i} {r['name']} [{r['kind']}] built from: {names(r['needs'])}" + (f" | glue: {r['glue']}" if r['glue'] else ''))
    for i in revised:
        print(f"REVISED {i} {new_i[i]['name']}: {names(old_i[i]['needs'])} -> {names(new_i[i]['needs'])}")
    if place:
        by_delta = collections.Counter(r['delta'] for r in place)
        conf = collections.Counter(r['confidence'] for r in place)
        print('PLACEMENTS  ' + ' · '.join(f'{k} {v}' for k, v in sorted(by_delta.items())) + '  |  ' + ' · '.join(f'{k} {v}' for k, v in sorted(conf.items())))
        used = collections.Counter(r['idea_id'] for r in place)
        print('  most used: ' + ' · '.join(f"{new_i[i]['name']} x{n}" for i, n in used.most_common(8)))
        once = [i for i in fresh if used.get(i, 0) + sum(1 for r in place if i in atlas.split(r['also_needs'])) <= 1]
        if once:
            print(f'  new blocks used by only one problem: {len(once)} of {len(fresh)}: ' + ', '.join(new_i[i]['name'] for i in once[:8]))
        low = [r for r in place if r['confidence'] == 'low']
        for r in low[:10]:
            print(f"  LOW LC {r['problem_id']} {lc.get(r['problem_id'], {}).get('title', '?')} -> {new_i[r['idea_id']]['name']} ({r['delta']})")
        hard = [r for r in place if new_i[r['idea_id']]['kind'] == 'foundation' and lc.get(r['problem_id'], {}).get('difficulty') != 'Easy']
        for r in hard:
            print(f"  AXIOM ALONE on a non-Easy problem: LC {r['problem_id']} -> {new_i[r['idea_id']]['name']}")
    return 0


# ---------------------------------------------------------------- status, check, tree

def in_use(w):
    used = set()
    for p in w.walked.values():
        used.add(w.live(p['idea_id']))
        used.update(w.live(x) for x in atlas.split(p['also_needs']))
    clos = set()
    for u in used:
        clos.update(closure(w.ideas, u))
    return used, clos


def cmd_status(a):
    w = Walk()
    lvmap, cyc = w.ctx.lv
    live = [i for i, r in w.ideas.items() if not r['merged_into']]
    algo = [r for r in w.lc.values() if r['kind'] == 'algo']
    print(f"problems walked {len(w.walked)} of {len(algo)} algorithm problems ({len(w.lc) - len(algo)} SQL, JavaScript and shell problems are parked); {len(w.queue())} to go")
    kinds = collections.Counter(w.ideas[i]['kind'] for i in live)
    print(f'blocks {len(live)}: ' + ', '.join(f'{k} {n}' for k, n in sorted(kinds.items())) + (f'; CYCLE {cyc}' if cyc else ''))
    used, clos = in_use(w)
    print(f"blocks the walked problems stand on, with everything under them: {len(clos)}; axioms {sum(1 for i in clos if w.ideas[i]['kind'] == 'foundation')}; "
          f"built {sum(1 for i in clos if atlas.split(w.ideas[i]['needs']))}")
    hist = collections.Counter(lvmap[i] for i in clos)
    print('levels of those blocks: ' + (', '.join(f'{k}:{n}' for k, n in sorted(hist.items())) or 'none yet'))
    bad = sorted(i for i in clos if grounded_bad(w.ideas, i))
    print(f"stand on nothing yet: {len(bad)}" + (' ' + ' '.join(bad[:8]) if bad else ''))
    return 0


def cmd_check(a):
    w = Walk()
    errs, _ = atlas.integrity(w.ctx)
    for pid, p in sorted(w.walked.items(), key=lambda kv: int(kv[0])):
        for i in [p['idea_id']] + atlas.split(p['also_needs']):
            i = w.live(i)
            bad = grounded_bad(w.ideas, i)
            if bad:
                errs.append(f"LC {pid} uses {i} {w.ideas[i]['name']}, which stands on nothing yet ({', '.join(bad[:4])})")
            elif not w.ideas[i]['note']:
                errs.append(f"LC {pid}: block {i} {w.ideas[i]['name']} has no meaning written")
            elif w.ideas[i]['kind'] == 'unknown':
                errs.append(f"LC {pid}: block {i} {w.ideas[i]['name']} has no kind")
    for i, r in w.ideas.items():
        if r['kind'] == 'foundation' and atlas.split(r['needs']):
            errs.append(f"{i} {r['name']} is an axiom but has parents")
    for e in errs[:20]:
        print('ERROR:', e)
    print(f'walk check: {len(w.walked)} walked problems, {len(errs)} error(s)')
    return 1 if errs else 0


def cmd_tree(a):
    w = Walk()
    lvmap, _ = w.ctx.lv
    _, clos = in_use(w)
    clos |= {i for i, r in w.ideas.items() if r['kind'] == 'foundation' and not r['merged_into']}
    by_level = collections.defaultdict(list)
    for i in clos:
        by_level[lvmap[i]].append(i)
    users = collections.Counter()
    for p in w.walked.values():
        users[w.live(p['idea_id'])] += 1
        for x in atlas.split(p['also_needs']):
            users[w.live(x)] += 1
    out = ['# The tree', '', f'{len(clos)} blocks in layers. Layer 0 is the axioms. A block is one layer above its tallest parent.', '']
    for lv in sorted(by_level):
        out.append(f'## Layer {lv} ({len(by_level[lv])})')
        for i in sorted(by_level[lv], key=lambda x: (-users[x], x)):
            r = w.ideas[i]
            parents = used_names(w, atlas.split(r['needs']))
            out.append(f"- **{r['name']}** `{i}` ({r['kind']}; {users[i]} problem(s))" + (f' ← {parents}' if parents else '') + (f": {r['note']}" if r['note'] else ''))
        out.append('')
    text = '\n'.join(out)
    if a.out:
        pathlib.Path(a.out).parent.mkdir(parents=True, exist_ok=True)
        pathlib.Path(a.out).write_text(text, encoding='utf8')
        print(f'wrote {a.out}: {len(clos)} blocks in {len(by_level)} layers')
    else:
        print(text)
    return 0


# ---------------------------------------------------------------- the session: start and finish (Duet)

def board():
    p = ROOT / 'AGENTS.md'
    if not p.exists():
        return '', {}
    m = re.search(r'<!-- BOARD -->\n(.*?)\n<!-- /BOARD -->', p.read_text(encoding='utf8'), re.S)
    if not m:
        return '', {}
    keys = {}
    for ln in m.group(1).splitlines():
        mm = re.match(r'(HOLD|CHAIN|STOP):\s*(.*)$', ln)
        if mm:
            keys[mm.group(1)] = mm.group(2).split()
    return m.group(1).strip(), keys


def board_age_min(text):
    """Minutes since the board's `Updated YYYY-MM-DD HH:MM UTC` stamp, or None when it has no stamp."""
    m = re.search(r'Updated (\d{4}-\d\d-\d\d) (\d\d):(\d\d) UTC', text)
    if not m:
        return None
    then = datetime.datetime.strptime(f'{m.group(1)} {m.group(2)}:{m.group(3)}', '%Y-%m-%d %H:%M').replace(tzinfo=datetime.timezone.utc)
    return (datetime.datetime.now(datetime.timezone.utc) - then).total_seconds() / 60


def lead_is_away(pending):
    """True when the newest unfolded walk branch has waited longer than the lead normally takes to fold it."""
    if not pending:
        return False
    t = git('log', '-1', '--format=%ct', pending[-1], ok=True).strip()
    return bool(t) and (datetime.datetime.now(datetime.timezone.utc).timestamp() - int(t)) / 60 > LEAD_PATIENCE_MIN


def unfolded_walk_branches():
    out = []
    for ref in git('for-each-ref', '--format=%(refname:short)', 'refs/remotes/origin/duet-job-8-*', ok=True).split():
        if not git_ok('merge-base', '--is-ancestor', ref, f'origin/{BASE}'):
            out.append(ref)
    return sorted(out)


def cmd_start(a):
    text, keys = board()
    hold = set(keys.get('HOLD', []))
    age = board_age_min(text)
    if keys.get('STOP') and any(k in ('all', KEY) for k in keys['STOP']):
        die('The owner has stopped the walk (STOP on the board). Do no work. Tell the owner: "the walk is stopped".')
    if (KEY in hold or 'all' in hold) and (age is None or age < HOLD_MAX_MIN):
        die('The walk is on hold by the lead. Do no work. Read the board in AGENTS.md (section 0) and tell the owner: "the walk is on hold".')
    cur = current_branch()
    if BRANCH_RE.fullmatch(cur):
        print(f'The walk is already running on {cur}. Continuing.\n')
    else:
        if cur != BASE:
            die(f'Start from the {BASE} branch. You are on {cur or "no branch"}. Run `git checkout {BASE}` and then start again.')
        if git('status', '--porcelain', '--untracked-files=no', ok=True).strip():
            die(f'The working tree is not clean. Start from a clean checkout of {BASE}.')
        git('fetch', '-q', 'origin', f'+refs/heads/{BASE}:refs/remotes/origin/{BASE}', '+refs/heads/duet-job-8-*:refs/remotes/origin/duet-job-8-*', ok=True)
        pending = unfolded_walk_branches()
        base_ref = f'origin/{BASE}'
        if pending:
            if 'yes' in keys.get('CHAIN', []) or lead_is_away(pending):
                base_ref = pending[-1]
                print(('The lead allows chaining' if 'yes' in keys.get('CHAIN', []) else f'The lead has not folded for over {LEAD_PATIENCE_MIN} minutes, so it is away; the owner said to keep going')
                      + f': this walk continues from {base_ref.split("/", 1)[1]}. Never push {BASE} or main; the lead folds the chain when it is back.\n')
            else:
                die('A walk branch has not been folded in by the lead yet: ' + ', '.join(p.split('/', 1)[1] for p in pending)
                    + '. Wait for the lead (it takes a few minutes), then start again. Two walks at once would give two blocks the same id.')
        if base_ref == f'origin/{BASE}' and not git_ok('merge', '--ff-only', '-q', base_ref):
            die(f'Your local {BASE} has commits that origin/{BASE} does not. Tell the owner; do not push.')
        stamp = datetime.datetime.now(datetime.timezone.utc).strftime('%Y%m%d-%H%M')
        br, k = f'duet-job-8-{stamp}', 1
        while git_ok('rev-parse', '--verify', '-q', f'refs/heads/{br}') or git('ls-remote', '--heads', 'origin', br, ok=True).strip():
            k += 1
            br = f'duet-job-8-{stamp}-r{k}'
        git('checkout', '-q', '-b', br, base_ref)
        if base_ref != f'origin/{BASE}' and not git_ok('merge-base', '--is-ancestor', f'origin/{BASE}', 'HEAD'):
            m = subprocess.run(['git', '-C', str(ROOT), *ident(), 'merge', '--no-ff', '-q', '-m', f'Bring {BASE} into the chain', f'origin/{BASE}'], capture_output=True, text=True)
            if m.returncode:
                git('merge', '--abort', ok=True)
                print(f"Note: the lead's newest changes on {BASE} would not merge into the chain cleanly, so the chain goes on without them. The lead sorts it out at the fold.\n")
            else:
                print(f"The lead's newest changes on {BASE} (tools, board, instructions) were merged into this chain, so you work with the current rules.\n")
        if not Walk().queue():
            git('checkout', '-q', BASE)
            git('branch', '-q', '-D', br, ok=True)
            print('THE WALK IS COMPLETE: every algorithm problem is walked. Do not start another walk. The next job is the road, the story of the tree told one chapter per stop. '
                  f'Run exactly this (it refuses by itself if the board says STOP or HOLD for it):\n\n    cd atlas-2.0 && git checkout {BASE} && git pull --ff-only && python3 -I tools/road.py start\n')
            return 0
        print(f'Branch {br}, made from {base_ref}. You may change only data/ideas.csv, data/placements.csv, data/pipeline.csv, data/walk-rounds/ and your report.\n')
    if text:
        print("BOARD (the lead's orders; they come before anything below)\n" + text + '\n')
    guide = ROOT / 'duet' / 'WALK.md'
    if guide.exists():
        print(guide.read_text(encoding='utf8').strip() + '\n')
    cmd_axioms(argparse.Namespace())
    print()
    cmd_status(argparse.Namespace())
    print()
    return cmd_next(argparse.Namespace(n=NEXT_N, lc=None))


def read_unsure(path):
    p = pathlib.Path(path)
    if not p.exists():
        die(f'Write {path} first: up to 8 lines, each `item | what you chose | why you are unsure`, the judgments you were least sure of. '
            f'If you were sure of everything, write the single word none. Then run finish again.')
    rows = []
    for ln in p.read_text(encoding='utf8').splitlines():
        ln = re.sub(r'[<>`\x00-\x08\x0b-\x1f]', '', ln).strip()
        if not ln or ln.lower() == 'none':
            continue
        cells = [c.strip()[:220] for c in ln.split('|', 2)]
        rows.append(cells + [''] * (3 - len(cells)))
    return rows[:8] + ([['…', f'{len(rows) - 8} more lines were left out', '']] if len(rows) > 8 else [])


def run_py(*cmd):
    p = subprocess.run([sys.executable, '-I', '-B', *cmd], cwd=ROOT, capture_output=True, text=True, timeout=1800)
    return p.returncode, [x for x in (p.stdout + p.stderr).strip().splitlines() if x.strip()][-1:] or ['']


def cmd_finish(a):
    br = current_branch()
    if not BRANCH_RE.fullmatch(br):
        die(f'You are on {br or "no branch"}, not a walk branch.')
    top, prefix = tree()
    unsure = read_unsure(a.unsure)
    base = git('merge-base', 'HEAD', f'origin/{BASE}', ok=True).strip() or git('rev-parse', 'HEAD').strip()
    changed = {}
    for ln in git('diff', '--name-status', '--no-renames', base, ok=True).splitlines():
        st, _, path = ln.partition('\t')
        changed[path] = st
    for path in git('ls-files', '--others', '--exclude-standard', ok=True).split():
        changed[prefix + path] = '?'
    bad = []
    for path, st in changed.items():
        rel = path[len(prefix):] if path.startswith(prefix) else None
        if rel is None:
            bad.append(f'{path}  (outside the Atlas folder)')
        elif st == 'D':
            bad.append(f'{path}  (deleted; a walk never deletes)')
        elif not check_job.allowed(KEY, rel):
            bad.append(f'{path}  (a walk may not change it)')
    if bad:
        die('These paths are not allowed for the walk, so nothing was committed:\n  ' + '\n  '.join(bad[:12])
            + '\nUndo them: `git checkout -- PATH` for a changed file, `rm PATH` for a new one. Then run finish again.')
    rc, gate = run_py('tools/atlas.py', 'gate', '--all')
    if rc:
        die('The gate found errors: ' + gate[0] + '\nRun `python3 -I tools/atlas.py gate --all` to see them, fix them, and run finish again.')
    buf = io.StringIO()
    with contextlib.redirect_stdout(buf):
        wrc = cmd_check(argparse.Namespace())
    wline = buf.getvalue().strip().splitlines()[-1:] or ['']
    if wrc:
        die('Walk check found errors:\n' + buf.getvalue().strip() + '\nFix them and run finish again.')
    w = Walk()
    old_ideas = {r['idea_id'] for r in csv.DictReader(io.StringIO(git('show', f'{base}:{prefix}data/ideas.csv', ok=True)))}
    old_walked = {r['problem_id'] for r in csv.DictReader(io.StringIO(git('show', f'{base}:{prefix}data/placements.csv', ok=True))) if r['by'].startswith('walk')}
    new_blocks = [(i, r) for i, r in w.ideas.items() if i not in old_ideas]
    new_probs = [p for p in w.walked if p not in old_walked]
    stamp = br[len('duet-job-8-'):]
    rel = f'duet/reports/job-8-{stamp}.md'
    lines = [f'# Job 8: the walk ({stamp})', '', f'Run by a Claude Duet task on branch `{br}`, made from `{BASE}` at `{base[:7]}`.', '',
             f"**Result:** {len(new_probs)} problems walked this session ({len(w.walked)} in all); {len(new_blocks)} new blocks "
             f"({sum(1 for _, r in new_blocks if r['kind'] == 'foundation')} axioms).", '', '## Checks', '',
             '- Paths: every changed path is allowed for the walk', f'- Gate: {gate[0]}', f'- Walk check: {wline[0]}', '', '## New blocks', '']
    lines += [f"- `{i}` {r['name']} [{r['kind']}]" + (f" ← {used_names(w, atlas.split(r['needs']))}" if r['needs'] else ' (axiom)') + f": {r['note']}" for i, r in new_blocks] or ['- none']
    lines += ['', '## Least sure of', '']
    if unsure:
        lines += ['| Item | Chosen | Why unsure |', '|---|---|---|'] + ['| ' + ' | '.join(c.replace('|', '/') for c in r) + ' |' for r in unsure]
    else:
        lines.append('None: the session said it was sure of every judgment.')
    lines += ['', '## Next', '', 'The lead reads the new blocks, checks the doubts above, and folds the branch into `atlas-2-0`.']
    rp = ROOT / rel
    rp.parent.mkdir(parents=True, exist_ok=True)
    rp.write_text('\n'.join(lines) + '\n', encoding='utf8')
    left = len(w.queue())
    pend = [b.split('/', 1)[1] for b in unfolded_walk_branches() if b.split('/', 1)[1] != br] + [br]
    status_md.put(ROOT, 'walk', '\n'.join([
        '## The walk', '',
        f'- {len(w.walked)} algorithm problems walked, {left} to go; {len(w.ideas)} ideas in the registry. This session: +{len(new_probs)} problems, +{len(new_blocks)} new blocks.',
        '- ' + ('The walk is COMPLETE: the next job is the road (see the board).' if not left else 'The walk goes on: start again; the tool continues from the newest branch below if the lead has not folded it.'), '',
        '### Branches the lead has not folded yet (oldest first; the newest holds all the ones before it)', ''] + [f'- `{b}`' for b in pend] + ['',
        '### For the lead when it is back', '',
        f'1. Review the newest branch: `python3 -I tools/check_job.py 8 origin/atlas-2-0 origin/{br} --fetch` and `python3 -I tools/walk.py review --head origin/{br}`.',
        '2. Fold it in (`git merge --no-ff`), run `walk.py check` and `atlas.py gate --all`, rebuild the tree page, push `atlas-2-0` by name.',
        '3. The doubts are in the "Least sure of" tables of `duet/reports/job-8-*.md`. Answer them with `REVISE` or `--redo` rounds.']), br)
    git('add', '--', rel, 'duet/STATUS.md', *FILES, ROUNDS_DIR, ok=True)
    if subprocess.run(['git', '-C', str(ROOT), 'diff', '--cached', '--quiet']).returncode:
        git(*ident(), 'commit', '-q', '-m', f'walk: report for {br}')
    ok, msg = push_branch(br)
    print(f"WALK {'DONE' if ok else 'NOT PUSHED'} · {len(new_probs)} problems · {len(new_blocks)} new blocks · {br}"
          + ('' if ok else f'\nThe push failed: {msg}. Run exactly: git push origin refs/heads/{br}:refs/heads/{br}   and if that fails, tell Claude.'))
    print(f'CHECKS paths ok · gate: {gate[0]} · {wline[0]}')
    if left:
        print('NEXT  wait 2 minutes, then start again with python3 -I tools/walk.py start (the board lets you go on without waiting for the lead; if it does not, the tool says so).')
    else:
        print(f'NEXT  THE WALK IS COMPLETE. The next job is the road: cd atlas-2.0 && git checkout {BASE} && git pull --ff-only && python3 -I tools/road.py start')
    return 0 if ok else 1


# ---------------------------------------------------------------- command line

def main(argv=None):
    ap = argparse.ArgumentParser(prog='walk.py', description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sp = ap.add_subparsers(dest='cmd', required=True)
    sp.add_parser('start').set_defaults(fn=cmd_start)
    n = sp.add_parser('next')
    n.add_argument('-n', type=int, default=NEXT_N)
    n.add_argument('--lc', nargs='*')
    n.set_defaults(fn=cmd_next)
    f = sp.add_parser('find')
    f.add_argument('words', nargs='+')
    f.add_argument('--top', type=int, default=8)
    f.set_defaults(fn=cmd_find)
    s = sp.add_parser('show')
    s.add_argument('id')
    s.set_defaults(fn=cmd_show)
    sp.add_parser('axioms').set_defaults(fn=cmd_axioms)
    p = sp.add_parser('apply')
    p.add_argument('file')
    p.add_argument('--dry', action='store_true')
    p.add_argument('--redo', action='store_true', help='walk a problem again (the lead uses this)')
    p.add_argument('--lead', action='store_true', help='the lead writes: ids I-L####, by walk-lead, no cap on axioms')
    p.add_argument('--no-git', action='store_true', help='write the data files only: no branch check, no archive, no commit (tests)')
    p.set_defaults(fn=cmd_apply)
    rv = sp.add_parser('review')
    rv.add_argument('--head', required=True, help='the walk branch, for example origin/duet-job-8-20261215-0408')
    rv.add_argument('--base', default='origin/atlas-2-0')
    rv.set_defaults(fn=cmd_review)
    sp.add_parser('status').set_defaults(fn=cmd_status)
    sp.add_parser('check').set_defaults(fn=cmd_check)
    t = sp.add_parser('tree')
    t.add_argument('--out')
    t.set_defaults(fn=cmd_tree)
    fi = sp.add_parser('finish')
    fi.add_argument('--unsure', default='/tmp/unsure.txt')
    fi.set_defaults(fn=cmd_finish)
    a = ap.parse_args(argv)
    return a.fn(a)


if __name__ == '__main__':
    sys.exit(main())
