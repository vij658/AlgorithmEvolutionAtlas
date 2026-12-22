# V1 · 2026-12-22 09:12 CST
"""arith.py : re-do the sums that a page prints, so a wrong figure shows up.

Usage:  python3 -I aws-atlas-2.0/duet/lead-tools/arith.py 'aws-atlas-2.0/text/design-DS-0*.md'
It finds chains such as "100,000,000 / (30 × 86,400) = 38.6" in the files that the glob matches, recomputes
each one and prints the lines whose printed result differs from the recomputed one by more than half of the
last printed digit. Two kinds of chain are read: plain ones (a number, an operator, a number, ...) and ones
with brackets. The symbols × ÷ − are understood. A result followed by a unit word (percent, million, GB ...)
is skipped on purpose, because the printed figure may be a rounded unit.
A line printed here is a lead to read, not a verdict: the page may round on purpose or the sum may be a
different one on the same line. Read the line, then decide.
"""
import glob
import re
import sys

OPS = {'×': '*', '÷': '/', '−': '-'}
NUM = r'\d[\d,]*(?:\.\d+)?'
PART = r'(?:\(\s*)*' + NUM + r'(?:\s*\))*'
SKIP = r'(?!\s*(?:%|percent|thousand|million|billion|trillion|[KMGTP]i?B|k\b|M\b))(?![\d,]*\.?\d)'
CHAIN = re.compile(r'(?<![\w.])(' + PART + r'(?:\s*[×÷+−*/-]\s*' + PART + r')+)\s*=\s*(' + NUM + r')' + SKIP)


def val(s):
    return float(s.replace(',', ''))


def main(pattern):
    flagged = total = 0
    for f in sorted(glob.glob(pattern)):
        for n, line in enumerate(open(f, encoding='utf-8'), 1):
            for m in CHAIN.finditer(line):
                expr, res = m.group(1), m.group(2)
                if expr.count('(') != expr.count(')'):
                    continue
                e = expr
                for k, v in OPS.items():
                    e = e.replace(k, v)
                for _ in range(3):
                    e = re.sub(r'(\d),(\d{3})', r'\1\2', e)
                try:
                    got = eval(e, {'__builtins__': {}})
                except Exception:
                    continue
                want = val(res)
                total += 1
                dec = len(res.split('.')[1]) if '.' in res else 0
                half = 0.5 * 10 ** (-dec)
                if abs(got - want) <= half + 1e-9:
                    continue
                gap = abs(got - want) / abs(want) if want else 9
                print('%s:%d  %s = %s   (recomputed %.6g, off by %.4g = %.2f%%)'
                      % (f.split('/')[-1], n, expr.strip(), res, got, got - want, gap * 100))
                flagged += 1
    print('chains %d, flagged %d' % (total, flagged))


if __name__ == '__main__':
    if len(sys.argv) != 2:
        print(__doc__)
        sys.exit(1)
    main(sys.argv[1])
