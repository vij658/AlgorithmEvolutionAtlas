<!-- V1 · 2026-12-23 14:12 CST -->
# C4: a second reader for the skeleton of chapter 2 (report only)

Seat C4, branch `duet-aws-C4-20261223-1410`. I read `DESIGN-CH2.md` sections 4 and 5 first and worked every figure below with `python3 -c` from the model's inputs, before I opened `data/rungs.csv` (limit and note), the drills `DR-300` to `DR-327` or the header of `referee/ArLadder.java`. Nothing in the repository was changed except this file.

## 1. The numbers, derived blind

Conventions I used: GB = 1,000 MB; a year 365 days (8,760 hours, 525,600 minutes) and a month 730 hours (43,800 minutes), as the drills do; peak budget 2.4 core-seconds a second times 86,400, divided by 3 for the peak.

| quantity | my figure | row or drill figure | verdict |
|---|---|---|---|
| calls a second per DAU at the peak | 0.003472 | 0.003472 (section 4) | agrees |
| program CPU per DAU-day | 1.000 core-s | 1.000 (section 4) | agrees |
| database CPU per DAU-day | 0.376 core-s (288 + 72 + 16 ms) | 0.376 (DR-301) | agrees |
| DAU one program server carries | 69,120 | 69,120 (DR-302, header) | agrees |
| DAU the database carries | 183,829.8, so 183,829 | 183,829 (AR-02, DR-307) | agrees |
| DAU one box carries, processor only | 50,232.6, so 50,232 | 50,232 (DR-303, header); "about 50,000" (AR-00 note) | agrees |
| program servers at the database limit | 3 (they carry 207,360) | 3, 207,360 (AR-02, DR-308) | agrees |
| photo MB per DAU-year | 219 (0.3 x 365 x 2) | 219 (section 4) | agrees |
| DAU whose photos and rows fill 800 GB in a year | 3,645.07, so 3,645 | 3,645 (AR-00, DR-300) | agrees |
| DAU whose rows alone fill 800 GB in a year | 1,685,985.2, so 1,685,985 | 1,685,985 (AR-04, DR-313) | agrees |
| DAU whose rows fill two shards | 3,371,970 | 3,371,970 (AR-05, DR-318) | agrees |
| availability of one box (machine and volume) | 0.998001; 17.5 h a year, 87.6 min a month | 0.998001, 17.5 h (header) | agrees, but see finding F3 on the zone factor |
| program machine, database machine and volume in series | 0.997003; 131.3 min a month (2.2 h) | 0.997003, 131.27 min (AR-01, DR-304, DR-305) | agrees with the rows; the rung table of `DESIGN-CH2.md` section 5 calls it "two machines in series", which give 0.998001 (finding F2) |
| minutes a month a 99.9 percent target allows | 43.8 | 43.8 (DR-306) | agrees |
| a pair of each tier in one zone | 0.9996950; 2.67 h a year | 0.999695, 2.67 h (AR-03, DR-309, DR-310) | agrees, when each database side is a machine and its volume; with the volume as its own pair the figure is 0.999697, 2.66 h (same verdict) |
| minutes a year a 99.99 percent target allows | 52.56 | 52.6 (AR-03) | agrees |
| program servers in three zones, database pair in two | 0.99999472; 2.78 min a year | 0.9999947152, 2.78 min (AR-04 note, DR-314, DR-315) | agrees; I also listed all eight zone states with the shared zone events, and the two ways differ by about 1e-10 |
| DAU the database carries with 90 percent cache hits | 1,329,230 (52 ms a DAU-day) | 1,329,230 (AR-03 note, DR-311) | agrees |
| most the primary can carry with replicas taking every read | 4,320,000 (16 ms) | 4,320,000 (AR-03 note, DR-312) | agrees |
| smallest whole hit percentage for 500,000 DAU | 67 (66.04 needed) | 67 (header) | agrees |
| chance a feed load is slow, S = 1, 2, 3, 8 | 1.00, 1.99, 2.97, 7.73 percent | the same (AR-05, AR-07, DR-316, DR-323) | agrees |
| most S that keeps slow feed loads at 2 percent | 2 | 2 (DR-317) | agrees |
| cost of a user-day with feeds filled on write | cannot be derived from section 4 (missing input, F1); with my assumption (200 inserts at 1 ms, the post's own write at 4 ms, 3 reactions at 4 ms, 96 one-row reads at 1 ms with 10 percent missing the cache) 0.2256 core-s | 0.2216 (DR-319) | differs by 0.004 core-s (1.8 percent): DR-319 drops the 4 ms write of the post itself (finding F4); I think 0.2256 is right if the post row is still written |
| DAU a shard carries, feeds filled on write | 306,383 with my cost | 311,913 (AR-06, DR-320) | differs by 1.8 percent, from F4; 32.6 shards still round to 33, so nothing downstream moves |
| shards at 10 million DAU | 33 (either cost) | 33 (DR-321) | agrees |
| program servers at 10 million DAU | 145 (144.68 up) | 145 (AR-06) | agrees |
| machines with a standby for each shard | 211 (145 + 66) | 211 (AR-06) | agrees |
| days between machine failures across 211 | cannot be derived: section 4 gives availability, not a failure rate (missing input, F5); with one failure in 1,000 days each, 4.74 | 4.7 (AR-06, DR-322) | cannot tell |
| days between failovers across 33 shards | cannot be derived (missing input, F5); with the 1,000-day machine rate of DR-322, a primary fails over once in 1,000 days, so 30.3 days; with one failover a shard a year, 11.06 | 11.06 (AR-08, DR-324) | differs: the two invented rates disagree with each other by a factor of 2.7 (finding F6) |
| share of users one release reaches with 10 cells | 10 percent | 10 (AR-09, DR-325) | agrees |
| round trip over 8,000 km, and four trips | 80 ms, 320 ms (200 km per ms, from axiom Q02, not from section 4) | 80, 320 (AR-10, DR-326, DR-327) | agrees |

Findings from Part 1:

- F1 `missing input`: section 4 has no cost for a feed insert, no rule for what a feed load costs once feeds are filled on write, and no statement that the cache still applies on rung AR-06. The rung and DR-319 assume 1 ms an insert, one-row reads at 1 ms and 10 percent misses. I used the same, so the only gap is F4.
- F2 `wording`: the rung table in `DESIGN-CH2.md` section 5 says two machines in series give 0.997. Two parts give 0.998001; it is the program machine, the database machine and its volume (three parts) that give 0.997003, as `rungs.csv` and DR-304 say.
- F3 `model choice, small`: the one box and the two-tier series leave out the zone factor (0.9997) that the pair design multiplies in. With it, the series is 0.996704 (144.5 minutes a month) and the one box 0.997702. The verdicts do not change, but the zone is only counted from AR-03 on.
- F4 `differs`: DR-319 counts 200 feed inserts, 3 reactions and the read misses, but not the 4 ms write of the post itself, which the model's day still contains (4 writes: 1 post, 3 reactions). With it: 0.2256 core-s, 306,383 DAU a shard; 33 shards, 211 machines and 4.74 days stay as they are.
- F5 `missing input`: section 4 gives each part's availability (99.9 percent) but no failure rate or repair time. One failure in 1,000 days (DR-322) fits 99.9 percent only if a repair takes about a day; that link is not written anywhere.
- F6 `differs, inside the model`: DR-322 says each machine fails once in 1,000 days; DR-324 says each shard fails over once a year. A shard fails over when its primary fails, so the first rate gives about 0.37 failovers a shard-year and one somewhere every 30.3 days, not 11.06. Either number makes failover routine, so the force of AR-08 stands; the lead should pick one rate and use it in both drills.
