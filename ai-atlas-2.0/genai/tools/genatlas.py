# V2 · 2026-12-23 14:31 CST
"""Gen AI Atlas command line. Run from inside ai-atlas-2.0/genai with: python3 -I tools/genatlas.py COMMAND

  check               validate everything (must print CHECK PASSED)
  status              counts by layer and lane, Facts due, the landscape, seats and the memory list (KEEP blocks)
  show ID             one axiom, block, CONTRACT id, fact, source, problem, drill, design or seat; also a lane (L3a)
                      or "layer 3"
  referee [NAME ...]  compile referee/*.java with the classes of their needs, run them, write checks and status back
  apply FILE          apply a walk round from data/walk-rounds/ (blocks and placements); --lead lifts the seat limits
  start KEY           begin a seat: makes your own branch from the line and prints your job card
  finish KEY [done]   end a chunk: checks, scope check, report, commit, push; add the word done when the card is met
  gate 1 | 2 N | 3 N | 4    print PASS or FAIL (START-GENAI section 8)
  build [...]         build the reading edition (tools/genbuild.py)
  merge               seat INT only: merge every finished seat branch into the line, check, push

Adapted from aws-atlas-2.0/tools/awsatlas.py by way of the AI Atlas tool.
"""
import contextlib
import fnmatch
import io
import pathlib
import re
import shutil
import subprocess
import sys
import tempfile
import time

sys.dont_write_bytecode = True          # keep the working tree clean: no __pycache__ for the job commands to trip over
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import gencheck  # noqa: E402
import gendata as d  # noqa: E402
import genjava  # noqa: E402
import genwalk  # noqa: E402

LINE = 'duet-%s-line' % d.TRACK
SEAT_PREFIX = 'duet-%s-' % d.TRACK
BASE = 'atlas-2-0'
PROTECTED = {'main', BASE, 'duet-ai-line'}
REFEREE_SECONDS = 20
UNSURE = pathlib.Path('/tmp/unsure.txt')
_TOP = []


# ------------------------------------------------------------------ git

def top():
    """The repository root. Every git command runs there, so every path is relative to it."""
    if not _TOP:
        p = subprocess.run(['git', 'rev-parse', '--show-toplevel'], cwd=d.ROOT, capture_output=True, text=True)
        if p.returncode:
            raise SystemExit('this folder is not inside a git repository')
        _TOP.append(pathlib.Path(p.stdout.strip()))
    return _TOP[0]


def git(*args, ok=False):
    p = subprocess.run(['git', *args], cwd=top(), capture_output=True, text=True)
    if ok:
        return p.returncode, p.stdout.strip(), p.stderr.strip()
    if p.returncode:
        raise SystemExit('git %s failed: %s' % (' '.join(args), (p.stderr or p.stdout).strip()))
    return p.stdout.strip()


def prefix():
    rel = d.ROOT.resolve().relative_to(top().resolve())
    return '' if str(rel) == '.' else str(rel) + '/'


def fetch():
    """Bring the base branch and this track's branches up to GitHub. The refspecs are written out because a
    single-branch clone is configured to fetch one branch only, and a plain `git fetch origin` then leaves
    origin/atlas-2-0 (the lead orders) and the seat branches stale without saying so."""
    args = ('fetch', 'origin', '+refs/heads/%s:refs/remotes/origin/%s' % (BASE, BASE),
            '+refs/heads/%s*:refs/remotes/origin/%s*' % (SEAT_PREFIX, SEAT_PREFIX))
    code, _, errtext = git(*args, ok=True)
    if code and '429' in errtext:
        time.sleep(7)
        code, _, errtext = git(*args, ok=True)
    if code:
        raise SystemExit('git fetch failed: ' + errtext)


def lead_orders():
    """(stop, hold, track) lines of LEAD-ORDERS.md on the base branch as last fetched, e.g. ('no', 'no', 'go')."""
    code, text, _ = git('show', 'origin/%s:LEAD-ORDERS.md' % BASE, ok=True)
    out = []
    for word in ('STOP', 'HOLD', d.TRACK.upper()):
        m = re.search(r'^%s:[ \t]*(\S+)' % word, text if code == 0 else '', re.M)
        out.append(m.group(1).lower() if m else 'unknown')
    return tuple(out)


def print_lead_orders():
    stop, hold, track = lead_orders()
    print('LEAD-ORDERS  STOP: %s  HOLD: %s  %s: %s  (origin/%s; read it again about every 10 minutes and before each push)'
          % (stop, hold, d.TRACK.upper(), track, BASE))
    return stop == 'no' and hold == 'no' and track == 'go'


def push(branch):
    """Push HEAD to origin/BRANCH, never forced. Handles the two errors the protocol names: 413 and 429."""
    code, out, errtext = git('push', 'origin', 'HEAD:refs/heads/%s' % branch, ok=True)
    if code and '413' in errtext:
        git('fetch', '--unshallow', 'origin', BASE, ok=True)
        code, out, errtext = git('push', 'origin', 'HEAD:refs/heads/%s' % branch, ok=True)
    if code and '429' in errtext:
        time.sleep(7)
        code, out, errtext = git('push', 'origin', 'HEAD:refs/heads/%s' % branch, ok=True)
    if code:
        raise SystemExit('PUSH FAILED (your commit is kept): %s' % errtext)
    git('update-ref', 'refs/remotes/origin/%s' % branch, 'HEAD', ok=True)     # a single-branch clone would not


def show_file(ref, rel):
    """The text of a file of this track at a git ref, or None."""
    code, out, _ = git('show', '%s:%s%s' % (ref, prefix(), rel), ok=True)
    return out + '\n' if code == 0 else None


# ------------------------------------------------------------------ status and show

def exists(*parts):
    return d.ROOT.joinpath(*parts).exists()


def referee_status():
    out = {}
    for name, key in (('INDEX.csv', 'axiom_id'), ('INDEX-blocks.csv', 'block_id')):
        for r in d.rows(name, folder=d.ROOT / 'referee'):
            out[r[key]] = r['status']
    return out


def read_orders():
    p = d.ROOT / 'ORDERS.md'
    return gencheck.parse_orders(p.read_text(encoding='utf-8')) if p.exists() else None


def cmd_status():
    ax, blocks, needs = gencheck.load_all()
    ref = referee_status()
    orders = read_orders()
    levels = gencheck.levels_of(blocks)
    src, facts = d.rows('sources.csv'), d.rows('facts.csv')
    land, radar = d.rows('landscape.csv'), d.rows('radar.csv')
    problems, drills = d.rows('problems.csv'), d.rows('drills.csv')
    designs, places = d.rows('designs.csv'), d.rows('placements.csv')
    placed_blocks = {r['block_id'] for r in places}

    def page_of(k):
        return exists('text', ('0-%s.md' % k) if k.startswith('A-') else ('%s-%s.md' % (blocks[k]['layer'], k)))

    def tally(ids):
        return (sum(page_of(k) for k in ids), sum(exists('code', 'atlas', d.class_name(k) + '.java') for k in ids),
                sum(exists('referee', d.referee_name(k) + '.java') for k in ids), sum(ref.get(k) == 'ok' for k in ids))
    print('Gen AI Atlas (track %s)  PHASE %s  %s' % (d.TRACK, orders['PHASE'] if orders else '?',
                                                      d.now().strftime('%Y-%m-%d %H:%M CST')))
    print('%-8s %6s %6s %7s %9s %4s   (KEEP, blocks no problem stands on)' % ('layer', 'count', 'pages', 'classes', 'referees', 'ok'))
    print('%-8s %6d %6d %7d %9d %4d' % (('0 ax', len(ax)) + tally(list(ax))))
    lanes = {}
    for k, r in blocks.items():
        lanes.setdefault(r['lane'], []).append(k)
    for lane in sorted(lanes, key=lambda x: (gencheck.lane_layer(x) or 0, x)):
        ids = lanes[lane]
        free = sum(k not in placed_blocks for k in ids)
        print('%-8s %6d %6d %7d %9d %4d   (%d, %d)' % (((lane, len(ids)) + tally(ids)
                                                       + (sum(blocks[k]['keep'] == 'KEEP' for k in ids), free))))
    print('%-8s %6d %6d %7d %9d %4d' % (('blocks', len(blocks)) + tally(list(blocks))))
    ai_needed = sorted({n for r in blocks.values() for n in d.split_list(r['needs']) if n.startswith('ai/')})
    bridges = sum(exists('code', 'ai', d.class_name(n) + '.java') for n in ai_needed)
    see = sum(bool(r['see_also']) for r in blocks.values())
    print('contract   %d ai/ ids needed by blocks (%d with a bridge class); %d blocks link an AWS block' % (len(ai_needed), bridges, see))
    print('sources    %d (read %d, listed %d)' % (len(src), sum(r['checked'] == 'yes' for r in src),
                                                  sum(r['checked'] == 'listed' for r in src)))
    soon = gencheck.due_soon(facts)
    print('facts      %d (ok %d, unverified %d); due within %d days: %s' % (
        len(facts), sum(r['status'] == 'ok' for r in facts), sum(r['status'] == 'unverified' for r in facts),
        gencheck.SOON_DAYS, ', '.join(soon) or 'none'))
    gaps = [r for r in land if not d.split_list(r['blocks'])]
    print('landscape  %d topics; with no block: %d; radar items %d' % (len(land), len(gaps), len(radar)))
    for r in gaps[:10]:
        print('             %s: %s (%s)' % (r['area'], r['topic'], r['note']))
    print('problems   %d, drills %d, designs %d, placements %d' % (len(problems), len(drills), len(designs), len(places)))
    if orders:
        by = {}
        for s in orders['seats']:
            by[s['status']] = by.get(s['status'], 0) + 1
        print('seats      %s (PARALLEL %s)' % (', '.join('%s %d' % (k, by[k]) for k in sorted(by)) or 'none', orders['PARALLEL']))
    print('memory list (KEEP):')
    print('  layer 0: all %d axioms' % len(ax))
    for layer in gencheck.LAYERS:
        keep = sorted((k for k, r in blocks.items() if r['layer'] == str(layer) and r['keep'] == 'KEEP'),
                      key=lambda k: (levels.get(k, 0), k))
        if keep:
            print('  layer %d: %s' % (layer, ', '.join(keep)))
    return 0


def contract_meaning(node):
    p = gencheck.contract_path()
    m = re.search(r'^\|\s*%s\s*\|\s*(.*?)\s*\|\s*$' % re.escape(node), p.read_text(encoding='utf-8'), re.M) if p else None
    return m.group(1) if m else None


def cmd_show(key):
    ax, blocks, needs = gencheck.load_all()
    key = key.strip()
    lane = gencheck.lane_of_key(key)
    if key.startswith('layer'):
        want = key.split()[-1]
        ids = [k for k, r in blocks.items() if r['layer'] == want]
    elif lane:
        ids = [k for k, r in blocks.items() if r['lane'] == lane]
    else:
        ids = None
    levels = gencheck.levels_of(blocks)
    if ids is not None:
        ids.sort(key=lambda k: (levels.get(k, 0), k))
        print('%d blocks, in order of need:' % len(ids))
        for k in ids:
            r = blocks[k]
            print('  %-34s level %-2d %-6s needs %s%s' % (k, levels.get(k, 0), r['keep'], r['needs'].replace('|', ', '),
                                                          '  (see also %s)' % r['see_also'].replace('|', ', ') if r['see_also'] else ''))
            print('      %s' % r['note'])
        return 0
    if key.startswith('ai/'):
        meaning = contract_meaning(key)
        if meaning is None:
            print('not in the CONTRACT: ' + key)
            return 1
        print('%s (AI Atlas, by CONTRACT): %s' % (key, meaning))
        print('  needed by:   ' + (', '.join(sorted(k for k, r in blocks.items() if key in d.split_list(r['needs']))) or 'nothing yet'))
        bridge = genjava.code_path(key)
        print('  bridge:      ' + (str(bridge.relative_to(d.ROOT)) if bridge.exists() else 'none'))
        return 0
    orders = read_orders()
    if orders:
        for s in orders['seats']:
            if s['key'] == key:
                for k, v in s.items():
                    print('  %-8s %s' % (k + ':', ' '.join(v) if isinstance(v, list) else v))
                print('  card:    duet/jobs/%s.md' % key)
                return 0
    for fn, idc in (('axioms.csv', 'axiom_id'), ('blocks.csv', 'block_id'), ('facts.csv', 'fact_id'), ('sources.csv', 'source_id'),
                    ('problems.csv', 'problem_id'), ('drills.csv', 'drill_id'), ('designs.csv', 'design_id')):
        hits = [r for r in d.rows(fn) if r[idc] == key]
        if not hits:
            continue
        for r in hits:
            print('[%s]' % fn)
            for k, v in r.items():
                print('  %-12s %s' % (k + ':', v))
        if fn in ('axioms.csv', 'blocks.csv'):
            used = sorted(k for k, r in blocks.items() if key in d.split_list(r['needs']))
            print('  needed by:   ' + (', '.join(used) or 'nothing yet'))
            if fn == 'blocks.csv':
                print('  level:       %d' % levels.get(key, 0))
                print('  class:       atlas.%s (method %s), referee %s' % (d.class_name(key), d.method_name(key), d.referee_name(key)))
                print('  closure:     ' + ', '.join(sorted(genjava.closure(key, needs))))
                print('  placed here: ' + (', '.join(p['problem_id'] for p in d.rows('placements.csv') if p['block_id'] == key) or 'none'))
                print('  topics:      ' + (', '.join(r['topic'] for r in d.rows('landscape.csv')
                                                     if key in d.split_list(r['blocks'])) or 'none'))
            else:
                print('  class:       atlas.%s (method %s), referee %s' % (d.class_name(key), d.method_name(key), d.referee_name(key)))
            for r in d.rows('facts.csv'):
                if r['about'] == key:
                    print('  fact:        %s (%s, as of %s) %s' % (r['fact_id'], r['status'], r['as_of'], r['claim']))
        if fn in ('problems.csv', 'drills.csv', 'designs.csv'):
            print('  stands on:   ' + (', '.join(p['block_id'] for p in d.rows('placements.csv') if p['problem_id'] == key) or 'nothing yet'))
        return 0
    print('not found: ' + key)
    return 1


# ------------------------------------------------------------------ referees

def run_referees(stems=None, write=True):
    """Compile and run referee classes. Returns {stem: (ok, checks, first line or why)}."""
    ax, blocks, needs = gencheck.load_all()
    known = {d.referee_name(k): k for k in list(ax) + list(blocks)}
    files = sorted((d.ROOT / 'referee').glob('*.java'))
    if stems:
        missing = [s for s in stems if s not in {p.stem for p in files}]
        if missing:
            raise SystemExit('no referee/%s.java' % missing[0])
        files = [p for p in files if p.stem in stems]
    result = {}
    work = pathlib.Path(tempfile.mkdtemp(prefix='genref-'))
    try:
        sets = [(p.stem, [p] + genjava.sources_of(known[p.stem], needs)) for p in files if p.stem in known]
        built = genjava.compile_sets(sets, keep=work)
        for p in files:
            s = p.stem
            if s not in known:
                result[s] = (False, 0, 'not the referee of any axiom or block')
                continue
            ok, msg, out = built[s]
            if not ok:
                result[s] = (False, 0, 'COMPILE FAILED ' + msg[:300])
                continue
            try:
                r = subprocess.run(['java', '-cp', str(out), s], capture_output=True, text=True, timeout=REFEREE_SECONDS, cwd=out)
            except subprocess.TimeoutExpired:
                result[s] = (False, 0, 'ran longer than %d seconds' % REFEREE_SECONDS)
                continue
            line = (r.stdout.strip().splitlines() or [''])[0]
            m = re.match(r'^OK (\S+) checks=(\d+)$', line)
            good = r.returncode == 0 and m is not None and m.group(1) == known[s] and int(m.group(2)) > 0
            why = line or (r.stderr.strip().splitlines() or ['no output'])[-1][:200]
            if m and m.group(1) != known[s]:
                why = 'prints the id %s; expected %s' % (m.group(1), known[s])
            result[s] = (good, int(m.group(2)) if good else 0, why)
    finally:
        shutil.rmtree(work, ignore_errors=True)
    if write:
        write_index(result, known)
    return result


def write_index(result, known):
    """Keep referee/INDEX.csv and INDEX-blocks.csv: one row per class that ran; write a file only when it changed."""
    for name, key, tag in (('INDEX.csv', 'axiom_id', 'A-'), ('INDEX-blocks.csv', 'block_id', 'B-')):
        folder = d.ROOT / 'referee'
        rows = d.rows(name, folder=folder)
        by = {r[key]: r for r in rows}
        changed = False
        for stem, (ok, checks, _) in result.items():
            node = known.get(stem)
            if not node or not node.startswith(tag):
                continue
            new = {key: node, 'class': stem, 'checks': str(checks), 'status': 'ok' if ok else 'fail'}
            if by.get(node) != new:
                changed = True
                if node in by:
                    by[node].update(new)
                else:
                    rows.append(new)
                    by[node] = new
        if changed:
            d.save(name, d.HEADERS[name], rows, folder=folder)


def cmd_referee(names):
    stems = [pathlib.Path(n).stem for n in names] or None
    result = run_referees(stems)
    for s in sorted(result):
        ok, checks, line = result[s]
        print('%-34s %s' % (s, line if ok else 'FAILED: ' + line))
    bad = [s for s, (ok, _, _) in result.items() if not ok]
    print('REFEREES: %d classes, %d failing' % (len(result), len(bad)))
    return 1 if bad else 0


# ------------------------------------------------------------------ seats

def read_card(key, ref=None):
    """The job card as it is on the line (the authoritative copy), or the local one if the line has none yet."""
    text = show_file(ref or 'origin/' + LINE, 'duet/jobs/%s.md' % key)
    if text is None:
        p = d.ROOT / 'duet' / 'jobs' / (key + '.md')
        if not p.exists():
            have = sorted(x.stem for x in (d.ROOT / 'duet' / 'jobs').glob('*.md'))
            raise SystemExit('no job card duet/jobs/%s.md; cards: %s' % (key, ', '.join(have)))
        text = p.read_text(encoding='utf-8')
    return text


def allow_of(key):
    """Paths a seat may change, relative to this folder."""
    if key == 'A0':
        return ['*']
    if key == 'INT':
        return ['ORDERS.md', 'referee/INDEX.csv', 'referee/INDEX-blocks.csv']
    allow = gencheck.card_allow(read_card(key))
    if not allow:
        raise SystemExit('the card of %s has no ALLOW line' % key)
    return allow


def changed_paths(base):
    """Paths changed on this branch since it left BASE, plus anything changed or new in the working tree.
    Paths are relative to the repository root. NUL-separated output, so nothing is trimmed or quoted."""
    out = set()
    if base:
        p = subprocess.run(['git', 'diff', '--name-only', '-z', '%s...HEAD' % base], cwd=top(), capture_output=True, text=True)
        if p.returncode:
            raise SystemExit('git diff failed: ' + p.stderr.strip())
        out.update(x for x in p.stdout.split('\0') if x)
    p = subprocess.run(['git', 'status', '--porcelain', '-z', '-uall'], cwd=top(), capture_output=True, text=True)
    if p.returncode:
        raise SystemExit('git status failed: ' + p.stderr.strip())
    parts, i = p.stdout.split('\0'), 0
    while i < len(parts):
        f, i = parts[i], i + 1
        if len(f) < 4:
            continue
        out.add(f[3:])
        if f[0] in 'RC' or f[1] in 'RC':          # a rename or copy lists the old path as the next field
            if i < len(parts) and parts[i]:
                out.add(parts[i])
            i += 1
    return out


def on_line():
    """Check out the line (make the local branch if needed) and bring it up to GitHub, fast-forward only."""
    if git('rev-parse', '--verify', '-q', LINE, ok=True)[0] == 0:
        git('checkout', '-q', LINE)
    else:
        git('checkout', '-q', '-b', LINE, 'origin/' + LINE)
    git('merge', '-q', '--ff-only', 'origin/' + LINE)


def clean_or_stop(advice):
    dirty = git('status', '--porcelain').splitlines()
    if dirty:
        raise SystemExit('the working tree is not clean; %s:\n  %s' % (advice, '\n  '.join(dirty[:8])))


def cmd_start(key):
    if not re.match('^%s$' % d.SEAT, key):
        raise SystemExit('not a seat key: ' + key)
    clean_or_stop('commit or stash these first')
    fetch()
    cur = git('branch', '--show-current')
    if not print_lead_orders() and not cur.startswith('%s%s-' % (SEAT_PREFIX, key)):
        raise SystemExit('the lead says do not start anything new now; nothing was changed')
    if key in ('A0', 'INT'):
        if key == 'INT':
            on_line()
            print('INT works on the line %s itself. Merge with: python3 -I tools/genatlas.py merge' % LINE)
        else:
            print('A0 works on %s, made from origin/%s.' % (LINE, BASE))
    elif cur.startswith('%s%s-' % (SEAT_PREFIX, key)):
        print('You are already on your branch: ' + cur)
    else:
        line = 'origin/' + LINE
        names = git('for-each-ref', '--sort=committerdate', '--format=%(refname:short)',
                    'refs/remotes/origin/%s%s-*' % (SEAT_PREFIX, key)).split()
        unmerged = [b for b in names if git('merge-base', '--is-ancestor', b, line, ok=True)[0] != 0]
        base = unmerged[-1] if unmerged else line
        name = '%s%s-%s' % (SEAT_PREFIX, key, d.now().strftime('%Y%m%d-%H%M'))
        git('checkout', '-q', '-b', name, base)
        print('Made your branch %s from %s' % (name, base))
        git('commit', '-q', '--allow-empty', '-m', 'start %s: running' % key)
        push(name)                                  # every other starter now sees the seat as running
        print('Pushed it, so the seat shows as running.')
        if UNSURE.exists():
            UNSURE.unlink()
            print('Removed an old %s; write a new one for this job.' % UNSURE)
    if key != 'A0':
        print()
        print(read_card(key))
    orders = show_file('origin/' + LINE, 'ORDERS.md')
    if orders and key not in ('A0', 'INT'):
        seats = {s['key']: s for s in gencheck.parse_orders(orders)['seats']}
        waiting = [n for n in seats.get(key, {}).get('needs', []) if n != 'A0' and seats.get(n, {}).get('status') != 'done']
        if waiting:
            print('WARNING: the board does not say done for what you need: %s. Check ORDERS.md before you go on.' % ', '.join(waiting))
    print('--- where things stand ---')
    cmd_status()
    print('When a chunk is done: write %s, then run: python3 -I tools/genatlas.py finish %s (add the word done at the end)'
          % (UNSURE, key))
    return 0


def cmd_finish(key, done):
    cur = git('branch', '--show-current')
    if key in ('A0', 'INT'):
        if cur != LINE:
            raise SystemExit('%s finishes on %s; you are on %s' % (key, LINE, cur))
    elif cur in PROTECTED or not cur.startswith('%s%s-' % (SEAT_PREFIX, key)):
        raise SystemExit('finish runs on your own branch %s%s-...; you are on %s' % (SEAT_PREFIX, key, cur))
    fetch()
    allow = allow_of(key)
    buf = io.StringIO()
    with contextlib.redirect_stdout(buf):
        errors = gencheck.run()
    if errors:
        print(buf.getvalue())
        print('FIX THE ERRORS ABOVE, then run finish again.')
        return 1
    pre = prefix()
    base = {'A0': 'origin/' + BASE, 'INT': None}.get(key, 'origin/' + LINE)
    changed = changed_paths(base)
    patterns = [pre + a for a in allow] + [pre + 'duet/reports/%s-*.md' % key]
    bad = sorted(p for p in changed if p and not any(fnmatch.fnmatch(p, pat) for pat in patterns))
    if bad:
        print('NOT ALLOWED for seat %s (see ALLOW in its card):' % key)
        for p in bad:
            print('  ' + p)
        print('Undo those changes (git checkout -- PATH, or delete the new file), then run finish again.')
        return 1
    if not UNSURE.exists() or not UNSURE.read_text(encoding='utf-8').strip():
        print('Write %s first: one line per judgment you were least sure of (item | what you doubt | why), or the word none.' % UNSURE)
        return 1
    check_lines = buf.getvalue().strip().splitlines()
    check_tail = check_lines[-2:]
    warnings = [ln for ln in check_lines if ln.startswith('WARN')]
    status = io.StringIO()
    with contextlib.redirect_stdout(status):
        cmd_status()
    rep = d.ROOT / 'duet' / 'reports' / ('%s-%s.md' % (key, d.now().strftime('%Y%m%d-%H%M%S')))
    rep.parent.mkdir(parents=True, exist_ok=True)
    files = sorted(p for p in changed if p)
    shown = files if len(files) <= 80 else files[:80] + ['... and %d more' % (len(files) - 80)]
    doubts = UNSURE.read_text(encoding='utf-8').strip()
    rep.write_text('<!-- %s -->\n# Report: seat %s (%s)\n\nBranch `%s`, finished %s.\n\n## Check\n\n```\n%s\n```\n\n'
                   '## Where things stand\n\n```\n%s```\n\n## Files changed\n\n%s\n\n## Doubts\n\n%s\n' % (
                       d.stamp_text(1), key, 'done' if done else 'checkpoint', cur, d.now().strftime('%Y-%m-%d %H:%M CST'),
                       '\n'.join(warnings[:40] + check_tail), status.getvalue(), '\n'.join('- ' + p for p in shown) or '- none',
                       doubts), encoding='utf-8')
    paths = files + [pre + 'duet/reports/' + rep.name]
    git('add', '-A', '--', *paths)
    git('commit', '-q', '-m', 'finish %s: %s, %d files changed (duet/reports/%s)' % (key, 'done' if done else 'checkpoint', len(paths), rep.name))
    push(cur)
    UNSURE.unlink()
    print_lead_orders()
    print('FINISHED  seat %s (%s), branch %s, pushed at %s' % (key, 'done' if done else 'checkpoint', cur, git('rev-parse', '--short', 'HEAD')))
    print('CHECK     ' + check_tail[-1])
    print('REPORT    %sduet/reports/%s' % (pre, rep.name))
    if not done:
        print('NEXT      if the card is not fully done, run start %s again and carry on; when it is, finish %s done' % (key, key))
    return 0


# ------------------------------------------------------------------ INT: merge the finished branches into the line

CSV_PLACES = ('data/', 'referee/')


def merge_tables(base, ours, theirs):
    """Merge every keyed CSV that the other branch changed, row by row and by id. Returns a list of real conflicts."""
    pre = prefix()
    changed = git('diff', '--name-only', base, theirs).splitlines()
    conflicts = []
    for rel in changed:
        name = rel.rsplit('/', 1)[-1]
        if not (rel.startswith(pre) and rel[len(pre):].startswith(CSV_PLACES) and name in d.KEYS):
            continue
        versions = []
        for ref in (base, ours, theirs):
            code, out, _ = git('show', '%s:%s' % (ref, rel), ok=True)
            versions.append(d.parse_csv_text(out + '\n')[0] if code == 0 else [])
        keys = d.KEYS[name]
        b, o, t = ({tuple(r.get(k, '') for k in keys): r for r in v} for v in versions)
        out_rows = []
        for k in list(o) + [k for k in t if k not in o]:
            if o.get(k) == t.get(k):
                pick = o.get(k)
            elif o.get(k) == b.get(k):
                pick = t.get(k)
            elif t.get(k) == b.get(k):
                pick = o.get(k)
            else:
                conflicts.append('%s: two branches wrote the row %s differently' % (rel[len(pre):], ' '.join(k)))
                pick = o.get(k)
            if pick is not None:
                out_rows.append(pick)
        path = top() / rel
        header = d.HEADERS[name]
        d.save(path.name, header, out_rows, folder=path.parent)
        git('add', '--', rel)
    return conflicts


def set_seat_status(key, status):
    path = d.ROOT / 'ORDERS.md'
    text = path.read_text(encoding='utf-8')
    new = re.sub(r'^(\|\s*%s\s*\|(?:[^|\n]*\|){3})\s*\w+\s*\|' % re.escape(key), r'\1 %s |' % status, text, flags=re.M)
    if new != text:
        write_orders(new)


def write_orders(text):
    path = d.ROOT / 'ORDERS.md'
    n = d.current_version(path) + 1
    lines = text.splitlines()
    lines[0] = '<!-- %s -->' % d.stamp_text(n)
    path.write_text('\n'.join(lines) + '\n', encoding='utf-8')


def set_needs_fix(entries):
    text = (d.ROOT / 'ORDERS.md').read_text(encoding='utf-8')
    body = ''.join('- %s\n' % e for e in entries) or 'none\n'
    new = re.sub(r'(^## Needs fix\s*\n\n?)(.*?)(?=^## |\Z)', lambda m: m.group(1) + body + '\n', text, flags=re.M | re.S)
    if new != text:
        write_orders(new)


def cmd_merge():
    clean_or_stop('finish INT, or delete what you did not mean to keep (a build/ folder too)')
    fetch()
    if git('branch', '--show-current') != LINE:
        on_line()
    else:
        git('merge', '-q', '--ff-only', 'origin/' + LINE)
    branches = git('for-each-ref', '--sort=committerdate', '--format=%(refname:short)', 'refs/remotes/origin/%s*' % SEAT_PREFIX).split()
    merged, fixes, waiting = [], [], []
    for b in branches:
        m = re.match(r'^origin/%s(\w+?)-\d{8}-\d{4}$' % SEAT_PREFIX, b)
        if not m:
            continue
        key = m.group(1)
        if git('merge-base', '--is-ancestor', b, 'HEAD', ok=True)[0] == 0:
            continue
        subject = git('log', '-1', '--format=%s', b)
        fm = re.match(r'^finish %s: (done|checkpoint)?' % re.escape(key), subject)
        if not fm:
            waiting.append('%s (newest commit is not a finish)' % b)
            continue
        before = git('rev-parse', 'HEAD')
        base = git('merge-base', before, b)
        code, out, errtext = git('merge', '--no-ff', '--no-commit', b, ok=True)
        problems = merge_tables(base, before, b) if code in (0, 1) else [errtext[:200]]
        left = git('diff', '--name-only', '--diff-filter=U')
        if left:
            problems += ['conflict in ' + x for x in left.split()]
        if not problems:
            touched = git('diff', '--cached', '--name-only', before).splitlines()
            stems = sorted({pathlib.Path(x).stem for x in touched if x.startswith(prefix() + 'referee/') and x.endswith('.java')
                            and (top() / x).exists()})
            if stems:
                for s, (ok, _, line) in run_referees(stems).items():
                    if not ok:
                        problems.append('referee %s: %s' % (s, line))
            buf = io.StringIO()
            with contextlib.redirect_stdout(buf):
                n = gencheck.run()
            if n:
                problems += [ln for ln in buf.getvalue().splitlines() if ln.startswith('ERROR')][:5]
        if problems:
            git('add', '-A', '--', prefix() or '.')
            git('reset', '-q', '--hard', before)
            for p in problems[:5]:
                fixes.append('%s (%s): %s' % (key, b.replace('origin/', ''), p[:200]))
            print('NOT MERGED %s: %s' % (b, problems[0]))
            continue
        if exists('ORDERS.md'):
            set_seat_status(key, 'done' if fm.group(1) == 'done' else 'running')
        git('add', '-A', '--', prefix() or '.')
        git('commit', '-q', '-m', 'merge %s: %s' % (b.replace('origin/', ''), subject[:120]))
        push(LINE)
        merged.append(key)
        print('MERGED %s (%s) and pushed' % (b, 'done' if fm.group(1) == 'done' else 'checkpoint'))
    old = (d.ROOT / 'ORDERS.md').read_text(encoding='utf-8')
    for key in sorted({f.split(' ', 1)[0] for f in fixes}):
        set_seat_status(key, 'running')          # it has a branch, so it is not free; the same key is started again
    set_needs_fix(fixes)
    if (d.ROOT / 'ORDERS.md').read_text(encoding='utf-8') != old:
        git('add', '--', prefix() + 'ORDERS.md')
        git('commit', '-q', '-m', 'INT: needs fix (%d)' % len(fixes))
        push(LINE)
    print('merged %d branch(es), %d to fix, %d waiting for a finish' % (len(merged), len(fixes), len(waiting)))
    for w in waiting:
        print('  waiting: ' + w)
    return 1 if fixes else 0


# ------------------------------------------------------------------ main

def main(argv):
    if len(argv) < 2 or argv[1] in ('-h', '--help'):
        print(__doc__)
        return 0
    c, a = argv[1], argv[2:]
    if c == 'check':
        return 1 if gencheck.run() else 0
    if c == 'status':
        return cmd_status()
    if c == 'show' and a:
        return cmd_show(' '.join(a))
    if c == 'referee':
        return cmd_referee(a)
    if c == 'apply' and a:
        files = [x for x in a if x != '--lead']
        return genwalk.apply(d.DATA / 'walk-rounds' / pathlib.Path(files[0]).name, lead='--lead' in a)
    if c == 'start' and a:
        return cmd_start(a[0])
    if c == 'finish' and a:
        return cmd_finish(a[0], 'done' in a[1:])
    if c == 'merge':
        return cmd_merge()
    if c == 'gate' and a:
        import gengate
        return gengate.run(a)
    if c == 'build':
        tool = d.ROOT / 'tools' / 'genbuild.py'
        if not tool.exists():
            print('no edition builder yet: job E1 writes tools/genbuild.py')
            return 1
        return subprocess.run([sys.executable, '-I', str(tool)] + a, cwd=d.ROOT).returncode
    print(__doc__)
    return 2


if __name__ == '__main__':
    sys.exit(main(sys.argv))
