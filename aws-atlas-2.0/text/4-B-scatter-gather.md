<!-- V1 · 2026-12-21 20:05 CST -->
# B-scatter-gather · Scatter and gather

Layer 4 · level 4 · lenses: perf · keep or derive: KEEP

## The pressure

Data split by hash over 18 stores answers key lookups in one call, but a search for "every product mentioning blue" could match on any store. No single store knows the answer, so the question has to go to all of them.

## The block

**Picture.** A teacher hands the same question to every row of the class, collects the slips, and reads out the combined answer. The lesson waits for the slowest row.

**Rule.**
- calls per query = number of splits n
- time = the slowest of the n answers, plus the merge
- chance a query is slow = 1 − (1 − p)^n

**Cost.** Every split sees every query, so adding splits adds data room but does not lower the query load on each split: at 5,000 queries a second, each of 18 splits still gets 5,000. The merge is work too, and the slowest split sets the time.

**Breaks when.** The split count grows. With each call slow 1 time in 100, 18 splits make about 16.5 percent of queries slow and 100 splits about 63 percent. Answering from the fastest 95 of 100, or keeping a second copy of each split and taking the first answer, trades accuracy or cost for time.

**Unlocks.** Problem LC-0023 (merging the sorted partial answers).

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). The probability that all n answers are fast is the product of each one being fast, which shrinks as n grows.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have read no source on its history.

## On AWS

Pointers only: the block row names no service. Search engines and any table scanned across its splits work this way.

## In numbers

DR-010: 100 × (1 − 0.99^100) = 63.4 percent of 100-way queries are slow.

## Referee

none: cited until the R1 branch is folded. Its class Q07FanOut checks the tail formula against every pattern and a simulation.
