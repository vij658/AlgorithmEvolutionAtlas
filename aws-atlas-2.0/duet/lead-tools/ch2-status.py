# V1 · 2026-12-22 09:52 CST
"""ch2-status.py: set the status of chapter 2 rungs in data/rungs.csv, and change nothing else.

    python3 -I duet/lead-tools/ch2-status.py AR-02=drafted AR-03=drafted

Run it from inside aws-atlas-2.0. The lead uses it when it folds a rung page: `seed` becomes `drafted` once the page is on atlas-2-0
and has passed the lead's read, and `drafted` becomes `ok` once the page, its drills and its referee have passed the second readers
(the checker refuses `ok` without a referee class and at least one drill). Only the status column is touched. The file is saved with
the next version stamp, and only when something changed. A Duet job never runs this: rungs.csv is the lead's file.
"""
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[2] / 'tools'))
import awsdata as d  # noqa: E402

HEADER = ['rung_id', 'name', 'family', 'adds', 'force', 'breaks_at', 'limit', 'axioms', 'issue', 'next', 'drills', 'referee', 'status', 'note']
STATUSES = ('seed', 'drafted', 'ok')


def main(args):
    if not args:
        print(__doc__)
        return 2
    rows = d.load('rungs.csv')
    by_id = {r['rung_id']: r for r in rows}
    changed = []
    for a in args:
        k, _, v = a.partition('=')
        if k not in by_id:
            print('there is no rung ' + k)
            return 1
        if v not in STATUSES:
            print('status must be one of %s, not %r' % (', '.join(STATUSES), v))
            return 1
        if by_id[k]['status'] != v:
            changed.append('%s %s -> %s' % (k, by_id[k]['status'], v))
            by_id[k]['status'] = v
    if not changed:
        print('nothing to change')
        return 0
    n = d.save('rungs.csv', HEADER, rows)
    print('rungs.csv V%d: %s' % (n, '; '.join(changed)))
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
