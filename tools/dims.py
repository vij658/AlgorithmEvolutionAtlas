#!/usr/bin/env python3
"""Keep the dimension registry honest.

  python3 -I tools/dims.py check [ROOT]    # ROOT defaults to the folder above tools/
  python3 -I tools/dims.py table [ROOT]    # print the registry as a short table

check reads data/dimensions.csv (and data/dimensions-private.csv when it exists) and verifies:
  - the columns, unique ids, and the allowed values for status and visibility
  - that 'items' equals what the file itself holds, where 'check' names a counter
  - that a local file a row points at exists once the row is past 'planned'
  - that every row of every data/crosswalk-*.csv points at items that exist on both sides
  - that the public registry lists nothing private
It exits 1 on any failure. Warnings (several items reaching one target, rows no counter covers)
never fail the run.

Counters for the 'check' column: csv_rows | csv_nonempty:COLUMN[@COLUMN=VALUE] | files | external | none
"""
import csv
import pathlib
import sys

COLUMNS = ['id', 'name', 'kind', 'item_kind', 'items', 'key', 'where', 'visibility', 'licence', 'status',
           'as_of', 'check', 'joins_to', 'how_used', 'limits']
STATUS = ['planned', 'registered', 'extracted', 'crosswalked', 'verified']
VISIBILITY = ['public', 'notes-only', 'private']
# Where the ids of a dimension live, so crosswalks can be checked against them.
ID_SOURCES = {
    'D01': [('data/leetcode-problems.csv', 'id')],
    'D03': [('data/a1000-items.csv', 'item_id')],
    'D09': [('data/atlas-chapters.csv', 'label'), ('data/atlas-variants.csv', 'line'), ('data/atlas-problems.csv', 'line')],
}
# Crosswalks where several lines of one source legitimately reach the same target (a problem listed in many chapters).
MANY_TO_ONE_OK = {'crosswalk-atlas-lc.csv'}


def find(root, rel):
    """A path as it appears in the finished repository, or inside the private/ overlay of the staging tree."""
    for base in (root, root / 'private'):
        p = base / rel
        if p.exists():
            return p
    return None


def read_csv(path):
    with open(path, newline='', encoding='utf8') as f:
        return list(csv.DictReader(f))


def count(root, row):
    """Return (count, note). count is None when no counter applies."""
    spec = row['check']
    if spec in ('', 'none'):
        return None, 'no counter'
    if spec == 'external':
        return None, 'lives in another repository'
    target = find(root, row['where'])
    if target is None:
        return None, 'file not found'
    kind, _, arg = spec.partition(':')
    if kind == 'files':
        return sum(1 for p in target.rglob('*') if p.is_file()), ''
    rows = read_csv(target)
    if kind == 'csv_rows':
        return len(rows), ''
    if kind == 'csv_nonempty':
        col, _, flt = arg.partition('@')
        if flt:
            fcol, _, fval = flt.partition('=')
            rows = [r for r in rows if r[fcol] == fval]
        return sum(1 for r in rows if r[col].strip()), ''
    return None, f'unknown counter {spec}'


def registries(root):
    found = []
    pub = root / 'data' / 'dimensions.csv'
    if not pub.exists():
        sys.exit('data/dimensions.csv is missing')
    found.append(('public', pub))
    prv = find(root, 'data/dimensions-private.csv')
    if prv:
        found.append(('private', prv))
    return found


def check(root):
    errors, warnings = [], []
    seen = set()
    counted = 0
    total = 0
    for which, path in registries(root):
        rows = read_csv(path)
        if rows and list(rows[0].keys()) != COLUMNS:
            errors.append(f'{path.name}: the columns are not the registry columns')
            continue
        for r in rows:
            total += 1
            tag = f"{r['id']} {r['name']}"
            if r['id'] in seen:
                errors.append(f'{tag}: the id is used twice')
            seen.add(r['id'])
            if r['status'] not in STATUS:
                errors.append(f"{tag}: status '{r['status']}' is not one of {', '.join(STATUS)}")
            if r['visibility'] not in VISIBILITY:
                errors.append(f"{tag}: visibility '{r['visibility']}' is not one of {', '.join(VISIBILITY)}")
            if which == 'public' and (r['visibility'] == 'private' or r['where'].startswith('private')):
                errors.append(f'{tag}: a private input does not belong in the public registry')
            local = r['where'] and ':' not in r['where']
            if local and r['status'] != 'planned' and find(root, r['where']) is None:
                errors.append(f"{tag}: '{r['where']}' does not exist")
            n, note = count(root, r)
            if n is None:
                warnings.append(f'{tag}: items not counted ({note})')
            else:
                counted += 1
                if str(n) != r['items'].strip():
                    errors.append(f"{tag}: the registry says {r['items'] or 'nothing'} items, the file has {n}")
    ids = {}
    for dim, sources in ID_SOURCES.items():
        got = set()
        for rel, col in sources:
            p = find(root, rel)
            if p:
                got |= {r[col] for r in read_csv(p)}
        if got:
            ids[dim] = got
    links = 0
    for p in sorted((root / 'data').glob('crosswalk-*.csv')):
        rows = read_csv(p)
        fan = {}
        for i, r in enumerate(rows, 2):
            for side in ('from', 'to'):
                dim, item = r[f'{side}_dim'], r[f'{side}_id']
                if dim not in ids:
                    errors.append(f'{p.name} line {i}: no id list for dimension {dim}')
                elif item not in ids[dim]:
                    errors.append(f'{p.name} line {i}: {dim} has no item {item}')
            fan.setdefault((r['to_dim'], r['to_id']), []).append(r['from_id'])
        links += len(rows)
        many = {k: v for k, v in fan.items() if len(v) > 1}
        if many and p.name not in MANY_TO_ONE_OK:
            shown = '; '.join(f'{k[0]} {k[1]} <- {", ".join(v)}' for k, v in list(many.items())[:5])
            warnings.append(f'{p.name}: {len(many)} target(s) reached from more than one item: {shown}')
    for w in warnings:
        print('warning:', w)
    for e in errors:
        print('ERROR:', e)
    print(f'{total} dimensions registered, {counted} counts verified, {links} crosswalk links checked, '
          f'{len(errors)} error(s)')
    return 1 if errors else 0


def table(root):
    for which, path in registries(root):
        for r in read_csv(path):
            print(f"{r['id']:<4} {r['name'][:46]:<46} {r['items']:>6}  {r['visibility']:<10} {r['status']}")


def main():
    if len(sys.argv) < 2 or sys.argv[1] not in ('check', 'table'):
        sys.exit(__doc__)
    root = pathlib.Path(sys.argv[2]).resolve() if len(sys.argv) > 2 else pathlib.Path(__file__).resolve().parent.parent
    sys.exit(check(root)) if sys.argv[1] == 'check' else table(root)


if __name__ == '__main__':
    main()
