<!-- V2 · 2026-12-21 18:28 CST -->
# AWS Atlas 2.0

System design on AWS, built the way the algorithm Atlas was built: axioms first, then blocks that stand only on what came before, then designs that stand on blocks. Skeleton started 2026-12-21.

**Status:** skeleton. The folder holds the rules, the design, 24 axioms (5 settled, 19 draft), 73 draft blocks in layers 1 to 8, the problem catalog (97 LeetCode design problems, 55 original design prompts, 24 sizing drills, 18 outage write-ups to read, 14 exam tasks), 56 sources and 13 dated facts, a checker, three Java referees and five Duet jobs. Nothing is written as a book chapter yet.

## Run it

```
cd aws-atlas-2.0
python3 -I tools/awsatlas.py check            # must print CHECK PASSED
python3 -I tools/awsatlas.py status           # counts by file and layer
python3 -I tools/awsatlas.py show Q03         # one axiom, block, design, drill, outage or problem (also: show 146)
python3 -I tools/awsatlas.py referee          # compile and run the Java referees, write their results back
python3 -I tools/awsatlas.py apply FILE       # apply a walk round from data/walk-rounds/ (add --lead for the lead)
python3 -I tools/awsatlas.py start KEY        # Duet: begin job KEY on its own branch
python3 -I tools/awsatlas.py finish KEY       # Duet: check, report, commit and push that branch
```

Needs Python 3.9 or later, and Java 11 or later for `referee`. Nothing else.

## Layout

| Path | What |
|---|---|
| `DESIGN.md` | the approach: mapping, axioms, layers, referees, facts that expire |
| `CLAUDE.md` | ten rules for every session |
| `AGENTS.md`, `duet/` | Duet instructions and board, job cards (S1, S2, S3, R1, W1), prompts, reports, lead notes |
| `data/` | axioms, layers, lenses, sources, facts, blocks, placements, problems, designs, drills, outages, exam tasks; `walk-rounds/` keeps every round that built the blocks |
| `templates/` | the block model card, the design walk, the fact row |
| `referee/` | Java simulations and exhaustive checks, one class per axiom, and `INDEX.csv` |
| `tools/` | `awsatlas.py` (command line), `awscheck.py` (the checks), `awswalk.py` (apply rounds), `awsdata.py` (helpers) |
| `text/`, `cfn/` | the book text and the CloudFormation referee; empty until the walk is done |

## Porting

This folder stands alone. Copy it anywhere (a private repository is better than this public one for anything private). Its only optional link outside itself is `../atlas-2.0/data/leetcode-problems.csv`, used to cross-check the LeetCode rows when it is present. The inputs it was built from are indexed in `../aws/INPUTS.csv`.
