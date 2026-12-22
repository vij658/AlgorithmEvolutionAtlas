# V11 · 2026-12-22 13:28 CST
"""AWS Atlas command line. Run from inside aws-atlas-2.0 with: python3 -I tools/awsatlas.py COMMAND

  check            validate every data file (must print CHECK PASSED)
  status           counts by file and layer
  show ID          one axiom, fact, source, block, problem, design, drill, outage, exam task, rung (AR-NN) or architecture type (AF-NN)
  referee          compile referee/*.java, run the classes listed in referee/INDEX*.csv, write checks and status back
  apply FILE       apply a walk round from data/walk-rounds/ (blocks and placements); --lead allows REVISE and UNPLACE
  start KEY        begin a Duet job: makes your own branch and prints the job card
  finish KEY       end a Duet job: checks, scope-checks, writes the report, commits and pushes your own branch
"""
import contextlib
import fnmatch
import io
import pathlib
import re
import subprocess
import sys

sys.dont_write_bytecode = True          # keep the working tree clean: no __pycache__ for the job commands to trip over
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import awscheck  # noqa: E402
import awsdata as d  # noqa: E402
import awswalk  # noqa: E402

PROTECTED = {'main', 'atlas-2-0'}
BASE = 'atlas-2-0'


_TOP = []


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
    if p.returncode and not ok:
        raise SystemExit('git %s failed: %s' % (' '.join(args), (p.stderr or p.stdout).strip()))
    return p.stdout.strip() if not ok else (p.returncode, p.stdout.strip())


def rows(name):
    return d.load(name, optional=True) or []


def cmd_status():
    ax, facts, src = rows('axioms.csv'), rows('facts.csv'), rows('sources.csv')
    blocks, pl = rows('blocks.csv'), rows('placements.csv')
    lc, ds, dr, ou, ex = (rows(x) for x in ('problems-leetcode.csv', 'designs.csv', 'drills.csv', 'outages.csv', 'exam-tasks.csv'))
    placed = {r['problem_id'] for r in pl}

    def count(rs, key):
        out = {}
        for r in rs:
            out[r[key]] = out.get(r[key], 0) + 1
        return ', '.join('%s %d' % (k, v) for k, v in sorted(out.items())) or 'none'
    print('axioms      %d (%s)' % (len(ax), count(ax, 'status')))
    print('facts       %d (%s)' % (len(facts), count(facts, 'status')))
    print('sources     %d (read: %s)' % (len(src), count(src, 'checked')))
    print('blocks      %d (by layer: %s) (%s)' % (len(blocks), count(blocks, 'layer'), count(blocks, 'status')))
    print('placements  %d' % len(pl))
    print('leetcode    %d (premium %d, mechanism filled %d, placed %d)' % (
        len(lc), sum(r['premium'] == 'yes' for r in lc), sum(bool(r['mechanism']) for r in lc), sum(r['problem_id'] in placed for r in lc)))
    print('designs     %d (placed %d) (%s)' % (len(ds), sum(r['design_id'] in placed for r in ds), count(ds, 'status')))
    print('drills      %d' % len(dr))
    print('outages     %d (%s)' % (len(ou), count(ou, 'status')))
    print('exam tasks  %d (%s)' % (len(ex), count(ex, 'status')))
    rg, fm = rows('rungs.csv'), rows('families.csv')
    if rg or fm:
        on = {b for r in rg for b in d.split_list(r.get('adds'))}
        pg = len(list((d.ROOT / 'text').glob('rung-AR-*.md')))
        print('ladder      %d rungs (%s; pages %d; blocks placed %d of %d) | types %d (%s)' % (
            len(rg), count(rg, 'status'), pg, len(on), len(blocks), len(fm), count(fm, 'group')))


def cmd_referee():
    """Compile every class in referee/, run the ones listed in INDEX.csv (axioms), INDEX-blocks.csv (blocks) and INDEX-rungs.csv (rungs), write the real checks and status back."""
    import shutil
    import tempfile
    idx = rows('../referee/INDEX.csv')
    bidx = rows('../referee/INDEX-blocks.csv')
    ridx = rows('../referee/INDEX-rungs.csv')
    src = sorted((d.ROOT / 'referee').glob('*.java'))
    out = pathlib.Path(tempfile.mkdtemp(prefix='awsref-'))
    try:
        p = subprocess.run(['javac', '--release', '11', '-d', str(out)] + [str(s) for s in src], capture_output=True, text=True)
        if p.returncode:
            print('COMPILE FAILED\n' + p.stderr)
            return 1
        result = {}
        for c in sorted({r['class'] for r in idx + bidx + ridx}):
            r = subprocess.run(['java', '-cp', str(out), c], capture_output=True, text=True, timeout=300)
            line = (r.stdout.strip().splitlines() or [''])[0]
            m = re.match(r'OK (\S+) checks=(\d+)$', line)
            result[c] = ('ok', int(m.group(2))) if (r.returncode == 0 and m) else ('fail', 0)
            print('%-24s %s' % (c, line or (r.stderr.strip()[:200] or 'no output')))
    finally:
        shutil.rmtree(out, ignore_errors=True)
    before = {id(r): ((r.get('status') or ''), (r.get('checks') or '')) for r in idx + bidx + ridx}
    for r in idx + bidx + ridx:
        st, n = result[r['class']]
        r['status'], r['checks'] = st, str(n)
    # write an index back only when one of its values changed: a job that adds block referees must not rewrite the axiom index
    if any(before[id(r)] != (r['status'], r['checks']) for r in idx):
        d.save('INDEX.csv', ['axiom_id', 'class', 'checks', 'status'], idx, folder=d.ROOT / 'referee')
    if any(before[id(r)] != (r['status'], r['checks']) for r in bidx):
        d.save('INDEX-blocks.csv', ['block_id', 'class', 'checks', 'status'], bidx, folder=d.ROOT / 'referee')
    if any(before[id(r)] != (r['status'], r['checks']) for r in ridx):
        d.save('INDEX-rungs.csv', ['rung_id', 'class', 'checks', 'status'], ridx, folder=d.ROOT / 'referee')
    bad = [c for c, (st, _) in result.items() if st != 'ok']
    print('REFEREES: %d classes, %d failing' % (len(result), len(bad)))
    return 1 if bad else 0


def cmd_show(key):
    files = (('axioms.csv', 'axiom_id'), ('facts.csv', 'fact_id'), ('sources.csv', 'source_id'), ('blocks.csv', 'block_id'),
             ('problems-leetcode.csv', 'problem_id'), ('designs.csv', 'design_id'), ('drills.csv', 'drill_id'),
             ('outages.csv', 'outage_id'), ('exam-tasks.csv', 'task_id'), ('rungs.csv', 'rung_id'), ('families.csv', 'family_id'))
    key = key.strip()
    if key.isdigit():
        key = 'LC-%04d' % int(key)
    for fn, idc in files:
        for r in rows(fn):
            if r[idc] == key:
                print('[%s]' % fn)
                for k, v in r.items():
                    print('  %-12s %s' % (k + ':', v))
                if fn == 'rungs.csv':
                    bl = {b['block_id']: b for b in rows('blocks.csv')}
                    print('  its blocks (read each page: its Rule and Breaks-when lines):')
                    for b in d.split_list(r['adds']):
                        row = bl.get(b, {})
                        print('    %-26s layer %s  %s' % (b, str(row.get('layer', '?')).lstrip('L'), 'text/%s-%s.md' % (str(row.get('layer', '?')).lstrip('L'), b)))
                    fam = {f['family_id']: f for f in rows('families.csv')}
                    for f in d.split_list(r['family']):
                        print('    type %s  %s (%s)' % (f, fam.get(f, {}).get('name', '?'), fam.get(f, {}).get('group', '?')))
                    pg = d.ROOT / 'text' / ('rung-%s.md' % key)
                    print('  page:        ' + ('text/rung-%s.md exists' % key if pg.exists() else 'not written yet'))
                if fn == 'blocks.csv':
                    ax = awscheck.check_axioms_basic()
                    blocks = {b['block_id']: b for b in rows('blocks.csv')}
                    lev = awscheck.levels_of(blocks, ax)
                    print('  level:       %s (layer says %s)' % (lev.get(key), r['layer']))
                    print('  placed here: ' + (', '.join(p['problem_id'] for p in rows('placements.csv') if p['block_id'] == key) or 'none'))
                if idc in ('problem_id', 'design_id', 'drill_id', 'outage_id'):
                    print('  stands on:   ' + (', '.join(p['block_id'] for p in rows('placements.csv') if p['problem_id'] == key) or 'nothing yet'))
                return 0
    print('not found: ' + key)
    return 1


# ------------------------------------------------------------------ Duet jobs
def card(key):
    p = d.ROOT / 'duet' / 'jobs' / (key + '.md')
    if not p.exists():
        raise SystemExit('no job card duet/jobs/%s.md; jobs: %s' % (key, ', '.join(sorted(x.stem for x in (d.ROOT / 'duet' / 'jobs').glob('*.md')))))
    text = p.read_text(encoding='utf-8')
    m = re.search(r'^ALLOW:\s*(.+)$', text, re.M)
    return text, (m.group(1).split() if m else [])


def changed_paths():
    """Every path changed on this branch since it left origin/atlas-2-0, plus anything changed or new in the working tree.
    Paths are relative to the repository root. NUL-separated output, so nothing is trimmed or quoted."""
    out = set()
    p = subprocess.run(['git', 'diff', '--name-only', '-z', 'origin/%s...HEAD' % BASE], cwd=top(), capture_output=True, text=True)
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


def prefix():
    rel = d.ROOT.resolve().relative_to(top().resolve())
    return '' if str(rel) == '.' else str(rel) + '/'


def cmd_start(key):
    text, allow = card(key)
    if git('status', '--porcelain'):
        raise SystemExit('the working tree is not clean; commit or stash first')
    git('fetch', 'origin')
    cur = git('branch', '--show-current')
    if cur.startswith('duet-aws-%s-' % key):
        print('You are already on your branch: ' + cur)
    else:
        base = 'origin/' + BASE
        mine = sorted(b.strip() for b in git('branch', '-r', '--list', 'origin/duet-aws-%s-*' % key).splitlines())
        unfolded = [b for b in mine if git('merge-base', '--is-ancestor', b, 'origin/' + BASE, ok=True)[0] != 0]
        if unfolded:
            base = unfolded[-1]
        name = 'duet-aws-%s-%s' % (key, d.now().strftime('%Y%m%d-%H%M'))
        git('checkout', '-b', name, base)
        print('Made your branch %s from %s' % (name, base))
        stale = pathlib.Path('/tmp/unsure.txt')
        if stale.exists():
            stale.unlink()
            print('Removed an old /tmp/unsure.txt; write a new one for this job.')
    print()
    print(text)
    print('--- where things stand ---')
    cmd_status()
    print('When the work is done: write /tmp/unsure.txt, then run: python3 -I tools/awsatlas.py finish %s' % key)
    return 0


def cmd_finish(key):
    text, allow = card(key)
    cur = git('branch', '--show-current')
    if cur in PROTECTED or not cur.startswith('duet-aws-%s-' % key):
        raise SystemExit('finish runs on your own branch duet-aws-%s-...; you are on %s' % (key, cur))
    if awscheck.run():
        print('FIX THE ERRORS ABOVE, then run finish again.')
        return 1
    pre = prefix()
    changed = changed_paths()
    patterns = [pre + a for a in allow] + [pre + 'duet/reports/%s-*.md' % key]
    bad = sorted(p for p in changed if p and not any(fnmatch.fnmatch(p, pat) for pat in patterns))
    if bad:
        print('NOT ALLOWED for job %s (see ALLOW in its card):' % key)
        for p in bad:
            print('  ' + p)
        print('Undo those changes (git checkout -- PATH, or delete the new file), then run finish again.')
        return 1
    unsure = pathlib.Path('/tmp/unsure.txt')
    if not unsure.exists():
        print('Write /tmp/unsure.txt first: one line per judgment you were least sure of (item | what you doubt | why), or the word none.')
        return 1
    buf = io.StringIO()
    with contextlib.redirect_stdout(buf):
        cmd_status()
    stamp = d.now().strftime('%Y%m%d-%H%M%S')
    rep = d.ROOT / 'duet' / 'reports' / ('%s-%s.md' % (key, stamp))
    rep.write_text('<!-- %s -->\n# Report: job %s\n\nBranch `%s`, finished %s.\n\n## Where things stand\n\n```\n%s```\n\n## Doubts\n\n%s\n' % (
        d.stamp_text(1), key, cur, d.now().strftime('%Y-%m-%d %H:%M CST'), buf.getvalue(), unsure.read_text(encoding='utf-8').strip()), encoding='utf-8')
    paths = sorted(p for p in changed if p) + [pre + 'duet/reports/' + rep.name]
    git('add', '--', *paths)
    git('commit', '-m', 'AWS Atlas job %s: %d files changed (see duet/reports/%s)' % (key, len(paths), rep.name))
    git('push', 'origin', 'HEAD:refs/heads/%s' % cur)
    unsure.unlink()
    print('FINISHED  job %s, branch %s, pushed' % (key, cur))
    print('CHECK     CHECK PASSED')
    print('REPORT    %sduet/reports/%s' % (pre, rep.name))
    print('NEXT      if the job card is not fully done, run start %s again and carry on; if it is, follow the standing orders in AGENTS.md' % key)
    return 0


def main(argv):
    if len(argv) < 2 or argv[1] in ('-h', '--help'):
        print(__doc__)
        return 0
    c, a = argv[1], argv[2:]
    if c == 'check':
        return 1 if awscheck.run() else 0
    if c == 'status':
        cmd_status()
        return 0
    if c == 'referee':
        return cmd_referee()
    if c == 'show' and a:
        return cmd_show(a[0])
    if c == 'apply' and a:
        return awswalk.apply(d.DATA / 'walk-rounds' / pathlib.Path(a[0]).name, lead='--lead' in a)
    if c == 'start' and a:
        return cmd_start(a[0])
    if c == 'finish' and a:
        return cmd_finish(a[0])
    print(__doc__)
    return 2


if __name__ == '__main__':
    sys.exit(main(sys.argv))
