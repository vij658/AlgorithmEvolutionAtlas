# V37 · 2026-12-29 04:16 CST
"""Figures for the book, drawn as SVG by small functions. One call: make(name, args) -> (svg text, alt text).

Drawn for a black-and-white e-ink screen: strong outlines, pale fills, words next to every colour.
In the text a figure is written as   @@fig groups 6 7 | caption words
"""
import html
import math
import re

INK, SOFT, PALE, PALE2 = '#1b1b1b', '#666', '#f6cf5d', '#86b8f4'
GOLD, SKY, MINT, ROSE, PEACH, LILAC = '#f2b934', '#7fb0ee', '#79cf86', '#ee8fb1', '#f4986a', '#b29cec'


def esc(s):
    return html.escape(str(s), quote=True)


def rich(s):
    """Text with _{sub} and ^{sup} marks turned into small shifted spans."""
    out, pos = '', 0
    for m in re.finditer(r'([_^])\{([^}]*)\}', s):
        out += esc(s[pos:m.start()])
        dy = 5 if m.group(1) == '_' else -6
        out += f'<tspan dy="{dy}" font-size="70%">{esc(m.group(2))}</tspan><tspan dy="{-dy}" font-size="1"> </tspan>'
        pos = m.end()
    return out + esc(s[pos:])


def T(x, y, s, size=15, anchor='middle', weight='normal', fill=INK, mono=False, extra=''):
    fam = ' font-family="DejaVu Sans Mono, monospace"' if mono else ''
    return (f'<text x="{x:g}" y="{y:g}" font-size="{size}" text-anchor="{anchor}" font-weight="{weight}" fill="{fill}"{fam}{extra}>'
            f'{rich(s)}</text>')


def R(x, y, w, h, fill='#fff', stroke=INK, sw=1.6, rx=5, extra=''):
    return f'<rect x="{x:g}" y="{y:g}" width="{w:g}" height="{h:g}" rx="{rx}" fill="{fill}" stroke="{stroke}" stroke-width="{sw}" {extra}/>'


def L(x1, y1, x2, y2, stroke=INK, sw=1.6, dash=''):
    d = f' stroke-dasharray="{dash}"' if dash else ''
    return f'<line x1="{x1:g}" y1="{y1:g}" x2="{x2:g}" y2="{y2:g}" stroke="{stroke}" stroke-width="{sw}"{d}/>'


def C(cx, cy, r, fill='#fff', stroke=INK, sw=1.6):
    return f'<circle cx="{cx:g}" cy="{cy:g}" r="{r:g}" fill="{fill}" stroke="{stroke}" stroke-width="{sw}"/>'


def A(x1, y1, x2, y2, stroke=INK, sw=1.8, head=9):
    ang = math.atan2(y2 - y1, x2 - x1)
    hx, hy = x2 - head * math.cos(ang), y2 - head * math.sin(ang)
    px, py = -math.sin(ang) * head * .5, math.cos(ang) * head * .5
    return (L(x1, y1, hx, hy, stroke, sw) +
            f'<polygon points="{x2:g},{y2:g} {hx + px:g},{hy + py:g} {hx - px:g},{hy - py:g}" fill="{stroke}"/>')


def P(d, fill='none', stroke=INK, sw=1.8, extra=''):
    return f'<path d="{d}" fill="{fill}" stroke="{stroke}" stroke-width="{sw}" stroke-linejoin="round" stroke-linecap="round" {extra}/>'


def svg(w, h, body, alt):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} {h}" width="{w}" height="{h}" role="img" aria-label="{esc(alt)}">'
            f'<title>{esc(alt)}</title><g font-family="DejaVu Sans, Arial, sans-serif" font-size="15" fill="{INK}">{body}</g></svg>')


# ---------------------------------------------------------------------------------------------------------------

def groups(n='6', k='7'):
    """n groups of k dots, each group named by a number in the corner: 7_0, 7_1, ... so the same seven is told apart."""
    n, k = int(n), int(k)
    gw, gap = 86, 10
    W = n * gw + (n - 1) * gap + 20
    body = ''
    for g in range(n):
        x = 10 + g * (gw + gap)
        body += R(x, 20, gw, 92, fill=PALE if g % 2 else '#fff', rx=9)
        per = 4
        for d in range(k):
            r, c = divmod(d, per)
            body += C(x + 17 + c * 17, 46 + r * 20, 6.5, fill=INK)
        body += T(x + gw / 2, 133, f'{k}_{{{g}}}', 17, weight='bold')
    total = n * k
    body += P(f'M10 150 L10 158 L{W - 10} 158 L{W - 10} 150', sw=1.6)
    body += T(W / 2, 178, f'{n} groups of {k} = {total}', 16, weight='bold')
    return svg(W, 192, body, f'{n} groups of {k} dots, each group named by a small number in its corner, {total} dots in all'), \
        f'{n} groups of {k}'


def bits(value='74', width='8'):
    """Lamps for the bits of a number: filled = 1, empty = 0, with the place value above each lamp."""
    v, n = int(value), int(width)
    cw = 62
    W = n * cw + 20
    body = ''
    parts = []
    for i in range(n):
        p = n - 1 - i
        on = (v >> p) & 1
        x = 10 + i * cw + cw / 2
        body += T(x, 22, str(2 ** p), 15, weight='bold')
        body += C(x, 62, 19, fill=INK if on else '#fff', sw=2)
        body += T(x, 68, str(on), 17, fill='#fff' if on else INK, weight='bold')
        body += T(x, 100, f'2^{{{p}}}', 13, fill='#333')
        if on:
            parts.append(str(2 ** p))
    body += T(W / 2, 128, f'{v} = ' + (' + '.join(parts) if parts else '0'), 16, weight='bold')
    return svg(W, 140, body, f'the number {v} as {n} lamps: a filled lamp is a 1, an empty lamp is a 0'), f'{v} in {n} bits'


def numberline(*pts):
    """Hops on a number line.  numberline 0 12 2 5   draws a line from 0 to 12 and one hop of +2 then +5 from 0.
    First two numbers: the ends of the line. Then the start, then each hop (negative hops go left)."""
    lo, hi, start, hops = int(pts[0]), int(pts[1]), int(pts[2]), [int(x) for x in pts[3:]]
    W, ml = 600, 30
    step = (W - 2 * ml) / (hi - lo)
    X = lambda v: ml + (v - lo) * step                                   # noqa: E731
    y0 = 86
    body = L(ml - 10, y0, W - ml + 10, y0, sw=2)
    for v in range(lo, hi + 1):
        body += L(X(v), y0 - 6, X(v), y0 + 6)
        body += T(X(v), y0 + 24, str(v), 13)
    cur = start
    body += C(X(cur), y0, 6, fill=INK)
    for h in hops:
        nxt = cur + h
        mid = (X(cur) + X(nxt)) / 2
        lift = 38 + 6 * (abs(h) % 3)
        body += P(f'M{X(cur):g} {y0 - 8} Q{mid:g} {y0 - 8 - lift * 1.6:g} {X(nxt):g} {y0 - 8}', sw=2)
        body += A(X(nxt) - (2 if h > 0 else -2), y0 - 12, X(nxt), y0 - 7, head=8)
        body += T(mid, y0 - 8 - lift * .8 - 6, f'{h:+d}', 16, weight='bold')
        cur = nxt
    body += C(X(cur), y0, 6, fill=INK)
    return svg(W, 130, body, 'a number line with hops: ' + ', '.join(f'{h:+d}' for h in hops)), 'hops on a number line'


def boxrow(*labels):
    """A row of boxes. Above each: how many boxes come before it. Below: its number (its index)."""
    n = len(labels)
    bw, gap, left = 84, 8, 92
    W = left + n * (bw + gap) + 14
    body = T(8, 24, 'boxes before it:', 12, anchor='start', fill='#444')
    body += T(8, 112, 'its number:', 12, anchor='start', fill='#444')
    for i, lab in enumerate(labels):
        x = left + i * (bw + gap)
        body += T(x + bw / 2, 24, str(i), 15, fill='#444')
        body += R(x, 34, bw, 46, fill=PALE if i % 2 == 0 else '#fff', sw=2, rx=6)
        body += T(x + bw / 2, 64, lab, 18, weight='bold')
        body += T(x + bw / 2, 114, str(i), 26, weight='bold')
    return svg(W, 128, body, 'a row of boxes: each box is numbered by how many boxes come before it, so the first box is number 0'), 'a row of boxes numbered from 0'


def area(rows, cols, *bands):
    """A rectangle of rows x cols unit squares, cut into bands of rows. Each band shows its own product."""
    rows, cols = int(rows), int(cols)
    bands = [int(b) for b in bands] or [rows]
    if sum(bands) != rows:
        raise ValueError('bands must add up to rows')
    s, ox, oy = 26, 56, 40
    W, H = ox + cols * s + 170, oy + rows * s + 24
    shades = ['#f7cd55', '#86b8f4', '#86d894', '#f09ab9']
    body, y = '', oy
    for bi, b in enumerate(bands):
        for r in range(b):
            for c in range(cols):
                body += R(ox + c * s, y + r * s, s, s, fill=shades[bi % 4], stroke='#8a8a8a', sw=1, rx=0)
        body += R(ox, y, cols * s, b * s, fill='none', stroke=INK, sw=2.6, rx=0)
        body += T(ox - 10, y + b * s / 2 + 6, str(b), 17, anchor='end', weight='bold')
        body += T(ox + cols * s + 14, y + b * s / 2 + 6, f'{b} \u00d7 {cols} = {b * cols}', 16, anchor='start')
        y += b * s
    body += T(ox + cols * s / 2, oy - 14, str(cols), 17, weight='bold')
    return svg(W, H, body, f'a rectangle of {rows} rows and {cols} columns cut into bands of {", ".join(map(str, bands))} rows'), \
        f'{rows} rows of {cols}'


def divide(a='17', b='5'):
    """a dots put into boxes of b: q full boxes and r loose dots."""
    a, b = int(a), int(b)
    q, r = divmod(a, b)
    gw, gap = 86, 10
    W = max(q, 1) * (gw + gap) + (gw + 30 if r else 0) + 20
    body = ''
    for g in range(q):
        x = 10 + g * (gw + gap)
        body += R(x, 20, gw, 74, fill='#fff', rx=9, sw=2)
        for d in range(b):
            rr, cc = divmod(d, 3)
            body += C(x + 20 + cc * 22, 44 + rr * 24, 7.5, fill=INK)
        body += T(x + gw / 2, 114, f'box {g}', 14, fill='#333')
    x = 10 + q * (gw + gap)
    if r:
        body += R(x, 20, gw + 20, 74, fill=PALE, rx=9, sw=2, extra='stroke-dasharray="6 4"')
        for d in range(r):
            body += C(x + 24 + d * 26, 57, 7.5, fill=INK)
        body += T(x + (gw + 20) / 2, 114, 'left over', 14, fill='#333')
    body += T(W / 2, 148, f'{a} = {q} \u00d7 {b} + {r}', 18, weight='bold')
    return svg(W, 160, body, f'{a} dots put into boxes of {b}: {q} full boxes and {r} left over'), f'{a} shared into boxes of {b}'


DIGITS = '0123456789ABCDEF'


def places(base='10', *digits):
    """A written number as boxes. Over each digit: its place and weight. Under it: digit times weight."""
    b, ds = int(base), [int(d) for d in digits]
    n = len(ds)
    bw, gap, left = 92, 8, 112
    W = left + n * (bw + gap) + 6
    body = ''
    for lab, y in (('place', 22), ('weight', 52), ('digit', 96), ('digit \u00d7 weight', 150)):
        body += T(6, y + 5, lab, 12, anchor='start', fill='#444')
    total, terms = 0, []
    for i, d in enumerate(ds):
        p = n - 1 - i
        w = b ** p
        x = left + i * (bw + gap)
        total += d * w
        terms.append(str(d * w))
        body += T(x + bw / 2, 24, f'{b}^{{{p}}}', 15, weight='bold')
        body += T(x + bw / 2, 54, f'{w:,}', 15)
        body += R(x, 66, bw, 44, fill=PALE if i % 2 == 0 else PALE2, sw=2.2, rx=6)
        body += T(x + bw / 2, 98, DIGITS[d], 26, weight='bold')
        body += T(x + bw / 2, 140, f'{DIGITS[d]} \u00d7 {w:,}', 14)
        body += T(x + bw / 2, 160, f'= {d * w:,}', 14, weight='bold')
    word = ''.join(DIGITS[d] for d in ds)
    head = (f'{word}' + (f'_{{{b}}}' if b != 10 else '') + ' = ') if b != 10 else ''
    body += T(W / 2, 192, head + ' + '.join(terms) + f' = {total:,}', 17, weight='bold')
    return svg(W, 206, body, f'the number {word} in base {b}: each digit times its place value, added up gives {total}'), \
        f'{word} in base {b}'


def pow2(top='10'):
    """The powers of two from 2^0 up to 2^top, each box twice the one before."""
    top = int(top)
    n = top + 1
    bw, gap = 56, 6
    W = n * (bw + gap) + 8
    body = ''
    for k in range(n):
        x = 6 + k * (bw + gap)
        v = 2 ** k
        body += T(x + bw / 2, 22, f'2^{{{k}}}', 15, weight='bold')
        body += R(x, 32, bw, 44, fill=PALE if k % 2 == 0 else PALE2, sw=2.2, rx=6)
        body += T(x + bw / 2, 62, f'{v:,}', 18 if v < 1000 else 16, weight='bold')
    body += A(10, 100, W - 12, 100, sw=2)
    body += T(W / 2, 122, 'each box is twice the one before', 14)
    return svg(W, 132, body, f'the powers of two from 1 up to {2 ** top}, each twice the one before'), f'powers of two to {2 ** top}'


def wheel(n='3'):
    """All 2^n patterns of an n-bit box around a circle, read as signed numbers. The seam is where it wraps."""
    n = int(n)
    N = 2 ** n
    cx, cy, R0 = 210, 172, 104
    W, H = 420, 396
    r = 21 if N <= 8 else 15
    body = C(cx, cy, R0, fill='none', sw=2.5)
    for k in range(N):
        ang = -math.pi / 2 + 2 * math.pi * k / N
        x, y = cx + R0 * math.cos(ang), cy + R0 * math.sin(ang)
        val = k if k < N // 2 else k - N
        body += C(x, y, r, fill=MINT if val >= 0 else ROSE, sw=2.2)
        body += T(x, y + 5, str(val), 16 if N <= 8 else 12, weight='bold')
        px, py = cx + (R0 + 44) * math.cos(ang), cy + (R0 + 44) * math.sin(ang)
        body += T(px, py + 4, format(k, f'0{n}b'), 14 if N <= 8 else 11, mono=True, fill='#333')
    a = -math.pi / 2 + 2 * math.pi * (N / 2 - .5) / N
    body += L(cx + (R0 - 34) * math.cos(a), cy + (R0 - 34) * math.sin(a), cx + (R0 + 34) * math.cos(a), cy + (R0 + 34) * math.sin(a),
              sw=3, dash='6 4')
    body += T(cx, cy - 4, f'{n} bits', 17, weight='bold') + T(cx, cy + 17, f'{N} patterns', 13)
    body += T(W / 2, H - 30, f'dashed line = the seam: {N // 2 - 1} + 1 lands on {-N // 2}', 15, weight='bold')
    body += T(W / 2, H - 9, 'green: 0 and up  \u00b7  pink: below 0  \u00b7  small digits: the bits stored', 12, fill='#333')
    return svg(W, H, body, f'a wheel of the {N} patterns of a {n}-bit box read as signed numbers; one more than {N // 2 - 1} is {-N // 2}'), \
        f'{n}-bit signed wheel'


def squares(x='3.99'):
    """A whole-number box holds whole squares only: (int) keeps the whole ones and drops the part of a square."""
    v = float(x)
    full = int(math.floor(abs(v)))
    frac = abs(v) - full
    s, gap, top = 64, 8, 46
    cnt = full + (1 if frac > 1e-9 else 0)
    W = max(420, 28 + cnt * (s + gap) - gap)
    left = (W - (cnt * (s + gap) - gap)) / 2
    body = ''
    for i in range(full):
        body += R(left + i * (s + gap), top, s, s, fill=GOLD, sw=2.6, rx=3)
    if frac > 1e-9:
        x0 = left + full * (s + gap)
        body += R(x0, top, s * frac, s, fill=PEACH, sw=0, rx=0)
        body += R(x0, top, s, s, fill='none', sw=2.2, rx=3, extra='stroke-dasharray="6 4"')
        body += T(x0 + s / 2, top - 12, f'{frac:.2f} dropped', 14)
    xe = left + full * (s + gap) - gap
    by = top + s + 14
    body += P(f'M{left} {by - 6} L{left} {by} L{xe} {by} L{xe} {by - 6}', sw=2)
    body += T((left + xe) / 2, by + 24, f'(int) keeps {full} whole squares', 16, weight='bold')
    return svg(W, by + 40, body, f'{v:g} squares: {full} whole squares are kept and the leftover {frac:.2f} of a square is dropped'), \
        f'{v:g} squares into a whole-number box'


# ---------------------------------------------------------------------------------------------------------------
# Part 3: deciding

def _stick(x1, y1, x2, y2, fill):
    return (f'<line x1="{x1:g}" y1="{y1:g}" x2="{x2:g}" y2="{y2:g}" stroke="{INK}" stroke-width="15" stroke-linecap="round"/>'
            f'<line x1="{x1:g}" y1="{y1:g}" x2="{x2:g}" y2="{y2:g}" stroke="{fill}" stroke-width="9" stroke-linecap="round"/>')


def sticks(*lens):
    """Three sticks. The longest is laid down; the other two are hinged at its ends. Do their ends meet?"""
    base, s1, s2 = sorted((int(x) for x in lens), reverse=True)
    W, left = 520, 50
    closes = s1 + s2 > base
    if closes:
        xa = (s1 * s1 - s2 * s2 + base * base) / (2 * base)
        h = math.sqrt(max(s1 * s1 - xa * xa, 0))
        k = min(420 / base, 215 / h)
    else:
        h, k = 0, 420 / base
    left = (W - base * k) / 2
    top = 40 if closes else 60
    yb = top + h * k + 30
    x0, x1 = left, left + base * k
    body = _stick(x0, yb, x1, yb, GOLD)
    body += T((x0 + x1) / 2, yb + 34, f'{base}', 17, weight='bold')
    if closes:
        px, py = x0 + xa * k, yb - h * k
        body += _stick(x0, yb, px, py, SKY) + _stick(x1, yb, px, py, ROSE)
        body += C(px, py, 6, fill=INK)
        body += T((x0 + px) / 2 - 16, (yb + py) / 2, f'{s1}', 17, weight='bold')
        body += T((x1 + px) / 2 + 16, (yb + py) / 2, f'{s2}', 17, weight='bold')
        verdict = f'{s1} + {s2} = {s1 + s2} is more than {base}: the ends meet'
    else:
        yy = yb - 46
        body += _stick(x0, yy, x0 + s1 * k, yy, SKY) + _stick(x1, yy, x1 - s2 * k, yy, ROSE)
        body += L(x0, yy + 9, x0, yb - 9, sw=1.4, dash='3 3') + L(x1, yy + 9, x1, yb - 9, sw=1.4, dash='3 3')
        gap = base - s1 - s2
        if gap > 0:
            body += L(x0 + s1 * k, yy, x1 - s2 * k, yy, sw=1.6, dash='5 4')
            body += T((x0 + s1 * k + x1 - s2 * k) / 2, yy - 14, f'gap {gap}', 15, weight='bold')
        body += T(x0 + s1 * k / 2, yy - 14, f'{s1}', 17, weight='bold') + T(x1 - s2 * k / 2, yy - 14, f'{s2}', 17, weight='bold')
        verdict = (f'{s1} + {s2} = {s1 + s2} is not more than {base}: the ends cannot meet' if gap else
                   f'{s1} + {s2} = {s1 + s2} is exactly {base}: the sticks lie flat, no triangle')
    body += T(W / 2, yb + 62, verdict, 16, weight='bold')
    return svg(W, int(yb + 76), body, f'sticks of length {base}, {s1} and {s2}: ' + verdict), f'sticks {base}, {s1}, {s2}'


def cycle3(a='paper', b='rock', c='scissors'):
    """Three things where each beats the next and the last beats the first."""
    W, H = 440, 296
    cx, cy, r = 220, 150, 100
    pts = [(cx + r * math.cos(math.radians(an)), cy + r * math.sin(math.radians(an))) for an in (-90, 30, 150)]
    names = [a, b, c]
    hw, hh = 48, 20

    def edge(p, q, margin=8):                      # where the line from p to q leaves the box around p
        dx, dy = q[0] - p[0], q[1] - p[1]
        t = min((hw + margin) / abs(dx) if dx else 1e9, (hh + margin) / abs(dy) if dy else 1e9)
        return p[0] + dx * t, p[1] + dy * t

    body = ''
    for i in range(3):
        p, q = pts[i], pts[(i + 1) % 3]
        sx, sy = edge(p, q)
        ex, ey = edge(q, p)
        body += A(sx, sy, ex, ey, sw=2.4, head=13)
        mx, my = (sx + ex) / 2, (sy + ey) / 2
        vx, vy = mx - cx, my - cy
        d = math.hypot(vx, vy)
        body += T(mx + vx / d * 30, my + vy / d * 18 + 4, 'beats', 14, fill='#333')
    for (x, y), nm, col in zip(pts, names, (GOLD, SKY, ROSE)):
        body += R(x - hw, y - hh, 2 * hw, 2 * hh, fill=col, sw=2.4, rx=10)
        body += T(x, y + 6, nm, 17, weight='bold')
    body += T(W / 2, H - 8, 'each one beats the next, and the last beats the first', 14, fill='#333')
    return svg(W, H, body, f'{a} beats {b}, {b} beats {c}, and {c} beats {a}: a circle with no smallest'), f'{a}, {b}, {c} in a circle'

def branch(cond='x < 0 ?', yes='flip the sign', no='keep it'):
    """A decision diamond with a yes road and a no road that meet again."""
    W, H = 520, 270
    body = f'<polygon points="260,12 400,62 260,112 120,62" fill="{GOLD}" stroke="{INK}" stroke-width="2.4" stroke-linejoin="round"/>'
    body += T(260, 68, cond, 17, weight='bold')
    body += P('M150 74 L110 74 L110 150', sw=2.2) + A(110, 140, 110, 154, head=11)
    body += P('M370 74 L410 74 L410 150', sw=2.2) + A(410, 140, 410, 154, head=11)
    body += T(96, 100, 'yes', 15, anchor='end', weight='bold') + T(424, 100, 'no', 15, anchor='start', weight='bold')
    body += R(30, 156, 160, 44, fill=MINT, sw=2.4, rx=8) + T(110, 184, yes, 16, weight='bold')
    body += R(330, 156, 160, 44, fill=ROSE, sw=2.4, rx=8) + T(410, 184, no, 16, weight='bold')
    body += P('M110 200 L110 224 L260 224', sw=2.2) + P('M410 200 L410 224 L260 224', sw=2.2)
    body += A(260, 224, 260, 252, head=11)
    body += T(260, 266, 'carry on with the rest of the program', 14, fill='#333')
    return svg(W, H, body, f'a decision: {cond} if yes then {yes}, if no then {no}, then both roads meet again'), 'a branch: two roads that meet again'


def _clip(poly, f):
    """Keep the part of a polygon where f(point) >= 0 (one straight cut)."""
    out = []
    for i, p in enumerate(poly):
        q = poly[(i + 1) % len(poly)]
        fp, fq = f(p), f(q)
        if fp >= 0:
            out.append(p)
        if (fp >= 0) != (fq >= 0):
            t = fp / (fp - fq)
            out.append((p[0] + t * (q[0] - p[0]), p[1] + t * (q[1] - p[1])))
    return out


def boundary(*names):
    """Panels with the four corner points. One straight line, if there is one, cuts the yes points from the no points."""
    rules = {'and': (2, 'AND', 'x1 + x2 \u2265 2', (0, 0, 0, 1)), 'or': (1, 'OR', 'x1 + x2 \u2265 1', (0, 1, 1, 1)),
             'xor': (None, 'XOR', 'no line works', (0, 1, 1, 0))}
    n = len(names)
    pw, gap = 196, 12
    W = n * pw + (n - 1) * gap + 12
    body = ''
    lo, hi, u = -0.45, 1.55, 90
    for i, nm in enumerate(names):
        thr, title, rule, outs = rules[nm]
        ox = 6 + i * (pw + gap)
        oy = 34
        X = lambda v: ox + 16 + (v - lo) * u            # noqa: E731
        Y = lambda v: oy + 4 + (hi - v) * u             # noqa: E731
        body += T(ox + pw / 2, 18, f'{title}: {rule}', 14, weight='bold')
        box = [(X(lo), Y(lo)), (X(hi), Y(lo)), (X(hi), Y(hi)), (X(lo), Y(hi))]
        body += R(ox + 16, oy + 4, 2 * u, 2 * u, fill='#fff', sw=2, rx=0)
        if thr is not None:
            poly = _clip([(lo, lo), (hi, lo), (hi, hi), (lo, hi)], lambda p: p[0] + p[1] - thr)
            body += f'<polygon points="{" ".join(f"{X(px):g},{Y(py):g}" for px, py in poly)}" fill="{MINT}" stroke="none"/>'
            body += R(ox + 16, oy + 4, 2 * u, 2 * u, fill='none', sw=2, rx=0)
            xa, xb = max(lo, thr - hi), min(hi, thr - lo)
            body += L(X(xa), Y(thr - xa), X(xb), Y(thr - xb), sw=3)
        body += A(X(lo), Y(0), X(hi) - 2, Y(0), sw=1.2, head=7) + A(X(0), Y(lo), X(0), Y(hi) + 2, sw=1.2, head=7)
        body += T(X(hi) - 6, Y(0) + 15, 'x1', 12, anchor='end') + T(X(0) + 8, Y(hi) + 14, 'x2', 12, anchor='start')
        for k, (px, py) in enumerate(((0, 0), (0, 1), (1, 0), (1, 1))):
            yes = outs[k] == 1
            body += C(X(px), Y(py), 12, fill=INK if yes else '#fff', sw=2.4)
            body += T(X(px), Y(py) + 5, '1' if yes else '0', 14, fill='#fff' if yes else INK, weight='bold')
        if thr is None:
            body += T(ox + 16 + u, oy + 2 * u + 24, 'no straight line puts the two', 12, fill='#333')
            body += T(ox + 16 + u, oy + 2 * u + 38, 'dark dots on one side', 12, fill='#333')
        else:
            body += T(ox + 16 + u, oy + 2 * u + 24, 'green = the yes side', 12, fill='#333')
    H = 34 + 2 * u + 82
    body += T(W / 2, H - 22, 'dark dot = output 1 \u00b7 white dot = output 0', 12, fill='#333')
    body += T(W / 2, H - 8, 'the four dots are the inputs (0,0) (0,1) (1,0) (1,1)', 12, fill='#333')
    return svg(W, H, body, 'the four input points of a two-input gate, with the straight line that a single threshold draws'), \
        'what a single threshold can cut'


def relu3():
    """ReLU(x), ReLU(-x) and their sum, which is |x|."""
    pw, gap = 150, 46
    W = 3 * pw + 2 * gap + 12
    body = ''
    titles = ['max(0, x)', 'max(0, \u2212x)', '|x|']
    funcs = [lambda x: max(0, x), lambda x: max(0, -x), lambda x: abs(x)]
    for i in range(3):
        ox, oy = 6 + i * (pw + gap), 34
        sx, sy = 20, 28
        X = lambda v: ox + pw / 2 + v * sx              # noqa: E731
        Y = lambda v: oy + 96 - v * sy                  # noqa: E731
        body += T(ox + pw / 2, 18, titles[i], 15, weight='bold')
        body += R(ox, oy, pw, 112, fill='#fff', sw=1.6, rx=0)
        body += A(ox + 4, Y(0), ox + pw - 3, Y(0), sw=1.2, head=7) + A(X(0), oy + 108, X(0), oy + 3, sw=1.2, head=7)
        pts = ' '.join(f'{X(v):g},{Y(funcs[i](v)):g}' for v in (-3, 0, 3))
        body += f'<polyline points="{pts}" fill="none" stroke="{INK}" stroke-width="3.4" stroke-linejoin="round"/>'
        for v in (-3, 0, 3):
            body += L(X(v), Y(0) - 4, X(v), Y(0) + 4, sw=1.4) + T(X(v), Y(0) + 17, str(v) if v >= 0 else '\u2212' + str(-v), 12)
        if i < 2:
            body += T(ox + pw + gap / 2, oy + 66, '+' if i == 0 else '=', 26, weight='bold')
    return svg(W, 160, body, 'three small graphs: the kink max(0,x), its mirror max(0,-x), and their sum, the V shape |x|'), 'two kinks make a V'

def _switch(x, y, w, closed, label=''):
    out = C(x, y, 4.5, fill=INK) + C(x + w, y, 4.5, fill=INK)
    if closed:
        out += L(x, y, x + w, y, sw=3)
    else:
        ang = math.radians(30)
        out += L(x, y, x + w * math.cos(ang), y - w * math.sin(ang), sw=3)
    if label:
        out += T(x + w / 2, y + 26, label, 15, weight='bold')
    return out


def _lamp(x, y):
    r = 15
    return (C(x, y, r, fill=PALE, sw=2.4) + L(x - 10.6, y - 10.6, x + 10.6, y + 10.6, sw=2) + L(x - 10.6, y + 10.6, x + 10.6, y - 10.6, sw=2))


def _battery(x, y):
    return L(x - 10, y - 12, x + 10, y - 12, sw=2.6) + L(x - 5, y + 2, x + 5, y + 2, sw=5)


def circuits():
    """Three small circuits: two switches in a row, two switches side by side, one switch that is normally closed."""
    pw, gap = 214, 8
    W = 3 * pw + 2 * gap
    body = ''
    heads = [('AND: in a row', ('the lamp is on only if', 'A and B are both pressed')),
             ('OR: side by side', ('the lamp is on if A or B', '(or both) is pressed')),
             ('NOT: normally closed', ('the lamp is on', 'until A is pressed'))]
    for i in range(3):
        ox = i * (pw + gap)
        body += R(ox + 2, 2, pw - 4, 272, fill='#fff', sw=1.6, rx=8)
        body += T(ox + pw / 2, 26, heads[i][0], 16, weight='bold')
        top, bot = 96, 196
        bx, lx = ox + 26, ox + pw - 30
        body += L(bx, top, bx, bot - 20, sw=2.4) + L(bx, bot - 10 + 2, bx, bot, sw=2.4)
        body += _battery(bx, (top + bot) / 2 - 14)
        body += L(bx, bot, lx, bot, sw=2.4) + L(lx, bot, lx, bot - 55, sw=2.4) + L(lx, top, lx, bot - 85, sw=2.4)
        body += _lamp(lx, (top + bot) / 2 + 2)
        if i == 0:
            body += L(bx, top, ox + 52, top, sw=2.4) + _switch(ox + 52, top, 40, False, 'A')
            body += L(ox + 92, top, ox + 112, top, sw=2.4) + _switch(ox + 112, top, 40, False, 'B') + L(ox + 152, top, lx, top, sw=2.4)
        elif i == 1:
            ya, yb2 = top - 28, top + 34
            jl, jr = ox + 56, ox + 150
            body += L(bx, top, jl, top, sw=2.4) + L(jl, ya, jl, yb2, sw=2.4) + L(jr, ya, jr, yb2, sw=2.4) + L(jr, top, lx, top, sw=2.4)
            body += L(jl, ya, jl + 8, ya, sw=2.4) + _switch(jl + 8, ya, 70, False) + L(jl + 78, ya, jr, ya, sw=2.4)
            body += L(jl, yb2, jl + 8, yb2, sw=2.4) + _switch(jl + 8, yb2, 70, False) + L(jl + 78, yb2, jr, yb2, sw=2.4)
            body += T(jl - 13, ya + 5, 'A', 15, weight='bold') + T(jl - 13, yb2 + 5, 'B', 15, weight='bold')
        else:
            body += L(bx, top, ox + 76, top, sw=2.4) + _switch(ox + 76, top, 66, True, 'A') + L(ox + 142, top, lx, top, sw=2.4)
        body += T(ox + pw / 2, 228, heads[i][1][0], 13, fill='#222') + T(ox + pw / 2, 244, heads[i][1][1], 13, fill='#222')
        body += T(ox + pw / 2, 261, '(lever touching: pressing breaks it)' if i == 2 else '(levers shown not pressed)', 11, fill='#555')
    return svg(W, 280, body, 'three circuits with a battery, switches and a lamp: switches in a row make AND, side by side make OR, a normally closed switch makes NOT'), \
        'series is AND, parallel is OR, normally closed is NOT'


def _gate_body(kind, x, y, w=54, h=50):
    """Draw a gate symbol with its top-left at (x, y). Returns (svg, input pins, output pin)."""
    base = kind.replace('n', '', 1) if kind in ('nand', 'nor') else kind
    bubble = kind in ('nand', 'nor', 'xnor', 'not')
    body = ''
    if kind == 'not':
        body += P(f'M{x} {y} L{x + 40} {y + h / 2} L{x} {y + h} Z', fill='#fff', sw=2.4)
        ox = x + 40
    elif base == 'and':
        body += P(f'M{x} {y} H{x + w - h / 2} A{h / 2} {h / 2} 0 0 1 {x + w - h / 2} {y + h} H{x} Z', fill='#fff', sw=2.4)
        ox = x + w
    else:
        body += P(f'M{x} {y} Q{x + w * .62} {y} {x + w} {y + h / 2} Q{x + w * .62} {y + h} {x} {y + h} Q{x + 14} {y + h / 2} {x} {y} Z', fill='#fff', sw=2.4)
        ox = x + w
        if kind in ('xor', 'xnor'):
            body += P(f'M{x - 8} {y} Q{x + 6} {y + h / 2} {x - 8} {y + h}', sw=2.4)
    if bubble:
        body += C(ox + 5, y + h / 2, 5, fill='#fff', sw=2.2)
        ox += 10
    if kind == 'not':
        pins = [(x - 14, y + h / 2)]
        body += L(x - 14, y + h / 2, x, y + h / 2, sw=2.2)
    else:
        pins = [(x - 14, y + h * .26), (x - 14, y + h * .74)]
        inset = 8 if kind in ('or', 'nor') else (14 if kind in ('xor', 'xnor') else 0)
        for px, py in pins:
            body += L(px, py, x + (inset if kind in ('or', 'nor', 'xor', 'xnor') else 0) - (8 if kind in ('xor', 'xnor') else 0) + (3 if kind in ('or', 'nor') else 0), py, sw=2.2)
    body += L(ox, y + h / 2, ox + 16, y + h / 2, sw=2.2)
    return body, pins, (ox + 16, y + h / 2)


def gates():
    """The seven gates with their symbols and what they answer for a, b = 00, 01, 10, 11."""
    cells = [('AND', 'and', '0001', 'both'), ('OR', 'or', '0111', 'at least one'), ('NOT', 'not', '10', 'the opposite'),
             ('NAND', 'nand', '1110', 'not both'), ('NOR', 'nor', '1000', 'neither'),
             ('XOR', 'xor', '0110', 'exactly one: different'), ('XNOR', 'xnor', '1001', 'same')]
    cw, ch = 158, 128
    W, H = 4 * cw + 8, 2 * ch + 40
    body = ''
    for i, (nm, kind, outs, say) in enumerate(cells):
        ox, oy = 4 + (i % 4) * cw, 6 + (i // 4) * ch
        body += R(ox, oy, cw - 6, ch - 8, fill='#fff', sw=1.5, rx=8)
        body += T(ox + (cw - 6) / 2, oy + 20, nm, 16, weight='bold')
        sv, _, _ = _gate_body(kind, ox + 38, oy + 32)
        body += sv
        body += T(ox + (cw - 6) / 2, oy + 102, 'a b = ' + ('00 01 10 11' if kind != 'not' else '0 1'), 11, fill='#444')
        body += T(ox + (cw - 6) / 2, oy + 117, 'out  = ' + ' '.join([outs[j:j + 2] for j in range(0, len(outs), 2)]) if False else
                  'out  = ' + ('  '.join(outs) if kind != 'not' else '  '.join(outs)), 12, weight='bold', mono=True)
    body += T(4 + 3.5 * cw, 6 + ch + 54, 'says: ' , 1, fill='#fff')
    ox, oy = 4 + 3 * cw, 6 + ch
    body += R(ox, oy, cw - 6, ch - 8, fill=PALE, sw=1.5, rx=8)
    body += T(ox + (cw - 6) / 2, oy + 30, 'In words', 15, weight='bold')
    for j, ln in enumerate(['AND: both', 'OR: at least one', 'NAND: not both', 'NOR: neither', 'XOR: different', 'XNOR: same']):
        body += T(ox + 12, oy + 50 + j * 13.5, ln, 11.5, anchor='start')
    body += T(W / 2, H - 10, 'out = the answer for the four pairs of inputs a, b = 00, 01, 10, 11 (NOT has one input)', 12, fill='#333')
    return svg(W, H, body, 'the seven gates AND, OR, NOT, NAND, NOR, XOR and XNOR as symbols, with what each answers'), 'the seven gates'


def halfadder():
    """A half adder: XOR gives the sum bit, AND gives the carry bit."""
    W, H = 440, 232
    body = T(20, 70, 'a', 18, weight='bold') + T(20, 134, 'b', 18, weight='bold')
    ya, yb = 66, 130
    x_a, x_b = 92, 120
    body += L(34, ya, x_a, ya, sw=2.2) + L(34, yb, x_b, yb, sw=2.2)
    gx, gy1, gy2 = 210, 36, 138
    s1, p1, o1 = _gate_body('xor', gx, gy1)
    s2, p2, o2 = _gate_body('and', gx, gy2)
    body += s1 + s2
    body += L(x_a, ya, x_a, p2[0][1], sw=2.2) + L(x_b, yb, x_b, p2[1][1], sw=2.2)
    body += L(x_a, p1[0][1], p1[0][0], p1[0][1], sw=2.2) + L(x_a, p2[0][1], p2[0][0], p2[0][1], sw=2.2)
    body += L(x_b, p1[1][1], p1[1][0], p1[1][1], sw=2.2) + L(x_b, p2[1][1], p2[1][0], p2[1][1], sw=2.2)
    body += L(x_a, ya, x_a, p1[0][1], sw=2.2) + L(x_b, p1[1][1], x_b, yb, sw=2.2)
    for (px, py) in ((x_a, ya), (x_a, p1[0][1]), (x_a, p2[0][1]), (x_b, yb), (x_b, p1[1][1]), (x_b, p2[1][1])):
        body += C(px, py, 3.6, fill=INK)
    body += T(o1[0] + 12, o1[1] + 5, 'sum', 17, anchor='start', weight='bold') + T(o2[0] + 12, o2[1] + 5, 'carry', 17, anchor='start', weight='bold')
    body += T(gx + 24, gy1 - 6, 'XOR', 13, fill='#333') + T(gx + 24, gy2 - 6, 'AND', 13, fill='#333')
    body += T(W / 2, H - 6, 'a + b: the sum bit is a XOR b, the carry bit is a AND b', 14, weight='bold')
    return svg(W, H, body, 'a half adder: an XOR gate gives the sum bit and an AND gate gives the carry bit'), 'a half adder'


def bitop(a='12', b='10', op='and', width='4'):
    """Two numbers as columns of bits, and the answer of one gate applied to every column at once."""
    a, b, n = int(a), int(b), int(width)
    fn = {'and': lambda p, q: p & q, 'or': lambda p, q: p | q, 'xor': lambda p, q: p ^ q}[op]
    sym = {'and': '&', 'or': '|', 'xor': '^'}[op]
    r = fn(a, b)
    cw, left = 46, 120
    W = max(left + n * cw + 150, 520)
    body = ''
    for i in range(n):
        p = n - 1 - i
        body += T(left + i * cw + cw / 2, 20, str(2 ** p), 13, fill='#444')

    def weights(v):
        ws = [str(2 ** p) for p in range(n - 1, -1, -1) if (v >> p) & 1]
        return '= ' + (' + '.join(ws) if ws else '0')
    for row, (val, y, label) in enumerate(((a, 30, str(a)), (b, 78, f'{sym}  {b}'), (r, 142, f'=  {r}'))):
        body += T(left - 12, y + 24, label, 19, anchor='end', weight='bold')
        for i in range(n):
            bit = (val >> (n - 1 - i)) & 1
            fill = (MINT if bit else '#fff') if row == 2 else (PALE if bit else '#fff')
            body += R(left + i * cw + 3, y, cw - 6, 36, fill=fill, sw=2.2, rx=4)
            body += T(left + i * cw + cw / 2, y + 26, str(bit), 20, weight='bold')
        body += T(left + n * cw + 14, y + 24, weights(val), 15, anchor='start', fill='#333')
    body += L(left - 4, 126, left + n * cw, 126, sw=2.6)
    body += T(W / 2, 202, f'{a} {sym} {b} = {r}: the gate works on each column alone', 15, weight='bold')
    return svg(W, 214, body, f'{a} {sym} {b} = {r}, shown bit by bit'), f'{a} {sym} {b}'

def shift(value='5', k='2', width='8'):
    """A number's bits slid left by 0, 1, ... k places: each slide doubles it."""
    v, k, n = int(value), int(k), int(width)
    cw, left = 40, 150
    W = left + n * cw + 130
    body = ''
    for i in range(n):
        body += T(left + i * cw + cw / 2, 18, str(2 ** (n - 1 - i)), 12, fill='#444')
    for j in range(k + 1):
        y = 28 + j * 58
        val = v << j
        label = f'{v}' if j == 0 else f'{v} << {j}'
        body += T(left - 12, y + 24, label, 18, anchor='end', weight='bold')
        for i in range(n):
            bit = (val >> (n - 1 - i)) & 1
            body += R(left + i * cw + 2, y, cw - 4, 34, fill=GOLD if bit else '#fff', sw=2, rx=4)
            body += T(left + i * cw + cw / 2, y + 25, str(bit), 19, weight='bold')
        body += T(left + n * cw + 12, y + 24, f'= {val}' + ('' if j == 0 else f'  (\u00d7 {2 ** j})'), 16, anchor='start', weight='bold')
    H = 28 + (k + 1) * 58 + 22
    body += T(W / 2, H - 6, 'each shift: every bit moves one place left, the number doubles', 13, weight='bold')
    return svg(W, H, body, f'{v} with its bits shifted left by 0 to {k} places, doubling each time'), f'{v} shifted left'


# ---------------------------------------------------------------------------------------------------------------
# the maths shelf

def growth():
    """Five growth curves for n = 1 to 10, the y axis cut at 60 steps."""
    left, bottom, w, h, top_y = 64, 262, 450, 224, 60.0
    X = lambda n: left + (n - 1) / 9 * w                                 # noqa: E731
    Y = lambda v: bottom - min(v, top_y) / top_y * h                      # noqa: E731
    body = L(left, bottom, left + w + 3, bottom, sw=2) + L(left, bottom, left, bottom - h - 10, sw=2)
    for v in (0, 20, 40, 60):
        body += L(left - 5, Y(v), left, Y(v)) + L(left, Y(v), left + w, Y(v), stroke='#bbb', sw=1)
        body += T(left - 10, Y(v) + 5, str(v), 13, anchor='end')
    for n in range(1, 11):
        body += L(X(n), bottom, X(n), bottom + 5) + T(X(n), bottom + 21, str(n), 13)
    body += T(left + w / 2, bottom + 44, 'n  (how big the input is)', 14, weight='bold')
    body += T(18, bottom - h / 2, 'steps', 14, weight='bold', extra=f' transform="rotate(-90 18 {bottom - h / 2:g})"')
    curves = [('constant', lambda n: 1.0, '#777', '', 'O(1)'), ('log', lambda n: math.log2(n), '#1f6f2a', '8 5', 'O(log n)'),
              ('linear', lambda n: n, '#1a56b8', '', 'O(n)'), ('square', lambda n: n * n, '#b35a00', '', 'O(n^{2})'),
              ('double', lambda n: 2.0 ** n, '#b3203f', '', 'O(2^{n})')]
    where = {'constant': (X(10) + 8, bottom + 5, 'start'), 'log': (X(10) + 8, bottom - math.log2(10) / top_y * h + 3, 'start'),
             'linear': (X(10) + 8, bottom - 10 / top_y * h + 5, 'start')}
    for name, f, col, dash, label in curves:
        pts, n = [], 1.0
        while n <= 10.0001:
            v = f(n)
            if v > top_y:
                n2 = {'square': math.sqrt(top_y), 'double': math.log2(top_y)}[name]
                pts.append((n2, top_y))
                break
            pts.append((n, v))
            n += 0.05
        d = 'M' + ' L'.join(f'{X(a):.1f} {Y(b):.1f}' for a, b in pts)
        body += P(d, stroke=col, sw=3.2, extra=f'stroke-dasharray="{dash}"' if dash else '')
        ex, ey = pts[-1]
        if name in where:
            lx, ly, anchor = where[name]
        elif name == 'square':
            lx, ly, anchor = X(ex) + 10, Y(ey) + 5, 'start'
        else:
            lx, ly, anchor = X(ex) - 6, Y(ey) - 9, 'middle'
        body += T(lx, ly, label, 15, anchor=anchor, weight='bold', fill=col)
    return svg(640, 320, body, 'five growth curves: constant, logarithmic, linear, quadratic and doubling'), 'growth curves'


def venn(only_a='1 2', both='3 4', only_b='5'):
    """Two overlapping circles; the three regions carry the given items."""
    W, H, r = 560, 270, 104
    ax, bx, cy = 205, 355, 135
    body = C(ax, cy, r, fill=SKY, sw=2.4) + C(bx, cy, r, fill=GOLD, sw=2.4)
    body += f'<clipPath id="cl"><circle cx="{ax}" cy="{cy}" r="{r}"/></clipPath>'
    body += f'<circle cx="{bx}" cy="{cy}" r="{r}" fill="{MINT}" stroke="{INK}" stroke-width="2.4" clip-path="url(#cl)"/>'
    body += C(ax, cy, r, fill='none', sw=2.4) + C(bx, cy, r, fill='none', sw=2.4)
    body += T(ax - 44, 30, 'A', 22, weight='bold') + T(bx + 44, 30, 'B', 22, weight='bold')
    items = lambda s: ', '.join(s.split())                                # noqa: E731
    body += T(ax - 50, cy + 6, items(only_a), 21, weight='bold') + T((ax + bx) / 2, cy + 6, items(both), 21, weight='bold')
    body += T(bx + 50, cy + 6, items(only_b), 21, weight='bold')
    body += T(ax - 50, cy + 34, 'A only', 14) + T((ax + bx) / 2, cy + 34, 'both', 14) + T(bx + 50, cy + 34, 'B only', 14)
    body += T((ax + bx) / 2, H - 6, 'both = A \u2229 B     everything = A \u222a B', 15, weight='bold')
    return svg(W, H, body, f'two overlapping circles: {items(only_a)} only in A, {items(both)} in both, {items(only_b)} only in B'), 'two sets'


def _axes(x0, y0, u, xlo, xhi, ylo, yhi, grid=True):
    body = ''
    for i in range(xlo, xhi + 1):
        if grid:
            body += L(x0 + i * u, y0 - yhi * u, x0 + i * u, y0 - ylo * u, stroke='#c2c2c2', sw=1)
        body += L(x0 + i * u, y0 - 4, x0 + i * u, y0 + 4)
        if i:
            body += T(x0 + i * u, y0 + 20, str(i).replace('-', '\u2212'), 12, fill='#444')
    for j in range(ylo, yhi + 1):
        if grid:
            body += L(x0 + xlo * u, y0 - j * u, x0 + xhi * u, y0 - j * u, stroke='#c2c2c2', sw=1)
        body += L(x0 - 4, y0 - j * u, x0 + 4, y0 - j * u)
        if j:
            body += T(x0 - 9, y0 - j * u + 4, str(j).replace('-', '\u2212'), 12, anchor='end', fill='#444')
    body += A(x0 + xlo * u - 6, y0, x0 + xhi * u + 12, y0, sw=1.8) + A(x0, y0 - ylo * u + 6, x0, y0 - yhi * u - 12, sw=1.8)
    return body


def vec(x='3', y='4'):
    """An arrow from the origin to (x, y), with its two legs and its length."""
    x, y = int(x), int(y)
    u, x0, y0 = 46, 52, 270
    body = _axes(x0, y0, u, 0, max(x, 4) + 1, 0, max(y, 4) + 1)
    px, py = x0 + x * u, y0 - y * u
    body += L(x0, y0, px, y0, stroke='#777', sw=2.4, dash='6 4') + L(px, y0, px, py, stroke='#777', sw=2.4, dash='6 4')
    body += A(x0, y0, px, py, sw=3.4, head=13)
    ln = math.hypot(x, y)
    ln_text = str(int(round(ln))) if abs(ln - round(ln)) < 1e-9 else f'{ln:.2f}'
    body += C(px, py, 5, fill=INK)
    body += T(px + 10, py - 8, f'({x}, {y})', 17, anchor='start', weight='bold')
    body += T((x0 + px) / 2, y0 + 38, f'{x} across', 15, weight='bold')
    body += T(px + 12, (y0 + py) / 2 + 5, f'{y} up', 15, anchor='start', weight='bold')
    dx, dy = (px - x0) / (ln * u), (py - y0) / (ln * u)
    mx, my = (x0 + px) / 2 + 17 * dy, (y0 + py) / 2 - 17 * dx
    ang = math.degrees(math.atan2(dy, dx))
    body += T(mx, my, f'length {ln_text}', 16, weight='bold', extra=f' transform="rotate({ang:.1f} {mx:.1f} {my:.1f})"')
    W, H = x0 + (max(x, 4) + 1) * u + 60, y0 + 52
    return svg(W, H, body, f'the vector ({x}, {y}) drawn as an arrow of length {ln_text}'), f'vector ({x}, {y})'


def rotate(x='3', y='1'):
    """A point and the same point after a quarter turn anticlockwise: (x, y) becomes (-y, x)."""
    x, y = int(x), int(y)
    u, x0, y0 = 40, 190, 176
    body = _axes(x0, y0, u, -4, 4, -4, 4)
    r = math.hypot(x, y) * u
    body += C(x0, y0, r, fill='none', stroke='#999', sw=1.4)
    a0 = math.atan2(y, x)
    pts = [(x0 + r * math.cos(a0 + k * math.pi / 2 / 24), y0 - r * math.sin(a0 + k * math.pi / 2 / 24)) for k in range(25)]
    body += P('M' + ' L'.join(f'{a:.1f} {b:.1f}' for a, b in pts[:-3]), stroke='#b3203f', sw=3)
    body += A(pts[-4][0], pts[-4][1], pts[-1][0], pts[-1][1], stroke='#b3203f', sw=3, head=12)
    px, py, qx, qy = x0 + x * u, y0 - y * u, x0 - y * u, y0 - x * u
    body += A(x0, y0, px, py, sw=2.6, head=11) + A(x0, y0, qx, qy, sw=2.6, head=11)
    body += C(px, py, 5, fill=INK) + C(qx, qy, 5, fill=INK)
    body += T(px + 9, py + 20, f'({x}, {y})', 16, anchor='start', weight='bold')
    body += T(qx - 8, qy - 10, f'({-y}, {x})'.replace('-', '\u2212'), 16, anchor='end', weight='bold')
    body += T(x0 + r * .72, y0 - r * .72 - 14, 'quarter turn', 14, weight='bold', fill='#b3203f')
    return svg(380, 360, body, f'the point ({x}, {y}) turned a quarter turn to ({-y}, {x})'), 'a quarter turn'


def graph(*edges):
    """Nodes on a circle, joined by the edges given as 'a-b' words; each node shows its degree."""
    es = [tuple(int(v) for v in e.split('-')) for e in edges]
    nodes = sorted({v for e in es for v in e})
    n = len(nodes)
    cx, cy, R = 280, 160, 100
    pos = {v: (cx + R * math.cos(-math.pi / 2 + 2 * math.pi * i / n), cy + R * math.sin(-math.pi / 2 + 2 * math.pi * i / n))
           for i, v in enumerate(nodes)}
    body = ''
    for a, b in es:
        body += L(*pos[a], *pos[b], sw=3)
    for v in nodes:
        x, y = pos[v]
        deg = sum(v in e for e in es)
        body += C(x, y, 19, fill=GOLD, sw=2.4) + T(x, y + 6, str(v), 18, weight='bold')
        ux, uy = (x - cx) / R, (y - cy) / R
        if ux > 0.3:
            body += T(x + 28, y + 5, f'degree {deg}', 14, anchor='start', fill='#444')
        elif ux < -0.3:
            body += T(x - 28, y + 5, f'degree {deg}', 14, anchor='end', fill='#444')
        else:
            body += T(x, y + (44 if uy > 0 else -30), f'degree {deg}', 14, fill='#444')
    return svg(560, 310, body, f'a graph with {n} nodes and {len(es)} edges'), 'a small graph'


def fitline():
    """Four points, the line y = 0.8x + 1.5 and the miss at each point."""
    pts = [(1, 2), (2, 3), (3, 5), (4, 4)]
    u, x0, y0 = 52, 64, 344
    body = _axes(x0, y0, u, 0, 5, 0, 6)
    body += L(x0, y0 - 1.5 * u, x0 + 5 * u, y0 - 5.5 * u, sw=3.4, stroke='#1a56b8')
    body += T(x0 + 5 * u + 8, y0 - 5.5 * u + 5, 'y = 0.8x + 1.5', 15, anchor='start', weight='bold', fill='#1a56b8')
    for px, py in pts:
        pred = 0.8 * px + 1.5
        body += L(x0 + px * u, y0 - py * u, x0 + px * u, y0 - pred * u, stroke='#b3203f', sw=3, dash='5 3')
        miss = pred - py
        side = (-10, 'end') if miss < 0 else (10, 'start')          # keep the words clear of the next dashed line
        body += T(x0 + px * u + side[0], y0 - (py + pred) / 2 * u + 5, f'{miss:+.1f}'.replace('-', '\u2212'), 15, anchor=side[1], weight='bold', fill='#b3203f')
    for px, py in pts:
        body += C(x0 + px * u, y0 - py * u, 7, fill=INK)
    body += T(x0 + 5 * u + 22, y0 + 5, 'x', 15, weight='bold') + T(x0 - 16, y0 - 6 * u - 14, 'y', 15, weight='bold')
    body += T(x0 + 2.5 * u + 30, y0 + 46, 'red numbers: the miss (prediction minus truth)', 14, fill='#b3203f', weight='bold')
    return svg(560, 400, body, 'four points, the best straight line through them, and the vertical miss at each point'), 'a fitted line'


def varbox(*items):
    """Rows of named boxes. Write  name=value  for a box; a lone  ->  starts the next row (the state after a step).
    A box whose value differs from the box above it is shaded and marked."""
    rows, cur = [], []
    for it in items:
        if it == '->':
            rows.append(cur)
            cur = []
        else:
            nm, _, val = it.partition('=')
            cur.append((nm, val))
    rows.append(cur)
    bw, gap, left, rh = 96, 14, 86, 92
    n = max(len(r) for r in rows)
    W = left + n * (bw + gap) + 10
    H = 20 + len(rows) * rh + 8
    body = ''
    for ri, row in enumerate(rows):
        y = 18 + ri * rh
        lab = 'before' if ri == 0 else ('after' if len(rows) == 2 else f'step {ri}')
        body += T(8, y + 52, lab, 13, anchor='start', fill='#444')
        for ci, (nm, val) in enumerate(row):
            x = left + ci * (bw + gap)
            changed = ri > 0 and ci < len(rows[ri - 1]) and rows[ri - 1][ci][1] != val
            body += T(x + bw / 2, y + 12, nm, 15, weight='bold', mono=True)
            body += R(x, y + 20, bw, 44, fill=GOLD if changed else '#fff', sw=2.4 if changed else 1.8, rx=6)
            body += T(x + bw / 2, y + 50, val, 20, weight='bold')
            if changed:
                body += T(x + bw / 2, y + 80, 'new value', 12, fill='#333')
        if ri + 1 < len(rows):
            body += A(left - 30, y + 66, left - 30, y + rh + 10, sw=1.6, head=8)
    alt = 'boxes with names and values: ' + ' then '.join(', '.join(f'{a} holds {b}' for a, b in r) for r in rows)
    return svg(W, H, body, alt), 'named boxes before and after a step'


def loopflow(cond='i \u2264 5 ?', setup='total = 0, i = 1', step='total = total + i/i = i + 1', done='use total'):
    """The loop as a flow chart: set up once, ask, do the step, go back to the question; leave when the answer is no."""
    W, H = 540, 300
    body = R(80, 8, 240, 40, fill=SKY, sw=2.2, rx=8) + T(200, 34, 'set up: ' + setup, 15, weight='bold')
    body += A(200, 48, 200, 84, sw=2.2, head=11)
    body += f'<polygon points="200,84 310,132 200,180 90,132" fill="{GOLD}" stroke="{INK}" stroke-width="2.4" stroke-linejoin="round"/>'
    body += T(200, 138, cond, 17, weight='bold')
    body += A(200, 180, 200, 214, sw=2.2, head=11) + T(212, 202, 'yes', 15, anchor='start', weight='bold')
    a, _, b = step.partition('/')
    body += R(80, 214, 240, 62 if b else 44, fill=MINT, sw=2.4, rx=8)
    body += T(200, 240, a, 15, weight='bold') + (T(200, 262, b, 15, weight='bold') if b else '')
    body += P('M80 245 L36 245 L36 132 L84 132', sw=2.2) + A(60, 132, 86, 132, head=11)
    body += T(30, 190, 'go back and ask again', 13, anchor='middle', extra=' transform="rotate(-90 30 190)"')
    body += A(310, 132, 392, 132, sw=2.2, head=11) + T(350, 122, 'no', 15, weight='bold')
    body += R(392, 108, 140, 48, fill=ROSE, sw=2.4, rx=8) + T(462, 138, done, 15, weight='bold')
    return svg(W, H, body, f'a loop: set up ({setup}); ask {cond}; if yes do the step and ask again; if no, leave and {done}'), 'a loop as a flow chart'


def scan(n='8', stop='5', mode='sq'):
    """A row of tiles 1..n. The loop looks at the first `stop` of them and never looks at the rest."""
    n, stop = int(n), int(stop)
    tw, gap = 52, 8
    W = n * (tw + gap) + 24
    body = ''
    for k in range(1, n + 1):
        x = 12 + (k - 1) * (tw + gap)
        if k < stop:
            body += R(x, 30, tw, 52, fill=PALE, sw=2, rx=6)
        elif k == stop:
            body += R(x, 30, tw, 52, fill=MINT, sw=3.2, rx=6)
        else:
            body += R(x, 30, tw, 52, fill='#d2d2d2', stroke=SOFT, sw=1.4, rx=6, extra='stroke-dasharray="5 4"')
        body += T(x + tw / 2, 63, str(k), 20, weight='bold', fill=INK if k <= stop else SOFT)
        if mode == 'sq':
            body += T(x + tw / 2, 104, f'{k * k}', 15, fill=INK if k <= stop else SOFT, weight='bold' if k == stop else 'normal')
    if mode == 'sq':
        body += T(12, 124, 'k \u00d7 k under each tile', 12, anchor='start', fill='#444')
    xs = 12 + (stop - 1) * (tw + gap) + tw / 2
    body += T(xs, 20, 'stop here', 14, weight='bold')
    body += T(12 + (stop * (tw + gap) - gap) / 2, 150, f'looked at {stop} tiles', 14, weight='bold')
    if stop < n:
        body += T(12 + (stop * (tw + gap)) + ((n - stop) * (tw + gap) - gap) / 2, 150, f'never looked at: {n - stop}', 14, fill='#555')
    return svg(W, 160, body, f'tiles 1 to {n}; the loop stops at tile {stop} and never looks at the other {n - stop}'), f'stop at {stop} of {n}'


def callstack(*frames):
    """Boxes stacked like plates: the call that is running sits on top; those under it wait for its answer."""
    n = len(frames)
    fh, gap, left, w = 44, 6, 110, 330
    H = n * (fh + gap) + 40
    W = left + w + 190
    body = ''
    for i, fr in enumerate(frames):
        top = i == n - 1
        y = H - 20 - (i + 1) * (fh + gap) + gap
        nm, _, vs = fr.partition(':')
        body += R(left, y, w, fh, fill=GOLD if top else '#fff', sw=2.8 if top else 1.8, rx=6)
        body += T(left + 12, y + 28, nm.strip(), 16, anchor='start', weight='bold', mono=True)
        body += T(left + w - 12, y + 28, vs.strip(), 15, anchor='end', mono=True)
    ytop = H - 20 - n * (fh + gap) + gap
    body += A(left + w + 70, ytop + fh / 2, left + w + 8, ytop + fh / 2, head=10) + T(left + w + 76, ytop + fh / 2 + 5, 'running now', 14, anchor='start', weight='bold')
    if n > 1:
        body += T(left - 12, H - 20 - (n - 1) * (fh + gap) / 2 - 14, 'waiting', 14, anchor='end', fill='#444')
    return svg(W, H, body, 'a stack of calls: ' + ', then '.join(f.replace(':', ' with') for f in frames) + '; the last one is running now'), 'the stack of calls'



def alias(row1='99 2 3', row2='1 55 3'):
    """Names on the left, rows on the right. a and b point at the same row; c points at a copy."""
    r1, r2 = row1.split(), row2.split()
    W, H = 580, 232
    body = ''
    cw, ch, x0 = 58, 44, 330
    for nm, y in (('a', 22), ('b', 84), ('c', 158)):
        body += R(40, y, 70, 38, fill='#fff', sw=2, rx=6) + T(75, y + 26, nm, 18, weight='bold', mono=True)
    for row, y, fill in ((r1, 36, GOLD), (r2, 146, SKY)):
        for i, v in enumerate(row):
            body += R(x0 + i * cw, y, cw, ch, fill=fill, sw=2.2, rx=0) + T(x0 + i * cw + cw / 2, y + 29, v, 19, weight='bold')
    body += A(110, 41, x0 - 3, 50, head=10) + A(110, 103, x0 - 3, 68, head=10) + A(110, 177, x0 - 3, 168, head=10)
    body += T(x0 + len(r1) * cw / 2, 100, 'one row, two names: a and b', 14, weight='bold')
    body += T(x0 + len(r2) * cw / 2, 210, 'a row of its own: c', 14, weight='bold')
    return svg(W, H, body, f'names a and b both point at one row holding {", ".join(r1)}; name c points at a separate row holding {", ".join(r2)}'), 'two names for one row, and one for a copy'


def chain(*cells):
    """Boxes in reading order. Each cell is  letter@box  and holds the number of the box that comes after it."""
    items = [c.split('@') for c in cells]
    n = len(items)
    cw, ch, gap, left = 118, 82, 48, 20
    W = left * 2 + n * cw + (n - 1) * gap + 70
    body = ''
    for i, (let, box) in enumerate(items):
        x = left + i * (cw + gap)
        after = items[i + 1][1] if i + 1 < n else '-1'
        body += T(x + cw / 2, 20, f'box {box}', 15, weight='bold')
        body += R(x, 30, cw, ch, fill=GOLD if i % 2 == 0 else '#fff', sw=2.2, rx=7)
        body += T(x + cw / 2, 70, let, 30, weight='bold')
        body += T(x + cw / 2, 100, f'after: {after}' if after != '-1' else 'after: \u22121', 15, mono=True)
        if i + 1 < n:
            body += A(x + cw + 2, 70, x + cw + gap - 2, 70, sw=2.2, head=11)
    xe = left + (n - 1) * (cw + gap) + cw
    body += L(xe + 12, 52, xe + 12, 88, sw=4) + T(xe + 34, 76, 'end', 14, anchor='start', weight='bold')
    order = ', then '.join(f'box {b}' for _, b in items)
    body += T(W / 2, 140, f'reading order: {order}', 14, fill='#333')
    word = ' '.join(l for l, _ in items)
    body += T(W / 2, 162, f'the letters, read by following the references: {word}', 14, weight='bold')
    return svg(W, 174, body, f'boxes in reading order {", ".join(b for _, b in items)}: each holds a letter and the number of the box after it'), 'boxes that point at the next box'



def room(used='5', cap='8'):
    """A list that can grow: the boxes in use, and spare boxes kept ready at the end."""
    u, c = int(used), int(cap)
    bw, gap, left = 52, 6, 14
    W = left * 2 + c * (bw + gap) - gap
    body = ''
    for i in range(c):
        x = left + i * (bw + gap)
        if i < u:
            body += R(x, 52, bw, 44, fill=GOLD, sw=2, rx=5) + T(x + bw / 2, 82, str(i + 1), 18, weight='bold')
        else:
            body += R(x, 52, bw, 44, fill='#fff', sw=1.6, rx=5, extra='stroke-dasharray="5 4"')
        body += T(x + bw / 2, 114, str(i), 13, fill='#444')
    xe = left + u * (bw + gap) - gap
    body += L(left, 40, xe, 40, sw=2.2) + T((left + xe) / 2, 30, f'in use: {u}', 14, weight='bold')
    if u < c:
        xs2, xe2 = left + u * (bw + gap), left + c * (bw + gap) - gap
        body += L(xs2, 40, xe2, 40, sw=2.2, dash='5 4') + T((xs2 + xe2) / 2, 30, f'spare room: {c - u}', 14, weight='bold')
    body += T(W / 2, 140, f'box numbers 0 to {c - 1}: size {u}, capacity {c}', 14, fill='#333')
    return svg(W, 150, body, f'a list with {c} boxes, of which the first {u} are in use and {c - u} are spare'), 'a list with spare room'


def qs(kind='queue', *items):
    """A queue (first listed is the front) or a stack (first listed is the top)."""
    n = len(items)
    if kind == 'queue':
        bw, gap, left = 74, 8, 96
        W = left + n * (bw + gap) - gap + 96
        body = ''
        for i, it in enumerate(items):
            x = left + i * (bw + gap)
            body += R(x, 40, bw, 46, fill=GOLD if i == 0 else '#fff', sw=2.2, rx=6) + T(x + bw / 2, 70, it, 18, weight='bold')
        xe = left + n * (bw + gap) - gap
        body += A(left - 6, 63, 12, 63, sw=2.4, head=11) + T(52, 34, 'out', 15, weight='bold')
        body += A(W - 12, 63, xe + 6, 63, sw=2.4, head=11) + T(W - 52, 34, 'in', 15, weight='bold')
        body += T(left + bw / 2, 108, 'front: next to leave', 13) + T(xe - bw / 2, 128, 'back: newest', 13)
        return svg(W, 140, body, f'a queue, front to back: {", ".join(items)}; new items join at the back and leave from the front'), 'a queue'
    bw, bh, gap = 110, 38, 6
    H = 70 + n * (bh + gap) + 26
    W = 330
    x0 = 60
    body = A(x0 + 30, 14, x0 + 30, 52, sw=2.4, head=11) + T(x0 + 12, 28, 'push', 14, weight='bold', anchor='end')
    body += A(x0 + bw - 30, 52, x0 + bw - 30, 14, sw=2.4, head=11) + T(x0 + bw - 12, 28, 'pop', 14, weight='bold', anchor='start')
    for i, it in enumerate(items):
        y = 62 + i * (bh + gap)
        body += R(x0, y, bw, bh, fill=GOLD if i == 0 else '#fff', sw=2.2, rx=6) + T(x0 + bw / 2, y + 26, it, 18, weight='bold')
    yb = 62 + n * (bh + gap)
    body += L(x0 - 14, yb, x0 + bw + 14, yb, sw=3)
    body += T(x0 + bw + 26, 62 + bh / 2 + 5, '\u2190 top: the newest, the first to leave', 13, anchor='start')
    body += T(x0 + bw + 26, yb - gap - bh / 2 + 5 if n > 1 else yb + 18, '\u2190 bottom: the oldest' if n > 1 else '', 13, anchor='start')
    return svg(W + 100, H, body, f'a stack, top to bottom: {", ".join(items)}; items are added and removed at the top'), 'a stack'


def hashrow(n='8', *buckets):
    """A hash table: a row of numbered buckets. Each bucket may hold a chain of keys. Write  bucket:key,key  for a chain."""
    n = int(n)
    chains = {}
    for b in buckets:
        i, _, ks = b.partition(':')
        chains[int(i)] = ks.split(',')
    bw, gap, left, eh = 58, 8, 16, 38
    W = left * 2 + n * (bw + gap) - gap
    longest = max((len(v) for v in chains.values()), default=0)
    H = 90 + longest * (eh + 14) + 8
    body = ''
    for i in range(n):
        x = left + i * (bw + gap)
        body += T(x + bw / 2, 22, f'bucket {i}', 12, fill='#444')
        body += R(x, 30, bw, 40, fill=GOLD if i in chains else '#fff', sw=2.2, rx=5)
        if i not in chains:
            body += T(x + bw / 2, 56, 'empty', 12, fill='#666')
            continue
        ks = chains[i]
        body += T(x + bw / 2, 56, f'{len(ks)} key' + ('s' if len(ks) > 1 else ''), 13, weight='bold')
        y = 70
        for j, k in enumerate(ks):
            body += A(x + bw / 2, y, x + bw / 2, y + 16, sw=1.8, head=8)
            y += 16
            fs = 16 if len(k) <= 3 else max(10.5, 16 - 1.6 * (len(k) - 3))       # a longer key gets a smaller font, so it stays in its box
            body += R(x + 4, y, bw - 8, eh, fill='#fff', sw=2, rx=5) + T(x + bw / 2, y + 20 + fs / 4 + 1, k, fs, weight='bold')
            y += eh
    alt = 'a hash table with ' + str(n) + ' buckets; ' + '; '.join(f'bucket {i} holds {", ".join(v)}' for i, v in sorted(chains.items()))
    return svg(W, H, body, alt), 'a hash table with chains'


def pigeons(boxes='4', items='5'):
    """Items dropped one by one into boxes (item k goes into box k mod boxes). The fullest boxes are gold."""
    m, n = int(boxes), int(items)
    load = [0] * m
    for k in range(n):
        load[k % m] += 1
    most = max(load)
    r, bw, gap, left, top = 14, 74, 12, 14, 34
    bh = 18 + most * (2 * r + 4)
    W = left * 2 + m * (bw + gap) - gap
    body = T(W / 2, 20, f'{n} items go into {m} boxes', 15, weight='bold')
    for i in range(m):
        x = left + i * (bw + gap)
        full = load[i] == most and most >= 2
        body += R(x, top, bw, bh, fill=GOLD if full else '#fff', sw=2.4, rx=6)
        for j in range(load[i]):
            cy = top + bh - 10 - r - j * (2 * r + 4)
            body += C(x + bw / 2, cy, r, fill=PALE2, sw=1.8) + T(x + bw / 2, cy + 5, str(i + 1 + j * m), 14, weight='bold')
        body += T(x + bw / 2, top + bh + 19, f'box {i}', 13, fill='#444')
        if full:
            body += T(x + bw / 2, top + bh + 37, f'holds {load[i]}', 13, weight='bold')
    alt = f'{n} items dropped into {m} boxes; the fullest box holds {most}: ' + ', '.join(f'box {i} holds {v}' for i, v in enumerate(load))
    return svg(W, top + bh + 46, body, alt), 'items in boxes'


def fenceposts(n='7', *numbers):
    """Numbers sit between fence posts. Each post shows (sum of the numbers before it) mod n. The first repeated post pair is marked."""
    n = int(n)
    nums = [int(v) for v in numbers]
    rem, total = [0], 0
    for v in nums:
        total += v
        rem.append(total % n)
    seen, pair = {}, None
    for i, r in enumerate(rem):
        if r in seen:
            pair = (seen[r], i)
            break
        seen[r] = i
    cw, top = 62, 56
    W = max(len(nums) * cw + 60, 440)
    left = (W - len(nums) * cw) / 2
    body = T(8, 18, f'each post: remainder of the sum of all numbers to its left, divided by {n}', 12, anchor='start', fill='#444')
    for i, r in enumerate(rem):
        x = left + i * cw
        mark = pair is not None and i in pair
        body += L(x, top + 12, x, top + 70, sw=3.4 if mark else 2.2)
        body += C(x, top, 15, fill=GOLD if mark else '#fff', sw=2.6 if mark else 1.8) + T(x, top + 5, str(r), 15, weight='bold')
    for i, v in enumerate(nums):
        x = left + i * cw + cw / 2
        body += R(x - 21, top + 28, 42, 30, fill=PALE if pair and pair[0] <= i < pair[1] else '#fff', sw=1.8, rx=5) + T(x, top + 49, str(v), 16, weight='bold')
    H = top + 92
    if pair:
        a, b = pair
        xa, xb = left + a * cw, left + b * cw
        body += L(xa, top + 80, xb, top + 80, sw=2.6) + L(xa, top + 74, xa, top + 86, sw=2.6) + L(xb, top + 74, xb, top + 86, sw=2.6)
        run = sum(nums[a:b])
        body += T(W / 2, top + 106, f'posts {a} and {b} show the same remainder, {rem[a]}.', 13, weight='bold')
        body += T(W / 2, top + 124, f'So the numbers between them add up to {run} = {run // n} \u00d7 {n}.', 13, weight='bold')
        H = top + 136
    alt = f'{len(nums)} numbers between {len(nums) + 1} fence posts; the posts show remainders ' + ', '.join(map(str, rem))
    if pair:
        alt += f'; posts {pair[0]} and {pair[1]} match, so the numbers between them add up to a multiple of {n}'
    return svg(W, H, body, alt), 'fence posts and remainders'


def dominoes(*labels):
    """A row of dominoes. The first is pushed over (the base). Each one that falls knocks over the next (the step). '...' is a gap."""
    dw, dh, gap, left, ground = 36, 78, 40, 24, 128
    xs, x = [], left
    for lab in labels:
        xs.append(x)
        x += 56 if lab == '...' else dw + gap
    W = max(x - gap + left, 330)
    body = L(6, ground, W - 6, ground, sw=2.4)
    real = [i for i, lab in enumerate(labels) if lab != '...']
    for i, lab in enumerate(labels):
        x0 = xs[i]
        if lab == '...':
            body += T(x0 + 28, ground - 36, '\u00b7  \u00b7  \u00b7', 20, weight='bold')
            continue
        if i == 0:
            body += f'<g transform="rotate(30 {x0 + dw} {ground})">' + R(x0, ground - dh, dw, dh, fill=GOLD, sw=2.4, rx=5) + '</g>'
        else:
            body += R(x0, ground - dh, dw, dh, fill='#fff', sw=2.4, rx=5)
        body += T(x0 + dw / 2, ground + 22, lab, 15, weight='bold')
    ya = ground - dh - 26
    for a, b in zip(real, real[1:]):
        if b == a + 1:
            xa = xs[a] + dw / 2 + (14 if a == 0 else 0)
            body += A(xa, ya, xs[b] + dw / 2, ya, sw=2.2, head=9)
    body += T(18, ya - 8, 'a domino that falls knocks over the next', 12, anchor='start', fill='#444')
    x1 = xs[real[1]] if len(real) > 1 else xs[0]
    xe = xs[real[-1]] + dw
    body += T(18, ground + 48, 'base: the first one is pushed', 13, weight='bold', anchor='start')
    body += L(x1, ground + 62, xe, ground + 62, sw=2.2) + L(x1, ground + 56, x1, ground + 68, sw=2.2) + L(xe, ground + 56, xe, ground + 68, sw=2.2)
    body += T((x1 + xe) / 2, ground + 84, 'step: if one falls, the next one falls', 13, weight='bold')
    return svg(W, ground + 94, body, 'a row of dominoes: the first is pushed over, and each one that falls knocks over the next, so all of them fall'), 'dominoes'


def lsquare(n='5'):
    """A square of dots built layer by layer. Layer k is an L of 2k - 1 dots, so 1 + 3 + 5 + ... makes a square."""
    n = int(n)
    u, top = 30, 24
    sizes = ' + '.join(str(2 * k + 1) for k in range(n))
    W = max((n - 1) * u + 60, 300)
    left = (W - (n - 1) * u) / 2
    fills = [SKY, GOLD, MINT, ROSE, PEACH, LILAC, PALE2, PALE]
    body = ''
    for k in range(n):
        pts = [(left + k * u, top + r * u) for r in range(k + 1)] + [(left + c * u, top + k * u) for c in range(k - 1, -1, -1)]
        if len(pts) > 1:
            body += P('M ' + ' L '.join(f'{px:g} {py:g}' for px, py in pts), sw=5, stroke='#555')
    for r in range(n):
        for c in range(n):
            k = max(r, c)
            body += C(left + c * u, top + r * u, 10.5, fill=fills[k % len(fills)], sw=1.8)
    body += T(W / 2, top + (n - 1) * u + 40, f'{sizes} = {n * n} = {n} \u00d7 {n}', 15, weight='bold')
    return svg(W, top + (n - 1) * u + 54, body, f'a square of {n} by {n} dots, built from L-shaped layers of {sizes} dots, which add up to {n * n}'), 'a square from odd numbers'


def euclid(a='21', b='13'):
    """A rectangle cut into the biggest possible squares, again and again: one round of Euclid's algorithm per colour."""
    a, b = int(a), int(b)
    if a < b:
        a, b = b, a
    u = max(6, min(16, 330 // a))
    cols = [SKY, GOLD, MINT, ROSE, PEACH, LILAC]
    W = max(a * u + 24, 400)
    left, top = (W - a * u) / 2, 12
    x = y = 0
    w, h, rounds, body = a, b, 0, ''
    last_side = 0
    while w > 0 and h > 0:
        col = cols[rounds % len(cols)]
        rounds += 1
        if w >= h:
            q = w // h
            for k in range(q):
                body += R(left + (x + k * h) * u, top + y * u, h * u, h * u, fill=col, sw=2, rx=0) + T(left + (x + k * h + h / 2) * u, top + (y + h / 2) * u + 5, str(h), 13 if h > 1 else 11, weight='bold')
            x += q * h
            w -= q * h
            last_side = h
        else:
            q = h // w
            for k in range(q):
                body += R(left + x * u, top + (y + k * w) * u, w * u, w * u, fill=col, sw=2, rx=0) + T(left + (x + w / 2) * u, top + (y + k * w + w / 2) * u + 5, str(w), 13 if w > 1 else 11, weight='bold')
            y += q * w
            h -= q * w
            last_side = w
    body += T(W / 2, top + b * u + 24, f'{a} by {b}: {rounds} rounds of cutting', 14, weight='bold')
    body += T(W / 2, top + b * u + 44, f'the last square has side {last_side} = the greatest common divisor', 13)
    return svg(W, top + b * u + 56, body, f'a {a} by {b} rectangle cut into the biggest squares possible, {rounds} rounds; the last squares have side {last_side}, which is the greatest common divisor'), 'Euclid squares'


def funcbox(name='sum', out='17', *ins):
    """Values go into a named box and one value comes out.   funcbox sum 17 "num1 = 12" "num2 = 5" """
    ins = list(ins) or ['x']
    n = len(ins)
    rowh = 44
    H = max(150, 70 + n * rowh)
    W = 580
    cy = 34 + (H - 34) / 2
    bx, bw, bh = 226, 150, 76
    body = T(90, 20, 'values go in', 13, fill='#444') + T(W - 78, 20, 'one value comes back', 13, fill='#444')
    body += R(bx, cy - bh / 2, bw, bh, fill=GOLD, sw=2.6, rx=12) + T(bx + bw / 2, cy + 7, name, 21, weight='bold', mono=True)
    for i, lab in enumerate(ins):
        y = cy + (i - (n - 1) / 2) * rowh
        yy = cy + (i - (n - 1) / 2) * min(18, (bh - 24) / max(n - 1, 1))
        body += R(14, y - 17, 152, 34, fill=SKY, sw=2, rx=8) + T(90, y + 6, lab, 16, mono=True)
        body += A(166, y, bx, yy, head=10)
    body += A(bx + bw, cy, W - 150, cy, head=10) + R(W - 148, cy - 19, 134, 38, fill=MINT, sw=2.2, rx=9)
    body += T(W - 81, cy + 6, out, 17, weight='bold', mono=True)
    return svg(W, H, body, f'a function box named {name}: it takes {", ".join(ins)} and hands back {out}'), f'function box {name}'


def rulers():
    """Three rulers for the same heat: Kelvin, Celsius and Fahrenheit, lined up at the freezing and boiling points of water."""
    W, H = 620, 262
    x0, x1 = 116, 580
    X = lambda c: x0 + (x1 - x0) * c / 100                                   # noqa: E731
    rows = [('Kelvin', 56, [273.15 + c for c in range(0, 101, 20)], '{:g}', GOLD),
            ('Celsius', 128, list(range(0, 101, 20)), '{:g}', SKY),
            ('Fahrenheit', 200, [32 + 1.8 * c for c in range(0, 101, 20)], '{:g}', ROSE)]
    body = ''
    for name, y, vals, fmt, col in rows:
        body += T(8, y + 5, name, 15, anchor='start', weight='bold')
        body += R(x0 - 6, y - 9, x1 - x0 + 12, 18, fill=col, sw=2, rx=4)
        for k, v in enumerate(vals):
            c = 20 * k
            body += L(X(c), y - 9, X(c), y + 9, sw=1.8) + T(X(c), y + 31, fmt.format(round(v, 2)), 14)
    bands = ((28, 72), (94, 144), (166, 216))                                 # the lines stop short of the number labels
    for a, b in bands:
        body += L(X(0), a, X(0), b, sw=1.6, dash='5 4') + L(X(100), a, X(100), b, sw=1.6, dash='5 4')
    body += T(X(0) + 4, 20, 'water freezes', 14, anchor='start', weight='bold') + T(X(100) - 4, 20, 'water boils', 14, anchor='end', weight='bold')
    xm = X(37)
    for a, b in ((40, 72), (94, 144), (166, 216)):
        body += L(xm, a, xm, b, sw=2.6)
    for y, t in ((56, '310.15'), (128, '37'), (200, '98.6')):
        body += C(xm, y, 6, fill=INK) + T(xm + 10, y - 12, t, 14, anchor='start', weight='bold')
    body += T(W / 2, 252, 'the black line: the usual body temperature, 37 \u00b0C = 310.15 K = 98.6 \u00b0F', 14, weight='bold')
    return svg(W, H, body, 'three rulers for one heat. Kelvin 273.15 to 373.15, Celsius 0 to 100, Fahrenheit 32 to 212. Body temperature is 310.15 K, 37 C, 98.6 F'), \
        'Kelvin, Celsius and Fahrenheit rulers'


def meet(x='8', y='1', z='5'):
    """Two people and a goal on a number line, with the distance of each person to the goal."""
    x, y, z = int(x), int(y), int(z)
    lo, hi = min(x, y, z) - 1, max(x, y, z) + 1
    span = hi - lo
    W, ml = 600, 34
    step = (W - 2 * ml) / span
    X = lambda v: ml + (v - lo) * step                                       # noqa: E731
    y0 = 78
    every = 1 if span <= 16 else 5 if span <= 60 else 10
    body = L(ml - 14, y0, W - ml + 14, y0, sw=2.2)
    for v in range(lo, hi + 1):
        if (v - lo) % every == 0 or v in (x, y, z):
            body += L(X(v), y0 - 6, X(v), y0 + 6) + T(X(v), y0 + 24, str(v), 13)
    body += f'<polygon points="{X(z):g},{y0 - 52} {X(z) + 12:g},{y0 - 42} {X(z):g},{y0 - 32} {X(z) - 12:g},{y0 - 42}" fill="{GOLD}" stroke="{INK}" stroke-width="2"/>'
    body += L(X(z), y0 - 32, X(z), y0 - 2, sw=1.6, dash='3 3') + T(X(z), y0 - 58, f'goal z = {z}', 14, weight='bold')
    seen = {}
    for who, pos, col in ((1, x, ROSE), (2, y, SKY)):
        k = seen.get(pos, 0)                                                 # two people on one spot sit side by side
        seen[pos] = k + 1
        mx, my = X(pos) + 20 * k, y0 - 18 + (10 if pos == z else 0)
        body += C(mx, my, 12, fill=col, sw=2.2) + T(mx, my + 5, str(who), 15, weight='bold')
    rows = ((1, x, ROSE, y0 + 52), (2, y, SKY, y0 + 84))
    best = {}
    for who, pos, col, yy in rows:
        d = abs(pos - z)
        best[who] = d
        if d:
            a, b = (X(pos), X(z)) if pos < z else (X(z), X(pos))
            body += L(a, yy, b, yy, sw=3, stroke=INK) + L(a, yy - 6, a, yy + 6, sw=2) + L(b, yy - 6, b, yy + 6, sw=2)
            body += T((a + b) / 2, yy - 8, f'person {who}: |{pos} \u2212 {z}| = {d}', 14, weight='bold')
        else:
            body += T(X(z), yy - 2, f'person {who} is already there: |{pos} \u2212 {z}| = 0', 14, weight='bold')
    d1, d2 = best[1], best[2]
    verdict = f'{d1} < {d2}: person 1 arrives first' if d1 < d2 else f'{d2} < {d1}: person 2 arrives first' if d2 < d1 else f'{d1} = {d2}: they arrive together'
    body += T(W / 2, y0 + 124, verdict, 16, weight='bold')
    return svg(W, y0 + 138, body, f'a number line: person 1 at {x}, person 2 at {y}, the goal at {z}. {verdict}'), f'two people and a goal at {z}'


def hours(start='15', delay='13'):
    """A 24-hour ring. An arc from `start` clockwise over `delay` hours; if it passes 0 the count starts again."""
    s, d = int(start), int(delay)
    e = (s + d) % 24
    cx, cy, R0 = 250, 150, 96
    W, H = 500, 322
    ang = lambda h: -math.pi / 2 + 2 * math.pi * h / 24                      # noqa: E731
    pt = lambda h, r=R0: (cx + r * math.cos(ang(h)), cy + r * math.sin(ang(h)))   # noqa: E731
    body = C(cx, cy, R0, fill='#fff', sw=2.2)
    (x1, y1), (x2, y2) = pt(s), pt(s + d)
    big = 1 if d > 12 else 0
    arc = f'M{x1:g} {y1:g} A{R0} {R0} 0 {big} 1 {x2:g} {y2:g}'
    body += P(arc, stroke=INK, sw=16) + P(arc, stroke=SKY, sw=10)
    th = ang(s + d)
    tx, ty = -math.sin(th), math.cos(th)
    nx, ny = math.cos(th), math.sin(th)
    body += f'<polygon points="{x2 + tx * 13:g},{y2 + ty * 13:g} {x2 - tx * 3 + nx * 11:g},{y2 - ty * 3 + ny * 11:g} {x2 - tx * 3 - nx * 11:g},{y2 - ty * 3 - ny * 11:g}" fill="{INK}"/>'
    for h in range(24):
        px, py = pt(h, R0 + 22)
        body += T(px, py + 5, str(h), 13, weight='bold' if h in (0, s, e) else 'normal')
        a, b = pt(h, R0 - 5), pt(h, R0 + 5)
        body += L(a[0], a[1], b[0], b[1], sw=1.4)
    body += C(x1, y1, 5, fill=INK)
    body += T(cx, cy - 12, f'{s} + {d} = {s + d}', 20, weight='bold')
    if s + d >= 24:
        body += T(cx, cy + 14, f'{s + d} \u2212 24 = {e}', 20, weight='bold')
        note = 'the arc passes 0: after hour 23 the count starts again'
    else:
        body += T(cx, cy + 14, f'hour {e}', 20, weight='bold')
        note = 'the arc stops before 0: no wrap'
    body += T(W / 2, H - 22, note, 14, weight='bold') + T(W / 2, H - 4, f'start at {s}, move {d} hours clockwise, land on {e}', 13, fill='#333')
    return svg(W, H, body, f'a 24-hour ring: start at hour {s}, move {d} hours clockwise and land on hour {e}'), f'{d} hours after {s} is {e}'


def venn2(only_a='3 6 9 12', both='15', only_b='5 10', name_a='multiples of 3', name_b='multiples of 5',
          tag_a='Fizz', tag_both='FizzBuzz', tag_b='Buzz'):
    """Two overlapping circles with names of their own, and a word under each of the three regions."""
    W, H, r = 580, 296, 118
    ax, bx, cy = 215, 355, 150
    body = C(ax, cy, r, fill=SKY, sw=2.4) + C(bx, cy, r, fill=GOLD, sw=2.4)
    body += f'<clipPath id="cl2"><circle cx="{ax}" cy="{cy}" r="{r}"/></clipPath>'
    body += f'<circle cx="{bx}" cy="{cy}" r="{r}" fill="{MINT}" stroke="{INK}" stroke-width="2.4" clip-path="url(#cl2)"/>'
    body += C(ax, cy, r, fill='none', sw=2.4) + C(bx, cy, r, fill='none', sw=2.4)
    body += T(ax - 40, 24, name_a, 15, weight='bold') + T(bx + 40, 24, name_b, 15, weight='bold')
    items = lambda x: ', '.join(x.split())                                  # noqa: E731
    mid = (ax + bx) / 2
    ca, cb = mid - r, mid + r                                               # the centres of the two outer regions
    body += T(ca, cy + 4, items(only_a), 19, weight='bold') + T(mid, cy + 4, items(both), 19, weight='bold')
    body += T(cb, cy + 4, items(only_b), 19, weight='bold')
    body += T(ca, cy + 34, tag_a, 17, weight='bold') + T(mid, cy + 34, tag_both, 15, weight='bold') + T(cb, cy + 34, tag_b, 17, weight='bold')
    body += T(W / 2, H - 6, 'outside both circles: the number itself', 14, fill='#333')
    return svg(W, H, body, f'two overlapping circles: {name_a} only ({items(only_a)}), both ({items(both)}), {name_b} only ({items(only_b)})'), 'two overlapping sets'


def slots(n='3', w='4', maxw='20'):
    """A square deck of n x n spaces. The first min(n * n, maxw // w) are filled with containers."""
    n, w, maxw = int(n), int(w), int(maxw)
    by_space, by_weight = n * n, maxw // w
    k = min(by_space, by_weight)
    cell = 46 if n <= 4 else 38
    gx, gy = 22, 40
    W = 580
    body = T(gx, 22, f'the deck: {n} \u00d7 {n} spaces', 14, anchor='start', weight='bold')
    for i in range(n * n):
        rr, cc = divmod(i, n)
        filled = i < k
        x, y = gx + cc * cell, gy + rr * cell
        body += R(x, y, cell - 5, cell - 5, fill=GOLD if filled else '#fff', sw=2, rx=5)
        if filled:
            body += T(x + (cell - 5) / 2, y + (cell - 5) / 2 + 5, str(i + 1), 14)
    x0 = gx + n * cell + 36
    body += T(x0, 62, 'space allows', 14, anchor='start', weight='bold') + T(x0, 86, f'{n} \u00d7 {n} = {by_space}', 18, anchor='start')
    body += T(x0, 126, 'weight allows', 14, anchor='start', weight='bold') + T(x0, 150, f'{maxw} \u00f7 {w} = {by_weight}', 18, anchor='start')
    left = maxw - k * w
    body += T(x0, 174, f'(whole containers; {maxw} \u2212 {k} \u00d7 {w} = {left} of weight is left over)' if k == by_weight else
              '(more weight is allowed than there is room)', 12, anchor='start', fill='#333')
    body += T(x0, 214, 'the ship takes the smaller number', 14, anchor='start', weight='bold')
    body += T(x0, 240, f'min({by_space}, {by_weight}) = {k}', 20, anchor='start', weight='bold')
    H = max(gy + n * cell + 12, 262)
    return svg(W, H, body, f'a deck of {n} by {n} spaces, containers of weight {w}, a limit of {maxw}: space allows {by_space}, weight allows {by_weight}, so {k} containers'), \
        f'{k} containers on a {n} by {n} deck'


def nearest10():
    """Rounding to the nearest ten: the price line, and the same line labelled p + 5, whose zones start on tens."""
    W, H = 580, 232
    x0, x1, top, h = 34, 548, 40, 36
    u = (x1 - x0) / top
    X = lambda v: x0 + v * u                                                # noqa: E731
    ya, yb = 38, 138
    body = T(x0, 22, 'the price p: each price goes to the nearest ten (halfway goes up)', 14, anchor='start', weight='bold')
    body += T(x0, 122, 'the same line, labelled p + 5: the zones now start on tens', 14, anchor='start', weight='bold')
    for k in range(5):
        lo, hi = max(0, 10 * k - 5), min(top, 10 * k + 5)
        fill = GOLD if k % 2 == 0 else SKY
        for y, label in ((ya, f'\u2192 {10 * k}'), (yb, f'{k} ten' + ('' if k == 1 else 's'))):
            body += R(X(lo), y, (hi - lo) * u, h, fill=fill, sw=2, rx=0)
            body += T((X(lo) + X(hi)) / 2, y + 24, label, 15, weight='bold')
    for v in range(0, top + 1, 5):
        body += T(X(v), ya + h + 17, str(v), 13, weight='bold' if v % 10 == 0 else 'normal')
        w = v + 5
        body += T(X(v), yb + h + 17, str(w), 13, weight='bold' if w % 10 == 0 else 'normal')
    body += T(W / 2, H - 6, 'a price of 15 sits on a border: halfway in the top line, and it reads 20 in the bottom line', 13, fill='#333')
    return svg(W, H, body, 'two number lines. Top: prices 0 to 40, each zone around a multiple of ten. Bottom: the same line labelled p + 5, '
                           'where each zone starts on a multiple of ten'), 'rounding to the nearest ten'


def fives(n='25'):
    """The numbers 1..n in rows of five. Multiples of 5 carry a five; multiples of 25 carry a second one."""
    n = int(n)
    cols, cell, gx, gy = 5, 38, 24, 34
    rows = -(-n // cols)
    body = T(gx, 22, f'the numbers 1 to {n}', 14, anchor='start', weight='bold')
    for i in range(1, n + 1):
        r, c = divmod(i - 1, cols)
        x, y = gx + c * cell, gy + r * cell
        fill = ROSE if i % 25 == 0 else GOLD if i % 5 == 0 else '#fff'
        body += R(x, y, cell - 4, cell - 4, fill=fill, sw=2.4 if i % 5 == 0 else 1.2, rx=4)
        body += T(x + (cell - 4) / 2, y + (cell - 4) / 2 + 5, str(i), 14, weight='bold' if i % 5 == 0 else 'normal')
    x0 = gx + cols * cell + 34
    body += R(x0, 36, 20, 20, fill=GOLD, sw=2, rx=3) + T(x0 + 30, 52, 'a multiple of 5: one 5 inside it', 14, anchor='start')
    body += R(x0, 66, 20, 20, fill=ROSE, sw=2, rx=3) + T(x0 + 30, 82, 'a multiple of 25: a second 5 inside it', 14, anchor='start')
    y, total, parts, d = 122, 0, [], 5
    while d <= n:
        q = n // d
        body += T(x0, y, f'{n} \u00f7 {d} = {q}', 17, anchor='start')
        body += T(x0 + 130, y, f'multiples of {d}', 13, anchor='start', fill='#333')
        total += q
        parts.append(str(q))
        y += 28
        d *= 5
    body += L(x0, y - 12, x0 + 250, y - 12, sw=2)
    body += T(x0, y + 12, ' + '.join(parts) + f' = {total} fives, so {total} zeros', 17, anchor='start', weight='bold')
    H = max(gy + rows * cell + 8, y + 30)
    return svg(580, H, body, f'the numbers 1 to {n}; multiples of 5 and of 25 marked; {total} fives in all'), f'{total} fives in {n}!'


def lettercols(word='ZY'):
    """Column letters of a sheet with their numbers, and one title taken apart letter by letter."""
    heads = ['A', 'B', 'C', '...', 'Y', 'Z', 'AA', 'AB']
    nums = ['1', '2', '3', '...', '25', '26', '27', '28']
    W, cw = 580, 62
    left = (W - len(heads) * cw) / 2
    body = T(W / 2, 18, 'the column headers of a sheet, and the number of each column', 14, weight='bold')
    for i, (hd, nn) in enumerate(zip(heads, nums)):
        x = left + i * cw
        if hd == '...':
            body += T(x + cw / 2, 54, '...', 20) + T(x + cw / 2, 86, '...', 18)
            continue
        body += R(x + 2, 30, cw - 4, 34, fill=GOLD if len(hd) == 1 else SKY, sw=2.2, rx=3)
        body += T(x + cw / 2, 53, hd, 19, weight='bold')
        body += T(x + cw / 2, 86, nn, 16)
    zx = left + 5 * cw
    body += P(f'M{zx + 6:g},96 L{zx + 6:g},102 L{zx + 2 * cw - 6:g},102 L{zx + 2 * cw - 6:g},96', sw=1.8)
    body += T(zx + cw, 120, 'after Z comes AA: the count goes on', 13, weight='bold')
    word = word.upper()
    n = len(word)
    bw, gap, lab = 120, 10, 112
    x0 = lab + (W - lab - n * (bw + gap)) / 2
    y0 = 138
    for txt, yy in (('letter', 162), ('its number', 200), ('place value', 228), ('number \u00d7 place value', 262)):
        body += T(8, yy, txt, 12, anchor='start', fill='#444')
    total, terms = 0, []
    for i, ch in enumerate(word):
        p = n - 1 - i
        w, d = 26 ** p, ord(ch) - 64
        x = x0 + i * (bw + gap)
        body += R(x, y0, bw, 34, fill=PALE if i % 2 == 0 else PALE2, sw=2.2, rx=6)
        body += T(x + bw / 2, y0 + 26, ch, 24, weight='bold')
        body += T(x + bw / 2, 204, str(d), 17)
        body += T(x + bw / 2, 232, f'26^{{{p}}} = {w:,}', 15)
        body += T(x + bw / 2, 262, f'{d} \u00d7 {w:,}', 15)
        body += T(x + bw / 2, 282, f'= {d * w:,}', 15, weight='bold')
        total += d * w
        terms.append(f'{d * w:,}')
    body += T(W / 2, 316, f'{word} = ' + ' + '.join(terms) + f' = {total:,}', 18, weight='bold')
    return svg(W, 328, body, f'sheet columns A to AB with their numbers, and the title {word} read letter by letter: {total}'), \
        f'column {word} is number {total}'


def carry(a='478', b='396'):
    """Adding two numbers column by column. A carry is written above the next column to the left."""
    a, b = int(a), int(b)
    n = max(len(str(a)), len(str(b))) + 1
    da = [int(c) for c in str(a).zfill(n)]
    db = [int(c) for c in str(b).zfill(n)]
    carries, digits, notes = [0] * (n + 1), [], []
    for i in range(n):                                   # i = 0 is the column on the right
        x, y = da[n - 1 - i], db[n - 1 - i]
        tot = x + y + carries[i]
        digits.append(tot % 10)
        carries[i + 1] = tot // 10
        if x or y or carries[i]:
            parts = f'{x} + {y}' + (f' + {carries[i]}' if carries[i] else '')
            more = f': write {tot % 10}, carry {tot // 10}' if tot >= 10 else f': write {tot}'
            notes.append(f'column {i + 1} from the right: {parts} = {tot}{more}')
    cw, left = 66, 90
    W = max(left + n * cw + 30, 470)
    H = 196 + 22 * len(notes)
    cx = lambda i: left + (n - 1 - i) * cw + cw / 2      # noqa: E731
    body = ''
    for i in range(n):
        if carries[i + 1] and i + 1 < n:
            body += C(cx(i + 1), 24, 15, fill=GOLD, sw=2) + T(cx(i + 1), 30, str(carries[i + 1]), 17, weight='bold')
    body += T(left - 40, 56, 'carry', 13, fill='#444')
    la, lb = len(str(a)), len(str(b))
    for i in range(n):
        if i < la:
            body += T(cx(i), 82, str(da[n - 1 - i]), 32, weight='bold', mono=True)
        if i < lb:
            body += T(cx(i), 128, str(db[n - 1 - i]), 32, weight='bold', mono=True)
    body += T(left - 14, 128, '+', 32, anchor='end', weight='bold')
    body += L(left - 6, 140, left + n * cw, 140, sw=2.8)
    total = a + b
    lt = len(str(total))
    for i in range(lt):
        body += R(cx(i) - 25, 148, 50, 40, fill=MINT, sw=2.2, rx=5)
        body += T(cx(i), 178, str(digits[i]), 32, weight='bold', mono=True)
    for k, line in enumerate(notes):
        body += T(20, 214 + 22 * k, line, 14, anchor='start', fill='#333')
    return svg(W, H, body, f'{a} + {b} = {total}, added column by column with carries'), f'{a} + {b}'


def journey(typed='4207', add='1'):
    """A number's trip through a program: typed in base ten, kept and changed in base two, shown in base ten."""
    n, k = int(typed), int(add)
    m = n + k
    stages = [('you type', typed, 'base ten, as text', PALE),
              ('the machine keeps', format(n, 'b'), 'base two, as bits', SKY),
              (f'after adding {k}', format(m, 'b'), 'base two, as bits', SKY),
              ('you read', str(m), 'base ten, as text', PALE)]
    bw, gap, left, top = 118, 72, 12, 34
    W = left * 2 + 4 * bw + 3 * gap
    body = ''
    for i, (title, val, cap, fill) in enumerate(stages):
        x = left + i * (bw + gap)
        body += T(x + bw / 2, top - 11, title, 13.5, fill='#444')
        body += R(x, top, bw, 54, fill=fill, sw=2.2, rx=6)
        body += T(x + bw / 2, top + 34, val, 18 if len(val) < 8 else 13.5, weight='bold', mono=True)
        body += T(x + bw / 2, top + 76, cap, 12.5, fill='#333')
    for i, label in enumerate(('to bits', f'add {k}', 'to digits')):
        x1 = left + i * (bw + gap) + bw + 4
        x2 = x1 + gap - 8
        body += A(x1, top + 32, x2, top + 32, sw=2.2, head=9)
        body += T((x1 + x2) / 2, top + 20, label, 12.5, weight='bold')
    body += T(W / 2, top + 108, 'base ten is only the edge: the keys and the screen; inside, everything is bits', 13.5, weight='bold')
    return svg(W, top + 124, body, f'{typed} typed in base ten, kept as bits, {k} added, shown as {m}'), f'{typed} + {k}'


def narrow(secret='73', lo='1', hi='100'):
    """Guess the middle of what is left. One row for each guess: the bar is the range of numbers still possible."""
    secret, lo, hi = int(secret), int(lo), int(hi)
    rows, low, high = [], lo, hi
    while low <= high:
        mid = (low + high) // 2
        verdict = 'right' if mid == secret else ('too low' if mid < secret else 'too high')
        rows.append((low, high, mid, verdict))
        if mid == secret:
            break
        if mid < secret:
            low = mid + 1
        else:
            high = mid - 1
    left, right, rowh, top = 96, 520, 34, 34
    cw = (right - left) / (hi - lo + 1)
    X = lambda v: left + (v - lo) * cw                   # noqa: E731
    W, H = 740, top + rowh * len(rows) + 40
    body = T(left, 20, str(lo), 13, anchor='start', fill='#444') + T(right, 20, str(hi), 13, anchor='end', fill='#444')
    for i, (l, h, m, verdict) in enumerate(rows):
        y = top + i * rowh
        found = verdict == 'right'
        body += T(10, y + 21, f'guess {i + 1}', 13.5, anchor='start')
        body += R(X(l), y + 4, X(h + 1) - X(l), 22, fill=MINT if found else SKY, sw=1.8, rx=3)
        body += L(X(m + .5), y + 1, X(m + .5), y + 29, sw=3.4)
        body += T(right + 16, y + 21, f'{m}: {verdict}', 14, anchor='start', weight='bold')
        body += T(right + 128, y + 21, f'{h - l + 1} possible', 12.5, anchor='start', fill='#555')
    ys = top + rowh * len(rows)
    body += L(X(secret + .5), top - 6, X(secret + .5), ys + 4, sw=1.6, dash='5 4')
    body += T(X(secret + .5), ys + 22, f'the secret: {secret}', 13.5, weight='bold')
    return svg(W, H, body, f'guessing {secret} between {lo} and {hi} by always asking about the middle: {len(rows)} guesses'), f'{secret} in {lo} to {hi}'


def ring(m='7', start='0', steps='100'):
    """A ring of m places, like a clock face. Walk `steps` places clockwise from `start`: the walk goes round and round, so only the remainder counts."""
    m, s, d = int(m), int(start), int(steps)
    q, r = divmod(d, m)
    e = (s + d) % m
    names = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'] if m == 7 else [str(i) for i in range(m)]
    cx, cy, R0, RN = 250, 174, 110, 24                 # R0: radius of the ring of places; RN: radius of one place
    W, H = 500, 370
    ang = lambda k: -math.pi / 2 + 2 * math.pi * k / m                                          # noqa: E731
    pt = lambda k, rad=R0: (cx + rad * math.cos(ang(k)), cy + rad * math.sin(ang(k)))           # noqa: E731
    body = C(cx, cy, R0, fill='none', sw=1.6)
    if r:                                              # the walk that is left over, drawn outside the ring
        Ra = R0 + 36
        (x1, y1), (x2, y2) = pt(s, Ra), pt(s + r, Ra)
        arc = f'M{x1:g} {y1:g} A{Ra} {Ra} 0 {1 if r > m / 2 else 0} 1 {x2:g} {y2:g}'
        body += P(arc, stroke=INK, sw=15) + P(arc, stroke=SKY, sw=9)
        th = ang(s + r)
        tx, ty, nx, ny = -math.sin(th), math.cos(th), math.cos(th), math.sin(th)
        body += (f'<polygon points="{x2 + tx * 14:g},{y2 + ty * 14:g} {x2 - tx * 3 + nx * 12:g},{y2 - ty * 3 + ny * 12:g} '
                 f'{x2 - tx * 3 - nx * 12:g},{y2 - ty * 3 - ny * 12:g}" fill="{INK}"/>')
    for k in range(m):
        x, y = pt(k)
        body += C(x, y, RN, fill=GOLD if k == s else (MINT if k == e else '#fff'), sw=2.2)
        body += T(x, y + 5, names[k], 14, weight='bold')
    body += T(cx, cy - 18, f'{s} + {d} = {s + d}', 18, weight='bold')
    body += T(cx, cy + 5, f'{d} = {q} \u00d7 {m} + {r}', 16)
    body += T(cx, cy + 28, f'lands on {names[e]}', 17, weight='bold')
    turns = f'{q} full turn' + ('' if q == 1 else 's')
    body += T(W / 2, H - 38, f'{turns}, then {r} more place' + ('' if r == 1 else 's') + f': only the {r} matters', 14.5, weight='bold')
    body += T(W / 2, H - 16, 'gold: start  \u00b7  green: landing place  \u00b7  blue: the part left over', 12.5, fill='#333')
    return svg(W, H, body, f'a ring of {m} places: walk {d} places clockwise from place {s} and land on place {e}, because {d} = {q} x {m} + {r}'), \
        f'{d} places round a ring of {m}'


def bell(mean='0', sd='1'):
    """The bell curve with the bands one, two and three spreads either side of the middle."""
    W, H = 640, 352
    x0, y0, u, top = 320, 212, 84, 150                       # u: pixels for one spread; top: height of the peak

    def f(t):                                                # the curve, drawn as a height in pixels
        return top * math.exp(-t * t / 2)

    def band(a, b, fill):
        n = 60
        xs = [a + (b - a) * i / n for i in range(n + 1)]
        pts = [(x0 + t * u, y0 - f(t)) for t in xs]
        d = f'M{x0 + a * u:g} {y0:g} ' + ' '.join(f'L{x:.1f} {y:.1f}' for x, y in pts) + f' L{x0 + b * u:g} {y0:g} Z'
        return P(d, fill=fill, stroke='none')
    body = band(-3, 3, GOLD) + band(-2, 2, MINT) + band(-1, 1, SKY)
    curve = ' '.join(('M' if i == 0 else 'L') + f'{x0 + (-3.6 + 7.2 * i / 120) * u:.1f} {y0 - f(-3.6 + 7.2 * i / 120):.1f}' for i in range(121))
    body += P(curve, stroke=INK, sw=2.6)
    body += L(x0 - 3.7 * u, y0, x0 + 3.7 * u, y0, sw=2)
    for k in range(-3, 4):
        body += L(x0 + k * u, y0, x0 + k * u, y0 + 7, sw=1.8)
        label = 'middle' if k == 0 else (f'{k:+d}'.replace('-', '\u2212') + '\u03c3')
        body += T(x0 + k * u, y0 + 25, label, 14, weight='bold' if k == 0 else 'normal')
    for k, pct, yy in ((1, '68.3%', 262), (2, '95.4%', 290), (3, '99.7%', 318)):
        body += L(x0 - k * u, yy - 9, x0 - k * u, yy - 2, sw=1.6) + L(x0 + k * u, yy - 9, x0 + k * u, yy - 2, sw=1.6)
        body += L(x0 - k * u, yy - 2, x0 + k * u, yy - 2, sw=1.6)
        body += T(x0, yy + 14, f'within {k} \u03c3 of the middle: {pct}', 14, weight='bold')
    for i, line in enumerate(('\u03c3 (sigma) is the spread:', 'one typical distance', 'from the middle')):
        body += T(W - 10, 44 + i * 19, line, 13.5, anchor='end', fill='#333')
    return svg(W, H, body, 'the bell curve: 68.3 percent of values lie within one spread of the middle, 95.4 percent within two and 99.7 percent within three'), \
        'the 68-95-99.7 rule'


def gapbar(lo1='-0.74', hi1='4.74', lo2='0.63', hi2='3.37', gap='2.0'):
    """Two 95 percent intervals for the gap between two rates, in points, with the zero line: one crosses it, one does not."""
    lo1, hi1, lo2, hi2, g = float(lo1), float(hi1), float(lo2), float(hi2), float(gap)
    W, H = 640, 292
    left, right = 70, 600
    lo, hi = -2.0, 6.0
    X = lambda v: left + (v - lo) / (hi - lo) * (right - left)             # noqa: E731
    minus = lambda t: t.replace('-', '\u2212')                            # noqa: E731
    body = ''
    for v in range(-2, 7):
        body += L(X(v), 54, X(v), 214, stroke='#c2c2c2', sw=1) + T(X(v), 234, minus(str(v)), 13, fill='#444')
    body += L(X(0), 46, X(0), 218, sw=2.6, dash='6 4') + T(X(0), 30, 'no difference', 14, weight='bold')
    rows = ((lo1, hi1, ROSE, '1,000 each: reaches below 0, cannot tell yet'),
            (lo2, hi2, MINT, '4,000 each: wholly above 0, B is better'))
    for i, (a, b, fill, caption) in enumerate(rows):
        y = 112 + i * 78
        body += T(X(0) + 14, y - 26, caption, 13.5, anchor='start', weight='bold')
        body += R(X(a), y - 16, X(b) - X(a), 32, fill=fill, sw=2.2, rx=4)
        body += T(X(a) + 7, y + 5, minus(f'{a:+.2f}'), 13, anchor='start') + T(X(b) - 7, y + 5, minus(f'{b:+.2f}'), 13, anchor='end')
        body += C(X(g), y, 7, fill=INK)
    body += T((left + right) / 2, H - 14, 'the gap between the two rates, in percentage points; the dot is the measured gap, +2.00', 12.5, fill='#333')
    return svg(W, H, body, 'two 95 percent intervals for the gap between two conversion rates: with 1,000 visitors each the interval reaches below zero, with 4,000 each it does not'), \
        'intervals for an A/B gap'


def betacurves(a1='4', b1='8', a2='31', b2='71', a3='301', b3='701'):
    """Three beta curves for the same click rate seen through more and more data: the belief narrows round the true rate."""
    sets = [(int(a1), int(b1)), (int(a2), int(b2)), (int(a3), int(b3))]
    W, H = 640, 316
    x0, base, u = 40, 262, 800                                # u: pixels for a rate of 1.0 (so 0.7 fills 560 px)
    xmax = 0.7

    def dens(a, b, x):
        lg = math.lgamma(a + b) - math.lgamma(a) - math.lgamma(b)
        return math.exp(lg + (a - 1) * math.log(x) + (b - 1) * math.log(1 - x))
    top = max(dens(a, b, a / (a + b)) for a, b in sets)       # the tallest peak sets the height scale
    k = 214 / top
    body = ''
    for i in range(0, 8):
        x = x0 + i / 10 * u
        body += L(x, base, x, base + 6, sw=1.8) + T(x, base + 24, f'{i / 10:.1f}', 13, fill='#444')
    body += L(x0, base, x0 + xmax * u + 8, base, sw=2)
    fills = (ROSE, SKY, MINT)
    for (a, b), fill in zip(sets, fills):
        pts = []
        n = 280
        for j in range(1, n):
            x = xmax * j / n
            d = dens(a, b, x)
            pts.append((x0 + x * u, base - d * k))
        path = f'M{pts[0][0]:.1f} {base:g} ' + ' '.join(f'L{px:.1f} {py:.1f}' for px, py in pts) + f' L{pts[-1][0]:.1f} {base:g} Z'
        body += P(path, fill=fill, stroke=INK, sw=2)
    body += L(x0 + 0.3 * u, base, x0 + 0.3 * u, 40, sw=2, dash='6 4')
    body += T(x0 + 0.3 * u, 30, 'the real rate: 0.3', 13.5, weight='bold')
    for i, ((a, b), fill) in enumerate(zip(sets, fills)):
        n_all = a + b - 2
        yy = 72 + i * 26
        body += R(66, yy - 14, 22, 18, fill=fill, sw=1.8, rx=3)
        body += T(98, yy, f'{a - 1} clicks in {n_all:,} visits', 13.5, anchor='start')
    body += T((x0 + x0 + xmax * u) / 2, H - 8, 'the click rate we believe in (the more data, the narrower the belief)', 13, fill='#333')
    return svg(W, H, body, 'three beta curves for the same click rate of 0.3: with 10 visits the belief is wide, with 100 it is narrower, with 1,000 it is narrow'), \
        'a belief that narrows with data'


def triangle(top='Amount', left='Rate', right='Time'):
    """The cover-up triangle: top = left x right. Cover the one you want and what is left tells you how to get it."""
    top, left, right = (x.replace('_', ' ') for x in (top, left, right))
    W, H = 640, 214
    body = P('M160 14 L36 182 L284 182 Z', fill=PALE, sw=2.4)
    body += L(98, 98, 222, 98, sw=2.2) + L(160, 98, 160, 182, sw=2.2)
    body += T(160, 78, top, 17, weight='bold')
    body += T(98, 148, left, 17, weight='bold') + T(222, 148, right, 17, weight='bold')
    rows = [f'{top} = {left} × {right}', f'{left} = {top} ÷ {right}', f'{right} = {top} ÷ {left}']
    for i, r in enumerate(rows):
        body += T(330, 72 + i * 40, r, 18, anchor='start', weight='bold' if i == 0 else 'normal')
    body += T(330, 196, 'cover the one you want to find', 13, anchor='start', fill='#333')
    return svg(W, H, body, f'a triangle with {top} on top, {left} and {right} below: {top} is {left} times {right}'), \
        f'{top} = {left} × {right}'


def ruler(*marks):
    """A distance ruler: kilometres on one row, the round-trip floor in milliseconds on the next, marks for named pairs.
    ruler Dallas-Chicago=1300 New_York-London=5570"""
    W, H = 660, 236
    x0, x1, top_km = 130, 618, 20000
    X = lambda km: x0 + (x1 - x0) * km / top_km                         # noqa: E731
    y = 150
    body = L(x0 - 6, y, x1 + 6, y, sw=2.4)
    for km in range(0, top_km + 1, 1000):
        big = km % 5000 == 0
        body += L(X(km), y - (9 if big else 5), X(km), y + (9 if big else 5), sw=2 if big else 1.4)
        if big:
            body += T(X(km), y + 28, f'{km:,}', 13.5, weight='bold')
            body += T(X(km), y + 52, f'{km // 100}', 13.5, weight='bold')
    body += T(x0 - 16, y + 28, 'km', 13, anchor='end', fill='#333') + T(x0 - 16, y + 52, 'ms, round trip', 13, anchor='end', fill='#333')
    levels = (30, 66, 102)
    for i, m in enumerate(marks):
        name, km = m.rsplit('=', 1)
        km = float(km)
        label = name.replace('_', ' ').replace('-', '–')
        h = levels[i % 3]
        body += L(X(km), y, X(km), y - h, sw=1.6, dash='4 3')
        body += C(X(km), y, 5, fill=INK)
        body += T(X(km), y - h - 22, label, 13, weight='bold')
        body += T(X(km), y - h - 7, f'{km:,.0f} km · {km / 100:,.1f} ms', 12.5, fill='#222')
    return svg(W, H, body, 'a ruler of distance in kilometres, with the round-trip time floor in milliseconds underneath: one millisecond for every hundred kilometres'), \
        'distance and the round-trip floor'


def inbox(lam='2', w='5', per='minute', unit='minutes'):
    """Little's law as a picture: items come in, stay a while, go out. Dots inside = L = lam x w."""
    lam_v, w_v = float(lam), float(w)
    big_l = lam_v * w_v
    W, H = 640, 226
    body = R(196, 40, 248, 112, fill=SKY, sw=2.4, rx=10)
    body += A(26, 96, 190, 96, sw=2.4) + A(450, 96, 614, 96, sw=2.4)
    body += T(108, 78, f'{lam} arrive per {per}', 14.5, weight='bold') + T(532, 78, f'{lam} leave per {per}', 14.5, weight='bold')
    n = min(int(round(big_l)), 30)
    cols = 5 if n <= 10 else 10
    for k in range(n):
        r, c = divmod(k, cols)
        row_n = min(cols, n - r * cols)
        body += C(320 + (c - (row_n - 1) / 2) * 26, 62 + r * 26, 9, fill='#fff', sw=1.9)
    body += T(320, 142, f'L = {big_l:g} inside, on average', 14.5, weight='bold') if n <= 20 else ''
    body += P('M196 166 L196 174 L444 174 L444 166', sw=1.8)
    body += T(320, 194, f'each one stays W = {w} {unit} on average', 14.5)
    body += T(320, 216, f'L = λ × W = {lam} × {w} = {big_l:g}', 15.5, weight='bold')
    return svg(W, H, body, f'a box with {lam} items arriving per {per}, each staying {w} {unit}: on average {big_l:g} are inside'), \
        f'{big_l:g} inside = {lam} per {per} × {w} {unit}'


def qcurve():
    """How long a request spends in one server, as a multiple of the bare work time, as the server gets busier."""
    W, H = 660, 330
    x0, x1, y0, y1, ymax = 84, 628, 282, 28, 20.0
    X = lambda r: x0 + (x1 - x0) * r                                    # noqa: E731
    Y = lambda v: y0 - (y0 - y1) * (min(v, ymax) - 0) / ymax            # noqa: E731
    body = L(x0, y0, x1 + 6, y0, sw=2.2) + L(x0, y0, x0, y1 - 8, sw=2.2)
    for pc in (0, 25, 50, 75, 100):
        body += L(X(pc / 100), y0, X(pc / 100), y0 + 7) + T(X(pc / 100), y0 + 24, f'{pc}%', 13.5)
    for v in (1, 5, 10, 15, 20):
        body += L(x0 - 7, Y(v), x0, Y(v)) + T(x0 - 12, Y(v) + 5, f'{v}×', 13.5, anchor='end')
    pts = [(r / 400, 1 / (1 - r / 400)) for r in range(0, 381)]             # up to 95 percent
    body += P('M' + ' L'.join(f'{X(r):.1f} {Y(v):.1f}' for r, v in pts), sw=3.2)
    body += L(X(1), y0, X(1), y1 - 8, sw=1.8, dash='7 5')
    body += T(X(1) + 15, (y0 + y1) / 2, 'full load: it never settles', 13.5, weight='bold',
              extra=f' transform="rotate(-90 {X(1) + 15:g} {(y0 + y1) / 2:g})"')
    marks = [(0.5, 2, 'end', -12, -7), (0.8, 5, 'end', -12, -7), (0.9, 10, 'end', -12, -7), (0.95, 20, 'end', -12, -7)]
    for r, v, anchor, dx, dy in marks:
        body += L(X(r), Y(v), X(r), y0, sw=1.2, dash='3 3') + L(x0, Y(v), X(r), Y(v), sw=1.2, dash='3 3')
        body += C(X(r), Y(v), 5.5, fill=INK)
        body += T(X(r) + dx, Y(v) + dy, f'{int(r * 100)}% busy: {v}×', 14, anchor=anchor, weight='bold')
    body += T((x0 + x1) / 2, H - 6, 'how busy the worker is', 14, fill='#222')
    body += T(14, (y0 + y1) / 2, 'time in the system ÷ bare work time', 13.5, fill='#222', extra=f' transform="rotate(-90 14 {(y0 + y1) / 2:g})"')
    return svg(W, H, body, 'a curve that climbs slowly and then shoots up: at 50 percent busy a request takes 2 times its bare work time, at 80 percent 5 times, at 90 percent 10 times, at 95 percent 20 times'), \
        'the wait climbs steeply near full load'


# ---------------------------------------------------------------------------------------------------------------
# Figures for the System Design Atlas, laws 5 to 12

def _fx(x, d=8):
    """A fraction written without a tail of zeros: 0.000001, not 0.00000100 or 1e-06."""
    s = f'{x:.{d}f}'.rstrip('0').rstrip('.')
    return s or '0'


def series(n='5', a='99.9'):
    """Parts in a row, all needed: the chain works only when every part works. a = each part's uptime in percent."""
    n, a = int(n), float(a)
    total = (a / 100) ** n * 100
    W, gap = 660, 28
    bw = min(84, (W - 90 - (n - 1) * gap) / n)
    x0 = (W - (n * bw + (n - 1) * gap)) / 2
    xe = x0 + n * bw + (n - 1) * gap
    y = 30
    body = A(x0 - 36, y + 29, x0 - 2, y + 29, sw=2) + A(xe + 2, y + 29, xe + 36, y + 29, sw=2)
    for i in range(n):
        x = x0 + i * (bw + gap)
        body += R(x, y, bw, 58, fill=PALE if i % 2 == 0 else PALE2, rx=8, sw=2)
        body += T(x + bw / 2, y + 24, f'part {i + 1}', 14.5, weight='bold')
        body += T(x + bw / 2, y + 45, f'up {a:g}%', 13.5)
        if i:
            body += A(x - gap + 2, y + 29, x - 2, y + 29, sw=2)
    body += P(f'M{x0:g} {y + 70} L{x0:g} {y + 78} L{xe:g} {y + 78} L{xe:g} {y + 70}', sw=1.8)
    prod = ' × '.join([_fx(a / 100)] * n)
    body += T(W / 2, y + 104, f'{prod} = {total / 100:.3f}', 15.5, weight='bold')
    body += T(W / 2, y + 128, f'every part must work, so the chain works {total:.2f}% of the time', 14.5)
    return svg(W, y + 144, body, f'{n} parts in a row, each up {a:g} percent of the time; a request that needs all of them works {total:.2f} percent of the time'), \
        f'{n} parts in a row, all needed'


def parallel(k='3', q='1'):
    """Copies side by side, any one will do: the group is down only when every copy is down. q = each copy's downtime in percent."""
    k, q = int(k), float(q)
    group = (q / 100) ** k * 100
    W, bh, gap, y0 = 660, 40, 14, 24
    cx1, cx2 = 150, 510
    top, bot = y0 + bh / 2, y0 + (k - 1) * (bh + gap) + bh / 2
    mid = (top + bot) / 2
    body = A(40, mid, cx1 - 1, mid, sw=2) + A(cx2 + 1, mid, W - 40, mid, sw=2)
    body += L(cx1, top, cx1, bot, sw=2.2) + L(cx2, top, cx2, bot, sw=2.2)
    for i in range(k):
        yc = y0 + i * (bh + gap)
        body += L(cx1, yc + bh / 2, 205, yc + bh / 2, sw=2) + L(455, yc + bh / 2, cx2, yc + bh / 2, sw=2)
        body += R(205, yc, 250, bh, fill=PALE if i % 2 == 0 else PALE2, rx=8, sw=2)
        body += T(330, yc + 25, f'copy {i + 1} · down {q:g}% of the time', 14.5, weight='bold')
    yb = y0 + k * bh + (k - 1) * gap + 32
    prod = ' × '.join([_fx(q / 100)] * k)
    body += T(W / 2, yb, f'down only if every copy is down: {prod} = {_fx(group / 100)}', 15, weight='bold')
    body += T(W / 2, yb + 24, f'so the group is down {_fx(group)}% of the time', 14.5)
    return svg(W, yb + 40, body, f'{k} copies side by side, each down {q:g} percent of the time; a request works if any one copy works, so the group is down only {_fx(group)} percent of the time'), \
        f'{k} copies side by side, any one will do'


def fanout(n='6'):
    """A request sends n calls at once and waits for all of them: it ends when the slowest one ends."""
    n = max(3, min(int(n), 8))
    base = [64, 46, 78, 52, 58, 70, 44, 60]
    slow = n // 2
    W, x0, long_bar = 660, 150, 330
    y0 = 30
    body = ''
    for i in range(n):
        yy = y0 + i * 32
        d = long_bar if i == slow else base[i]
        body += T(x0 - 12, yy + 16, f'call {i + 1}', 13.5, anchor='end')
        body += R(x0, yy, d, 22, fill=ROSE if i == slow else SKY, rx=4, sw=1.8)
    end = x0 + long_bar
    ybot = y0 + n * 32 - 6
    body += T(end - 10, y0 + slow * 32 + 16, 'one slow call', 13.5, anchor='end', weight='bold')
    body += L(end, y0 - 12, end, ybot + 8, sw=2, dash='7 5')
    body += A(x0, ybot + 16, x0 + 410, ybot + 16, sw=2) + T(x0 + 418, ybot + 21, 'time', 13.5, anchor='start')
    body += T(end, ybot + 46, 'the request is done only here', 14.5, weight='bold')
    return svg(W, ybot + 62, body, f'a request sends {n} calls at once; five finish quickly and one is slow, and the request finishes only when the slow one does'), \
        f'{n} calls at once; the slowest sets the time'


def amdahl(*pcts):
    """Speed-up against number of machines (both on log scales) for jobs with a given share of serial work, in percent."""
    pcts = [float(p) for p in (pcts or ('1', '5', '25'))]
    W, H = 660, 330
    x0, x1, y0, y1, top = 84, 520, 282, 28, 7.0
    X = lambda n: x0 + (x1 - x0) * math.log2(n) / 10                                   # noqa: E731
    Y = lambda v: y0 - (y0 - y1) * math.log2(min(v, 2 ** top)) / top                    # noqa: E731
    body = L(x0, y0, x1 + 6, y0, sw=2.2) + L(x0, y0, x0, y1 - 8, sw=2.2)
    for e in range(0, 11, 2):
        body += L(X(2 ** e), y0, X(2 ** e), y0 + 7) + T(X(2 ** e), y0 + 24, f'{2 ** e:,}', 13.5)
    for v in (1, 4, 16, 64):
        body += L(x0 - 7, Y(v), x0, Y(v)) + T(x0 - 12, Y(v) + 5, f'{v}×', 13.5, anchor='end')
    ideal = [(2 ** (e / 4), 2 ** (e / 4)) for e in range(0, 29)]
    body += P('M' + ' L'.join(f'{X(n):.1f} {Y(v):.1f}' for n, v in ideal), sw=1.6, extra='stroke-dasharray="2 5"')
    body += T(X(2 ** 5.2) - 8, Y(2 ** 5.2) - 8, 'no serial work', 13, anchor='end', fill='#333')
    dashes = ['', '9 5', '3 4']
    for j, pc in enumerate(pcts):
        s = pc / 100
        pts = [(2 ** (e / 4), 1 / (s + (1 - s) / 2 ** (e / 4))) for e in range(0, 41)]
        body += P('M' + ' L'.join(f'{X(n):.1f} {Y(v):.1f}' for n, v in pts), sw=3.2, extra=(f'stroke-dasharray="{dashes[j % 3]}"' if dashes[j % 3] else ''))
        yend = Y(pts[-1][1])
        body += T(x1 + 12, yend - 3, f'{pc:g}% serial', 13.5, anchor='start', weight='bold')
        body += T(x1 + 12, yend + 13, f'never above {1 / s:g}×', 13, anchor='start')
    body += T((x0 + x1) / 2, H - 6, 'number of machines (each step doubles)', 14, fill='#222')
    body += T(14, (y0 + y1) / 2, 'speed-up (each step ×4)', 13.5, fill='#222', extra=f' transform="rotate(-90 14 {(y0 + y1) / 2:g})"')
    return svg(W, H, body, 'speed-up against number of machines on log scales: with no serial work the speed-up equals the machines; with a serial share the curve flattens at one divided by that share'), \
        'speed-up flattens at 1 ÷ the serial share'


def skew():
    """Two machines whose clocks differ by 5 ms: the arrival is stamped before the send."""
    W, H = 660, 322
    xa, xb = 190, 480
    body = L(xa, 40, xa, 236, sw=2.4) + L(xb, 40, xb, 236, sw=2.4)
    body += T(xa, 26, 'machine A', 15, weight='bold') + T(xb, 26, 'machine B', 15, weight='bold')
    body += T(xa, 256, 'clock 5 ms ahead', 13.5, fill='#333') + T(xb, 256, 'clock right', 13.5, fill='#333')
    ya, yb = 92, 156
    body += A(xa + 4, ya, xb - 4, yb, sw=2.4)
    body += C(xa, ya, 5.5, fill=INK) + C(xb, yb, 5.5, fill=INK)
    body += T(xa - 14, ya - 2, 'send', 14, anchor='end', weight='bold') + T(xa - 14, ya + 15, 'stamped 10.005', 14, anchor='end')
    body += T(xb + 14, yb - 2, 'arrive', 14, anchor='start', weight='bold') + T(xb + 14, yb + 15, 'stamped 10.002', 14, anchor='start')
    body += T((xa + xb) / 2, 106, 'takes 2 ms', 13.5, fill='#333')
    body += T(W / 2, 288, 'true times: sent at 10.000, arrived at 10.002', 14, fill='#222')
    body += T(W / 2, 308, 'by the stamps the arrival is 3 ms before the send', 15, weight='bold')
    return svg(W, H, body, 'machine A sends a message stamped 10.005 by its clock, which is 5 ms ahead; it arrives 2 ms later at machine B, stamped 10.002, so by the stamps it arrives 3 ms before it was sent'), \
        'the arrival is stamped before the send'


def _xmark(cx, cy, r=7):
    return L(cx - r, cy - r, cx + r, cy + r, sw=2.8) + L(cx - r, cy + r, cx + r, cy - r, sw=2.8)


def silence():
    """Four different things that look the same to the sender: nothing comes back."""
    W, H = 660, 282
    sx, rx_ = 232, 436
    rows = [('request lost', 'not done'), ('receiver down', 'not done'), ('reply lost', 'done'), ('reply too late', 'done')]
    body = T(sx + 17, 20, 'sender', 14, weight='bold') + T(rx_ + 17, 20, 'receiver', 14, weight='bold')
    for i, (name, done) in enumerate(rows):
        y = 56 + i * 58
        body += T(14, y + 5, name, 14, anchor='start', weight='bold') + T(14, y + 22, f'work {done}', 13, anchor='start', fill='#333')
        body += R(sx, y - 18, 34, 36, fill=PALE, rx=6, sw=2) + R(rx_, y - 18, 34, 36, fill=PALE2 if i != 1 else '#c4c4c4', rx=6, sw=2,
                                                                   extra='stroke-dasharray="5 3"' if i == 1 else '')
        out_end = (sx + rx_) / 2 if i == 0 else rx_ - 2
        body += A(sx + 36, y - 7, out_end, y - 7, sw=2)
        if i == 0:
            body += _xmark(out_end + 12, y - 7)
        if i == 1:
            body += _xmark(rx_ + 17, y)
        if i == 2:
            body += A(rx_ - 2, y + 9, (sx + rx_) / 2 + 20, y + 9, sw=2) + _xmark((sx + rx_) / 2 + 8, y + 9)
        if i == 3:
            body += A(rx_ - 2, y + 9, sx + 38, y + 9, sw=2, stroke='#777') + T((sx + rx_ + 36) / 2, y + 27, 'after the timeout', 12.5, fill='#333')
        body += T(rx_ + 54, y + 5, 'sender hears nothing', 13.5, anchor='start')
    return svg(W, H, body, 'four ways to hear nothing back: the request was lost, the receiver was down, the reply was lost, or the reply came after the timeout; in the last two the work was done'), \
        'four causes, one silence'


def replicas():
    """Copies that get the same commands in the same order agree; with different orders they need not."""
    W, H = 660, 262
    groups_ = [('same order', 24, [['−80', '−60', '+50']] * 3, ['ends 70', 'ends 70', 'ends 70'], ['refused −60'] * 3, PALE),
               ('different orders', 348, [['−80', '−60', '+50'], ['+50', '−80', '−60'], ['−60', '−80', '+50']],
                ['ends 70', 'ends 10', 'ends 90'], ['refused −60', 'none refused', 'refused −80'], PALE2)]
    body = ''
    for title, gx, logs, ends, refused, fill in groups_:
        body += T(gx + 144, 22, title, 15, weight='bold')
        for i in range(3):
            x = gx + i * 100
            body += R(x, 36, 88, 168, fill=fill, rx=8, sw=2)
            body += T(x + 44, 58, 'start 100', 13.5, fill='#333')
            for j, c in enumerate(logs[i]):
                body += T(x + 44, 86 + j * 24, c, 15.5, weight='bold')
            body += L(x + 12, 148, x + 76, 148, sw=1.4)
            body += T(x + 44, 170, ends[i], 15, weight='bold')
            body += T(x + 44, 192, refused[i], 12.5, fill='#333')
    body += T(168, 232, 'all three agree', 14.5, weight='bold') + T(492, 232, 'three different answers', 14.5, weight='bold')
    body += T(W / 2, 252, 'start 100; a withdrawal that would go below zero is refused', 13, fill='#333')
    return svg(W, H, body, 'three copies of a bank account start at 100 and receive the commands minus 80, minus 60 and plus 50; in the same order all end at 70, in three different orders they end at 70, 10 and 90'), \
        'same order, same state'


def quorum(n='5', w='3', r='3'):
    """n copies in a row. A write reached w of them, a read asks r of them. Pushed as far apart as they can go, the two groups still share w + r - n copies."""
    n, w, r = int(n), int(w), int(r)
    least = max(0, w + r - n)
    bw = min(64, int((440 - 8 * (n - 1)) / n))
    x0, W = 176, 660
    rows = [('write', f'reached {w} of {n}', 34, lambda i: i < w, PALE),
            ('read', f'asks {r} of {n}', 106, lambda i: i >= n - r, PALE2),
            ('in both', f'at least {least}', 178, lambda i: i < w and i >= n - r, MINT)]
    body = ''
    for name, sub, y, member, fill in rows:
        body += T(24, y + 20, name, 15.5, anchor='start', weight='bold') + T(24, y + 38, sub, 13, anchor='start', fill='#333')
        for i in range(n):
            on = member(i)
            body += R(x0 + i * (bw + 8), y, bw, 52, fill=fill if on else '#fff', rx=8, sw=2.6 if on else 1.4,
                      stroke=INK if on else SOFT, extra='' if on else 'stroke-dasharray="4 3"')
            body += T(x0 + i * (bw + 8) + bw / 2, y + 31, ('✓ ' if name == 'in both' and on else '') + str(i + 1), 15,
                      weight='bold' if on else 'normal', fill=INK if on else SOFT)
    v = w + r - n
    vs = str(v) if v >= 0 else f'−{-v}'
    sums = f'{w} + {r} − {n} = {vs}' + ('' if v > 0 else ', so nothing forces a shared copy')
    body += T(W / 2, 258, f'least overlap: {sums}', 15, weight='bold')
    body += T(W / 2, 280, 'the two groups are drawn as far apart as they can go', 13, fill='#333')
    return svg(W, 292, body, f'{n} copies in a row; a write reached {w} of them and a read asks {r} of them; however they are placed the two groups share at least {least} copies'), \
        f'a write of {w} and a read of {r} among {n} copies'


def partition():
    """Five copies cut into a side of three and a side of two. Each side is asked for a withdrawal of 80 and approves it."""
    W, H = 660, 292
    body = ''
    sides = [('side A · 3 copies', 24, 3, PALE, 1), ('side B · 2 copies', 384, 2, PALE2, 4)]
    gw = 252
    for title, gx, n, fill, first in sides:
        cx = gx + gw / 2
        body += T(cx, 20, 'request: withdraw 80', 14.5, weight='bold')
        body += A(cx, 28, cx, 60, sw=2)
        body += R(gx, 66, gw, 112, fill='#fff', rx=10, sw=2, stroke=SOFT, extra='stroke-dasharray="5 4"')
        body += T(cx, 84, title, 14.5, weight='bold')
        step = 76 if n == 3 else 100
        x0 = gx + (gw - (n * 64 + (n - 1) * (step - 64))) / 2
        for i in range(n):
            body += R(x0 + i * step, 98, 64, 36, fill=fill, rx=8, sw=2)
            body += T(x0 + i * step + 32, 121, f'copy {first + i}', 13.5, weight='bold')
        body += T(cx, 158, 'sees 100 on its own copy', 13.5, fill='#333')
        body += T(cx, 204, 'approves: 100 − 80 = 20', 14.5, weight='bold')
    body += L(330, 70, 330, 178, stroke=INK, sw=2.4, dash='7 6')
    body += T(330, 124, '✕', 26, weight='bold')
    body += T(330, 196, 'link down', 13.5, fill='#333')
    body += T(W / 2, 250, 'after the repair, both withdrawals count: 100 − 80 − 80 = −60', 15.5, weight='bold')
    body += T(W / 2, 274, 'neither side could know what the other one had done', 13, fill='#333')
    return svg(W, H, body, 'five copies of an account holding 100 are cut into a side of three and a side of two; each side is asked to withdraw 80, sees 100 and approves; after the repair the balance is minus 60'), \
        'a split lets both sides approve 80 from 100'


def retry():
    """A lost reply and a retry: without an id the bank carries the payment out twice; with an id the second copy is answered from memory."""
    W, H = 660, 322
    body = ''
    for title, x0, with_id in (('retry without an id', 12, False), ('retry with an id', 340, True)):
        pw = 308
        cl, bk = x0 + 52, x0 + pw - 52              # the two lifelines
        mid = (cl + bk) / 2
        pay = 'pay 10, id 7' if with_id else 'pay 10'
        body += R(x0, 6, pw, 278, fill='#fff', rx=10, sw=2, stroke=SOFT, extra='stroke-dasharray="5 4"')
        body += T(x0 + pw / 2, 28, title, 15, weight='bold')
        body += R(cl - 38, 38, 76, 28, fill=PALE, rx=6, sw=2) + T(cl, 57, 'shop', 13.5, weight='bold')
        body += R(bk - 38, 38, 76, 28, fill=PALE2, rx=6, sw=2) + T(bk, 57, 'bank', 13.5, weight='bold')
        body += L(cl, 66, cl, 278, stroke=SOFT, sw=1.4, dash='4 4') + L(bk, 66, bk, 278, stroke=SOFT, sw=1.4, dash='4 4')
        # first send: the bank carries it out, the reply is lost
        body += T(mid, 88, pay, 13.5, weight='bold') + A(cl + 2, 94, bk - 2, 94, sw=2)
        body += T(mid, 114, '100 → 90, remember 7' if with_id else 'balance 100 → 90', 13, fill='#333')
        body += A(bk - 2, 134, mid + 24, 134, sw=2, stroke='#777') + _xmark(mid + 10, 134) + T(mid - 6, 158, 'reply lost', 13, fill='#333')
        body += T(mid, 184, 'no reply, so send again', 13, fill='#333')
        # second send: a plain bank carries it out again; a bank with an id answers from memory
        body += T(mid, 208, pay, 13.5, weight='bold') + A(cl + 2, 214, bk - 2, 214, sw=2)
        body += T(mid, 236, 'seen 7: stays 90' if with_id else 'balance 90 → 80', 13, fill='#333')
        body += T(mid, 254, 'done', 13.5, weight='bold') + A(bk - 2, 262, cl + 2, 262, sw=2)
        body += T(x0 + pw / 2, 306, 'charged once: 100 − 10 = 90' if with_id else 'charged twice: 100 − 10 − 10 = 80', 15, weight='bold')
    return svg(W, H, body, 'two timelines of a payment of 10 from an account of 100; the first reply is lost and the shop sends again; without an id the bank carries it out twice and the balance is 80; with an id the second copy is answered from memory and the balance is 90'), \
        'a retry after a lost reply, with and without an id'


def hot():
    """Ten buckets and 100 requests: an even spread, one hot key with 30 of the requests, and the same key split into 5 pieces."""
    W, H = 660, 350
    ybase, k = 236, 4.2                             # the floor of the bars, and the pixels for one request
    panels = (
        ('no hot key', [9, 11, 10, 8, 12, 10, 9, 11, 10, 10], {}, 'busiest 12', '1.2 × the average', 'a read asks 1 bucket'),
        ('one hot key, 30 of 100', [7] * 10, {3: 30}, 'busiest 37', '3.7 × the average', 'a read asks 1 bucket'),
        ('hot key in 5 pieces', [7] * 10, {0: 6, 2: 6, 4: 6, 6: 6, 8: 6}, 'busiest 13', '1.3 × the average', 'a read asks 5 buckets'),
    )
    body = ''
    for i, (title, base, extra, line1, line2, line3) in enumerate(panels):
        x0 = 8 + i * 216
        body += R(x0, 6, 212, 312, fill='#fff', rx=10, sw=2, stroke=SOFT, extra='stroke-dasharray="5 4"')
        body += T(x0 + 106, 28, title, 14.5, weight='bold')
        body += L(x0 + 8, ybase - 10 * k, x0 + 204, ybase - 10 * k, sw=1.4, dash='5 4')      # the average, behind the bars
        for j in range(10):
            bx = x0 + 13 + j * 18.7
            h0, h1 = base[j] * k, extra.get(j, 0) * k
            body += R(bx, ybase - h0, 15, h0, fill=PALE, rx=2, sw=1.6)
            if h1:
                body += R(bx, ybase - h0 - h1, 15, h1, fill=ROSE, rx=2, sw=1.6)
            body += T(bx + 7.5, ybase - h0 - h1 - 5, str(base[j] + extra.get(j, 0)), 12, weight='bold' if h1 else 'normal',
                      extra=' stroke="#fff" stroke-width="3.5" paint-order="stroke"')
        body += L(x0 + 8, ybase, x0 + 204, ybase, sw=2)
        body += T(x0 + 106, 260, line1, 14) + T(x0 + 106, 281, line2, 14.5, weight='bold') + T(x0 + 106, 303, line3, 13, fill='#333')
    body += R(118, 328, 14, 14, fill=PALE, rx=2) + T(138, 340, 'ordinary keys', 13, anchor='start')
    body += R(262, 328, 14, 14, fill=ROSE, rx=2) + T(282, 340, 'the hot key', 13, anchor='start')
    body += L(400, 335, 432, 335, sw=1.4, dash='5 4') + T(440, 340, 'the average, 10 requests', 13, anchor='start')
    return svg(W, H, body, 'three groups of ten buckets sharing 100 requests; with no hot key the buckets hold 8 to 12 requests each; with one hot key that has 30 of the requests, one bucket holds 37 and the others 7; with the hot key split into 5 pieces the busiest bucket holds 13, but a read of the key must ask 5 buckets'), \
        'one hot key puts 37 of 100 requests on one bucket; in 5 pieces, 13'


def _node(x, y, w, h, title, sub='', fill=PALE, sw=2.2, dash='', tsize=15.5):
    """A labelled box of a design picture: a bold name and, under it, one small line."""
    extra = f'stroke-dasharray="{dash}"' if dash else ''
    out = R(x, y, w, h, fill=fill, rx=8, sw=sw, extra=extra)
    if sub:
        out += T(x + w / 2, y + h / 2 - 2, title, tsize, weight='bold') + T(x + w / 2, y + h / 2 + 16, sub, 12.5, fill='#222')
    else:
        out += T(x + w / 2, y + h / 2 + 5, title, tsize, weight='bold')
    return out


def _arch_box():
    """Rung 1: the phones talk to one machine that holds the program, the database and the photos on one disk."""
    W, H = 660, 236
    body = _node(8, 78, 112, 84, 'phones', 'the daily users', fill='#fff', sw=2)
    body += A(122, 120, 198, 120, sw=2.4) + T(160, 104, '100 calls', 12.5) + T(160, 148, 'a day each', 12.5)
    body += R(204, 14, 446, 208, fill='#f1f1f1', sw=3.2, rx=12)
    body += T(220, 38, 'one machine', 16.5, anchor='start', weight='bold') + T(636, 38, '4 cores · one 800 GB disk', 13.5, anchor='end')
    body += _node(218, 56, 128, 92, 'program', 'runs the code', fill=PALE)
    body += _node(358, 56, 128, 92, 'database', 'keeps the rows', fill=PALE2)
    body += _node(498, 56, 140, 92, 'photo files', 'keeps the photos', fill=ROSE)
    body += R(218, 164, 420, 42, fill='#d9d9d9', sw=2, rx=6) + T(428, 190, 'all on one disk, and it is the only copy', 14.5, weight='bold')
    return svg(W, H, body, 'phones talk to one machine that holds the program, the database and the photo files on a single disk'), \
        'one machine holds everything'


def _arch_tiers():
    """Rung 2: the database moves to its own machine, the photos to an object store, the database is not public."""
    W, H = 660, 286
    body = _node(8, 92, 100, 84, 'phones', 'the daily users', fill='#fff', sw=2)
    body += A(110, 134, 148, 134, sw=2.4)
    body += _node(152, 60, 156, 148, 'program machine', 'runs the code', fill=PALE, tsize=14.5)
    body += A(310, 134, 372, 134, sw=2.4) + T(341, 124, 'rows', 12.5)
    body += R(362, 8, 290, 232, fill='none', sw=2.2, rx=12, extra='stroke-dasharray="6 4"')
    body += _node(378, 26, 156, 90, 'database machine', 'rows on its own disk', fill=PALE2, tsize=14.5)
    body += A(456, 118, 456, 142, sw=2) + T(580, 196, 'not on the', 12.5, fill='#222') + T(580, 212, 'public network', 12.5, fill='#222')
    body += _node(378, 144, 156, 62, 'backups', 'a copy of the rows', fill=MINT, sw=1.8, tsize=14.5)
    body += A(230, 210, 230, 232, sw=2.4) + T(262, 226, 'photos', 12.5, anchor='start')
    body += _node(152, 236, 156, 46, 'object store', '', fill=ROSE, tsize=14.5)
    return svg(W, H, body, 'phones talk to a program machine; the program machine talks to a database machine on its own disk, with backups, and keeps the photos in an object store'), \
        'two tiers and an object store'


def _arch_pair():
    """Rung 3: identical program machines behind a balancer, one database with a standby, all in one zone."""
    W, H = 660, 332
    body = R(122, 6, 530, 254, fill='none', sw=2.2, rx=12, extra='stroke-dasharray="6 4"')
    body += T(138, 30, 'one zone', 15, anchor='start', weight='bold')
    body += _node(8, 108, 100, 84, 'phones', 'the daily users', fill='#fff', sw=2)
    body += A(110, 150, 148, 150, sw=2.4)
    body += _node(152, 108, 100, 84, 'balancer', 'picks a copy', fill=LILAC, tsize=14.5)
    for i, (sub, dash) in enumerate((('copy 1', ''), ('copy 2', ''), ('added later', '6 4'))):
        y = 36 + i * 72
        body += A(254, 150, 298, y + 28, sw=2)
        body += _node(300, y, 112, 56, 'program', sub, fill=PALE, sw=2, dash=dash, tsize=14.5)
        body += A(414, y + 28, 490, 98 + (i - 1) * 9, sw=2)
    body += T(458, 192, 'rows', 12.5)
    body += _node(492, 62, 152, 72, 'database', 'the primary: all rows', fill=PALE2, tsize=14.5)
    body += A(568, 136, 568, 176, sw=2.2) + T(556, 160, 'every write', 12.5, anchor='end')
    body += _node(492, 178, 152, 64, 'standby', 'a copy that follows', fill=MINT, sw=1.8, tsize=14.5)
    body += A(356, 232, 356, 280, sw=2.4) + T(370, 272, 'photos from every copy', 12.5, anchor='start')
    body += _node(300, 284, 112, 42, 'object store', '', fill=ROSE, tsize=14.5)
    return svg(W, H, body, 'phones talk to a balancer that hands each call to one of several identical program machines; all of them use one database that has a standby copy following every write; photos go to an object store; the balancer, the program machines and the database are all in one zone'), \
        'identical program machines behind a balancer, a standby database'


def _arch_copies():
    """Rung 4: a cache beside the program machines, read replicas that follow the primary, an edge cache for photos."""
    W, H = 660, 344
    body = R(112, 6, 540, 278, fill='none', sw=2.2, rx=12, extra='stroke-dasharray="6 4"')
    body += T(128, 30, 'one zone', 15, anchor='start', weight='bold')
    body += _node(4, 138, 96, 84, 'phones', 'the daily users', fill='#fff', sw=2)
    body += A(102, 180, 138, 180, sw=2.4)
    body += _node(140, 138, 92, 84, 'balancer', 'picks a copy', fill=LILAC, tsize=14.5)
    body += A(234, 180, 266, 180, sw=2.4)
    body += R(276, 132, 112, 70, fill=PALE, sw=1.6, rx=8)
    body += _node(266, 142, 112, 70, 'program', 'identical copies', fill=PALE, sw=2, tsize=14.5)
    body += _node(262, 36, 120, 58, 'cache', 'recent answers', fill=PEACH, tsize=14.5)
    body += A(322, 140, 322, 98, sw=2.2) + T(332, 124, 'look first', 12.5, anchor='start')
    body += R(470, 18, 176, 258, fill='none', sw=1.8, rx=10, extra='stroke-dasharray="3 4"')
    body += T(558, 36, 'database and copies', 12.5, fill='#222')
    body += _node(484, 44, 148, 48, 'primary', 'takes every write', fill=PALE2, tsize=14.5)
    body += A(558, 92, 558, 106, sw=2)
    body += _node(484, 106, 148, 44, 'standby', 'follows, waits', fill=MINT, sw=1.8, tsize=14)
    body += _node(484, 172, 148, 44, 'replica', 'follows, answers reads', fill=SKY, sw=1.8, tsize=14)
    body += _node(484, 226, 148, 44, 'replica', 'follows, answers reads', fill=SKY, sw=1.8, tsize=14)
    body += A(380, 160, 482, 70, sw=2.2) + T(424, 104, 'writes', 12.5)
    body += A(380, 196, 482, 194, sw=2.2) + A(380, 204, 482, 248, sw=2.2) + T(414, 262, 'reads that miss', 12.5)
    body += A(54, 224, 54, 298, sw=2.2) + T(64, 258, 'photos', 12.5, anchor='start')
    body += _node(4, 300, 100, 38, 'edge cache', '', fill=PEACH, sw=2, tsize=13.5)
    body += A(106, 319, 150, 319, sw=2.2) + T(128, 308, 'misses', 12.5)
    body += _node(152, 300, 110, 38, 'object store', '', fill=ROSE, sw=2, tsize=13.5)
    return svg(W, H, body, 'phones talk to a balancer and program machines; the program machines look in a cache first, send writes to the primary database and reads that miss to read replicas; the primary is followed by a standby and the replicas; photos go through an edge cache near the phones to the object store; the balancer, program machines, cache and database copies are all in one zone'), \
        'a cache and read replicas beside the program machines, all in one zone'


def _arch_zones():
    """Rung 5: the same parts spread over three zones; the database pair stands in two."""
    W, H = 660, 368
    body = _node(270, 2, 120, 36, 'phones', '', fill='#fff', sw=2, tsize=14.5)
    body += L(330, 38, 330, 48, sw=2.2) + L(146, 48, 514, 48, sw=2.2)
    zones = [(57, 'zone 1', '13 of the 38'), (241, 'zone 2', '13 of the 38'), (425, 'zone 3', '12 of the 38')]
    for x0, name, count in zones:
        body += R(x0, 58, 178, 252, fill='none', sw=2.2, rx=12, extra='stroke-dasharray="6 4"')
        body += T(x0 + 10, 78, name, 14.5, anchor='start', weight='bold')
        body += A(x0 + 89, 48, x0 + 89, 92, sw=2.2)
        body += _node(x0 + 10, 94, 158, 34, 'balancer node', '', fill=LILAC, tsize=14)
        body += A(x0 + 89, 129, x0 + 89, 141, sw=2)
        body += _node(x0 + 10, 142, 158, 50, 'program servers', count, fill=PALE, tsize=14)
        body += _node(x0 + 10, 202, 158, 34, 'cache copy', '', fill=PEACH, tsize=14)
    body += _node(67, 248, 158, 54, 'primary', 'takes every write', fill=PALE2, tsize=14.5)
    body += _node(251, 248, 158, 54, 'standby', 'has every write too', fill=MINT, tsize=14.5)
    body += _node(435, 248, 158, 54, 'replica', 'answers reads', fill=SKY, sw=1.8, tsize=14.5)
    body += A(227, 275, 249, 275, sw=3)
    body += _node(57, 322, 546, 40, 'object store', 'photos', fill=ROSE, sw=2, tsize=14)
    return svg(W, H, body, 'phones reach three balancer nodes, one in each of three zones; each zone holds program servers (13, 13 and 12 of 38) and a copy of the cache; the database primary is in zone 1, its standby in zone 2 and a read replica in zone 3; the object store stands outside the zones'), \
        'program servers, cache copies and balancer nodes in three zones, the database pair in two'


def _arch_shards():
    """Rung 6: the rows are cut into shards, each a primary with a standby; a feed load asks every shard."""
    W, H = 660, 332
    body = _node(57, 2, 366, 44, 'program servers', 'cache and balancer as before', fill=PALE, tsize=15)
    body += L(423, 24, 441, 24, sw=2, dash='4 4')
    body += _node(441, 2, 162, 44, 'shard map', 'who holds what', fill=LILAC, tsize=14.5)
    body += L(240, 46, 240, 66, sw=2.2) + L(146, 66, 514, 66, sw=2.2)
    for x0, name in ((57, 'shard 1'), (241, 'shard 2')):
        body += A(x0 + 89, 66, x0 + 89, 100, sw=2.2)
        body += R(x0, 102, 178, 166, fill='#fafafa', sw=2.2, rx=12)
        body += T(x0 + 10, 122, name, 14.5, anchor='start', weight='bold')
        body += _node(x0 + 10, 132, 158, 54, 'primary', '800 GB of rows', fill=PALE2, tsize=14.5)
        body += A(x0 + 89, 187, x0 + 89, 199, sw=2)
        body += _node(x0 + 10, 200, 158, 54, 'standby', 'the same rows', fill=MINT, tsize=14.5)
    body += A(514, 66, 514, 100, sw=2.2)
    body += R(425, 102, 178, 166, fill='none', stroke=SOFT, sw=2, rx=12, extra='stroke-dasharray="6 4"')
    body += T(435, 122, 'shard 3', 14.5, anchor='start', weight='bold', fill=SOFT)
    body += T(514, 178, 'the next shard:', 14, fill=SOFT) + T(514, 200, 'more room,', 14, fill=SOFT)
    body += T(514, 222, 'one more call', 14, fill=SOFT)
    body += T(330, 292, 'a note: one shard, picked by a hash of its author', 13.5, fill=SOFT)
    body += T(330, 314, 'a feed load: every shard, and the slowest one decides', 13.5, fill=SOFT)
    return svg(W, H, body, 'program servers ask two shards, each a database primary with a standby holding the same rows; a shard map says who holds what; a third shard is drawn dashed as the next step; a note goes to one shard picked by a hash of its author, a feed load goes to every shard'), \
        'program servers asking two shards, each a primary with a standby, a shard map, and a third shard as the next step'


def _arch_feeds():
    """Rung 7: a note is stored once, one message goes to a queue, workers copy it into the feeds of its followers."""
    W, H = 660, 388
    body = _node(57, 2, 366, 44, 'program servers', 'cache and balancer as before', fill=PALE, tsize=15)
    body += L(423, 24, 441, 24, sw=2, dash='4 4')
    body += _node(441, 2, 162, 44, 'famous authors', 'added at read time', fill=PEACH, dash='6 4', tsize=14.5)
    body += A(92, 46, 92, 168, sw=2.2) + T(102, 100, '1 store the note', 12.5, anchor='start')
    body += T(102, 116, "on its author's shard", 12.5, anchor='start')
    body += A(330, 46, 330, 78, sw=2.2) + T(340, 66, '2 one message', 12.5, anchor='start')
    body += _node(270, 78, 120, 52, 'queue', 'a message a note', fill=LILAC, tsize=14.5)
    body += A(392, 104, 430, 104, sw=2.2)
    body += _node(432, 78, 164, 52, 'workers', 'one insert a follower', fill=PALE, tsize=14.5)
    body += L(190, 152, 514, 152, sw=2.2) + A(514, 130, 514, 168, sw=2.2)
    body += A(190, 152, 190, 168, sw=2.2) + A(330, 152, 330, 168, sw=2.2)
    body += T(205, 146, "3 a feed row for each follower, on its shard", 12.5, anchor='start')
    for x0, name in ((57, 'shard 1'), (241, 'shard 2'), (425, 'shards 3 to 33')):
        body += R(x0, 168, 178, 102, fill='#fafafa', sw=2.2, rx=12)
        body += T(x0 + 10, 188, name, 14.5, anchor='start', weight='bold')
        body += _node(x0 + 10, 196, 158, 34, 'notes of its authors', '', fill=PALE2, sw=1.8, tsize=13)
        body += _node(x0 + 10, 234, 158, 32, 'feeds of its readers', '', fill=MINT, sw=1.8, tsize=13)
        body += A(x0 + 89, 270, x0 + 89, 290, sw=2)
    body += _node(57, 290, 546, 44, 'log of changes', 'every change is appended in order; readers remember their place', fill=GOLD, tsize=14.5)
    body += T(330, 356, 'a note: stored once, then copied into the feed of each follower', 13.5, fill=SOFT)
    body += T(330, 376, 'a feed load: one row, from the shard of its reader', 13.5, fill=SOFT)
    return svg(W, H, body, 'program servers store a note on its author\'s shard and put one message in a queue; workers take the messages and write a feed row for each follower on the shard of that follower; every shard holds the notes of its authors and the feeds of its readers; every change is also appended to a log; the notes of famous authors are not copied but added when a feed is read; a feed load reads one row from one shard'), \
        'a note stored once, one message in a queue, workers copying it into the feeds of its followers on every shard, and a log of changes'


def _arch_guards():
    """Rung 8: a door that refuses at a limit; a pool of workers for each store, with a deadline and a breaker on its calls; one store is sick."""
    W, H = 660, 392
    body = T(65, 96, 'requests', 12.5) + A(65, 101, 65, 112, sw=2.2)
    body += _node(6, 112, 118, 74, 'door', 'refuses at a limit', fill=PEACH, tsize=15)
    body += T(65, 204, '1', 15, weight='bold')
    body += A(124, 149, 158, 149, sw=2.4)
    body += R(158, 10, 316, 262, fill='#f1f1f1', sw=3, rx=12)
    body += T(172, 34, 'program server', 16, anchor='start', weight='bold')
    stores = (('feed store', True), ('notes store', False), ('counts store', False))
    for i, (name, sick) in enumerate(stores):
        y = 48 + i * 74
        body += R(172, y, 288, 62, fill=ROSE if sick else PALE, sw=2.2, rx=8)
        body += T(182, y + 24, 'pool: ' + name, 14.5, anchor='start', weight='bold')
        body += T(182, y + 46, 'workers of its own', 12.5, anchor='start', fill='#222')
        body += R(356, y + 8, 96, 21, fill='#fff', sw=1.6, rx=5) + T(404, y + 23, '3  deadline', 12.5)
        body += R(356, y + 33, 96, 21, fill='#fff', sw=1.6, rx=5) + T(404, y + 48, '4  breaker', 12.5)
        body += _node(516, y, 138, 62, name, 'is sick: no answer' if sick else '', fill=ROSE if sick else PALE2, dash='6 4' if sick else '', tsize=14.5)
        body += A(460, y + 31, 516, y + 31, sw=2.2)
    body += _xmark(488, 79) + T(488, 66, 'call', 12.5)
    body += T(488, 140, 'call', 12.5) + T(488, 214, 'call', 12.5)
    body += T(315, 292, '2', 15, weight='bold')
    body += T(14, 312, '1  the door refuses new work at a limit, background work first', 13, anchor='start')
    body += T(14, 332, '2  a pool of workers for each store: a wall, so a sick store fills only its own pool', 13, anchor='start')
    body += T(14, 352, '3  a deadline on every call, and a careful retry: random wait, few, capped', 13, anchor='start')
    body += T(14, 372, '4  a breaker stops the calls to a sick store for a while and answers without it', 13, anchor='start')
    return svg(W, H, body, 'requests come to a door that refuses new work at a limit; the program server has a pool of workers for each of three stores, and each pool has a deadline and a breaker on its calls; the feed store is sick and does not answer, so its pool can fill, and the pools of the other two stores still find workers'), \
        'a door that refuses at a limit, a wall round each pool of workers, and a deadline and a breaker on every call'


def _arch_agree():
    """Rung 9: a shard of three copies, one in each zone; one leads with a lease and a rising number; a command is done when two copies hold it; an old leader is refused."""
    W, H = 660, 420
    body = _node(205, 2, 250, 46, 'client', "told 'done' when 2 of 3 hold it", fill='#fff', sw=2, tsize=15)
    body += A(330, 48, 330, 130, sw=2.4) + T(344, 90, 'write', 12.5, anchor='start')
    body += _node(470, 2, 170, 46, 'old leader', 'woke up: number 41', fill=ROSE, dash='6 4', tsize=14.5)
    body += A(520, 50, 410, 146, sw=2.4) + _xmark(463, 99) + T(480, 100, 'refused: 41 < 42', 12.5, anchor='start')
    copies = ((20, 'zone 1', 'copy 1', False, 5), (240, 'zone 2', 'copy 2 · leader', True, 5), (460, 'zone 3', 'copy 3', False, 4))
    for x0, zone, name, lead, held in copies:
        body += R(x0, 108, 180, 178, fill='none', sw=2.2, rx=12, extra='stroke-dasharray="6 4"')
        body += T(x0 + 10, 126, zone, 14.5, anchor='start', weight='bold')
        body += R(x0 + 10, 134, 160, 144, fill=GOLD if lead else PALE2, sw=2.6 if lead else 2.2, rx=8)
        body += T(x0 + 90, 156, name, 14.5, weight='bold')
        body += T(x0 + 90, 174, 'term 42' if lead else 'follower', 12.5, fill='#222')
        tags = ('2  won by a majority', '3  lease, number 42') if lead else ('2  votes once a term', '3  refuses old numbers')
        for k, tag in enumerate(tags):
            body += R(x0 + 20, 184 + 25 * k, 140, 21, fill='#fff', sw=1.6, rx=5) + T(x0 + 90, 199 + 25 * k, tag, 12)
        body += T(x0 + 24, 262, '4', 14, weight='bold')
        for i in range(5):
            xs = x0 + 40 + i * 24
            if i < held:
                body += R(xs, 247, 20, 20, fill=MINT, sw=1.6, rx=3)
            else:
                body += R(xs, 247, 20, 20, fill='#fff', sw=1.4, rx=3, extra='stroke-dasharray="3 3"')
            body += T(xs + 10, 262, str(i + 1), 11.5, fill=INK if i < held else SOFT)
    body += A(250, 257, 192, 257, sw=2.4) + A(410, 257, 468, 257, sw=2.4)
    body += L(20, 298, 640, 298, sw=1.8) + L(20, 292, 20, 304, sw=1.8) + L(640, 292, 640, 304, sw=1.8)
    body += T(330, 320, '1', 15, weight='bold')
    body += T(14, 342, '1  three copies, one in each zone: a majority is 2, and one copy may be lost', 13, anchor='start')
    body += T(14, 362, '2  a copy votes once in a term, so two majorities share a copy and one leader wins', 13, anchor='start')
    body += T(14, 382, '3  the leader holds a lease and a number that rises; a lower number is refused', 13, anchor='start')
    body += T(14, 402, '4  a command is done when a majority holds it; a new leader holds every done one', 13, anchor='start')
    return svg(W, H, body, 'a shard of three copies, one in each of three zones; the copy in the middle zone leads, in term 42, with a lease and the number 42; it sends its commands to the other two in order, and command 5 is held by two of the three copies, a majority, so it is done; a client is told that a write is done when two copies hold it; an old leader that woke up with the number 41 is refused'), \
        'a shard of three copies in three zones: one leads with a lease and a rising number, a command is done when two hold it, and an old leader is refused'


def _arch_cells():
    """Rung 10: ten complete cells behind a thin router; a release goes to one cell first; signals are read for each cell."""
    W, H = 660, 478

    def tag(x, y, n):                           # a digit in a small circle
        return '<circle cx="%d" cy="%d" r="9.5" fill="#fff" stroke="#111" stroke-width="1.6"/>' % (x, y) + T(x, y + 5, str(n), 13, weight='bold')

    body = _node(205, 2, 250, 42, 'users', '10,000,000 daily users', fill='#fff', sw=2, tsize=15)
    body += A(330, 44, 330, 64, sw=2.4)
    body += R(10, 66, 640, 32, fill=PALE2, sw=2.2, rx=8) + T(330, 87, 'a thin router: a map from each user to a cell', 14, weight='bold') + tag(28, 82, 2)
    cells = ((10, 'cell 1', True), (154, 'cell 2', False), (298, 'cell 3', False), (500, 'cell 10', False))
    for x0, name, bad in cells:
        cx = x0 + 65
        body += A(cx, 98, cx, 120, sw=2.2)
        body += R(x0, 122, 130, 200, fill='none', sw=3 if bad else 2.2, rx=12, extra='' if bad else 'stroke-dasharray="6 4"')
        body += T(cx, 143, name, 14.5, weight='bold')
        body += T(cx, 160, '1,000,000 users', 12)
        body += T(cx, 176, 'new release' if bad else 'old release', 12, weight='bold' if bad else 'normal', fill='#222')
        for k, label in enumerate(('15 servers', '4 shards, 3 copies', 'queues, pools')):
            body += R(x0 + 6, 186 + 31 * k, 118, 25, fill=PEACH if bad else '#fff', sw=1.6, rx=5) + T(cx, 203 + 31 * k, label, 11.5)
        body += T(cx, 287, '27 machines', 12)
        body += R(x0 + 6, 294, 118, 22, fill=ROSE if bad else MINT, sw=1.6, rx=5) + T(cx + 6, 309, 'errors 10%' if bad else 'healthy', 12, weight='bold' if bad else 'normal')
    body += tag(14, 126, 1) + tag(24, 305, 4)
    body += T(464, 228, '...', 30, weight='bold') + T(464, 250, '7 more', 12.5)
    body += _node(10, 340, 130, 40, 'release v2', 'one cell first', fill=ROSE, dash='6 4', tsize=14) + tag(14, 342, 3)
    body += A(75, 340, 75, 324, sw=2.4)
    body += T(152, 357, 'wait for healthy signals, then the next cell;', 13, anchor='start')
    body += T(152, 375, 'back out when a signal turns bad', 13, anchor='start')
    legend = ('ten complete cells, each with its own shards and queues and a tested size limit',
              'a thin router sends each user to a cell by a map, as the shard map does',
              'a release goes to one cell first, so a bad one reaches a tenth of the users',
              'each request leaves one record with an id; signals are read for each cell')
    for k, line in enumerate(legend):
        body += tag(24, 406 + 19 * k, k + 1) + T(42, 411 + 19 * k, line, 13, anchor='start')
    return svg(W, H, body, 'users go through a thin router that holds a map from each user to a cell; there are ten cells, each a complete copy of the stack with 15 program servers, 4 shards of 3 copies and queues, 27 machines and 1,000,000 users; a new release v2 goes to cell 1 first, where the signals show errors at 10 percent, while the other cells run the old release and look healthy; the release waits for healthy signals before it goes to the next cell and is backed out when a signal turns bad'), \
        'ten complete cells behind a thin router: a release goes to one cell first, so a bad one reaches a tenth of the users and is seen there'


def _arch_region():
    """Rung 11: two Regions with ten cells each; users go to the nearest one that is up; the data is copied with a lag; the second Region comes in four steps; two writers merge."""
    W, H = 660, 496

    def tag(x, y, n):                           # a digit in a small circle
        return '<circle cx="%d" cy="%d" r="9.5" fill="#fff" stroke="#111" stroke-width="1.6"/>' % (x, y) + T(x, y + 5, str(n), 13, weight='bold')

    body = _node(10, 2, 230, 40, 'users near Region 1', '5,000,000 users', fill='#fff', sw=2, tsize=14.5)
    body += _node(420, 2, 230, 40, 'users near Region 2', '5,000,000 users', fill='#fff', sw=2, tsize=14.5)
    body += A(125, 42, 125, 56, sw=2.2) + A(535, 42, 535, 56, sw=2.2)
    body += R(10, 56, 640, 42, fill=PALE2, sw=2.2, rx=8)
    body += T(330, 74, 'route each user to the nearest Region that is up', 14, weight='bold')
    body += T(330, 90, 'health checks drop a Region that fails: its users move in at most 90 s', 12.5)
    body += tag(26, 77, 1)
    for x0 in (10, 420):
        cx = x0 + 115
        body += A(cx, 98, cx, 122, sw=2.4) + T(cx + 12, 114, '1,000 km: 10 ms', 12, anchor='start')
        body += R(x0, 122, 230, 100, fill='#f1f1f1', sw=3, rx=12)
        body += T(cx, 142, 'Region 1' if x0 == 10 else 'Region 2', 15, weight='bold')
        body += T(cx, 158, '10 cells · 270 machines', 12.5)
        for r in range(2):
            for c in range(5):
                xs = x0 + 16 + c * 41
                body += R(xs, 168 + r * 24, 34, 18, fill=MINT, sw=1.4, rx=3) + T(xs + 17, 181 + r * 24, '27', 11)
    body += tag(254, 138, 2)
    body += T(338, 142, 'copy of the data', 12.5, weight='bold') + T(330, 156, 'seconds behind', 12)
    body += A(246, 168, 414, 168, sw=2.4) + A(414, 186, 246, 186, sw=2.4)
    body += T(330, 205, '8,000 km apart', 12.5) + T(330, 220, '80 ms there and back', 12.5)
    body += tag(24, 246, 3) + T(42, 251, 'the second Region, in four steps from the cheapest to the quickest', 13.5, anchor='start', weight='bold')
    steps = (('backup and restore', '284 machines', 'back in 23,725 s', '#fff'),
             ('pilot light', '324 machines', 'back in 1,800 s', PALE2),
             ('warm standby', '405 machines', 'back in 360 s', MINT),
             ('both live', '540 machines', 'back in 90 s', GOLD))
    for k, (name, cost, back, fill) in enumerate(steps):
        x0 = 10 + 163 * k
        body += R(x0, 260, 151, 60, fill=fill, sw=2.2, rx=8)
        body += T(x0 + 75.5, 279, name, 13, weight='bold') + T(x0 + 75.5, 296, cost, 12) + T(x0 + 75.5, 312, back, 12)
    body += tag(24, 342, 4) + T(42, 347, 'two writers: each Region keeps its own count; a merge takes the larger', 13.5, anchor='start', weight='bold')
    body += _node(10, 356, 190, 46, 'Region 1 holds 7 | 4', 'its own count grew', fill='#fff', tsize=14)
    body += _node(235, 356, 190, 46, 'merged: 7 | 5 = 12', 'the larger of each count', fill=MINT, tsize=14)
    body += _node(460, 356, 190, 46, 'Region 2 holds 6 | 5', 'its own count grew', fill='#fff', tsize=14)
    body += A(200, 379, 235, 379, sw=2.4) + A(460, 379, 425, 379, sw=2.4)
    legend = ('each user goes to the nearest Region that is up; a failed Region is dropped by health checks',
              'the data is copied to the other Region and arrives seconds late; writes in the gap can be lost',
              'a standby survives the loss of a Region but leaves far users far away; both live fixes both',
              'with two writers, one count for each Region and a merge by the larger keeps every add')
    for k, line in enumerate(legend):
        body += tag(24, 426 + 19 * k, k + 1) + T(42, 431 + 19 * k, line, 13, anchor='start')
    return svg(W, H, body, 'half of the ten million users are near Region 1 and half near Region 2, each 1,000 km away, a round trip of 10 ms; a routing bar sends each user to the nearest Region that is up, and health checks drop a Region that fails so that its users move within 90 seconds; each Region has ten cells of 27 machines, 270 machines; the data is copied each way between the Regions, 8,000 km apart with 80 ms there and back, and arrives seconds late; the second Region comes in four steps, backup and restore with 284 machines and 23,725 seconds to be back, a pilot light with 324 machines and 1,800 seconds, a warm standby with 405 machines and 360 seconds, and both live with 540 machines and 90 seconds; with two writers each Region keeps its own count, Region 1 holds 7 and 4, Region 2 holds 6 and 5, and the merge takes the larger of each to give 7 and 5, which is 12'), \
        'two Regions: users go to the nearest one that is up, the data is copied with a lag, the second Region comes in four steps, and two writers merge by the larger count'


def _arch_run():
    """Rung 12: the bill and its five levers; a limit as a date; a game day that measures the recovery."""
    W, H = 660, 526

    def tag(x, y, n):                           # a digit in a small circle
        return '<circle cx="%d" cy="%d" r="9.5" fill="#fff" stroke="#111" stroke-width="1.6"/>' % (x, y) + T(x, y + 5, str(n), 13, weight='bold')

    body = tag(24, 14, 1) + T(42, 19, 'the bill: a price times a quantity, summed over everything that is metered', 13.5, anchor='start', weight='bold')
    meters = (('machines', '540 × 730 = 394,200', MINT), ('stored data', 'bytes kept for a month', PALE2),
              ('data sent out', 'bytes that leave', ROSE), ('metered calls', 'calls to a service', PALE))
    for k, (name, sub, fill) in enumerate(meters):
        body += _node(10 + 163 * k, 30, 151, 54, name, sub, fill=fill, sw=2, tsize=14.5)
    levers = (('match the fleet', 'to the peak'), ('commit the', 'steady part'), ('cold data to', 'cold storage'),
              ('send less', 'data out'), ('delete what', 'nobody uses'))
    for k, (one, two) in enumerate(levers):
        x0 = 10 + 129 * k
        body += R(x0, 96, 120, 38, fill='#fff', sw=1.8, rx=6) + T(x0 + 60, 112, one, 12.5) + T(x0 + 60, 127, two, 12.5)
    body += T(330, 152, 'five levers; each cut saves its share of the line it is cut from, and each costs flexibility', 12.5)

    body += tag(24, 176, 2) + T(42, 181, 'a limit is a date: room = limit ÷ load now', 13.5, anchor='start', weight='bold')
    scale = 612 / 330.0                          # pixels for one machine
    body += R(24, 196, 612, 24, fill='#fff', sw=1.8, rx=4) + R(24, 196, 270 * scale, 24, fill=MINT, sw=1.8, rx=4)
    body += L(24 + 300 * scale, 188, 24 + 300 * scale, 228, sw=3.2) + T(24 + 300 * scale + 6, 186, 'limit 300 per Region', 12.5, anchor='end', weight='bold')
    body += T(24 + 270 * scale - 6, 212, 'today 270', 12.5, anchor='end', weight='bold')
    months = (('month 0', '270.0', '#fff'), ('month 1', '283.5', '#fff'), ('month 2', '297.7', PALE), ('month 3', '312.6', ROSE))
    for k, (name, load, fill) in enumerate(months):
        x0 = 10 + 163 * k
        body += R(x0, 238, 151, 30, fill=fill, sw=1.8, rx=6) + T(x0 + 75.5, 257, name + ' · ' + load + (' · over' if k == 3 else ''), 12.5)
    body += T(330, 286, 'growth 5% a month: the limit comes in 2.16 months; ask a month before, if a change takes a month', 12.5)
    chain = (('machines', '1.11 times'), ('calls to stores', '1.20 times'), ('disk volumes', '2.50 times'))
    for k, (name, room) in enumerate(chain):
        x0 = 10 + 226 * k
        body += R(x0, 298, 192, 40, fill=PALE2 if k == 0 else '#fff', sw=2, rx=8) + T(x0 + 96, 315, name, 13, weight='bold') + T(x0 + 96, 331, 'room ' + room, 12.5)
        if k < 2:
            body += A(x0 + 194, 318, x0 + 224, 318, sw=2.4)
    body += T(330, 356, 'plan at ten times today: list every limit it meets, in the order they come', 12.5)

    body += tag(24, 380, 3) + T(42, 385, 'a recovery plan is a guess until it is run', 13.5, anchor='start', weight='bold')
    px = 612 / 47.0                              # pixels for one minute
    x = 24.0
    for name, minutes, fill in (('detect', 5, PALE), ('decide', 10, PALE2), ('restore', 25, ROSE), ('verify', 7, MINT)):
        body += R(x, 400, minutes * px, 32, fill=fill, sw=1.8, rx=3)
        if name == 'restore':                    # the mark of the plan crosses this box, so the word stays to its left
            body += T(x + 10, 421, '%s %d' % (name, minutes), 12.5, anchor='start', weight='bold')
        else:
            body += T(x + minutes * px / 2, 421, '%s %d' % (name, minutes), 12.5, weight='bold')
        x += minutes * px
    body += L(24 + 30 * px, 394, 24 + 30 * px, 440, sw=3.2) + T(24 + 30 * px - 8, 463, 'the plan: 30 min', 12.5, anchor='end', weight='bold')
    body += L(24 + 30 * px, 446, 636, 446, sw=2) + L(24 + 30 * px, 441, 24 + 30 * px, 451, sw=2) + L(636, 441, 636, 451, sw=2)
    body += T((24 + 30 * px + 636) / 2, 463, 'gap 17 min', 12.5, weight='bold') + T(24, 463, 'measured 47 min', 12.5, anchor='start', weight='bold')
    plan = (('hypothesis', 'what should hold'), ('blast radius', 'what may break'), ('abort condition', 'when to stop'), ('who watches', 'which signal'))
    for k, (one, two) in enumerate(plan):
        x0 = 10 + 163 * k
        body += R(x0, 474, 151, 38, fill='#fff', sw=1.8, rx=6) + T(x0 + 75.5, 490, one, 12.5, weight='bold') + T(x0 + 75.5, 505, two, 12)
    return svg(W, H, body, 'three bands. First, the bill is a price times a quantity over everything that is metered: 540 machines for 730 hours, which is 394,200 machine-hours a month, stored data, data sent out and metered calls, with five levers that cut it: match the fleet to the peak, commit the steady part, move cold data to cold storage, send less data out, and delete what nobody uses. Second, a limit is a date: a bar shows 270 machines today against a limit of 300 per Region, room 1.11 times, and at 5 percent growth a month the load is 270.0, 283.5, 297.7 and 312.6 machines in months 0 to 3, so the limit comes in 2.16 months; the limits come in the order machines 1.11, calls to the stores 1.20 and disk volumes 2.50 times. Third, a game day measures the recovery: detect 5, decide 10, restore 25 and verify 7 minutes make 47 minutes against a plan of 30, a gap of 17, and a plan names a hypothesis, a blast radius, an abort condition and who watches which signal'), \
        'running it: the bill is a price times a quantity and five levers cut it, a limit is a date that growth reaches, and a game day measures the recovery that the plan only promised'


ARCH = {'box': _arch_box, 'tiers': _arch_tiers, 'pair': _arch_pair, 'copies': _arch_copies, 'zones': _arch_zones, 'shards': _arch_shards, 'feeds': _arch_feeds, 'guards': _arch_guards, 'agree': _arch_agree, 'cells': _arch_cells, 'region': _arch_region, 'run': _arch_run}


def arch(kind='box'):
    """A design picture. @@fig arch box | caption. One layout for each rung of the ladder."""
    if kind not in ARCH:
        raise KeyError(f'no design picture named {kind}')
    return ARCH[kind]()


def limits(*pairs):
    """Bars for the limits of a design, each in daily users. The smallest one ends the design. @@fig limits processor=50232 disk=3645"""
    items = []
    legend = same = 'the smallest limit ends the design'
    axis = 'daily users that the design can carry'
    for p in pairs:
        label, _, v = p.rpartition('=')
        if label == 'legend':                   # a different last line: legend=some_words
            legend = v.replace('_', ' ')
            continue
        if label == 'axis':                     # a different axis line: axis=some_words
            axis = v.replace('_', ' ')
            continue
        items.append((label.replace('_', ' '), int(v)))
    top, low = max(v for _, v in items), min(v for _, v in items)
    rowh = 48
    W, H = 660, 22 + rowh * len(items) + 54
    x0, bw = 214, 330
    body = ''
    for i, (label, v) in enumerate(items):
        y = 16 + i * rowh
        w = max(5, bw * v / top)
        hit = v == low
        body += T(x0 - 12, y + 27, label, 15, anchor='end', weight='bold' if hit else 'normal')
        body += R(x0, y + 6, w, 32, fill=ROSE if hit else PALE2, sw=2.6 if hit else 1.6, rx=4)
        body += T(x0 + w + 8, y + 28, f'{v:,}', 15, anchor='start', weight='bold' if hit else 'normal')
    yb = 16 + rowh * len(items) + 10
    body += L(x0, 10, x0, yb - 4, sw=1.6)
    body += T(x0 + bw / 2, yb + 18, axis, 13.5, fill='#222')
    body += R(x0 - 6, yb + 26, 13, 13, fill=ROSE, rx=2) + T(x0 + 14, yb + 37, legend, 13, anchor='start')
    end = f'; the smallest, {low:,}, ends the design' if legend == same else f'; the smallest, {low:,}: {legend}'
    return svg(W, H, body, 'bars of the limits of one design, in daily users: ' + '; '.join(f'{l} {v:,}' for l, v in items) + end), legend


def breaker():
    """The three states of a circuit breaker: closed, open, half open."""
    W, H = 660, 262
    body = _node(250, 14, 160, 66, 'open', 'calls are refused at once', fill=ROSE, tsize=16)
    body += _node(20, 150, 190, 66, 'closed', 'calls go through', fill=MINT, tsize=16)
    body += _node(450, 150, 190, 66, 'half open', 'one call goes through', fill=PALE, tsize=16)
    body += A(122, 150, 262, 82, sw=2.2) + T(70, 112, '5 failures', 13, anchor='middle') + T(70, 129, 'in a row', 13)
    body += A(398, 82, 520, 150, sw=2.2) + T(532, 112, 'cooldown', 13, anchor='start') + T(532, 129, 'is over', 13, anchor='start')
    body += A(450, 150, 388, 84, sw=2.2) + T(352, 128, 'the test', 13, anchor='end') + T(352, 145, 'fails', 13, anchor='end')
    body += A(450, 190, 212, 190, sw=2.2) + T(331, 182, 'the test works', 13)
    body += T(330, 244, 'while it is open the answer comes from a copy, or leaves the part out', 13, fill=SOFT)
    return svg(W, H, body, 'a circuit breaker has three states: closed, where calls go through; open, where calls are refused at once; and half open, where one call goes through as a test; five failures in a row open it, the end of the cooldown makes it half open, and the test either closes it again if it works or opens it again if it fails'), \
        'the three states of a circuit breaker'


REG = {'groups': groups, 'bits': bits, 'numberline': numberline, 'boxrow': boxrow, 'area': area, 'divide': divide, 'places': places, 'pow2': pow2, 'wheel': wheel, 'squares': squares, 'sticks': sticks, 'cycle3': cycle3, 'branch': branch, 'boundary': boundary, 'relu3': relu3,
       'circuits': circuits, 'gates': gates, 'halfadder': halfadder, 'bitop': bitop, 'shift': shift,
       'growth': growth, 'venn': venn, 'vec': vec, 'rotate': rotate, 'graph': graph, 'fitline': fitline,
       'varbox': varbox, 'loopflow': loopflow, 'scan': scan, 'callstack': callstack, 'alias': alias, 'chain': chain, 'room': room, 'qs': qs, 'hashrow': hashrow,
       'pigeons': pigeons, 'fenceposts': fenceposts, 'dominoes': dominoes, 'lsquare': lsquare, 'euclid': euclid,
       'funcbox': funcbox, 'rulers': rulers, 'meet': meet, 'hours': hours, 'venn2': venn2, 'slots': slots, 'nearest10': nearest10, 'fives': fives, 'lettercols': lettercols, 'carry': carry, 'journey': journey, 'narrow': narrow, 'ring': ring, 'bell': bell, 'gapbar': gapbar, 'betacurves': betacurves}

REG.update({'triangle': triangle, 'ruler': ruler, 'inbox': inbox, 'qcurve': qcurve,
            'series': series, 'parallel': parallel, 'fanout': fanout, 'amdahl': amdahl,
            'skew': skew, 'silence': silence, 'replicas': replicas, 'quorum': quorum, 'partition': partition, 'retry': retry, 'hot': hot,
            'arch': arch, 'limits': limits, 'breaker': breaker})


def make(name, args):
    if name not in REG:
        raise KeyError(f'no figure named {name}')
    return REG[name](*args)
