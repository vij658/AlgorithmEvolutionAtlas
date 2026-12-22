# V1 · 2026-12-22 15:11 CST
"""overlap.py : own-words check (rule 2 of CLAUDE.md) against the owner's course material.

Prints every run of N or more words (default 8) that one of our files shares with a text file under aws/keep-local/.
Our files: aws-atlas-2.0/text/*.md, aws-atlas-2.0/DESIGN*.md and aws-atlas-2.0/data/*.csv.
Run it after every fold of a Duet branch, from anywhere:
    python3 -I aws-atlas-2.0/duet/lead-tools/overlap.py [N]
It ends with "OVERLAP PASSED" (exit 0) or "OVERLAP: n runs to read" (exit 1).
Runs listed in OK_RUNS are one fixed wording (a law, the six pillar names) or a paper title, and are not counted.
The course pages keep much of their content as pictures; only their text is read, so a copied picture is not seen.
A run that is listed is a place to read, not proof of copying: short common phrases of the field will match at 6 words.
"""
import collections
import glob
import html
import os
import re
import sys

N = int(sys.argv[1]) if len(sys.argv) > 1 else 8
ATLAS = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
ROOT = os.path.dirname(ATLAS)
OK_RUNS = (
    'on the data plane not the control plane',
    'equals the average arrival rate times the average time each',
    'six pillars operational excellence security reliability performance efficiency cost optimization and sustainability',
)
HIDDEN = re.compile(r'<(script|style)\b.*?</\1>', re.S | re.I)


def words(s):
    return re.findall(r"[a-z0-9][a-z0-9'\-\.]*[a-z0-9]|[a-z0-9]", html.unescape(s).lower())


def text_of(path):
    raw = open(path, encoding='utf-8', errors='replace').read()
    if path.endswith(('.html', '.htm')):
        raw = re.sub(r'<[^>]+>', ' ', HIDDEN.sub(' ', raw))
    return raw


def main():
    keep = os.path.join(ROOT, 'aws', 'keep-local')
    src = {}
    for f in glob.glob(keep + '/**/*', recursive=True):
        if os.path.isfile(f) and f.endswith(('.html', '.htm', '.md', '.txt', '.csv')):
            src[f] = words(text_of(f))
    if not src:
        print('no text files under aws/keep-local: nothing to compare with')
        return 0
    index = collections.defaultdict(set)
    for f, w in src.items():
        for i in range(len(w) - N + 1):
            index[' '.join(w[i:i + N])].add(f)
    ours = (sorted(glob.glob(ATLAS + '/text/*.md')) + sorted(glob.glob(ATLAS + '/DESIGN*.md'))
            + sorted(glob.glob(ATLAS + '/data/*.csv')))
    runs = 0
    for f in ours:
        w = words(open(f, encoding='utf-8', errors='replace').read())
        found, i = [], 0
        while i <= len(w) - N:
            if ' '.join(w[i:i + N]) in index:
                j = i
                while j + N <= len(w) and ' '.join(w[j:j + N]) in index:
                    j += 1
                run = ' '.join(w[i:j + N - 1])
                if not run.startswith('paper ') and not any(ok in run for ok in OK_RUNS):
                    found.append(run)
                i = j + N - 1
            else:
                i += 1
        if found:
            runs += len(found)
            print(os.path.relpath(f, ROOT))
            for run in found[:5]:
                print('    [%d words] %s' % (len(run.split()), run[:170]))
    print('%d keep-local text files, %d of our files compared, N = %d' % (len(src), len(ours), N))
    print('OVERLAP PASSED' if runs == 0 else 'OVERLAP: %d runs to read' % runs)
    return 0 if runs == 0 else 1


if __name__ == '__main__':
    sys.exit(main())
