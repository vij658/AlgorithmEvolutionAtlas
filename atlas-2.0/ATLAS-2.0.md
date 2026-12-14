# Atlas 2.0

Atlas 1.0 is the book and its code: a strict timeline in which every algorithm enters as the fix for something that hurt.
Atlas 2.0 is the same Atlas held as a **graph of ideas in data files**. Every view (the book's chapter map, the learner's skill tree, the problem map, the recognition guide) is generated from those files. Nothing lives only in a chat or a loose document.

## The grammar (the same for every idea, in every domain)

| Field | Question it answers |
|---|---|
| **need** | What hurt? What could people not do? |
| **wall** | Why did the old way fail? Give a number (for example, a nested scan is O(n²), and at n = 100,000 that is 10¹⁰ steps). |
| **fix** | The new idea, in one plain sentence. |
| **invariant** | Why the fix is correct. |
| **parents (A, B) and glue** | A ⊕ B = C. The glue is the one new thing that joins them. |
| **cost** | Time and space regime, so the "small constraints" cues are derived, not memorized. |
| **cues** | What a problem looks like when it needs this idea (our own words). |
| **book / code** | Link to the chapter and the Java program, when they exist. |

The grammar is not specific to algorithms. Consistent hashing is hashing ⊕ a sorted ring (wall: adding a server remaps almost every key). Attention is key-value lookup ⊕ weighted averaging. That is how AWS system design, MSAI and GenAI join later.

## Data model (plain files, reviewed like code)

```
data/
  dimensions.csv             the registry: every input, its size, licence, visibility and status
  leetcode-problems.csv      facts: number, title, level, premium flag, kind, upstream time/space, tags
  a1000-items.csv            the 1000 names, one row each (an example of an extracted dimension)
  atlas-*.csv                the book's table of contents as rows: chapters, sections, came-from and leads-to links, labels, variants, canonical problems
  crosswalk-*.csv            links from one dimension's ids to another's, and how each link was made
  ideas.csv                  one row per idea (I-A0001 ...): name, kind, category, needs (parents), glue, merged_into
  idea-links.csv             an idea tied to an item of an input (private inputs: idea-links-private.csv)
  placements.csv             problem_id, idea_id, delta, also_needs, confidence, by
  pipeline.csv               the ledger: what was done to which idea, when, against which inputs
  ideas/<id>.md              one card per idea: the grammar above, with the history labelled
  proposals/                 a pass of parent choices kept apart so two passes can be compared
  progress.csv               personal tracking: id, status, date, note (not built yet)
tools/                       atlas.py (the one command), job.py (runs a Duet job), check_job.py, extract and build scripts, tests
templates/                   the card template
duet/                        the Duet kit: PROMPT.md, jobs/ (one card per job), templates/, reports/, cost-log.csv
views/                       generated pages (never edited by hand)
inputs/                      notes on how an input is used (the list itself is data/dimensions.csv)
```

`delta` is one of: **anchor** (the idea in its plainest form), **constraint** (same idea, a limit changes), **structure** (same idea, a different data shape), **combo** (needs another idea as well).

**Status ladder (Atlas tracking):** not started → solved with help → solved alone → can explain why → can vary it cold → retained after a gap. A node unlocks when its parents reach "solved alone".

## Dimensions: every input is registered

An input is a **dimension**: a source that says something about the same problems and ideas, in its own way. `data/dimensions.csv` lists every one, with its size, how its items are keyed, its licence, whether it may be public, and its status (planned, registered, extracted, crosswalked, verified). `python3 -I tools/dims.py check` fails when a count in the registry no longer matches the file it describes, or when a crosswalk points at an item that does not exist.

How a dimension becomes useful:

1. **Rows.** Extract it to plain rows keyed by its own ids (`data/a1000-items.csv` is the first example).
2. **Crosswalks.** A `data/crosswalk-*.csv` file links one dimension's ids to another's. Exact matches are recorded as such. A same-idea-different-name match (WQS binary search and the Aliens trick) is a proposal until a person checks it.
3. **The graph.** Ideas and their parents (`needs` in `data/ideas.csv`) carry the order. Nothing else decides what comes first. The book's table of contents is the spine (229 chapters in 27 eras) and seeds guesses, but its arrows say how ideas evolved in the story, not what must be understood first; the two are kept as different kinds of edge and never merged.
4. **Vectors, derived.** For similarity, gaps and "what next", each dimension contributes one block of a vector (the upstream tags as a multi-hot block, for example). Each block has a mask: a source that does not cover an item says nothing about it, which is not the same as saying no. Vectors are rebuilt from the files, never edited, and never decide order. In the upstream tags, 108 problems carry only the tag DP and their upstream levels are 1 Easy, 71 Medium and 36 Hard, so a tag vector cannot rank them.

## How one idea gets made

`PIPELINE.md` has the plan: why a trained model is not the tool, how every input is considered for every idea, what each stage reads and writes, what catches each kind of mistake, and the token cost of a touch. In short, a session reads a short **pack** that code builds from every registered input, writes one card, and the **gate** checks it. A card remembers the hash of the inputs it was written from, so a changed input marks only the cards it touches as out of date.

## How work becomes Atlas (the rules that keep it alive)

1. **Every fact is a record** (idea, placement, source, progress). If it matters, it is in `data/`.
2. **Views are generated.** Rebuild with `python3 tools/build_atlas_view.py` (the Atlas) and `python3 tools/build_hub.py` (the problem list). Never hand-edit `views/`.
3. **Every change is a branch**, and the checks must pass (`python3 -I tools/atlas.py gate --all` and `python3 -I tools/test_atlas.py`): the graph has no cycles, every link points at a real item, every card has its nine sections, its problems exist with the right titles, its history is labelled and sourced, and every input that has something to say about the idea is acknowledged.
4. **A new domain joins by the same grammar.** Its first three ideas are the test.
5. **Releases are tagged.** 2.0.0 is the algorithm spine with all problems placed. 2.x adds a domain or a deepening. `CHANGELOG.md` says what changed and why.
6. **Every session starts at `CLAUDE.md`.** Chat, Claude Code and Duet read the same rules and the same registry, so work from any of them lands in the same places.

## Where it lives

Atlas 2.0 sits in its own folder, `atlas-2.0/`, in the same GitHub repository as the original book and code, which stay where they were at the top level. All the paths in this document are relative to that folder, and every command is run from inside it.

One tree, two profiles (`python3 tools/stage.py public|private DEST`):

- **public**: the grammar and data model, the registry of public inputs, the scripts and tests, the LeetCode facts with their licence notice, the table-of-contents rows, the ideas, links, cards and ledger, the Atlas page, the hub page without any third-party grouping, and the Duet kit.
- **private**: all of the above, plus the private registry, the links to private inputs, the third-party pattern capture, the input bundles (AWS series and course companion, Track H starter) and the full hub.

Which repository gets which profile is the owner's decision. The script never commits or pushes, and it refuses to finish a public tree that contains private material.

## Duet build plan

See `duet/README.md` for the schedule, the job table and the one prompt that starts every job. In one line: the content to read and write is small, so the weekly credit is spent on redundancy where a mistake would spread (two independent passes for the parent graph, a fresh session to check cards) and not on volume. Your own time goes to reading the cards as they unlock.
