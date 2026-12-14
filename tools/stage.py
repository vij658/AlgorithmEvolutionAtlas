#!/usr/bin/env python3
"""Assemble a clean tree to commit. Nothing is committed or pushed by this script.

  python3 tools/stage.py public  DEST   # only what is safe for a public repository
  python3 tools/stage.py private DEST   # the public set plus the private/ overlay

views/atlas.html is rebuilt inside DEST from the staged data (public inputs only, in both modes), so it always matches
what is staged and goes through the same leak scan as every other file.

DEST must not exist or must be empty.
"""
import pathlib
import shutil
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
PUBLIC_FILES = [
    'ATLAS-2.0.md', 'PIPELINE.md', 'CHANGELOG.md', 'CLAUDE.md',
    'data/leetcode-problems.csv', 'data/ATTRIBUTION.md', 'data/UPSTREAM.txt', 'data/LICENSE-kamyu104.md',
    'data/dimensions.csv', 'data/a1000-items.csv', 'data/crosswalk-a1000-lc.csv',
    'data/atlas-chapters.csv', 'data/atlas-sections.csv', 'data/atlas-edges.csv', 'data/atlas-problems.csv',
    'data/atlas-labels.csv', 'data/atlas-variants.csv', 'data/crosswalk-atlas-lc.csv',
    'data/ideas.csv', 'data/idea-links.csv', 'data/placements.csv', 'data/pipeline.csv', 'data/link-none.csv',
    'templates/card.md',
    'tools/extract_leetcode_index.py', 'tools/extract_a1000.py', 'tools/extract_toc.py', 'tools/dims.py',
    'tools/atlas.py', 'tools/test_atlas.py', 'tools/check_job.py', '.gitattributes', '.gitignore',
    'tools/build_hub.py', 'tools/hub_template.html', 'tools/build_atlas_view.py', 'tools/atlas_view_template.html', 'tools/stage.py',
    'views/hub.html',
    'inputs/README.md', 'inputs/algomonster/NOTES.md',
    'duet/README.md', 'duet/cost-log.csv', 'duet/job-0-probe.md', 'duet/job-1-resolve.md', 'duet/job-2-skeleton.md',
    'duet/job-3-placements.md', 'duet/job-4-card-pilot.md', 'duet/job-5-cards.md', 'duet/job-6-verify.md',
]
# every card written so far (own words, public inputs only; the gate keeps private inputs out of them)
PUBLIC_GLOBS = ['data/ideas/I-*.md', 'duet/reports/job-*.md']   # the cards, and the report each Duet job pushed
SUSPECT_NAME_PARTS = ('thita', 'career', 'private')   # file names that look private; the private word list adds more
# Words that must not appear in the text of a public tree. They are read from private/leak-words.txt (one per line), which is
# never copied into a public tree, so this script does not name the private things it protects.
TEXT_SUFFIXES = ('.md', '.csv', '.txt', '.html', '.py', '.json')


def private_words():
    f = ROOT / 'private' / 'leak-words.txt'
    return [w.strip().lower() for w in f.read_text(encoding='utf8').splitlines() if w.strip()] if f.exists() else []


def main():
    if len(sys.argv) != 3 or sys.argv[1] not in ('public', 'private'):
        sys.exit(__doc__)
    mode, dest = sys.argv[1], pathlib.Path(sys.argv[2])
    if dest.exists() and any(dest.iterdir()):
        sys.exit(f'{dest} is not empty')
    for rel in PUBLIC_FILES + [str(p.relative_to(ROOT)) for g in PUBLIC_GLOBS for p in sorted(ROOT.glob(g))]:
        src = ROOT / rel
        if not src.is_file():
            sys.exit(f'missing: {rel}')
        out = dest / rel
        out.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(src, out)
    (dest / 'duet' / 'reports').mkdir(parents=True, exist_ok=True)
    (dest / 'duet' / 'reports' / '.gitkeep').write_text('')
    if mode == 'private':
        shutil.copytree(ROOT / 'private', dest, dirs_exist_ok=True)
    run = subprocess.run([sys.executable, '-I', '-B', str(dest / 'tools' / 'build_atlas_view.py'), '--root', str(dest)],
                         capture_output=True, text=True)
    if run.returncode:
        sys.exit('building views/atlas.html failed in the staged tree:\n' + run.stdout[-1500:] + run.stderr[-500:])
    if mode == 'public':
        hub = (dest / 'views' / 'hub.html').read_text(encoding='utf8')
        if '"families":[]' not in hub:
            sys.exit('views/hub.html contains the pattern capture; rebuild it without --thita')
        bad = [str(p.relative_to(dest)) for p in dest.rglob('*')
               if p.is_file() and any(w in p.name.lower() for w in SUSPECT_NAME_PARTS + tuple(private_words()))]
        if bad:
            sys.exit('private-looking files in a public tree: ' + ', '.join(bad))
        words = private_words()
        if not words:
            print('warning: private/leak-words.txt is missing, so the private-name scan did not run')
        leaks = [str(p.relative_to(dest)) for p in dest.rglob('*')
                 if p.is_file() and p.suffix in TEXT_SUFFIXES
                 and any(w in p.read_text(encoding='utf8', errors='ignore').lower() for w in words)]
        if leaks:
            sys.exit('private names found in the text of a public tree: ' + ', '.join(leaks))
    run = subprocess.run([sys.executable, '-I', '-B', str(dest / 'tools' / 'dims.py'), 'check', str(dest)],
                         capture_output=True, text=True)
    if run.returncode:
        sys.exit('the registry check failed in the staged tree:\n' + run.stdout + run.stderr)
    for label, cmd in (('the pipeline gate', ['tools/atlas.py', 'gate', '--all']), ('the pipeline tests', ['tools/test_atlas.py'])):
        run = subprocess.run([sys.executable, '-I', '-B', str(dest / cmd[0])] + cmd[1:], capture_output=True, text=True)
        if run.returncode:
            sys.exit(f'{label} failed in the staged tree:\n' + run.stdout[-1500:] + run.stderr[-500:])
    for cache in list(dest.rglob('__pycache__')):
        shutil.rmtree(cache, ignore_errors=True)
    n = sum(1 for p in dest.rglob('*') if p.is_file())
    print(f'{mode} tree ready in {dest}: {n} files')


if __name__ == '__main__':
    main()
