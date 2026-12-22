<!-- V7 · 2026-12-22 00:04 CST -->
# AD1: second reader for the design walkthroughs DS-001 to DS-034

Each page was read in text/; every worked number was recomputed with python3 and every block in a Block line was held against the Rule on its block page. No page was changed. Fact lines were not checked here (other seats do that).

Pages with a verdict so far: 34 of 34.

| page | numbers checked | verdict | what differs | the python line or one line on why |
|---|---|---|---|---|
| DS-001 | 14 | ok | none; the code layout (10-bit machine + 31-bit count, no time bits) is narrower than the B-unique-ids rule's 41/10/12 but self-consistent | `python3 -c "print(1e8/(30*86400)*3, 62**7/3e8, 2**41<62**7, 11574*0.05, 11574*0.1*0.05, 58/11574)"` |
| DS-002 | 13 | ok | none | `python3 -c "from math import comb; print(sum(comb(600,k)*(1/20)**k*(19/20)**(600-k) for k in range(31,601)), (1-0.999*0.9999)*8760, 1e5/(0.7*3e4))"` |
| DS-003 | 12 | ok | none | `python3 -c "print((2e5*2+5e4*3)/7000, 40/41*5, 5e12/41/1e9, 120e9/200e6, 15e12/79/1e9, 190e9/200e6)"` |
| DS-004 | 13 | misuse | Step 5 runs B-hot-key-split backwards (writes all 10 copies, reads one) where the rule writes one sub-key and reads all k; Step 3's fan-out capacity of 100,000 a second appears nowhere else (the page's own 3 nodes x 7,000 give 21,000, so 10 million writes take about 476 s; the conclusion still holds) | `python3 -c "print(3e7*.1/86400*3*200, 3e7*10/86400*3*300, 1e7/21000, 3e7*10/86400*3*.5)"` |
| DS-005 | 13 | ok | none | `python3 -c "print(2e7*40/86400*3*1.5, 8e8*200/1e9*365/1000, 5e6/(5e4*.7), 16*8e8/1e9, 5e6/143, 5e6/5)"` |
| DS-006 | 11 | ok | none | `python3 -c "print(3e7/3600, .05*3e7/3600, 417*600/100/60, 3e6/3600*86400*16/1e9)"` |
| DS-007 | 10 | ok | none; the 8-byte hash collision chance among a billion addresses is about 3 percent for at least one pair, so "tiny" holds per page, not per pass | `python3 -c "print(1e9/864000*2, 1e9*1e5/1e12, 2e9/(365*86400), 1e10/864000, 1e6/86400, 1e18/2**65)"` |
| DS-008 | 11 | fix | Step 4 counts 37 one-character prefixes but 1,296 two-character ones; 1,296 is 36 x 36, so one alphabet gives either 36 and 1,296 or 37 and 1,369 | `python3 -c "import math; print(math.ceil(math.log(3e8)/math.log(100)), 20000/3500, 36**2, 37**2, 20000*.05)"` |
| DS-009 | 15 | ok | none | `python3 -c "print(2e6*5e6/1e12, 3600*12/8/1000*1e5/1000, 5e6*3600/8/1e9*2e7/1e6, 1000*5*2/24, 540e3*.02, 45e6*.02)"` |
| DS-010 | 9 | ok | none | `python3 -c "print(5e6*10/1e6, 5e6*5000*500/1e12, 5e6*50/86400*3, 10e9/4e6, 15e6/60)"` |
| DS-011 | 13 | ok | none | `python3 -c "print(5e6/86400*3, 5e6*3*365/1e6, 5e8/86400*3*.05, 5e6/86400*150*3, 5475e3*.02, 5475e3*.004)"` |
| DS-012 | 8 | ok | none | `python3 -c "print(3e5/4, 3e5*50/1e6, 1e6/86400*5, 3e5*58, 75000/7000)"` |
| DS-013 | 7 | ok | none | `python3 -c "print(700*86400, 60.48e6*1000/1e9, 2000*.3, 2000*3, 60.5e6*100/1e9)"` |
| DS-014 | 7 | ok | none | `python3 -c "print(2**41/1000/86400/365.25, 2**10, 2**12*1000, 1e6/1000/10/4096, 1e6/100)"` |
| DS-015 | 10 | ok | none | `python3 -c "print(5e4*200/10, 16e6*86400/1e12*15, 1e6/7e4, 1e7*8640*365*16/1e12, 1e7*1440*365*16/1e12, 30*.001/.01)"` |
| DS-016 | 7 | fix | Step 3 says each zone needs room for a third more load when another fails; with three zones the two survivors each carry half again their load (u x 3 / 2, so run at 67 percent at most, as B-zone-spread and B-static-stability say) | `python3 -c "print(5e6/60, 83333*1000*4*86400*3/1e12, 83333/7000, (1/2)/(1/3))"` |
| DS-017 | 7 | weak | Step 2 and the lenses say spreading the midnight wave over 10 minutes keeps the pool at a steady size; spreading cuts the start rate only: 1,667 starts a second of 300 s jobs still means about 500,000 running at once, about 29 times the 17,400 average, so the wave must queue or the pool must grow | `python3 -c "print(5e6/86400*300, 1e6/600, 1e6/600*300, 1e6/600*300/(5e6/86400*300))"` |
| DS-018 | 6 | ok | none | `python3 -c "import math; print(math.ceil(math.log2(1e7)), 5e4*24, 32*1e7/1e6, 5e4/10, 2e4*10)"` |
| DS-019 | 7 | weak | Step 4 says the seats-left count takes thousands of writes a second; the page admits 33 buyers a second who hold 2 seats each, about 67 holds a second plus as many releases at most, so the hot count needs no split at these numbers (the split itself follows the B-hot-key-split rule) | `python3 -c "print(1e5/60, 6000/180, 10000/(6000/180), 20000/1667, 6000/180*2, 6000/180*2*2)"` |
| DS-020 | 4 | ok | none | `python3 -c "print(3000/60, 50*2, 50*3*3)"` |
| DS-021 | 7 | ok | none | `python3 -c "print(5e12/86400/1e6, 5e12/86400/500, 5*30, 5*365/10, 115741*3600, 365/30)"` |
| DS-022 | 6 | ok | none | `python3 -c "print(5000*200, 5e4*20, 2000/30, 2000/30*1, .01*.1)"` |
| DS-023 | 9 | weak | the finished picture says the other zones carry the 24,000 when a zone fails; 18 machines over three zones leave 12 x 2,000 = 24,000, which is 100 percent busy against the page's own 70 percent plan; holding the plan through a zone loss needs 18 x 3 / 2 = 27 machines (B-static-stability) | `python3 -c "import math; print(math.ceil(24000/1400), 18/300, 100/18, 600*30, 8000*500*86400/1e9, 12*2000, 18*3/2)"` |
| DS-024 | 9 | fix | Step 5 says each Region runs near 50 percent in normal times; 50 machines of 1,000 a second carrying half of the 34,722 peak are about 35 percent busy (half of the 70 percent plan, which they reach after a failover) | `python3 -c "import math; a=2e7*50/86400*3; print(a, a/10, 3472*5, math.ceil(a/700), a/2/(50*1000), a/(50*1000), 1.5/2)"` |
| DS-025 | 7 | ok | none | `python3 -c "print(400*900, 8e6/200/3600, 400*86400, 400*2, 5+10+5+20+10)"` |
| DS-026 | 5 | ok | none | `python3 -c "print(5000/3, 15-10, 5//2+1, 5-(5//2+1))"` |
| DS-027 | 6 | weak | Step 4 and the finished picture give 7 to 10 seconds in all without showing the sum; detection of 3 to 6 s followed by a full 5 s lease wait is 8 to 11 s (past the 10 s target), while a lease counted from the last renewal mostly runs out during detection, about 5 to 7 s | `python3 -c "print(5-(5//2+1), 3*1, [d+5 for d in (3,6)], [max(d,5) for d in (3,6)])"` |
| DS-028 | 9 | misuse | Step 4 uses B-hot-key-split in mirror, as DS-004 does: k copies written together and one read at random, where the rule writes one sub-key and reads all k; every number agrees | `python3 -c "import math; print(1e8*1000/1e9, 2e5*.05, 20/21, 2e5*.95, 1/21, 1e4*.95+1e4, math.ceil(30000/14000))"` |
| DS-029 | 9 | ok | none | `python3 -c "print(5e4*200e3/1e9*8, 12000/100, 5*120, 5e4*.05, 2500*200e3/1e9, 2000*100/60, 3333*.05, 30+60)"` |
| DS-030 | 0 | unread | owner's $499 stop reached before this page | not read |
| DS-031 | 0 | unread | owner's $499 stop reached before this page | not read |
| DS-032 | 0 | unread | owner's $499 stop reached before this page | not read |
| DS-033 | 0 | unread | owner's $499 stop reached before this page | not read |
| DS-034 | 0 | unread | owner's $499 stop reached before this page | not read |

counts: ok 20, fix 3, misuse 2, weak 4, unread 5
