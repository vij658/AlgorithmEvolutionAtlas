#!/usr/bin/env python3
"""Tests for tools/road.py (the Road's gate and reader page). Each test copies the real Act I chapters into a temporary
tree, breaks one thing, and checks that the gate says so; one test runs the real chapters through javac and java.

  python3 -I tools/test_road.py            run all
  python3 -I tools/test_road.py -k pieces  run the tests whose name contains "pieces"
"""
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


def test(fn):
    TESTS.append(fn)
    return fn


def tree():
    """A temporary Atlas folder holding road.py, the real chapters and the data they need."""
    d = pathlib.Path(tempfile.mkdtemp(prefix='road-test-'))
    (d / 'tools').mkdir()
    (d / 'data').mkdir()
    shutil.copy(REAL / 'tools' / 'road.py', d / 'tools')
    shutil.copy(REAL / 'tools' / 'road_template.html', d / 'tools')
    for f in ('road.csv', 'road-acts.csv', 'leetcode-problems.csv'):
        shutil.copy(REAL / 'data' / f, d / 'data')
    shutil.copytree(REAL / 'road', d / 'road')
    return d


def road(d, *args):
    p = subprocess.run([sys.executable, '-I', str(d / 'tools' / 'road.py'), *args], capture_output=True, text=True, timeout=300)
    return p.returncode, p.stdout + p.stderr


def edit(d, rel, old, new):
    p = d / rel
    t = p.read_text(encoding='utf8')
    assert old in t, f'{rel} does not contain {old[:40]!r}'
    p.write_text(t.replace(old, new, 1), encoding='utf8')


def rejects(d, said, *args):
    rc, out = road(d, *args)
    assert rc == 1, f'expected the gate to fail, it said:\n{out}'
    assert said in out, f'expected "{said}" in:\n{out}'


@test
def the_real_act_one_chapters_pass_including_their_java():
    rc, out = road(REAL, 'check')
    assert rc == 0, out
    assert 'ok carry' in out and 'ok euclid' in out and '0 error(s)' in out, out


@test
def a_class_from_a_later_stop_is_refused():
    d = tree()
    edit(d, 'road/carry.md', 'public static long steps;', 'public static long steps;\n    static long later() { return Euclid.gcd(4, 6); }')
    rejects(d, 'stop euclid comes later on the Road', 'check', 'carry', '--no-java')


@test
def a_class_from_a_stop_that_is_not_a_parent_is_refused():
    d = tree()
    # Babylon builds on carry and doubling only; calling the sieve is neither earlier-and-listed nor its own
    edit(d, 'road/babylon.md', 'public static long steps;', 'public static long steps;\n    static int s() { return Sieve.countPrimesBelow(10); }')
    rejects(d, 'Sieve', 'check', 'babylon', '--no-java')


@test
def a_list_inside_the_story_is_refused():
    d = tree()
    edit(d, 'road/doubling.md', '## The wall\n', '## The wall\n\n- first\n- second\n')
    rejects(d, 'part of the story', 'check', 'doubling', '--no-java')


@test
def a_missing_section_is_refused():
    d = tree()
    edit(d, 'road/sieve.md', '## What it costs', '## Costs')
    rejects(d, 'the sections must be exactly', 'check', 'sieve', '--no-java')


@test
def a_problem_that_does_not_exist_or_has_the_wrong_title_is_refused():
    d = tree()
    edit(d, 'road/carry.md', 'LC 415 Add Strings', 'LC 415 Add Numbers')
    rejects(d, 'is called "Add Strings"', 'check', 'carry', '--no-java')
    d = tree()
    edit(d, 'road/carry.md', 'LC 415 Add Strings', 'LC 99999 Add Strings')
    rejects(d, 'LC 99999 is not in data/leetcode-problems.csv', 'check', 'carry', '--no-java')


@test
def a_pieces_row_naming_a_method_that_is_not_there_is_refused():
    d = tree()
    edit(d, 'road/doubling.md', '`Doubling.pow`', '`Doubling.power`')
    rejects(d, 'is not a public method of Doubling', 'check', 'doubling', '--no-java')


@test
def a_pieces_row_from_a_stop_not_built_on_is_refused():
    d = tree()
    # Carry builds on nothing, so a row that says it takes something from Euclid cannot stand
    edit(d, 'road/carry.md', '| new |', '| euclid |')
    rejects(d, 'is not a stop this one builds on', 'check', 'carry', '--no-java')


@test
def a_documented_claim_needs_a_source_and_a_label_must_be_known():
    d = tree()
    edit(d, 'road/euclid.md', '[label: documented]', '[label: folklore-ish]')
    rejects(d, 'unknown label', 'check', 'euclid', '--no-java')
    d = tree()
    text = (d / 'road/euclid.md').read_text(encoding='utf8')
    (d / 'road/euclid.md').write_text(re.sub(r'\[src: [^\]]*\]', '', text), encoding='utf8')
    rejects(d, 'needs [src: ...]', 'check', 'euclid', '--no-java')


@test
def a_parent_that_comes_later_in_the_order_is_refused():
    d = tree()
    edit(d, 'data/road.csv', 'carry,Carry the one,1,0.5,,', 'carry,Carry the one,1,0.5,euclid,')
    rejects(d, 'a stop may build only on earlier stops', 'check', '--no-java')


@test
def a_chapter_whose_front_matter_disagrees_with_the_order_file_is_refused():
    d = tree()
    edit(d, 'road/long-multiplication.md', 'builds_on: carry', 'builds_on: carry doubling')
    rejects(d, 'data/road.csv says `carry`', 'check', 'long-multiplication', '--no-java')


@test
def a_chapter_without_a_row_in_the_order_file_is_refused():
    d = tree()
    shutil.copy(d / 'road/carry.md', d / 'road/orphan.md')
    rejects(d, 'road/orphan.md has no row in data/road.csv', 'check', '--no-java')


@test
def code_that_fails_its_own_assertions_is_refused():
    d = tree()
    edit(d, 'road/carry.md', 'public static void selfCheck() {', 'public static void selfCheck() {\n        assert 1 == 2 : "this is broken on purpose";')
    rejects(d, 'failed its own checks', 'check', 'carry')


@test
def code_that_does_not_compile_is_refused():
    d = tree()
    edit(d, 'road/carry.md', 'public static long steps;', 'public static long steps;\n    int broken = ;')
    rejects(d, 'javac failed', 'check', 'carry')


@test
def the_reader_page_holds_every_written_chapter_and_a_real_run():
    d = tree()
    rc, out = road(d, 'build', '--out', 'views/road.html')
    assert rc == 0, out
    page = (d / 'views/road.html').read_text(encoding='utf8')
    for title in ('Carry the one', 'A row for every digit', 'Double and halve', 'Guess, look, fix', 'Cross off the multiples', 'The oldest loop still running'):
        assert title in page, title
    assert 'Run it' in page and '-9223372036854775808' in page, 'the real run of Carry should be on the page'
    assert 'The checks that keep the story honest' in page
    assert '<script' not in page, 'the page needs no script'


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
