#!/usr/bin/env python3
"""check_job.py: may this Duet branch be folded into atlas-2-0?

  python3 -I tools/check_job.py KEY BASE HEAD [--fetch] [--no-tests] [--no-run] [--repo PATH]

KEY names the job: 0, 1, 2-passA, 2-passB, 2-merge, 3, 4, 5, 6 or 8 (the walk). BASE and HEAD are git refs, for example
origin/atlas-2-0 and origin/duet-job-1. It does two things and prints one line for each:

  1. It lists what HEAD changed since it left BASE and fails if a single path is outside what that job may touch.
     A job may never change the tools, the instruction files, the job prompts or the extracted input data, it may
     not delete anything, and it may not touch anything outside the Atlas folder (the book and code around it).
  2. It unpacks the Atlas folder of HEAD into a temporary folder (your repository is not touched) and runs the
     gate there, and unless --no-tests is given, the test suite too.

The Atlas folder is found from --repo: if that path is inside a folder of the repository (atlas-2.0/), that folder is
the Atlas; if it is the top of the repository, the Atlas is the top. Either layout works.

Exit 0 means the branch is safe to merge; 1 means it is not, with the reason. The merge itself is a git command
you run afterwards (see duet/README.md), so a person or a Claude session always makes that decision.
"""
import argparse
import fnmatch
import io
import pathlib
import posixpath
import subprocess
import sys
import tarfile
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
LEDGER = 'data/pipeline.csv'
REPORT = 'duet/reports/job-{key}*.md'
MAX_BYTES = 3_000_000

# What each job writes, and nothing else. A pass over the skeleton writes only its own proposal file.
ALLOWED = {
    '0': [],
    '1': ['data/idea-links.csv', 'data/link-none.csv', 'data/ideas.csv', LEDGER],
    '2-passA': ['data/proposals/needs-passA.csv'],
    '2-passB': ['data/proposals/needs-passB.csv'],
    '2-merge': ['data/ideas.csv', 'data/proposals/needs-disputed.csv', LEDGER],
    '3': ['data/placements.csv', 'data/link-none.csv', LEDGER],
    '4': ['data/ideas/I-*.md', LEDGER],
    '5': ['data/ideas/I-*.md', LEDGER],
    '6': ['data/ideas/I-*.md', 'data/placements.csv', LEDGER],
}


# The walk runs through tools/walk.py, not tools/job.py, so it is kept out of ALLOWED (which job.py reads as its list of jobs).
OTHER = {'8': ['data/ideas.csv', 'data/placements.csv', 'data/walk-rounds/*.txt', 'duet/STATUS.md', LEDGER]}
# The road (job 7) writes chapters; a road branch can also carry the walk sessions it was chained after, so it may hold what job 8 may.
OTHER['7'] = OTHER['8'] + ['road/*.md', 'data/road.csv', 'data/road-acts.csv']


def allowed(key, path):
    d, n = posixpath.split(path)
    for pat in (ALLOWED[key] if key in ALLOWED else OTHER[key]) + [REPORT.format(key=key)]:
        pd, pn = posixpath.split(pat)
        if d == pd and fnmatch.fnmatchcase(n, pn):
            return True
    return False


def layout(repo):
    """(top of the repository, the Atlas folder relative to it as 'atlas-2.0/' or '' when the Atlas is the top)."""
    top = git(repo, 'rev-parse', '--show-toplevel').strip()
    prefix = git(repo, 'rev-parse', '--show-prefix').strip()
    return pathlib.Path(top), prefix


def git(repo, *args, binary=False):
    p = subprocess.run(['git', '-C', str(repo), *args], capture_output=True)
    if p.returncode:
        raise SystemExit('git ' + ' '.join(args) + ' failed: ' + p.stderr.decode('utf8', 'replace').strip())
    return p.stdout if binary else p.stdout.decode('utf8', 'replace')


def changed_paths(repo, base, head):
    raw = git(repo, 'diff', '--name-status', '--no-renames', '-z', f'{base}...{head}')
    parts = [x for x in raw.split('\0') if x != '']
    return list(zip(parts[0::2], parts[1::2]))


def unpack(repo, head, dest, prefix=''):
    data = git(repo, 'archive', '--format=tar', head, *([prefix.rstrip('/')] if prefix else []), binary=True)
    with tarfile.open(fileobj=io.BytesIO(data)) as tf:
        for m in tf.getmembers():
            if m.name.startswith('/') or '..' in pathlib.PurePosixPath(m.name).parts or not (m.isfile() or m.isdir()):
                raise SystemExit(f'the branch holds an unsafe entry ({m.name}); do not merge it')
        try:
            tf.extractall(dest, filter='data')
        except TypeError:
            tf.extractall(dest)


def run_in(tree, *cmd):
    p = subprocess.run([sys.executable, '-I', '-B', *cmd], cwd=tree, capture_output=True, text=True, timeout=900)
    out = (p.stdout + p.stderr).strip().splitlines()
    return p.returncode, (out[-1] if out else '')


def main(argv=None):
    ap = argparse.ArgumentParser(prog='check_job.py', description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter, allow_abbrev=False)
    ap.add_argument('key', choices=sorted(ALLOWED) + sorted(OTHER))
    ap.add_argument('base')
    ap.add_argument('head')
    ap.add_argument('--fetch', action='store_true', help='run git fetch origin first')
    ap.add_argument('--no-tests', action='store_true', help='run the gate but not the test suite')
    ap.add_argument('--no-run', action='store_true', help='check the paths only')
    ap.add_argument('--repo', default=str(HERE.parent), help='a path inside the repository (default: the Atlas folder this script is in)')
    a = ap.parse_args(argv)
    top, prefix = layout(pathlib.Path(a.repo))
    repo = top
    if a.fetch:
        git(repo, 'fetch', '--quiet', 'origin')

    changes = changed_paths(repo, a.base, a.head)
    bad = []
    for status, path in changes:
        rel = path[len(prefix):]
        if prefix and not path.startswith(prefix):
            bad.append(f'{path}  (outside the {prefix.rstrip("/")} folder: a job never touches the rest of the repository)')
        elif status not in ('A', 'M'):
            bad.append(f'{path}  ({"deleted" if status == "D" else "changed in a way that is not allowed: " + status})')
        elif not allowed(a.key, rel):
            bad.append(f'{path}  (this job may not touch it)')
        elif int(git(repo, 'cat-file', '-s', f'{a.head}:{path}').strip() or 0) > MAX_BYTES:
            bad.append(f'{path}  (larger than {MAX_BYTES // 1_000_000} MB)')
    if not changes:
        print(f'job {a.key}: {a.head} changed nothing since {a.base}')
        return 1
    if bad:
        print(f'FAIL job {a.key}: {a.head} changed {len(bad)} path(s) it may not:')
        for b in bad:
            print('  ' + b)
        print('Do not merge it. Ask for the branch to be redone, or remove those paths from it first.')
        return 1
    print(f'paths   ok: {len(changes)} changed, every one allowed for job {a.key}')

    if a.no_run:
        print(f'OK job {a.key}: paths only (the gate and tests were not run)')
        return 0
    with tempfile.TemporaryDirectory(prefix='checkjob-') as td:
        unpack(repo, a.head, td, prefix)
        td = str(pathlib.Path(td) / prefix) if prefix else td
        rc, last = run_in(td, 'tools/atlas.py', 'gate', '--all')
        print(f'gate    {"ok" if rc == 0 else "FAILED"}: {last}')
        if rc:
            print(f'FAIL job {a.key}: the gate found errors; do not merge it.')
            return 1
        if a.key in ('7', '8'):
            rc, last = run_in(td, 'tools/walk.py', 'check')
            print(f'walk    {"ok" if rc == 0 else "FAILED"}: {last}')
            if rc:
                print(f'FAIL job {a.key}: a walked problem uses a block that stands on nothing; do not merge it.')
                return 1
        if not a.no_tests:
            rc, last = run_in(td, 'tools/test_atlas.py')
            print(f'tests   {"ok" if rc == 0 else "FAILED"}: {last}')
            if rc:
                print(f'FAIL job {a.key}: the test suite failed on the branch; do not merge it.')
                return 1
    print(f'OK job {a.key}: safe to merge {a.head} into {a.base}')
    return 0


if __name__ == '__main__':
    sys.exit(main())
