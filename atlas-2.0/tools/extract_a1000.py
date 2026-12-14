#!/usr/bin/env python3
"""Turn the Algorithms 1000 data file into plain rows and draft its exact-title crosswalk to the LeetCode table.

  python3 -I tools/extract_a1000.py PATH/TO/algorithms-1000/tools/data.py

The data file is read with ast and never run. Writes, into this repository's data/ folder:
  data/a1000-items.csv          item_id, category_no, category, subcategory, name
  data/crosswalk-a1000-lc.csv   from_dim, from_id, to_dim, to_id, match, confidence

The crosswalk holds exact title matches only (letters and digits, case ignored), and only when the
title is unique in the LeetCode table. The same idea under another name (WQS binary search and the
Aliens trick, Z-Function and the Z algorithm) is not found this way; that needs a reviewed alias.
"""
import ast
import csv
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent


def norm(s):
    return re.sub(r'[^a-z0-9]+', ' ', s.lower()).strip()


def load_items(path):
    tree = ast.parse(pathlib.Path(path).read_text(encoding='utf8'))
    cats = next(ast.literal_eval(n.value) for n in tree.body
                if isinstance(n, ast.Assign) and getattr(n.targets[0], 'id', '') == 'CATS')
    items = []
    for ci, (cat, subs) in enumerate(cats, 1):
        for sub, names in subs:
            for name in (x.strip() for x in names.split(';')):
                items.append((f'A1000-{len(items) + 1:04d}', ci, cat, sub, name))
    return items


def main():
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    items = load_items(sys.argv[1])
    out = ROOT / 'data'
    with open(out / 'a1000-items.csv', 'w', newline='', encoding='utf8') as f:
        w = csv.writer(f, lineterminator='\n')
        w.writerow(['item_id', 'category_no', 'category', 'subcategory', 'name'])
        w.writerows(items)
    with open(out / 'leetcode-problems.csv', newline='', encoding='utf8') as f:
        lc = list(csv.DictReader(f))
    by_title = {}
    for r in lc:
        by_title.setdefault(norm(r['title']), []).append(r['id'])
    rows, ambiguous = [], 0
    for item_id, _, _, _, name in items:
        ids = by_title.get(norm(name), [])
        if len(ids) == 1:
            rows.append(['D03', item_id, 'D01', ids[0], 'exact-title', 'high'])
        elif len(ids) > 1:
            ambiguous += 1
    with open(out / 'crosswalk-a1000-lc.csv', 'w', newline='', encoding='utf8') as f:
        w = csv.writer(f, lineterminator='\n')
        w.writerow(['from_dim', 'from_id', 'to_dim', 'to_id', 'match', 'confidence'])
        w.writerows(rows)
    print(f'{len(items)} items; {len(rows)} exact-title links to {len({r[3] for r in rows})} LeetCode problems; '
          f'{ambiguous} ambiguous skipped')


if __name__ == '__main__':
    main()
