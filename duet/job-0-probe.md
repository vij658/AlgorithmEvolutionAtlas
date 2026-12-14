# Job 0: probe (about 5 minutes, the smallest job there is)

Before you paste: open Settings > Usage and write down the dollar figure. Do it again afterwards and tell me both (I add them to `duet/cost-log.csv` when I fold the branch in).

Paste everything below the line into a new Duet task.

---

Open the repository https://github.com/vij658/AlgorithmEvolutionAtlas, branch `atlas-2-0`. Do exactly this and nothing else. Do not change any data file.

1. Run `python3 -I tools/test_atlas.py` and print its last line (it reads "N of N passed", the same number twice).
2. Run `python3 -I tools/atlas.py gate --all` and print its last line.
3. Run `python3 -I tools/atlas.py pack I-A0009` and print only its first line.
4. Run `python3 -I tools/atlas.py next card -n 2` and print the output.
5. Create a new branch `duet-job-0` and a file `duet/reports/job-0.md` (commit only that file; do not merge the branch) that says, for each of these, "worked" or "did not work" and the exact error text if it did not: reading files, running python, writing a file, creating a branch, committing, pushing the branch. Add the four outputs above.
6. In plain words, tell me anything you could not do and what you were missing, and whether you asked me for permission at any step.

Expected: every test passes; the gate prints "0 error(s)"; the pack line for I-A0009 reads `hash 59707f74cda8` (that hash is the proof that Duet sees the same data I tested; the token count is about 570); `next card` lists I-A0001 and I-A0149, the two ideas that need no parents.
