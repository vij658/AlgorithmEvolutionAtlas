#!/usr/bin/env python3
"""Tests for the road session (job 7): the plan derived from the tree, and start / done / finish / the fix queue on a local remote.
Run: python3 -I tools/test_roadjob.py [-k NAME]. Nothing here touches the real repository or any remote."""
import csv
import pathlib
import re
import shutil
import subprocess
import sys
import tempfile
import traceback

HERE = pathlib.Path(__file__).resolve().parent
REAL = HERE.parent
sys.path.insert(0, str(HERE))
TESTS = []


def test(fn):
    TESTS.append(fn)
    return fn


def git(cwd, *args):
    p = subprocess.run(['git', '-C', str(cwd), *args], capture_output=True, text=True)
    assert p.returncode == 0, f"git {' '.join(args)}: {p.stderr}"
    return p.stdout.strip()


def tool(atlas, name, *args, env=None):
    p = subprocess.run([sys.executable, '-I', str(atlas / 'tools' / name), *args], cwd=atlas, capture_output=True, text=True, env=env)
    return p.returncode, (p.stdout + p.stderr).strip()


ACT_ONE = {'carry', 'long-multiplication', 'doubling', 'babylon', 'sieve', 'euclid'}


def copy_atlas(dest):
    shutil.copytree(REAL, dest, ignore=shutil.ignore_patterns('__pycache__', '.git'))
    for f in (dest / 'road').glob('*.md'):                    # the tests start from Act I only: the later chapters are the session's to write
        if f.stem not in ACT_ONE:
            f.unlink()
    board = dest / 'AGENTS.md'
    board.write_text(re.sub(r'^CHAIN:.*\n', '', board.read_text(encoding='utf8'), flags=re.M), encoding='utf8')


def finished_walk(atlas):
    """Mark every problem still in the walk's queue as walked (on an axiom), so the walk counts as complete in this copy."""
    sys.path.insert(0, str(atlas / 'tools'))
    import importlib.util
    spec = importlib.util.spec_from_file_location('walk_copy', atlas / 'tools' / 'walk.py')
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    todo = [r['id'] for r in mod.Walk().queue()]
    f = atlas / 'data' / 'placements.csv'
    rows = list(csv.DictReader(open(f, encoding='utf8')))
    cols = list(rows[0].keys())
    rows += [{'problem_id': p, 'idea_id': 'I-L0001', 'delta': 'anchor', 'also_needs': '', 'confidence': 'low', 'by': 'walk'} for p in todo]
    with open(f, 'w', encoding='utf8', newline='') as fh:
        wr = csv.DictWriter(fh, fieldnames=cols, lineterminator='\n')
        wr.writeheader()
        wr.writerows(rows)


def protocol():
    base = pathlib.Path(tempfile.mkdtemp(prefix='road-git-'))
    remote, work = base / 'remote.git', base / 'work'
    subprocess.run(['git', 'init', '-q', '--bare', '-b', 'atlas-2-0', str(remote)], check=True)
    work.mkdir()
    copy_atlas(work / 'atlas-2.0')
    atlas = work / 'atlas-2.0'
    finished_walk(atlas)
    git(work, 'init', '-q', '-b', 'atlas-2-0')
    git(work, 'config', 'user.email', 't@example.com')
    git(work, 'config', 'user.name', 'T')
    git(work, 'remote', 'add', 'origin', str(remote))
    git(work, 'add', '-A')
    git(work, 'commit', '-q', '-m', 'seed')
    git(work, 'push', '-q', 'origin', 'atlas-2-0:atlas-2-0')
    return work, atlas, remote, base


def chapter(atlas, slug):
    """A chapter that passes the gate for the stop SLUG, built from the row of data/road.csv (the story is filler, the shape is real)."""
    row = next(r for r in csv.DictReader(open(atlas / 'data' / 'road.csv', encoding='utf8')) if r['slug'] == slug)
    titles = {r['id']: r['title'] for r in csv.DictReader(open(atlas / 'data' / 'leetcode-problems.csv', encoding='utf8'))}
    sys.path.insert(0, str(atlas / 'tools'))
    import importlib.util
    spec = importlib.util.spec_from_file_location('road_copy', atlas / 'tools' / 'road.py')
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    cls = mod.camel(slug)
    probs = row['problems'].split()
    unlocked = '\n'.join(f"- LC {p} {titles[p]} · {'anchor' if k == 0 else 'constraint'}" for k, p in enumerate(probs))
    para = ' '.join(['The reader has a long list and needs one answer from it before lunch.'] * 12)
    return f"""---
stop: {slug}
title: {row['title']}
class: {cls}
builds_on: {row['builds_on']}
ideas: {row['ideas']}
borrows:
status: draft
date: 2026-12-15
---

## The scene

{para}

## In hand

The axioms and nothing more.

## First try

{' '.join(['Try every case by hand and write each answer on paper.'] * 5)}

## The wall

{' '.join(['A thousand cases take a thousand steps and the answer arrives after lunch.'] * 5)}

## The turn

{' '.join(['Keep one number outside the loop and update it once per round.'] * 6)}

## The tool

```java
public class {cls} {{
    public static int run(int x) {{
        return x + 1;
    }}

    // ---- the checks (not part of the tool)
    public static void selfCheck() {{
        assert run(1) == 2;
        assert run(2) == 3;
    }}

    public static void main(String[] args) {{
        selfCheck();
        System.out.println(run(1));
    }}
}}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Add one | new | `{cls}.run` |

## What it costs

One step per item, so a thousand items cost a thousand steps, and the only memory it keeps is the single running number, which stays the same size however long the list grows.

## Where it came from

Nobody can say who first wrote this down, and a guess would be worse than silence. [label: unknown]

## Unlocked

{unlocked}

## The hook

{' '.join(['What if the list is not one row but many rows stacked on top of each other?'] * 3)}
"""


@test
def the_plan_is_a_valid_road_that_keeps_the_written_stops_first():
    atlas = pathlib.Path(tempfile.mkdtemp(prefix='road-plan-')) / 'atlas-2.0'
    copy_atlas(atlas)
    rc, out = tool(atlas, 'road.py', 'plan')
    assert rc == 0 and 'wrote data/road.csv' in out, out
    rows = list(csv.DictReader(open(atlas / 'data' / 'road.csv', encoding='utf8')))
    assert [r['slug'] for r in rows[:6]] == ['carry', 'long-multiplication', 'doubling', 'babylon', 'sieve', 'euclid'], rows[:6]
    assert len(rows) > 60 and all(r['ideas'] and r['problems'] for r in rows[6:]), len(rows)
    rc, out = tool(atlas, 'road.py', 'check', '--no-java')
    assert rc == 0 and '0 error(s)' in out, out
    rc, out = tool(atlas, 'road.py', 'plan')                                     # a second run changes nothing
    assert rc == 0, out
    assert list(csv.DictReader(open(atlas / 'data' / 'road.csv', encoding='utf8'))) == rows


@test
def a_road_session_runs_start_done_finish_on_its_own_branch_and_the_checker_passes_it():
    work, atlas, remote, base = protocol()
    rc, out = tool(atlas, 'road.py', 'start')
    assert rc == 0 and 'derived from the tree' in out and 'STOP 7 of' in out, out[-600:]
    br = git(work, 'rev-parse', '--abbrev-ref', 'HEAD')
    assert re.fullmatch(r'duet-job-7-\d{8}-\d{4}', br), br
    assert (atlas / 'road' / 'accumulator.md').exists()
    rc, out = tool(atlas, 'road.py', 'done', 'accumulator')                      # the empty skeleton must not pass
    assert rc == 1 and 'ERROR' in out, out
    (atlas / 'road' / 'accumulator.md').write_text(chapter(atlas, 'accumulator'), encoding='utf8')
    rc, out = tool(atlas, 'road.py', 'done', 'accumulator')
    assert rc == 0 and out.startswith('OK accumulator') and 'chapter 2 of 6' in out, out
    (base / 'unsure.txt').write_text('none\n')
    rc, out = tool(atlas, 'road.py', 'finish', '--unsure', str(base / 'unsure.txt'))
    assert rc == 0 and 'ROAD DONE · 1 chapters' in out, out
    assert 'The road' in (atlas / 'duet' / 'STATUS.md').read_text(encoding='utf8')
    git(work, 'fetch', '-q', 'origin')
    rc, out = tool(atlas, 'check_job.py', '7', 'origin/atlas-2-0', f'origin/{br}', '--no-run', '--repo', str(atlas))
    assert rc == 0 and 'every one allowed for job 7' in out, out


@test
def a_road_session_may_not_touch_the_tools_or_the_registry_and_waits_for_a_fold_unless_chained():
    work, atlas, remote, base = protocol()
    assert tool(atlas, 'road.py', 'start')[0] == 0
    (atlas / 'road' / 'accumulator.md').write_text(chapter(atlas, 'accumulator'), encoding='utf8')
    assert tool(atlas, 'road.py', 'done', 'accumulator')[0] == 0
    (base / 'unsure.txt').write_text('none\n')
    (atlas / 'data' / 'ideas.csv').write_text((atlas / 'data' / 'ideas.csv').read_text(encoding='utf8') + '\n', encoding='utf8')
    rc, out = tool(atlas, 'road.py', 'finish', '--unsure', str(base / 'unsure.txt'))
    assert rc == 1 and 'a road session may not change it' in out and 'data/ideas.csv' in out, out
    git(work, 'checkout', '--', 'atlas-2.0/data/ideas.csv')
    assert tool(atlas, 'road.py', 'finish', '--unsure', str(base / 'unsure.txt'))[0] == 0
    br = git(work, 'rev-parse', '--abbrev-ref', 'HEAD')
    git(work, 'checkout', '-q', 'atlas-2-0')
    rc, out = tool(atlas, 'road.py', 'start')
    assert rc == 1 and 'has not been folded in by the lead yet' in out and br in out, out
    board = atlas / 'AGENTS.md'
    board.write_text(re.sub(r'^(HOLD:.*)$', r'\1\nCHAIN: yes', board.read_text(encoding='utf8'), count=1, flags=re.M), encoding='utf8')
    git(work, 'commit', '-q', '-am', 'allow chaining')
    git(work, 'push', '-q', 'origin', 'atlas-2-0:atlas-2-0')
    rc, out = tool(atlas, 'road.py', 'start')
    assert rc == 0 and 'continues from' in out and br in out and 'chapter 1 of 6' in out, out[-500:]
    assert (atlas / 'road' / 'accumulator.md').exists() and not (atlas / 'road' / 'accumulator.md').read_text(encoding='utf8').startswith('---\nstop: accumulator\ntitle: Accumulator\nclass: Accumulator\nbuilds_on:\nideas: I-L0025 I-L0027 I-L0026 I-L0028\nborrows:\nstatus: draft\ndate: 2026-12-15\n---\n\n## The scene\n\n\n\n')
    assert 'STOP 8 of' in out, out[-400:]                                       # the chain goes on at the next stop


def protocol_unfinished():
    """Like protocol(), but the walk is NOT complete in this copy."""
    base = pathlib.Path(tempfile.mkdtemp(prefix='road-git-'))
    remote, work = base / 'remote.git', base / 'work'
    subprocess.run(['git', 'init', '-q', '--bare', '-b', 'atlas-2-0', str(remote)], check=True)
    work.mkdir()
    copy_atlas(work / 'atlas-2.0')
    git(work, 'init', '-q', '-b', 'atlas-2-0')
    git(work, 'config', 'user.email', 't@example.com')
    git(work, 'config', 'user.name', 'T')
    git(work, 'remote', 'add', 'origin', str(remote))
    git(work, 'add', '-A')
    git(work, 'commit', '-q', '-m', 'seed')
    git(work, 'push', '-q', 'origin', 'atlas-2-0:atlas-2-0')
    return work, work / 'atlas-2.0', remote, base


def board_line(work, atlas, line):
    """Replace the board's HOLD line with LINE and stamp the board as updated now."""
    import datetime
    board = atlas / 'AGENTS.md'
    t = board.read_text(encoding='utf8')
    now = datetime.datetime.now(datetime.timezone.utc).strftime('%Y-%m-%d %H:%M UTC')
    t = re.sub(r'Updated \d{4}-\d\d-\d\d \d\d:\d\d UTC', 'Updated ' + now, t)
    t = re.sub(r'^(HOLD|STOP):.*$', line, t, count=1, flags=re.M)
    board.write_text(t, encoding='utf8')
    git(work, 'commit', '-q', '--allow-empty', '-am', 'board')
    git(work, 'push', '-q', 'origin', 'atlas-2-0:atlas-2-0')


@test
def the_road_waits_for_the_walk_and_says_how_to_start_it_when_it_is_complete():
    work, atlas, remote, base = protocol_unfinished()
    rc, out = tool(atlas, 'road.py', 'start')
    assert rc == 1 and 'The walk is not complete' in out and 'walk.py start' in out, out[-400:]
    assert git(work, 'rev-parse', '--abbrev-ref', 'HEAD') == 'atlas-2-0'
    assert not git(work, 'branch', '--list', 'duet-job-7-*')
    rc, out = tool(atlas, 'walk.py', 'start')                                      # the walk side of the same story is tested in test_walk.py


@test
def a_stop_or_a_fresh_hold_for_the_road_refuses_and_an_old_hold_lapses():
    work, atlas, remote, base = protocol()
    board_line(work, atlas, 'STOP: 7')
    rc, out = tool(atlas, 'road.py', 'start')
    assert rc == 1 and 'has stopped the road' in out, out[-300:]
    board_line(work, atlas, 'HOLD: 7')
    rc, out = tool(atlas, 'road.py', 'start')
    assert rc == 1 and 'on hold' in out, out[-300:]
    board = atlas / 'AGENTS.md'
    board.write_text(re.sub(r'Updated \d{4}-\d\d-\d\d \d\d:\d\d UTC', 'Updated 2026-01-01 00:00 UTC', board.read_text(encoding='utf8')), encoding='utf8')
    git(work, 'commit', '-q', '--allow-empty', '-am', 'old board')
    git(work, 'push', '-q', 'origin', 'atlas-2-0:atlas-2-0')
    rc, out = tool(atlas, 'road.py', 'start')
    assert rc == 0 and 'STOP 7 of' in out, out[-300:]


@test
def a_chapter_in_the_fix_file_is_served_before_any_new_stop_until_it_has_been_changed():
    work, atlas, remote, base = protocol()
    assert tool(atlas, 'road.py', 'start')[0] == 0
    (atlas / 'road' / 'accumulator.md').write_text(chapter(atlas, 'accumulator'), encoding='utf8')
    assert tool(atlas, 'road.py', 'done', 'accumulator')[0] == 0
    fixes = atlas / 'data' / 'road-fixes.csv'
    fixes.write_text('slug,errors,date\naccumulator,javac failed: illegal start of expression,2999-01-01T00:00:00Z\n', encoding='utf8')
    rc, out = tool(atlas, 'road.py', 'next')
    assert rc == 0 and 'FIX road/accumulator.md' in out and 'illegal start of expression' in out and out.count('STOP 7 of') == 1, out[:500]
    fixes.write_text('slug,errors,date\naccumulator,javac failed: illegal start of expression,2000-01-01T00:00:00Z\n', encoding='utf8')
    rc, out = tool(atlas, 'road.py', 'next')                                       # changed since that date: it is not served again
    assert rc == 0 and 'FIX road/' not in out and 'STOP 8 of' in out, out[:300]


@test
def a_skipped_stop_is_left_for_the_next_session_and_its_dependents_wait():
    work, atlas, remote, base = protocol()
    assert tool(atlas, 'road.py', 'start')[0] == 0
    (atlas / 'road' / 'accumulator.md').write_text('---\nnot finished\n', encoding='utf8')
    rc, out = tool(atlas, 'road.py', 'skip')
    assert rc == 0 and 'Skipped accumulator' in out and 'STOP 7 of' not in out and 'chapter 1 of 6' in out, out[:600]
    assert not (atlas / 'road' / 'accumulator.md').exists()
    rows = list(csv.DictReader(open(atlas / 'data' / 'road.csv', encoding='utf8')))
    served = int(re.search(r'STOP (\d+) of', out).group(1))
    row = rows[served - 1]
    assert 'accumulator' not in row['builds_on'].split(), row                     # a stop that stands on the skipped one is not served
    rc, out = tool(atlas, 'road.py', 'next')                                       # next shows the same stop again, it does not skip
    assert rc == 0 and f'STOP {served} of' in out, out[:200]


@test
def a_class_name_never_starts_with_a_digit_or_hides_a_library_class():
    import importlib.util
    spec = importlib.util.spec_from_file_location('road_here', REAL / 'tools' / 'road.py')
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    assert [mod.camel(x) for x in ('carry', 'long-multiplication', 'binary-search')] == ['Carry', 'LongMultiplication', 'BinarySearch']
    assert mod.camel('priority-queue') == 'StopPriorityQueue' and mod.camel('hash-map') == 'StopHashMap' and mod.camel('stack') == 'StopStack'
    assert mod.camel('2d-prefix-sums') == 'Stop2dPrefixSums' and mod.camel('3-sum') == 'Stop3Sum'


@test
def an_act_with_a_written_stop_is_kept_as_it_is_and_filled_before_a_new_act_begins():
    atlas = pathlib.Path(tempfile.mkdtemp(prefix='road-acts-')) / 'atlas-2.0'
    copy_atlas(atlas)
    shutil.copy(REAL / 'road' / 'accumulator.md', atlas / 'road' / 'accumulator.md')        # a written stop in act 2
    acts_file = atlas / 'data' / 'road-acts.csv'
    acts = list(csv.DictReader(open(acts_file, encoding='utf8')))
    for a in acts:
        if a['act'] == '2':
            a['title'], a['overture'] = 'A title the writer chose', 'An overture the writer wrote.'
    with open(acts_file, 'w', encoding='utf8', newline='') as f:
        wr = csv.DictWriter(f, fieldnames=list(acts[0].keys()), lineterminator='\n')
        wr.writeheader()
        wr.writerows(acts)
    rc, out = tool(atlas, 'road.py', 'plan')
    assert rc == 0, out
    rows = list(csv.DictReader(open(atlas / 'data' / 'road.csv', encoding='utf8')))
    acts = list(csv.DictReader(open(acts_file, encoding='utf8')))
    two = [r for r in rows if r['act'] == '2']
    assert [r['step'] for r in two] == [str(n) for n in range(7, 19)], [r['step'] for r in two]          # 12 stops, the written one first
    assert next(a for a in acts if a['act'] == '2')['title'] == 'A title the writer chose'
    assert next(a for a in acts if a['act'] == '2')['overture'] == 'An overture the writer wrote.'
    assert rows[18]['act'] == '3' and [a['act'] for a in acts] == [str(n) for n in range(1, len(acts) + 1)]


@test
def where_java_is_not_installed_a_chapter_still_passes_the_gate_with_a_note_for_the_lead():
    import os
    work, atlas, remote, base = protocol()
    nojava = pathlib.Path(tempfile.mkdtemp(prefix='nojava-'))
    (nojava / 'git').symlink_to(shutil.which('git'))
    env = dict(os.environ, PATH=str(nojava))
    assert tool(atlas, 'road.py', 'start', env=env)[0] == 0
    (atlas / 'road' / 'accumulator.md').write_text(chapter(atlas, 'accumulator'), encoding='utf8')
    rc, out = tool(atlas, 'road.py', 'done', 'accumulator', env=env)
    assert rc == 0 and 'OK accumulator' in out and 'Java is not installed here' in out, out[:400]
    (base / 'unsure.txt').write_text('none\n')
    rc, out = tool(atlas, 'road.py', 'finish', '--unsure', str(base / 'unsure.txt'), env=env)
    assert rc == 0, out
    report = next((atlas / 'duet' / 'reports').glob('job-7-*.md')).read_text(encoding='utf8')
    assert 'Java is not installed here, so the code was not compiled' in report


@test
def an_act_whose_stops_all_have_chapters_is_served_for_its_header_which_is_gated_written_and_reported():
    work, atlas, remote, base = protocol()
    assert tool(atlas, 'road.py', 'start')[0] == 0
    rows = list(csv.DictReader(open(atlas / 'data' / 'road.csv', encoding='utf8')))
    for r in rows:
        if r['slug'] == 'accumulator':                          # in this copy the first new stop is an act of its own
            r['act'] = '99'
    with open(atlas / 'data' / 'road.csv', 'w', encoding='utf8', newline='') as fh:
        wr = csv.DictWriter(fh, fieldnames=list(rows[0].keys()), lineterminator='\n')
        wr.writeheader()
        wr.writerows(rows)
    acts = list(csv.DictReader(open(atlas / 'data' / 'road-acts.csv', encoding='utf8')))
    cols = list(acts[0].keys())
    acts.append({'act': '99', 'title': 'Foundations (9)', 'question': 'What does foundations add to what we already know?', 'overture': ''})
    with open(atlas / 'data' / 'road-acts.csv', 'w', encoding='utf8', newline='') as fh:
        wr = csv.DictWriter(fh, fieldnames=cols, lineterminator='\n')
        wr.writeheader()
        wr.writerows(acts)
    git(work, 'add', '-A')
    git(work, 'commit', '-q', '-m', 'test: act 99')
    (atlas / 'road' / 'accumulator.md').write_text(chapter(atlas, 'accumulator'), encoding='utf8')
    rc, out = tool(atlas, 'road.py', 'done', 'accumulator')
    assert rc == 0 and out.startswith('OK accumulator') and 'the header of act 99' in out and 'Foundations (9)' in out, out[:500]
    assert 'its hook:' in out and 'its turn:' in out and 'STOP 8 of' not in out, out[:900]
    assert 'the header of act 99' in tool(atlas, 'road.py', 'next')[1]
    bad = base / 'overture.txt'
    bad.write_text('Too short.')
    rc, out = tool(atlas, 'road.py', 'act', '99', '--title', 'Foundations (9)', '--question', 'Why', '--overture-file', str(bad))
    assert rc == 1 and 'ERROR act 99' in out and 'placeholder' in out and 'needs 60 to 220' in out, out
    rc, out = tool(atlas, 'road.py', 'act', '2', '--title', 'The row and the ledger', '--question', 'What can you answer by walking once?', '--overture-file', str(bad))
    assert rc != 0 and 'not waiting for a header' in out, out
    rc, out = tool(atlas, 'road.py', 'skip')                                    # a header can be left for the next session
    assert rc == 0 and 'STOP 8 of' in out, out[:400]
    good = base / 'good.txt'
    good.write_text(' '.join(['The reader has a running total and a loop that remembers one thing.'] * 4) + '\n\n'
                    + ' '.join(['Now the row comes back for a second look.'] * 6) + '\n')
    rc, out = tool(atlas, 'road.py', 'act', '99', '--title', 'The row and the ledger', '--question', 'What can you answer by walking the row once?', '--overture-file', str(good))
    assert rc == 0 and out.startswith('OK act 99: The row and the ledger') and 'STOP 8 of' in out, out[:500]
    now = {r['act']: r for r in csv.DictReader(open(atlas / 'data' / 'road-acts.csv', encoding='utf8'))}
    assert now['99']['title'] == 'The row and the ledger' and now['99']['overture'].count('\n\n') == 1 and now['2']['overture'] == '', now['99']
    assert 'road: the header of act 99' in git(work, 'log', '--format=%s', '-3')
    rc, out = tool(atlas, 'road.py', 'build', '--no-java', '--out', str(base / 'road.html'))
    assert rc == 0, out[:600]
    html_text = (base / 'road.html').read_text(encoding='utf8')
    assert 'The row and the ledger' in html_text and html_text.count('<p>The reader has a running total') == 1, 'overture paragraphs'
    (base / 'unsure.txt').write_text('none\n')
    rc, out = tool(atlas, 'road.py', 'finish', '--unsure', str(base / 'unsure.txt'))
    assert rc == 0, out
    report = next((atlas / 'duet' / 'reports').glob('job-7-*.md')).read_text(encoding='utf8')
    assert 'Act headers written' in report and 'act 99: The row and the ledger' in report, report


def main():
    pick = sys.argv[sys.argv.index('-k') + 1] if '-k' in sys.argv else ''
    run = [t for t in TESTS if pick in t.__name__]
    fails = 0
    for t in run:
        try:
            t()
            print(f'ok    {t.__name__}')
        except Exception:
            fails += 1
            print(f'FAIL  {t.__name__}')
            traceback.print_exc()
    print(f'{len(run) - fails}/{len(run)} passed')
    return 1 if fails else 0


if __name__ == '__main__':
    sys.exit(main())
