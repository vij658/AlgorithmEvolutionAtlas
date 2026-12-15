#!/usr/bin/env python3
"""Tests for tools/atlas.py. Each test builds a small tree in a temporary folder, runs the real command line against it,
and checks what came back. Nothing here touches data/.

  python3 -I tools/test_atlas.py            run all
  python3 -I tools/test_atlas.py -k stale   run the tests whose name contains "stale"
"""
import csv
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
ATLAS = HERE / 'atlas.py'
REG_COLS = ['id', 'name', 'kind', 'item_kind', 'items', 'key', 'where', 'visibility', 'licence', 'status', 'as_of', 'check',
            'joins_to', 'how_used', 'limits']
LC = [
    ['1', 'Two Sum', 'two-sum', 'Easy', 'no', 'algo', 'O(n)', 'O(n)', 'Hash Table'],
    ['3', 'Longest Substring Without Repeating Characters', 'longest-substring', 'Medium', 'no', 'algo', 'O(n)', 'O(1)', 'Sliding Window; Hash Table'],
    ['239', 'Sliding Window Maximum', 'sliding-window-maximum', 'Hard', 'no', 'algo', 'O(n)', 'O(k)', 'Sliding Window; Mono Deque'],
    ['340', 'Longest Substring with At Most K Distinct Characters', 'longest-k-distinct', 'Hard', 'yes', 'algo', 'O(n)', 'O(k)', ''],
    ['643', 'Maximum Average Subarray I', 'max-average-subarray', 'Easy', 'no', 'algo', 'O(n)', 'O(1)', 'Sliding Window'],
    ['704', 'Binary Search', 'binary-search', 'Easy', 'no', 'algo', 'O(log n)', 'O(1)', 'Binary Search'],
]
A1000 = [
    ['A1000-0001', '1', 'Array Manipulation', 'Windows', 'Fixed window'],
    ['A1000-0002', '1', 'Array Manipulation', 'Windows', 'Variable window'],
    ['A1000-0003', '1', 'Array Manipulation', 'Windows', 'Window maximum with a deque'],
    ['A1000-0004', '2', 'Searching', 'Binary', 'Binary Search'],
    ['A1000-0005', '3', 'Queues', 'Deques', 'Window max via deque'],
]


def write_csv(path, header, rows):
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, 'w', newline='', encoding='utf8') as f:
        w = csv.writer(f, lineterminator='\n')
        w.writerow(header)
        w.writerows(rows)


def reg_row(i, name, where, items, status='extracted', check='csv_rows', vis='public'):
    return [i, name, 'list', 'item', str(items), 'id', where, vis, 'test', status, '2026-12-13', check, '', 'test', 'test']


def make_tree(extra_a1000=()):
    root = pathlib.Path(tempfile.mkdtemp(prefix='atlas-test-'))
    write_csv(root / 'data/leetcode-problems.csv', ['id', 'title', 'slug', 'difficulty', 'premium', 'kind', 'time', 'space', 'tags'], LC)
    a = A1000 + list(extra_a1000)
    write_csv(root / 'data/a1000-items.csv', ['item_id', 'category_no', 'category', 'subcategory', 'name'], a)
    write_csv(root / 'data/crosswalk-a1000-lc.csv', ['from_dim', 'from_id', 'to_dim', 'to_id', 'match', 'confidence'],
              [['D03', 'A1000-0004', 'D01', '704', 'exact-title', 'high']])
    write_csv(root / 'data/dimensions.csv', REG_COLS, [
        reg_row('D01', 'LeetCode problem list', 'data/leetcode-problems.csv', len(LC)),
        reg_row('D02', 'Upstream tags', 'data/leetcode-problems.csv', 5, check='csv_nonempty:tags@kind=algo'),
        reg_row('D03', 'Algorithms 1000', 'data/a1000-items.csv', len(a), status='crosswalked'),
    ])
    return root


def run(root, *args):
    p = subprocess.run([sys.executable, '-I', '-B', str(ATLAS), '--root', str(root), *args], capture_output=True, text=True)
    return p.returncode, p.stdout + p.stderr


def must(cond, msg):
    if not cond:
        raise AssertionError(msg)


def ok(root, *args):
    rc, out = run(root, *args)
    must(rc == 0, f'{args} should succeed, got {rc}:\n{out}')
    return out


def bad(root, *args, said=''):
    rc, out = run(root, *args)
    must(rc != 0, f'{args} should fail but exited 0:\n{out}')
    must(said in out, f'{args} failed, but not with "{said}":\n{out}')
    return out


def seeded():
    root = make_tree()
    ok(root, 'seed')
    return root


def card_text(hash_, iid='I-A0001', name='Fixed window', **over):
    parts = {
        'Need': 'You want a figure for every run of k neighbours, and runs overlap almost completely.',
        'Wall': 'Re-reading k items for each of n starts is n times k steps, 10^9 at n = 10^5 and k = 10^4.',
        'Fix': 'Keep the answer for the current run and swap one element in and one out per step.',
        'Invariant': 'The stored state always describes exactly the k elements in view.',
        'Cost': 'O(n) time and O(1) space when the state is a total.',
        'Cues': '- A fixed length is given.\n- The question is about a total or a count.',
        'Problems': '| LC | Title | Delta | Why |\n|---|---|---|---|\n| 3 | Longest Substring Without Repeating Characters | structure | The state is a table of counts.\n| 643 | Maximum Average Subarray I | anchor | The plain case with one running total. |',
        'History': '- Nothing in the registered inputs says who first did this. [label: unknown]',
        'Dimensions': '- D01: the problem list confirms the titles used here.\n- D02: the tag is sparse and was not used to choose problems.',
    }
    # keep the problem table well formed
    parts['Problems'] = ('| LC | Title | Delta | Why |\n|---|---|---|---|\n'
                         '| 3 | Longest Substring Without Repeating Characters | structure | The state is a table of counts. |\n'
                         '| 643 | Maximum Average Subarray I | anchor | The plain case with one running total. |')
    parts.update(over)
    fm = f'---\nid: {iid}\nname: {name}\npack_hash: {hash_}\nstatus: draft\ndate: 2026-12-13\n---\n\n'
    return fm + '\n\n'.join(f'## {k}\n{v}' for k, v in parts.items() if v is not None) + '\n'


def put_card(root, text, iid='I-A0001'):
    p = root / 'data' / 'ideas' / f'{iid}.md'
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(text, encoding='utf8')
    return p


def pack_hash(root, iid='I-A0001'):
    return ok(root, 'pack', iid, '--hash').strip()


def link_for_card(root):
    """Give I-A0001 the hits the good card talks about (D01 and D02)."""
    ok(root, 'link', 'I-A0001', 'D01', '643', '--role', 'is')
    ok(root, 'link', 'I-A0001', 'D02', 'tag:Sliding Window', '--role', 'names')


def good(root):
    link_for_card(root)
    ok(root, 'needs', 'I-A0001', '--none')
    return put_card(root, card_text(pack_hash(root)))


TESTS = []


def test(fn):
    TESTS.append(fn)
    return fn


# ------------------------------------------------------------------ seed and pack

@test
def seed_builds_ideas_and_links():
    root = make_tree()
    out = ok(root, 'seed')
    must('ideas 5 (5 new)' in out, out)
    ids = list(csv.DictReader(open(root / 'data/ideas.csv')))
    must(len(ids) == 5 and ids[0]['idea_id'] == 'I-A0001', ids)
    must(ids[3]['kind'] == 'problem', 'the idea named like a problem should be kind problem')
    links = list(csv.DictReader(open(root / 'data/idea-links.csv')))
    got = {(l['idea_id'], l['dim'], l['item_id']) for l in links}
    must(('I-A0004', 'D01', '704') in got, 'crosswalk row should become a D01 link')
    must(('I-A0004', 'D02', 'tag:Binary Search') in got, 'exact tag name should become a D02 link')
    out2 = ok(root, 'seed')
    must('0 new' in out2 and 'none' in out2, 'seed twice must add nothing: ' + out2)


@test
def pack_is_deterministic_and_complete():
    root = seeded()
    a, b = ok(root, 'pack', 'I-A0004'), ok(root, 'pack', 'I-A0004')
    must(a == b, 'two packs of the same idea differ')
    for need in ('D01 LeetCode problem list: HIT 1', 'D02 Upstream tags: HIT 1', 'D03 Algorithms 1000: HIT 1', 'WHERE category 2 Searching'):
        must(need in a, f'pack lacks "{need}":\n{a}')
    must(pack_hash(root, 'I-A0004') in a.splitlines()[0], 'header lacks the hash')


@test
def pack_hash_ignores_siblings_and_rendering():
    root = seeded()
    h = pack_hash(root, 'I-A0001')
    write_csv(root / 'data/a1000-items.csv', ['item_id', 'category_no', 'category', 'subcategory', 'name'],
              A1000 + [['A1000-0006', '1', 'Array Manipulation', 'Windows', 'A new neighbour']])
    ok(root, 'seed')
    must(pack_hash(root, 'I-A0001') == h, 'a new sibling must not change the hash')


@test
def pack_shows_unknown_and_private_apart():
    root = seeded()
    write_csv(root / 'private/data/dimensions-private.csv', REG_COLS, [reg_row('P01', 'Third party sheet (secret)', 'private/data/x.csv', 0, status='planned', check='none', vis='private')])
    out = ok(root, 'pack', 'I-A0001')
    must('PRIVATE inputs' in out and 'P01' in out, out)
    h1 = pack_hash(root)
    shutil.rmtree(root / 'private')
    must(pack_hash(root) == h1, 'private inputs must not change the hash, or cards would not move between repositories')


# ------------------------------------------------------------------ needs, links, merge, place

@test
def needs_rejects_cycles_without_writing():
    root = seeded()
    ok(root, 'needs', 'I-A0002', 'I-A0001', '--glue', 'adds a rule')
    before = (root / 'data/ideas.csv').read_bytes()
    bad(root, 'needs', 'I-A0001', 'I-A0002', '--glue', 'x', said='cycle')
    must((root / 'data/ideas.csv').read_bytes() == before, 'a rejected change must leave the file alone')
    bad(root, 'needs', 'I-A0001', 'I-A0001', '--glue', 'x', said='itself')
    bad(root, 'needs', 'I-A0001', 'I-A9999', '--glue', 'x', said='not an idea')
    bad(root, 'needs', 'I-A0003', 'I-A0001', 'I-A0002', said='glue')


@test
def needs_batch_is_all_or_nothing():
    root = seeded()
    before = (root / 'data/ideas.csv').read_bytes()
    write_csv(root / 'batch.csv', ['idea_id', 'needs', 'glue'], [['I-A0002', 'I-A0001', 'g'], ['I-A0003', 'I-A7777', 'g']])
    bad(root, 'needs', '--batch', str(root / 'batch.csv'), said='not an idea')
    must((root / 'data/ideas.csv').read_bytes() == before, 'one bad row must stop the whole batch')
    write_csv(root / 'batch.csv', ['idea_id', 'needs', 'glue'], [['I-A0002', 'I-A0001', 'g'], ['I-A0003', 'I-A0001|I-A0002', 'both']])
    out = ok(root, 'needs', '--batch', str(root / 'batch.csv'))
    must('2 idea(s) updated' in out, out)
    must('level 2' in ok(root, 'pack', 'I-A0003'), 'level should be 1 + the deepest parent')


@test
def link_validates_and_is_idempotent():
    root = seeded()
    bad(root, 'link', 'I-A0001', 'D01', '99999', said='no item')
    bad(root, 'link', 'I-A0001', 'D77', 'x', said='not a registered dimension')
    bad(root, 'link', 'I-A0001', 'D01', '643', '--role', 'owns', said='role')
    ok(root, 'link', 'I-A0001', 'D01', '643', '--role', 'is')
    must('1 already there' in ok(root, 'link', 'I-A0001', 'D01', '643', '--role', 'is'), 'a repeated link must not be added twice')


@test
def merge_moves_links_and_parents():
    root = seeded()
    ok(root, 'needs', 'I-A0002', 'I-A0005', '--glue', 'uses the deque')
    ok(root, 'merge', 'I-A0005', 'I-A0003', '--note', 'same idea')
    ideas = {r['idea_id']: r for r in csv.DictReader(open(root / 'data/ideas.csv'))}
    must(ideas['I-A0005']['merged_into'] == 'I-A0003', 'merged_into not set')
    must(ideas['I-A0002']['needs'] == 'I-A0003', 'a parent that was merged away must be replaced by the kept idea')
    must('A1000-0005' in ok(root, 'pack', 'I-A0003'), 'the kept idea should see the merged idea\'s links')
    must('MERGED into I-A0003' in ok(root, 'pack', 'I-A0005'), 'the merged idea should say where it went')
    bad(root, 'merge', 'I-A0003', 'I-A0005', said='itself')
    bad(root, 'merge', 'I-A0005', 'I-A0001', said='already merged')


@test
def merge_refuses_when_a_card_exists():
    root = seeded()
    ok(root, 'needs', 'I-A0002', '--none')
    put_card(root, card_text('x', iid='I-A0002', name='Variable window'), iid='I-A0002')
    bad(root, 'merge', 'I-A0002', 'I-A0001', said='already has a card')


@test
def place_validates():
    root = seeded()
    bad(root, 'place', 'I-A0001', '9999', 'anchor', said='no problem')
    bad(root, 'place', 'I-A0001', '643', 'central', said='delta')
    ok(root, 'place', 'I-A0001', '643', 'anchor')
    must('PLACED PROBLEMS 1' not in ok(root, 'pack', 'I-A0002'), 'a placement belongs to one idea')
    must('PLACED PROBLEMS 1' in ok(root, 'pack', 'I-A0001'), 'the placement should show in the pack')


# ------------------------------------------------------------------ gate

@test
def good_card_passes_and_stays_fresh():
    root = seeded()
    p = good(root)
    out = ok(root, 'gate', str(p))
    must('pass' in out, out)
    ok(root, 'log', 'I-A0001', 'card', 'ok')
    must('0 stale' in ok(root, 'gate', '--all'), 'writing the card must not make it stale')


def mutate(root, old, new, said, count=1):
    p = good(root)
    t = p.read_text(encoding='utf8')
    must(old in t, f'test card has no "{old}"')
    p.write_text(t.replace(old, new, count), encoding='utf8')
    bad(root, 'gate', str(p), said=said)


@test
def gate_rejects_an_invented_problem():
    mutate(seeded(), '| 643 |', '| 99999 |', 'no problem number 99999')


@test
def gate_rejects_a_wrong_title():
    mutate(seeded(), 'Maximum Average Subarray I', 'Max Average Subarray', "not 'Max Average Subarray'")


@test
def gate_rejects_a_bad_delta():
    mutate(seeded(), '| anchor |', '| central |', 'delta')


@test
def gate_rejects_a_missing_section():
    mutate(seeded(), '## Wall', '## Walls', 'missing section "## Wall"')


@test
def gate_rejects_unlabelled_history():
    mutate(seeded(), ' [label: unknown]', '', 'lacks [label')


@test
def gate_rejects_documented_history_without_a_source():
    mutate(seeded(), '[label: unknown]', '[label: documented]', 'needs [src')


@test
def gate_accepts_documented_history_with_a_source():
    root = seeded()
    p = good(root)
    p.write_text(p.read_text(encoding='utf8').replace('[label: unknown]', '[label: documented] [src: A. Author, A Book, 1999]'), encoding='utf8')
    ok(root, 'gate', str(p))


@test
def gate_rejects_a_long_quotation():
    q = '"' + ' '.join(['word'] * 16) + '"'
    mutate(seeded(), 'Need\n', f'Need\n{q} ', '16 words')


@test
def gate_allows_a_short_quotation():
    root = seeded()
    p = good(root)
    p.write_text(p.read_text(encoding='utf8').replace('## Need\n', '## Need\nThe phrase "slide the window" is common. ', 1), encoding='utf8')
    ok(root, 'gate', str(p))


@test
def gate_rejects_a_hit_dimension_left_out():
    mutate(seeded(), '- D02: the tag is sparse and was not used to choose problems.', '', 'D02')


@test
def gate_rejects_too_many_words():
    mutate(seeded(), '## Cues', '## Cues\n' + ' '.join(['filler'] * 700) + '\n\n## Cues2', '650')


@test
def gate_rejects_a_wrong_name_and_file():
    root = seeded()
    p = good(root)
    t = p.read_text(encoding='utf8')
    p.write_text(t.replace('name: Fixed window', 'name: Something else'), encoding='utf8')
    bad(root, 'gate', str(p), said="name must be exactly 'Fixed window'")
    p.write_text(t.replace('id: I-A0001', 'id: I-A0002'), encoding='utf8')
    bad(root, 'gate', str(p), said='must be named')


@test
def gate_rejects_a_card_for_a_merged_idea():
    root = seeded()
    ok(root, 'merge', 'I-A0005', 'I-A0003')
    put_card(root, card_text('x', iid='I-A0005', name='Window max via deque'), iid='I-A0005')
    bad(root, 'gate', str(root / 'data/ideas/I-A0005.md'), said='merged into I-A0003')


@test
def gate_keeps_private_inputs_out_of_a_public_card():
    root = seeded()
    write_csv(root / 'private/data/dimensions-private.csv', REG_COLS, [reg_row('P01', 'Third party sheet (secret)', 'private/data/x.csv', 0, status='planned', check='none', vis='private')])
    p = good(root)
    p.write_text(p.read_text(encoding='utf8').replace('## Need\n', '## Need\nThe third party sheet puts this at pattern 29. ', 1), encoding='utf8')
    bad(root, 'gate', str(p), said='private input P01')
    p.write_text(card_text(pack_hash(root)).replace('## Need\n', '## Need\nSee P01. ', 1), encoding='utf8')
    bad(root, 'gate', str(p), said='private input P01')


@test
def gate_wants_a_private_note_for_a_private_hit():
    root = seeded()
    write_csv(root / 'private/data/dimensions-private.csv', REG_COLS, [reg_row('P01', 'Third party sheet (secret)', 'private/data/x.csv', 0, status='planned', check='none', vis='private')])
    ok(root, 'link', 'I-A0001', 'P01', 'pattern-29')
    p = good(root)
    bad(root, 'gate', str(p), said='private hit on P01')
    side = root / 'private/ideas/I-A0001.md'
    side.parent.mkdir(parents=True)
    side.write_text('## Dimensions\n- P01: the sheet puts this at pattern 29.\n', encoding='utf8')
    p.write_text(card_text(pack_hash(root)), encoding='utf8')
    ok(root, 'gate', str(p))


# ------------------------------------------------------------------ staleness, ledger, next

@test
def a_changed_input_makes_the_card_stale():
    root = seeded()
    p = good(root)
    ok(root, 'gate', str(p))
    ok(root, 'link', 'I-A0001', 'D01', '239', '--role', 'uses')
    bad(root, 'gate', str(p), said='not the current pack')
    out = ok(root, 'gate', str(p), '--public')
    must('warning' in out and 'not the current pack' in out, 'in --public mode stale is a warning: ' + out)
    out = ok(root, 'next', 'redo', '-n', '5')
    must('I-A0001' in out and '1 card(s) are stale' in out, out)


@test
def a_parent_card_change_makes_the_child_stale():
    root = seeded()
    ok(root, 'needs', 'I-A0001', '--none')
    put_card(root, card_text('x', iid='I-A0001'), iid='I-A0001')
    ok(root, 'needs', 'I-A0002', 'I-A0001', '--glue', 'adds a rule')
    ok(root, 'link', 'I-A0002', 'D01', '3', '--role', 'uses')
    ok(root, 'link', 'I-A0002', 'D02', 'tag:Sliding Window')
    h = pack_hash(root, 'I-A0002')
    p1 = root / 'data/ideas/I-A0001.md'
    p1.write_text(p1.read_text(encoding='utf8').replace('Keep the answer for the current run', 'Remember what the run says'), encoding='utf8')
    must(pack_hash(root, 'I-A0002') != h, 'a changed Fix sentence in the parent must change the child\'s hash')


@test
def ledger_and_next_follow_each_other():
    root = seeded()
    must('nothing left' not in ok(root, 'next', 'skeleton', '-n', '2'), 'a fresh tree has skeleton work')
    out = ok(root, 'next', 'skeleton', '-n', '2')
    must('I-A0001' in out and 'I-A0002' in out, out)
    ok(root, 'needs', 'I-A0001', '--none')
    must('I-A0001' not in ok(root, 'next', 'skeleton', '-n', '5').split('batch:')[1], 'a finished skeleton row must leave the queue')
    must('I-A0001' in ok(root, 'next', 'card'), 'an idea with a skeleton and no card is ready for a card')
    ok(root, 'log', 'I-A0001', 'card', 'ok')
    bad(root, 'log', 'I-A0001', 'dance', 'ok', said='stage is one of')
    bad(root, 'log', 'I-A9999', 'card', 'ok', said='not an idea')
    rows = list(csv.DictReader(open(root / 'data/pipeline.csv')))
    must([r['stage'] for r in rows] == ['skeleton', 'card'], rows)


@test
def next_card_waits_for_parents():
    root = seeded()
    ok(root, 'needs', 'I-A0001', '--none')
    ok(root, 'needs', 'I-A0002', 'I-A0001', '--glue', 'g')
    out = ok(root, 'next', 'card', '-n', '5')
    must('I-A0001' in out and 'I-A0002' not in out, 'a child must wait until its parent has a card:\n' + out)
    must('I-A0002' in ok(root, 'next', 'card', '-n', '5', '--any'), '--any ignores the wait')


@test
def gate_all_catches_broken_tables():
    root = seeded()
    p = root / 'data/idea-links.csv'
    t = p.read_text(encoding='utf8')
    p.write_text(t + 'I-A0001,D01,99999,is,seed,high,test\n', encoding='utf8')
    bad(root, 'gate', '--all', said='no item 99999')
    p.write_text(t, encoding='utf8')
    ok(root, 'gate', '--all')
    q = root / 'data/ideas.csv'
    t = q.read_text(encoding='utf8')
    q.write_text(t.replace('I-A0002,Variable window,unknown,1,Array Manipulation,Windows,D03:A1000-0002,,', 'I-A0002,Variable window,unknown,1,Array Manipulation,Windows,D03:A1000-0002,I-A0002,'), encoding='utf8')
    bad(root, 'gate', '--all', said='needs itself')


@test
def status_runs():
    root = seeded()
    good(root)
    out = ok(root, 'status')
    must('ideas 5' in out and 'cards 1' in out, out)


# ------------------------------------------------------------------ find, candidates, set aside, verify

@test
def find_and_candidates_rank_by_words():
    root = seeded()
    out = ok(root, 'find', 'window')
    must('I-A0001' in out and 'I-A0002' in out and 'I-A0004' not in out, out)
    out = ok(root, 'candidates', 'D02', '--size', '10')
    must('tag:Sliding Window' in out, out)
    must('tag:Binary Search' not in out, 'a tag that is already linked must not come up again:\n' + out)
    out = ok(root, 'candidates', 'D01', '--size', '10')
    must('#643 Maximum Average Subarray I' in out and '#704' not in out, 'problem 704 is already linked to an idea:\n' + out)


@test
def set_aside_removes_an_item_from_the_queue():
    root = seeded()
    must('tag:Hash Table' in ok(root, 'candidates', 'D02', '--size', '10'), 'the tag should be open')
    ok(root, 'link', '--none', 'D02', 'tag:Hash Table', '--note', 'no idea of ours')
    must('tag:Hash Table' not in ok(root, 'candidates', 'D02', '--size', '10'), 'a set-aside tag must not come back')
    bad(root, 'link', '--none', 'D02', 'tag:No Such Tag', said='no item')
    ok(root, 'place', '--none', '1')
    must('#1 Two Sum' not in ok(root, 'candidates', 'D01', '--size', '10'), 'a set-aside problem must not come back')


@test
def placing_a_problem_closes_it_and_shows_in_the_pack():
    root = seeded()
    ok(root, 'place', 'I-A0001', '643', 'anchor', '--confidence', 'high')
    must('#643' not in ok(root, 'candidates', 'D01', '--size', '10'), 'a placed problem is no longer open')
    write_csv(root / 'rows.csv', ['problem_id', 'idea_id', 'delta', 'also_needs', 'confidence', 'by'], [['3', 'I-A0002', 'constraint', '', 'medium', 'test'], ['239', 'I-A0003', 'combo', 'I-A0001', 'high', 'test']])
    ok(root, 'place', '--batch', str(root / 'rows.csv'))
    must('#239 Sliding Window Maximum (H) combo' in ok(root, 'pack', 'I-A0003'), 'batch placements should show in the pack')


@test
def verify_marks_a_card_and_the_fix_queue_works():
    root = seeded()
    p = good(root)
    ok(root, 'log', 'I-A0001', 'card', 'ok')
    bad(root, 'verify', 'I-A0001', 'fail', said='--note')
    ok(root, 'verify', 'I-A0001', 'fail', '--note', 'the Wall number is wrong')
    out = ok(root, 'next', 'fix')
    must('I-A0001' in out and 'the Wall number is wrong' in out, out)
    must('I-A0001' not in ok(root, 'next', 'verify').split('\n', 1)[1], 'a card that failed its check waits for a fix; it is not offered to another checker first')
    ok(root, 'log', 'I-A0001', 'card', 'ok')
    must('I-A0001' in ok(root, 'next', 'verify'), 'once the card is rewritten it goes back to the checkers')
    must('I-A0001' not in ok(root, 'next', 'fix').split('\n', 1)[1], 'after a new card row the idea leaves the fix queue')
    ok(root, 'verify', 'I-A0001', 'ok')
    must('status: verified' in p.read_text(encoding='utf8'), 'verify ok must flip the status')
    ok(root, 'gate', str(p))
    must('I-A0001' not in ok(root, 'next', 'verify'), 'a verified card is not waiting for a check')


@test
def a_card_redone_after_it_passed_is_checked_again():
    root = seeded()
    good(root)
    ok(root, 'log', 'I-A0001', 'card', 'ok')
    ok(root, 'verify', 'I-A0001', 'ok')
    must('I-A0001' not in ok(root, 'next', 'verify'), 'a verified card is not waiting for a check')
    ok(root, 'link', 'I-A0001', 'D01', '239', '--role', 'uses')
    put_card(root, card_text(pack_hash(root)))
    ok(root, 'log', 'I-A0001', 'card', 'ok')
    out = ok(root, 'next', 'verify')
    must('I-A0001' in out.split('\n', 1)[1], 'a card rewritten after an earlier version passed must be offered for checking again:\n' + out)
    ok(root, 'verify', 'I-A0001', 'ok')
    must('I-A0001' not in ok(root, 'next', 'verify'), 'once the new version passes it leaves the queue')


@test
def a_card_cannot_claim_verified_by_itself():
    root = seeded()
    p = good(root)
    p.write_text(p.read_text(encoding='utf8').replace('status: draft', 'status: verified'), encoding='utf8')
    bad(root, 'gate', str(p), said='no "verify ok" row')
    bad(root, 'gate', '--all', said='no "verify ok" row')


@test
def verify_ok_is_refused_for_a_card_that_fails_the_gate():
    root = seeded()
    p = good(root)
    p.write_text(p.read_text(encoding='utf8').replace('| 643 |', '| 99999 |'), encoding='utf8')
    bad(root, 'verify', 'I-A0001', 'ok', said='cannot be marked verified')
    must('status: draft' in p.read_text(encoding='utf8'), 'the card must stay a draft')


@test
def a_verified_card_goes_stale_when_an_input_changes():
    root = seeded()
    p = good(root)
    ok(root, 'verify', 'I-A0001', 'ok')
    ok(root, 'link', 'I-A0001', 'D01', '239', '--role', 'uses')
    out = bad(root, 'gate', str(p), said='not the current pack')
    must('verified against an older pack' in out, out)


@test
def links_to_private_inputs_never_reach_the_public_file():
    root = seeded()
    write_csv(root / 'private/data/dimensions-private.csv', REG_COLS, [reg_row('P01', 'Third party sheet (secret)', 'private/data/x.csv', 0, status='planned', check='none', vis='private')])
    ok(root, 'link', 'I-A0001', 'P01', 'pattern-29')
    ok(root, 'link', 'I-A0001', 'D01', '643', '--role', 'is')
    pub = (root / 'data/idea-links.csv').read_text(encoding='utf8')
    prv = (root / 'private/data/idea-links-private.csv').read_text(encoding='utf8')
    must('P01' not in pub and 'pattern-29' not in pub, 'a private link leaked into the public file:\n' + pub)
    must('pattern-29' in prv, prv)
    must('P01' in ok(root, 'pack', 'I-A0001') and 'HIT 1' in ok(root, 'pack', 'I-A0001'), 'the private link should show in the pack')
    must('0 error' in ok(root, 'gate', '--all'), 'the whole tree should still pass')
    # what a public repository would hold: no private folder at all
    shutil.rmtree(root / 'private')
    ok(root, 'gate', '--all')
    # a hand-edited public file with a private link is caught when the private registry is present
    write_csv(root / 'private/data/dimensions-private.csv', REG_COLS, [reg_row('P01', 'Third party sheet (secret)', 'private/data/x.csv', 0, status='planned', check='none', vis='private')])
    p = root / 'data/idea-links.csv'
    p.write_text(p.read_text(encoding='utf8') + 'I-A0002,P01,pattern-30,names,judged,medium,test\n', encoding='utf8')
    bad(root, 'gate', '--all', said='belong in data/idea-links-private.csv')


@test
def two_blind_passes_agree_or_dispute():
    root = seeded()
    write_csv(root / 'a.csv', ['idea_id', 'needs', 'glue'], [['I-A0001', '', ''], ['I-A0002', 'I-A0001', 'adds a rule'], ['I-A0003', 'I-A0001|I-A0002', 'joins them']])
    write_csv(root / 'b.csv', ['idea_id', 'needs', 'glue'], [['I-A0001', '', ''], ['I-A0002', 'I-A0001', 'other words'], ['I-A0003', 'I-A0001', 'one parent only']])
    before = (root / 'data/ideas.csv').read_bytes()
    ok(root, 'needs', '--batch', str(root / 'a.csv'), '--propose', 'passA')
    ok(root, 'needs', '--batch', str(root / 'b.csv'), '--propose', 'passB')
    must((root / 'data/ideas.csv').read_bytes() == before, 'a proposal must not change ideas.csv')
    must('I-A0001' in ok(root, 'next', 'skeleton', '-n', '5'), 'proposals do not count as done')
    out = ok(root, 'needs', '--compare', 'passA', 'passB')
    must('in both 3; same parents 2 (67%); different 1' in out and 'I-A0003' in out, out)
    out = ok(root, 'needs', '--merge', 'passA', 'passB')
    must('applied 2 agreed' in out and '1 disputed' in out, out)
    ideas = {r['idea_id']: r for r in csv.DictReader(open(root / 'data/ideas.csv'))}
    must(ideas['I-A0002']['needs'] == 'I-A0001' and ideas['I-A0003']['needs'] == '', 'only agreed rows are applied')
    must('I-A0003' in ok(root, 'next', 'skeleton', '-n', '5'), 'a disputed idea stays in the queue')
    must('I-A0003' in (root / 'data/proposals/needs-disputed.csv').read_text(encoding='utf8'), 'the dispute is written down')
    bad(root, 'needs', '--compare', 'passA', 'nope', said='no proposal called nope')


@test
def a_proposal_that_would_cycle_is_refused():
    root = seeded()
    write_csv(root / 'a.csv', ['idea_id', 'needs', 'glue'], [['I-A0001', 'I-A0002', 'g'], ['I-A0002', 'I-A0001', 'g']])
    bad(root, 'needs', '--batch', str(root / 'a.csv'), '--propose', 'passA', said='cycle')
    must(not (root / 'data/proposals/needs-passA.csv').exists(), 'nothing may be written')


@test
def index_and_skeleton_listing_help_a_session():
    root = seeded()
    out = ok(root, 'index')
    must('# 1 Array Manipulation > Windows' in out and 'I-A0001 Fixed window' in out and 'I-A0005' in out, out)
    must('I-A0004' not in ok(root, 'index', '--cat', '1'), '--cat limits the list')
    ok(root, 'link', 'I-A0002', 'D02', 'tag:Sliding Window')
    out = ok(root, 'next', 'skeleton', '-n', '5')
    must('I-A0002' in out and '[Sliding Window]' in out, 'the listing should show what is linked:\n' + out)
    write_csv(root / 'a.csv', ['idea_id', 'needs', 'glue'], [['I-A0001', '', ''], ['I-A0002', 'I-A0001', 'g']])
    ok(root, 'needs', '--batch', str(root / 'a.csv'), '--propose', 'passA')
    out = ok(root, 'next', 'skeleton', '-n', '5', '--proposal', 'passA')
    must('I-A0001' not in out and 'I-A0002' not in out and 'I-A0003' in out, 'ideas already in my proposal should not come up again:\n' + out)


@test
def gate_wants_a_number_in_the_wall():
    mutate(seeded(), 'Re-reading k items for each of n starts is n times k steps, 10^9 at n = 10^5 and k = 10^4.', 'Re-reading the items for each start is slow when the input is big.', 'Wall needs a number')


@test
def a_new_proposal_name_starts_empty():
    root = seeded()
    out = ok(root, 'next', 'skeleton', '-n', '3', '--proposal', 'fresh')
    must('has no rows yet' in out and 'I-A0001' in out, 'the first call of a new pass must list ideas, not fail:\n' + out)
    bad(root, 'needs', '--compare', 'fresh', 'fresher', said='no proposal called fresh')


DOC_FILES = ['CLAUDE.md', 'AGENTS.md', 'README.md', 'PIPELINE.md', 'ATLAS-2.0.md', 'templates/card.md']


@test
def every_command_in_the_docs_parses_and_every_script_named_exists():
    """The prompts a Duet session is handed are only as good as the commands in them. Run each one through the real parser."""
    import contextlib
    import io
    import re
    import shlex
    sys.path.insert(0, str(HERE))
    import atlas
    import job
    parser = atlas.make_parser()
    jparser = job.make_parser()
    base = HERE.parent
    files = ([base / f for f in DOC_FILES] + sorted((base / 'duet').glob('*.md')) + sorted((base / 'duet' / 'jobs').glob('*.md'))
             + sorted((base / 'duet' / 'templates').glob('*.md')))
    seen, problems = 0, []
    for f in files:
        if not f.exists():
            continue
        text = f.read_text(encoding='utf8')
        for name in sorted(set(re.findall(r'tools/([A-Za-z0-9_]+\.py)', text))):
            if not (base / 'tools' / name).exists():
                problems.append(f'{f.name} names tools/{name}, which is not in this tree')
        for ln in text.splitlines():
            for m in re.finditer(r'python3 -I tools/atlas\.py([^`]*)', ln):
                tail = m.group(1).strip()
                if not tail or tail.startswith('-h') or any(c in tail for c in '[]|') or '...' in tail:
                    continue  # a usage shape with optional parts, not a command to type
                seen += 1
                err = io.StringIO()
                try:
                    with contextlib.redirect_stderr(err):
                        parser.parse_args(['--root', 'x', *shlex.split(tail, comments=True)])
                except (SystemExit, ValueError) as e:
                    last = (err.getvalue().strip().splitlines() or [str(e)])[-1]
                    problems.append(f'{f.name}: atlas.py {tail}  ->  {last}')
            for m in re.finditer(r'python3 -I tools/job\.py([^`]*)', ln):
                tail = m.group(1).strip()
                if not tail or tail.startswith('-h') or any(c in tail for c in '[]|') or '...' in tail:
                    continue
                seen += 1
                err = io.StringIO()
                try:
                    with contextlib.redirect_stderr(err):
                        jparser.parse_args(shlex.split(tail, comments=True))
                except (SystemExit, ValueError) as e:
                    last = (err.getvalue().strip().splitlines() or [str(e)])[-1]
                    problems.append(f'{f.name}: job.py {tail}  ->  {last}')
    must(seen >= 20, f'only {seen} commands found in the docs; the search is probably broken')
    must(not problems, 'the docs show commands that do not work:\n' + '\n'.join(problems))


@test
def a_stale_draft_is_not_offered_to_the_checker():
    root = seeded()
    good(root)
    must('I-A0001' in ok(root, 'next', 'verify', '-n', '3'), 'a fresh draft is offered for checking')
    ok(root, 'link', 'I-A0001', 'D01', '239', '--role', 'uses')
    out = ok(root, 'next', 'verify', '-n', '3')
    must('0 card(s) waiting' in out and 'out of date' in out and 'I-A0001' in out, 'a stale draft must go to redo, not to the checker:\n' + out)
    bad(root, 'verify', 'I-A0001', 'ok', said='not the current pack')


@test
def the_pack_names_each_placed_problem_and_marks_unchecked_ones():
    root = seeded()
    ok(root, 'place', 'I-A0001', '239', 'combo', '--confidence', 'high')
    ok(root, 'place', 'I-A0001', '643', 'anchor', '--confidence', 'low')
    out = ok(root, 'pack', 'I-A0001')
    must('#643 Maximum Average Subarray I (E) anchor [low]' in out, out)
    must('#239 Sliding Window Maximum (H) combo' in out and '#239 Sliding Window Maximum (H) combo [' not in out, out)
    must(out.index('#643') < out.index('#239'), 'anchors come before combos:\n' + out)


@test
def a_card_that_features_an_unchecked_placement_is_warned_until_a_checker_passes_it():
    root = seeded()
    ok(root, 'place', 'I-A0001', '643', 'anchor', '--confidence', 'low')
    p = good(root)
    out = ok(root, 'gate', str(p))
    must('placed under this idea with low confidence' in out, out)
    out = ok(root, 'verify', 'I-A0001', 'ok')
    must('1 unchecked placement(s)' in out, out)
    must('low confidence' not in ok(root, 'gate', str(p)), 'the warning should end once a checker passes the card')
    must('0 stale' in ok(root, 'gate', '--all'), 'confirming a placement must not make the card stale')


@test
def a_wrong_placement_can_be_taken_back_and_the_card_goes_stale():
    root = seeded()
    ok(root, 'place', 'I-A0001', '643', 'anchor')
    p = good(root)
    ok(root, 'gate', str(p))
    bad(root, 'place', '--drop', '643', 'I-A0001', said='say why')
    bad(root, 'place', '--drop', '99999', '--note', 'x', said='has no placement')
    ok(root, 'place', '--drop', '643', 'I-A0001', '--note', 'it shows a different idea')
    must('643' not in (root / 'data/placements.csv').read_text(encoding='utf8'), 'the row must be gone')
    must('dropped the placement of #643' in (root / 'data/pipeline.csv').read_text(encoding='utf8'), 'the ledger must keep the reason')
    bad(root, 'gate', str(p), said='not the current pack')


@test
def placements_of_a_merged_idea_follow_it():
    root = seeded()
    ok(root, 'place', 'I-A0002', '643', 'anchor')
    ok(root, 'merge', 'I-A0002', 'I-A0001', '--note', 'same idea')
    must('#643 Maximum Average Subarray I' in ok(root, 'pack', 'I-A0001'), 'the kept idea should show the placement')


def _git(repo, *a):
    p = subprocess.run(['git', '-c', 'user.name=t', '-c', 'user.email=t@t', '-C', str(repo), *a], capture_output=True, text=True)
    must(p.returncode == 0, 'git ' + ' '.join(a) + ' failed: ' + p.stderr)
    return p.stdout


def _job_repo(with_tools=False):
    """A real git repository holding the synthetic tree, with the branch atlas-2-0 as the base."""
    root = seeded()
    if with_tools:
        (root / 'tools').mkdir(exist_ok=True)
        for f in ('atlas.py', 'dims.py'):
            shutil.copy(HERE / f, root / 'tools' / f)
    _git(root, 'init', '-q')
    _git(root, 'checkout', '-q', '-b', 'atlas-2-0')
    _git(root, 'add', '-A')
    _git(root, 'commit', '-q', '-m', 'base')
    return root


def _job_branch(root, name, edits):
    """edits maps a path to the text to append, or to None to delete the file."""
    _git(root, 'checkout', '-q', '-b', name, 'atlas-2-0')
    for rel, text in edits.items():
        p = root / rel
        if text is None:
            p.unlink()
            continue
        p.parent.mkdir(parents=True, exist_ok=True)
        with open(p, 'a', encoding='utf8') as f:
            f.write(text)
    _git(root, 'add', '-A')
    _git(root, 'commit', '-q', '-m', name)
    _git(root, 'checkout', '-q', 'atlas-2-0')


def _check_job(root, key, head, *extra):
    p = subprocess.run([sys.executable, '-I', '-B', str(HERE / 'check_job.py'), key, 'atlas-2-0', head, '--repo', str(root), *extra],
                       capture_output=True, text=True)
    return p.returncode, p.stdout + p.stderr


@test
def a_job_branch_may_touch_only_what_its_job_may_touch():
    if not shutil.which('git'):
        return
    root = _job_repo()
    _job_branch(root, 'good', {'data/link-none.csv': 'D02,tag:X,t,2026-12-14,n\n', 'duet/reports/job-1.md': 'done\n'})
    rc, out = _check_job(root, '1', 'good', '--no-run')
    must(rc == 0 and 'every one allowed' in out, out)
    _job_branch(root, 'evil', {'tools/atlas.py': '# changed\n', 'rows.csv': 'a,b\n', 'data/ideas.csv': None, 'duet/reports/job-1.md': 'done\n'})
    rc, out = _check_job(root, '1', 'evil', '--no-run')
    must(rc == 1 and 'tools/atlas.py' in out and 'rows.csv' in out and 'deleted' in out and 'Do not merge' in out, out)
    must('job-1.md' not in out.split('may not:')[1], 'the job\'s own report is allowed and must not be listed:\n' + out)
    _job_branch(root, 'plc', {'data/placements.csv': 'x\n'})
    must(_check_job(root, '3', 'plc', '--no-run')[0] == 0, 'placements belong to job 3')
    rc, out = _check_job(root, '1', 'plc', '--no-run')
    must(rc == 1 and 'data/placements.csv' in out, 'but not to job 1:\n' + out)
    _job_branch(root, 'wrongreport', {'duet/reports/job-2-passB.md': 'x\n'})
    must(_check_job(root, '2-passA', 'wrongreport', '--no-run')[0] == 1, 'a job may only write its own report')
    _git(root, 'branch', 'same', 'atlas-2-0')
    rc, out = _check_job(root, '1', 'same', '--no-run')
    must(rc == 1 and 'changed nothing' in out, out)


@test
def check_job_runs_the_gate_in_a_copy_and_refuses_a_branch_that_breaks_it():
    if not shutil.which('git'):
        return
    root = _job_repo(with_tools=True)
    _job_branch(root, 'fine', {'duet/reports/job-0.md': 'worked\n'})
    rc, out = _check_job(root, '0', 'fine', '--no-tests')
    must(rc == 0 and 'gate    ok' in out and 'safe to merge' in out, out)
    _job_branch(root, 'broken', {'data/idea-links.csv': 'I-A9999,D02,tag:Array,names,judged,low,t\n', 'duet/reports/job-1.md': 'x\n'})
    rc, out = _check_job(root, '1', 'broken', '--no-tests')
    must(rc == 1 and 'FAILED' in out and 'do not merge' in out, out)
    must(_git(root, 'status', '--short').strip() == '', 'checking must leave the repository clean')


@test
def a_merge_of_two_passes_ignores_ideas_that_were_merged_away_meanwhile():
    root = seeded()
    for name in ('passA', 'passB'):
        f = root / f'{name}.csv'
        write_csv(f, ['idea_id', 'needs', 'glue'], [['I-A0002', 'I-A0001', ''], ['I-A0003', '', '']])
        ok(root, 'needs', '--batch', str(f), '--propose', name)
    ok(root, 'merge', 'I-A0002', 'I-A0004', '--note', 'the same idea listed twice')
    out = ok(root, 'needs', '--merge', 'passA', 'passB')
    must('ignored the rows of 1 idea(s) merged away' in out and 'I-A0002' in out and 'applied 1 agreed' in out, out)


# ------------------------------------------------------------------ the page that shows the Atlas (views/atlas.html)

VIEW = HERE / 'build_atlas_view.py'


def _view(root, *extra, name='atlas.html'):
    out = pathlib.Path(root) / 'out' / name
    p = subprocess.run([sys.executable, '-I', '-B', str(VIEW), '--root', str(root), '--out', str(out), *extra], capture_output=True, text=True)
    must(p.returncode == 0, f'the viewer build failed:\n{p.stdout}{p.stderr}')
    return out.read_text(encoding='utf8')


def _blob(page):
    m = re.search(r'<script id="data" type="application/json">(.*?)</script>', page, re.S)
    must(m, 'the page has no data block')
    return json.loads(m.group(1)), m.group(1)


def _by_id(page):
    return {r['id']: r for r in _blob(page)[0]['ideas']}


@test
def the_atlas_view_carries_every_idea_input_and_stage():
    root = seeded()
    page = _view(root)
    d, _ = _blob(page)
    live = [r for r in d['ideas'] if 'm' not in r]
    must(len(d['ideas']) == 5 and len(live) == 5, 'one record for each idea')
    must(all(r['id'].startswith('I-A') and r['n'] and r['c'] and r['s'] and r['lv'] is None for r in live), live)
    must([x['id'] for x in d['dims']] == ['D01', 'D02', 'D03'], d['dims'])
    must(list(d['stages']) == ['seed', 'resolve', 'skeleton', 'card', 'verify', 'publish'], list(d['stages']))
    must(d['meta']['public'] is True and d['meta']['problems'] == len(LC), d['meta'])
    must('/*__DATA__*/' not in page, 'the slot for the data must be filled')
    d3 = {x['id']: x for x in d['dims']}['D03']
    must(d3['nl'] == 5 and d3['ni'] == 5, d3)


@test
def the_atlas_view_is_the_same_every_time_and_changes_no_data():
    root = seeded()
    snap = lambda: {str(p.relative_to(root)): p.read_bytes() for p in (root / 'data').rglob('*') if p.is_file()}
    before = snap()
    a, b = _view(root), _view(root, name='again.html')
    must(a == b, 'two builds of the same data differ')
    must(snap() == before, 'building the view must not change any data file')
    p = subprocess.run([sys.executable, '-I', '-B', str(VIEW), '--root', str(root)], capture_output=True, text=True)
    must(p.returncode == 0 and (root / 'views' / 'atlas.html').read_text(encoding='utf8') == a, 'the default output is views/atlas.html')


@test
def the_atlas_view_cannot_be_broken_by_what_a_card_says():
    root = seeded()
    ideas = root / 'data' / 'ideas.csv'
    ideas.write_text(ideas.read_text(encoding='utf8').replace('Fixed window', 'Fixed </script><b>x</b> window'), encoding='utf8')
    link_for_card(root)
    ok(root, 'needs', 'I-A0001', '--none')
    hostile = '- </script><script>window.pwned=1</script> <!-- and \u2028 and & and "q" and `code`'
    put_card(root, card_text(pack_hash(root), Cues=hostile))
    page = _view(root)
    d, raw = _blob(page)
    must('<' not in raw and '\u2028' not in raw and '\u2029' not in raw, 'nothing in the data block may end the script or open a comment')
    must(page.count('<script') == 2 and page.count('</script>') == 2, 'only the two script blocks of the template may exist')
    must('<!--' not in page, 'no comment opener may reach the page')
    r = {x['id']: x for x in d['ideas']}['I-A0001']
    must('</script><script>window.pwned=1</script>' in r['cd']['secs']['Cues'], 'the card text must come back exactly as written')
    must(r['n'] == 'Fixed </script><b>x</b> window', r['n'])


@test
def the_public_atlas_view_leaves_private_inputs_out_and_the_private_one_shows_them():
    root = seeded()
    write_csv(root / 'private/data/dimensions-private.csv', REG_COLS,
              [reg_row('P01', 'Third party sheet (secret)', 'private/data/x.csv', 0, status='planned', check='none', vis='private')])
    write_csv(root / 'private/data/idea-links-private.csv', ['idea_id', 'dim', 'item_id', 'role', 'match', 'confidence', 'by'],
              [['I-A0001', 'P01', 'secret-item-xyz', 'names', 'judged', 'high', 'test']])
    pub = _view(root)
    must('P01' not in pub and 'secret-item-xyz' not in pub and 'Third party sheet' not in pub, 'a public build must carry nothing private')
    must(_blob(pub)[0]['meta']['public'] is True, 'a public build says so')
    prv = _view(root, '--private', name='private.html')
    must('secret-item-xyz' in prv and 'Third party sheet (secret)' in prv, 'a private build shows the private link and input')
    must(_blob(prv)[0]['meta']['public'] is False, 'a private build says so, so the page can warn')


@test
def the_atlas_view_marks_stale_cards_failed_checks_and_ideas_without_parents_yet():
    root = seeded()
    good(root)
    r = _by_id(_view(root))
    must(r['I-A0001']['lv'] == 0 and r['I-A0001']['nd'] == [], r['I-A0001'])
    must(r['I-A0002']['lv'] is None, 'an idea the skeleton stage has not reached has no level; it must not read as level 0')
    must(r['I-A0001']['cd']['stale'] is False and r['I-A0001']['cd']['st'] == 'draft' and 'ck' not in r['I-A0001'], r['I-A0001'])
    ok(root, 'link', 'I-A0001', 'D01', '3', '--role', 'uses')
    must(_by_id(_view(root))['I-A0001']['cd']['stale'] is True, 'a card whose inputs changed must read as stale')
    ok(root, 'log', 'I-A0001', 'verify', 'fail', '--note', 'the cost line is wrong')
    must(_by_id(_view(root, name='b.html'))['I-A0001']['ck'] == 'fail', 'a failed check must show')
    ok(root, 'log', 'I-A0001', 'verify', 'ok')
    must(_by_id(_view(root, name='c.html'))['I-A0001']['ck'] == 'ok', 'the last verify result wins')


@test
def the_atlas_view_shows_parents_placements_and_merged_ideas():
    root = seeded()
    ok(root, 'needs', 'I-A0001', '--none')
    ok(root, 'needs', 'I-A0002', 'I-A0001', '--glue', 'adds a rule')
    ok(root, 'place', 'I-A0002', '643', 'anchor')
    ok(root, 'merge', 'I-A0003', 'I-A0001', '--note', 'the same idea listed twice')
    d, _ = _blob(_view(root))
    r = {x['id']: x for x in d['ideas']}
    must(r['I-A0002']['nd'] == ['I-A0001'] and r['I-A0002']['lv'] == 1 and r['I-A0002']['gl'] == 'adds a rule', r['I-A0002'])
    must([p[:2] for p in r['I-A0002']['pl']] == [['643', 'anchor']], r['I-A0002'].get('pl'))
    must(d['lcs']['643'][0] == 'Maximum Average Subarray I', 'a placed problem must be named')
    must(r['I-A0003']['m'] == 'I-A0001' and r['I-A0003']['n'] and not ({'cd', 'ln', 'nd', 'pl'} & set(r['I-A0003'])),
         'a merged idea keeps its id and name and points to the one kept, with nothing of its own: ' + str(r['I-A0003']))
    must(d['meta']['merged'] == 1, d['meta'])


@test
def the_atlas_view_loads_nothing_from_outside_and_sends_nothing_out():
    page = _view(seeded())
    for word in ('<script src', '<link', '<img', '<iframe', '<form', '@import', 'url(', 'fetch(', 'XMLHttpRequest', 'sendBeacon',
                 'WebSocket', 'import(', 'eval(', 'new Function', 'document.write'):
        must(word not in page, f'the page must not contain "{word}"')
    must(re.search(r'\b(src|action|data)\s*=\s*["\']?https?:', page) is None, 'no external reference in the markup')


# ------------------------------------------------------------------ the Duet job tool (tools/job.py)

JOB_TOOLS = ['atlas.py', 'dims.py', 'check_job.py', 'job.py', 'build_atlas_view.py', 'atlas_view_template.html']


def _job_world(prefix='', prep=None):
    """A synthetic tree with the tools, the job cards and the templates, committed on atlas-2-0 in a git repository, and a bare
    repository standing in for GitHub. With a prefix the tree sits in a subfolder of the repository, as the real layout does.
    Returns (the tree, the pretend GitHub, a folder that holds the job tool's state and temp files)."""
    tree = seeded()
    if prep:
        prep(tree)
    (tree / 'tools').mkdir(exist_ok=True)
    for f in JOB_TOOLS:
        shutil.copy(HERE / f, tree / 'tools' / f)
    shutil.copytree(HERE.parent / 'duet' / 'jobs', tree / 'duet' / 'jobs')
    shutil.copytree(HERE.parent / 'duet' / 'templates', tree / 'duet' / 'templates')
    (tree / 'templates').mkdir(exist_ok=True)
    shutil.copy(HERE.parent / 'templates' / 'card.md', tree / 'templates' / 'card.md')
    (tree / '.gitignore').write_text('__pycache__/\n*.pyc\n', encoding='utf8')
    base = pathlib.Path(tempfile.mkdtemp(prefix='atlas-world-'))
    top = base / 'work'
    if prefix:
        top.mkdir()
        shutil.move(str(tree), str(top / prefix))
        (top / 'book').mkdir()
        (top / 'book' / 'chapter.md').write_text('the book\n', encoding='utf8')
        dest = top / prefix
    else:
        shutil.move(str(tree), str(top))
        dest = top
    _git(top, 'init', '-q')
    _git(top, 'checkout', '-q', '-b', 'atlas-2-0')
    _git(top, 'add', '-A')
    _git(top, 'commit', '-q', '-m', 'base')
    remote = base / 'github.git'
    _git(base, 'init', '-q', '--bare', str(remote))
    _git(top, 'remote', 'add', 'origin', str(remote))
    _git(top, 'push', '-q', 'origin', 'atlas-2-0')
    (base / 'tmp').mkdir()
    return dest, remote, base


def _job(world, *args):
    dest, remote, base = world
    env = dict(os.environ, TMPDIR=str(base / 'tmp'), ATLAS_JOB_STATE=str(base / 'tmp'))
    p = subprocess.run([sys.executable, '-I', '-B', str(dest / 'tools' / 'job.py'), *args], capture_output=True, text=True, cwd=dest, env=env)
    return p.returncode, p.stdout + p.stderr


def jok(world, *args):
    rc, out = _job(world, *args)
    must(rc == 0, f'job.py {args} should succeed, got {rc}:\n{out}')
    return out


def _heads(remote):
    out = _git(remote, 'for-each-ref', '--format=%(refname:short) %(objectname)')
    return dict(x.split() for x in out.splitlines())


def _unsure(world, text='none\n'):
    (world[2] / 'tmp' / 'unsure.txt').write_text(text, encoding='utf8')


def _bad_card(root, iid, name):
    put_card(root, f'---\nid: {iid}\nname: {name}\npack_hash: 0\nstatus: draft\ndate: 2026-12-13\n---\n\n## Need\nshort\n', iid)


def _prep_cards(root):
    link_for_card(root)
    for i in ('I-A0001', 'I-A0002', 'I-A0003', 'I-A0004'):
        ok(root, 'needs', i, '--none')


def _prep_merge(root):
    for name, rows_ in (('passA', [['I-A0001', '', ''], ['I-A0002', 'I-A0001', ''], ['I-A0003', 'I-A0001|I-A0002', 'both']]),
                        ('passB', [['I-A0001', '', ''], ['I-A0002', 'I-A0001', ''], ['I-A0003', 'I-A0002', '']])):
        f = root / f'{name}.csv'
        write_csv(f, ['idea_id', 'needs', 'glue'], rows_)
        ok(root, 'needs', '--batch', str(f), '--propose', name)
        f.unlink()


def _check_job_in(world, key, head, *extra):
    p = subprocess.run([sys.executable, '-I', '-B', str(world[0] / 'tools' / 'check_job.py'), key, 'atlas-2-0', head, '--repo', str(world[0]), *extra],
                       capture_output=True, text=True)
    return p.returncode, p.stdout + p.stderr


@test
def a_resolve_job_runs_from_start_to_a_pushed_branch_that_the_checker_accepts():
    if not shutil.which('git'):
        return
    w = _job_world('atlas-2.0')
    dest, remote, base = w
    top = dest.parent
    before = _heads(remote)
    out = jok(w, 'start', '1')
    must('JOB 1' in out and 'NOW   job 1 resolve · round 1 of 40 · branch duet-job-1' in out and 'You may change only' in out, out)
    must('Rules (every job)' in out and 'D02:' in out, 'the rules and the first round of work are printed in the same call:\n' + out)
    must(_git(top, 'branch', '--show-current').strip() == 'duet-job-1', 'start must leave you on the job branch')
    ok(dest, 'link', 'I-A0001', 'D02', 'tag:Sliding Window', '--role', 'names', '--confidence', 'high')
    ok(dest, 'link', '--none', 'D02', 'tag:Mono Deque')
    out = jok(w, 'now')
    must('round 2 of 40' in out and 'links +1 (D02 1)' in out and 'set aside +1' in out, out)
    jok(w, 'usage', 'credit $23, plan 13%')
    rc, out = _job(w, 'finish')
    must(rc == 1 and 'unsure.txt' in out and _git(top, 'rev-parse', 'HEAD').strip() == _git(top, 'rev-parse', 'duet-job-1').strip(), 'finish asks for the least-sure list first:\n' + out)
    _unsure(w, 'tag:Sliding Window | I-A0001 | the tag is broad\n')
    out = jok(w, 'finish')
    must('JOB 1 DONE' in out and 'pushed duet-job-1' in out and 'atlas-2.0/duet/reports/job-1.md' in out and 'PAGE' in out and 'credit $23, plan 13%' in out, out)
    heads = _heads(remote)
    must(heads['atlas-2-0'] == before['atlas-2-0'], 'the base branch on GitHub must not move')
    must(heads['duet-job-1'] == _git(top, 'rev-parse', 'duet-job-1').strip(), 'GitHub must hold the commit that was made')
    must(set(heads) == {'atlas-2-0', 'duet-job-1'}, f'nothing else may be pushed: {sorted(heads)}')
    must(_git(top, 'status', '--short').strip() == '', 'everything is committed')
    must('stage changed: resolve, 1 idea(s)' in _git(top, 'log', '-1', '--format=%B'), 'the commit says which stage changed and by how many ideas')
    report = (dest / 'duet' / 'reports' / 'job-1.md').read_text(encoding='utf8')
    must('Links added: 1' in report and 'the tag is broad' in report and 'compare/atlas-2-0...duet-job-1' in report and '{' not in report, report)
    rc, out = _check_job_in(w, '1', 'duet-job-1', '--no-tests')
    must(rc == 0 and 'every one allowed' in out and 'gate    ok' in out, 'what the job tool pushes is what the checker accepts:\n' + out)


@test
def a_job_on_the_boards_hold_line_is_refused_and_the_boards_orders_are_printed_to_the_others():
    if not shutil.which('git'):
        return

    def prep(tree):
        (tree / 'AGENTS.md').write_text('# x\n\n<!-- BOARD -->\n## 0. Board\n\nHOLD: 5 6\n\n1. Cards are on hold.\n<!-- /BOARD -->\n\n## 1. Start\n', encoding='utf8')

    w = _job_world('atlas-2.0', prep)
    dest, remote, base = w
    top = dest.parent
    rc, out = _job(w, 'start', '5')
    must(rc == 1 and 'on hold by the lead' in out and 'job 5 is on hold' in out, out)
    must(_git(top, 'branch', '--show-current').strip() == 'atlas-2-0', 'a refused job must not create a branch')
    out = jok(w, 'start', '1')
    must('BOARD (the lead' in out and 'Cards are on hold.' in out and 'HOLD: 5 6' in out, 'the board is printed with the job card:\n' + out)
    must(_git(top, 'branch', '--show-current').strip() == 'duet-job-1', 'a job that is not held starts normally')


@test
def finish_refuses_paths_a_job_may_not_touch_and_a_wrong_job_number():
    if not shutil.which('git'):
        return
    w = _job_world('atlas-2.0')
    dest, remote, base = w
    top = dest.parent
    jok(w, 'start', '1')
    with open(dest / 'tools' / 'atlas.py', 'a', encoding='utf8') as f:
        f.write('\n# changed\n')
    (dest / 'rows.csv').write_text('a\n', encoding='utf8')
    (top / 'book' / 'chapter.md').write_text('changed\n', encoding='utf8')
    _unsure(w)
    head = _git(top, 'rev-parse', 'HEAD').strip()
    rc, out = _job(w, 'finish')
    must(rc == 1 and 'tools/atlas.py' in out and 'rows.csv' in out and 'book/chapter.md' in out and 'outside the Atlas folder' in out and 'nothing was committed' in out, out)
    must(_git(top, 'rev-parse', 'HEAD').strip() == head, 'nothing may be committed')
    must('duet-job-1' not in _heads(remote), 'nothing may be pushed')
    rc, out = _job(w, 'finish', '3')
    must(rc == 1 and 'This branch is for job 1, not job 3' in out, out)


@test
def a_job_stops_itself_at_its_round_limit_and_when_nothing_changes():
    if not shutil.which('git'):
        return
    w = _job_world()
    dest = w[0]
    jok(w, 'start', '1', '--n', '2')
    must('already running' in jok(w, 'start', '1'), 'starting a job that is running continues it')
    ok(dest, 'link', '--none', 'D02', 'tag:Mono Deque')
    must('round 2 of 2' in jok(w, 'now'), 'a change in the data is a new round')
    ok(dest, 'link', '--none', 'D02', 'tag:Hash Table')
    out = jok(w, 'now')
    must('STOP  2 rounds done.' in out and 'finish 1' in out and 'tag:' not in out.split('STOP')[1], 'the limit stops the job and gives no more work:\n' + out)
    w = _job_world()
    jok(w, 'start', '1')
    must('STOP' not in jok(w, 'now'), 'asking twice is allowed')
    out = jok(w, 'now')
    must('STOP  Nothing changed' in out, 'the third call that sees no change stops the job:\n' + out)


@test
def start_refuses_a_dirty_tree_and_the_wrong_branch_and_never_reuses_a_taken_branch_name():
    if not shutil.which('git'):
        return
    w = _job_world('atlas-2.0')
    dest, remote, base = w
    top = dest.parent
    (dest / 'stray.txt').write_text('x\n', encoding='utf8')
    rc, out = _job(w, 'start', '1')
    must(rc == 1 and 'not clean' in out and 'stray.txt' in out, out)
    (dest / 'stray.txt').unlink()
    _git(top, 'checkout', '-q', '-b', 'elsewhere')
    rc, out = _job(w, 'start', '1')
    must(rc == 1 and 'Start from the atlas-2-0 branch' in out, out)
    _git(top, 'checkout', '-q', 'atlas-2-0')
    rc, out = _job(w, 'start', '9')
    must(rc == 1 and 'There is no job 9' in out, out)
    jok(w, 'start', '1')
    ok(dest, 'link', '--none', 'D02', 'tag:Mono Deque')
    _unsure(w)
    jok(w, 'finish')
    _git(top, 'checkout', '-q', 'atlas-2-0')
    out = jok(w, 'start', '1')
    must('branch duet-job-1-r2' in out, 'a second run of the same job gets its own branch, never the pushed one:\n' + out)
    rc, out = _job(w, 'now', '5')
    must(rc == 1 and 'This branch is for job 1' in out, out)


@test
def a_card_job_serves_one_idea_at_a_time_logs_it_and_gives_up_after_three_tries():
    if not shutil.which('git'):
        return
    w = _job_world('atlas-2.0', prep=_prep_cards)
    dest, remote, base = w
    top = dest.parent
    out = jok(w, 'start', '5')
    must('card 1 of 12 (new)' in out and 'TASK  new card: write data/ideas/I-A0001.md' in out and 'PACK I-A0001 hash' in out and '--- templates/card.md ---' in out, out)
    must(re.search(r'branch duet-job-5-\d{8}-\d{4}', out), 'a job that runs many times gets a dated branch:\n' + out)
    out = jok(w, 'now')
    must('card 1 of 12 (new)' in out and 'write data/ideas/I-A0001.md' in out and 'STOP' not in out, 'the same idea is served until it is logged:\n' + out)
    put_card(dest, card_text(pack_hash(dest)))
    out = jok(w, 'done', 'I-A0001')
    must('card ok' in out, out)
    out = jok(w, 'now')
    must('card 2 of 12 (new)' in out and 'cards ok +1' in out and 'TASK  new card: write data/ideas/I-A0002.md' in out, out)
    _bad_card(dest, 'I-A0002', 'Variable window')
    for n in (1, 2):
        rc, out = _job(w, 'done', 'I-A0002')
        must(rc == 1 and f'try {n} of 3' in out and 'ERROR' in out, out)
    rc, out = _job(w, 'done', 'I-A0002')
    must(rc == 0 and 'failed the gate three times' in out, out)
    must(not (dest / 'data' / 'ideas' / 'I-A0002.md').exists(), 'a card that failed three times must not stay in the repository')
    must((base / 'tmp' / 'failed-cards' / 'I-A0002.md').exists(), 'the last draft is kept outside the repository')
    must('I-A0002,card,fail' in (dest / 'data' / 'pipeline.csv').read_text(encoding='utf8'), 'the failure is logged')
    out = jok(w, 'now')
    must('cards ok +1 · failed +1' in out and 'write data/ideas/I-A0003.md' in out and 'I-A0002.md' not in out.split('NEXT')[1], 'the failed idea is not served again in this job:\n' + out)
    _unsure(w, 'I-A0002 | the Wall line | the template did not say how big a number\n')
    out = jok(w, 'finish')
    must('pushed duet-job-5-' in out, out)
    branch = _git(top, 'branch', '--show-current').strip()
    files = _git(top, 'diff', '--name-only', f'atlas-2-0...{branch}').split()
    must(sorted(files) == sorted(['atlas-2.0/data/ideas/I-A0001.md', 'atlas-2.0/data/pipeline.csv', f'atlas-2.0/duet/reports/job-5{branch[len("duet-job-5"):]}.md']), files)
    rc, out = _check_job_in(w, '5', branch, '--no-tests')
    must(rc == 0, out)


@test
def three_failed_cards_in_a_row_stop_a_card_job():
    if not shutil.which('git'):
        return
    w = _job_world(prep=_prep_cards)
    dest = w[0]
    jok(w, 'start', '5')
    for i, name in (('I-A0001', 'Fixed window'), ('I-A0002', 'Variable window'), ('I-A0003', 'Window maximum with a deque')):
        _bad_card(dest, i, name)
        for _ in range(3):
            _job(w, 'done', i)
        out = jok(w, 'now')
    must('STOP  Three cards in a row failed' in out and 'finish 5' in out, out)


@test
def a_checker_job_is_served_the_card_and_its_pack_and_never_the_card_that_failed_its_check():
    if not shutil.which('git'):
        return
    def prep(root):
        good(root)
        ok(root, 'log', 'I-A0001', 'card', 'ok')
    w = _job_world(prep=prep)
    dest = w[0]
    out = jok(w, 'start', '6')
    must('check 1 of 10' in out and 'TASK  check I-A0001' in out and 'CARD data/ideas/I-A0001.md' in out and 'PACK I-A0001 hash' in out, out)
    ok(dest, 'verify', 'I-A0001', 'fail', '--note', 'the Wall number is wrong')
    out = jok(w, 'now')
    must('checked +1 (ok 0, failed 1)' in out and 'STOP  Nothing is left' in out and '1 waiting for a fix' in out, out)
    _unsure(w, 'I-A0001 | the Wall | arithmetic\n')
    out = jok(w, 'finish')
    must('JOB 6 DONE' in out and 'checked +1' in out, out)
    must('the Wall number is wrong' in (dest / 'duet' / 'reports' / ('job-6' + _git(dest, 'branch', '--show-current').strip()[len('duet-job-6'):] + '.md')).read_text(encoding='utf8'), 'the report carries the failure notes')


@test
def the_merge_job_applies_what_both_passes_agree_on_and_shows_only_the_disputes():
    if not shutil.which('git'):
        return
    rc, out = _job(_job_world(), 'start', '2-merge')
    must(rc == 1 and 'is not on atlas-2-0 yet' in out, 'the merge needs both passes first:\n' + out)
    w = _job_world(prep=_prep_merge)
    dest = w[0]
    out = jok(w, 'start', '2-merge')
    must('DONE BY CODE' in out and 'applied 2 agreed' in out and '1 disputed ideas left' in out, out)
    must('I-A0003' in out.split('DISPUTED')[1] and 'I-A0001' not in out.split('DISPUTED')[1].split('I-A0003')[0], 'only the disputed idea is shown:\n' + out)
    f = dest / 'final.csv'
    write_csv(f, ['idea_id', 'needs', 'glue'], [['I-A0003', 'I-A0001|I-A0002', 'the window moves while the two meet']])
    ok(dest, 'needs', '--batch', str(f))
    f.unlink()
    must('STOP  Nothing is left' in jok(w, 'now'), 'every dispute is decided')
    _unsure(w, 'I-A0003 | A | both were fine\n')
    out = jok(w, 'finish')
    report = (dest / 'duet' / 'reports' / 'job-2-merge.md').read_text(encoding='utf8')
    must('JOB 2-merge DONE' in out and 'Ideas with no parents' in report and 'I-A0001' in report and 'applied 2 agreed' in report, report)


def _idea_name(root, iid):
    with open(root / 'data' / 'ideas.csv', newline='', encoding='utf8') as f:
        return next(r['name'] for r in csv.DictReader(f) if r['idea_id'] == iid)


def _prep_pilot(root):
    """Four basic ideas that the sample card fits, and a fifth that needs the third and the fourth."""
    for i in ('I-A0001', 'I-A0002', 'I-A0003', 'I-A0004'):
        ok(root, 'needs', i, '--none')
        ok(root, 'link', i, 'D01', '643', '--role', 'is')
        ok(root, 'link', i, 'D02', 'tag:Sliding Window', '--role', 'names')
    ok(root, 'needs', 'I-A0005', 'I-A0003', 'I-A0004', '--glue', 'uses both')


def _write_valid(root, iid):
    put_card(root, card_text(pack_hash(root, iid), iid=iid, name=_idea_name(root, iid)), iid)


@test
def the_pilot_job_serves_four_basic_ideas_and_then_one_with_several_parents():
    if not shutil.which('git'):
        return
    w = _job_world(prep=_prep_pilot)
    dest = w[0]
    out = jok(w, 'start', '4')
    must('write data/ideas/I-A0001.md' in out and '--- templates/card.md ---' in out, out)
    served = []
    for n, how in enumerate(('ok', 'ok', 'fail', 'ok')):
        idea = f'I-A000{n + 1}'
        if n:
            out = jok(w, 'now')
            must(f'write data/ideas/{idea}.md' in out, f'the basic ideas come in order; wanted {idea}:\n' + out)
        served.append(idea)
        if how == 'ok':
            _write_valid(dest, idea)
            must('card ok' in jok(w, 'done', idea), idea)
        else:
            _bad_card(dest, idea, _idea_name(dest, idea))
            for _ in range(3):
                _job(w, 'done', idea)
    out = jok(w, 'now')
    must('write data/ideas/I-A0005.md' in out and 'STOP' not in out,
         'after four basic ideas the job serves one that has two parents, even though the parent without a card is not ready:\n' + out)
    must('cards ok +3 · failed +1' in out, out)


@test
def an_out_of_date_card_is_served_before_a_new_one_and_counts_toward_the_size():
    if not shutil.which('git'):
        return
    def prep(root):
        _prep_pilot(root)
        _write_valid(root, 'I-A0001')
        ok(root, 'log', 'I-A0001', 'card', 'ok')
        ok(root, 'link', 'I-A0001', 'D01', '3', '--role', 'uses')
    w = _job_world(prep=prep)
    dest = w[0]
    out = jok(w, 'start', '4')
    must('(redo)' in out and 'write data/ideas/I-A0001.md' in out and 'REDO' in out.upper(), 'the stale card is redone first:\n' + out)

@test
def the_counters_survive_losing_the_state_file():
    if not shutil.which('git'):
        return
    w = _job_world('atlas-2.0')
    dest, remote, base = w
    jok(w, 'start', '1')
    ok(dest, 'link', '--none', 'D02', 'tag:Mono Deque')
    (base / 'tmp' / 'atlas-job-duet-job-1.json').unlink()
    out = jok(w, 'now')
    must('set aside +1' in out and 'round 1 of 40' in out, 'the baseline is rebuilt from the branch point:\n' + out)


@test
def the_branch_checker_understands_the_atlas_folder_inside_the_repository():
    if not shutil.which('git'):
        return
    w = _job_world('atlas-2.0')
    dest, remote, base = w
    top = dest.parent

    def branch(name, edits):
        _git(top, 'checkout', '-q', '-b', name, 'atlas-2-0')
        for rel, text in edits.items():
            p = top / rel
            p.parent.mkdir(parents=True, exist_ok=True)
            with open(p, 'a', encoding='utf8') as f:
                f.write(text)
        _git(top, 'add', '-A')
        _git(top, 'commit', '-q', '-m', name)
        _git(top, 'checkout', '-q', 'atlas-2-0')
    branch('inside', {'atlas-2.0/duet/reports/job-0.md': 'worked\n'})
    rc, out = _check_job_in(w, '0', 'inside', '--no-tests')
    must(rc == 0 and 'gate    ok' in out and 'safe to merge' in out, 'the gate must run inside the folder:\n' + out)
    branch('outside', {'book/chapter.md': 'edited\n', 'atlas-2.0/duet/reports/job-0.md': 'worked\n'})
    rc, out = _check_job_in(w, '0', 'outside', '--no-run')
    must(rc == 1 and 'book/chapter.md' in out and 'outside the atlas-2.0 folder' in out, out)
    branch('toolsedit', {'atlas-2.0/tools/atlas.py': '# x\n'})
    rc, out = _check_job_in(w, '1', 'toolsedit', '--no-run')
    must(rc == 1 and 'atlas-2.0/tools/atlas.py' in out and 'may not touch it' in out, out)


@test
def every_job_has_a_card_that_the_tool_can_read_and_the_docs_can_point_to():
    sys.path.insert(0, str(HERE))
    import check_job
    import job
    base = HERE.parent
    for key in check_job.ALLOWED:
        p = base / 'duet' / 'jobs' / f'{key}.md'
        must(p.exists(), f'job {key} has no card at duet/jobs/{key}.md')
        card = job.load_card(key)
        for k in job.CARD_KEYS:
            must(card.get(k, '') != '', f'card {key} lacks {k} in its front matter')
        must(card['key'] == key, f'card {key} says it is job {card["key"]}')
        must(card['unit'] in job.UNITS and card['work'] in job.WORKS, f'card {key}: unit {card["unit"]} or work {card["work"]} is unknown')
        must(card['size'].isdigit() and int(card['size']) > 0 and card['unsure'].isdigit() and card['tests'] in ('yes', 'no'), f'card {key}: size, unsure or tests is malformed')
        must({'card': 'card', 'verify': 'check'}.get(card['work'], 'round') == card['unit'], f'card {key}: the unit does not fit the work')
        if card['work'] == 'skeleton':
            must(card['proposal'] in ('passA', 'passB') and key.endswith(card['proposal']), f'card {key}: the proposal name must match the job')
        if card['work'] in ('links', 'placements'):
            must(card['dims'].split() and all(d in ('D01', 'D02', 'D09') for d in card['dims'].split()), f'card {key}: dims')
        for rel in card.get('show', '').split():
            must((base / rel).exists(), f'card {key} shows {rel}, which does not exist')
        known = {'key', 'branch', 'n', 'allowed', 'proposal', 'batch', 'finish'}
        must(set(re.findall(r'\{(\w+)\}', card['body'])) <= known, f'card {key} has an unknown placeholder: {set(re.findall(chr(123) + r"(\w+)" + chr(125), card["body"])) - known}')
        must(set(re.findall(r'\{(\w+)\}', card['step'])) <= {'idea'}, f'card {key}: step may only use {{idea}}')
        must('finish' in card['body'] or key == '0', f'card {key} never says how to finish')
    must(set(re.findall(r'\{(\w+)\}', (base / 'duet' / 'templates' / 'report.md').read_text(encoding='utf8'))) ==
         {'key', 'title', 'date', 'branch', 'base', 'base_sha', 'result', 'changes', 'checks', 'look', 'unsure', 'cost', 'next'}, 'the report template and the tool must agree on the fields')
    prompt = (base / 'duet' / 'PROMPT.md').read_text(encoding='utf8')
    must('job.py start KEY' in prompt and len(prompt.split()) < 190, 'the paste-in prompt must stay short and fixed')


def main():
    want = sys.argv[sys.argv.index('-k') + 1] if '-k' in sys.argv else ''
    failed = 0
    for fn in TESTS:
        if want not in fn.__name__:
            continue
        try:
            fn()
            print('PASS', fn.__name__)
        except Exception:
            failed += 1
            print('FAIL', fn.__name__)
            print(traceback.format_exc(limit=3))
    n = sum(1 for f in TESTS if want in f.__name__)
    print(f'{n - failed} of {n} passed')
    return 1 if failed else 0


if __name__ == '__main__':
    sys.exit(main())
