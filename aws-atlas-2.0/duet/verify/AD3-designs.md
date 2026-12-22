<!-- V3 · 2026-12-22 00:02 CST -->
# AD3: second reader for the design walkthroughs DS-068 to DS-100

Each page read, every worked number recomputed with python3 -c, each block's use held against the Rule on its block page. Fact lines were not checked (other seats do that). No page was changed.

| page | numbers checked | verdict | what differs | the python line or one line on why |
|---|---|---|---|---|
| DS-068 | 5: change rates 57.9 and 579 a second, index 100 GB, shard 12.5 GB, 208,440 changes an hour | weak | Step 5 gives the 2,000 searches a second as a reason to split into 8 shards, but by B-scatter-gather's rule every search reaches every shard, so each shard still takes all 2,000; only the copies add search capacity | python3 -c "print(0.1*50e6/86400, 10*0.1*50e6/86400, 50e6*2000/1e9, 100/8, 57.9*3600)" gives 57.87, 578.7, 100.0, 12.5, 208440 |
| DS-069 | 5: 172.8 million changes a day, 172.8 GB a day, 600,000 in flight, 120,000 a batch, 7.2 million an hour | ok | none | python3 -c "print(2000*86400, 2000*86400*1000/1e9, 2000*300, 2000*60, 2000*3600)" gives 172800000, 172.8, 600000, 120000, 7200000 |
| DS-070 | 8: 17.28 billion readings a day, 864 GB a day, 315 TB a year, 4.2 TB of summaries, 40 partitions, 10 MB a second, 25.9 TB of raw, 30.1 TB kept | ok | none | python3 -c "print(200000*86400*50/1e9, 200000*86400*50*365/1e12, 200000*1440*365*40/1e12, 200000/5000, 200000*50/1e6, 864*30/1e3)" gives 864.0, 315.36, 4.20, 40.0, 10.0, 25.92 |
| DS-071 | 4: 115,741 events a second, 2 TB a day, 50 million duplicates a day, 20 billion names over two days | ok | none | python3 -c "print(1e10/86400, 1e10*200/1e12, 0.005*1e10, 2*1e10)" gives 115740.7, 2.0, 50000000, 20000000000 |
| DS-072 | 8: 100 a second each, 6,000 and 240 and 6 in a minute, 1,200 errors a second, 0.013 percent, fleet rate 0.11 percent, burn rates 40 and 2 | ok | none | python3 -c "print(30000/300, 0.04*6000, 0.001*6000, 0.04*30000, 0.04/300*100, (299*100*0.001+100*0.04)/30000*100, 0.04/0.001, 0.002/0.001)" gives 100, 240, 6, 1200, 0.0133, 0.113, 40, 2 |
| DS-073 | 6: survivors at 75 and 105 percent, 155 s without writes, 4,650 orders, 10 orders a second, 2/3 ceiling | fix | Step 1's cost calls the 9-server fleet a third larger than needed; with 6 able to carry the load, 9 is half as large again (the closing lens line, a third of the fleet idle, is right) | python3 -c "print(9/6, 3/9, 0.5*3/2, 0.7*3/2, 30+120+5, 30*155)" gives 1.5, 0.333, 0.75, 1.05, 155, 4650 |
| DS-074 | 4: 150,000 entries at risk, 43.2 million on a nightly copy, 5.6 hours to restore, 300 s point | ok | none | python3 -c "print(500*300, 500*86400, 2000000/100/3600)" gives 150000, 43200000, 5.56 |
| DS-075 | 3: 166.7 a second arriving, 300,000 waiting, 900 s to drain | ok | none | python3 -c "print(10000/60, 10000*30, 300000/(500-10000/60))" gives 166.67, 300000, 900.0 |
| DS-076 | 5: 89,700 pairs, 60-day renewal, 1,217 and 1,825 renewals a year, 5 a day | ok | none | python3 -c "print(300*299, 300*365/90, 300*365/60, 300*365/60/365)" gives 89700, 1216.7, 1825.0, 5.0 |
| DS-077 | 5: 280 GB free, 7 days to full, 71.8 GB a day in a year, 18.8 months for a 100 GB log volume | ok | none | python3 -c "import math; print((500-220)/40, 40*1.05**12, math.log(100/40)/math.log(1.05))" gives 7.0, 71.83, 18.78 |
| DS-078 | 3: 36,000 writes each side, 72,000 in two histories, 2 of 3 and 2 + 2 > 3 | ok | none | python3 -c "print(300/2*240, 300*240, 2+2>3)" gives 36000.0, 72000, True |
| DS-079 | 5: 66.7 minutes to restore, 90,000 changes in 15 minutes, 8.64 million a day, 28.8 minutes of replay, 95.5 minutes in all | ok | none | python3 -c "print(200000/50/60, 100*900, 100*86400, 8640000/5000/60, 200000/50/60+8640000/5000/60)" gives 66.67, 90000, 8640000, 28.8, 95.47 |
| DS-080 | 3: 250 tenants a database, 100 large tenants, 4,999 others in one shared database | ok | none | python3 -c "print(5000/20, 0.02*5000, 5000-1)" gives 250.0, 100.0, 4999 |
| DS-081 | 2: 2,433 rotations a year, 6.7 a day | ok | none | python3 -c "print(200*365/30, 200/30)" gives 2433.3, 6.67 |
| DS-082 | 8: 10 million records a day, 115.7 and 347 a second, 25,550 GB, 3,066,000 files, 61,320 an account, 98 MB to re-wrap, 200,000 permissions | ok | none | python3 -c "print(50*200000/86400, 3*50*200000/86400, 10*365*7, 50*24*365*7, 24*365*7, 3066000*32/1e6, 200*1000)" gives 115.74, 347.2, 25550, 3066000, 61320, 98.1, 200000 |

counts: ok 13, fix 1, misuse 0, weak 1, unread 0
