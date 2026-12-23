<!-- V2 · 2026-12-23 14:17 CST -->
# C5: an independent number audit of chapter 2 (rung pages AR-00 to AR-11, drills DR-328 to DR-372)

Every sum below was recomputed with python3 from the page text and the model in `DESIGN-CH2.md` section 4 (100 calls a user-day, 96 reads and 4 writes, peak 3 times, 4 cores at 60 percent, 800 GB disk, 12/1/4 ms database costs, 10 ms program cost, parts up 0.999, a zone down 0.0003), not from the drills' own expressions. AR-04's availability was also recomputed by listing every up and down state of three zones, three program servers and the database pair with the zone shared between the tiers, which the page's product leaves out. No page and no existing drill was changed.

## Part 1: the sums on the pages

| page | sum as written | my result | verdict |
|---|---|---|---|
| AR-00 | program: 100 calls × 10 ms = 1.0 core-second a user-day | 1.0 | agrees |
| AR-00 | 4 × 0.6 × 86,400 / (3 × 1.0) = 69,120 (DR-302) | 69,120 | agrees |
| AR-00 | database: 24 × 12 + 72 × 1 + 4 × 4 ms = 0.376 (DR-301) | 0.376 | agrees |
| AR-00 | both on four cores: 2.4 × 86,400 / (3 × 1.376) = 50,232 (DR-303) | 50,232.56 | agrees |
| AR-00 | photos 365 × 0.3 × 2 = 219 MB a year | 219 | agrees |
| AR-00 | disk 800,000 / 219.47 = 3,645 (DR-300) | 3,645.07 | agrees |
| AR-00 | the disk comes first by a factor of nearly fourteen | 50,232 / 3,645 = 13.78 | agrees |
| AR-00 | at 3,645 users the processor uses about 7 percent of its budget | 7.26 percent | agrees |
| AR-01 | four nines allow 0.0001 × 525,600 = 52.56 minutes a year | 52.56 | agrees |
| AR-01 | 0.999 × 0.999 × 0.999 = 0.997003 (DR-304) | 0.997002999 | agrees |
| AR-01 | down (1 − 0.997003) × 43,800 = 131.3 minutes a month, about 2.2 hours (DR-305) | 131.27; 2.19 hours | agrees |
| AR-01 | a 99.9 percent target allows 43.8 minutes (DR-306); misses by a factor of three | 43.8; 2.997 | agrees |
| AR-01 | the old box 0.998001, 87.6 minutes a month | 0.998001; 87.56 | agrees |
| AR-01 | a 2 TB disk holds about 9,000 users for a year (photos kept on the box) | 2,000,000 / 219.4745 = 9,112.7 | agrees |
| AR-02 | three servers carry 3 × 69,120 = 207,360 | 207,360 | agrees |
| AR-02 | 2.4 × 86,400 / (0.376 × 3) = 183,829.8 (DR-307) | 183,829.79 | agrees |
| AR-02 | 183,829 × 3 × 1.000 / (4 × 0.6 × 86,400) = 2.66, so 3 servers (DR-308) | 2.6597; 3 | agrees |
| AR-02 | a probe every 10 s, dropped after 3 misses: up to 30 s | 30 | agrees |
| AR-02 | peak 183,829 × 100 × 3 / 86,400 = 638.295 calls a second; 212.765 a server | 638.2951; 212.7650 | agrees |
| AR-02 | 212.765 × 30 = 6,383 calls at worst (DR-328) | 6,382.95 | agrees |
| AR-02 | both pairs up (1 − 0.001²)(1 − 0.001999²) = 0.999995004, 0.22 minutes a month (DR-329) | 0.9999950040; 0.2188 | agrees |
| AR-02 | 3 of 4 servers: 0.999⁴ + 4 × 0.001 × 0.999³ = 0.999994, 0.26 minutes a month (DR-330) | 0.99999401; 0.2624 | agrees |
| AR-03 | reads 24 × 12 + 72 × 1 = 360 ms, writes 16, 376 in all | 360; 16; 376 | agrees |
| AR-03 | 0.1 × 360 + 16 = 52 ms; 2.4 × 86,400 / (0.052 × 3) = 1,329,230 (DR-311) | 1,329,230.77 | agrees |
| AR-03 | writes only: 2.4 × 86,400 / (0.016 × 3) = 4,320,000 (DR-312) | 4,320,000 | agrees |
| AR-03 | budget for 500,000 users 138.24 ms; 3.6 a point of misses; hits ≥ 66.04, so 67 percent (DR-331) | 138.24; 66.044; 67 | agrees |
| AR-03 | one zone: (1 − 0.001²)(1 − 0.001999²)(1 − 0.0003) = 0.999695 (DR-309) | 0.9996950055 | agrees |
| AR-03 | down 2.67 hours a year, or 160 minutes (DR-310) | 2.6718 hours; 160.3 minutes | agrees |
| AR-03 | 52.6 minutes allowed is about a third of that | 52.56 / 160.3 = 0.328 | agrees |
| AR-04 | rows 800,000 / 0.4745 = 1,685,985.2 (DR-313) | 1,685,985.25 | agrees |
| AR-04 | 0.9997 × 0.999 = 0.9987003; 0.0012997³ = 0.0000000022 | 0.9987003; 2.195e-9 | agrees |
| AR-04 | 0.9987003 × 0.999 = 0.9977016; 0.0022984² = 0.0000052826 | 0.9977016; 5.2826e-6 | agrees |
| AR-04 | up (1 − 0.0000000022)(1 − 0.0000052826) = 0.9999947152 (DR-314) | product 0.9999947152; listing with shared zones 0.9999947153 | agrees (the two differ by 1.2e-10) |
| AR-04 | down 0.0000052848 × 525,600 = 2.78 minutes a year (DR-315) | 2.7777 (2.7776 by listing) | agrees |
| AR-04 | 25 servers carry 1,728,000 and 24 carry 1,658,880 | 1,728,000; 1,658,880 | agrees |
| AR-04 | ceil(25 ÷ (2/3)) = ceil(37.5) = 38, zones of 13, 13 and 12 (DR-332) | 38 | agrees |
| AR-04 | 13 more, 52 percent extra | 13 / 25 = 52 percent | agrees |
| AR-04 | over two zones 50, over four ceil(25 × 4/3) = 34 (DR-333) | 50; 34 | agrees |
| AR-04 | 52.56 − 2.78 = 49.78 minutes left (DR-334) | 49.782 | agrees |
| AR-04 | 24 failovers of 120 s take 48 minutes and fit; a 25th does not (DR-335) | 49.78 / 2 = 24.89, so 24 | agrees |
| AR-04 | both database machines in one zone is over 50 times worse (Referee) | 0.000304 / 0.00000528 = 57.5 | agrees |
| AR-05 | two shards hold 2 × 800,000 / 0.4745 = 3,371,970.5 (DR-318) | 3,371,970.50 | agrees |
| AR-05 | 1 − 0.99² = 0.0199 (DR-316); 1 − 0.99³ = 0.029701 | 0.0199; 0.029701 | agrees |
| AR-05 | floor(ln 0.98 / ln 0.99) = floor(2.01) = 2 (DR-317) | 2.0102; 2 | agrees |
| AR-05 | 3,371,970 × 24 × 3 / 86,400 = 2,810 feed loads a second; 5,620 calls (DR-336) | 2,809.98; 5,619.95 | agrees |
| AR-05 | 2 shards to 3 by hash mod n: 4 of 6 keys move (DR-337); on a ring one third | 2 of 6 residues agree; 2/3 move | agrees |
| AR-05 | the tail at eight: 7.7 percent | 7.73 percent | agrees |
| AR-06 | a user-day costs a shard (200 × 1 + 3 × 4 + 0.1 × 96 × 1) / 1,000 = 0.2216 (DR-319) | 0.2216 as written; 0.2256 with the post's own write | differs by 0.004 (1.8 percent): section 4 gives a user 4 writes at 4 ms, and the sum counts the three reactions and the 200 copies but not the write of the post itself; I think it belongs in, unless one of the 200 inserts is meant to be the author's own row |
| AR-06 | one shard carries 4 × 0.6 × 86,400 / (3 × 0.2216) = 311,913 (DR-320) | 311,913.36 as written; 306,382.98 with the post's write | differs by 5,530 users, for the same reason (the 33 shards of the next line stay 33 either way) |
| AR-06 | ceil(10,000,000 / 311,913) = ceil(32.06) = 33 shards (DR-321) | 32.06; 33 (32.64, still 33, at 306,382) | agrees |
| AR-06 | 10,000,000 / 69,120 = 144.7, so 145 program servers (DR-338) | 144.68; 145 | agrees |
| AR-06 | 145 + 33 × 2 = 211 machines (DR-339) | 211 | agrees |
| AR-06 | a failure every 1,000 / 211 = 4.74 days (DR-322) | 4.739 | agrees |
| AR-06 | 1,000,000 / 200 = 5,000 times the work of a post (DR-340) | 5,000 | agrees |
| AR-07 | 1 − 0.99⁸ = 0.0772553, 7.73 percent, nearly one load in thirteen (DR-323) | 0.07725531; 1 in 12.9 | agrees |
| AR-07 | 10,000,000 × 24 × 3 / 86,400 = 8,333.3 feed loads a second | 8,333.33 | agrees |
| AR-07 | three tries 25,000; three at each of two layers 75,000 (DR-341) | 25,000; 75,000 | agrees |
| AR-07 | a retry budget of 10 percent: 1.1 × 8,333.3 = 9,167 (DR-342) | 9,166.67 | agrees |
| AR-07 | one retry: 1 − 0.9999⁸ = 0.0008 (DR-343) | 0.00079972 | agrees |
| AR-07 | separate pools reserve 120 workers against 105 for three parts (from B-bulkhead: 3 × 40 against 3 × 700 × 0.05) | 120; 105 | agrees |
| AR-08 | a failover every 365 / 33 = 11.06 days (DR-324) | 11.061 | agrees |
| AR-08 | two majorities share a voter: 2 + 2 − 3 = 1 and 3 + 3 − 5 = 1 (DR-344) | 1; 1 | agrees |
| AR-08 | 145 + 33 × 3 = 244 machines (DR-345) | 244 | agrees |
| AR-08 | a failure every 1,000 / 244 = 4.10 days (DR-346) | 4.098 | agrees |
| AR-08 | 99.99 percent allows 3,153.6 s a year; 10 s is 0.3 percent (DR-347) | 3,153.6; 0.317 percent | agrees |
| AR-09 | a bad release reaches 100 / 10 = 10 percent with ten cells (DR-325) | 10 | agrees |
| AR-09 | a cell: ceil(1,000,000 / 311,913) = 4 shards of 3, ceil(1,000,000 / 69,120) = 15 servers, 27; ten cells 270 (DR-348) | 4; 15; 27; 270 | agrees |
| AR-09 | 270 against 244, 26 more, 10.7 percent (DR-349) | 26; 10.66 percent | agrees |
| AR-09 | a bug failing 10 percent in one cell of ten: 0.1 × 0.1 = 1 percent of all requests | 0.01 | agrees |
| AR-09 | the budget: 52.56 minutes a year, 4.32 in 30 days | 52.56; 4.32 | agrees |
| AR-09 | burn rate 0.01 / 0.0001 = 100; 30 / 100 = 0.3 days, 7.2 hours (DR-350) | 100; 7.2 | agrees |
| AR-09 | in all cells: 1,000, and 43.2 minutes (DR-351) | 1,000; 43.2 | agrees |
| AR-09 | 0.9999947152 × 0.99999 = 0.9999847152, down 0.0000152848 × 525,600 = 8.03 minutes a year (DR-352) | 0.99998471525; 0.0000152847; 8.0337 | agrees (the last written digit is cut, not rounded, a difference of 1e-10) |
| AR-10 | a round trip over 8,000 km: 2 × 8,000 / 200 = 80 ms (DR-326) | 80 | agrees |
| AR-10 | four trips 4 × 80 = 320 ms, over the 200 ms target (DR-327) | 320 | agrees |
| AR-10 | at 1,000 km: 10 ms a trip, 40 ms for four (DR-353) | 10; 40 | agrees |
| AR-10 | 10,000,000 × 4 × 3 / 86,400 = 1,389 writes a second; a 1 s lag puts 1,389 at risk (DR-354) | 1,388.89 | agrees |
| AR-10 | two Regions at 60 percent face 120 percent; each at most 50 percent (DR-355) | 120; 50 | agrees |
| AR-10 | both live 2 × 270 = 540 (DR-356); warm standby 1.5 × 270 = 405 (DR-357) | 540; 405 | agrees |
| AR-10 | moving takes at most 3 checks × 10 s + 60 s = 90 s | 90 | agrees |
| AR-11 | 8,760 / 12 = 730 hours; a machine costs 0.10 × 730 = 73 dollars a month | 730; 73 | agrees |
| AR-11 | 540 × 73 = 39,420 dollars a month (DR-358) | 39,420 | agrees |
| AR-11 | 244 × 73 = 17,812 (DR-359) | 17,812 | agrees |
| AR-11 | 2 × 10 × 12 = 240 database machines; 0.3 × 240 × 73 = 5,256 saved (DR-360) | 240; 5,256 | agrees |
| AR-11 | 2 × 10 × 15 = 300 program servers (with the 240, the 540) | 300; 540 | agrees |
| AR-11 | headroom 300 / 270 = 1.11; ln(300 / 270) / ln(1.05) = 2.2 months (DR-361) | 1.111; 2.159 | agrees |
| AR-11 | a recovery of 30 minutes spends 30 / 52.56 = 57 percent (DR-362) | 57.08 | agrees |
| AR-11 | 5 + 10 + 25 + 7 = 47 minutes, a gap of 17, 47 / 52.56 = 89 percent (DR-363) | 47; 17; 89.42 | agrees |

counts: sums 88, agree 86, differ 2, rounded 0

No sum is rounded in a way that misleads. The two that differ are one modelling choice on AR-06, the missing write of the post itself; the lead decides which is meant.

## Part 2: the 45 new drills against the pages

| drill | figure on the page | drill answer | verdict |
|---|---|---|---|
| DR-328 | AR-02: 6,383 calls at worst | 6,382.951389 | agrees |
| DR-329 | AR-02: 0.22 minutes a month | 0.2188246688 | agrees |
| DR-330 | AR-02: 0.26 minutes a month | 0.2624497314 | agrees |
| DR-331 | AR-03: hits ≥ 66.04, so 67 percent | 66.04444444 | agrees (the note says the page rounds up to 67) |
| DR-332 | AR-04: 38 servers | 38 | agrees |
| DR-333 | AR-04: over four zones 34 | 34 | agrees; the title does not say that the 25 servers are those of 1,685,985 users, the givens and note do |
| DR-334 | AR-04: 49.78 minutes left | 49.78228841 | agrees |
| DR-335 | AR-04: 24 failovers fit | 24 | agrees |
| DR-336 | AR-05: 5,620 calls a second | 5,619.95 | agrees |
| DR-337 | AR-05: 4 of 6 keys move | 0.6666666667 | agrees; the formula 1 − min/(old × new) holds only for counts with no common factor, as the note says (2 to 4 would move 3/4 by it but 1/2 in fact) |
| DR-338 | AR-06: 145 program servers | 145 | agrees |
| DR-339 | AR-06: 211 machines | 211 | agrees |
| DR-340 | AR-06: 5,000 times | 5,000 | agrees |
| DR-341 | AR-07: 75,000 calls a second | 75,000 | agrees (the one-layer 25,000 beside it has no drill, a one-step sum) |
| DR-342 | AR-07: 9,167 | 9,166.666667 | agrees |
| DR-343 | AR-07: 0.0008 | 0.000799720056 | agrees |
| DR-344 | AR-08: 2 + 2 − 3 = 1 and 3 + 3 − 5 = 1 | 1 (n = 5 only) | differs in scope: the page cites DR-344 for both groups, the drill computes only the group of five; the group of three has no drill |
| DR-345 | AR-08: 244 machines | 244 | agrees |
| DR-346 | AR-08: 4.10 days | 4.098360656 | agrees |
| DR-347 | AR-08: 0.3 percent | 0.3170979198 | agrees |
| DR-348 | AR-09: 270 machines | 270 | agrees |
| DR-349 | AR-09: 26 more, 10.7 percent | 10.6557377 | differs in the note: it says cells repeat "the fixed parts" of a fleet, but the model has no fixed parts; the 26 come from rounding each cell up, 40 shards against 33 (21 more machines) and 150 program servers against 145 (5 more) |
| DR-350 | AR-09: 7.2 hours | 7.2 | differs in the title only: "when 1 of 10 cells fails" reads as a whole cell failing (which would be 43.2 minutes); the sum is for a cell failing a tenth of its requests, as the note says |
| DR-351 | AR-09: 43.2 minutes | 43.2 | agrees |
| DR-352 | AR-09: 8.03 minutes a year | 8.033663103 | agrees; the cell's 0.9999947152 is AR-04's figure for three servers and a pair, while a cell has 15 servers and shards of three copies (the page says it reuses AR-04; see Doubts) |
| DR-353 | AR-10: 40 ms | 40 | agrees |
| DR-354 | AR-10: 1,389 writes | 1,388.888889 | agrees |
| DR-355 | AR-10: 50 percent | 50 | agrees |
| DR-356 | AR-10: 540 machines | 540 | agrees |
| DR-357 | AR-10: 405 machines | 405 | agrees |
| DR-358 | AR-11: 39,420 dollars a month | 39,420 | agrees |
| DR-359 | AR-11: 17,812 | 17,812 | agrees |
| DR-360 | AR-11: 5,256 saved | 5,256 | agrees |
| DR-361 | AR-11: 2.2 months | 2.159462208 | agrees |
| DR-362 | AR-11: 57 percent | 57.07762557 | agrees; tagged M06 (the bill), though the sum is about the downtime budget (see Doubts) |
| DR-363 | AR-11: 89 percent | 89.42161339 | agrees; same axiom remark as DR-362 |
| DR-364 | AR-00 what-if: 1 MB photos | 7,274.413614 | agrees |
| DR-365 | AR-00 what-if: one post in ten with a photo | 10,888.13126 | agrees |
| DR-366 | AR-04 what-if: 2 TB disk; two shards 8,429,926 | 4,214,963.119 | agrees; 4,214,963 is only 2.4 percent under the writes-only cap of 4,320,000 (DR-312), so the order holds narrowly |
| DR-367 | AR-03 what-if: 80 percent hits | 785,454.5455 | agrees |
| DR-368 | AR-04 what-if: 99.95 percent target; 160 of 263 minutes | 102.4948917 | agrees |
| DR-369 | AR-02 what-if: peak twice the average | 275,744.6809 | agrees |
| DR-370 | AR-02 what-if: 400 followed accounts | 104,096.3855 | agrees; the note does not say whether the order holds (it does: 10,000 < 104,096 < 500,000) |
| DR-371 | AR-05 what-if: calls slow 0.5 percent, four shards | 6,743,940.991 | agrees (1 − 0.995⁴ = 0.01985); the note does not say whether the order holds |
| DR-372 | AR-06 what-if: 400 followers; 61 shards | 163,946.8691 | agrees (10,000,000 / 163,946 = 61.0, so 61); the note does not say whether the order holds |

drill counts: drills 45, agree 42, differ 3 (DR-344 scope, DR-349 note, DR-350 title); every stored answer matches my own sum.

## Part 3: six more what-if drills, DR-373 to DR-378

Each changes one input that the lead's nine do not, in the expression of the drill it varies. No page names them yet; the lead may add them to a page and to the `drills` cell of `data/rungs.csv`, which this card may not change.

| drill | varies | input changed | answer | what moves |
|---|---|---|---|---|
| DR-373 | DR-307 | database machine of 16 cores, not 4 | 735,319.1489 | AR-02's limit passes AR-03's 500,000: the availability break comes first, so AR-02 and AR-03 swap (the swap starts at 11 cores, 10.88) |
| DR-374 | DR-312 | a write costs 12 ms, not 4 | 1,440,000 | the writes-only cap falls under AR-04's 1,685,985, so AR-04 ends on writes, not rows |
| DR-375 | DR-322 | a machine fails once in 500 days, not 1,000 | 2.369668246 | AR-06 sees a failure every 2.37 days; no user limit moves |
| DR-376 | DR-310 | a zone is down 0.01 percent, not 0.03 | 0.9197605573 | AR-03's one zone is still over the 0.876 hours of 99.99 percent, so AR-03 still breaks |
| DR-377 | DR-307 | machines planned 70 percent busy, not 60 | 214,468.0851 | AR-02's limit moves up and the order holds |
| DR-378 | DR-347 | a lease of 30 s, not 10 | 0.9512937595 | AR-08's failover share triples; no user limit moves |

`python3 -I tools/awsatlas.py check` prints CHECK PASSED with the six rows in place.
