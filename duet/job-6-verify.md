# Job 6: verify (a fresh session checks the cards)

Goal: a session that did not write a card checks it. This is the main protection against a plausible-sounding card that is wrong. It must be a different task from the one that wrote the cards. Check every card for the first hundred; after that one in three; later one in five.

Before you paste: read Settings > Usage; afterwards read it again and tell me both numbers (they go in `duet/cost-log.csv` when the branch is folded in).

Paste everything below the line into a new Duet task (replace K with how many to check).

---

Open the repository https://github.com/vij658/AlgorithmEvolutionAtlas, branch `atlas-2-0`. Read `CLAUDE.md`. Create the branch `duet-job-6-DATE`. You did not write these cards. Be strict: a failed check with a specific reason is useful; a pass you are unsure of is not.

For up to K cards:

1. `python3 -I tools/atlas.py next verify -n 1`. If it says drafts are out of date and wait in `next redo`, do not check those: a card written against older inputs cannot be marked verified. Report their ids in your report and move on to the next card, or stop if there are none.
2. Read the card (`data/ideas/IDEA.md`) and its pack (`python3 -I tools/atlas.py pack IDEA`).
3. Check each of these, and write down the result:
   - The Wall: redo its arithmetic yourself. Is the number right, and does it really break the old approach?
   - Each row of Problems: does the problem really fit its delta (`anchor`, `constraint`, `structure`, `combo`)? Is the "why" true of that problem? The gate prints a warning for a problem that was placed with low confidence: those are the rows to look at hardest. If one is wrong, run `python3 -I tools/atlas.py place --drop PROBLEM IDEA --note "why"` and then fail the card, because the card used it. A pass confirms the placements the card features.
   - The Invariant: is it true at every step, and does it make the answer correct?
   - Cost: are the time and space right, and is the condition for it to work stated?
   - History: is every claim labelled? Does a `documented` bullet have a source that could really say that? Is any person, date or origin story invented?
   - Dimensions: does each bullet say what the pack line says?
   - Own words: does any sentence look copied from a book, a site or a problem statement?
4. If everything holds, run `python3 -I tools/atlas.py verify IDEA ok`. Otherwise run `python3 -I tools/atlas.py verify IDEA fail --note "the first thing wrong, in one sentence"`. Do not edit the card yourself.

Finish: `python3 -I tools/atlas.py gate --all`. Write `duet/reports/job-6-DATE.md` with how many passed and failed, every failure note, and the kinds of mistake you saw more than once, since those should become a rule in `CLAUDE.md` or the template. Then commit with `git add data duet/reports` and nothing else (scratch files stay in `/tmp`, never in the repository), push your branch `duet-job-6-DATE` only, and do not merge it and do not touch `atlas-2-0` or `main`: whoever reads your report folds it in after checking it.
