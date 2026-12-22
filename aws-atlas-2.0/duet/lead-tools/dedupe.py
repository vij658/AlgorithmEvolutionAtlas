# V1 · 2026-12-22 09:12 CST
"""dedupe.py : drop the duplicate rows that a union merge can leave in the data files.

Run from anywhere:  python3 -I aws-atlas-2.0/duet/lead-tools/dedupe.py
It looks at placements.csv (problem_id + block_id), facts.csv (fact_id) and drills.csv (drill_id).
A file is rewritten, with the next version stamp, only if it holds duplicates. It prints what it dropped.
Run `python3 -I tools/awsatlas.py check` afterwards.
"""
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[2] / 'tools'))
import awsdata as d  # noqa: E402

KEYS = (('placements.csv', ('problem_id', 'block_id')),
        ('facts.csv', ('fact_id',)),
        ('drills.csv', ('drill_id',)))

changed = []
for name, key in KEYS:
    rows = d.load(name)
    header = list(rows[0].keys())
    seen = set()
    out = []
    dropped = []
    for r in rows:
        k = tuple(r[c] for c in key)
        if k in seen:
            dropped.append(k)
            continue
        seen.add(k)
        out.append(r)
    if dropped:
        d.save(name, header, out)
        changed.append((name, dropped))
for name, dropped in changed:
    print('deduped', name, len(dropped), dropped[:12])
if not changed:
    print('no duplicates')
