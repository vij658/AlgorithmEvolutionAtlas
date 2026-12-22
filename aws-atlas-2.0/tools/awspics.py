# V2 · 2026-12-22 10:22 CST
"""awspics.py: the small architecture pictures of chapter 2, one per rung and one per architecture type, drawn as inline SVG for the reading edition.

A picture is a tree of boxes (V stacks, H rows, Box groups, Node leaves) and a list of edges between ids. The layout is automatic and
the output is plain SVG with class names; the page's style sheet colours it (light and dark). The pictures illustrate the rows of
data/rungs.csv: a node can name the block it stands for, a tap on it opens that block, and the builder reports every block that a rung
adds and its picture does not show. Nothing here is Atlas data and nothing here is an AWS fact: sizes and counts are the model's.

  python3 -I tools/awspics.py          print, for every rung, the blocks its picture shows and the blocks it leaves out, then one line per architecture type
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


# ------------------------------------------------------------------------------------------------ the 24 architecture types
# A type picture shows the shape of the design; the thick outline marks the part that defines the type. A tag may name only a block the type lists
# in data/families.csv. Counts such as "3 copies" are examples, not data.

def fam_01():
    root = V(n('Client', 'client', 'c'),
             Box('One machine', H(n('Database', 'data', 'd', block='B-record-store', w=96),
                                  n('Program', 'app', 'p', block='B-request-response', w=96),
                                  n('Files', 'store', 'f', block='B-block-storage', w=96)), id='m', new=True),
             note('The client finds the machine by name', 'B-dns'))
    return root, [('c', 'p'), ('p', 'd', '<->'), ('p', 'f', '<->')]


def fam_02():
    root = V(n('Client', 'client', 'c'),
             n('Program machine', 'app', 'p'),
             H(Box('Private: only the program reaches it', V(
                 n('Database machine', 'data', 'd', block='B-network-boundary'),
                 n('Backups', 'store', 'bk', block='B-backup-restore'), gap=18), id='pn', new=True),
               n('Object store\n(photos)', 'store', 'o', block='B-object-storage')))
    return root, [('c', 'p'), ('p', 'pn'), ('p', 'o'), ('d', 'bk')]


def fam_03():
    root = V(n('Client', 'client', 'c'),
             n('Balancer', 'edge', 'lb', block='B-load-balancer'),
             Box('Identical servers, nothing kept between requests', H(
                 n('Program', 'app', 'a1'), n('Program', 'app', 'a2'), n('Program', 'app', 'a3')), id='fl', new=True, block='B-stateless-fleet'),
             H(n('Database', 'data', 'd', w=90), n('Standby', 'data', 's', w=90)))
    return root, [('c', 'lb'), ('lb', 'fl'), ('fl', 'd'), ('d', 's', '<..>')]


def fam_04():
    root = V(n('Program servers', 'app', 'pr', w=324),
             H(n('Cache\n(repeat reads)', 'cache', 'ca', block='B-cache-aside', new=True, w=96),
               n('Replicas\n(other reads)', 'data', 'r', block='B-read-replica', new=True, w=96),
               n('Primary\n(all writes)', 'data', 'p', w=96)))
    return root, [('pr', 'ca'), ('pr', 'r'), ('pr', 'p'), ('p', 'r', '..>')]


def fam_05():
    root = V(H(n('Client', 'client', 'c1', w=80), n('Client', 'client', 'c2', w=80), n('Client', 'client', 'c3', w=80)),
             H(n('Edge cache', 'edge', 'e1', block='B-edge-cache', new=True, w=80), n('Edge cache', 'edge', 'e2', new=True, w=80),
               n('Edge cache', 'edge', 'e3', new=True, w=80)),
             n('Origin: program and object store', 'app', 'o', block='B-object-storage', w=250),
             V(n('Caches near the users keep the popular bytes;', 'note'), n('the origin serves only what is missing', 'note'), gap=0))
    return root, [('c1', 'e1'), ('c2', 'e2'), ('c3', 'e3'), ('e1', 'o', '..>'), ('e2', 'o', '..>'), ('e3', 'o', '..>')]


def fam_06():
    def zone(i):
        return Box('Zone %d' % i, V(n('Program', 'app', 'a%d' % i, w=92), n('Database copy', 'data', 'd%d' % i, w=92), gap=8), id='z%d' % i, new=True,
                   block='B-zone-spread' if i == 1 else None)
    row = H(zone(1), zone(2), zone(3))
    root = V(n('Balancer (spans the zones)', 'edge', 'lb', w=size(row)[0]), row,
             note('Spare room in each zone: any one can be lost', 'B-capacity-floor'))
    return root, [('lb', 'z1'), ('lb', 'z2'), ('lb', 'z3')]


def fam_07():
    def shard(i):
        return Box('Shard %s' % i, n('Rows by key', 'data', 'r' + i, w=92), id='s' + i, new=True)
    row = H(shard('1'), shard('2'), shard('N'))
    root = V(n('Shard map\n(key to shard)', 'data', 'sm', block='B-shard-map', w=130),
             n('Program servers', 'app', 'pr', w=size(row)[0]), row,
             note('A function of the key (hash or range) places each row;\nshards share nothing', 'B-hash-partition'))
    return root, [('sm', 'pr', '<..>'), ('pr', 's1'), ('pr', 's2'), ('pr', 'sN')]


def fam_08():
    def cell(i):
        return Box('Cell %s' % i, V(n('Whole\nstack', 'app', 'a' + i, w=84), n('Own data', 'data', 'd' + i, w=84), gap=8), id='c' + i, new=True,
                   block='B-cell' if i == '1' else None)
    row = H(cell('1'), cell('2'), cell('N'))
    root = V(n('Client', 'client', 'c'), n('Thin router (user to cell)', 'edge', 'rt', block='B-shard-map', w=size(row)[0]), row,
             note('Each cell serves a fixed slice of the users', 'B-tenant-isolation'))
    return root, [('c', 'rt'), ('rt', 'c1'), ('rt', 'c2'), ('rt', 'cN')]


def fam_09():
    root = V(n('Global routing', 'edge', 'gr', block='B-global-routing'),
             H(Box('Region A: production', V(n('Full stack', 'app', 'a1', w=130), n('Data', 'data', 'd1', w=130), gap=10), id='r1'),
               Box('Region B: standby', V(n('Nothing, a small core,\nor a scaled-down copy', 'app', 'a2', w=150), n('Copy of the data', 'data', 'd2', w=150), gap=10),
                   id='r2', new=True, block='B-recovery-ladder')),
             note('Which standby: set by the budget and the recovery targets', 'B-recovery-objectives'))
    return root, [('gr', 'r1'), ('gr', 'r2', '..>'), ('d1', 'd2', '..>')]


def fam_10():
    def region(i, label):
        return Box(label, V(n('Cells', 'app', 'a%d' % i, w=100), n('Writable data', 'data', 'd%d' % i, w=100), gap=10), id='r%d' % i, new=True,
                   block='B-multi-region' if i == 1 else None)
    root = V(n('Client', 'client', 'c'),
             n('Global routing\n(nearest healthy Region)', 'edge', 'gr', block='B-global-routing'),
             H(region(1, 'Region A'), region(2, 'Region B')),
             note('If both take writes, a rule settles what clashed', 'B-conflict-resolution'))
    return root, [('c', 'gr'), ('gr', 'r1'), ('gr', 'r2'), ('d1', 'd2', '<..>')]


def fam_11():
    root = V(Box('One program, built and released as a unit', H(
                 n('Feed', 'app', 'm1', w=70), n('Posts', 'app', 'm2', w=70), n('Follows', 'app', 'm3', w=70), n('Photos', 'app', 'm4', w=70), gap=10),
                 id='pg', new=True, block='B-request-response', also=('B-worker-pool',)),
             n('Database', 'data', 'd', w=110),
             note('The parts are modules inside the one program', 'B-thread-coordination'))
    return root, [('pg', 'd')]


def fam_12():
    def svc(i, label):
        return Box(label, V(n('Program', 'app', 'a' + i, w=84), n('Own data', 'data', 'd' + i, w=84), gap=8), id='s' + i, new=True)
    root = V(n('Client', 'client', 'c'),
             H(svc('1', 'Posts team'), svc('2', 'Feed team'), svc('3', 'Follows team'), gap=34),
             note('Calls cross the network: deadlines, retries, breakers', 'B-timeout', 'B-retry-jitter', 'B-circuit-breaker'))
    return root, [('c', 's2'), ('s1', 's2'), ('s2', 's3')]


def fam_13():
    root = V(n('Client', 'client', 'c'),
             n('Managed gateway', 'edge', 'gw'),
             Box('Short functions, scaled by the provider', H(
                 n('Function', 'app', 'f1', w=70), n('Function', 'app', 'f2', w=70), n('Function', 'app', 'f3', w=70)), id='fn', new=True, block='B-stateless-fleet'),
             H(n('Managed queue', 'queue', 'q', block='B-queue', w=110), n('Managed store', 'data', 's', w=110)),
             note('Billed by use; every service has quotas', 'B-metered-bill', 'B-quota-throttle'))
    return root, [('c', 'gw'), ('gw', 'fn'), ('fn', 'q'), ('fn', 's')]


def fam_14():
    root = V(n('Caller\n(waits for the reply)', 'client', 'a'),
             n('Callee', 'app', 'b', block='B-request-response', new=True),
             note('The request goes down, the reply comes back up;\nboth sides agree a message format and a deadline', 'B-serialization-framing', 'B-timeout'))
    return root, [('a', 'b', '<->')]


def fam_15():
    workers = H(n('Worker', 'app', 'w1'), n('Worker', 'app', 'w2'), n('Worker', 'app', 'w3'))
    root = V(n('Asker', 'client', 'a'),
             n('Queue', 'queue', 'q', block='B-queue', new=True, w=size(workers)[0]),
             workers,
             note('Workers take items at their own pace and can be added\nwithout the asker knowing; a full queue pushes back', 'B-backpressure'))
    return root, [('a', 'q'), ('q', 'w1'), ('q', 'w2'), ('q', 'w3')]


def fam_16():
    subs = H(n('Subscriber\n(own copy)', 'app', 's1', w=88), n('Subscriber\n(own copy)', 'app', 's2', w=88), n('Subscriber\n(own copy)', 'app', 's3', w=88))
    root = V(n('Publisher', 'client', 'p'),
             n('Topic', 'queue', 't', block='B-pub-sub', new=True, w=size(subs)[0]),
             subs,
             note('Each subscriber handles its copy in its own time', 'B-queue'))
    return root, [('p', 't'), ('t', 's1'), ('t', 's2'), ('t', 's3')]


def fam_17():
    readers = H(n('Search index', 'data', 'r1', w=96), n('Cache', 'cache', 'r2', w=96), n('Report', 'data', 'r3', w=96))
    root = V(n('Writers', 'client', 'w'),
             n('Log: every change appended in order', 'queue', 'l', block='B-append-only-log', new=True, w=size(readers)[0]),
             readers,
             note('Replay the log to build, or rebuild, any of them', 'B-change-stream', 'B-ordering-keys'))
    return root, [('w', 'l'), ('l', 'r1', '..>'), ('l', 'r2', '..>'), ('l', 'r3', '..>')]


def fam_18():
    root = V(n('Client', 'client', 'c'),
             H(n('Write model\n(takes writes)', 'data', 'wm', block='B-fan-out-write', w=110), n('Queue', 'queue', 'q', block='B-queue', w=70),
               n('Read model\n(answers reads)', 'data', 'rm', block='B-fan-out-read', new=True, w=110)))
    return root, [('c', 'wm'), ('c', 'rm'), ('wm', 'q'), ('q', 'rm')]


def fam_19():
    root = V(Box('Batch: a fixed set in, a result out', H(
                 n('Fixed set', 'store', 'b1', w=80), n('Job', 'app', 'b2', w=60, block='B-dependency-order'), n('Result', 'data', 'b3', w=80)), id='bt', new=True),
             Box('Stream: an endless flow in small windows', H(
                 n('Endless flow', 'queue', 's1', block='B-append-only-log', w=90), n('Windows,\nrunning totals', 'app', 's2', w=100),
                 n('Live result', 'data', 's3', w=90)), id='st', new=True, block='B-queue'), gap=10)
    return root, [('b1', 'b2'), ('b2', 'b3'), ('s1', 's2'), ('s2', 's3')]


def fam_20():
    followers = H(n('Follower\n(reads)', 'data', 'f1', block='B-read-replica', w=96), n('Follower\n(reads)', 'data', 'f2', w=96))
    root = V(n('Clients', 'client', 'c'),
             n('Leader\n(takes every write)', 'data', 'l', block='B-leader-election', new=True, w=130),
             followers,
             note('Writes reach the followers in order;\na follower takes over if the leader is lost', 'B-lease-fencing'))
    return root, [('c', 'l'), ('l', 'f1', '..>'), ('l', 'f2', '..>')]


def fam_21():
    root = V(n('Client', 'client', 'c'),
             H(n('Node A', 'data', 'a', w=80), n('Node B', 'data', 'b', w=80), n('Node C', 'data', 'cn', w=80)),
             note('Example: 3 copies; a write waits for 2, a read asks 2.\n2 + 2 is more than 3, so a read meets the latest write', 'B-quorum-store'))
    return root, [('c', 'a'), ('c', 'b'), ('c', 'cn')]


def fam_22():
    followers = H(n('Node 2', 'data', 'f2', w=64), n('Node 3', 'data', 'f3', w=64), n('Node 4', 'data', 'f4', w=64), n('Node 5', 'data', 'f5', w=64))
    root = V(n('Node 1: leader', 'data', 'l', block='B-leader-election', new=True, w=130),
             followers,
             note('An odd number of nodes (here 5); a majority (3)\nagrees on each log entry; every node applies\nthe log in the same order', 'B-replicated-log', 'B-lease-fencing'))
    return root, [('l', 'f2'), ('l', 'f3'), ('l', 'f4'), ('l', 'f5')]


def fam_23():
    def site(i, label):
        return Box(label, V(n('Program', 'app', 'a' + i, w=84), n('Data', 'data', 'd' + i, w=84), gap=8), id='s' + i, new=True)
    root = V(H(site('1', 'Site A'), site('2', 'Site B'), gap=70),
             note('Each site takes writes and changes flow both ways;\na rule or a data type merges what clashed', 'B-conflict-resolution', 'B-versioned-store'))
    return root, [('d1', 'd2', '<..>')]


def fam_24():
    root = V(H(n('Peer', 'app', 'p1', w=64), n('Peer', 'app', 'p2', w=64), n('Peer', 'app', 'p3', w=64), gap=34),
             H(n('Peer', 'app', 'p4', w=64), n('Peer', 'app', 'p5', w=64), gap=70),
             note('Each peer is client and server and holds\npieces of the data; a shared structure\ntells who holds what', 'B-consistent-hashing', 'B-hash-partition'))
    return root, [('p1', 'p2', '<->'), ('p2', 'p3', '<->'), ('p1', 'p4', '<->'), ('p2', 'p4', '<->'), ('p2', 'p5', '<->'), ('p3', 'p5', '<->'), ('p4', 'p5', '<->')]


TYPES = {'AF-%02d' % i: globals()['fam_%02d' % i] for i in range(1, 25)}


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


def type_picture(fid, title, blocks, names):
    """A dict {svg, stray, notes, labels} or None: the picture of an architecture type, the blocks it tags that the type does not list, whether it has
    notes (ideas without a box) and the text it shows."""
    fn = TYPES.get(fid)
    if not fn:
        return None
    root, edges = fn()
    _, anyb, _ = drawn_blocks(root)
    bad = sorted(b for b in anyb if b not in names)
    if bad:
        raise ValueError('%s: the picture names blocks that do not exist: %s' % (fid, ', '.join(bad)))
    return {'svg': svg(fid, root, edges, '%s %s' % (fid, title), names), 'stray': sorted(b for b in anyb if b not in blocks),
            'notes': has_notes(root), 'labels': all_labels(root)}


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
    for f in d.load('families.csv'):
        res = type_picture(f['family_id'], f['name'], d.split_list(f['blocks']), names)
        print('%s  %s%s' % (f['family_id'], 'picture' if res else 'NO PICTURE',
                            ('  NOT LISTED BY THE TYPE: ' + ' '.join(res['stray'])) if res and res['stray'] else ''))
    return 0


if __name__ == '__main__':
    sys.exit(main())
