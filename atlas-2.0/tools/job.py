#!/usr/bin/env python3
"""job.py: the one tool a Duet task runs. It prints the job, shows the same status block every round, and does the
end-of-job work (checks, report, commit, push of the job's own branch), so the session only has to judge.

  python3 -I tools/job.py start KEY [--n N]    begin job KEY: make its branch, print the task and the rules, then round 1
  python3 -I tools/job.py now                  start the next round: prints NOW / DONE / LEFT / NEXT, then the work to do
  python3 -I tools/job.py done IDEA            (card jobs) check the card just written, and log it
  python3 -I tools/job.py usage "TEXT"         note a reading of Settings > Usage (optional)
  python3 -I tools/job.py finish [KEY]         checks, report, commit, push the job's own branch, print the final block

KEY is 0, 1, 2-passA, 2-passB, 2-merge, 3, 4, 5 or 6. A job is a card in duet/jobs/. What a job may write is the list in
tools/check_job.py, the same list that decides whether the branch may be folded in: there is one list, not two.

The code counts and decides; the session judges. Every number in the status block and in the report is computed from
the data, never written by the session. Nothing here ever pushes main or atlas-2-0, and nothing is ever forced.
"""
import argparse
import collections
import contextlib
import datetime
import hashlib
import io
import json
import os
import pathlib
import re
import shutil
import subprocess
import sys
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import atlas  # noqa: E402
import check_job  # noqa: E402

ROOT = HERE.parent
REPO_URL = 'https://github.com/vij658/AlgorithmEvolutionAtlas'
BASE = 'atlas-2-0'
PROTECTED = {'main', BASE}
REPEAT = {'5', '6'}            # these run many times, so each run gets its own branch name
KEYS = sorted(check_job.ALLOWED)
KEY_RE = '|'.join(sorted(KEYS, key=len, reverse=True))
WORKS = {'links', 'placements', 'skeleton', 'disputed', 'card', 'verify', 'probe'}
UNITS = {'round', 'card', 'check'}
STUCK_AFTER = 2                # the third call in a row that sees no change in the data stops the job
MAX_UNSURE_CELL = 220
CARD_KEYS = ['key', 'name', 'title', 'unit', 'size', 'work', 'stage', 'tests', 'unsure', 'step', 'next']


class Stop(Exception):
    def __init__(self, msg, code=1):
        super().__init__(msg)
        self.code = code


# ---------------------------------------------------------------- git and files

_TREE = None


def git(*args, top=False, ok=False, timeout=120):
    where = tree()[0] if top else ROOT
    try:
        p = subprocess.run(['git', '-C', str(where), *args], capture_output=True, text=True, timeout=timeout)
    except subprocess.TimeoutExpired:
        if ok:
            return ''
        raise Stop('git ' + ' '.join(args) + ' timed out')
    if p.returncode and not ok:
        raise Stop('git ' + ' '.join(args) + ' failed: ' + (p.stderr.strip() or p.stdout.strip())[:300])
    return p.stdout


def tree():
    """(top of the repository, this folder relative to it: 'atlas-2.0/', or '' when the Atlas is the whole repository)."""
    global _TREE
    if _TREE is None:
        try:
            _TREE = check_job.layout(ROOT)
        except SystemExit:
            raise Stop('This folder is not inside a git repository. Open the repository from GitHub first.')
    return _TREE


def current_branch():
    return git('rev-parse', '--abbrev-ref', 'HEAD').strip()


def parse_branch(name):
    m = re.fullmatch(rf'duet-job-({KEY_RE})((?:-[A-Za-z0-9]+)*)', name)
    return (m.group(1), m.group(2)) if m else None


def changed_files():
    """[(xy, path)] for everything the working tree changed, paths relative to the top of the repository."""
    raw = git('status', '--porcelain=v1', '-z', '--untracked-files=all', top=True)
    parts = [x for x in raw.split('\0') if x]
    out, i = [], 0
    while i < len(parts):
        xy, path = parts[i][:2], parts[i][3:]
        if xy[0] in 'RC':
            i += 1
        out.append((xy, path))
        i += 1
    return out


def blob_url(branch, rel):
    return f'{REPO_URL}/blob/{branch}/{tree()[1]}{rel}'


def compare_url(branch):
    return f'{REPO_URL}/compare/{BASE}...{branch}'


def run_atlas(*argv):
    """Run an atlas.py command in this process, exactly as the command line would; returns (exit code, its output)."""
    buf, rc = io.StringIO(), 0
    with contextlib.redirect_stdout(buf), contextlib.redirect_stderr(buf):
        try:
            rc = atlas.main(['--root', str(ROOT), *argv]) or 0
        except SystemExit as e:
            rc = e.code if isinstance(e.code, int) else (1 if e.code else 0)
    return rc, buf.getvalue()


def run_py(*cmd):
    p = subprocess.run([sys.executable, '-I', '-B', *cmd], cwd=ROOT, capture_output=True, text=True, timeout=1800)
    return p.returncode, (p.stdout + p.stderr).strip()


def last_line(text):
    lines = [x for x in text.strip().splitlines() if x.strip()]
    return lines[-1] if lines else ''


# ---------------------------------------------------------------- cards and templates

def load_card(key):
    if key not in check_job.ALLOWED:
        raise Stop(f'There is no job {key}. The jobs are: {", ".join(KEYS)}.')
    p = ROOT / 'duet' / 'jobs' / f'{key}.md'
    if not p.exists():
        raise Stop(f'duet/jobs/{key}.md is missing.')
    m = re.match(r'---\n(.*?)\n---\n(.*)\Z', p.read_text(encoding='utf8'), re.S)
    if not m:
        raise Stop(f'duet/jobs/{key}.md has no front matter.')
    card = {}
    for ln in m.group(1).splitlines():
        if ':' in ln:
            k, v = ln.split(':', 1)
            card[k.strip()] = v.strip()
    card['body'] = m.group(2).strip()
    return card


def num(card, k, default=0):
    try:
        return int(card.get(k, default) or default)
    except ValueError:
        return default


def fill(text, **kw):
    """Replace {name} for the names given, and leave every other brace alone."""
    return re.sub(r'\{(\w+)\}', lambda m: str(kw[m.group(1)]) if m.group(1) in kw else m.group(0), text)


def template(name):
    return (ROOT / 'duet' / 'templates' / name).read_text(encoding='utf8').strip()


def allowed_text(key):
    return ', '.join(f'`{x}`' for x in check_job.ALLOWED[key] + [check_job.REPORT.format(key=key)])


def board():
    """(the board text, the set of held job keys). The lead keeps the board between two marker lines in AGENTS.md."""
    p = ROOT / 'AGENTS.md'
    if not p.exists():
        return '', set()
    m = re.search(r'<!-- BOARD -->\n(.*?)\n<!-- /BOARD -->', p.read_text(encoding='utf8'), re.S)
    if not m:
        return '', set()
    hold = set()
    for ln in m.group(1).splitlines():
        if ln.startswith('HOLD:'):
            hold = set(ln[5:].split())
    return m.group(1).strip(), hold


# ---------------------------------------------------------------- state: what the job looked like when it started

def state_path(branch):
    return pathlib.Path(os.environ.get('ATLAS_JOB_STATE') or tempfile.gettempdir()) / f'atlas-job-{branch}.json'


def load_state(branch):
    p = state_path(branch)
    try:
        return json.loads(p.read_text(encoding='utf8')) if p.exists() else None
    except ValueError:
        return None


def save_state(branch, st):
    p = state_path(branch)
    tmp = p.with_name(p.name + '.tmp')
    tmp.write_text(json.dumps(st), encoding='utf8')
    os.replace(tmp, p)


def snapshot(root, ctx=None):
    """Everything the status block and the report count, as plain lists and numbers, so two snapshots can be subtracted."""
    ctx = ctx or atlas.Ctx(root)
    ideas = ctx.ideas
    live = [i for i, r in ideas.items() if not r['merged_into']]
    sk = ctx.done('skeleton')
    prop = {}
    for name in ('passA', 'passB', 'disputed'):
        rs = atlas.rows(root, f'data/proposals/needs-{name}.csv')
        prop[name] = len(rs)
        if name != 'disputed':
            prop[name + '_none'] = sum(1 for r in rs if not r['needs'])
    cards = {}
    cdir = pathlib.Path(root) / 'data' / 'ideas'
    for f in sorted(cdir.glob('I-*.md')) if cdir.exists() else []:
        fm, _, _ = atlas.read_card(f)
        cards[f.stem] = (fm or {}).get('status', '?')
    return {
        'ledger': len(ctx.ledger),
        'links': sorted(f"{atlas.canon(ideas, l['idea_id'])}|{l['dim']}|{l['item_id']}" for l in ctx.links if l['match'] != 'seed'),
        'nones': sorted(f"{n['dim']}|{n['item_id']}" for n in ctx.nones),
        'place': sorted(f"{p['problem_id']}|{atlas.canon(ideas, p['idea_id'])}|{p['delta']}|{p['confidence']}" for p in ctx.place),
        'merged': sorted(i for i, r in ideas.items() if r['merged_into']),
        'sk': sorted(sk),
        'foundations': sorted(i for i in live if i in sk and not ideas[i]['needs']),
        'prop': prop,
        'cards': cards,
        'totals': {'ideas': len(live), 'merged': len(ideas) - len(live), 'parents': sum(1 for i in live if i in sk),
                   'links': len(ctx.links), 'placed': len(ctx.place),
                   'cards': len(cards), 'verified': sum(1 for s in cards.values() if s == 'verified')},
    }


def fingerprint(snap):
    keys = ('ledger', 'links', 'nones', 'place', 'merged', 'sk', 'prop', 'cards')
    return hashlib.sha256(json.dumps({k: snap[k] for k in keys}, sort_keys=True).encode('utf8')).hexdigest()[:12]


def delta(b, a, ledger_rows):
    d = {}
    new_links = sorted(set(a['links']) - set(b['links']))
    d['links'] = len(new_links)
    d['links_by_dim'] = collections.Counter(x.split('|')[1] for x in new_links)
    d['links_ideas'] = sorted({x.split('|')[0] for x in new_links})
    d['nones'] = collections.Counter(x.split('|')[0] for x in set(a['nones']) - set(b['nones']))
    d['merges'] = sorted(set(a['merged']) - set(b['merged']))
    new_place = sorted(set(a['place']) - set(b['place']))
    d['placed'] = len(new_place)
    d['placed_by_delta'] = collections.Counter(x.split('|')[2] for x in new_place)
    d['placed_by_conf'] = collections.Counter(x.split('|')[3] for x in new_place)
    d['placed_ideas'] = sorted({x.split('|')[1] for x in new_place})
    d['dropped'] = len(set(b['place']) - set(a['place']))
    d['sk'] = sorted(set(a['sk']) - set(b['sk']))
    d['foundations'] = sorted(set(a['foundations']) - set(b['foundations']))
    d['prop'] = {k: a['prop'].get(k, 0) - b['prop'].get(k, 0) for k in a['prop']}
    for stage, res, name in (('card', 'ok', 'card_ok'), ('card', 'fail', 'card_fail'), ('verify', 'ok', 'verify_ok'), ('verify', 'fail', 'verify_fail')):
        seen = []
        for r in ledger_rows:
            if r['stage'] == stage and r['result'] == res and r['idea_id'] not in seen:
                seen.append(r['idea_id'])
        d[name] = seen
    d['card_rows'] = [r['result'] for r in ledger_rows if r['stage'] == 'card' and r['result'] in ('ok', 'fail')]
    d['cards_new'] = sorted(set(a['cards']) - set(b['cards']))
    d['cards_changed'] = sorted(i for i in a['cards'] if i in b['cards'] and a['cards'][i] != b['cards'][i])
    return d


def measure(ctx, st):
    after = snapshot(ROOT, ctx)
    return after, delta(st['before'], after, ctx.ledger[st['before']['ledger']:])


def rebuild_state(branch, key, card, size=None):
    """The state file is gone (a new shell, a cleaned temp folder). The baseline is the branch point: what the work started from."""
    top, prefix = tree()
    base = ''
    for ref in (f'origin/{BASE}', BASE):
        base = git('merge-base', 'HEAD', ref, ok=True).strip()
        if base:
            break
    base = base or git('rev-parse', 'HEAD').strip()
    with tempfile.TemporaryDirectory(prefix='job-base-') as td:
        check_job.unpack(top, base, td, prefix)
        before = snapshot(pathlib.Path(td) / prefix)
    st = new_state(branch, key, card, size or num(card, 'size', 1), base, before)
    st['note'] = 'rebuilt: the counters start from the branch point'
    save_state(branch, st)
    return st


def new_state(branch, key, card, size, base_sha, before):
    return {'key': key, 'branch': branch, 'size': size, 'base_sha': base_sha, 'before': before, 'started': datetime.datetime.now().isoformat(timespec='seconds'),
            'round': 0, 'same': 0, 'fp': None, 'served': {}, 'current': None, 'tries': {}, 'index_shown': False, 'usage': [], 'setup': ''}


def active(key=None):
    """The job this shell is in, from the branch it is on."""
    branch = current_branch()
    parsed = parse_branch(branch)
    if not parsed:
        raise Stop(f'You are on {branch}, not on a job branch. Run: python3 -I tools/job.py start KEY')
    k = parsed[0]
    if key and key != k:
        raise Stop(f'This branch is for job {k}, not job {key}.')
    card = load_card(k)
    st = load_state(branch) or rebuild_state(branch, k, card)
    return branch, k, card, st


# ---------------------------------------------------------------- the status block and the work of each round

def fmt(c):
    return ', '.join(f'{k} {v}' for k, v in sorted(c.items()))


def done_text(card, d):
    w = card.get('work')
    aside = sum(d['nones'].values())
    if w == 'links':
        return f"links +{d['links']}" + (f" ({fmt(d['links_by_dim'])})" if d['links'] else '') + f" · set aside +{aside} · merged +{len(d['merges'])}"
    if w == 'placements':
        return (f"placed +{d['placed']}" + (f" ({fmt(d['placed_by_delta'])}; {fmt(d['placed_by_conf'])})" if d['placed'] else '')
                + f" · set aside +{aside} · taken back {d['dropped']}")
    if w == 'skeleton':
        p = card.get('proposal', '')
        return f"proposed +{d['prop'].get(p, 0)} ideas ({d['prop'].get(p + '_none', 0)} with no parents)"
    if w == 'disputed':
        return f"settled +{len(d['sk'])} ideas ({len(d['foundations'])} with no parents)"
    if w == 'card':
        return f"cards ok +{len(d['card_ok'])} · failed +{len(d['card_fail'])}"
    if w == 'verify':
        return f"checked +{len(d['verify_ok']) + len(d['verify_fail'])} (ok {len(d['verify_ok'])}, failed {len(d['verify_fail'])})"
    return 'checks only; nothing to judge'


def units_done(card, d):
    if card.get('unit') == 'card':
        return len(d['card_ok']) + len(d['card_fail'])
    if card.get('unit') == 'check':
        return len(d['verify_ok']) + len(d['verify_fail'])
    return 0


def block(card, key, branch, label, d, left, step, stop=None):
    lines = [f"NOW   job {key} {card.get('name', '')} · {label} · branch {branch}",
             f'DONE  {done_text(card, d)}',
             f'LEFT  {left}']
    lines.append(f'STOP  {stop} Now run: python3 -I tools/job.py finish {key}' if stop else f'NEXT  {step}')
    return '\n'.join(lines)


def disputed_rows(ctx):
    sk = ctx.done('skeleton')
    return [r for r in atlas.rows(ROOT, 'data/proposals/needs-disputed.csv')
            if r['idea_id'] in ctx.ideas and not ctx.ideas[r['idea_id']]['merged_into'] and r['idea_id'] not in sk]


def named(ctx, ids):
    out = []
    for p in atlas.split(ids):
        q = ctx.ideas.get(atlas.canon(ctx.ideas, p))
        out.append(f"{p} {q['name']}" if q else p)
    return '; '.join(out) or 'none'


def work_round(ctx, card, st, d):
    """(left text, the work of this round or None when nothing is left). Round-based jobs."""
    w = card['work']
    batch = num(card, 'batch', 15)
    if w in ('links', 'placements'):
        dims = card['dims'].split()
        left = {x: len(atlas.open_items(ctx, x)) for x in dims}
        text = ' · '.join(f'{x} {n} open' for x, n in left.items()) if w == 'links' else f"{left[dims[0]]} problems open"
        dim = next((x for x in dims if left[x]), None)
        if not dim:
            return text, None
        rc, out = run_atlas('candidates', dim, '--size', str(batch))
        return text, out.strip()
    if w == 'skeleton':
        q = atlas.queue(ctx, 'skeleton', card['proposal'])
        left = f"{len(q['ids'])} ideas still to propose"
        if not q['ids']:
            return left, None
        parts = []
        if not st['index_shown']:
            st['index_shown'] = True
            parts.append('INDEX (every idea; choose parents from it, any category)\n' + run_atlas('index')[1].strip())
        parts.append(run_atlas('next', 'skeleton', '-n', str(batch), '--proposal', card['proposal'])[1].strip())
        return left, '\n\n'.join(parts)
    if w == 'disputed':
        rows = disputed_rows(ctx)
        left = f'{len(rows)} disputed ideas left'
        if not rows:
            return left, None
        out = []
        for r in rows[:batch]:
            out.append(f"{r['idea_id']} {ctx.ideas[r['idea_id']]['name']}\n  A: {named(ctx, r['a_needs'])} | glue: {r['a_glue'] or '-'}\n  B: {named(ctx, r['b_needs'])} | glue: {r['b_glue'] or '-'}")
        return left, 'DISPUTED (decide each one: use A, use B, combine, or choose other parents)\n' + '\n'.join(out)
    if w == 'probe':
        return 'nothing', 'Nothing to judge in this job. It checks that you can run the tools, write a file, commit and push your own branch.'
    raise Stop(f'Job card {card.get("key")} names an unknown kind of work: {w}')


def serve_card(ctx, card, st, d):
    """The one idea this call is about: a card to fix, a card to redo, or a new card. The same idea is served again until it is logged."""
    done_ids = set(d['card_ok']) | set(d['card_fail']) | set(d['verify_ok']) | set(d['verify_fail'])
    cur = st.get('current')
    if cur and cur['idea'] not in done_ids and cur['idea'] in ctx.ideas:
        return cur['idea'], cur['kind']
    served = st['served']
    count = collections.Counter(served.values())
    pick = None
    if card['work'] == 'card':
        fix = [i for i in atlas.queue(ctx, 'fix')['ids'] if i not in done_ids]
        if fix and count['fix'] < num(card, 'fix'):
            pick = (fix[0], 'fix')
        else:
            redo = [i for i in atlas.queue(ctx, 'redo')['ids'] if i not in done_ids]
            if redo and count['redo'] < num(card, 'redo'):
                pick = (redo[0], 'redo')
            else:
                after = num(card, 'multi_after', 0)
                if after and count['new'] >= after:
                    pool = [i for i in atlas.queue(ctx, 'card', any_parents=True)['ids'] if len(atlas.split(ctx.ideas[i]['needs'])) >= 2]
                else:
                    pool = atlas.queue(ctx, 'card')['ids']
                pool = [i for i in pool if i not in done_ids and i not in served]
                if pool:
                    pick = (pool[0], 'new')
    else:
        pool = [i for i in atlas.queue(ctx, 'verify')['ids'] if i not in done_ids]
        if pool:
            pick = (pool[0], 'check')
    if pick:
        served[pick[0]] = pick[1]
        st['current'] = {'idea': pick[0], 'kind': pick[1]}
    return pick


def card_left(ctx, card):
    if card['work'] == 'card':
        return (f"{len(atlas.queue(ctx, 'card')['ids'])} ideas ready for a card · {len(atlas.queue(ctx, 'fix')['ids'])} to fix · "
                f"{len(atlas.queue(ctx, 'redo')['ids'])} to redo")
    q = atlas.queue(ctx, 'verify')
    return f"{len(q['ids'])} drafts to check · {len(q['old'])} out of date (they wait for a redo) · {len(atlas.queue(ctx, 'fix')['ids'])} waiting for a fix"


def task_text(ctx, card, idea, kind):
    r = ctx.ideas[idea]
    path = f'data/ideas/{idea}.md'
    pack = atlas.build_pack(ctx, idea)[0]
    parts = []
    if card['work'] == 'verify':
        parts.append(f"TASK  check {idea} {r['name']}. Its card and its pack follow. Finish with: python3 -I tools/atlas.py verify {idea} ok   or   ... verify {idea} fail --note \"the first thing wrong\"")
        p = ctx.card_path(idea)
        parts.append(f'CARD {path}\n' + (p.read_text(encoding='utf8').strip() if p.exists() else '(missing)'))
        parts.append(pack)
        return '\n\n'.join(parts)
    parts.append(f"TASK  {kind} card: write {path} for {idea} {r['name']}. Then run: python3 -I tools/job.py done {idea}")
    if kind == 'fix':
        why = atlas.queue(ctx, 'fix')['note'].get(idea, '')
        parts.append('WHY IT FAILED ITS CHECK: ' + why)
    if kind in ('fix', 'redo'):
        p = ctx.card_path(idea)
        parts.append(f'CURRENT CARD ({"it failed its check" if kind == "fix" else "its inputs changed, so it is out of date"}). Rewrite it against the pack below: set status: draft and the new pack_hash.\n'
                     + (p.read_text(encoding='utf8').strip() if p.exists() else ''))
    parts.append(pack)
    return '\n\n'.join(parts)


def show_now(branch, key, card, st, first=False):
    """Print the status block and the work of this round. Returns 0."""
    ctx = atlas.Ctx(ROOT)
    after, d = measure(ctx, st)
    fp = fingerprint(after)
    if st['fp'] is None:
        st['round'], st['same'] = max(st['round'], 0) + 1, 0
    elif fp != st['fp']:
        st['round'], st['same'] = st['round'] + 1, 0
    else:
        st['same'] += 1
    st['fp'] = fp
    size, unit = st['size'], card.get('unit', 'round')
    stop, items, label, step = None, None, '', card.get('step', '')
    cardlike = card.get('work') in ('card', 'verify')
    if cardlike:
        left = card_left(ctx, card)
        n = units_done(card, d)
        if unit and n >= size:
            stop = f'{n} of {size} {unit}s done.'
        elif len(d['card_rows']) >= 3 and set(d['card_rows'][-3:]) == {'fail'}:
            stop = 'Three cards in a row failed their check: a rule is unclear. Say which in /tmp/unsure.txt instead of working around it.'
        elif st['same'] >= STUCK_AFTER:
            stop = 'Nothing changed in the last three calls, so you are stuck. Say what blocked you in /tmp/unsure.txt.'
        else:
            pick = serve_card(ctx, card, st, d)
            if not pick:
                stop = 'Nothing is left for this job.'
            else:
                idea, kind = pick
                label = f'{unit} {n + 1} of {size}' + (f' ({kind})' if kind != 'check' else '')
                step = fill(step, idea=idea)
                items = task_text(ctx, card, idea, kind)
        if stop:
            label = f'{min(n, size)} of {size} {unit}s done'
    else:
        left, items = work_round(ctx, card, st, d)
        if st['round'] > size:
            stop = f'{size} rounds done.'
        elif items is None:
            stop = 'Nothing is left for this job.'
        elif st['same'] >= STUCK_AFTER:
            stop = 'Nothing changed in the last three calls, so you are stuck. Say what blocked you in /tmp/unsure.txt.'
        label = f"round {st['round']} of {size}" if not stop else f"{min(max(st['round'] - 1, 0), size)} of {size} rounds done"
    save_state(branch, st)
    print(block(card, key, branch, label, d, left, step, stop))
    if items and not stop:
        print('\n' + items)
    return 0


# ---------------------------------------------------------------- start

def taken_names():
    names = set(git('for-each-ref', '--format=%(refname:short)', 'refs/heads', ok=True).split())
    for ln in git('ls-remote', '--heads', 'origin', ok=True, timeout=60).splitlines():
        if 'refs/heads/' in ln:
            names.add(ln.split('refs/heads/', 1)[1])
    return names


def pick_branch(key):
    name = f'duet-job-{key}'
    if key in REPEAT:
        name += datetime.datetime.now().strftime('-%Y%m%d-%H%M')
    taken, base, n = taken_names(), name, 1
    while name in taken:
        n += 1
        name = f'{base}-r{n}'
    return name


def cmd_start(a):
    key = a.key
    card = load_card(key)
    cur = current_branch()
    parsed = parse_branch(cur)
    if parsed and parsed[0] == key and load_state(cur):
        print(f'Job {key} is already running on {cur}. Continuing.\n')
        return show_now(cur, key, card, load_state(cur))
    if cur != BASE:
        raise Stop(f'Start from the {BASE} branch. You are on {cur}. Run: git checkout {BASE}   and then start again.')
    board_text, hold = board()
    if key in hold or 'all' in hold:
        raise Stop(f'Job {key} is on hold by the lead. Do not start it. Read the board in AGENTS.md (section 0), do no work for this job, '
                   f'and tell the owner: "job {key} is on hold". The lead will release it.')
    dirty = changed_files()
    if dirty:
        raise Stop('The working tree is not clean (' + ', '.join(p for _, p in dirty[:4]) + '). Start from a clean checkout of ' + BASE + '.')
    if card['work'] == 'disputed':
        for n in ('passA', 'passB'):
            if not (ROOT / f'data/proposals/needs-{n}.csv').exists():
                raise Stop(f'data/proposals/needs-{n}.csv is not on {BASE} yet. Both passes must be folded in before the merge job.')
    size = a.n or num(card, 'size', 1)
    ctx = atlas.Ctx(ROOT)
    before = snapshot(ROOT, ctx)
    branch = pick_branch(key)
    git('checkout', '-q', '-b', branch)
    base_sha = git('rev-parse', 'HEAD').strip()
    st = new_state(branch, key, card, size, base_sha, before)
    setup = ''
    if card['work'] == 'disputed':
        rc, setup = run_atlas('needs', '--merge', 'passA', 'passB')
        st['setup'] = setup.strip()
        if rc:
            save_state(branch, st)
            raise Stop('The merge of the two passes failed:\n' + setup.strip())
    save_state(branch, st)
    body = fill(card['body'], key=key, branch=branch, n=size, allowed=allowed_text(key), proposal=card.get('proposal', ''),
                batch=num(card, 'batch', 0), finish=f'python3 -I tools/job.py finish {key}')
    print(f"JOB {key} · {card['title']}")
    print(f'Branch {branch}, made from {BASE} at {base_sha[:7]}. You may change only: {allowed_text(key)}\n')
    if board_text:
        print('BOARD (the lead\'s orders; they come before anything below)\n' + board_text + '\n')
    print(body + '\n')
    for rel in card.get('show', '').split():
        p = ROOT / rel
        if p.exists():
            print(f'--- {rel} ---\n{p.read_text(encoding="utf8").strip()}\n')
    print(template('rules.md') + '\n')
    if setup.strip():
        print('DONE BY CODE, before round 1:\n' + setup.strip() + '\n')
    return show_now(branch, key, card, st, first=True)


# ---------------------------------------------------------------- now, done, usage

def cmd_now(a):
    branch, key, card, st = active(a.key)
    return show_now(branch, key, card, st)


def cmd_done(a):
    branch, key, card, st = active(a.key)
    if card.get('work') != 'card':
        raise Stop('done is for the jobs that write cards (4 and 5). In job 6 use: python3 -I tools/atlas.py verify IDEA ok|fail --note "..."')
    iid = a.idea
    if not re.fullmatch(r'I-[A-Za-z0-9]+', iid):
        raise Stop(f'{iid} is not an idea id (it looks like I-A0149).')
    path = ROOT / 'data' / 'ideas' / f'{iid}.md'
    if not path.exists():
        raise Stop(f'There is no card yet at data/ideas/{iid}.md. Write it first.')
    rc, out = run_atlas('gate', str(path))
    errs = [x for x in out.splitlines() if x.startswith('ERROR')]
    warns = [x for x in out.splitlines() if x.startswith('warning')]
    if rc == 0:
        run_atlas('log', iid, 'card', 'ok')
        st['current'] = None
        st['tries'].pop(iid, None)
        save_state(branch, st)
        print(f'{iid} card ok. Nothing else to do for it.' + (f' ({len(warns)} warning(s): ' + '; '.join(w[9:130] for w in warns[:2]) + ')' if warns else ''))
        print('Next: python3 -I tools/job.py now')
        return 0
    tries = st['tries'].get(iid, 0) + 1
    st['tries'][iid] = tries
    if tries >= 3:
        run_atlas('log', iid, 'card', 'fail', '--note', (errs[0] if errs else 'gate failed')[7:200])
        # the broken file must not stay in the repository: keep a copy in /tmp, then put back what was committed (or remove a new file)
        keep = pathlib.Path(tempfile.gettempdir()) / 'failed-cards'
        keep.mkdir(exist_ok=True)
        shutil.copy(path, keep / f'{iid}.md')
        rel = str(path.relative_to(ROOT))
        if subprocess.run(['git', '-C', str(ROOT), 'ls-files', '--error-unmatch', '--', rel], capture_output=True).returncode == 0:
            git('checkout', '--', rel)
        else:
            path.unlink()
        st['current'] = None
        st['tries'].pop(iid, None)
        save_state(branch, st)
        print(f'{iid} failed the gate three times. It is logged as failed, your last draft is in {keep}/{iid}.md, and the repository copy is as it was before. Last errors:')
        print('\n'.join(errs[:4]))
        print('Next: python3 -I tools/job.py now')
        return 0
    save_state(branch, st)
    print(f'{iid}: {len(errs)} error(s). Fix the card, then run done {iid} again (try {tries} of 3).')
    print('\n'.join(errs[:6]))
    return 1


def cmd_usage(a):
    branch, key, card, st = active(a.key)
    st['usage'].append(re.sub(r'\s+', ' ', a.text)[:90])
    save_state(branch, st)
    print('noted: ' + st['usage'][-1])
    return 0


# ---------------------------------------------------------------- finish

def read_unsure(path, limit):
    """Rows `item | choice | why`, or None when the job needs none. Refuses when a needed list is missing."""
    if not limit:
        return []
    p = pathlib.Path(path)
    if not p.exists():
        raise Stop(f'Write {path} first: up to {limit} lines, each `item | what you chose | why you are unsure`, the ones you were least sure of. '
                   f'If you were sure of everything, write the single word none. Then run finish again.')
    rows = []
    for ln in p.read_text(encoding='utf8').splitlines():
        ln = re.sub(r'[<>`\x00-\x08\x0b-\x1f]', '', ln).strip()
        if not ln or ln.lower() == 'none':
            continue
        cells = [c.strip()[:MAX_UNSURE_CELL] for c in ln.split('|', 2)]
        rows.append(cells + [''] * (3 - len(cells)))
    return rows[:limit] + ([['…', f'{len(rows) - limit} more lines were left out', '']] if len(rows) > limit else [])


def unsure_md(rows, asked=True):
    if not asked:
        return 'Not asked in this job.'
    if not rows:
        return 'None: the session said it was sure of every judgment.'
    return '| Item | Chosen | Why unsure |\n|---|---|---|\n' + '\n'.join('| ' + ' | '.join(c.replace('|', '/') for c in r) + ' |' for r in rows)


def changes_md(ctx, card, st, d):
    w = card['work']
    out = []
    if w == 'links':
        out += [f"- Links added: {d['links']} ({fmt(d['links_by_dim']) or 'none'}), on {len(d['links_ideas'])} ideas",
                f"- Set aside (they name no idea): {sum(d['nones'].values())} ({fmt(d['nones']) or 'none'})"]
        out += [f"- Merged: {i} into {ctx.ideas[i]['merged_into']}" for i in d['merges']] or ['- Merges: none']
    elif w == 'placements':
        out += [f"- Placements added: {d['placed']} on {len(d['placed_ideas'])} ideas",
                f"- By what the problem adds: {fmt(d['placed_by_delta']) or 'none'}",
                f"- By confidence: {fmt(d['placed_by_conf']) or 'none'}",
                f"- Set aside: {sum(d['nones'].values())}; taken back: {d['dropped']}"]
    elif w == 'skeleton':
        p = card['proposal']
        out += [f"- Ideas proposed by this pass: {d['prop'].get(p, 0)}", f"- Of them with no parents: {d['prop'].get(p + '_none', 0)}",
                '- Nothing in ideas.csv changed: a proposal only counts where the other pass agrees.']
    elif w == 'disputed':
        out += ['- What the code did before round 1 (both passes agreed):', '', '```', st.get('setup', '').strip() or '(no output)', '```', '',
                f"- Disputed ideas decided: {len(d['sk'])} ideas settled in all, {len(d['foundations'])} of them with no parents"]
        if d['foundations']:
            out += ['', 'Ideas with no parents (the foundations this job settled):', '']
            out += [f"- {i} {ctx.ideas[i]['name']}" for i in d['foundations'][:80]]
    elif w == 'card':
        out += [f"- Cards written: {len(d['card_ok'])}: " + (', '.join(f'{i} ({st["served"].get(i, "?")})' for i in d['card_ok']) or 'none'),
                f"- Cards that failed the gate three times: {len(d['card_fail'])}" + (': ' + ', '.join(d['card_fail']) if d['card_fail'] else '')]
    elif w == 'verify':
        out += [f"- Passed: {len(d['verify_ok'])}" + (': ' + ', '.join(d['verify_ok']) if d['verify_ok'] else ''),
                f"- Failed: {len(d['verify_fail'])}" + (': ' + ', '.join(d['verify_fail']) if d['verify_fail'] else '')]
        notes = [r for r in ctx.ledger[st['before']['ledger']:] if r['stage'] == 'verify' and r['result'] == 'fail']
        out += [f"  - {r['idea_id']}: {r['note']}" for r in notes]
    else:
        out.append('- No data changes: this job only checks that the tools run and that a branch can be written and pushed.')
    return '\n'.join(out)


def probe_md(ctx, gate_line):
    first = next(iter(ctx.card_path(i).stem for i in ctx.ideas if ctx.card_path(i).exists()), None)
    parts = [f'- Gate: {gate_line}']
    if first:
        parts.append('- Pack, first line: ' + run_atlas('pack', first)[1].splitlines()[0])
    parts.append('- Next cards: ' + ' '.join(re.findall(r'^(I-A\d+)', run_atlas('next', 'card', '-n', '2')[1], re.M)))
    return '\n'.join(parts)


def look_md(branch, files, ctx, extra=None):
    out = [f'- [Everything this branch changed]({compare_url(branch)})']
    shown = 0
    for rel in sorted(files):
        m = re.fullmatch(r'data/ideas/(I-[A-Za-z0-9]+)\.md', rel)
        if m:
            shown += 1
            if shown <= 15:
                out.append(f"- [{m.group(1)} {ctx.ideas.get(m.group(1), {}).get('name', '')}]({blob_url(branch, rel)})".replace(' ]', ']'))
        elif not rel.startswith('duet/reports/'):
            out.append(f'- [{rel}]({blob_url(branch, rel)})')
    if shown > 15:
        out.append(f'- and {shown - 15} more cards, all in the comparison above')
    return '\n'.join(out + (extra or []))


def cost_text(st):
    u = st.get('usage') or []
    if not u:
        return 'not read here: tell Claude the two numbers from Settings > Usage (before and after)'
    return u[0] if len(u) == 1 else f'{u[0]}  ->  {u[-1]}'


def build_page(key, suffix):
    out = pathlib.Path(tempfile.gettempdir()) / f'Atlas-after-job-{key}{suffix}.html'
    try:
        p = subprocess.run([sys.executable, '-I', '-B', str(HERE / 'build_atlas_view.py'), '--root', str(ROOT), '--out', str(out)],
                           capture_output=True, text=True, timeout=300)
    except (OSError, subprocess.TimeoutExpired):
        return None
    return str(out) if p.returncode == 0 and out.exists() else None


def push_branch(branch):
    """Push only this job's own branch, by explicit name, never forced. Returns (ok, message)."""
    if branch in PROTECTED or not branch.startswith('duet-job-'):
        return False, f'{branch} is not a job branch; refusing to push it'
    ref = f'refs/heads/{branch}'
    try:
        p = subprocess.run(['git', '-C', str(ROOT), 'push', 'origin', f'{ref}:{ref}'], capture_output=True, text=True, timeout=300)
    except subprocess.TimeoutExpired:
        return False, 'the push timed out'
    if p.returncode:
        return False, (p.stderr.strip().splitlines() or ['the push failed'])[-1][:200]
    head = git('rev-parse', 'HEAD').strip()
    remote = git('ls-remote', 'origin', ref, ok=True, timeout=60).split()
    if remote and remote[0] == head:
        return True, head
    return False, 'the push said it worked, but GitHub does not show this commit on the branch yet'



def cmd_finish(a):
    branch, key, card, st = active(a.key)
    top, prefix = tree()
    suffix = branch[len(f'duet-job-{key}'):]
    bad = []
    files = changed_files()
    for xy, path in files:
        if prefix and not path.startswith(prefix):
            bad.append(f'{path}  (outside the Atlas folder)')
        elif 'D' in xy:
            bad.append(f'{path}  (deleted; a job never deletes)')
        elif not check_job.allowed(key, path[len(prefix):]):
            bad.append(f'{path}  (job {key} may not change it)')
    if bad:
        raise Stop('These paths are not allowed for this job, so nothing was committed:\n  ' + '\n  '.join(bad[:12])
                   + '\nUndo them: `git checkout -- PATH` for a changed file, `rm PATH` for a new one. Then run finish again.')
    unsure = read_unsure(a.unsure, num(card, 'unsure'))

    rc, gate_out = run_py('tools/atlas.py', 'gate', '--all')
    gate_line = last_line(gate_out)
    tests_line = 'not run here (the fold-in runs them)'
    trc = 0
    if card.get('tests') == 'yes':
        trc, tout = run_py('tools/test_atlas.py')
        tests_line = last_line(tout)
    failed = bool(rc or trc)
    if failed and not a.allow_fail:
        errs = [x for x in gate_out.splitlines() if x.startswith('ERROR')][:8]
        raise Stop('The checks failed, so nothing was committed or pushed.\n  gate: ' + gate_line + '\n  tests: ' + tests_line
                   + ('\n' + '\n'.join('  ' + e for e in errs) if errs else '')
                   + f'\nFix what it says and run finish again. If you cannot after two tries, run: python3 -I tools/job.py finish {key} --allow-fail'
                   + '  (the report will say FAILED and the branch will not be folded in).')

    ctx = atlas.Ctx(ROOT)
    after, d = measure(ctx, st)
    changed_rel = [p[len(prefix):] for _, p in files]
    checks = (f'- Paths: every changed path is allowed for job {key}\n- Gate: {gate_line}\n- Tests: {tests_line}'
              + ('\n- **FAILED: this branch must not be folded in**' if failed else ''))
    changes = changes_md(ctx, card, st, d)
    if card['work'] == 'probe':
        changes += '\n' + probe_md(ctx, gate_line)
    report = fill(template('report.md'), key=key, title=card['title'], date=datetime.date.today().isoformat(), branch=branch, base=BASE,
                  base_sha=st['base_sha'][:7], result=done_text(card, d), changes=changes, checks=checks,
                  look=look_md(branch, changed_rel, ctx), unsure=unsure_md(unsure, bool(num(card, 'unsure'))), cost=cost_text(st), next=card['next'])
    rel_report = f'duet/reports/job-{key}{suffix}.md'
    report_path = ROOT / rel_report
    ideas_changed = {'links': len(d['links_ideas']), 'placements': len(d['placed_ideas']), 'skeleton': d['prop'].get(card.get('proposal', ''), 0),
                     'disputed': len(d['sk']), 'card': len(d['card_ok']), 'verify': len(d['verify_ok']) + len(d['verify_fail'])}.get(card['work'], 0)
    stage_txt = f"stage changed: {card['stage']}, {ideas_changed} idea(s)" if ideas_changed else 'no stage changed, 0 ideas'
    t = after['totals']
    atlas_now = (f"ideas {t['ideas']}" + (f" (+{t['merged']} merged)" if t['merged'] else '')
                 + f" · parents decided {t['parents']} · links {t['links']} · placed {t['placed']} · cards {t['cards']} (verified {t['verified']})")

    pushed, head, sha7 = 'not pushed', '', ''
    if not a.dry_run:
        report_path.parent.mkdir(parents=True, exist_ok=True)
        report_path.write_text(report + '\n', encoding='utf8')
        paths = sorted({p for _, p in files} | {prefix + rel_report})
        git('add', '--', *paths, top=True)
        if subprocess.run(['git', '-C', str(top), 'diff', '--cached', '--quiet']).returncode:
            ident = [] if git('config', 'user.email', ok=True).strip() else ['-c', 'user.name=Claude Duet', '-c', 'user.email=duet@users.noreply.github.com']
            subprocess.run(['git', '-C', str(top), *ident, 'commit', '-q', '-m',
                            f"Job {key}: {card['title']} ({stage_txt})\n\nWritten by a Claude Duet task. Report: {rel_report}"], check=True, capture_output=True, text=True)
        head = git('rev-parse', 'HEAD').strip()
        sha7 = head[:7]
        if not a.no_push:
            ok_, info = push_branch(branch)
            pushed = f'pushed {branch} ({sha7})' if ok_ else f'NOT pushed: {info}'
            if not ok_:
                pushed += f'. Run exactly: git push origin refs/heads/{branch}:refs/heads/{branch}   and if that fails, tell Claude.'
        else:
            pushed = f'committed {branch} ({sha7}); not pushed (--no-push)'
    page = build_page(key, suffix)

    lines = [f"JOB {key} {'FAILED' if failed else 'DONE'} · {card['title']} · {pushed}" + (' [dry run: nothing written]' if a.dry_run else ''),
             f'RESULT  {done_text(card, d)}',
             f'ATLAS   {atlas_now}',
             f"CHECKS  paths ok · gate: {gate_line} · tests: {tests_line}",
             f'REPORT  {blob_url(branch, rel_report)}',
             f'DIFF    {compare_url(branch)}']
    if page:
        lines.append(f'PAGE    {page} (attach it to your reply if you can)')
    lines += [f'COST    {cost_text(st)}', f"NEXT    {card['next']}"]
    print('\n'.join(lines))
    return 1 if failed or pushed.startswith('NOT') else 0


# ---------------------------------------------------------------- command line

def make_parser():
    ap = argparse.ArgumentParser(prog='job.py', description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter, allow_abbrev=False)
    sp = ap.add_subparsers(dest='cmd', required=True)
    p = sp.add_parser('start')
    p.add_argument('key')
    p.add_argument('--n', type=int, help='how many rounds or cards (default: the card\'s size)')
    p = sp.add_parser('now')
    p.add_argument('key', nargs='?')
    p = sp.add_parser('done')
    p.add_argument('idea')
    p.add_argument('--key')
    p = sp.add_parser('usage')
    p.add_argument('text')
    p.add_argument('--key')
    p = sp.add_parser('finish')
    p.add_argument('key', nargs='?')
    p.add_argument('--unsure', default=os.path.join(tempfile.gettempdir(), 'unsure.txt'), help='the file of least-sure judgments (default /tmp/unsure.txt)')
    p.add_argument('--allow-fail', action='store_true', help='commit and push even though a check failed; the report says FAILED')
    p.add_argument('--dry-run', action='store_true', help='run the checks and print the final block, but write, commit and push nothing')
    p.add_argument('--no-push', action='store_true', help='commit but do not push')
    return ap


def main(argv=None):
    a = make_parser().parse_args(argv)
    try:
        return {'start': cmd_start, 'now': cmd_now, 'done': cmd_done, 'usage': cmd_usage, 'finish': cmd_finish}[a.cmd](a)
    except Stop as e:
        print('STOP  ' + str(e))
        return e.code


if __name__ == '__main__':
    sys.exit(main())
