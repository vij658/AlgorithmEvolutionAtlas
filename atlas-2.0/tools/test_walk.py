#!/usr/bin/env python3
"""Tests for tools/walk.py (the Walk). Each test copies the real Atlas folder into a temporary tree, feeds the tool a round file,
and checks what was written or refused. Two tests run the whole Duet protocol (start, apply, finish, the check, the fold) against a
local bare repository standing in for GitHub.

  python3 -I tools/test_walk.py            run all
  python3 -I tools/test_walk.py -k cycle   run the tests whose name contains "cycle"
"""
import datetime
import csv
import hashlib
import importlib.util
import json
import os
import pathlib
import re
import shutil
import subprocess
import sys
import tempfile
import traceback

HERE = pathlib.Path(__file__).resolve().parent
REAL = HERE.parent
TESTS = []
FILES = ('data/ideas.csv', 'data/placements.csv', 'data/pipeline.csv')


def test(fn):
    TESTS.append(fn)
    return fn


def copy_atlas(d):
    """Copy the real Atlas folder, then forget which problems the Walk has already done, so every test starts at the first of them.
    The blocks stay, since the tests choose their blocks from whatever the registry holds."""
    shutil.copytree(REAL, d, ignore=shutil.ignore_patterns('__pycache__', '.git'))
    f = d / 'data' / 'placements.csv'
    with open(f, newline='', encoding='utf8') as fh:
        rd = csv.DictReader(fh)
        cols, rows = rd.fieldnames, [r for r in rd if not r['by'].startswith('walk')]
    with open(f, 'w', newline='', encoding='utf8') as fh:
        wr = csv.DictWriter(fh, fieldnames=cols, lineterminator='\n')
        wr.writeheader()
        wr.writerows(rows)
    shutil.rmtree(d / 'data' / 'walk-rounds', ignore_errors=True)
    board = d / 'AGENTS.md'                                              # the real board allows chaining; each test says so itself when it needs it
    board.write_text(re.sub(r'^CHAIN:.*\n', '', board.read_text(encoding='utf8'), flags=re.M), encoding='utf8')
    for old in (d / 'duet' / 'reports').glob('job-8-*.md'):                # reports of real sessions are not part of a test's start
        old.unlink()


def tree():
    d = pathlib.Path(tempfile.mkdtemp(prefix='walk-test-')) / 'atlas-2.0'
    copy_atlas(d)
    return d


def walk(d, *args, cwd=None):
    p = subprocess.run([sys.executable, '-I', str(d / 'tools' / 'walk.py'), *args], capture_output=True, text=True, timeout=600, cwd=str(cwd or d))
    return p.returncode, p.stdout + p.stderr


def put(d, name, text):
    p = d / 'round' / name
    p.parent.mkdir(exist_ok=True)
    p.write_text(text, encoding='utf8')
    return str(p)


def digest(d):
    return {f: hashlib.sha256((d / f).read_bytes()).hexdigest() for f in FILES}


def load(d):
    spec = importlib.util.spec_from_file_location('walk_under_test', d / 'tools' / 'walk.py')
    mod = importlib.util.module_from_spec(spec)
    sys.path.insert(0, str(d / 'tools'))
    try:
        spec.loader.exec_module(mod)
    finally:
        sys.path.pop(0)
    return mod


def queue(d, difficulty=None):
    w = load(d).Walk(d)
    return [r for r in w.queue() if difficulty is None or r['difficulty'] == difficulty]


def csv_rows(d, rel):
    with open(d / rel, newline='', encoding='utf8') as f:
        return list(csv.DictReader(f))


SEED = """BLOCK new:z1 | zeta one | foundation | | | The first test axiom, which depends on nothing.
BLOCK new:z2 | zeta two | foundation | | | The second test axiom, which depends on nothing.
BLOCK new:z3 | zeta three | foundation | | | The third test axiom, which depends on nothing.
"""


def seeded():
    """A fresh tree with three test axioms written by the lead; returns (tree, [their ids])."""
    d = tree()
    rc, out = walk(d, 'apply', put(d, 'seed.txt', SEED), '--lead', '--no-git')
    assert rc == 0, out
    return d, re.findall(r'\+ (I-L\d{4}) zeta', out)


def refuses(d, text, said, *flags):
    before = digest(d)
    rc, out = walk(d, 'apply', put(d, 'bad.txt', text), '--no-git', *flags)
    assert rc == 1, f'expected a refusal, got:\n{out}'
    assert said in out, f'expected "{said}" in:\n{out}'
    assert 'Nothing was written' in out
    assert digest(d) == before, 'a refused round changed the data files'
    return out


@test
def a_seed_makes_axioms_that_stand_alone_and_the_gate_still_passes():
    d, ax = seeded()
    assert len(ax) == 3, ax
    rows = {r['idea_id']: r for r in csv_rows(d, 'data/ideas.csv')}
    for i in ax:
        assert rows[i]['kind'] == 'foundation' and rows[i]['needs'] == '' and rows[i]['origin'] == 'lead'
    p = subprocess.run([sys.executable, '-I', str(d / 'tools' / 'atlas.py'), 'gate', '--all'], capture_output=True, text=True, cwd=str(d))
    assert p.returncode == 0, p.stdout + p.stderr


@test
def a_round_writes_blocks_placements_and_a_ledger_row_and_reuses_what_exists():
    d, (z1, z2, z3) = seeded()
    easy = queue(d, 'Easy')[:3]
    text = (f"BLOCK new:peel | zeta peel | technique | {z1} {z2} | one step feeds the other | Take one piece off and keep what is left, again and again.\n"
            f"PROBLEM {easy[0]['id']} | {z1} | anchor | | high | one axiom is enough\n"
            f"PROBLEM {easy[1]['id']} | new:peel | combo | {z3} | medium | peel, then use the third\n"
            f"PROBLEM {easy[2]['id']} | new:peel | constraint | | high | the same, with a rule added\n")
    rc, out = walk(d, 'apply', put(d, 'r.txt', text), '--lead', '--no-git')
    assert rc == 0, out
    assert 'problems walked +3' in out and 'new blocks +1' in out and 'reused' in out, out
    ideas = {r['idea_id']: r for r in csv_rows(d, 'data/ideas.csv')}
    new = [r for i, r in ideas.items() if r['name'] == 'zeta peel'][0]
    assert new['needs'] == f'{z1}|{z2}' and new['origin'] == f"walk:LC-{easy[1]['id']}" and new['kind'] == 'technique', new
    walked = [p for p in csv_rows(d, 'data/placements.csv') if p['by'] == 'walk-lead']
    assert {p['problem_id'] for p in walked} == {e['id'] for e in easy}
    assert [p for p in walked if p['problem_id'] == easy[1]['id']][0]['also_needs'] == z3
    led = [r for r in csv_rows(d, 'data/pipeline.csv') if r['idea_id'] == new['idea_id']]
    assert led and led[-1]['stage'] == 'skeleton' and led[-1]['result'] == 'ok'
    rc, out = walk(d, 'check')
    assert rc == 0 and '0 error' in out, out
    p = subprocess.run([sys.executable, '-I', str(d / 'tools' / 'atlas.py'), 'gate', '--all'], capture_output=True, text=True, cwd=str(d))
    assert p.returncode == 0, p.stdout + p.stderr


@test
def a_dry_run_checks_and_writes_nothing():
    d, (z1, z2, z3) = seeded()
    easy = queue(d, 'Easy')[0]
    before = digest(d)
    rc, out = walk(d, 'apply', put(d, 'r.txt', f"PROBLEM {easy['id']} | {z1} | anchor | | high | x\n"), '--lead', '--dry', '--no-git')
    assert rc == 0 and 'dry run' in out, out
    assert digest(d) == before


@test
def every_kind_of_mistake_is_refused_and_nothing_is_written():
    d, (z1, z2, z3) = seeded()
    easy = queue(d, 'Easy')[0]['id']
    bad = (f"BLOCK new:x | zeta bad axiom | foundation | {z1} | | an axiom with parents\n"
           f"BLOCK new:y | zeta joined | technique | {z1} {z2} | | two parents and no glue\n"
           f"BLOCK new:u | zeta unused | technique | {z1} | | nothing uses this\n"
           f"PROBLEM 99999 | {z1} | anchor | | high | no such problem\n"
           f"PROBLEM {easy} | I-Z9999 | anchor | | high | no such block\n"
           f"PROBLEM {easy} | {z1} | bogus | | sure | bad delta and confidence\n"
           f"NONSENSE line\n")
    before = digest(d)
    rc, out = walk(d, 'apply', put(d, 'bad.txt', bad), '--no-git')
    assert rc == 1 and 'Nothing was written' in out and digest(d) == before, out
    for said in ('an axiom depends on nothing', 'two or more parents need a glue', 'new:u is defined but no problem and no other block uses it', 'LC 99999 is not an algorithm problem',
                 'I-Z9999 is not a block', "delta 'bogus'", "confidence 'sure'", 'must start with BLOCK'):
        assert said in out, f'missing "{said}" in:\n{out}'


@test
def a_title_only_guess_cannot_be_called_high_confidence():
    d, (z1, z2, z3) = seeded()
    easy = queue(d, 'Easy')[0]['id']
    before = digest(d)
    rc, out = walk(d, 'apply', put(d, 'guess.txt', f"PROBLEM {easy} | {z1} | anchor | | high | title only: walk in from both ends\n"), '--no-git')
    assert rc == 1 and 'title only cannot be confidence high' in out and digest(d) == before, out
    rc, out = walk(d, 'apply', put(d, 'guess2.txt', f"PROBLEM {easy} | {z1} | anchor | | medium | title only: walk in from both ends\n"), '--no-git', '--dry')
    assert rc == 0, out


@test
def a_name_that_exists_or_is_nearly_the_same_is_refused_unless_it_is_called_distinct():
    d, (z1, z2, z3) = seeded()
    easy = queue(d, 'Easy')[:2]
    refuses(d, f"BLOCK new:a | zeta one | technique | {z2} | | a copy of an axiom's name\nPROBLEM {easy[0]['id']} | new:a | anchor | | high | x\n", 'already exists as')
    ok = (f"BLOCK new:a | zeta peel apart | technique | {z1} | | Peel one piece off.\nPROBLEM {easy[0]['id']} | new:a | anchor | | high | x\n")
    rc, out = walk(d, 'apply', put(d, 'ok.txt', ok), '--lead', '--no-git')
    assert rc == 0, out
    near = (f"BLOCK new:b | zeta peel apart again | technique | {z2} | | Peel one piece off.\nPROBLEM {easy[1]['id']} | new:b | anchor | | high | x\n")
    out = refuses(d, near, 'is very close to')
    ids = re.findall(r'(I-L\d{4}) zeta peel apart', out)
    assert ids
    rc, out = walk(d, 'apply', put(d, 'near.txt', near.replace('Peel one piece off.', 'Peel one piece off. | ' + ids[0])), '--lead', '--no-git')
    assert rc == 0, out


@test
def a_block_cannot_be_named_after_a_problem():
    d, (z1, z2, z3) = seeded()
    w = load(d).Walk(d)
    title = w.lc['1']['title']
    easy = queue(d, 'Easy')[0]['id']
    out = refuses(d, f"BLOCK new:t | {title} | technique | {z1} {z2} | one feeds the other | Take one piece off and keep the rest.\nPROBLEM {easy} | new:t | anchor | | high | x\n", 'is the title of LC 1')
    assert 'a block is an idea' in out.lower() or 'A block is an idea' in out, out


@test
def the_lead_can_rename_a_block_and_rewrite_its_meaning_and_nobody_else_can():
    d, (z1, z2, z3) = seeded()
    w = load(d).Walk(d)
    title = w.lc['1']['title']
    rows = {r['idea_id']: r for r in csv_rows(d, 'data/ideas.csv')}
    old_name = rows[z1]['name']
    before = digest(d)
    rc, out = walk(d, 'apply', put(d, 'r1.txt', f"RENAME {z1} | zeta renamed | trying as a walker\n"), '--no-git')
    assert rc == 1 and 'for the lead only' in out and digest(d) == before, out
    rc, out = walk(d, 'apply', put(d, 'r2.txt', f"RENAME {z1} | {title} | the same as a problem\n"), '--no-git', '--lead')
    assert rc == 1 and 'is the title of LC 1' in out and digest(d) == before, out
    rc, out = walk(d, 'apply', put(d, 'r3.txt', f"RENAME {z1} | {rows[z2]['name']} | the same as another block\n"), '--no-git', '--lead')
    assert rc == 1 and 'already exists' in out and digest(d) == before, out
    rc, out = walk(d, 'apply', put(d, 'r4.txt', f"RENAME {z1} | zeta renamed | a clearer name\nREMEAN {z1} | A better one-sentence meaning. | the first was thin\n"), '--no-git', '--lead')
    assert rc == 0, out
    now = {r['idea_id']: r for r in csv_rows(d, 'data/ideas.csv')}
    assert now[z1]['name'] == 'zeta renamed' and now[z1]['note'] == 'A better one-sentence meaning.' and old_name != 'zeta renamed'
    assert any(r['idea_id'] == z1 and 'renamed' in r['note'] for r in csv_rows(d, 'data/pipeline.csv')), 'the rename is not in the ledger'
    rc, out = walk(d, 'apply', put(d, 'r5.txt', f"RENAME {z1} | zeta renamed again |\n"), '--no-git', '--lead')
    assert rc == 1 and 'needs the reason' in out, out


@test
def only_the_lead_may_make_many_axioms_and_an_axiom_cannot_carry_a_medium_problem_alone():
    d, (z1, z2, z3) = seeded()
    many = ''.join(f'BLOCK new:q{k} | zeta extra {k}x | foundation | | | Another test axiom number {k}.\n' for k in range(4))
    prob = f"PROBLEM {queue(d, 'Easy')[0]['id']} | new:q0 | anchor | | high | x\n"
    refuses(d, many + prob, 'new axioms in one file')
    med = queue(d, 'Medium')[0]['id']
    refuses(d, f"PROBLEM {med} | {z1} | anchor | | high | too big for one axiom\n", 'is not solved by one axiom')


@test
def a_block_that_stands_on_nothing_is_refused_until_it_is_decomposed():
    d, (z1, z2, z3) = seeded()
    w = load(d).Walk(d)
    bare = [i for i, r in w.ideas.items() if not r['merged_into'] and r['kind'] != 'foundation' and not r['needs']][0]
    easy = queue(d, 'Easy')[0]['id']
    kind = f"KIND {bare} | technique\n" if w.ideas[bare]['kind'] == 'unknown' else ''
    out = refuses(d, f"PROBLEM {easy} | {bare} | anchor | | high | x\n", 'has no meaning yet')
    if kind:
        assert 'has no kind yet' in out and f'KIND {bare} |' in out, out
    means = kind + f"MEANS {bare} | A test meaning in one sentence.\nPROBLEM {easy} | {bare} | anchor | | high | x\n"
    refuses(d, means, 'stand on nothing yet')
    rc, out = walk(d, 'apply', put(d, 'ok.txt', f"DECOMPOSE {bare} | {z1} {z2} | joined by the test\n" + means), '--lead', '--no-git')
    assert rc == 0, out
    row = [r for r in csv_rows(d, 'data/ideas.csv') if r['idea_id'] == bare][0]
    assert row['needs'] == f'{z1}|{z2}' and row['note'].startswith('A test meaning')
    assert walk(d, 'check')[0] == 0
    out = refuses(d, f"DECOMPOSE {bare} | {z3} | again\n", 'already has parents')
    rc, out = walk(d, 'apply', put(d, 'rev.txt', f"REVISE {bare} | {z3} | | the first parents were wrong\n"), '--lead', '--no-git')
    assert rc == 0, out
    assert [r for r in csv_rows(d, 'data/ideas.csv') if r['idea_id'] == bare][0]['needs'] == z3
    refuses(d, f"MEANS {bare} | A second meaning.\n", 'A meaning is written once')


@test
def a_cycle_is_refused_even_when_it_closes_far_down():
    d, (z1, z2, z3) = seeded()
    easy = queue(d, 'Easy')[:2]
    first = (f"BLOCK new:a | zeta alpha | technique | {z1} | | Alpha.\nBLOCK new:b | zeta beta | technique | new:a | | Beta, built on alpha.\n"
             f"PROBLEM {easy[0]['id']} | new:b | anchor | | high | x\n")
    rc, out = walk(d, 'apply', put(d, 'a.txt', first), '--lead', '--no-git')
    assert rc == 0, out
    ids = {n: i for i, n in re.findall(r'\+ (I-L\d{4}) zeta (alpha|beta)', out)}
    refuses(d, f"REVISE {ids['alpha']} | {ids['beta']} | | closing the loop\n", 'would make a cycle')


@test
def a_problem_already_walked_is_refused_unless_it_is_redone_by_the_lead():
    d, (z1, z2, z3) = seeded()
    easy = queue(d, 'Easy')[0]['id']
    rc, out = walk(d, 'apply', put(d, 'a.txt', f"PROBLEM {easy} | {z1} | anchor | | high | x\n"), '--lead', '--no-git')
    assert rc == 0, out
    refuses(d, f"PROBLEM {easy} | {z2} | anchor | | high | again\n", 'is already walked', '--lead')
    rc, out = walk(d, 'apply', put(d, 'b.txt', f"PROBLEM {easy} | {z2} | anchor | | medium | a better home\n"), '--lead', '--redo', '--no-git')
    assert rc == 0, out
    rows = [p for p in csv_rows(d, 'data/placements.csv') if p['problem_id'] == easy and p['by'].startswith('walk')]
    assert [p['idea_id'] for p in rows] == [z2], rows


@test
def the_queue_starts_with_the_first_thirty_in_order_and_parks_sql_and_javascript():
    d = tree()
    mod = load(d)
    w = mod.Walk(d)
    q = w.queue()
    assert [int(r['id']) for r in q[:30]] == mod.FIRST, [r['id'] for r in q[:30]]
    assert all(r['kind'] == 'algo' for r in q)
    parked = [r for r in w.lc.values() if r['kind'] != 'algo']
    assert parked and all(r['id'] not in {x['id'] for x in q} for r in parked)
    rc, out = walk(d, 'status')
    assert rc == 0 and 'are parked' in out, out
    rc, out = walk(d, 'next', '-n', '2')
    assert rc == 0 and 'LC 2235' in out and 'Add Two Integers' in out, out


@test
def find_show_axioms_and_tree_report_what_a_walk_built():
    d, (z1, z2, z3) = seeded()
    easy = queue(d, 'Easy')[:2]
    text = (f"BLOCK new:p | zeta peel | technique | {z1} {z2} | one feeds the other | Take one piece off and keep the rest.\n"
            f"PROBLEM {easy[0]['id']} | new:p | anchor | {z3} | high | x\n")
    rc, out = walk(d, 'apply', put(d, 'a.txt', text), '--lead', '--no-git')
    assert rc == 0, out
    pid = re.search(r'(I-L\d{4}) zeta peel', out).group(1)
    rc, out = walk(d, 'show', pid)
    assert rc == 0 and 'all the way down' in out and 'zeta one' in out and f"LC {easy[0]['id']}" in out, out
    rc, out = walk(d, 'find', 'zeta', 'peel')
    assert rc == 0 and 'Take one piece off' in out, out
    rc, out = walk(d, 'find', 'piece', 'keep', 'rest')        # words that are only in the meaning
    assert rc == 0 and 'zeta peel' in out.splitlines()[0], out
    rc, out = walk(d, 'axioms')
    assert rc == 0 and 'zeta three' in out, out
    rc, out = walk(d, 'tree')
    assert rc == 0 and '## Layer 0' in out and '## Layer 1' in out and 'zeta peel' in out, out


@test
def the_tree_page_lists_the_axioms_and_the_blocks_and_never_links_a_premium_problem():
    d, (z1, z2, z3) = seeded()
    prem = [r for r in queue(d) if r['premium'] == 'yes'][0]
    easy = queue(d, 'Easy')[0]
    text = (f"BLOCK new:p | zeta peel | technique | {z1} {z2} | one feeds the other | Take one piece off and keep the rest.\n"
            f"PROBLEM {easy['id']} | new:p | anchor | {z3} | high | x\n"
            f"PROBLEM {prem['id']} | new:p | constraint | | medium | y\n")
    rc, out = walk(d, 'apply', put(d, 'a.txt', text), '--lead', '--no-git')
    assert rc == 0, out
    page = d / 'tree-test.html'
    p = subprocess.run([sys.executable, '-I', str(d / 'tools' / 'build_tree_view.py'), '--out', str(page)], capture_output=True, text=True, cwd=str(d))
    assert p.returncode == 0, p.stdout + p.stderr
    html = page.read_text(encoding='utf8')
    assert '{{' not in html and html.count('<script') == 2
    data = json.loads(re.search(r'<script id="data" type="application/json">(.*?)</script>', html, re.S).group(1).replace('<\\/', '</'))
    names = {b['name']: b for b in data['blocks']}
    assert names['zeta one']['layer'] == 0 and names['zeta one']['kind'] == 'foundation' and names['zeta peel']['layer'] == 1
    assert names['zeta peel']['parents'] == [z1, z2] and names['zeta peel']['n'] == 2
    uses = {u['lc']: u for u in names['zeta peel']['uses']}
    assert uses[easy['id']]['slug'] and uses[prem['id']]['slug'] == '' and uses[prem['id']]['title'], uses
    assert data['walked'] == 2 and data['axioms'] >= 3


# ---------------------------------------------------------------- the whole protocol against a local bare repository

def git(cwd, *args, ok=False):
    p = subprocess.run(['git', '-C', str(cwd), *args], capture_output=True, text=True)
    assert ok or p.returncode == 0, f"git {' '.join(args)}: {p.stderr}"
    return p.stdout.strip()


def protocol():
    """(work clone, Atlas folder in it, bare remote): the lead has seeded three axioms on atlas-2-0 and pushed."""
    base = pathlib.Path(tempfile.mkdtemp(prefix='walk-git-'))
    remote, work = base / 'remote.git', base / 'work'
    git(base, 'init', '-q', '--bare', '-b', 'atlas-2-0', str(remote))
    work.mkdir()
    copy_atlas(work / 'atlas-2.0')
    git(work, 'init', '-q', '-b', 'atlas-2-0')
    git(work, 'config', 'user.email', 't@example.com')
    git(work, 'config', 'user.name', 'T')
    git(work, 'remote', 'add', 'origin', str(remote))
    atlas = work / 'atlas-2.0'
    rc, out = walk(atlas, 'apply', put(atlas, 'seed.txt', SEED), '--lead', '--no-git')
    assert rc == 0, out
    ids = re.findall(r'\+ (I-L\d{4}) zeta', out)
    (atlas / 'round').rename(base / 'round')
    git(work, 'add', '-A')
    git(work, 'commit', '-q', '-m', 'seed')
    git(work, 'branch', 'main')
    git(work, 'push', '-q', 'origin', 'atlas-2-0:atlas-2-0', 'main:main')
    return work, atlas, remote, ids, base


def unsure(base, text='none\n'):
    p = base / 'unsure.txt'
    p.write_text(text, encoding='utf8')
    return str(p)


@test
def a_session_runs_start_apply_finish_on_its_own_branch_and_the_checker_passes_it():
    work, atlas, remote, (z1, z2, z3), base = protocol()
    rc, out = walk(atlas, 'start')
    assert rc == 0, out
    br = git(work, 'rev-parse', '--abbrev-ref', 'HEAD')
    assert re.fullmatch(r'duet-job-8-\d{8}-\d{4}', br), br
    assert 'NEXT 12 of' in out and 'zeta one' in out, out
    easy = queue(atlas, 'Easy')[:2]
    text = (f"BLOCK new:peel | zeta peel | technique | {z1} {z2} | one feeds the other | Take one piece off and keep the rest.\n"
            f"PROBLEM {easy[0]['id']} | new:peel | anchor | | high | x\nPROBLEM {easy[1]['id']} | {z3} | anchor | | high | y\n")
    rc, out = walk(atlas, 'apply', put(base, 'r.txt', text))
    assert rc == 0 and 'SAVED committed and pushed' in out and 'round 1 of 8' in out, out
    assert git(work, 'ls-remote', '--heads', 'origin', br).split()[0] == git(work, 'rev-parse', 'HEAD')
    assert git(work, 'ls-remote', 'origin', 'refs/heads/main').split()[0] == git(work, 'rev-parse', 'main'), 'main moved'
    assert git(work, 'ls-remote', 'origin', 'refs/heads/atlas-2-0').split()[0] == git(work, 'rev-parse', 'atlas-2-0'), 'atlas-2-0 moved'
    rounds = list((atlas / 'data' / 'walk-rounds').glob('*-r01.txt'))
    assert len(rounds) == 1 and 'zeta peel' in rounds[0].read_text(encoding='utf8')
    rc, out = walk(atlas, 'finish', '--unsure', unsure(base, 'LC 1 | peel | thin\n'))
    assert rc == 0 and 'WALK DONE' in out, out
    rep = list((atlas / 'duet' / 'reports').glob(f"job-8-{br[len('duet-job-8-'):]}.md"))
    assert len(rep) == 1, rep
    txt = rep[0].read_text(encoding='utf8')
    assert '2 problems walked this session' in txt and 'zeta peel' in txt and '| LC 1 | peel | thin |' in txt, txt
    git(work, 'fetch', '-q', 'origin')
    p = subprocess.run([sys.executable, '-I', str(atlas / 'tools' / 'check_job.py'), '8', 'origin/atlas-2-0', f'origin/{br}', '--repo', str(atlas), '--no-tests'],
                       capture_output=True, text=True)
    assert p.returncode == 0, p.stdout + p.stderr
    assert 'walk    ok' in p.stdout, p.stdout


@test
def the_lead_reads_a_walk_branch_with_review_and_a_session_cannot_use_the_lead_flags():
    work, atlas, remote, (z1, z2, z3), base = protocol()
    assert walk(atlas, 'start')[0] == 0
    br = git(work, 'rev-parse', '--abbrev-ref', 'HEAD')
    easy = queue(atlas, 'Easy')[:2]
    text = (f"BLOCK new:peel | zeta peel | technique | {z1} {z2} | one feeds the other | Take one piece off and keep the rest.\n"
            f"PROBLEM {easy[0]['id']} | new:peel | anchor | | low | x\nPROBLEM {easy[1]['id']} | {z3} | anchor | | high | y\n")
    out = walk(atlas, 'apply', put(base, 'x.txt', text), '--lead')[1]
    assert 'for the lead only' in out, out
    out = walk(atlas, 'apply', put(base, 'x.txt', text), '--redo')[1]
    assert 'for the lead only' in out, out
    rc, out = walk(atlas, 'apply', put(base, 'r.txt', text))
    assert rc == 0, out
    git(work, 'fetch', '-q', 'origin')
    rc, out = walk(atlas, 'review', '--head', f'origin/{br}')
    assert rc == 0 and 'new blocks +1' in out and 'zeta peel' in out and 'built from: zeta one, zeta two' in out, out
    assert 'LOW LC' in out and 'most used' in out and 'AXIOM ALONE' not in out, out


@test
def a_second_walk_waits_until_the_lead_has_folded_the_first_and_then_continues_with_new_ids():
    work, atlas, remote, (z1, z2, z3), base = protocol()
    assert walk(atlas, 'start')[0] == 0
    br = git(work, 'rev-parse', '--abbrev-ref', 'HEAD')
    easy = queue(atlas, 'Easy')[:2]
    rc, out = walk(atlas, 'apply', put(base, 'r.txt', f"BLOCK new:peel | zeta peel | technique | {z1} | | Peel.\nPROBLEM {easy[0]['id']} | new:peel | anchor | | high | x\n"))
    assert rc == 0, out
    first_id = int(re.search(r'\+ I-W(\d{4}) zeta peel', out).group(1))      # the real registry may already hold walk blocks
    assert walk(atlas, 'finish', '--unsure', unsure(base))[0] == 0
    git(work, 'checkout', '-q', 'atlas-2-0')
    rc, out = walk(atlas, 'start')
    assert rc == 1 and 'has not been folded in by the lead yet' in out and br in out, out
    git(work, 'merge', '-q', '--no-ff', '-m', 'fold', br)
    git(work, 'push', '-q', 'origin', 'atlas-2-0:atlas-2-0')
    rc, out = walk(atlas, 'start')
    assert rc == 0, out
    br2 = git(work, 'rev-parse', '--abbrev-ref', 'HEAD')
    assert br2 != br and re.fullmatch(r'duet-job-8-\d{8}-\d{4}(-r\d+)?', br2), br2
    rc, out = walk(atlas, 'apply', put(base, 'r2.txt', f"BLOCK new:more | zeta more | technique | {z2} | | More.\nPROBLEM {easy[1]['id']} | new:more | anchor | | high | y\n"))
    assert rc == 0 and f'+ I-W{first_id + 1:04d} zeta more' in out, out


@test
def the_board_can_hold_the_walk_and_a_walk_cannot_start_off_its_branch_or_apply_off_a_walk_branch():
    work, atlas, remote, (z1, z2, z3), base = protocol()
    agents = atlas / 'AGENTS.md'
    t = agents.read_text(encoding='utf8')
    assert 'HOLD:' in t
    now = datetime.datetime.now(datetime.timezone.utc).strftime('%Y-%m-%d %H:%M')
    t = re.sub(r'Updated \d{4}-\d\d-\d\d \d\d:\d\d UTC', f'Updated {now} UTC', t)
    agents.write_text(re.sub(r'^HOLD:.*$', 'HOLD: 1 8', t, count=1, flags=re.M), encoding='utf8')
    rc, out = walk(atlas, 'start')
    assert rc == 1 and 'on hold by the lead' in out, out
    git(work, 'checkout', '--', 'atlas-2.0/AGENTS.md')
    git(work, 'checkout', '-q', '-b', 'scratch')
    rc, out = walk(atlas, 'start')
    assert rc == 1 and 'Start from the atlas-2-0 branch' in out, out
    git(work, 'checkout', '-q', 'atlas-2-0')
    easy = queue(atlas, 'Easy')[0]['id']
    rc, out = walk(atlas, 'apply', put(base, 'r.txt', f"PROBLEM {easy} | {z1} | anchor | | high | x\n"))
    assert rc == 1 and 'A walk is written on its own branch' in out, out


@test
def finish_refuses_a_branch_that_touched_a_file_a_walk_may_not_change_or_has_no_unsure_list():
    work, atlas, remote, (z1, z2, z3), base = protocol()
    assert walk(atlas, 'start')[0] == 0
    easy = queue(atlas, 'Easy')[0]['id']
    assert walk(atlas, 'apply', put(base, 'r.txt', f"PROBLEM {easy} | {z1} | anchor | | high | x\n"))[0] == 0
    rc, out = walk(atlas, 'finish', '--unsure', str(base / 'missing.txt'))
    assert rc == 1 and 'Write ' in out and 'unsure' in out, out
    (atlas / 'tools' / 'atlas.py').write_text((atlas / 'tools' / 'atlas.py').read_text(encoding='utf8') + '\n# touched\n', encoding='utf8')
    rc, out = walk(atlas, 'finish', '--unsure', unsure(base))
    assert rc == 1 and 'not allowed for the walk' in out and 'tools/atlas.py' in out, out
    git(work, 'checkout', '--', 'atlas-2.0/tools/atlas.py')
    (atlas / 'notes.txt').write_text('stray', encoding='utf8')
    rc, out = walk(atlas, 'finish', '--unsure', unsure(base))
    assert rc == 1 and 'notes.txt' in out, out


@test
def rounds_stop_after_eight_and_a_chain_is_allowed_only_when_the_board_says_so():
    work, atlas, remote, (z1, z2, z3), base = protocol()
    assert walk(atlas, 'start')[0] == 0
    br = git(work, 'rev-parse', '--abbrev-ref', 'HEAD')
    q = queue(atlas, 'Easy')[:9]
    last = ''
    for k in range(8):
        rc, last = walk(atlas, 'apply', put(base, f'r{k}.txt', f"PROBLEM {q[k]['id']} | {z1} | anchor | | high | x\n"))
        assert rc == 0, last
    assert 'STOP  8 rounds done' in last, last
    assert walk(atlas, 'finish', '--unsure', unsure(base))[0] == 0
    git(work, 'checkout', '-q', 'atlas-2-0')
    rc, out = walk(atlas, 'start')
    assert rc == 1 and 'has not been folded' in out, out
    agents = atlas / 'AGENTS.md'
    t = agents.read_text(encoding='utf8')
    agents.write_text(re.sub(r'^(HOLD:.*)$', r'\1\nCHAIN: yes', t, count=1, flags=re.M), encoding='utf8')
    git(work, 'commit', '-q', '-am', 'allow chaining')
    git(work, 'push', '-q', 'origin', 'atlas-2-0:atlas-2-0')
    rc, out = walk(atlas, 'start')
    assert rc == 0 and 'allows chaining' in out and br in out, out
    rc, out = walk(atlas, 'apply', put(base, 'rn.txt', f"PROBLEM {q[8]['id']} | {z1} | anchor | | high | x\n"))
    assert rc == 0 and 'round 1 of 8' in out, out


@test
def a_hold_lapses_when_the_board_is_old_and_a_stop_never_lapses():
    work, atlas, remote, (z1, z2, z3), base = protocol()
    agents = atlas / 'AGENTS.md'
    t = agents.read_text(encoding='utf8')
    old_stamp = (datetime.datetime.now(datetime.timezone.utc) - datetime.timedelta(minutes=90)).strftime('%Y-%m-%d %H:%M')
    t = re.sub(r'Updated \d{4}-\d\d-\d\d \d\d:\d\d UTC', f'Updated {old_stamp} UTC', t)
    held = re.sub(r'^HOLD:.*$', 'HOLD: 1 8', t, count=1, flags=re.M)
    agents.write_text(re.sub(r'^(HOLD:.*)$', r'\1\nSTOP: all', held, count=1, flags=re.M), encoding='utf8')
    rc, out = walk(atlas, 'start')
    assert rc == 1 and 'owner has stopped the walk' in out, out               # only the owner's stop is for good
    agents.write_text(held, encoding='utf8')
    git(work, 'commit', '-q', '-am', 'a hold the lead left behind')
    rc, out = walk(atlas, 'start')
    assert rc == 0 and 'Branch duet-job-8-' in out, out                       # the lead went away and left a hold: Duet goes on


@test
def a_walk_branch_the_lead_has_left_unfolded_for_a_while_is_continued_without_asking():
    work, atlas, remote, (z1, z2, z3), base = protocol()
    assert walk(atlas, 'start')[0] == 0
    br = git(work, 'rev-parse', '--abbrev-ref', 'HEAD')
    easy = queue(atlas, 'Easy')[:2]
    assert walk(atlas, 'apply', put(base, 'r.txt', f"PROBLEM {easy[0]['id']} | {z1} | anchor | | high | x\n"))[0] == 0
    assert walk(atlas, 'finish', '--unsure', unsure(base))[0] == 0
    git(work, 'checkout', '-q', 'atlas-2-0')
    rc, out = walk(atlas, 'start')
    assert rc == 1 and 'has not been folded in by the lead yet' in out, out   # a lead that is only a minute late is waited for
    old = (datetime.datetime.now(datetime.timezone.utc) - datetime.timedelta(minutes=40)).strftime('%Y-%m-%dT%H:%M:%S+0000')
    env = dict(os.environ, GIT_COMMITTER_DATE=old, GIT_AUTHOR_DATE=old)
    subprocess.run(['git', '-C', str(work), 'checkout', '-q', br], check=True)
    subprocess.run(['git', '-C', str(work), 'commit', '-q', '--amend', '--no-edit', '--date', old], check=True, env=env)
    subprocess.run(['git', '-C', str(work), 'push', '-q', '-f', 'origin', f'{br}:{br}'], check=True)       # a test remote, never the real one
    git(work, 'checkout', '-q', 'atlas-2-0')
    rc, out = walk(atlas, 'start')
    assert rc == 0 and 'is away' in out and br in out and 'Never push atlas-2-0 or main' in out, out
    br2 = git(work, 'rev-parse', '--abbrev-ref', 'HEAD')
    assert br2 != br and git(work, 'merge-base', '--is-ancestor', br, br2, ok=True) is not None
    git(work, 'checkout', '-q', 'atlas-2-0')                                   # the lead changes an instruction file while the chain runs
    (atlas / 'duet' / 'LEAD-NOTES.md').write_text('a note from the lead\n', encoding='utf8')
    git(work, 'add', '-A')
    git(work, 'commit', '-q', '-m', 'lead note')
    git(work, 'push', '-q', 'origin', 'atlas-2-0:atlas-2-0')
    git(work, 'branch', '-q', '-D', br2)
    rc, out = walk(atlas, 'start')
    assert rc == 0 and 'were merged into this chain' in out and (atlas / 'duet' / 'LEAD-NOTES.md').exists(), out
    br2 = git(work, 'rev-parse', '--abbrev-ref', 'HEAD')
    rc, out = walk(atlas, 'apply', put(base, 'r2.txt', f"PROBLEM {easy[1]['id']} | {z1} | anchor | | high | y\n"))
    assert rc == 0, out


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
