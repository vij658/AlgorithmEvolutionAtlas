<!-- V2 · 2026-12-21 21:46 CST -->
# Job DP1: design walkthroughs DS-003 to DS-021

ALLOW: text/design-DS-00[3-9].md text/design-DS-01[0-9].md text/design-DS-02[01].md data/walk-rounds/dp1-*.txt data/placements.csv data/blocks.csv

## Why

A design is the capstone of the book: a whole system walked up from one machine, one pressure at a time, every step standing on a block that already exists. The checker holds a design page to a fixed shape (`tools/awscheck.py`, function `check_design_pages`), and the reading edition shows the pages in its own section, "The designs". Two finished models exist: `text/design-DS-001.md` (five steps, a read-heavy design) and `text/design-DS-002.md` (six steps, a coordination design). Read both before you start: the shape, how every number is worked out in the line, how short a step is, how each "Next" hands the thread to the next step. The template is `templates/design.md`. The owner reads these on a phone and wants a story that is enjoyable to follow, not a list of patterns: each step must feel forced by the one before it.

## The pages

One file per design, `text/design-DS-NNN.md`, for DS-003 to DS-021, in id order. DS-001 and DS-002 are the lead's model pages and are done.

## How to write one page

0. `git fetch origin`. Skip a design whose page already exists on `origin/atlas-2-0`.
1. `python3 -I tools/awsatlas.py show DS-NNN` gives the prompt, the scale, the layers the design presses on, and the blocks, drills and outages the walk placed on it. Read the page of each of those blocks (`text/<layer>-B-id.md`: the Rule and Breaks-when lines) before you write; a step may use a block's rule but must never contradict it.
2. Work every number out with `python3 -c` and write the working in the line (rate = users x actions / 86,400). Round only at the end. The figures of a design are invented unless a Fact row gives them: say "the figures are invented" once in The ask, and never present an invented figure as an AWS limit, price or quota.
3. Write the page in the shape of `templates/design.md` and `text/design-DS-001.md`: the stamp line, the title line, then the seven sections in order (The ask, Version 1: one machine, Then, one pressure at a time, The finished picture, Alternatives not taken, The six lenses one line each, Referee), and a Story section only if step 8 allows.
4. Steps: three to ten, each headed `### Step N · short name` with the four lines **Pressure.** **Block.** **Cost.** **Next.** in that order. Order the steps as the layers do (many machines, copies, splits, time, failure, agreement, operation) and skip what the ask never needs, saying so in the last Next line. Every Pressure carries the number that breaks. Across the whole design at least three different blocks, and every block you name is a real id.
5. The finished picture is a table with three columns (requirement, block, AWS pointer) and at least three rows. The third column holds service names only. A sentence about what a service does or limits needs a Fact id of status `ok` that says so (search `data/facts.csv`); without one, drop the sentence. Unknown is not zero.
6. The ask ends with a `DR-` id of an existing drill that does the same sum, or a line starting `proposed:` that writes the expression out.
7. Referee: name a class from `referee/INDEX.csv` whose rule the design uses and say, in one honest sentence, what it checks; say which sums are only proposed. Or `none: cited`.
8. Story: leave it out unless an outage is placed on the design, its row in `data/outages.csv` has status `read`, and its source row has `checked=yes`. Then one or two sentences, `[label: documented]`, with the outage id.
9. Own words. No URL, no quotation of 16 words or more, nothing copied from AWS pages, courses or books.
10. If a step needs a block the walk did not place on the design, add one `PLACE DS-NNN | B-id,B-id` line in your own round file `data/walk-rounds/dp1-<date>-NN.txt` (first line `# V1 · <date> <time> CST`) and run `python3 -I tools/awsatlas.py apply` on it; PLACE lines only, never NEW or REVISE. If no block fits a pressure, write in the page that the pressure is left open, and list it in /tmp/unsure.txt; never invent a block.
11. After each page run `python3 -I tools/awsatlas.py check` and fix every error and every warning. Length: aim for 1,000 to 1,300 words (a design with six or more steps runs longer); the checker accepts 500 to 1,500.

## Done when

Every page in the range exists, `check` prints `CHECK PASSED` with 0 warnings, and `/tmp/unsure.txt` lists `page | DS-NNN | what you are least sure of` (a number that rests on an invented assumption, a step where two blocks could answer the pressure, a design the blocks do not fit well). Push a checkpoint after every four pages (`finish DP1`, then `start DP1`); then run `finish DP1`.
