<!-- V1 · 2026-12-21 18:24 CST -->
<!-- Template for one block page (text/<layer>-<block-id>.md). Copy it, fill every part, delete these notes. -->
# B-id · Name of the block

Layer N · level L (from `show B-id`) · lenses: perf, rel · keep or derive: KEEP

## The pressure

Two or three sentences. What went wrong in the design one layer down that makes this block necessary? Name the number that broke (a rate, a size, a failure). The reader should feel the need before they see the answer.

## The block

**Picture.** One drawing in words or a tiny diagram a reader can hold in the head (60 words at most).

**Rule.** The rule as math or a short formula where there is one; otherwise one plain sentence.

**Cost.** What it costs: time, money, complexity, a new way to fail.

**Breaks when.** A condition that can be tested, not a vague worry.

**Unlocks.** The blocks and problems that stand on this one (ids; `show B-id` lists the placed ones).

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). The reasoning that does not change.

**Fact** (AWS, dated). One line per Fact row, in this form: claim, `F0xx`, as of YYYY-MM-DD. A Fact without a source row does not appear here. If no Fact backs it, write: none yet.

**Story** `[label: documented|independent|folklore|unknown]` `[src: source ids]`. How people came to need this, in three sentences or fewer. Unknown is a good answer; an invented origin is not.

## On AWS

Service names as pointers only (what to look up), each followed by one phrase on how it appears. No limits, prices or quotas here unless a Fact row backs them.

## In numbers

One sizing example with the expression the checker can recompute (a drill id, `DR-0xx`, or a new one proposed to the lead).

## Referee

The class in `referee/` that tests the rule, or `none: cited` if the block rests on documentation alone.
