<!-- V1 · 2026-12-23 14:13 CST -->
# AD4: second reader for the design walkthroughs DS-030 to DS-034 and DS-058 to DS-067

Each page was read in text/ as it stands on atlas-2-0; every worked number was recomputed with python3 and every block in a Block line was held against the Rule on its block page. No page was changed. Fact lines were not checked here (other seats do that).

Pages with a verdict so far: 6 of 15.

| page | numbers checked | verdict | what differs | the python line or one line on why |
|---|---|---|---|---|
| DS-030 | 11 | ok | none | `python3 -c "print(1e6/10, 1e5*16*86400/1e9, 1e5*16*86400*365/1e12, 365*86400/10, 1e5/60, 1667/16, 365*24, 15*138.24)"` |
| DS-031 | 9 | ok | none; Step 5 caches item details and a popular list, then counts 30 percent of user-list reads as hits, which only holds if the lists of very active users are cached too (the Pressure line says they are) | `python3 -c "import math; print(6e6/60, 5e7*100*8/1e9, 1e5*.2, 5e7/14400, 40/8, 1e5/8, math.ceil(1e5/3500), 1e5*.7/8)"` |
| DS-032 | 10 | ok | none | `python3 -c "print(1e7*40/86400, 1e7*40/86400*3, 4e8*50e3/1e12, 4e8*50e3*365/1e15, (13889-8000)*1800, 10.6e6/6000, 13889*200, 13889*200/100)"` |
| DS-033 | 12 | ok | none; one line under the ask still starts `proposed:` where the other pages name a drill | `python3 -c "import math; print(5e4*4*3, 6e5*100/1e6, 6e5*3, 1+3*.2, 6e5*1.6, math.ceil(960000/21000), 5e4/46, 6e5/46, 1.8e6/46, 2e5/46, 960000/45/30000)"` |
| DS-034 | 6 | ok | none; Step 3 names B-atomic-commit, whose rule is a two-phase commit across stores, but keeps one hotel in one partition so the store's own transaction does the work (all-or-nothing is still what the block gives); Step 1's 7 reads a search assume one room type of the 10 | `python3 -c "import math; print(5000*10*365, 2000*7, 14000/5000, 100*(1-math.exp(-10*.05)), 20*600)"` |
| DS-058 | 18 | ok | none; Step 4 counts 10 copies at 7,000 checks each and leaves out the 3,472 writes a second that every copy also applies (B-read-replica), which Step 5 then removes by cutting the table | `python3 -c "import math; print(2e6*5, 2e6*5000, 1e10*500/1e12, 1e8/86400*3, 2e6*2/60, 1e8*1e6/1e12*30/1e3, math.ceil(66667/7000), math.ceil(3472/700), 66667/15, 5e12/1000/1e9, 5000/200, 1e6/200/60)"` |
| DS-059 | 0 | unread | not reached yet | not read |
| DS-060 | 0 | unread | not reached yet | not read |
| DS-061 | 0 | unread | not reached yet | not read |
| DS-062 | 0 | unread | not reached yet | not read |
| DS-063 | 0 | unread | not reached yet | not read |
| DS-064 | 0 | unread | not reached yet | not read |
| DS-065 | 0 | unread | not reached yet | not read |
| DS-066 | 0 | unread | not reached yet | not read |
| DS-067 | 0 | unread | not reached yet | not read |

counts: ok 6, fix 0, misuse 0, weak 0, unread 9
