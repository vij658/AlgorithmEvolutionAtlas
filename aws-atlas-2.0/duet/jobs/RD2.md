<!-- V1 · 2026-12-22 03:17 CST -->
# Job RD2: a newcomer's read of the block pages of layers 4 and 5

ALLOW: duet/verify/*.md

## Why

The Atlas teaches by order of need: a few axioms, then blocks that stand only on earlier ones. The lead wrote the block pages, and second readers have checked their numbers and their facts. Nobody has yet read the pages the way a newcomer will: one after the other, knowing only what the pages before have said. The flow of the reading matters most. A reader should never meet a term, a figure or a leap that the earlier pages have not prepared. The lead has read these pages too often to see where that fails. You are the fresh reader: find where a first-time reader would stop, and say what is missing. Do not praise and do not rewrite.

Do not start before the refill on Tue 2026-12-22 at 13:00 CST (see the pre-signed GO in `LEAD-ORDERS.md`).

## The reader you are

A programmer who knows ordinary arithmetic and has used web applications, but has never designed a distributed system and knows no AWS. You have read the 24 axioms once (`data/axioms.csv`: the name and the statement of each) and then the block pages in the order below, one after another, and nothing else. A term is known if an axiom statement, the page itself or an earlier page in the order explains it. An AWS service name is not a term to explain, unless the page relies on how that service works.

Before page 1, read the `**Rule.**` bullets of every page of layers 1 to 3 without reviewing them, so that you know what the reader has already met.

## Pages, in reading order (24 pages)

1. `text/4-B-hash-partition.md`
2. `text/4-B-range-partition.md`
3. `text/4-B-consistent-hashing.md`
4. `text/4-B-hot-key-split.md`
5. `text/4-B-shard-map.md`
6. `text/4-B-secondary-index.md`
7. `text/4-B-fan-out-write.md`
8. `text/4-B-fan-out-read.md`
9. `text/4-B-scatter-gather.md`
10. `text/4-B-unique-ids.md`
11. `text/4-B-location-index.md`
12. `text/5-B-queue.md`
13. `text/5-B-append-only-log.md`
14. `text/5-B-pub-sub.md`
15. `text/5-B-idempotent-consumer.md`
16. `text/5-B-dead-letter.md`
17. `text/5-B-backpressure.md`
18. `text/5-B-ordering-keys.md`
19. `text/5-B-time-window.md`
20. `text/5-B-delayed-work.md`
21. `text/5-B-outbox.md`
22. `text/5-B-dependency-order.md`
23. `text/5-B-change-stream.md`
24. `text/5-B-running-aggregate.md`

## For each page

Read the whole page. Report at most five issues for it, the ones that would stop a newcomer most. Each issue has one kind:

- TERM: a technical word that nothing before it explains well enough to follow the argument. Name the word, where it is first used and where it is first explained, if anywhere.
- VAGUE: a claim the reader cannot check: no figure or example where one is called for, or "usually", "often" or "it depends" carrying the weight. Propose a figure or an example only if the page's own givens or its Fact rows supply it.
- LEAP: a step in the Rule or in "Breaks when" that does not follow from the lines above it.
- PICTURE: the picture suggests something the block does not do, or hides what it does.
- MATCH: "Cost" or "Breaks when" does not fit the Rule (it breaks on something the Rule never assumed, or the cost is not what the Rule produces).
- FLOW: the pressure does not create the need for the block, or the page never says what the reader gains. A pointer to a later block is allowed where it only says where an answer comes later; report it only when the argument leans on the later block.
- CLASH: the page contradicts an axiom, another page or one of its own Fact rows. Name both places.

Give each page a verdict: `ok` (nothing a newcomer would stop at), `small` (wording fixes) or `big` (needs a rewrite or a missing piece). Most pages should get `ok` or `small`; use `big` only when you can say in one line what is missing.

Own words everywhere. Quote at most 12 words from a page, in quotation marks, and never a quote of 16 words or more. Change no page and fix nothing: the lead decides.

## Output

One file, `duet/verify/RD2-reader.md`. First line `<!-- V<n> - date time CST -->` with a real Chicago time (`TZ=America/Chicago date`). Then one line per page in reading order, `page | verdict`. Then a table with the columns `page | kind | where | quote | why a newcomer stops | a fix in your own words (40 words at most)`, one row per issue, in page order; `where` is the section of the page (The pressure, Rule, Cost, Breaks when, Logic, Fact, Story, On AWS, In numbers or Referee). The last line is `counts: ok N, small N, big N, issues N`.

Change no other file.

## Done when

Every page above has a verdict line, and `python3 -I tools/awsatlas.py check` prints `CHECK PASSED`. Push a checkpoint after every six pages (`finish RD2`, then `start RD2`), because the credit order in `LEAD-ORDERS.md` can stop you at any moment; then run `finish RD2`. Run only one RD2 session at a time.
