# V1 · 2026-12-23 00:43 CST
"""apply: check a walk round against the tree, then write blocks.csv and placements.csv, or write nothing.

A round is a file data/walk-rounds/<SEAT>-<YYYYMMDD>-<n>.txt: one operation per line, fields split by |, lists by commas.
  NEW B-id | Name | lane | needs | shelf | KEEP or DERIVE | note
  NEW B-id | Name | lane | needs | shelf | KEEP or DERIVE | note | see_also      (links of the form aws/B-...)
  PLACE PR-P1-001 | B-id,B-id
  REVISE B-id | field | value      (field: name, needs, shelf, keep, note, see_also; a seat revises only its own lane)
  UNPLACE PR-P1-001 | B-id         (lead or A0 only)
A need is an axiom id, a block id of this track, or a CONTRACT id written ai/A-... or ai/B-.... A see_also link is never
a need. The first line of the file is a version stamp; lines that start with # are comments. A new block's layer is the
number of its lane. Its needs must exist already, so write a round in order of need. Blocks: A0 and the lead anywhere, an
L seat only in its own lane, every other seat places only.

Adapted from aws-atlas-2.0/tools/awswalk.py.
"""
import pathlib
import re
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import gencheck  # noqa: E402
import gendata as d  # noqa: E402

REVISABLE = {'name', 'needs', 'shelf', 'keep', 'note', 'see_also'}
ROUND_RE = re.compile(r'^([A-Za-z0-9]+)-.+\.txt$')


def problem_ids():
    ids = set()
    for fn, key in (('problems.csv', 'problem_id'), ('drills.csv', 'drill_id'), ('designs.csv', 'design_id')):
        ids.update(r[key] for r in d.rows(fn))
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
        print('ERROR: a round file lives in data/walk-rounds/ so the walk keeps its record')
        return 1
    m = ROUND_RE.match(path.name)
    if not m:
        print('ERROR: name the round <SEAT>-<YYYYMMDD>-<n>.txt, for example L3a-20261224-1.txt')
        return 1
    seat = m.group(1)
    boss = lead or seat == 'A0'
    lane = gencheck.lane_of_key(seat)
    ax = {r['axiom_id'] for r in d.rows('axioms.csv')}
    contract = gencheck.contract_ids()
    aws = d.aws_block_ids()
    blocks = {r['block_id']: dict(r) for r in d.rows('blocks.csv')}
    places = [(r['problem_id'], r['block_id']) for r in d.rows('placements.csv')]
    pset = set(places)
    pids = problem_ids()
    errors, nb, npl, nrev, nun = [], 0, 0, 0, 0

    def bad(no, msg):
        errors.append('line %d: %s' % (no, msg))

    def need_list(no, value, layer, me):
        nl = [x.strip() for x in value.split(',') if x.strip()]
        ok = True
        if not nl:
            bad(no, 'a block must need something; every chain ends in an axiom')
            ok = False
        for n in nl:
            if n in ax:
                continue
            if n.startswith('ai/'):
                if n not in contract:
                    bad(no, '%s is not in the CONTRACT' % n)
                    ok = False
                continue
            if n == me or n not in blocks:
                bad(no, 'needs unknown %s (write the needed block first)' % n)
                ok = False
            elif int(blocks[n]['layer']) > layer:
                bad(no, 'needs %s from a later layer' % n)
                ok = False
        return nl if ok else None

    def see_list(no, value):
        sl = [x.strip() for x in value.split(',') if x.strip()]
        for s in sl:
            mm = d.AWS_RE.match(s)
            if not mm or (aws and mm.group(1) not in aws):
                bad(no, 'see_also %s is not a block of the AWS Atlas (write aws/B-...)' % s)
                return None
        return sl

    for no, verb, p in parse(path):
        if verb == 'NEW':
            if len(p) not in (7, 8):
                bad(no, 'NEW needs: id | name | lane | needs | shelf | KEEP or DERIVE | note [| see_also]')
                continue
            bid, name, ln, needs, shelf, keep, note = p[:7]
            see = p[7] if len(p) == 8 else ''
            if not (boss or lane):
                bad(no, 'seat %s places problems; it does not create blocks' % seat)
                continue
            if lane and not boss and ln != lane:
                bad(no, 'seat %s creates blocks of lane %s only' % (seat, lane))
                continue
            if not d.BLOCK_RE.match(bid):
                bad(no, 'id must look like B-self-attention')
                continue
            if bid in blocks:
                bad(no, '%s exists already: link it, do not create it again' % bid)
                continue
            if not re.match(r'^([1-9]|10)[a-z]?$', ln):
                bad(no, 'lane is a layer number 1 to 10, with a letter for a split layer (3a)')
                continue
            layer = int(gencheck.lane_layer(ln))
            dup = [b for b, r in blocks.items() if d.norm_name(r['name']) == d.norm_name(name) or d.similar(r['name'], name) >= 0.75]
            if dup:
                bad(no, 'too close to %s (%s): use that block, or give this one a name that says why it differs' % (dup[0], blocks[dup[0]]['name']))
                continue
            if keep not in ('KEEP', 'DERIVE'):
                bad(no, 'keep must be KEEP or DERIVE')
                continue
            if not note:
                bad(no, 'the note says which pressure forces the block')
                continue
            nl = need_list(no, needs, layer, bid)
            sl = see_list(no, see)
            if nl is None or sl is None:
                continue
            blocks[bid] = {'block_id': bid, 'name': name, 'layer': str(layer), 'lane': ln, 'needs': '|'.join(nl),
                           'shelf': shelf, 'keep': keep, 'see_also': '|'.join(sl), 'note': note}
            nb += 1
        elif verb == 'PLACE':
            if len(p) != 2:
                bad(no, 'PLACE needs: problem | blocks')
                continue
            prob, bl = p[0], [x.strip() for x in p[1].split(',') if x.strip()]
            if prob not in pids:
                bad(no, 'unknown problem, drill or design %s' % prob)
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
            if len(p) != 3 or p[0] not in blocks or p[1] not in REVISABLE:
                bad(no, 'REVISE needs: existing block | field | value, field one of ' + ', '.join(sorted(REVISABLE)))
                continue
            bid, field, value = p
            if not boss and blocks[bid]['lane'] != lane:
                bad(no, 'seat %s revises the blocks of lane %s only; %s is in lane %s (write a doubt)' % (seat, lane, bid, blocks[bid]['lane']))
                continue
            if field == 'needs':
                nl = need_list(no, value, int(blocks[bid]['layer']), bid)
                if nl is None:
                    continue
                value = '|'.join(nl)
            elif field == 'see_also':
                sl = see_list(no, value)
                if sl is None:
                    continue
                value = '|'.join(sl)
            elif field == 'keep' and value not in ('KEEP', 'DERIVE'):
                bad(no, 'keep must be KEEP or DERIVE')
                continue
            blocks[bid][field] = value
            nrev += 1
        elif verb == 'UNPLACE':
            if not boss:
                bad(no, 'UNPLACE is for the lead or A0 (write a doubt)')
                continue
            if len(p) != 2 or (p[0], p[1]) not in pset:
                bad(no, 'UNPLACE needs: a problem | one block it is placed on now')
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
    # write, then check the tree; put the old files back if the tree is now wrong
    old = {}
    for fn in ('blocks.csv', 'placements.csv'):
        fp = d.DATA / fn
        old[fn] = fp.read_bytes() if fp.exists() else None
    if nb or nrev:
        d.save('blocks.csv', d.HEADERS['blocks.csv'], list(blocks.values()))
    if npl or nun or old['placements.csv'] is None:
        d.save('placements.csv', d.HEADERS['placements.csv'], [{'problem_id': a, 'block_id': b} for a, b in places])
    gencheck.ERR.clear()
    gencheck.WARN.clear()
    ax_rows = gencheck.check_axioms()
    bl_rows, _ = gencheck.check_blocks(ax_rows, contract)
    gencheck.check_placements({i: '' for i in pids}, bl_rows)
    mine = [e for e in gencheck.ERR if e.startswith('ERROR blocks.csv') or e.startswith('ERROR placements.csv')]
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
