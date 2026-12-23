# V1 · 2026-12-23 10:52 CST
# Compares every Fact line of a block page (the text after "F123:" on a line that holds the word Fact in bold) with the claim of that Fact in data/facts.csv.
# It reports only what a person must read: a number (digits or number word) that stands on the page but not in the claim, and a hedge word of the claim
# (about, up to, at least, designed, by default and so on) that the page line drops or adds. Cases already read and found fine are listed in KNOWN below.
# Run it after every change of a Fact claim and after every edit of a Fact line. A claim that is narrowed must be narrowed in every copy: this finds a copy that was missed.
# Usage (from aws-atlas-2.0): python3 -I duet/lead-tools/fact-copy_2026-12-23_V1.py
import csv
import glob
import os
import re
import sys

WORDS = {'one': 1, 'two': 2, 'three': 3, 'four': 4, 'five': 5, 'six': 6, 'seven': 7, 'eight': 8, 'nine': 9, 'ten': 10,
         'eleven': 11, 'twelve': 12, 'twenty': 20, 'thirty': 30, 'forty': 40, 'fifty': 50, 'hundred': 100, 'thousand': 1000,
         'twice': 2, 'double': 2, 'doubles': 2, 'doubled': 2, 'triple': 3, 'half': 0.5, 'single': 1, 'once': 1}
HEDGES = ['about', 'approximately', 'up to', 'at least', 'at most', 'generally', 'usually', 'typically', 'often', 'by default', 'roughly',
          'around', 'nearly', 'almost', 'designed', 'no more than', 'no less than', 'unless', 'except', 'maximum', 'minimum', 'only']

# Read on 2026-12-23: (page file, fact id, kind, what differs). All fine: a number written as a word pair (eleven nines, four nines),
# a page-added sentence, a word used in another sense, or a clause left out whole rather than weakened.
KNOWN = {
    ('1-B-object-storage.md', 'F002', 'numbers', '4,11'),
    ('2-B-quota-throttle.md', 'F406', 'numbers', '1'),
    ('8-B-encryption-keys.md', 'F003', 'numbers', '1'),
    ('2-B-quota-throttle.md', 'F015', 'hedge-dropped', 'maximum'),
    ('2-B-zone-spread.md', 'F001', 'hedge-dropped', 'designed'),
    ('4-B-secondary-index.md', 'F008', 'hedge-dropped', 'by default'),
    ('6-B-multi-az-service.md', 'F001', 'hedge-dropped', 'designed'),
    ('6-B-backup-restore.md', 'F002', 'hedge-added', 'about'),
    ('6-B-load-shedding.md', 'F111', 'hedge-added', 'around'),
}


def nums(t):
    t = t.lower().replace(',', '')
    out = []
    for m in re.finditer(r'\d+(?:\.\d+)?|[a-z]+', t):
        w = m.group(0)
        if w[0].isdigit():
            v = float(w)
            out.append(int(v) if v == int(v) else v)
        elif w in WORDS:
            out.append(WORDS[w])
    return out


def norm(t):
    return re.sub(r'\s+', ' ', re.sub(r'[*`_]', '', t)).strip().lower()


def has(word, text):
    return re.search(r'\b' + re.escape(word) + r'\b', text) is not None


def main():
    rows = open('data/facts.csv', encoding='utf-8').read().split('\n')
    if not rows[0].startswith('# V'):
        print('facts.csv does not start with a version line')
        return 1
    facts = {r['fact_id']: r for r in csv.DictReader(rows[1:]) if r.get('fact_id')}
    seen = 0
    equal = 0
    todo = []
    for path in sorted(glob.glob('text/*.md')):
        base = os.path.basename(path)
        for ln, line in enumerate(open(path, encoding='utf-8').read().split('\n'), 1):
            if '**Fact**' not in line:
                continue
            parts = re.split(r'\b(F\d{3}):\s*', line)
            for i in range(1, len(parts) - 1, 2):
                fid, raw = parts[i], parts[i + 1]
                seen += 1
                if fid not in facts:
                    todo.append((base, ln, fid, 'unknown-id', ''))
                    continue
                txt, claim = norm(raw), norm(facts[fid]['claim'])
                if txt == claim:
                    equal += 1
                    continue
                cn = nums(claim)
                miss = sorted(set(x for x in nums(raw) if x not in cn))
                if miss:
                    todo.append((base, ln, fid, 'numbers', ','.join(str(x) for x in miss)))
                for h in HEDGES:
                    if has(h, claim) and not has(h, txt):
                        todo.append((base, ln, fid, 'hedge-dropped', h))
                    if has(h, txt) and not has(h, claim):
                        todo.append((base, ln, fid, 'hedge-added', h))
    new = [t for t in todo if (t[0], t[2], t[3], t[4]) not in KNOWN]
    print('page Fact lines: %d, equal to the claim: %d, other lines condensed from the claim: %d' % (seen, equal, seen - equal))
    print('flagged: %d, of which already read and fine: %d, to read now: %d' % (len(todo), len(todo) - len(new), len(new)))
    for base, ln, fid, kind, what in new:
        print('  READ  %s line %d %s %s %s' % (base, ln, fid, kind, what))
    gone = KNOWN - set((t[0], t[2], t[3], t[4]) for t in todo)
    for g in sorted(gone):
        print('  (an entry of KNOWN no longer occurs: %s %s %s %s)' % g)
    print('FACT COPY OK' if not new else 'FACT COPY: %d line(s) to read' % len(new))
    return 0 if not new else 1


if __name__ == '__main__':
    sys.exit(main())
