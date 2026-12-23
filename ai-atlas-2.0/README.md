<!-- V1 · 2026-12-22 18:35 CST -->
# AI and Gen AI Atlas 2.0 (`ai-atlas-2.0`)

Two new Atlases built the way the algorithm Atlas and the AWS Atlas were built: axioms first, blocks that stand only on earlier blocks, problems that stand on blocks, every Logic claim checked by a Java program, every Fact sourced and dated, each idea with a small story and a clear "keep or derive", readable on a phone. One folder, two tracks:

- **ai**: the foundations of AI for the owner's online Master of Science in AI (term starts 2027-01-08).
- **genai**: generative AI, standing on the AI track through a written contract, so both can be built at the same time.

**Status:** prompts only (written Tue 2026-12-22). Nothing is built yet. The first session of each track builds its skeleton, then more sessions build the rest in parallel, without the lead.

## Start a track

The owner pastes one of these into Duet (each runs on its own; pasting both burns the credit faster):

```
Open https://github.com/vij658/AlgorithmEvolutionAtlas on branch atlas-2-0. Read ai-atlas-2.0/README.md, then ai-atlas-2.0/PROTOCOL_2026-12-22_V1.md and ai-atlas-2.0/START-AI_2026-12-22_V1.md, and follow them exactly. You are the Director of the AI Atlas: start seat A0 now, then the later seats as the protocol says, until its credit rules say stop.
```

```
Open https://github.com/vij658/AlgorithmEvolutionAtlas on branch atlas-2-0. Read ai-atlas-2.0/README.md, then ai-atlas-2.0/PROTOCOL_2026-12-22_V1.md and ai-atlas-2.0/START-GENAI_2026-12-22_V1.md, and follow them exactly. You are the Director of the Gen AI Atlas: start seat A0 now, then the later seats as the protocol says, until its credit rules say stop.
```

If a newer version of a file below exists in this folder (a higher `V` number), read that one instead.

## Files

| File | What |
|---|---|
| `METHOD_2026-12-22_V1.md` | what a page must contain: axioms, blocks, layers, Fact, Logic, Story, keep or derive, referees, the reader's rules, notation |
| `PROTOCOL_2026-12-22_V1.md` | how sessions run without the lead: branches, the line, the integrator seat, gates, credit thresholds, the never list |
| `START-AI_2026-12-22_V1.md` | the AI track: scope, layers, the skeleton seat A0, the seat table, the gates |
| `START-GENAI_2026-12-22_V1.md` | the Gen AI track: the same, plus the rules for facts that expire |
| `CONTRACT_2026-12-22_V1.md` | the ids the AI track provides and the Gen AI track may need |
| `inputs/README.md` | where the owner's own course material and notes go |

When a track is built it adds `ai/` or `genai/` here: its rules, tools, data tables, pages, Java classes, referees, board and orders.

## How the work flows

1. A0 (one session) builds the skeleton on a branch called `duet-<track>-line` and ends with the check passing.
2. The integrator seat merges every finished seat branch into the line and runs the gates. Other seats write only their own lane, on their own branches.
3. The lead folds the line into `atlas-2-0` and publishes the reading edition. The owner reads on his phone; he does not merge, download or upload.

## Moving this folder

Everything is inside `ai-atlas-2.0/`. The only links out are read-only: the copy source `aws-atlas-2.0/` (used once, by each A0) and the contract's `aws/` see-also ids. To move it to another repository, copy the folder, then change the branch names (`atlas-2-0`, `duet-ai-*`, `duet-genai-*`) in PROTOCOL section 2 and in the two START files. Until then the repository is public: nothing private goes in this folder.
