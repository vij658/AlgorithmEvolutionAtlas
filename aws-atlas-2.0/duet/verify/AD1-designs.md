<!-- V1 · 2026-12-22 00:01 CST -->
# AD1: second reader for the design walkthroughs DS-001 to DS-034

Each page was read in text/; every worked number was recomputed with python3 and every block in a Block line was held against the Rule on its block page. No page was changed. Fact lines were not checked here (other seats do that).

Pages with a verdict so far: 7 of 34.

| page | numbers checked | verdict | what differs | the python line or one line on why |
|---|---|---|---|---|
| DS-001 | 14 | ok | none; the code layout (10-bit machine + 31-bit count, no time bits) is narrower than the B-unique-ids rule's 41/10/12 but self-consistent | `python3 -c "print(1e8/(30*86400)*3, 62**7/3e8, 2**41<62**7, 11574*0.05, 11574*0.1*0.05, 58/11574)"` |
| DS-002 | 13 | ok | none | `python3 -c "from math import comb; print(sum(comb(600,k)*(1/20)**k*(19/20)**(600-k) for k in range(31,601)), (1-0.999*0.9999)*8760, 1e5/(0.7*3e4))"` |
| DS-003 | 12 | ok | none | `python3 -c "print((2e5*2+5e4*3)/7000, 40/41*5, 5e12/41/1e9, 120e9/200e6, 15e12/79/1e9, 190e9/200e6)"` |
| DS-004 | 13 | misuse | Step 5 runs B-hot-key-split backwards (writes all 10 copies, reads one) where the rule writes one sub-key and reads all k; Step 3's fan-out capacity of 100,000 a second appears nowhere else (the page's own 3 nodes x 7,000 give 21,000, so 10 million writes take about 476 s; the conclusion still holds) | `python3 -c "print(3e7*.1/86400*3*200, 3e7*10/86400*3*300, 1e7/21000, 3e7*10/86400*3*.5)"` |
| DS-005 | 13 | ok | none | `python3 -c "print(2e7*40/86400*3*1.5, 8e8*200/1e9*365/1000, 5e6/(5e4*.7), 16*8e8/1e9, 5e6/143, 5e6/5)"` |
| DS-006 | 11 | ok | none | `python3 -c "print(3e7/3600, .05*3e7/3600, 417*600/100/60, 3e6/3600*86400*16/1e9)"` |
| DS-007 | 10 | ok | none; the 8-byte hash collision chance among a billion addresses is about 3 percent for at least one pair, so "tiny" holds per page, not per pass | `python3 -c "print(1e9/864000*2, 1e9*1e5/1e12, 2e9/(365*86400), 1e10/864000, 1e6/86400, 1e18/2**65)"` |

counts: ok 6, fix 0, misuse 1, weak 0, unread 0
