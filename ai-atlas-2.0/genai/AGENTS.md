<!-- V1 · 2026-12-23 14:33 CST -->
# AGENTS: how a session works on the Gen AI track

The rules of the sessions are in `../PROTOCOL_2026-12-22_V1.md`, the rules of the pages in `../METHOD_2026-12-22_V1.md`, the job of the track in `../START-GENAI_2026-12-22_V1.md`. The board is `ORDERS.md`. Your job is your card, `duet/jobs/KEY.md`. This page only says which command does what.

## Where things are

| path | holds |
|---|---|
| `data/` | the tables: layers, axioms, blocks, placements, sources, facts, landscape, radar, problems, drills, designs; `walk-rounds/` |
| `code/atlas/` | one Java class per axiom and block, in package `atlas` |
| `referee/` | `Ax<Class>.java`, `Bk<Class>.java` and their index files |
| `text/` | the pages: `0-A-<slug>.md`, `<layer>-B-<slug>.md`, `<layer>-chapter.md`, `problem-<id>.md`, `design-<id>.md` |
| `templates/` | the shape of each page |
| `tools/` | `genatlas.py` and its helpers |
| `duet/` | job cards, the referee rules, reports and verdicts |
| `build/` | the reading edition |

## The loop

1. `git fetch origin '+refs/heads/duet-genai-line:refs/remotes/origin/duet-genai-line' && git checkout -q --detach origin/duet-genai-line`
2. `cd ai-atlas-2.0/genai && python3 -I tools/genatlas.py start KEY`: makes your branch `duet-genai-KEY-<YYYYMMDD>-<HHMM>` (from your own unmerged branch if you have one, else from the line), prints your card and where things stand.
3. Small steps. After every file: `python3 -I tools/genatlas.py check`, and fix every ERROR.
4. About every 30 minutes, and at each chunk your card names: write `/tmp/unsure.txt` (one line per doubt: `item | what you doubt | why`, or `none` if that is true), then `python3 -I tools/genatlas.py finish KEY`. It checks, refuses files outside your ALLOW line, writes the report under `duet/reports/`, commits `finish KEY: ...` and pushes your branch. Then `start KEY` again and carry on.
5. When the card is met: `finish KEY done`. Only that marks the seat done when INT merges it.
6. Every 10 minutes and after each finish: read LEAD-ORDERS (`git fetch origin '+refs/heads/atlas-2-0:refs/remotes/origin/atlas-2-0' && git show origin/atlas-2-0:LEAD-ORDERS.md`) and obey STOP, HOLD and the `GENAI:` line.

Write the refspecs out as above: a single-branch clone leaves a plain `git fetch origin` stale without saying so.

## Commands

`check` · `status` (counts, gaps, the memory list of KEEP blocks) · `show <id | lane such as L3a or 3a | "layer 3" | seat>` · `apply <walk round file>` · `referee [Class ...]` · `start KEY` · `finish KEY [done]` · `merge` (INT only) · `gate 1 | 2 N | 3 N | 4` · `build`.

## Ids and tables

- Facts `F-<SEAT>-001`, problems `PR-<SEAT>-001`, drills `DR-<SEAT>-001`, designs `DS-<SEAT>-001`: the seat in the id keeps parallel seats apart.
- Blocks and placements change only through a walk round, `data/walk-rounds/<SEAT>-<YYYYMMDD>-<n>.txt`, first line `# V1 · <time> CST`, then one operation per line:

```
NEW B-new-slug | Name | lane | need,need | NumPy or PyTorch name, or: no NumPy or PyTorch name | KEEP or DERIVE | what broke, in 45 words or fewer
REVISE B-slug | name or needs or shelf or keep or note | new value
PLACE PR-P1-001 | B-one,B-two
UNPLACE PR-P1-001 | B-one
```

A lane seat (`L...`) adds and revises only in its own lane; other seats only place; `UNPLACE` is for A0 and the lead.

## What the checker holds you to

A block needs only axioms and blocks of the same or an earlier layer, with no cycle; its class compiles with only the classes of that closure; every CONTRACT id exists; a page follows its template and its Java equals the class; a Fact has a source that was read and is not past its `recheck`; a drill recomputes; files start with a version and a time that is not in the future.

## When INT cannot merge you

INT writes the reason under "Needs fix" in `ORDERS.md`. Run `start KEY` again (it continues on your branch), then `git merge origin/duet-genai-line`, resolve, `check`, `finish KEY done`. Never rebase or force.

Blocks of the AI track are written `ai/B-slug` and may be used only if `../CONTRACT_2026-12-22_V1.md` lists them. Questions for the lead go in `QUESTIONS-FOR-LEAD.md` (Director only).
