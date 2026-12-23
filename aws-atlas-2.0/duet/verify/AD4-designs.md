<!-- V2 · 2026-12-23 14:15 CST -->
# AD4: second reader for the design walkthroughs DS-030 to DS-034 and DS-058 to DS-067

Each page was read in text/ as it stands on atlas-2-0; every worked number was recomputed with python3 and every block in a Block line was held against the Rule on its block page. No page was changed. Fact lines were not checked here (other seats do that).

Pages with a verdict: 15 of 15.

| page | numbers checked | verdict | what differs | the python line or one line on why |
|---|---|---|---|---|
| DS-030 | 11 | ok | none | `python3 -c "print(1e6/10, 1e5*16*86400/1e9, 1e5*16*86400*365/1e12, 365*86400/10, 1e5/60, 1667/16, 365*24, 15*138.24)"` |
| DS-031 | 9 | ok | none; Step 5 caches item details and a popular list, then counts 30 percent of user-list reads as hits, which only holds if the lists of very active users are cached too (the Pressure line says they are) | `python3 -c "import math; print(6e6/60, 5e7*100*8/1e9, 1e5*.2, 5e7/14400, 40/8, 1e5/8, math.ceil(1e5/3500), 1e5*.7/8)"` |
| DS-032 | 10 | ok | none | `python3 -c "print(1e7*40/86400, 1e7*40/86400*3, 4e8*50e3/1e12, 4e8*50e3*365/1e15, (13889-8000)*1800, 10.6e6/6000, 13889*200, 13889*200/100)"` |
| DS-033 | 12 | ok | none | `python3 -c "import math; print(5e4*4*3, 6e5*100/1e6, 6e5*3, 1+3*.2, 6e5*1.6, math.ceil(960000/21000), 5e4/46, 6e5/46, 1.8e6/46, 2e5/46, 960000/45/30000)"` |
| DS-034 | 6 | ok | none; Step 3 names B-atomic-commit, whose rule is a two-phase commit across stores, but keeps one hotel in one partition so the store's own transaction does the work (all-or-nothing is still what the block gives); Step 1's 7 reads a search assume one room type of the 10 | `python3 -c "import math; print(5000*10*365, 2000*7, 14000/5000, 100*(1-math.exp(-10*.05)), 20*600)"` |
| DS-058 | 18 | ok | none; Step 4 counts 10 copies at 7,000 checks each and leaves out the 3,472 writes a second that every copy also applies (B-read-replica), which Step 5 then removes by cutting the table | `python3 -c "import math; print(2e6*5, 2e6*5000, 1e10*500/1e12, 1e8/86400*3, 2e6*2/60, 1e8*1e6/1e12*30/1e3, math.ceil(66667/7000), math.ceil(3472/700), 66667/15, 5e12/1000/1e9, 5000/200, 1e6/200/60)"` |
| DS-059 | 15 | ok | none | `python3 -c "import math; print(3000*10*32, 6e5*.6/3600, 300*8, 6e5*.4/(9*3600), 1-math.exp(-5*.1), math.ceil(2400/350), 2400*2, 4800*.01, 8*7, 4800*.1, math.ceil(3000/700), 2400/6/500, 7*1.5+4*22.5, 1-100.5/168)"` |
| DS-060 | 19 | weak | the finished picture says that with both copies of one board shard lost a quarter of players have no global rank; Step 3 makes every global rank a sum over all 4 shards, so without one shard every player's rank misses the players held there, not only that quarter's; all sums agree | `python3 -c "import math; print(3e7*64/1e9, 3e8/86400*3, math.ceil(math.log2(3e7)), math.ceil(10417/700), math.ceil(10417/2800), 10417/4, 2604+10417, 10417/20000, 4e5/15/50000, (30000-16000)*10, 140000/16000, 16000/20000, 3e7/600)"` |
| DS-061 | 14 | ok | none | `python3 -c "print(5e7*.7, 3.5e7/120, 5e7/1000/3600, 291667*.02, 3.5e7/4e5, 4e5*.02, 5e7*16/1e6, 3.5e7*.01, .1*4e5, 3e6/600, 4000/.02, 3.5e7/2e5)"` |
| DS-062 | 11 | ok | none | `python3 -c "print(.4*1.2e6/10800, 44.44*30, 15000/5, 1.2e6*2000*365/1e9, 1/(1-.9), 1/(1-.7), 1333*.05, 3000/44.4, 44.4+67, 44.4+1333+3000, 2*44.4)"` |
| DS-063 | 6 | ok | none | `python3 -c "print(400*3, 1200*.2, 400*3, 2*10000/200, 240/340, 2e5*.05)"` |
| DS-064 | 8 | ok | none | `python3 -c "import math; print(8e4*3600, 8e4*500/1e6, 3e4*86400, 3e4*86400*500/1e12, 8e4/5000, math.ceil(8e4/3500), 8e4/5, 8e4/23)"` |
| DS-065 | 5 | ok | none | `python3 -c "print(3000*600, 3000*86400, 2e7*34, 2e7*34*16/1e9, 10+24)"` |
| DS-066 | 7 | ok | none | `python3 -c "print(5e7*200, 1e10/86400, 1e10*400/1e12, .02*1e10, 5e7*(5e7-1)/2/2**122, 1e10*3, 3e10*20/1e9)"` |
| DS-067 | 8 | ok | none; whole-day tasks on 40 workers take ceil(548 / 40) = 14 rounds of 6 hours, 84 hours rather than 82.2, a rounding of about 2 percent | `python3 -c "import math; print(548*2, 0.2*200, 548*6, 3288/40, 3288/24, 3288*.4, math.ceil(548/40)*6)"` |

counts: ok 14, fix 0, misuse 0, weak 1, unread 0
