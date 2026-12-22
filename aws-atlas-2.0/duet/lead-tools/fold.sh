# V1 · 2026-12-22 09:12 CST
# fold.sh BRANCH : merge origin/BRANCH into the branch you are on (no fast-forward), then report. It never pushes.
# Run from anywhere inside the clone:  bash aws-atlas-2.0/duet/lead-tools/fold.sh duet-aws-KEY-DATE-TIME
# It prints: a conflict (exit 2), the number of files merged, the files it brought under aws/keep-local (expect 0),
# a leak scan of the changed files (counts only, never the words), and the last lines of the whole checker.
# The leak word list is private and is NOT in this repository. Set LEAK_WORDS to its path (default below).
# If the list is missing, the scan is skipped and the script says so.
# There is no shebang on purpose: the first line of every file is its version and time. Start it with bash.
ROOT=$(git rev-parse --show-toplevel) || exit 1
cd "$ROOT" || exit 1
LEAK_WORDS=${LEAK_WORDS:-/home/claude/atlas2-staging/private/leak-words.txt}
b=$1
[ -n "$b" ] || { echo "usage: bash fold.sh BRANCH"; exit 1; }
before=$(git rev-parse HEAD)
out=$(git merge --no-ff -q -m "Fold $b" "origin/$b" 2>&1); st=$?
echo "$out" | tail -3
if git ls-files -u | grep -q .; then
  echo "CONFLICT in: $(git diff --name-only --diff-filter=U | tr '\n' ' ')"
  exit 2
fi
if [ $st -ne 0 ]; then echo "merge failed with status $st"; exit 3; fi
after=$(git rev-parse HEAD)
if [ "$before" = "$after" ]; then echo "nothing to merge: origin/$b is already in this branch"; exit 0; fi
changed=$(git diff --name-only HEAD~1 HEAD)
echo "merged: $(echo "$changed" | wc -l) files"
echo "files under aws/keep-local (expect 0): $(echo "$changed" | grep -c '^aws/keep-local/')"
if [ -f "$LEAK_WORDS" ]; then
  leak=0
  for f in $changed; do
    case "$f" in aws/keep-local/*) continue;; esac
    if [ -f "$f" ]; then
      c=$(grep -c -i -F -f "$LEAK_WORDS" "$f")
      if [ "$c" != "0" ]; then echo "LEAK $f: $c"; leak=1; fi
    fi
  done
  echo "leak files: $leak"
else
  echo "leak scan skipped: no word list at $LEAK_WORDS"
fi
(cd aws-atlas-2.0 && python3 -I tools/awsatlas.py check 2>&1 | tail -6)
