<!-- V1 · 2026-12-22 03:17 CST -->
# Job RD3: a newcomer's read of the block pages of layers 6 to 8

ALLOW: duet/verify/*.md

## Why

The Atlas teaches by order of need: a few axioms, then blocks that stand only on earlier ones. The lead wrote the block pages, and second readers have checked their numbers and their facts. Nobody has yet read the pages the way a newcomer will: one after the other, knowing only what the pages before have said. The flow of the reading matters most. A reader should never meet a term, a figure or a leap that the earlier pages have not prepared. The lead has read these pages too often to see where that fails. You are the fresh reader: find where a first-time reader would stop, and say what is missing. Do not praise and do not rewrite.

Do not start before the refill on Tue 2026-12-22 at 13:00 CST (see the pre-signed GO in `LEAD-ORDERS.md`).

## The reader you are

A programmer who knows ordinary arithmetic and has used web applications, but has never designed a distributed system and knows no AWS. You have read the 24 axioms once (`data/axioms.csv`: the name and the statement of each) and then the block pages in the order below, one after another, and nothing else. A term is known if an axiom statement, the page itself or an earlier page in the order explains it. An AWS service name is not a term to explain, unless the page relies on how that service works.

Before page 1, read the `**Rule.**` bullets of every page of layers 1 to 5 without reviewing them, so that you know what the reader has already met.

## Pages, in reading order (32 pages)

1. `text/6-B-timeout.md`
2. `text/6-B-retry-jitter.md`
3. `text/6-B-circuit-breaker.md`
4. `text/6-B-bulkhead.md`
5. `text/6-B-load-shedding.md`
6. `text/6-B-multi-az-service.md`
7. `text/6-B-static-stability.md`
8. `text/6-B-backup-restore.md`
9. `text/6-B-recovery-objectives.md`
10. `text/6-B-recovery-ladder.md`
11. `text/6-B-cell.md`
12. `text/6-B-capacity-floor.md`
13. `text/7-B-leader-election.md`
14. `text/7-B-lease-fencing.md`
15. `text/7-B-replicated-log.md`
16. `text/7-B-quorum-store.md`
17. `text/7-B-atomic-commit.md`
18. `text/7-B-saga.md`
19. `text/7-B-conflict-resolution.md`
20. `text/7-B-global-routing.md`
21. `text/7-B-multi-region.md`
22. `text/8-B-three-signals.md`
23. `text/8-B-slo-error-budget.md`
24. `text/8-B-alarm.md`
25. `text/8-B-safe-deploy.md`
26. `text/8-B-infra-as-code.md`
27. `text/8-B-least-privilege.md`
28. `text/8-B-encryption-keys.md`
29. `text/8-B-cost-levers.md`
30. `text/8-B-capacity-planning.md`
31. `text/8-B-game-day.md`
32. `text/8-B-tenant-isolation.md`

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

One file, `duet/verify/RD3-reader.md`. First line `<!-- V<n> - date time CST -->` with a real Chicago time (`TZ=America/Chicago date`). Then one line per page in reading order, `page | verdict`. Then a table with the columns `page | kind | where | quote | why a newcomer stops | a fix in your own words (40 words at most)`, one row per issue, in page order; `where` is the section of the page (The pressure, Rule, Cost, Breaks when, Logic, Fact, Story, On AWS, In numbers or Referee). The last line is `counts: ok N, small N, big N, issues N`.

Change no other file.

## Done when

Every page above has a verdict line, and `python3 -I tools/awsatlas.py check` prints `CHECK PASSED`. Push a checkpoint after every six pages (`finish RD3`, then `start RD3`), because the credit order in `LEAD-ORDERS.md` can stop you at any moment; then run `finish RD3`. Run only one RD3 session at a time.
