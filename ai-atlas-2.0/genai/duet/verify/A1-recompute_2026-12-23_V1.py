# V1 · 2026-12-23 16:06 CST
# Seat A1: recomputes the numbers on the pages of layers 1 to 3 from the page's own inputs.
# Standard library only. Run from the genai folder: python3 -I duet/verify/A1-recompute_2026-12-23_V1.py
import csv, glob, io, math, re, struct, sys
from fractions import Fraction as Fr
from math import ceil, comb, cos, exp, log, sin, sqrt

def rows(f):
    return list(csv.DictReader(io.StringIO(''.join(x for x in open(f, encoding='utf-8') if not x.startswith('#')))))

PAGES = sorted(glob.glob('text/[123]-*.md'))
TEXT = {p[5:-3]: re.sub(r'```java.*?\n```', '', open(p, encoding='utf-8').read(), flags=re.S) for p in PAGES}
BAD, N = [], 0

def ck(page, what, ok, got=''):
    global N
    N += 1
    if page not in TEXT:
        BAD.append((page, what, 'no such page'))
    elif not ok:
        BAD.append((page, what, got))

def eq(page, what, got, stated, tol=0.0):
    ck(page, what, abs(got - stated) <= tol, 'computed %r, page %r' % (got, stated))

def has(page, *strings):
    for s in strings:
        ck(page, 'text "%s"' % s, s in TEXT.get(page, ''), 'string not on the page')

def softmax(z):
    m = max(z); e = [exp(v - m) for v in z]; s = sum(e); return [v / s for v in e]
def dot(a, b): return sum(x * y for x, y in zip(a, b))
def attend(Q, K, V, masked=True):
    out = []
    for i, q in enumerate(Q):
        n = i + 1 if masked else len(K)
        w = softmax([dot(q, K[j]) / sqrt(len(q)) for j in range(n)])
        out.append([sum(w[j] * V[j][c] for j in range(n)) for c in range(len(V[0]))])
    return out
def close(a, b, t=5e-5): return all(abs(x - y) <= t for r, s in zip(a, b) for x, y in zip(r, s))

# ---- drills: every cited drill evaluates to its answer and belongs to the page that cites it
FN = dict(sqrt=sqrt, ln=log, exp=exp, ceil=ceil, abs=abs)
DR = {r['drill_id']: r for r in rows('data/drills.csv')}
def drill(i):
    r = DR[i]
    env = {k: (int(v) if re.fullmatch(r'-?\d+', v) else float(v)) for k, v in (g.split('=') for g in r['givens'].split(';'))}
    return eval(r['expr'], {'__builtins__': {}}, {**FN, **env})
CITED = 0
for page, t in TEXT.items():
    for i in re.findall(r'DR-[A-Za-z0-9]+-\d{3}', t):
        CITED += 1
        got, want, tol = drill(i), float(DR[i]['answer']), float(DR[i]['tolerance'])
        ck(page, i + ' recomputes', abs(got - want) <= tol * max(1, abs(want)), '%r != %r' % (got, want))
        ck(page, i + ' is about this page', page[2:] == DR[i]['about'], DR[i]['about'])

# ---- page headers: layer and level against the needs graph
B = {r['block_id']: r for r in rows('data/blocks.csv')}
def level(x):
    return 1 + max([level(y) for y in B[x]['needs'].split('|') if y in B], default=0)
LEVELS = []
for page, t in TEXT.items():
    m = re.search(r'Layer (\d) · level (\d+)', t)
    if m:
        b = page[2:]
        ck(page, 'header layer', m[1] == B[b]['layer'] == page[0], m[0])
        LEVELS.append((page, int(m[2]), B[b]))

# ---- layer 1
s = 'the cat sat on the mat'
V = sorted(set(s))
p = '1-B-character-tokens'
eq(p, 'letters', sum(c.isalpha() for c in s), 17); eq(p, 'spaces', s.count(' '), 5); eq(p, 'ids', len(s), 22)
eq(p, 'characters', len(V), 10)
ck(p, 'dog ids', [V.index(c) if c in V else len(V) for c in 'dog'] == [10, 7, 10])
has(p, '17 + 5 = 22', '10 characters', '[10, 7, 10]', 'spare id 10', 'U+DFFF')
p = '1-B-byte-tokens'
ck(p, 'héllo', list('héllo'.encode()) == [104, 195, 169, 108, 108, 111])
eq(p, 'chars', len('héllo'), 5); eq(p, 'bytes', len('héllo'.encode()), 6)
eq(p, 'euro', len('€'.encode()), 3); eq(p, 'emoji', len('\U0001F600'.encode()), 4)
has(p, '4 + 2 = 6', '[104, 195, 169, 108, 108, 111]', 'takes 3 ids', 'emoji 4', '256 values', 'n and 4n')
p = '1-B-word-vocabulary'
W = sorted(set(s.split())); new = 'the dog sat on the rug'.split()
ids = [W.index(w) if w in W else len(W) for w in new]
eq(p, 'words in sample', len(W), 5); eq(p, 'words in text', len(new), 6)
ck(p, 'ids', ids == [4, 5, 3, 2, 4, 5], str(ids))
has(p, '5 words', '6 words', '[4, 5, 3, 2, 4, 5]', 'unknown id 5', '2 of 6')

def pairs(row):
    c = {}
    for a, b in zip(row, row[1:]):
        c[a, b] = c.get((a, b), 0) + 1
    return c
def merge(row, pr, new):
    out, i, n = [], 0, 0
    while i < len(row):
        if i + 1 < len(row) and (row[i], row[i + 1]) == pr:
            out.append(new); i += 2; n += 1
        else:
            out.append(row[i]); i += 1
    return out, n
train = 'low low low lower lowest'
row, M, places = list(train.encode()), [], []
for k in range(4):
    c = pairs(row); best = min(c, key=lambda x: (-c[x], x)); M.append(best)
    row, n = merge(row, best, 256 + k); places.append(n)
p = '1-B-byte-pair-merges'
eq(p, 'bytes', len(train), 24); eq(p, 'left', len(row), 8)
ck(p, 'merges', M == [(108, 111), (256, 119), (32, 257), (258, 101)], str(M))
ck(p, 'places', places == [5, 5, 4, 2], str(places))
has(p, '24 bytes', '(id 256)', '(257)', '(258)', '(259)', '5, 5, 4 and 2', '24 − 5 − 5 − 4 − 2 = 8')
def encode(text, order=None):
    r = list(text.encode())
    for k in (order or range(len(M))):
        r, _ = merge(r, M[k], 256 + k)
    return r
p = '1-B-subword-encoding'
eq(p, 'bytes', len('slow lowly'), 10)
ck(p, 'ids', encode('slow lowly') == [115, 257, 258, 108, 121], str(encode('slow lowly')))
eq(p, 'backwards', len(encode('slow lowly', [3, 2, 1, 0])), 8)
has(p, '10 bytes', '10 − 2 − 2 − 1 = 5', '[115, 257, 258, 108, 121]', 'gives 8 ids')
p = '1-B-context-window'
e = encode(train)
eq(p, 'ids of the training line', len(e), 8); ck(p, 'last four', e[-4:] == [114, 259, 115, 116], str(e))
has(p, '8 ids', '[114, 259, 115, 116]', '8 − 4 = 4')
p = '1-B-special-tokens'
ck(p, 'documents', encode('low') + [260] + encode('lower') + [260] == [257, 260, 257, 101, 114, 260])
ck(p, 'typed mark', encode('<end>') == [60, 101, 110, 100, 62], str(encode('<end>')))
has(p, '256 + 4 = 260', '[257, 260, 257, 101, 114, 260]', '[60, 101, 110, 100, 62]')
p = '1-B-token-embedding'
eq(p, 'vocabulary', 256 + 4 + 1, 261); eq(p, 'table', 261 * 3, 783)
ck(p, 'lower', encode('lower') == [257, 101, 114])
has(p, '261 × 3 = 783', '[257, 101, 114]', '3 rows of 3')

p = '1-B-bigram-model'
nxt = [b for a, b in zip(s, s[1:]) if a == 't']
eq(p, 't followed', len(nxt), 4); eq(p, 't h', nxt.count('h'), 2); eq(p, 't space', nxt.count(' '), 2)
has(p, 'followed four times', '2 / 4 = 0.5')
p = '1-B-ngram-model'
eq(p, 'V', len(V) + 1, 11); eq(p, 'histories', 11 ** 4, 14641)
eq(p, 'windows', len(s) - 5 + 1, 18); eq(p, 'distinct histories', len({s[i:i + 4] for i in range(18)}), 17)
has(p, 'V = 11', '11^4 = 14641', '18 windows', '17 distinct')
p = '1-B-add-k-smoothing'
eq(p, 'unseen', Fr(1, 15), Fr(1, 15)); eq(p, 'approx', 1 / 15, 0.067, 5e-4); eq(p, 'seen', Fr(3, 15), Fr(2, 10))
has(p, '(0 + 1) / (4 + 11) = 1/15', 'about 0.067', '3/15 = 0.2')
p = '1-B-next-token-loss'
L = -(log(.5) + log(.25) + log(.125)) / 3
eq(p, 'loss', L, 1.386, 5e-4); eq(p, '2 ln 2', 2 * log(2), L, 1e-12); has(p, '≈ 1.386')
p = '1-B-perplexity'
eq(p, 'PP', exp(L), 4, 1e-12); eq(p, 'bits', 3 * math.log2(4), 6); has(p, 'PP = exp(1.386) = 4', '3 · log2 4 = 6', 'loss of 1.386')
p = '1-B-neural-language-model'
eq(p, 'parts', sum([261 * 3, 4 * 2 * 3, 4, 261 * 4, 261]), 2116); eq(p, 'ln261', log(261), 5.565, 5e-4)
has(p, '783 + 24 + 4 + 1044 + 261 = 2116', 'ln 261 ≈ 5.565')
p = '1-B-greedy-decoding'
eq(p, 'product', .6 * .7 * .6 * .7, .1764, 1e-12); has(p, '= 0.1764')
p = '1-B-temperature-sampling'
q = [.5, .3, .2]; q2 = [x * x for x in q]
eq(p, 'sum of squares', sum(q2), .38, 1e-12); eq(p, 'first', q2[0] / sum(q2), .658, 5e-4)
ck(p, 'u=0.6', q[0] < .6 < q[0] + q[1] and .6 < q2[0] / sum(q2))
has(p, '0.25 / 0.38 ≈ 0.658', 'totals are 0.5, 0.8')
p = '1-B-top-k-sampling'
eq(p, 'tail', 10 * .01, .1, 1e-12); eq(p, 'sum', .5 + .3 + .1 + .1, 1, 1e-12); eq(p, '20 draws', 1 - .9 ** 20, .878, 5e-4)
has(p, '≈ 0.878')
p = '1-B-top-p-sampling'
eq(p, '18 of 0.05', ceil(Fr(9, 10) / Fr(5, 100)), 18)
r = [sqrt(x) for x in q]
eq(p, 'T=2 top two', (r[0] + r[1]) / sum(r), .737, 5e-4); ck(p, 'two at T=1, three at T=2', .5 + .3 >= .8 and (r[0] + r[1]) / sum(r) < .8)
has(p, '0.737', '0.9 / 0.05 = 18', 'keeps 1')
p = '1-B-beam-search'
eq(p, 'greedy', .6 * .55, .33, 1e-12); eq(p, 'beam', .4 * .9, .36, 1e-12); has(p, '= 0.33', '= 0.36')

# ---- layer 2
X = [[1, 0], [0, 1], [1, 1]]
p = '2-B-causal-mask'
eq(p, 'open', 8 * 9 // 2, 36); eq(p, 'shut', 64 - 36, 28)
w = softmax([dot(X[1], X[j]) / sqrt(2) for j in range(2)])
eq(p, 'w0', w[0], .3302, 5e-5); eq(p, 'w1', w[1], .6698, 5e-5); has(p, '0.3302 and 0.6698', 'shuts 28')
p = '2-B-self-attention'
Y = attend(X, X, X)
ck(p, 'outputs', close(Y, [[1, 0], [.3302, .6698], [.7517, .7517]]), str(Y))
eq(p, 'scores', 1000 * 1001 // 2 * 64, 32032000); eq(p, 'count', 1000 * 1001 // 2, 500500)
has(p, '(0.3302, 0.6698) and (0.7517, 0.7517)', '500500 × 64 = 32032000')
p = '2-B-cross-attention'
y = attend([[2, 0]], X, X, False)
ck(p, 'answer', close(y, [[.8916, .5542]]), str(y)); eq(p, 'scores', 20 * 100, 2000); has(p, '(0.8916, 0.5542)', '2000 scores')
p = '2-B-query-key-value'
v = [sum(a * x[c] for a, x in zip([.25, .25, .5], [(4, 0), (8, 0), (2, 6)])) for c in range(2)]
ck(p, 'lookup', v == [4, 3], str(v)); eq(p, 'weights', 3 * 512 * 64, 98304); has(p, '(1 + 2 + 1, 0 + 0 + 3) = (4, 3)', '98304')
p = '2-B-scaled-dot-product'
eq(p, 'sd', sqrt(64), 8); eq(p, 'unscaled', softmax([8, 0])[0], .9997, 5e-5); eq(p, 'scaled', softmax([1, 0])[0], .7311, 5e-5)
# typical spread of a score at width 64 with unit parts is its standard deviation, 8
has(p, 'standard deviation is 8', '0.9997', '0.7311')
p = '2-B-multi-head-attention'
eq(p, 'head width', 512 // 8, 64); eq(p, 'weights', 4 * 512 * 512, 1048576)
h = [attend([[x[c]] for x in X], [[x[c]] for x in X], [[x[c]] for x in X]) for c in range(2)]
Y = [[h[0][i][0], h[1][i][0]] for i in range(3)]
ck(p, 'toy', close(Y, [[1, 0], [.5, .7311], [.8446, .8446]]), str(Y))
has(p, '1048576', '(1, 0), (0.5, 0.7311) and (0.8446, 0.8446)', '64 wide')
p = '2-B-positional-encoding'
def P(pos): return [sin(pos), cos(pos), sin(pos / 100), cos(pos / 100)]
ck(p, 'P(1)', close([P(1)], [[.8415, .5403, .0100, 1.0000]]), str(P(1)))
def pe(n, d):
    return [[(sin if c % 2 == 0 else cos)(n / 10000 ** ((c - c % 2) / d)) for c in range(d)]]
def last(rws, marks):
    Z = [[a + (pe(i, 2)[0][c] if marks else 0) for c, a in enumerate(r)] for i, r in enumerate(rws)]
    return attend(Z, Z, Z)[-1]
sw = [X[1], X[0], X[2]]
for name, got, want in [('plain', last(X, False), [.7517, .7517]), ('plain swapped', last(sw, False), [.7517, .7517]),
                        ('marked', last(X, True), [1.5024, .8667]), ('marked swapped', last(sw, True), [1.7514, .6596])]:
    ck(p, name, close([got], [want]), str(got))
eq(p, 'slow speed', 1 / sqrt(10000), .01, 1e-12)
has(p, '(0.8415, 0.5403, 0.0100, 1.0000)', '(1.5024, 0.8667)', '(1.7514, 0.6596)')
p = '2-B-learned-positions'
eq(p, 'weights', 1024 * 768, 786432); has(p, '786432', 'place 1024')
p = '2-B-rotary-position'
def rot(v, a): return [cos(a) * v[0] - sin(a) * v[1], sin(a) * v[0] + cos(a) * v[1]]
for i, j in [(5, 3), (105, 103)]:
    eq(p, 'score %d %d' % (i, j), dot(rot([1, 0], i), rot([1, 0], j)), -.4161, 5e-5)
eq(p, 'second pair turn', 2 / sqrt(10000), .02, 1e-12); has(p, '−0.4161', '0.02')
p = '2-B-grouped-query-attention'
eq(p, 'grouped', 2 * 8 * 128, 2048); eq(p, 'full', 2 * 32 * 128, 8192); has(p, '2 × 8 × 128 = 2048', '8192')
p = '2-B-feed-forward-block'
eq(p, 'ff', 2 * 512 * 2048, 2097152); eq(p, 'attn', 4 * 512 ** 2, 1048576); eq(p, 'twice', 2097152 / 1048576, 2)
def mv(W, x): return [dot(r, x) for r in W]
ff = [mv([[1, 0, 2], [0, 1, 2]], [max(0, z) for z in mv([[1, 0], [0, 1], [-1, 0]], x)]) for x in ([2, -1], [-1, -1])]
ck(p, 'toy', ff == [[2, 0], [2, 2]], str(ff)); has(p, '2097152', '1048576', '(2, 0) and (2, 2)')
p = '2-B-gated-feed-forward'
eq(p, 'h', 2 * 2048 / 3, 1365.3, .05); eq(p, 'gated', 3 * 512 * 1365, 2096640)
silu = lambda z: z / (1 + exp(-z))
eq(p, 'open gate', silu(2) * 1, 1.762, 5e-4); eq(p, 'shut gate', silu(2) * 0, 0)
has(p, '1365.3', '2096640 weights against 2097152', '(1.762, 1.762)')
p = '2-B-rms-norm'
for x in ([3, 4], [30, 40]):
    y = [a / sqrt(sum(b * b for b in x) / 2) for a in x]
    ck(p, 'row %s' % x, close([y], [[.849, 1.131]], 5e-4), str(y))
eq(p, 'first', 3 / sqrt(12.5), .8485, 5e-5); eq(p, 'gain+shift', 2 * 512, 1024)
has(p, '(0.849, 1.131)', '0.8485', 'would be 1024')
p = '2-B-mixture-of-experts'
eq(p, 'stored', 8 * 2 * 512 * 2048, 16777216); eq(p, 'used', 2 * 2 * 512 * 2048, 4194304); eq(p, 'gate', 8 * 512, 4096)
has(p, '16777216', '4194304', '4096')
def block(d, dff): return 4 * d * d + 2 * d * dff + dff + 5 * d
p = '2-B-transformer-block'
eq(p, 'block', block(512, 2048), 3150336); has(p, '3150336')
p = '2-B-output-head'
o = softmax([dot(r, [1, -1]) for r in ([1, 0], [0, 1], [0, 0])])
ck(p, 'shares', close([o], [[.665, .090, .245]], 5e-4), str(o)); eq(p, 'tying', 50000 * 512, 25600000)
has(p, '0.665, 0.090 and 0.245', '25600000')
p = '2-B-decoder-language-model'
eq(p, 'ln20', log(20), 2.996, 5e-4); has(p, 'ln 20 = 2.996', '12-layer')
p = '2-B-encoder-decoder'
eq(p, 'encoder', 100 ** 2, 10000); eq(p, 'causal', 100 * 101 // 2, 5050); eq(p, 'cross', 20 * 100, 2000)
has(p, '10000', '5050', '2000 cross')
def params(V, d, L, dff): return V * d + L * block(d, dff) + 2 * d
p = '2-B-parameter-count'
N0 = params(50000, 512, 6, 2048)
eq(p, 'N', N0, 44503040); eq(p, 'table', 50000 * 512, 25600000); eq(p, 'bytes at 16', N0 * 16 // 8, 89006080); eq(p, 'toy', params(20, 8, 2, 32), 1856)
eq(p, 'dff=4d layer about 12 d^2', (4 + 2 * 4), 12)
has(p, '44503040', '25600000', '89006080', '1856', '12·d²', 'about 12 times')
p = '2-B-forward-operation-count'
mat = 50000 * 512 + 6 * (4 * 512 ** 2 + 2 * 512 * 2048); pair = 6 * 512 * 1000 * 1001
W0 = 6 * (4 * 1000 * 512 ** 2 + 1000 * 1001 * 512 + 2 * 1000 * 512 * 2048) + 1000 * 50000 * 512
eq(p, 'W', W0, 47549440000); eq(p, 'matrix weights', mat, 44474368); eq(p, 'split', 1000 * mat + pair, W0)
eq(p, 'pair', pair, 3075072000); eq(p, 'about 6 percent', 100 * pair / W0, 6, .5)
has(p, '47549440000', '44474368', '44474368000', '3075072000', 'about 6 percent')

# ---- layer 3
p = '3-B-pretraining-objective'
eq(p, 'tokens', (4 * 1 + 8 * 3) / 12, 2.3333, 5e-5); eq(p, 'ln5', log(5), 1.6094, 5e-5); has(p, '= 2.3333', 'ln 5 = 1.6094')
p = '3-B-corpus-cleaning'
ws = 'a b c d e f g h i j'.split()
runs = lambda w: {tuple(w[i:i + 3]) for i in range(len(w) - 2)}
def J(a, b): return Fr(len(runs(a) & runs(b)), len(runs(a) | runs(b)))
eq(p, 'runs', len(runs(ws)), 8)
for k, want in ((9, .7778), (5, .4545)):
    e = ws[:]; e[k] = 'z'; eq(p, 'J word %d' % (k + 1), float(J(ws, e)), want, 5e-5)
ck(p, 'threshold', .7778 >= .7 > .4545); has(p, 'J = 7/9 = 0.7778', 'J = 0.4545', 'τ = 0.7', '7 runs are shared')
p = '3-B-document-packing'
sizes = [6, 5, 4, 3, 2]
eq(p, 'ids', sum(sizes), 20); eq(p, 'padding', 1 - 20 / 50, .6, 1e-12)
bins = []
for x in sorted(sizes, reverse=True):
    for b in bins:
        if sum(b) + x <= 10: b.append(x); break
    else: bins.append([x])
ck(p, 'first fit', bins == [[6, 4], [5, 3, 2]], str(bins)); eq(p, 'targets', sum(x - 1 for x in sizes), 15)
has(p, 'padding share 0.6', '6+4 and 5+3+2', '15 targets', '5 windows for 20 ids')
p = '3-B-training-stream'
eq(p, 'se', sqrt(.25 / 64), .0625); has(p, '= 0.0625')
p = '3-B-training-step'
w = 1 - .001 * .1 * 1 - .001 * .002 / (.002 + 1e-8)
eq(p, 'step', w, .998900005, 5e-10)
eq(p, 'g=200 almost the same', 1 - 1e-4 - .001 * 200 / (200 + 1e-8), w, 1e-8)
has(p, '0.998900005', 'from 2.07 to 0.94')
p = '3-B-depth-scaled-initialisation'
eq(p, 'branches', 2 * 12, 24); eq(p, 'scale', 1 / sqrt(24), .2041, 5e-5); eq(p, 'unscaled', 1 + 24 * 1, 25); eq(p, 'scaled', 1 + 24 / 24, 2)
has(p, '0.2041', '25 unscaled and 2 scaled', '0.98 to 23.52', '2.08')
p = '3-B-warmup-and-decay'
def eta(t, hi=3e-4, lo=3e-5, W=1000, T=10000):
    if t < W: return hi * (t + 1) / W
    if t >= T: return lo
    return lo + (hi - lo) * (1 + cos(math.pi * (t - W) / (T - W))) / 2
for t, want in ((500, .0001503), (999, .0003), (5500, .000165), (10000, .00003), (20000, .00003)):
    eq(p, 'eta %d' % t, eta(t), want, 1e-12)
has(p, '0.0001503', '0.000165', 't = 999')
p = '3-B-gradient-clipping'
eq(p, 'norm', sqrt(9 + 16 + 144), 13); eq(p, 'factor', 1 / 13, .076923, 5e-7); eq(p, 'halving', log(.5) / log(.999), 692.8, .05)
has(p, '1/13 = 0.076923', '692.8')
p = '3-B-gradient-accumulation'
eq(p, 'joint', (3 * 2 + 1 * 6) / 4, 3); eq(p, 'plain', (2 + 6) / 2, 4); has(p, '= 3 (drill', 'give 4')

def rnd(x, bits=11, emin=-14, emax=15):
    """Nearest (ties to even) number with the given significant bits and exponent range."""
    if x == 0: return 0.0
    e = max(math.frexp(abs(x))[1] - 1, emin)
    u = Fr(2) ** (e - bits + 1)
    y = float(round(Fr(x) / u) * u)
    return math.copysign(float('inf'), x) if abs(y) > (2 - 2.0 ** (1 - bits)) * 2.0 ** emax else y
p = '3-B-mixed-precision'
eq(p, 'spacing', 2.0 ** -10, .0009765625)
s_, wide = 1.0, 1.0
for _ in range(100): s_, wide = rnd(s_ + .0001), wide + .0001
eq(p, 'short', s_, 1.0); eq(p, 'wide', wide, 1.01, 1e-12); has(p, '0.0009765625', 'still 1.0', 'reaches 1.01')
p = '3-B-loss-scaling'
eq(p, 'smallest', 2.0 ** -24, 5.96e-8, 5e-11); eq(p, 'lost', rnd(1e-8), 0); eq(p, 'scaled', 1024 * 1e-8, 1.024e-5, 1e-18)
eq(p, 'held', rnd(1024 * 1e-8), 1.025e-5, 5e-9); eq(p, 'back', rnd(1024 * 1e-8) / 1024, 1.0012e-8, 5e-13)
ck(p, 'overflow', math.isinf(rnd(100 * 1024)))
has(p, '0.0000000596', '0.00001024', '0.00001025', '0.000000010012', 'overflows')
p = '3-B-training-memory'
P0 = params(32000, 512, 8, 2048)
A = 8 * 8 * (8 * 1024 * 512 + 8 * 1024 ** 2 + 1024 * 2048)
eq(p, 'P', P0, 41587712); eq(p, 'A', A, 939524096); eq(p, 'bytes', (4 * P0 + A) * 4, 4423499776); eq(p, 'four arrays', 16 * P0, 665403392)
has(p, '41587712', '939524096', '4423499776', '665403392')
p = '3-B-sharded-optimiser-state'
eq(p, 'full', 4 * P0 * 4, 665403392); eq(p, 'per worker', 4 * ceil(P0 / 8) * 4, 83175424); has(p, '41587712', '665403392', '83175424')
p = '3-B-activation-recomputation'
def held(L, k):
    peak = fwd = 0
    for i in range(L): fwd += 1
    nb = ceil(L / k)
    for s0 in reversed(range(0, L, k)):
        ln_ = min(k, L - s0)
        if s0 + k < L: fwd += ln_
        peak = max(peak, nb + ln_ - 1)
    return peak, fwd
eq(p, 'k=10 held', held(100, 10)[0], 19); eq(p, 'rule', 10 * 1 + 10 * 1, 20); eq(p, 'calls', held(100, 10)[1], 190)
eq(p, 'k=5', held(100, 5)[0], 24); eq(p, 'k=20', held(100, 20)[0], 24)
has(p, '10 + 10 − 1 = 19', '190 times', 'holds 24')
p = '3-B-data-parallel-training'
eq(p, 'speedup', 1 / (.05 + .95 / 16), 9.14, .005); eq(p, 'sent', 2 * 1000000 * 7 // 8, 1750000); has(p, 'about 9.14', '1750000')
p = '3-B-pipeline-parallel'
eq(p, 'one slice', 1 + 4 - 1, 4); eq(p, '32 slices', 32 + 4 - 1, 35)
from itertools import combinations
c = [3, 3, 2, 2, 2]
for k, want in ((2, 6), (3, 5)):
    best = min(max(sum(c[a:b]) for a, b in zip((0,) + cut, cut + (5,))) for cut in combinations(range(1, 5), k - 1))
    eq(p, '%d stages' % k, best, want)
has(p, '35 stage times', '32/35', 'slowest stage of 6', '3 stages 5')
p = '3-B-tensor-parallel'
eq(p, 'one', 2 * 1024 * 512 * 2048, 2147483648); eq(p, 'four', 2 * 1024 * 512 * 512, 536870912); has(p, '2147483648', '536870912')
p = '3-B-run-checkpointing'
eq(p, 'tau', sqrt(2 * 60 * 86400), 3220, .5); ck(p, 'under an hour', sqrt(2 * 60 * 86400) < 3600); has(p, 'about 3220', '86400')
p = '3-B-divergence-recovery'
eq(p, 'position', 6 // 4 * 4, 4); eq(p, 'replayed', 6 - 4, 2); has(p, 'position 4', 'replays 2', 'returns 6')
p = '3-B-scaling-law-fit'
Ns = [1e6, 4e6, 16e6, 64e6]
def fit(floor):
    x = [log(n) for n in Ns]; y = [log(1.5 + 200 * n ** -.4 - floor) for n in Ns]
    mx, my = sum(x) / 4, sum(y) / 4
    k = sum((a - mx) * (b - my) for a, b in zip(x, y)) / sum((a - mx) ** 2 for a in x)
    return k, floor + exp(my + k * (log(1e9) - mx))
eq(p, 'k', fit(1.5)[0], -.4, 1e-9); eq(p, 'pred', fit(1.5)[1], 1.5502, 5e-5)
eq(p, 'k floor 0', fit(0)[0], -.079, 5e-4); eq(p, 'pred floor 0', fit(0)[1], 1.299, 5e-4)
has(p, '64000000', 'k = −0.4', '1.5502', '−0.079', '1.299')
p = '3-B-compute-budget'
Cc, K = 6e18, 6
loss = lambda n, d: 100 * n ** -.5 + 100 * d ** -.5
n = (Cc / K) ** .5; d = Cc / (K * n)
eq(p, 'N', n, 1e9, 1e-3); eq(p, 'D', d, 1e9, 1e-3); eq(p, 'loss', loss(n, d), .00632, 5e-6)
eq(p, 'ten times size', loss(10 * n, d / 10), .011, 5e-4); eq(p, 'four times budget', (4 * Cc / K) ** .5 / n, 2, 1e-9)
has(p, '0.00632', '0.011', 'doubles both')

print('drill citations', CITED)
print('levels stated vs computed from the block table:', sum(1 for q, l, r in LEVELS), 'headers')
for q, l, r in LEVELS:
    ck(q, 'level', l == level('B-' + q[4:]) , 'computed %d, page %d' % (level('B-' + q[4:]), l))
print('pages', len(TEXT), 'checks', N, 'mismatches', len(BAD))
for b in BAD:
    print(' | '.join(b))
