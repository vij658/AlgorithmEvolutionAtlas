# V1 · 2026-12-22 13:15 CST
"""ch2-figures.py: look up every figure on a chapter 2 rung page in the model, so that the lead reads only what is left.

    python3 -I duet/lead-tools/ch2-figures.py text/rung-AR-02.md [text/rung-AR-03.md ...]
    python3 -I duet/lead-tools/ch2-figures.py --all

Run it from inside aws-atlas-2.0. It finds the numbers on the page (names such as AR-02, F002 or DR-304 are not numbers) and looks each one up in
the model: the header and code of referee/ArLadder.java, DESIGN-CH2.md, data/rungs.csv, the chapter 2 drills (DR-3xx) and the other rung pages.
A figure found there is fine. The model's figure written as a percent or as a fraction (99.9 and 0.999) is counted as scaled; one that is the model's
figure times or divided by 1,000 (1.376 and 1,376: a change of unit) is counted as unit-scaled and listed, because a slip of unit hides there. A number in the facts
the page cites (F ids) is counted as from a fact. A year is counted as a year. Every other figure is listed with its line and sentence: either the page
derives it from the model (the lead checks the derivation by hand: it must follow from the model's figures and the page must say how) or the page
invented it (cut it). The tool also lists the figures of the rung's own row (breaks_at and the numbers in limit) that the page never mentions, and the
facts the page cites that are missing or not ok. It reads files and prints; it changes nothing and always exits 0.
"""
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'tools'))
import awsdata as d  # noqa: E402

# A number: digits with optional thousands commas, optional decimals, optional exponent; not part of a name such as AR-02, F002 or DR-304.
NUM = re.compile(r'(?<![A-Za-z0-9_\-.,/^])((?:\d{1,3}(?:,\d{3})+|\d+)(?:\.\d+)?(?:[eE][-+]?\d+)?)')


def read(path):
    try:
        return pathlib.Path(path).read_text(encoding='utf-8')
    except OSError:
        return ''


def numbers(text):
    """[(value, written form, offset)] of every number in the text."""
    out = []
    for m in NUM.finditer(text):
        raw = m.group(1)
        try:
            out.append((float(raw.replace(',', '')), raw, m.start()))
        except ValueError:
            pass
    return out


def key(v):
    return round(v, 9)


def keys(text):
    return {key(v) for v, _, _ in numbers(text)}


def model_text(rows_rungs, rows_drills):
    parts = [read(ROOT / 'referee' / 'ArLadder.java'), read(ROOT / 'DESIGN-CH2.md')]
    parts += [' '.join(str(v) for v in r.values()) for r in rows_rungs]
    parts += [' '.join(str(v) for v in r.values()) for r in rows_drills if r['drill_id'].startswith('DR-3')]
    return '\n'.join(parts)


def sentence_at(line, off):
    start = 0
    for m in re.finditer(r'(?<=[.!?])\s+', line):
        if m.end() <= off:
            start = m.end()
        else:
            break
    end = len(line)
    m = re.compile(r'(?<=[.!?])\s+').search(line, off)
    if m:
        end = m.start()
    s = line[start:end].strip()
    return s if len(s) <= 150 else s[:147] + '...'


def check(path, model, rungs_by_id, facts_by_id, other_pages):
    text = read(path)
    if not text:
        print('%s: cannot read the file' % path)
        return
    name = pathlib.Path(path).name
    m = re.search(r'AR-\d\d', name)
    rid = m.group(0) if m else None
    lines = text.split('\n')
    starts, pos = [], 0
    for ln in lines:
        starts.append(pos)
        pos += len(ln) + 1
    earlier = set()
    for other, t in other_pages.items():
        if other != name:
            earlier |= keys(t.split('\n', 1)[1] if '\n' in t else t)
    cited = sorted(set(re.findall(r'\bF\d{3,4}\b', text)))
    fact_keys = set()
    fact_notes = []
    for f in cited:
        row = facts_by_id.get(f)
        if row is None:
            fact_notes.append('%s is not in facts.csv' % f)
        else:
            fact_keys |= keys(row.get('claim', ''))
            if row.get('status') != 'ok':
                fact_notes.append('%s has status %s' % (f, row.get('status')))
    counts = {'model': 0, 'earlier page': 0, 'fact': 0, 'scaled': 0, 'unit-scaled': 0, 'year': 0}
    unknown, unit = [], []
    page_keys = set()
    for v, raw, off in numbers(text):
        line_no = max(i for i, s in enumerate(starts) if s <= off)
        if line_no == 0:
            continue          # the version stamp
        k = key(v)
        page_keys.add(k)
        if k in model:
            counts['model'] += 1
        elif k in earlier:
            counts['earlier page'] += 1
        elif k in fact_keys:
            counts['fact'] += 1
        elif key(v * 100) in model or key(v / 100) in model:
            counts['scaled'] += 1
        elif key(v * 1000) in model or key(v / 1000) in model:
            counts['unit-scaled'] += 1
            unit.append((line_no + 1, raw, sentence_at(lines[line_no], off - starts[line_no])))
        elif float(v).is_integer() and ',' not in raw and 1900 <= v <= 2100:
            counts['year'] += 1
        else:
            unknown.append((line_no + 1, raw, sentence_at(lines[line_no], off - starts[line_no])))
    total = sum(counts.values()) + len(unknown)
    print('%s: %d figures; %s; %d not found' % (name, total, ', '.join('%d %s' % (counts[c], c) for c in counts if counts[c]), len(unknown)))
    for ln, raw, sent in unknown:
        print('  line %d  %s  | %s' % (ln, raw, sent))
    for ln, raw, sent in unit:
        print('  unit change (x1000), check the unit  line %d  %s  | %s' % (ln, raw, sent))
    row = rungs_by_id.get(rid)
    if row:
        want = []
        page_raws = [raw for _, raw, _ in numbers(text)]
        for v, raw, _ in numbers(str(row.get('breaks_at', '')) + ' ' + str(row.get('limit', ''))):
            if (v >= 100 or '.' in raw) and key(v) not in page_keys and key(v * 100) not in page_keys and key(v / 100) not in page_keys \
                    and not ('.' in raw and any(p.startswith(raw) for p in page_raws)):
                want.append(raw)
        want = list(dict.fromkeys(want))
        if want:
            print('  the row of %s in rungs.csv has figures that the page never mentions: %s' % (rid, ', '.join(want)))
    for n in fact_notes:
        print('  fact: ' + n)
    if cited:
        print('  facts cited: %s' % ' '.join(cited))


def main(args):
    if not args:
        print(__doc__)
        return 0
    rungs = d.load('rungs.csv')
    drills = d.load('drills.csv')
    facts = {r['fact_id']: r for r in d.load('facts.csv')}
    rungs_by_id = {r['rung_id']: r for r in rungs}
    model = keys(model_text(rungs, drills))
    other_pages = {p.name: read(p) for p in sorted((ROOT / 'text').glob('rung-AR-*.md'))}
    paths = [str(p) for p in sorted((ROOT / 'text').glob('rung-AR-*.md'))] if args == ['--all'] else args
    for p in paths:
        check(p, model, rungs_by_id, facts, other_pages)
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
