#!/usr/bin/env python3
"""roadjob.py: the road session for Duet (job 7), called by `road.py start | next | done | finish`.

A session writes up to SIZE chapters of the Road, one stop at a time, in the order of data/road.csv. The tools hand over everything a
chapter needs (the blocks of the tree it teaches, the stops it may call, the problems it unlocks), refuse a chapter that breaks the
gate, and push only the session's own branch. Like the walk, a road session continues from the newest unfolded branch when the lead is
away, and it never touches atlas-2-0 or main.
"""
import argparse
import csv
import datetime
import fnmatch
import io
import pathlib
import posixpath
import re
import subprocess
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import atlas  # noqa: E402
import check_job  # noqa: E402
import road  # noqa: E402
import roadplan  # noqa: E402
import status_md  # noqa: E402
import walk  # noqa: E402

ROOT = road.ROOT
KEY = '7'
BASE = walk.BASE
BRANCH_RE = re.compile(r'duet-job-7-\d{8}-\d{4}(-r\d+)?')
SIZE = 6                  # chapters in one session
# What one road session itself may change. (check_job's list for key 7 is wider: a road branch also carries the walk sessions it was chained after.)
SESSION_PATHS = ['road/*.md', 'data/road.csv', 'data/road-acts.csv', 'duet/STATUS.md', 'duet/reports/job-7-*.md']
FIXES = 'data/road-fixes.csv'


def session_may_change(rel):
    d, n = posixpath.split(rel)
    return any(d == posixpath.split(pat)[0] and fnmatch.fnmatchcase(n, posixpath.split(pat)[1]) for pat in SESSION_PATHS)


def die(msg):
    print('STOP ' + msg)
    sys.exit(1)


def git(*a, **k):
    return walk.git(*a, **k)


def pending_branches():
    """Branches of Duet that the lead has not folded in yet (walk or road), oldest first: each holds the ones before it."""
    out = []
    for pat in ('refs/remotes/origin/duet-job-7-*', 'refs/remotes/origin/duet-job-8-*'):
        for ref in git('for-each-ref', '--format=%(refname:short)', pat, ok=True).split():
            if not walk.git_ok('merge-base', '--is-ancestor', ref, f'origin/{BASE}'):
                out.append(ref)
    return sorted(out, key=lambda r: int(git('log', '-1', '--format=%ct', r, ok=True).strip() or 0))


def walk_left():
    return len(walk.Walk().queue())


def committed(slug):
    """True when the chapter is in the current commit: it passed `done`. A file that only exists on disk is a draft."""
    return walk.git_ok('cat-file', '-e', f'HEAD:{walk.tree()[1]}road/{slug}.md')


def session_start_sha(br):
    return git('config', '--get', f'branch.{br}.roadstart', ok=True).strip() or git('merge-base', 'HEAD', f'origin/{BASE}', ok=True).strip()


def changed_in_session(br):
    base = session_start_sha(br)
    out = {}
    for ln in git('diff', '--name-status', '--no-renames', base, ok=True).splitlines():
        st, _, path = ln.partition('\t')
        out[path] = st
    prefix = walk.tree()[1]
    for path in git('ls-files', '--others', '--exclude-standard', ok=True).split():
        out[prefix + path] = '?'
    return out


def chapters_this_session(br):
    """The chapters this session has committed (each passed `done`): drafts that are only on disk do not count."""
    prefix = walk.tree()[1]
    out = git('diff', '--name-only', '--no-renames', session_start_sha(br), 'HEAD', ok=True).split()
    return sorted(p[len(prefix) + len('road/'):-3] for p in out if p.startswith(prefix + 'road/') and p.endswith('.md'))


def park_drafts(br):
    """Move chapter files that never passed `done` out of the tree (to /tmp/road-drafts), so they cannot be mistaken for written chapters."""
    prefix = walk.tree()[1]
    moved = []
    dest = pathlib.Path('/tmp/road-drafts')
    for path in changed_in_session(br):
        if not (path.startswith(prefix + 'road/') and path.endswith('.md')):
            continue
        slug = path[len(prefix) + len('road/'):-3]
        if '/' in slug or committed(slug) and slug in chapters_this_session(br):
            continue
        f = ROOT / 'road' / f'{slug}.md'
        if not f.exists():
            continue
        dest.mkdir(parents=True, exist_ok=True)
        (dest / f'{slug}.md').write_text(f.read_text(encoding='utf8'), encoding='utf8')
        if committed(slug):
            git('checkout', '--', f'road/{slug}.md', ok=True)
        else:
            f.unlink()
        moved.append(slug)
    return moved


# ---------------------------------------------------------------- what a chapter needs

def api_of(slug):
    front, secs, order, err = road.parse_chapter(slug)
    if err:
        return []
    code = (road.java_of(secs) or [''])[0]
    return [re.sub(r'\s+', ' ', m).strip() for m in re.findall(r'^\s*(public static [^{;=]*\))', code, re.M)
            if 'selfCheck' not in m and ' main(' not in m]


def turn_line(slug):
    front, secs, order, err = road.parse_chapter(slug)
    if err:
        return ''
    t = secs.get('The turn', '').split('\n\n')[0]
    return (t[:260] + '…') if len(t) > 260 else t


def hook_line(slug):
    front, secs, order, err = road.parse_chapter(slug)
    if err:
        return ''
    t = ' '.join(secs.get('The hook', '').split())
    return (t[:240] + '…') if len(t) > 240 else t


def acts_ready():
    """The acts whose stops all have a chapter and whose header (the overture) is still empty: the plan made the title, nobody has written it."""
    rows = road.load_road()
    acts = {r['act']: r for r in road.read_csv('data/road-acts.csv')}
    out = []
    for n in sorted({r['act'] for r in rows}, key=int):
        if acts.get(n, {}).get('overture', '').strip():
            continue
        if all(committed(r['slug']) for r in rows if r['act'] == n):
            out.append(n)
    return out


def act_pack(n, rows, by):
    acts = {r['act']: r for r in road.read_csv('data/road-acts.csv')}
    mine = [r for r in rows if r['act'] == n]
    out = [f"ACT {n} of {len(acts)} has all its chapters and no header. The plan's title \"{acts[n]['title']}\" is a placeholder.", '',
           'The stops of this act, in order (read any chapter in road/ if you need more than these lines):']
    for r in mine:
        out.append(f"- STOP {r['step']} {r['slug']} \"{r['title']}\"")
        t, h = turn_line(r['slug']), hook_line(r['slug'])
        if t:
            out.append(f'    its turn: {t}')
        if h:
            out.append(f'    its hook: {h}')
    prev = acts.get(str(int(n) - 1))
    if prev and prev['overture'].strip():
        o = ' '.join(prev['overture'].split())
        out += ['', f"The act before it: \"{prev['title']}\" ({prev['question']})", f"    its overture: {o[:900]}{'…' if len(o) > 900 else ''}"]
    out += ['', 'Write the header of this act. It is what the reader sees before the first stop of the act.',
            '- title: 2 to 8 words, concrete (a thing, a place, a problem), like the titles of the acts before it. Not a topic label ("Array Manipulation") and no number in brackets.',
            '- question: one sentence that ends with "?": what the reader will be able to do at the end of the act that they cannot do now.',
            '- overture: 70 to 160 words of prose in the voice of the chapters. Say where the last act left the reader, what trouble the reader is in now, and one image for what this act does about it. No lists, no headings, no code, no problem numbers, every quotation under 16 words.',
            '', 'Save the overture to /tmp/overture.txt and run (the title and the question in quotes):',
            f"python3 -I tools/road.py act {n} --title \"...\" --question \"...?\" --overture-file /tmp/overture.txt"]
    return '\n'.join(out)


def make_skeleton(row):
    today = datetime.date.today().isoformat()
    head = (f"---\nstop: {row['slug']}\ntitle: {row['title']}\nclass: {road.camel(row['slug'])}\nbuilds_on: {row['builds_on']}\n"
            f"ideas: {row['ideas']}\nborrows:\nstatus: draft\ndate: {today}\n---\n\n")
    return head + '\n\n'.join(f'## {s}\n\n' for s in road.SECTIONS)


def pack_text(slug, rows, by, w, acts):
    r = by[slug]
    ideas = {i: x for i, x in w.ideas.items()}
    out = [f"STOP {r['step']} of {len(rows)} · {slug} · \"{r['title']}\" · act {r['act']}: {acts.get(r['act'], {}).get('title', '?')}", '']
    out.append('## The blocks of the tree this stop teaches (the ideas; the chapter is about these)')
    for i in r['ideas'].split():
        b = ideas.get(w.live(i), ideas.get(i))
        if not b:
            continue
        ps = ', '.join(ideas[w.live(p)]['name'] for p in atlas.split(b['needs']) if w.live(p) in ideas)
        out.append(f"- {b['name']} [{b['kind']}] ({i}) built from: {ps or 'nothing (an axiom)'}\n    means: {b['note'] or '(not written)'}\n    glue: {b['glue'] or '-'}")
    clo = road.closure(slug, by)
    out += ['', '## Stops this one builds on: the only Java classes your code may call'] if r['parents'] else ['', '## This stop builds on no other stop: your code calls no class of the Road']
    for ps in r['parents']:
        out.append(f"- {ps} (class {road.camel(ps)}): {by[ps]['title']}")
        for sig in api_of(ps)[:8]:
            out.append(f'    {sig}')
        t = turn_line(ps)
        if t:
            out.append(f'    its turn: {t}')
    deeper = [s for s in sorted(clo, key=lambda s: by[s]['step']) if s not in r['parents']]
    if deeper:
        out.append('- also in reach, through those: ' + ', '.join(f'{s} (class {road.camel(s)})' for s in deeper))
    out += ['', '## Problems this stop unlocks (list them all under "Unlocked"; one must be labelled anchor, the simplest; use the label shown)']
    for pid in r['problems'].split():
        p, t = w.walked.get(pid), w.lc.get(pid)
        if not p or not t:
            continue
        also = ', '.join(ideas[w.live(x)]['name'] for x in atlas.split(p['also_needs']) if w.live(x) in ideas)
        out.append(f"- LC {pid} {t['title']} · {p['delta']} · {t['difficulty']}" + (' · premium: use the title only, say nothing of the statement' if t['premium'] == 'yes' else '')
                   + f" | main: {ideas[w.live(p['idea_id'])]['name']}" + (f' | also: {also}' if also else ''))
    out += ['', f"Hints from the plan: turn = {r['turn'] or '(none)'}; wall = {r['wall'] or '(yours to find: the limit of what the reader already has)'}"]
    return '\n'.join(out)


def fix_rows():
    """Chapters the lead's check found wrong (data/road-fixes.csv: slug, errors, date) and that nobody has changed since that date."""
    p = ROOT / FIXES
    if not p.exists():
        return []
    out = []
    with open(p, encoding='utf8', newline='') as f:
        for r in csv.DictReader(f):
            ch = ROOT / 'road' / f"{r['slug']}.md"
            if not ch.exists():
                continue
            try:
                since = datetime.datetime.fromisoformat(r['date'].replace('Z', '+00:00')).timestamp()
            except ValueError:
                since = 0
            last = int(git('log', '-1', '--format=%ct', '--', f"road/{r['slug']}.md", ok=True).strip() or 0)
            if last <= since:
                out.append(r)
    return out


def skipped(br):
    return set(git('config', '--get', f'branch.{br}.roadskip', ok=True).split())


def next_work(skip=()):
    """('fix' or 'new', slug, errors) for the first chapter that needs work, or (None, None, ''). A new chapter is served only when every
    stop it builds on is written (its Java compiles against theirs); a stop skipped in this session is left for the next session."""
    for r in fix_rows():
        if r['slug'] not in skip:
            return 'fix', r['slug'], r['errors']
    rows = road.load_road()
    errs, by = road.check_order(rows)
    for n in acts_ready():
        if f'act-{n}' not in skip:
            return 'act', f'act-{n}', ''
    for r in rows:
        if r['slug'] in skip or committed(r['slug']):
            continue
        if all(committed(p) for p in by[r['slug']]['parents']):
            return 'new', r['slug'], ''
    return None, None, ''


def show_next(br, first=False):
    rows = road.load_road()
    errs, by = road.check_order(rows)
    if errs:
        die('data/road.csv has errors, so nothing can be served: ' + errs[0])
    kind, slug, why = next_work(skipped(br))
    done = chapters_this_session(br) if BRANCH_RE.fullmatch(br or '') else []
    if kind == 'act':
        print(f'NOW   road · the header of act {slug[4:]} · branch {br}')
        print(act_pack(slug[4:], rows, by))
        return 0
    if len(done) >= SIZE:
        print(f'STOP {len(done)} chapters written this session ({", ".join(done)}). Write /tmp/unsure.txt, then run: python3 -I tools/road.py finish')
        return 0
    if not slug:
        left = [r['slug'] for r in rows if not committed(r['slug'])]
        print('STOP ' + ('the Road is complete: every stop has a chapter and none waits for a fix.' if not left else
                         f'nothing more can be served in this session ({len(left)} stops have no chapter yet; those that are left wait for a stop you skipped).')
              + ' Write /tmp/unsure.txt, then run: python3 -I tools/road.py finish')
        return 0
    w = walk.Walk()
    acts = {r['act']: r for r in road.read_csv('data/road-acts.csv')}
    print(f'NOW   road · chapter {len(done) + 1} of {SIZE} this session · branch {br}')
    print(pack_text(slug, rows, by, w, acts))
    p = ROOT / 'road' / f'{slug}.md'
    if kind == 'new':
        if p.exists():
            print(f"\nroad/{slug}.md is your draft from before; carry on with it, then run: python3 -I tools/road.py done {slug}")
        else:
            p.write_text(make_skeleton(by[slug]), encoding='utf8')
            print(f"\nI made road/{slug}.md with the front matter and the eleven headings. Fill in every section (the guide: duet/ROAD.md), then run: python3 -I tools/road.py done {slug}")
    else:
        print(f"\nFIX road/{slug}.md fails the lead's check:\n{why}\nEdit the chapter, then run: python3 -I tools/road.py done {slug}")
    return 0


# ---------------------------------------------------------------- the commands

def cmd_start(a):
    text, keys = walk.board()
    age = walk.board_age_min(text)
    if keys.get('STOP') and any(k in ('all', KEY) for k in keys['STOP']):
        die('The owner has stopped the road. Do no work. Tell the owner: "the road is stopped".')
    hold = set(keys.get('HOLD', []))
    if (KEY in hold or 'all' in hold) and (age is None or age < walk.HOLD_MAX_MIN):
        die('The road is on hold by the lead. Do no work. Read the board in AGENTS.md (section 0) and tell the owner: "the road is on hold".')
    cur = walk.current_branch()
    if BRANCH_RE.fullmatch(cur):
        print(f'The road is already running on {cur}. Continuing.\n')
    else:
        if cur != BASE:
            die(f'Start from the {BASE} branch. You are on {cur or "no branch"}. Run `git checkout {BASE}` and then start again.')
        if git('status', '--porcelain', '--untracked-files=no', ok=True).strip():
            die(f'The working tree is not clean. Start from a clean checkout of {BASE}.')
        git('fetch', '-q', 'origin', f'+refs/heads/{BASE}:refs/remotes/origin/{BASE}', '+refs/heads/duet-job-7-*:refs/remotes/origin/duet-job-7-*',
            '+refs/heads/duet-job-8-*:refs/remotes/origin/duet-job-8-*', ok=True)
        pend = pending_branches()
        base_ref = f'origin/{BASE}'
        if pend:
            if 'yes' in keys.get('CHAIN', []) or walk.lead_is_away(pend):
                base_ref = pend[-1]
                print(f'The lead is not folding: this session continues from {base_ref.split("/", 1)[1]}. Never push {BASE} or main; the lead folds the chain when it is back.\n')
            else:
                die('A Duet branch has not been folded in by the lead yet: ' + ', '.join(p.split('/', 1)[1] for p in pend) + '. Wait 2 minutes and start again.')
        elif not walk.git_ok('merge', '--ff-only', '-q', base_ref):
            die(f'Your local {BASE} has commits that origin/{BASE} does not. Tell the owner; do not push.')
        stamp = datetime.datetime.now(datetime.timezone.utc).strftime('%Y%m%d-%H%M')
        br, k = f'duet-job-7-{stamp}', 1
        while walk.git_ok('rev-parse', '--verify', '-q', f'refs/heads/{br}') or git('ls-remote', '--heads', 'origin', br, ok=True).strip():
            k += 1
            br = f'duet-job-7-{stamp}-r{k}'
        git('checkout', '-q', '-b', br, base_ref)
        if base_ref != f'origin/{BASE}' and not walk.git_ok('merge-base', '--is-ancestor', f'origin/{BASE}', 'HEAD'):
            m = subprocess.run(['git', '-C', str(ROOT), *walk.ident(), 'merge', '--no-ff', '-q', '-m', f'Bring {BASE} into the chain', f'origin/{BASE}'], capture_output=True, text=True)
            if m.returncode:
                git('merge', '--abort', ok=True)
                print("Note: the lead's newest changes would not merge into the chain cleanly, so the chain goes on without them.\n")
            else:
                print(f"The lead's newest changes on {BASE} were merged into this chain.\n")
        left = walk_left()
        if left:
            git('checkout', '-q', BASE)
            git('branch', '-q', '-D', br, ok=True)
            die(f'The walk is not complete: {left} problems are left. Do the walk first: cd atlas-2.0 && git checkout {BASE} && git pull --ff-only && python3 -I tools/walk.py start')
        git('config', f'branch.{br}.roadstart', git('rev-parse', 'HEAD').strip())
        # The stops after the written ones are derived from the tree again at every start (it is the same answer unless the tree changed):
        # the Road follows the tree, and the stops with a chapter stay where they are.
        try:
            rc = roadplan.cmd_plan(argparse.Namespace(dry=False, show=0))
            why = 'the derived Road failed its own order check'
        except Exception as e:                                                      # a plan that cannot be derived must not stop a session
            rc, why = 1, f'{type(e).__name__}: {e}'
        if rc:
            git('checkout', '--', 'data/road.csv', 'data/road-acts.csv', ok=True)
            if any(not r['ideas'] for r in road.load_road() if not committed(r['slug'])):
                git('checkout', '-q', BASE)
                git('branch', '-q', '-D', br, ok=True)
                die(f'The Road could not be derived from the tree ({why}). Write this in /tmp/unsure.txt, tell the owner, and do nothing else on the road.')
            print(f'Note: the stops could not be derived again ({why}), so the plan in data/road.csv stands.\n')
        git('add', '--', 'data/road.csv', 'data/road-acts.csv', ok=True)
        if subprocess.run(['git', '-C', str(ROOT), 'diff', '--cached', '--quiet']).returncode:
            git(*walk.ident(), 'commit', '-q', '-m', 'road: the stops derived from the tree')
            git('config', f'branch.{br}.roadstart', git('rev-parse', 'HEAD').strip())
            print('The stops after the written ones were derived from the tree and written to data/road.csv.\n')
        print(f'Branch {br}. You may change only road/*.md, data/road.csv, data/road-acts.csv and your report.\n')
    if text:
        print("BOARD (the lead's orders; they come before anything below)\n" + text + '\n')
    guide = ROOT / 'duet' / 'ROAD.md'
    if guide.exists():
        print(guide.read_text(encoding='utf8').strip() + '\n')
    ex = ROOT / 'road' / 'carry.md'
    if ex.exists():
        print('## A finished chapter, for the voice and the shape (road/carry.md)\n\n' + ex.read_text(encoding='utf8').strip() + '\n')
    return show_next(walk.current_branch(), first=True)


def cmd_next(a):
    """Show the stop you are on again (nothing is skipped)."""
    return show_next(walk.current_branch())


def cmd_skip(a):
    """Give up on the stop you are on for this session: its draft is parked in /tmp/road-drafts and the next stop that can be written is served."""
    br = walk.current_branch()
    if not BRANCH_RE.fullmatch(br):
        die(f'You are on {br or "no branch"}, not a road branch. Run `python3 -I tools/road.py start`.')
    kind, slug, why = next_work(skipped(br))
    if not slug:
        return show_next(br)
    f = ROOT / 'road' / f'{slug}.md'
    if kind == 'act':
        pass                                                                    # an act header has no draft to park
    elif f.exists() and not committed(slug):
        dest = pathlib.Path('/tmp/road-drafts')
        dest.mkdir(parents=True, exist_ok=True)
        (dest / f'{slug}.md').write_text(f.read_text(encoding='utf8'), encoding='utf8')
        f.unlink()
    elif f.exists():
        git('checkout', '--', f'road/{slug}.md', ok=True)
    git('config', f'branch.{br}.roadskip', ' '.join(sorted(skipped(br) | {slug})))
    print(f'Skipped {slug} for this session (any draft is in /tmp/road-drafts). Say why in /tmp/unsure.txt.\n')
    return show_next(br)


def cmd_done(a):
    br = walk.current_branch()
    if not BRANCH_RE.fullmatch(br):
        die(f'You are on {br or "no branch"}, not a road branch. Run `python3 -I tools/road.py start`.')
    rows = road.load_road()
    errs, by = road.check_order(rows)
    if errs:
        die('data/road.csv has errors: ' + errs[0])
    if a.slug not in by:
        die(f'{a.slug} is not a stop in data/road.csv.')
    lc = {r['id']: r['title'] for r in road.read_csv('data/leetcode-problems.csv')}
    e, wn, out = road.check_chapter(a.slug, rows, by, lc, run_java=True)
    for x in wn:
        print(f'warning {a.slug}: {x}')
    if e:
        for x in e[:14]:
            print(f'ERROR {a.slug}: {x}')
        print(f'{len(e)} error(s). Fix road/{a.slug}.md and run: python3 -I tools/road.py done {a.slug}\nIf the same error stays after two tries, write it in /tmp/unsure.txt and run: python3 -I tools/road.py skip')
        return 1
    git('add', '--', f'road/{a.slug}.md', 'data/road.csv', ok=True)
    if subprocess.run(['git', '-C', str(ROOT), 'diff', '--cached', '--quiet']).returncode:
        git(*walk.ident(), 'commit', '-q', '-m', f'road: chapter {a.slug}')
    ok, msg = push(br)
    print(f"OK {a.slug}" + (f' (the code ran: {len(out.splitlines())} lines of output)' if out else ' (Java is not installed here: the lead compiles it at the fold)')
          + ('' if ok else f'\nThe push failed: {msg}. It will go with the next one.'))
    print()
    return show_next(br)


def cmd_act(a):
    br = walk.current_branch()
    if not BRANCH_RE.fullmatch(br):
        die(f'You are on {br or "no branch"}, not a road branch. Run `python3 -I tools/road.py start`.')
    rows = road.load_road()
    errs, by = road.check_order(rows)
    if errs:
        die('data/road.csv has errors: ' + errs[0])
    n = str(a.n).strip()
    if n not in acts_ready():
        die(f'Act {n} is not waiting for a header (it has stops without a chapter, or its header is written already). Run `python3 -I tools/road.py next` to see what is waiting.')
    ov = pathlib.Path(a.overture_file)
    if not ov.exists():
        die(f'{a.overture_file} does not exist. Write the overture there first.')
    acts = road.read_csv('data/road-acts.csv')
    cur = next(r for r in acts if r['act'] == n)
    e = road.check_act(a.title, a.question, ov.read_text(encoding='utf8'), cur['title'])
    if e:
        print('\n'.join(f'ERROR act {n}: {x}' for x in e))
        print(f'Fix it and run the same command again. If it stays wrong after two tries, run `python3 -I tools/road.py skip` and say so in /tmp/unsure.txt.')
        return 1
    paras = [' '.join(x.split()) for x in re.split(r'\n\s*\n', ov.read_text(encoding='utf8').strip()) if x.strip()]
    cur.update(title=' '.join(a.title.split()), question=' '.join(a.question.split()), overture='\n\n'.join(paras))
    roadplan.write_csv('data/road-acts.csv', roadplan.ACT_COLS, acts)
    git('add', '--', 'data/road-acts.csv', ok=True)
    if subprocess.run(['git', '-C', str(ROOT), 'diff', '--cached', '--quiet']).returncode:
        git(*walk.ident(), 'commit', '-q', '-m', f'road: the header of act {n}')
    ok, msg = push(br)
    print(f'OK act {n}: {cur["title"]}' + ('' if ok else f'\nThe push failed: {msg}. It will go with the next one.'))
    print()
    return show_next(br)


def acts_written_this_session(br):
    """(act, title) for the acts whose header was written since the session began."""
    prefix = walk.tree()[1]
    old = git('show', f'{session_start_sha(br)}:{prefix}data/road-acts.csv', ok=True)
    before = {r['act'] for r in csv.DictReader(io.StringIO(old)) if r.get('overture', '').strip()} if old else set()
    return [(r['act'], r['title']) for r in road.read_csv('data/road-acts.csv') if r['overture'].strip() and r['act'] not in before]


def push(branch):
    if not BRANCH_RE.fullmatch(branch):
        return False, f'{branch} is not a road branch; refusing to push it'
    ref = f'refs/heads/{branch}'
    try:
        p = subprocess.run(['git', '-C', str(ROOT), 'push', 'origin', f'{ref}:{ref}'], capture_output=True, text=True, timeout=300)
    except subprocess.TimeoutExpired:
        return False, 'the push timed out'
    if p.returncode:
        return False, ((p.stderr or '').strip().splitlines() or ['the push failed'])[-1][:200]
    return True, ''


def cmd_finish(a):
    br = walk.current_branch()
    if not BRANCH_RE.fullmatch(br):
        die(f'You are on {br or "no branch"}, not a road branch.')
    unsure = walk.read_unsure(a.unsure)
    prefix = walk.tree()[1]
    parked = park_drafts(br)
    if parked:
        print('Unfinished drafts moved to /tmp/road-drafts (they never passed `done`, so they are not in the branch): ' + ', '.join(parked) + '\n')
    bad = []
    for path, st in changed_in_session(br).items():
        rel = path[len(prefix):] if path.startswith(prefix) else None
        if rel is None:
            bad.append(f'{path}  (outside the Atlas folder)')
        elif st == 'D':
            bad.append(f'{path}  (deleted; a road session never deletes)')
        elif not session_may_change(rel):
            bad.append(f'{path}  (a road session may not change it)')
    if bad:
        die('These paths are not allowed, so nothing was committed:\n  ' + '\n  '.join(bad[:12]) + '\nUndo them (`git checkout -- PATH`, or `rm PATH` for a new file) and run finish again.')
    rows = road.load_road()
    errs, by = road.check_order(rows)
    if errs:
        die('data/road.csv has errors: ' + errs[0])
    lc = {r['id']: r['title'] for r in road.read_csv('data/leetcode-problems.csv')}
    mine = chapters_this_session(br)
    fails, java = [], None
    for s in mine:
        e, wn, out = road.check_chapter(s, rows, by, lc, run_java=True)
        if e:
            fails.append(f'{s}: {e[0]}')
        if out is not None:
            java = True
    if fails:
        die('These chapters fail the gate:\n  ' + '\n  '.join(fails[:8]) + '\nFix them (`done SLUG`) or take the file out of this session, then run finish again.')
    stamp = br[len('duet-job-7-'):]
    rel = f'duet/reports/job-7-{stamp}.md'
    done_all = sum(1 for r in rows if committed(r['slug']))
    lines = [f'# Job 7: the road ({stamp})', '', f'Run by a Claude Duet task on branch `{br}`.', '',
             f'**Result:** {len(mine)} chapters this session ({done_all} of {len(rows)} stops have a chapter).', '', '## Chapters', '']
    lines += [f'- `{s}`: {by[s]["title"]}' for s in mine] or ['- none']
    heads = acts_written_this_session(br)
    if heads:
        lines += ['', '## Act headers written', ''] + [f'- act {n}: {t}' for n, t in heads]
    skip = sorted(skipped(br))
    if skip:
        lines += ['', '## Skipped (not written; they wait for the next session)', ''] + [f'- `{x}`' for x in skip]
    lines += ['', '## Checks', '', '- Paths: every changed path is allowed for the road', f"- Gate: {len(mine)} chapter(s) pass" + ('; the Java compiled and ran' if java else '; Java is not installed here, so the code was not compiled'), '',
              '## Least sure of', '']
    if unsure:
        lines += ['| Item | Chosen | Why unsure |', '|---|---|---|'] + ['| ' + ' | '.join(c.replace('|', '/') for c in r) + ' |' for r in unsure]
    else:
        lines.append('None: the session said it was sure of every judgment.')
    lines += ['', '## Next', '', 'The lead folds the newest branch of the chain, compiles every new chapter, and lists any that fail in `data/road-fixes.csv`.']
    rp = ROOT / rel
    rp.parent.mkdir(parents=True, exist_ok=True)
    rp.write_text('\n'.join(lines) + '\n', encoding='utf8')
    pend = [b.split('/', 1)[1] for b in pending_branches() if b.split('/', 1)[1] != br] + [br]
    left = [r['slug'] for r in rows if not committed(r['slug'])]
    status_md.put(ROOT, 'road', '\n'.join([
        '## The road', '', f'- {done_all} of {len(rows)} stops have a chapter; {len(left)} to go. This session: +{len(mine)} chapters.',
        '- ' + ('The Road is COMPLETE.' if not left else f'Next stop: `{left[0]}`. Start again with `python3 -I tools/road.py start`; it continues from the newest branch below if the lead has not folded it.'), '',
        '### Branches the lead has not folded yet (oldest first; the newest holds all the ones before it)', ''] + [f'- `{b}`' for b in pend] + ['',
        '### For the lead when it is back', '',
        f'1. `python3 -I tools/check_job.py 7 origin/atlas-2-0 origin/{br} --fetch`, then fold with `git merge --no-ff`.',
        '2. Compile every new chapter: `python3 -I tools/road.py check`. List failures in `data/road-fixes.csv` (slug, errors); Duet fixes them first.',
        '3. The doubts are in the "Least sure of" tables of `duet/reports/job-7-*.md`.']), br)
    git('add', '--', rel, 'duet/STATUS.md', *[f'road/{s}.md' for s in mine], 'data/road.csv', 'data/road-acts.csv', ok=True)
    if subprocess.run(['git', '-C', str(ROOT), 'diff', '--cached', '--quiet']).returncode:
        git(*walk.ident(), 'commit', '-q', '-m', f'road: report for {br}')
    ok, msg = push(br)
    print(f"ROAD {'DONE' if ok else 'NOT PUSHED'} · {len(mine)} chapters · {br}" + ('' if ok else f'\nThe push failed: {msg}. Run exactly: git push origin refs/heads/{br}:refs/heads/{br}   and if that fails, tell Claude.'))
    print('NEXT  start again with python3 -I tools/road.py start (do not wait for the lead).')
    return 0 if ok else 1
