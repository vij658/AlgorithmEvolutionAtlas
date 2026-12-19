#!/usr/bin/env python3
"""layers/locks.py: the lock audit (the lead's tool; do not edit it).

The book's list of locked ("premium") problems comes from a public table that misses some locks: 490, 499, 505 and 1245
showed no lock there, and LeetCode shows all four locked. A locked problem has a number and a title in the book and nothing
else (CLAUDE.md rule 6, and the gate), so a coded problem that is really locked is a mistake. This tool helps a session say,
from memory, which coded problems it believes are locked, and checks its file: layers/lock-suspects.csv, one row for each
coded problem, in number order. The file only proposes. The lead looks at the suspects and decides.

  python3 -I layers/locks.py status              how many coded problems have a row, and the counts by belief
  python3 -I layers/locks.py list [FROM] [-n N]  the next N (default 80) coded problems without a row, from number FROM
  python3 -I layers/locks.py check               check the file; prints CHECK PASSED or CHECK FAILED; exit 1 on any ERROR
  (put --file F before the command to read another file)

The columns of the file:
  problem_id  the number of a coded problem
  belief      locked | likely | unsure | free
                locked  you remember LeetCode showing it behind the subscription
                likely  a sequel or sibling of a locked problem, or you half remember a lock
                free    you remember opening it without a subscription
                unsure  you do not know; the right answer for most newer problems. Unknown is not zero: never write
                        free for a problem you do not remember.
  note        for locked and likely only: at most 10 words, no commas, no quotation marks, no URLs, what you remember it
              by (for example: Sequel of a locked maze problem). It never says what the problem asks. Empty otherwise.
"""
import argparse
import collections
import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import premium  # noqa: E402  (the same tree, the same Java parser and the same CSV reader as the premium shelf)

FILE = HERE / 'lock-suspects.csv'
FIELDS = ['problem_id', 'belief', 'note']
BELIEF = ('locked', 'likely', 'unsure', 'free')
NEEDS_NOTE = ('locked', 'likely')
MAX_WORDS = 10


def audited():
    """(blocks, coded, known). coded: {number: problem} for the problems on the tree that are free in the list and have
    code in the book; the audit needs a row for each. known: every number a row may name, the coded ones and the premium
    ones, because a suspect that the lead has since made title-only keeps its row."""
    blocks, problems, coded, locked = premium.world()
    cov = {i: p for i, p in sorted(problems.items()) if not p['premium'] and i in coded}
    return blocks, cov, set(cov) | set(locked)


def cmd_status(a):
    blocks, cov, known = audited()
    _, rows = premium.read(a.file)
    left = sorted(set(cov) - premium.done_ids(rows))
    c = collections.Counter((r.get('belief') or '').strip() for r in rows)
    print(f'{len(cov)} coded problems; {len(cov) - len(left)} have a row; {len(left)} left'
          + (f' (the next is {left[0]})' if left else ''))
    print(f'locked {c["locked"]}, likely {c["likely"]}, free {c["free"]}, unsure {c["unsure"]}')
    if not left:
        print('THE AUDIT IS COMPLETE: run check, write the report, push your branch, stop.')


def cmd_list(a):
    blocks, cov, known = audited()
    _, rows = premium.read(a.file)
    done = premium.done_ids(rows)
    todo = [i for i in cov if i not in done and i >= a.start]
    if not todo:
        print('no coded problem without a row from there: run status')
        return
    shown = todo[:a.n]
    for i in shown:
        p = cov[i]
        layer = blocks.get(p['main'], {}).get('layer', '?')
        print(f'{i}  {p["diff"]}  {p["title"]}  (layer {layer})')
    rest = todo[len(shown):]
    print(f'--- {len(shown)} shown, {len(rest)} more' + (f'; next: python3 -I layers/locks.py list {rest[0]}' if rest else ''))


def cmd_check(a):
    blocks, cov, known = audited()
    header, rows = premium.read(a.file)
    if header is None:
        print('no lock-suspects.csv yet: nothing to check')
        return 0
    if header != FIELDS:
        print('ERROR: the header must be exactly ' + ','.join(FIELDS))
        print('CHECK FAILED (1 errors)')
        return 1
    errs, seen, last = [], set(), 0
    for r in rows:
        w = f'line {r["_line"]}'
        if r['_n'] != len(FIELDS):
            errs.append(f'{w}: {r["_n"]} fields instead of {len(FIELDS)} (no commas in note)')
            continue
        pid = (r.get('problem_id') or '').strip()
        if not pid.isdigit() or int(pid) not in known:
            errs.append(f'{w}: {pid!r} is not a problem of the book')
            continue
        pid = int(pid)
        if pid in seen:
            errs.append(f'{w}: problem {pid} twice')
        if pid < last:
            errs.append(f'{w}: rows go in number order, and {pid} comes after {last}')
        seen.add(pid)
        last = max(last, pid)
        belief = (r.get('belief') or '').strip()
        note = (r.get('note') or '').strip()
        if belief not in BELIEF:
            errs.append(f'{w}: belief must be locked, likely, unsure or free')
        elif belief in NEEDS_NOTE:
            if not note:
                errs.append(f'{w}: {belief} needs a note')
            elif len(note.split()) > MAX_WORDS:
                errs.append(f'{w}: note has more than {MAX_WORDS} words')
        elif note:
            errs.append(f'{w}: the note stays empty for {belief}')
        if re.search(r'https?:|www\.|["\u201c\u201d]', note):
            errs.append(f'{w}: no URLs and no quotation marks in note')
    for m in errs[:40]:
        print('ERROR: ' + m)
    if len(errs) > 40:
        print(f'... and {len(errs) - 40} more errors')
    print(f'{len(rows)} rows; {len(set(cov) - seen)} coded problems without a row')
    print('CHECK PASSED' if not errs else f'CHECK FAILED ({len(errs)} errors)')
    return 1 if errs else 0


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument('--file', type=pathlib.Path, default=FILE, help='the CSV to read (default layers/lock-suspects.csv)')
    sub = ap.add_subparsers(dest='cmd', required=True)
    sub.add_parser('status')
    ls = sub.add_parser('list')
    ls.add_argument('start', type=int, nargs='?', default=0)
    ls.add_argument('-n', type=int, default=80)
    sub.add_parser('check')
    a = ap.parse_args()
    sys.exit({'status': cmd_status, 'list': cmd_list, 'check': cmd_check}[a.cmd](a) or 0)


if __name__ == '__main__':
    main()
