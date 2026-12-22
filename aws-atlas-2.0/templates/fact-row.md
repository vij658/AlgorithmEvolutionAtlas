<!-- V1 · 2026-12-21 18:24 CST -->
# How to write a Fact row (`data/facts.csv`)

A Fact is a claim about AWS that can change. It is allowed only with a source that was actually read. Columns:

| column | what goes in it |
|---|---|
| `fact_id` | next free `F` number (`F014`, `F015`, ...) |
| `claim` | one claim, in your own words, 90 words at most; no URL; no quotation of 16 words or more |
| `source_id` | a row in `data/sources.csv` whose `checked` is `yes` |
| `as_of` | the real date you read the source (`TZ=America/Chicago date '+%Y-%m-%d'`) |
| `recheck` | the date after which the claim must be read again: six months out for a documented behaviour, three months out for a quota, a price, a count or a list |
| `status` | `ok`, or `unverified` when you could not confirm it |
| `axiom` | the axiom it backs (`M01` and so on), or blank |
| `note` | a doubt or a limit of what the page said; blank if none |

## Good and bad

Good: `Standard S3 storage is designed for very high durability and for lower availability than durability; the two numbers differ.` One idea, no figure you did not read, source and date attached.

Bad: `S3 never loses data.` It is a guarantee nobody wrote down. Bad: a quota with no date. Bad: a sentence that is the page's own sentence with two words changed.

## When the page said less than you hoped

Write what it did say. If a common belief is not on the page you read, do not add it: write the claim you are not sure of with `status` `unverified` and say in `note` what you looked for. Unknown is not zero.

## When a Fact goes stale

The check fails a Fact whose `recheck` date has passed. Read the source again: if it still says the same, set `as_of` to today and move `recheck` forward; if it changed, change the claim, and look for the blocks and axioms that rest on it (`show F0xx`, then search `data/axioms.csv` and `text/`).
