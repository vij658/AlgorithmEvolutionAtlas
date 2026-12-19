#!/usr/bin/env python3
"""layers/premium.py: the premium shelf (the lead's tool; do not edit it).

A premium problem has a number and a title in the book, and no statement and no code (CLAUDE.md rule 6, and the gate).
Under each one the book names free problems with code to practise instead. This tool helps a session choose them by
idea, and checks the file it wrote: layers/premium-practice.csv, one row for each premium problem on the tree, in number order.

  python3 -I layers/premium.py status              how many premium problems have a row, and what is left
  python3 -I layers/premium.py list [FROM] [-n N]  the next N (default 25) premium problems without a row, from number FROM:
                                                   the block each stands on and the free problems with code that use it
  python3 -I layers/premium.py check               check the file; prints CHECK PASSED or CHECK FAILED; exit 1 on any ERROR
  (put --file F before the command to read another file)

The columns of the file:
  problem_id  the premium problem's number
  practice    up to 3 numbers of free problems with code, separated by ';', closest in idea; empty when you are not sure
  why         one sentence, at most 15 words, no commas, ending with a period: what those problems share with it (the move,
              the block). It never says what the premium problem asks. Empty when practice is empty.
  recall      well | partly | no: could you state this problem correctly in your own words from its title alone?
              `no` means practice and why stay empty, and the book keeps its mechanical default (same block, nearest difficulty).
"""
import argparse
import collections
import csv
import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import build  # noqa: E402  (the same tree and the same Java parser as the book)

FILE = HERE / 'premium-practice.csv'
FIELDS = ['problem_id', 'practice', 'why', 'recall']
RECALL = ('well', 'partly', 'no')
MAX_PRACTICE = 3
MAX_WORDS = 15


def world():
    blocks, problems = build.load_tree()
    parsed = {k: build.parse_java(p) for k, p in build.java_files(build.ROOT).items()}
    coded = build.coded_problems(parsed)
    premium = {i: p for i, p in problems.items() if p['premium']}
    return blocks, problems, coded, premium


def read(path):
    """(header, rows) of the file; (None, []) when it is not there. Each row also has _line and _n (its field count)."""
    if not path.exists():
        return None, []
    with open(path, newline='', encoding='utf-8') as f:
        reader = csv.reader(f)
        header = next(reader, [])
        rows = []
        for n, row in enumerate(reader, start=2):
            d = dict(zip(header, row))
            d['_line'], d['_n'] = n, len(row)
            rows.append(d)
    return header, rows


def done_ids(rows):
    return {int(r['problem_id']) for r in rows if (r.get('problem_id') or '').strip().isdigit()}


def cmd_status(a):
    blocks, problems, coded, premium = world()
    _, rows = read(a.file)
    left = sorted(set(premium) - done_ids(rows))
    rec = collections.Counter((r.get('recall') or '').strip() for r in rows)
    with_practice = sum(1 for r in rows if (r.get('practice') or '').strip())
    print(f'{len(premium)} premium problems on the tree; {len(premium) - len(left)} have a row; {len(left)} left'
          + (f' (the next is {left[0]})' if left else ''))
    print(f'rows with practice: {with_practice}; recall well {rec["well"]}, partly {rec["partly"]}, no {rec["no"]}')
    if not left:
        print('THE SHELF IS COMPLETE: run check, write the report, push your branch, stop.')


def cmd_list(a):
    blocks, problems, coded, premium = world()
    _, rows = read(a.file)
    done = done_ids(rows)
    free_on = build.free_by_block(problems, coded)
    todo = [i for i in sorted(premium) if i not in done and i >= a.start]
    if not todo:
        print('no premium problem without a row from there: run status')
        return
    shown = todo[:a.n]
    for i in shown:
        p = premium[i]
        main = blocks.get(p['main'], {'name': p['main'], 'layer': '?'})
        also = ', '.join(blocks[x]['name'] for x in p['also'] if x in blocks)
        print(f'{i}  {p["diff"]}  {p["title"]}')
        print(f'    stands on: {main["name"]} (layer {main["layer"]})' + (f'; also: {also}' if also else ''))
        near = build.nearest_free(free_on, p, 8)
        print('    free with code on it: ' + (' | '.join(f'{q["id"]} {q["title"]} ({q["diff"]})' for q in near) if near else 'none'))
    rest = todo[len(shown):]
    print(f'--- {len(shown)} shown, {len(rest)} more' + (f'; next: python3 -I layers/premium.py list {rest[0]}' if rest else ''))


def cmd_check(a):
    blocks, problems, coded, premium = world()
    free = {i for i, p in problems.items() if not p['premium'] and i in coded}
    header, rows = read(a.file)
    if header is None:
        print('no premium-practice.csv yet: nothing to check')
        return 0
    if header != FIELDS:
        print('ERROR: the header must be exactly ' + ','.join(FIELDS))
        print('CHECK FAILED (1 errors)')
        return 1
    errs, warns, seen, last = [], [], set(), 0
    for r in rows:
        w = f'line {r["_line"]}'
        if r['_n'] != len(FIELDS):
            errs.append(f'{w}: {r["_n"]} fields instead of {len(FIELDS)} (no commas in why)')
            continue
        pid = (r.get('problem_id') or '').strip()
        if not pid.isdigit() or int(pid) not in premium:
            errs.append(f'{w}: {pid!r} is not a premium problem on the tree')
            continue
        pid = int(pid)
        if pid in seen:
            errs.append(f'{w}: problem {pid} twice')
        if pid < last:
            errs.append(f'{w}: rows go in number order, and {pid} comes after {last}')
        seen.add(pid)
        last = max(last, pid)
        recall = (r.get('recall') or '').strip()
        if recall not in RECALL:
            errs.append(f'{w}: recall must be well, partly or no')
        parts = [x.strip() for x in (r.get('practice') or '').split(';') if x.strip()]
        why = (r.get('why') or '').strip()
        if parts:
            bad = [x for x in parts if not x.isdigit() or int(x) not in free]
            if bad:
                errs.append(f'{w}: practice {", ".join(bad)} is not a free problem with code in the book')
            if len(parts) > MAX_PRACTICE:
                errs.append(f'{w}: at most {MAX_PRACTICE} practice problems')
            if len(set(parts)) != len(parts):
                errs.append(f'{w}: a practice problem twice')
            if recall == 'no':
                errs.append(f'{w}: recall is no, so practice and why stay empty')
            if not why:
                errs.append(f'{w}: practice needs a why')
            else:
                if len(why.split()) > MAX_WORDS:
                    errs.append(f'{w}: why has more than {MAX_WORDS} words')
                if not why.endswith('.'):
                    errs.append(f'{w}: why ends with a period')
                if re.search(r'https?:|www\.|["\u201c\u201d]', why):
                    errs.append(f'{w}: no URLs and no quotation marks in why')
            mine = {premium[pid]['main']} | set(premium[pid]['also'])
            for x in parts:
                if x.isdigit() and int(x) in free:
                    q = problems[int(x)]
                    if not mine & ({q['main']} | set(q['also'])):
                        warns.append(f'{w}: practice {x} shares no block with problem {pid}')
        elif why:
            errs.append(f'{w}: why stays empty when practice is empty')
    for m in warns[:20]:
        print('WARN: ' + m)
    if len(warns) > 20:
        print(f'... and {len(warns) - 20} more warnings')
    for m in errs[:40]:
        print('ERROR: ' + m)
    if len(errs) > 40:
        print(f'... and {len(errs) - 40} more errors')
    print(f'{len(rows)} rows; {len(premium) - len(seen)} premium problems without a row')
    print(f'CHECK PASSED ({len(warns)} warnings)' if not errs else f'CHECK FAILED ({len(errs)} errors)')
    return 1 if errs else 0


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument('--file', type=pathlib.Path, default=FILE, help='the CSV to read (default layers/premium-practice.csv)')
    sub = ap.add_subparsers(dest='cmd', required=True)
    sub.add_parser('status')
    ls = sub.add_parser('list')
    ls.add_argument('start', type=int, nargs='?', default=0)
    ls.add_argument('-n', type=int, default=25)
    sub.add_parser('check')
    a = ap.parse_args()
    sys.exit({'status': cmd_status, 'list': cmd_list, 'check': cmd_check}[a.cmd](a) or 0)


if __name__ == '__main__':
    main()
