<!-- V2 · 2026-12-22 00:03 CST -->
# V4: second reader for the napkin drills DR-001 to DR-085

Each drill was read with tools/awsatlas.py show and every figure in its title and note recomputed with python3. Placement was judged against the Rule and In numbers of each block page it stands on. A drill with one fitting block and one extra block that does not use the idea is marked weak, not misplaced. No drill was changed.

Rows done so far: DR-001 to DR-085.

| drill | verdict | what differs | one line on why |
|---|---|---|---|
| DR-001 | ok | - | 10,000,000 x 20 / 86,400 = 2,314.8 req/s; title and unit match |
| DR-002 | ok | - | average 2,314.8 x 3 = 6,944.4 req/s; peak factor stated in the note |
| DR-003 | ok | - | 2,000,000 x 3 MB x 365 = 2,190 TB a year; the block-storage page uses this very sum |
| DR-004 | ok | - | d / 100 is the fibre round-trip floor (2 x d / 200 km per ms); 40 ms |
| DR-005 | ok | - | Little's law, 500 x 0.2 = 100 in flight |
| DR-006 | ok | - | 2,000 x 0.05 s = 100 workers; the timeout page uses the same sum |
| DR-007 | weak | placement: B-request-response | 0.999^3 = 99.70 percent is right, but the request-response page never uses series availability; B-slo-error-budget and B-multi-az-service do |
| DR-008 | ok | - | 1 - 0.001^2 = 99.9999 percent; independence is in the title |
| DR-009 | ok | - | 0.0005 x 525,600 min = 262.8 min; the SLO page has the same line |
| DR-010 | ok | - | 1 - 0.99^100 = 63.4 percent |
| DR-011 | weak | placement: B-worker-pool | Amdahl 1 / (0.05 + 0.95/20) = 10.26 is right; worker-pool's rule has no serial-fraction cap, B-thread-coordination does |
| DR-012 | ok | - | r = n - w + 1 = 3 gives r + w > n |
| DR-013 | ok | - | 2,000 x 0.04 = 80 machines a year |
| DR-014 | ok | - | 365 / 80 = 4.56 days on average, as the note says |
| DR-015 | ok | - | 1e10 x 1e-11 = 0.1 a year, one in ten years; labelled as a design target, not a promise |
| DR-016 | ok | - | 0.10 x 730 x 12 = 876 dollars; price marked invented |
| DR-017 | weak | note: price unit | 13,500 dollars is right only if the price is per GB; the drill never says per GB, and 0.09 a GB may coincide with a real published rate (unverified) |
| DR-018 | ok | - | 10,000 x 0.05 = 500 req/s reach the store |
| DR-019 | ok | - | ceil(12,000 / 700) = 18 shards; hash-partition and load-balancer pages use the same sum |
| DR-020 | ok | - | 3,600,000 / 800 per s = 4,500 s = 75 min |
| DR-021 | ok | - | 3 tries at 3 layers = 3^3 = 27 times; retry-jitter page says layers multiply |
| DR-022 | ok | - | keys kept when k mod 9 = k mod 10 are 1 in 10, so 90 percent move; a ring moves 1/10 |
| DR-023 | ok | - | 5 Mbps x 2,000,000 = 10,000,000 Mbps = 10 Tbps, decimal |
| DR-024 | ok | - | 40 / 0.025 s = 1,600 req/s |
| DR-025 | ok | - | 50,000,000 x 2 / 86,400 x 4 = 4,629.6 req/s |
| DR-026 | ok | - | 40 GB x 3 x 365 = 43,800 GB = 43.8 TB |
| DR-027 | ok | - | 20,000/s x 200 KB x 8 = 32,000,000 kbit/s = 32 Gbps |
| DR-028 | ok | - | 500 x 20 = 10,000 dollars; price marked invented |
| DR-029 | ok | - | 1,500/s x 1,200 s = 1,800,000 messages |
| DR-030 | ok | - | 9,000 / 100 = 90 ms floor; 200 km per ms in fibre is the usual figure |
| DR-031 | ok | - | 4 x 3,000 / 100 = 120 ms, sequential calls add |
| DR-032 | ok | - | 3,000 x 0.02 = 60 connections; resource-pool page has this exact line |
| DR-033 | weak | note: 'far more' | 2,000 threads is right, but the note compares with a normal holding time the drill never gives, so 'far more' is not shown |
| DR-034 | ok | - | 1,800,000 / 1,000 per s = 1,800 s = 30 min |
| DR-035 | ok | - | M/M/1: 10 / (1 - 0.8) = 50 ms; the note names one server and random arrivals |
| DR-036 | ok | - | 10 / 0.05 = 200 ms, 200 / 50 = 4 times the 80 percent drill |
| DR-037 | weak | placement: B-request-response | 0.9995^5 = 99.75 percent is right; same placement doubt as DR-007 |
| DR-038 | ok | - | (1 - 0.999^4) x 43,200 = 172.5 min in a 30-day month |
| DR-039 | ok | - | 0.9999 x (1 - 0.01^2) = 99.98 percent |
| DR-040 | ok | - | 1 - 0.98^50 = 63.6 percent |
| DR-041 | ok | - | 1 - 0.99^(1/100) = 0.01005 percent; 1 / 0.01005 = 99.5, about a hundred times |
| DR-042 | ok | - | 1 / (0.1 + 0.009) = 9.17, under ten times as the note says |
| DR-043 | ok | - | (1 - 5e-5)^10,000 = e^-0.5 = 60.65 percent; 0.005 percent a day matches p |
| DR-044 | ok | - | 50,000 x 0.02 / 52 = 19.2 disks a week |
| DR-045 | ok | - | floor(7/2) + 1 = 4; leader-election page lists 4 of 7 |
| DR-046 | ok | - | w = 5 - 2 + 1 = 4 gives r + w = 6 > 5 |
| DR-047 | ok | - | 10,000 x 0.1 = 1,000 retries/s; retry-jitter page uses the same 10 percent share |
| DR-048 | ok | - | 2^4 = 16 times |
| DR-049 | ok | - | 1/21 = 4.76 percent; hash-mod would move 20/21 = 95 percent |
| DR-050 | ok | - | hot shard share 0.3 + 0.7/10 = 0.37, x 10 = 3.7 times average |
| DR-051 | ok | - | 1,000 x (200 + 4) = 204,000 bytes |
| DR-052 | ok | - | 2^16 - 1 = 65,535 bytes |
| DR-053 | ok | - | 50/s x 600 s = 30,000 seats out of the pool at once |
| DR-054 | ok | - | 200 / 0.05 s = 4,000 req/s |
| DR-055 | ok | - | 1 / (0.05 + 0.95/32) = 12.55; cap 1/0.05 = 20 |
| DR-056 | weak | title: 'time to get a lock' | lock busy 8 x 100 x 0.001 = 0.8; M/M/1 wait before getting it is 0.8 x 1 / 0.2 = 4 ms, and 5 ms is wait plus hold; open-queue model for 8 threads is an approximation not stated |
| DR-057 | ok | - | e^-(50 x 0.04) = e^-2 = 0.135 |
| DR-058 | ok | - | 1 / e^-2 = e^2 = 7.39 attempts per success |
| DR-059 | ok | - | 2,000,000 / 26^3 = 113.8; the even-spread assumption is named |
| DR-060 | ok | - | ceil(25,000 / 1,000) x 20 ms = 500 ms |
| DR-061 | ok | - | log2(10,000,000) = 23.3, so 24 comparisons |
| DR-062 | ok | - | 10,000,000 x 64 B = 0.64 GB; 64 bytes marked invented |
| DR-063 | ok | - | 10 MB x 30 x 90 = 27,000 MB = 27 GB |
| DR-064 | ok | - | two clocks each 250 ms off can differ by 500 ms; versioned-store page warns of clock versions |
| DR-065 | ok | - | max(3 + 12, 8) + 4 = 19 min |
| DR-066 | ok | - | 27 / 19 = 1.42 times |
| DR-067 | ok | - | 52,000 / 5,000 = 10.4; 52,000 / 52 = 1,000; limit marked invented |
| DR-068 | ok | - | an unaligned 7-day window crosses one boundary, so 2 ranges |
| DR-069 | ok | - | five copies need 2 of 4 followers; second fastest of 2, 3, 4, 40 is 3 ms |
| DR-070 | ok | - | 6 - 4 = 2, the same as 5 - 3 = 2 |
| DR-071 | ok | - | 3,000 x 0.001 = 3 in flight; 1 ms each gives 1,000/s for one waiting caller |
| DR-072 | weak | note: claim not shown | 3,906 ops/s is right, but no operation-count limit is given, so the note's claim that the byte cap comes first long before it is not shown by these numbers |
| DR-073 | ok | - | 60 x 6 / 5 = 72 percent |
| DR-074 | ok | - | 80 x 8 / 9 = 71.1 percent |
| DR-075 | ok | - | 1 - 120/300 = 60 percent; the even-spread assumption and the long tail are named |
| DR-076 | ok | - | 8 x 1,500 / 100 = 120 ms |
| DR-077 | ok | - | 3 x 2 = 6 rules; all ordered tier pairs 4 x 3 x 2 ports = 24 |
| DR-078 | ok | - | 2^12 / 16 = 256 raw addresses each |
| DR-079 | ok | - | 1 + 999 x 0.02 = 20.98 TB against 1,000 TB |
| DR-080 | ok | - | 64e9 / 40 = 1.6e9 entries x 8 KB = 12.8 TB; 32 + 8 = 40 bytes |
| DR-081 | ok | - | 1e7 x 300 x 4 B = 12 GB before compression |
| DR-082 | ok | - | 1e7 x (0.2 + 0.002) = 2,020,000; 2,000,000 / 20,000 = 100 times |
| DR-083 | ok | - | 120/h x 1.5 h = 180 at once on average |
| DR-084 | ok | - | 1 - e^-(45/40) = 67.5 percent, marked approximation; exact is 70.7 percent, so the point stands |
| DR-085 | ok | - | (2 x 2 + 1)^2 = 25 cells |

counts: ok 78, weak 7, wrong 0, misplaced 0
