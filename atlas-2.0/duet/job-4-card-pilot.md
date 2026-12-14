# Job 4: card pilot (ten cards, then a full check)

Goal: write ten cards through the real loop, learn what a card costs, and find out what goes wrong before it goes wrong a thousand times. Run Job 6 on all ten afterwards, in a separate task.

Run this after Jobs 2 and 3. Before you paste: read Settings > Usage; afterwards read it again and tell me both numbers and how many cards were written (they go in `duet/cost-log.csv` with `unit` = cards).

Paste everything below the line into a new Duet task.

---

Open the repository https://github.com/vij658/AlgorithmEvolutionAtlas, branch `atlas-2-0`. Read `CLAUDE.md` and `templates/card.md`, and look at `data/ideas/I-A0009.md` once as a worked example. Create the branch `duet-job-4`.

Write ten cards, one at a time:

1. Pick the next idea. First run `python3 -I tools/atlas.py next redo -n 5`: the two cards already in the repository were written before any problem was placed, so they are probably listed. Redo those first; they count toward your ten. For the rest, up to four cards in all use `python3 -I tools/atlas.py next card -n 1`, and for the remaining ones run `python3 -I tools/atlas.py next card -n 40 --any` and choose ideas that have two or more parents.
2. Run `python3 -I tools/atlas.py pack IDEA` and read nothing else about the idea.
3. Write `data/ideas/IDEA.md` from the template, in your own words. Use the problems the pack lists, or placed problems; put the Wall as a real number you have worked out; for History say unknown unless the pack or your sources give a documented origin. A made-up origin is a failure; "unknown" is not.
4. Run `python3 -I tools/atlas.py gate data/ideas/IDEA.md`. Fix every ERROR. If you cannot make it pass in three tries, run `python3 -I tools/atlas.py log IDEA card fail --note "why"` and take the next idea.
5. Run `python3 -I tools/atlas.py log IDEA card ok`.

Do not verify your own cards.

Finish: `python3 -I tools/atlas.py gate --all`, `python3 -I tools/test_atlas.py`, and `python3 -I tools/atlas.py status`. Write `duet/reports/job-4.md` with: the ten idea ids, how many gate errors each card needed before it passed (that shows which rule is hardest to follow), and the three things in the template or the rules that were unclear. Then commit with `git add data duet/reports` and nothing else (scratch files stay in `/tmp`, never in the repository), push your branch `duet-job-4` only, and do not merge it and do not touch `atlas-2-0` or `main`: whoever reads your report folds it in after checking it.
