<!-- V1 · 2026-12-22 00:02 CST -->
# V5: second reader for the napkin drills DR-086 to DR-171

Each drill was read with `show`, every claim in its title and note was recomputed in Python, and its placement was checked against the block page's In numbers section. No drill was changed. There is no DR-100, so 85 rows. Inputs that are plain illustrations (a rate, a share, a probability) were not marked down for lacking the word invented; only figures that could pass for a real AWS price, quota or availability were held to that mark.

| drill | verdict | what differs | one line on why |
|---|---|---|---|
| DR-086 | ok | none | 8.65 percent is about one search in 11.6, so "one in twelve" holds as a rounding |
| DR-087 | ok | none | 1000 a second gap times 600 s is 600000 changes |
| DR-088 | ok | none | only the spare 1000 a second drains 600000, so 600 s |
| DR-089 | ok | none | 50 million keys times 32 bytes is 1.6 GB, raw bytes as the note says |
| DR-090 | ok | none | weighted mean 10.89 against a mean of means of 55, both as stated |
| DR-091 | ok | none | one cell of 20 is 5 percent of customers |
| DR-092 | ok | none | 1.3 million over 40000 per cell is 32.5, rounded up to 33 |
| DR-093 | ok | none | 50 hosts of slack over a 5 minute look is 10 a minute; fleet marked invented |
| DR-094 | weak | title leaves the 8 percent base open | 0.4 over 0.08 is 5 minutes only if 8 percent of the starting fleet goes each minute; 8 percent of what is left gives 6.1 minutes (python3 -c "import math;print(math.log(0.6)/math.log(0.92))") |
| DR-095 | ok | none | 4 h times 3600 times 50 a second is 720000; write rate marked invented |
| DR-096 | ok | none | 18 hosts at 3 a minute is 6 minutes; rate marked invented |
| DR-097 | ok | none | mod 10 to 11 keeps 1 key in 11, so 10 in 11 move; the note says approximate |
| DR-098 | ok | none | misses go from 500 to 1000 a second, so the store load doubles |
| DR-099 | ok | none | 0.1 percent of 30 days is 43.2 minutes; availability marked invented |
| DR-101 | ok | none | 50 times 200 times 1000 is 10 million triples |
| DR-102 | ok | none | log base 100 of 100 million is 4 page reads |
| DR-103 | ok | none | 10 machines at 80 percent carry the work of 16 at 50 percent; axiom Q03 is a loose fit (Q01 is closer) |
| DR-104 | ok | none | 1.1 to the sixth is 1.77; axiom Q04 is a loose fit for compound growth (Q01 is closer) |
| DR-105 | ok | none | one million resolvers once a minute is 16667 queries a second |
| DR-106 | ok | none | 667 a second per machine for 30 s is 20000 requests |
| DR-107 | ok | none | 6000 over 700 is 8.6, rounded up to 9 |
| DR-108 | ok | none | three tiers give six directed pairs; two allowed matches a web, app, data chain |
| DR-109 | ok | none | 200 go at once, the other 800 at 100 a second take 8 s |
| DR-110 | ok | none | binomial sum for at most two down is 99.989 percent, recomputed |
| DR-111 | ok | none | 0.99 to the eighth is 92.3 percent, below one machine's 99 |
| DR-112 | ok | none | losing 3 of 9 leaves two thirds |
| DR-113 | ok | none | losing 5 of 9 leaves 44.4 percent |
| DR-114 | ok | none | 32000 km at 200000 km a second is 0.16 s |
| DR-115 | ok | none | 1000 keys once a minute is 16.7 reads a second |
| DR-116 | ok | none | 500 a second times 0.5 s lag is 250 writes |
| DR-117 | ok | none | 99.9 times 99.99 is 99.89 percent, below either part |
| DR-118 | ok | none | 2 million times 2 KB is 4 GB in decimal units |
| DR-119 | ok | none | 5000 a second over 0.2 s is 1000 callers |
| DR-120 | ok | none | 500 a second over a 5 s flush is 2500 writes at most |
| DR-121 | ok | none | the tenth store takes one tenth; DR-022 does give 90 percent for 9 to 10 |
| DR-122 | ok | none | 100000 views times 200 is 20 million lookups; axiom Q07 is a loose fit (Q01 is closer) |
| DR-123 | ok | none | 0.99 to the 200th is 13.4 percent, so under 14 in 100 all fast |
| DR-124 | ok | none | 10000 posts times 200 lists is 2 million writes |
| DR-125 | ok | none | 10 million at 100000 a second is 100 s |
| DR-126 | ok | none | 15 sub-keys put 667 a second on each, under 700 |
| DR-127 | ok | none | Amdahl cap of 1 over 0.5 is 2 times |
| DR-128 | ok | none | 1 minus 0.99 to the 50th is 39.5 percent, about 40 in 100 |
| DR-129 | ok | none | each insert writes 4 times, so 48000 a second |
| DR-130 | ok | none | 5000 s is 1.39 hours, so "well over an hour" is fair |
| DR-131 | ok | none | 5000 MB at 200 MB a second is 25 s; changes during the replay add about 0.13 s, so it is a close first pass |
| DR-132 | ok | none | 2 to the 12th is 4096 |
| DR-133 | ok | none | 2 to the 41st ms over a 365 day year is 69.7 years |
| DR-134 | ok | none | one MB a second for a week is 604.8 GB, 86.4 GB a day |
| DR-135 | ok | none | 1 MB a second for a day is 86.4 GB |
| DR-136 | ok | none | surplus of 50 a second for an hour is 180000 |
| DR-137 | ok | none | 180000 at 100 a second is 1800 s |
| DR-138 | ok | none | 86400 over 30 is 2880 attempts |
| DR-139 | ok | none | a million over 600 s is 1667 a second |
| DR-140 | ok | none | 2000 times 0.001 times 86400 is 172800 |
| DR-141 | ok | none | 172.8 million ids of 16 bytes is 2.76 GB |
| DR-142 | ok | none | 20000 over 1000 is 20 lanes |
| DR-143 | ok | none | one in a thousand of a million is 1000 orders |
| DR-144 | ok | none | 0.999 to the fourth is 99.6 percent |
| DR-145 | ok | none | 3.6 million at 2000 a second is 1800 s |
| DR-146 | ok | none | 1 million keys times 6 windows times 100 bytes is 600 MB; placed fine on both blocks, though only the time-window page names it |
| DR-147 | ok | none | 5 TB at 200 MB a second is 25000 s, 6.94 hours |
| DR-148 | ok | none | 700 a second times 0.05 s is 35 workers |
| DR-149 | ok | none | 2000 a second each held 1 s is 2000 workers |
| DR-150 | ok | none | 100 a second times 0.2 s is 20 in flight |
| DR-151 | ok | none | 12 times 3 over 2 is 18, so two zones still carry the peak |
| DR-152 | ok | none | 2000 a second each held 5 s is 10000 workers |
| DR-153 | ok | none | 1000 a second times 5 ms is 5 in doubt |
| DR-154 | ok | none | 1 minus e to the minus 0.1 is 9.5 percent under the Poisson model the note names |
| DR-155 | ok | none | 30 s to detect plus a 60 s TTL is 90 s at most |
| DR-156 | ok | none | majority of five is three, so two may fail |
| DR-157 | ok | none | majority of six is four, still two may fail |
| DR-158 | weak | "act alone" and the 5 s are both off | 15 minus 10 is how far past its lease the old leader wakes, not how long it acts; when it wakes a new leader may already be acting, so it is not alone. Suggest: seconds past its lease when a paused leader wakes |
| DR-159 | ok | none | 500 a second times 1 s lag is 500 writes |
| DR-160 | ok | none | 1 minus 0.99 to the fifth is 4.9 percent |
| DR-161 | ok | none | 9.56 against 4.90 is 1.95 times, so "roughly doubles" holds |
| DR-162 | ok | none | 30 times 0.001 over 0.01 is 3 days; B-alarm fits (burn-rate alarm), B-slo-error-budget would fit too |
| DR-163 | ok | none | log of 12.5 over log of 1.2 is 13.9 months; limit marked invented |
| DR-164 | weak | note's ten terabytes is not in the givens | 320 MB is right, but the 10 TB needs an object size (1 MB each) that the drill never states; the block page has it, the drill does not |
| DR-165 | ok | none | 5 plus 10 plus 25 plus 7 is 47, 17 over 30 |
| DR-166 | weak | "almost certainly" overstates 86 percent | 1 minus 0.999 to the 2000th is 86.5 percent, about 6 in 7; say "most likely" or "about 6 in 7" (python3 -c "print(1-0.999**2000)") |
| DR-167 | ok | none | 200 times 1000 is 200000; three on two is six |
| DR-168 | ok | none | 1 percent times 10 percent is 0.1 percent; B-cell fits as blast radius, though the cell page does not name this drill |
| DR-169 | weak | note's cap claim is not in the givens | 37.2 percent loss is right, but "a cap of 20 a second removes it" needs tenant counts and the capped demand of 812 that only the block page gives |
| DR-170 | ok | none | e to the minus 1 is 36.8 percent; exact value 36.77, and the note says approximation |
| DR-171 | ok | none | log base 2 of 1000 is 9.97, rounded up to 10 steps |

counts: ok 80, weak 5, wrong 0, misplaced 0
