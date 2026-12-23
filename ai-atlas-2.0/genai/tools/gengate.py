# V1 · 2026-12-23 00:44 CST
"""gate 1 | 2 N | 3 N | 4: print PASS or FAIL with every reason (START-GENAI section 8). Every gate needs check to pass."""
import contextlib
import io
import pathlib
import subprocess
import sys
import tempfile

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import gencheck  # noqa: E402
import gendata as d  # noqa: E402

MIN_SOURCES = 40


def check_errors():
    with contextlib.redirect_stdout(io.StringIO()):
        gencheck.run()
    return list(gencheck.ERR)


def has(*parts):
    return d.ROOT.joinpath(*parts).exists()


def referees_ok(stems, why):
    """Run the named referees (without writing the index) and record each failure."""
    import genatlas
    if not stems:
        return
    for s, (ok, _, line) in sorted(genatlas.run_referees(stems, write=False).items()):
        if not ok:
            why.append('referee %s does not print OK: %s' % (s, line[:160]))


def builder(*args):
    tool = d.ROOT / 'tools' / 'genbuild.py'
    if not tool.exists():
        return 1, 'tools/genbuild.py does not exist'
    p = subprocess.run([sys.executable, '-I', str(tool), *args], cwd=d.ROOT, capture_output=True, text=True, timeout=900)
    lines = (p.stdout + p.stderr).strip().splitlines()
    return p.returncode, (lines[-1] if lines else '')


def gate1(why):
    """Axioms ready: pages, code, referees; 40 sources read; Facts in date (check); landscape complete; the edition."""
    ax = d.rows('axioms.csv')
    if not ax:
        why.append('there are no axioms')
    stems = []
    for r in ax:
        k = r['axiom_id']
        if not has('text', '0-%s.md' % k):
            why.append('%s has no page' % k)
        if not has('code', 'atlas', d.class_name(k) + '.java'):
            why.append('%s has no class' % k)
        if has('referee', d.referee_name(k) + '.java'):
            stems.append(d.referee_name(k))
        else:
            why.append('%s has no referee' % k)
    referees_ok(stems, why)
    read = sum(r['checked'] == 'yes' for r in d.rows('sources.csv'))
    if read < MIN_SOURCES:
        why.append('%d sources read; %d are needed' % (read, MIN_SOURCES))
    land = d.rows('landscape.csv')
    if not land:
        why.append('landscape.csv is empty')
    covered = {r['layer'] for r in land}
    missing = [str(n) for n in range(1, 11) if str(n) not in covered]
    if land and missing:
        why.append('landscape.csv has no topic for layer ' + ', '.join(missing))
    bare = [r['topic'] for r in land if not d.split_list(r['blocks']) and not r['note'].startswith('none:')]
    if bare:
        why.append('%d landscape topics have neither a block nor a note starting "none:", e.g. %s' % (len(bare), bare[0]))
    with tempfile.TemporaryDirectory() as tmp:
        code, last = builder('--out', str(pathlib.Path(tmp) / 'edition.html'))
        if code:
            why.append('build failed: ' + last)
    code, last = builder('test')
    if code:
        why.append('the edition tests do not pass: ' + last)


def layer_blocks(n):
    return [r['block_id'] for r in d.rows('blocks.csv') if r['layer'] == str(n)]


def gate2(n, why):
    """Blocks of layer n ready: a page, a class that compiles with its needs only (check), a referee that prints OK."""
    ids = layer_blocks(n)
    if not ids:
        why.append('layer %d has no blocks' % n)
    stems = []
    for k in ids:
        if not has('text', '%d-%s.md' % (n, k)):
            why.append('%s has no page' % k)
        if not has('code', 'atlas', d.class_name(k) + '.java'):
            why.append('%s has no class' % k)
        if has('referee', d.referee_name(k) + '.java'):
            stems.append(d.referee_name(k))
        else:
            why.append('%s has no referee' % k)
    referees_ok(stems, why)


def gate3(n, why):
    """Problems of layer n ready: every block has one standing on it, the layer has a design; drills recompute (check)."""
    ids = set(layer_blocks(n))
    if not ids:
        why.append('layer %d has no blocks' % n)
    places = d.rows('placements.csv')
    placed = {r['block_id'] for r in places}
    for k in sorted(ids - placed):
        why.append('no problem stands on ' + k)
    on_layer = {r['problem_id'] for r in places if r['block_id'] in ids}
    designs = [r for r in d.rows('designs.csv') if str(n) in d.split_list(r['layers']) and r['design_id'] in on_layer]
    if not designs:
        why.append('layer %d has no design placed on its blocks' % n)
    elif not any(has('text', 'design-%s.md' % r['design_id']) for r in designs):
        why.append('layer %d has a design row but no design page' % n)


def run(args):
    name = ' '.join(args)
    why = []
    errs = check_errors()
    if errs:
        why.append('check fails with %d errors, first: %s' % (len(errs), errs[0][:200]))
    if args[0] == '1':
        gate1(why)
    elif args[0] in ('2', '3') and len(args) == 2 and args[1].isdigit() and 1 <= int(args[1]) <= 10:
        (gate2 if args[0] == '2' else gate3)(int(args[1]), why)
    elif args[0] == '4':
        gate1(why)
        for n in (1, 2, 3):
            gate2(n, why)
            gate3(n, why)
    else:
        print('usage: gate 1 | gate 2 N | gate 3 N | gate 4')
        return 2
    for w in why[:60]:
        print('  ' + w)
    if len(why) > 60:
        print('  and %d more' % (len(why) - 60))
    print('GATE %s: %s' % (name, 'FAIL' if why else 'PASS'))
    return 1 if why else 0
