# V2 · 2026-12-22 13:28 CST
"""apply: check a walk round against the tree, then write blocks.csv and placements.csv, or write nothing.

Round file (text, one operation per line, lists separated by commas, fields by |):
  NEW B-id | Name | layer | needs | aws services | lenses | note
  PLACE LC-0146 | B-id,B-id
  REVISE B-id | field | value        (lead only: needs --lead)
  UNPLACE LC-0146 | B-id             (lead only: needs --lead; takes one existing placement away)
"""
import pathlib
import re
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import awscheck  # noqa: E402
import awsdata as d  # noqa: E402

BLOCK_COLS = ['block_id', 'name', 'layer', 'needs', 'aws', 'lens', 'status', 'note']
PLACE_COLS = ['problem_id', 'block_id']
REVISABLE = {'name', 'layer', 'needs', 'aws', 'lens', 'status', 'note'}


def problem_ids():
    ids = {}
    for fn, key, tag in (('problems-leetcode.csv', 'problem_id', 'LC'), ('designs.csv', 'design_id', 'DS'),
                         ('drills.csv', 'drill_id', 'DR'), ('outages.csv', 'outage_id', 'OU')):
        for r in d.load(fn):
            ids[r[key]] = tag
    return ids


def commas(s):
    return '|'.join(x.strip() for x in (s or '').split(',') if x.strip())


def parse(path):
    ops = []
    with open(path, encoding='utf-8') as f:
        for no, line in enumerate(f, 1):
            s = line.strip()
            if not s or s.startswith('#'):
                continue
            verb, _, rest = s.partition(' ')
            ops.append((no, verb.upper(), [p.strip() for p in rest.split('|')]))
    return ops


def apply(path, lead=False):
    path = pathlib.Path(path).resolve()
    if path.parent != (d.DATA / 'walk-rounds').resolve():
        print('ERROR: a round file must live in data/walk-rounds/ so the walk keeps its record')
        return 1
    ax = {r['axiom_id'] for r in d.load('axioms.csv')}
    lenses = {r['lens_id'] for r in d.load('lenses.csv')}
    blocks = {r['block_id']: dict(r) for r in (d.load('blocks.csv', optional=True) or [])}
    places = [(r['problem_id'], r['block_id']) for r in (d.load('placements.csv', optional=True) or [])]
    pset = set(places)
    pids = problem_ids()
    errors, nb, npl, nrev, nun = [], 0, 0, 0, 0

    def bad(no, msg):
        errors.append('line %d: %s' % (no, msg))

    for no, verb, p in parse(path):
        if verb == 'NEW':
            if len(p) not in (6, 7):
                bad(no, 'NEW needs: id | name | layer | needs | aws | lenses | note (note may be left out)')
                continue
            bid, name, layer, needs, aws, lens = p[:6]
            note = p[6] if len(p) == 7 else ''
            if not re.match(r'^B-[a-z0-9]+(-[a-z0-9]+)*$', bid):
                bad(no, 'id must look like B-cache-aside')
                continue
            if bid in blocks:
                bad(no, '%s exists already: link it, do not create it again' % bid)
                continue
            if not layer.isdigit() or int(layer) not in range(1, 9):
                bad(no, 'layer must be 1 to 8')
                continue
            dup = [b for b, r in blocks.items() if d.norm_name(r['name']) == d.norm_name(name) or d.similar(r['name'], name) >= 0.75]
            if dup:
                bad(no, 'too close to %s (%s): use that block, or say in the note why this is a different idea' % (dup[0], blocks[dup[0]]['name']))
                continue
            nl = [x.strip() for x in needs.split(',') if x.strip()]
            if not nl:
                bad(no, 'a block must need something; every chain ends in an axiom')
                continue
            ok = True
            for n in nl:
                if n in ax:
                    continue
                if n not in blocks:
                    bad(no, 'needs unknown %s' % n)
                    ok = False
                elif int(blocks[n]['layer']) > int(layer):
                    bad(no, 'needs %s from a later layer' % n)
                    ok = False
            lz = [x.strip() for x in lens.split(',') if x.strip()]
            for x in lz:
                if x not in lenses:
                    bad(no, 'unknown lens %s' % x)
                    ok = False
            if not ok:
                continue
            blocks[bid] = {'block_id': bid, 'name': name, 'layer': layer, 'needs': '|'.join(nl), 'aws': commas(aws),
                           'lens': '|'.join(lz), 'status': 'draft', 'note': note}
            nb += 1
        elif verb == 'PLACE':
            if len(p) != 2:
                bad(no, 'PLACE needs: problem | blocks')
                continue
            prob, bl = p[0], [x.strip() for x in p[1].split(',') if x.strip()]
            if prob not in pids:
                bad(no, 'unknown problem %s' % prob)
                continue
            if not bl:
                bad(no, 'PLACE %s names no block' % prob)
            for b in bl:
                if b not in blocks:
                    bad(no, 'unknown block %s' % b)
                elif (prob, b) not in pset:
                    pset.add((prob, b))
                    places.append((prob, b))
                    npl += 1
        elif verb == 'REVISE':
            if not lead:
                bad(no, 'REVISE is for the lead (run with --lead)')
                continue
            if len(p) != 3 or p[0] not in blocks or p[1] not in REVISABLE:
                bad(no, 'REVISE needs: existing block | field | value, field one of ' + ', '.join(sorted(REVISABLE)))
                continue
            val = commas(p[2]) if p[1] in ('needs', 'aws', 'lens') else p[2]
            blocks[p[0]][p[1]] = val
            nrev += 1
        elif verb == 'UNPLACE':
            if not lead:
                bad(no, 'UNPLACE is for the lead (run with --lead)')
                continue
            if len(p) != 2 or (p[0], p[1]) not in pset:
                bad(no, 'UNPLACE needs: a problem | one block that it is placed on now')
                continue
            pset.discard((p[0], p[1]))
            places.remove((p[0], p[1]))
            nun += 1
        else:
            bad(no, 'unknown operation %s (NEW, PLACE, REVISE or UNPLACE)' % verb)
    if errors:
        print('NOT APPLIED: nothing was written.')
        for e in errors:
            print('  ' + e)
        return 1
    # write, then check the whole tree; put the old files back if the tree is now wrong
    old = {}
    for fn in ('blocks.csv', 'placements.csv'):
        fp = d.DATA / fn
        old[fn] = fp.read_bytes() if fp.exists() else None
    d.save('blocks.csv', BLOCK_COLS, list(blocks.values()))
    d.save('placements.csv', PLACE_COLS, [{'problem_id': a, 'block_id': b} for a, b in places])
    awscheck.ERR.clear()
    awscheck.WARN.clear()
    lenses_s = awscheck.check_lenses()
    ax_rows = awscheck.check_axioms_basic()
    bl_rows, _ = awscheck.check_blocks(ax_rows, lenses_s)
    awscheck.check_placements(pids, bl_rows)
    mine = [e for e in awscheck.ERR if e.startswith('ERROR blocks.csv') or e.startswith('ERROR placements.csv')]
    if mine:
        for fn, raw in old.items():
            fp = d.DATA / fn
            if raw is None:
                fp.unlink(missing_ok=True)
            else:
                fp.write_bytes(raw)
        print('NOT APPLIED: the tree would be wrong, so the old files were put back.')
        for e in mine:
            print('  ' + e)
        return 1
    print('APPLIED %s: %d new blocks, %d new placements, %d revised, %d placements removed' % (path.name, nb, npl, nrev, nun))
    return 0
