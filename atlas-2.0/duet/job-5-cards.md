# Job 5: cards (the loop, at scale)

Goal: write the remaining cards, level by level. One task writes a fixed number of cards and stops, so no task grows long. Start with N = 12 and change N after Job 4 has told you what a card costs: N = the daily budget divided by the cost of a card, divided by the number of tasks you run that day.

Before each task: read Settings > Usage; afterwards read it again and tell me both numbers and how many cards were written (they go in `duet/cost-log.csv`).

Paste everything below the line into a new Duet task (replace N).

---

Open the repository https://github.com/vij658/AlgorithmEvolutionAtlas, branch `atlas-2-0`. Read `CLAUDE.md` and `templates/card.md`, and look at `data/ideas/I-A0009.md` once. Create the branch `duet-job-5-DATE`.

First clear the queues, up to 5 each: `python3 -I tools/atlas.py next fix -n 5` (cards that failed their check; read the reason and rewrite them from a fresh pack) and `python3 -I tools/atlas.py next redo -n 5` (cards whose inputs changed; read the pack again and revise).

Then write N new cards, one at a time:

1. `python3 -I tools/atlas.py next card -n 1`
2. `python3 -I tools/atlas.py pack IDEA` (read nothing else about the idea)
3. Write `data/ideas/IDEA.md` from the template, in your own words.
4. `python3 -I tools/atlas.py gate data/ideas/IDEA.md`; fix every ERROR. If it will not pass in three tries, run `log IDEA card fail --note "why"` and move on.
5. `python3 -I tools/atlas.py log IDEA card ok`

Never verify your own cards. Stop after N cards, or at once if a gate error repeats on three cards in a row (that means a rule is unclear; report it instead of working around it).

Finish: `python3 -I tools/atlas.py gate --all`; write `duet/reports/job-5-DATE.md` with the cards written, the gate errors that came up most, and the ten sentences in your cards you are least sure of. Then commit with `git add data duet/reports` and nothing else (scratch files stay in `/tmp`, never in the repository), push your branch `duet-job-5-DATE` only, and do not merge it and do not touch `atlas-2-0` or `main`: whoever reads your report folds it in after checking it.
