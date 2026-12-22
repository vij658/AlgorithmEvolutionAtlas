# V1 · 2026-12-22 10:18 CST
"""awspics.py: the small architecture pictures of chapter 2, one per rung, drawn as inline SVG for the reading edition.

A picture is a tree of boxes (V stacks, H rows, Box groups, Node leaves) and a list of edges between ids. The layout is automatic and
the output is plain SVG with class names; the page's style sheet colours it (light and dark). The pictures illustrate the rows of
data/rungs.csv: a node can name the block it stands for, a tap on it opens that block, and the builder reports every block that a rung
adds and its picture does not show. Nothing here is Atlas data and nothing here is an AWS fact: sizes and counts are the model's.

  python3 -I tools/awspics.py          print, for every rung, the blocks its picture shows and the blocks it leaves out
"""
import html
import sys

esc = html.escape
CW, LH, PX, PY = 6.4, 15, 9, 5      # character width, line height, node padding (x, y)
HG, VG, BP = 22, 28, 9              # gap in a row, gap in a stack (room for an arrow), padding inside a group


class Node:
    def __init__(self, label, kind='app', id=None, block=None, also=(), new=False, w=0):
        self.label, self.kind, self.id, self.block, self.also, self.new, self.fw = label, kind, id, block, tuple(also), new, w


class H:
    def __init__(self, *kids, gap=HG, top=False):
        self.kids, self.gap, self.top = kids, gap, top


class V:
    def __init__(self, *kids, gap=VG):
        self.kids, self.gap = kids, gap


class Box:
    def __init__(self, label, kid, id=None, block=None, also=(), new=False):
        self.label, self.kid, self.id, self.block, self.also, self.new = label, kid, id, block, tuple(also), new


def n(label, kind='app', id=None, block=None, also=(), new=False, w=0):
    return Node(label, kind, id, block, also, new, w)


def size(x):
    if isinstance(x, Node):
        lines = x.label.split('\n')
        return max(max(len(s) for s in lines) * CW + 2 * PX, x.fw, 54), len(lines) * LH + 2 * PY
    if isinstance(x, H):
        s = [size(k) for k in x.kids]
        return sum(a for a, _ in s) + x.gap * (len(s) - 1), max(b for _, b in s)
    if isinstance(x, V):
        s = [size(k) for k in x.kids]
        return max(a for a, _ in s), sum(b for _, b in s) + x.gap * (len(s) - 1)
    w, h = size(x.kid)
    return max(w + 2 * BP, len(x.label) * 6.2 + 18), h + (18 if x.label else BP) + BP


def put(x, left, top, aw, it):
    """Place x inside a slot of width aw that starts at (left, top); a node or group is centred in its slot."""
    w, h = size(x)
    left += (aw - w) / 2
    if isinstance(x, Node):
        it['nodes'].append((x, (left, top, w, h)))
        if x.id:
            it['rect'][x.id] = (left, top, w, h)
    elif isinstance(x, H):
        cx = left
        for k in x.kids:
            kw, kh = size(k)
            put(k, cx, top + (0 if x.top else (h - kh) / 2), kw, it)
            cx += kw + x.gap
    elif isinstance(x, V):
        cy = top
        for k in x.kids:
            kw, kh = size(k)
            put(k, left, cy, w, it)
            cy += kh + x.gap
    else:
        it['boxes'].append((x, (left, top, w, h)))
        if x.id:
            it['rect'][x.id] = (left, top, w, h)
        kw, kh = size(x.kid)
        put(x.kid, left + BP, top + (18 if x.label else BP), w - 2 * BP, it)


def ports(a, b):
    """The two points of an edge from rectangle a to rectangle b: side to side when they do not overlap in x, else top to bottom."""
    ax, ay, aw, ah = a
    bx, by, bw, bh = b
    if bx >= ax + aw - 1:
        return (ax + aw, ay + ah / 2), (bx, by + bh / 2)
    if bx + bw <= ax + 1:
        return (ax, ay + ah / 2), (bx + bw, by + bh / 2)
    if by >= ay:
        return (ax + aw / 2, ay + ah), (bx + bw / 2, by)
    return (ax + aw / 2, ay), (bx + bw / 2, by + bh)


def drawn_blocks(root):
    """Blocks named by a picture: (those named by new nodes and groups, every block named anywhere, [(label, blocks)] for new parts that stand for several blocks)."""
    new, anyb, multi = set(), set(), []

    def walk(x):
        if isinstance(x, Node):
            ids = ([x.block] if x.block else []) + list(x.also)
        elif isinstance(x, Box):
            ids = ([x.block] if x.block else []) + list(x.also)
            walk(x.kid)
        else:
            for k in x.kids:
                walk(k)
            return
        anyb.update(ids)
        if x.new:
            new.update(ids)
            if len(ids) > 1:
                multi.append((x.label.replace('\n', ' '), ids))
    walk(root)
    return new, anyb, multi


def all_labels(root):
    """Every piece of text a picture shows, for the own-words checks."""
    if isinstance(root, Node):
        return [root.label]
    if isinstance(root, Box):
        return [root.label] + all_labels(root.kid)
    return [s for k in root.kids for s in all_labels(k)]


def has_notes(root):
    """True when a picture has a note that stands for a block (an idea with no box of its own)."""
    if isinstance(root, Node):
        return root.kind == 'note' and bool(root.block)
    if isinstance(root, Box):
        return has_notes(root.kid)
    return any(has_notes(k) for k in root.kids)


def svg(rid, root, edges, label, names):
    w, h = size(root)
    it = {'nodes': [], 'boxes': [], 'rect': {}}
    put(root, 0, 0, w, it)
    ox = oy = 5
    out = ['<svg class="pic" viewBox="0 0 %d %d" style="max-width:%dpx" role="img" aria-label="%s">'
           % (round(w + 2 * ox), round(h + 2 * oy), round((w + 2 * ox) * 1.12), esc(label))]
    out.append('<defs><marker id="ah-%s" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="5" markerHeight="5" orient="auto-start-reverse"><path class="pic-ah" d="M0,1 L10,5 L0,9 z"/></marker></defs>' % rid)

    def link(block, inner):
        if not block:
            return inner
        return '<a href="#b-%s"><title>%s</title>%s</a>' % (esc(block), esc('%s · %s' % (block, names.get(block, ''))), inner)
    for bx, (x, y, bw, bh) in it['boxes']:
        inner = '<rect class="pic-b%s" x="%.1f" y="%.1f" width="%.1f" height="%.1f" rx="8"/>' % (' new' if bx.new else '', x + ox, y + oy, bw, bh)
        if bx.label:
            inner += '<text class="pic-bl" x="%.1f" y="%.1f">%s</text>' % (x + ox + 8, y + oy + 12.5, esc(bx.label))
        out.append(link(bx.block, '<g>%s</g>' % inner))
    for e in edges:
        a, b = it['rect'][e[0]], it['rect'][e[1]]
        st = e[2] if len(e) > 2 else '->'
        (x1, y1), (x2, y2) = ports(a, b)
        out.append('<line class="pic-e%s" x1="%.1f" y1="%.1f" x2="%.1f" y2="%.1f" marker-end="url(#ah-%s)"%s/>'
                   % (' dash' if '.' in st else '', x1 + ox, y1 + oy, x2 + ox, y2 + oy, rid, (' marker-start="url(#ah-%s)"' % rid) if st.startswith('<') else ''))
    for nd, (x, y, nw, nh) in it['nodes']:
        lines = nd.label.split('\n')
        inner = '<rect x="%.1f" y="%.1f" width="%.1f" height="%.1f" rx="6"/>' % (x + ox, y + oy, nw, nh)
        inner += '<text text-anchor="middle">%s</text>' % ''.join(
            '<tspan x="%.1f" y="%.1f">%s</tspan>' % (x + ox + nw / 2, y + oy + PY + 11 + i * LH, esc(s)) for i, s in enumerate(lines))
        out.append(link(nd.block, '<g class="pic-n k-%s%s">%s</g>' % (nd.kind, ' new' if nd.new else '', inner)))
    out.append('</svg>')
    return ''.join(out)


# ------------------------------------------------------------------------------------------------ the twelve pictures
# Each function returns (root, edges). A node is new when this rung adds it (thick outline). Kinds: client, edge, app, data, store, cache, queue, ops, note.
# A note is text with no box: an idea (a block) that has no machine of its own. Counts and sizes are the model's, as in data/rungs.csv.

def note(label, block, *also):
    """An idea this rung adds that has no box of its own; a tap on it opens its block."""
    return n(label, 'note', None, block=block, also=also, new=True)


def pic_00():
    root = V(H(n('Client\n(phone or browser)', 'client', 'c'), n('DNS\n(name to address)', 'edge', 'dns', block='B-dns', new=True)),
             Box('One machine', H(
                 n('Database', 'data', 'd', block='B-record-store', new=True, w=100),
                 n('Program', 'app', 'p', block='B-request-response', new=True, w=100,
                   also=('B-serialization-framing', 'B-worker-pool', 'B-thread-coordination', 'B-resource-pool')),
                 n('Photo files\n(own disk)', 'store', 'f', block='B-block-storage', new=True, w=100)), id='m', new=True),
             V(note('Size it on paper first', 'B-sizing'),
               note('Every request says who is calling and what it may do', 'B-identity-permission'),
               note('Every box is metered and billed by use', 'B-metered-bill'), gap=0))
    return root, [('c', 'dns', '<..>'), ('c', 'p'), ('p', 'd', '<->'), ('p', 'f', '<->')]


def pic_01():
    root = V(n('Client', 'client', 'c'),
             n('Program machine', 'app', 'p'),
             H(Box('Private network: no public address', V(
                 n('Database machine', 'data', 'd', block='B-network-boundary', new=True),
                 n('Backups\n(restores tested)', 'store', 'bk', block='B-backup-restore', new=True)), id='pn', new=True,
                 also=('B-least-privilege', 'B-encryption-keys')),
               n('Object store\n(photos)', 'store', 'o', block='B-object-storage', also=('B-content-dedup',), new=True)))
    return root, [('c', 'p'), ('p', 'pn'), ('p', 'o'), ('d', 'bk')]


def pic_02():
    root = H(V(n('Client', 'client', 'c'),
               Box('One zone', V(
                   n('Balancer\n(health checks)', 'edge', 'lb', block='B-load-balancer', also=('B-health-check',), new=True),
                   Box('Stateless fleet, autoscaled', H(
                       n('Program', 'app', 'a1'), n('Program', 'app', 'a2'), n('Program', 'app', 'a3')),
                       id='fl', block='B-stateless-fleet', also=('B-autoscaling',), new=True),
                   V(H(n('Database\nprimary', 'data', 'd', w=92), n('Standby\ncopy', 'data', 's', new=True, w=92)),
                     note('Writes say "only if nothing changed"', 'B-conditional-write'), gap=4)), id='z')),
             n('Object store\n(photos)', 'store', 'o'))
    return root, [('c', 'lb'), ('lb', 'fl'), ('fl', 'd'), ('d', 's', '<..>'), ('fl', 'o')]


def pic_03():
    root = V(n('Client', 'client', 'c'),
             H(V(n('Edge cache\n(photos)', 'edge', 'e', block='B-edge-cache', new=True),
                 n('Object store', 'store', 'o')),
               V(n('Balancer', 'edge', 'lb'),
                 Box('One zone', V(
                     H(n('Program', 'app', 'a1'), n('Program', 'app', 'a2'), n('Program', 'app', 'a3')),
                     n('Cache\n(hot rows, sessions)', 'cache', 'ca', block='B-cache-aside', new=True,
                       also=('B-eviction-ttl', 'B-stampede-guard', 'B-session-state')),
                     V(H(n('Database\nprimary', 'data', 'd', w=76),
                         n('Read\nreplica', 'data', 'r1', block='B-read-replica', new=True, w=76),
                         n('Read\nreplica', 'data', 'r2', new=True, w=76)),
                       note('Writes: through the cache,\naround it, or back later', 'B-write-policy'), gap=4)), id='z')), top=True))
    return root, [('c', 'e'), ('c', 'lb'), ('e', 'o'), ('lb', 'z'), ('a2', 'ca'), ('ca', 'd'), ('d', 'r1', '<..>'), ('d', 'r2', '<..>')]


def pic_04():
    row = H(Box('Zone 1', n('Program', 'app', 'a1', w=92), id='z1', new=True, block='B-zone-spread', also=('B-multi-az-service',)),
            Box('Zone 2', V(n('Program', 'app', 'a2', w=92), n('Database\nprimary', 'data', 'd2', w=92)), id='z2', new=True),
            Box('Zone 3', V(n('Program', 'app', 'a3', w=92), n('Database\nstandby', 'data', 'd3', w=92)), id='z3', new=True), top=True)
    root = V(n('Client', 'client', 'c'),
             n('Balancer\n(spans the zones)', 'edge', 'lb', w=size(row)[0]),
             row,
             V(note('Room left to lose any one zone', 'B-capacity-floor', 'B-static-stability'),
               note('Targets: how long to recover,\nhow much data we may lose', 'B-recovery-objectives'), gap=0))
    return root, [('c', 'lb'), ('lb', 'z1'), ('lb', 'z2'), ('lb', 'z3'), ('a2', 'd2'), ('a3', 'd3'), ('d2', 'd3', '<..>')]


def pic_05():
    def shard(label, first=False):
        i = label.split()[-1]
        return Box(label, V(n('Primary +\nstandby', 'data', 'p' + i, w=92),
                            n('Index', 'data', 'x' + i, w=92, block='B-secondary-index' if first else None, new=first), gap=8),
                   id='s' + i, new=True, block='B-hash-partition' if first else None,
                   also=('B-range-partition', 'B-consistent-hashing') if first else ())
    row = H(shard('Shard 1', True), shard('Shard 2'), shard('Shard N'))
    root = V(H(n('Client', 'client', 'c', w=110), n('Shard map\n(user to shard)', 'data', 'sm', block='B-shard-map', new=True, w=130), gap=40),
             n('Program servers (behind the balancer)', 'app', 'pr', w=size(row)[0]),
             row,
             note('A feed load asks every shard', 'B-scatter-gather', 'B-unique-ids', 'B-hot-key-split'))
    return root, [('c', 'pr'), ('sm', 'pr', '<..>'), ('pr', 's1'), ('pr', 's2'), ('pr', 'sN')]


def pic_06():
    root = V(n('Client', 'client', 'c'),
             n('Program servers', 'app', 'pr'),
             H(n('Notes shards\n(write path)', 'data', 'ns'),
               n('Queue', 'queue', 'q', block='B-queue', new=True,
                 also=('B-pub-sub', 'B-idempotent-consumer', 'B-dead-letter', 'B-backpressure', 'B-append-only-log', 'B-ordering-keys', 'B-change-stream', 'B-delayed-work')),
               n('Workers\n(fan-out)', 'app', 'w', block='B-fan-out-write', new=True, also=('B-fan-out-read',)),
               n('Feed shards\n(precomputed)', 'data', 'fs', new=True)))
    return root, [('c', 'pr'), ('pr', 'ns'), ('ns', 'q'), ('q', 'w'), ('w', 'fs'), ('pr', 'fs')]


def pic_07():
    root = V(n('Client', 'client', 'c'),
             n('Program server', 'app', 'pr'),
             Box('Every call to a store is guarded', H(
                 n('Deadline', 'ops', 'g1', block='B-timeout', new=True, w=74),
                 n('Retry,\nwith jitter', 'ops', 'g2', block='B-retry-jitter', new=True, w=74),
                 n('Circuit\nbreaker', 'ops', 'g3', block='B-circuit-breaker', new=True, w=74),
                 n('Bulkhead', 'ops', 'g4', block='B-bulkhead', new=True, w=74)), id='gd', new=True),
             H(n('Store 1', 'data', 's1', w=70), n('Store 2', 'data', 's2', w=70), n('...', 'note', 'dots', w=40), n('Store 8', 'data', 's8', w=70)),
             note('Shed load when full; throttle each caller', 'B-load-shedding', 'B-quota-throttle'))
    return root, [('c', 'pr'), ('pr', 'gd'), ('gd', 's1'), ('gd', 's2'), ('gd', 's8')]


def pic_08():
    def shard(i):
        return Box('Shard %d' % i, V(n('Leader', 'data', 'l%d' % i, w=100, new=True, block='B-replicated-log' if i == 1 else None),
                                    H(n('Follower', 'data', 'f%da' % i, w=70), n('Follower', 'data', 'f%db' % i, w=70))), id='s%d' % i)
    row = H(shard(1), shard(2))
    root = V(n('Program servers', 'app', 'pr', w=size(row)[0]),
             row,
             n('Coordination service\n(a quorum agrees who leads)', 'edge', 'cs', block='B-leader-election', new=True,
               also=('B-lease-fencing', 'B-quorum-store')),
             H(n('Outbox to queue', 'queue', 'ob', block='B-outbox', new=True),
               n('Saga\n(steps with undo)', 'ops', 'sa', block='B-saga', new=True),
               n('Commit across\nshards', 'ops', 'ac', block='B-atomic-commit', new=True)))
    return root, [('pr', 's1'), ('pr', 's2'), ('cs', 's1', '..>'), ('cs', 's2', '..>'), ('l1', 'f1a'), ('l1', 'f1b'), ('l2', 'f2a'), ('l2', 'f2b')]


def pic_09():
    def cell(i, label):
        return Box(label, V(n('Notes\nservice', 'app', 'a%d' % i, w=84), n('Feed\nservice', 'app', 'b%d' % i, w=84), n('Data', 'data', 'd%d' % i, w=84), gap=8),
                   id='c%d' % i, new=True, block='B-cell' if i == 1 else None, also=('B-tenant-isolation',) if i == 1 else ())
    root = V(n('Client', 'client', 'c'),
             n('Cell router\n(user to cell)', 'edge', 'rt'),
             H(cell(1, 'Cell 1: 10% of users'), cell(2, 'Cell 2'), n('... 10 cells\nin all', 'note', 'more')),
             H(n('Three signals,\nalarms, error budget', 'ops', 'ob', block='B-three-signals', also=('B-alarm', 'B-slo-error-budget'), new=True),
               n('Safe deploy: one\ncell at a time', 'ops', 'sd', block='B-safe-deploy', also=('B-infra-as-code',), new=True)))
    return root, [('c', 'rt'), ('rt', 'c1'), ('rt', 'c2')]


def pic_10():
    def region(i, label):
        return Box(label, V(n('Cells\n(rung 9)', 'app', 'a%d' % i, w=100), n('Data', 'data', 'd%d' % i, w=100), gap=10), id='r%d' % i, new=True,
                   block='B-multi-region' if i == 1 else None)
    root = V(n('Client', 'client', 'c'),
             n('Global routing\n(nearest healthy Region)', 'edge', 'gr', block='B-global-routing', new=True),
             H(region(1, 'Region A'), region(2, 'Region B')),
             V(n('8,000 km away: at least 80 ms\nthere and back', 'note'),
               note('Standby or active pair?\nA row of the recovery ladder', 'B-recovery-ladder'),
               note('If both Regions take writes,\na rule picks the winner', 'B-conflict-resolution'), gap=0))
    return root, [('c', 'gr'), ('gr', 'r1'), ('gr', 'r2'), ('d1', 'd2', '<..>')]


def pic_11():
    root = V(H(n('Objectives\n(targets, error budget)', 'ops', 'ob', block='B-slo-error-budget'),
               n('Capacity plan\nand quotas', 'ops', 'cp', block='B-capacity-planning', new=True)),
             n('The whole system\n(rungs 0 to 10)', 'app', 'sys'),
             H(n('Cost view\n(price x quantity)', 'ops', 'cv', block='B-cost-levers', new=True),
               n('Game days\n(break it on purpose)', 'ops', 'gd', block='B-game-day', new=True)))
    return root, [('ob', 'sys', '..>'), ('cp', 'sys', '..>'), ('cv', 'sys', '..>'), ('gd', 'sys', '..>')]


PICS = {'AR-%02d' % i: globals()['pic_%02d' % i] for i in range(12)}


def picture(rid, title, adds, names):
    """A dict {svg, shown, left, stray, multi, notes, labels} or None: the picture, the added blocks it shows, the added blocks it leaves out, the blocks it
    tags that this rung does not add, the parts that stand for several blocks as (label, [blocks]) and whether it has notes (ideas without a box) and the text it shows."""
    fn = PICS.get(rid)
    if not fn:
        return None
    root, edges = fn()
    new, anyb, multi = drawn_blocks(root)
    adds = list(adds)
    shown = [b for b in adds if b in new]
    left = [b for b in adds if b not in new]
    stray = sorted(b for b in new if b not in adds)
    bad = sorted(b for b in anyb if b not in names)
    if bad:
        raise ValueError('%s: the picture names blocks that do not exist: %s' % (rid, ', '.join(bad)))
    return {'svg': svg(rid, root, edges, '%s %s' % (rid, title), names), 'shown': shown, 'left': left, 'stray': stray, 'multi': multi, 'notes': has_notes(root), 'labels': all_labels(root)}


def main():
    sys.path.insert(0, __file__.rsplit('/', 1)[0])
    import awsdata as d
    names = {b['block_id']: b['name'] for b in d.load('blocks.csv')}
    for r in d.load('rungs.csv'):
        res = picture(r['rung_id'], r['name'], d.split_list(r['adds']), names)
        if res:
            shown, left, stray = res['shown'], res['left'], res['stray']
            print('%s  shown %d of %d%s%s' % (r['rung_id'], len(shown), len(shown) + len(left),
                                              ('  left out: ' + ' '.join(x[2:] for x in left)) if left else '',
                                              ('  NOT ADDED HERE: ' + ' '.join(stray)) if stray else ''))
    return 0


if __name__ == '__main__':
    sys.exit(main())
