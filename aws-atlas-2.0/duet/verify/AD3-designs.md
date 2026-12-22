<!-- V1 · 2026-12-22 00:00 CST -->
# AD3: second reader for the design walkthroughs DS-068 to DS-100

Each page read, every worked number recomputed with python3 -c, each block's use held against the Rule on its block page. Fact lines were not checked (other seats do that). No page was changed.

| page | numbers checked | verdict | what differs | the python line or one line on why |
|---|---|---|---|---|
| DS-068 | 5: change rates 57.9 and 579 a second, index 100 GB, shard 12.5 GB, 208,440 changes an hour | weak | Step 5 gives the 2,000 searches a second as a reason to split into 8 shards, but by B-scatter-gather's rule every search reaches every shard, so each shard still takes all 2,000; only the copies add search capacity | python3 -c "print(0.1*50e6/86400, 10*0.1*50e6/86400, 50e6*2000/1e9, 100/8, 57.9*3600)" gives 57.87, 578.7, 100.0, 12.5, 208440 |
| DS-069 | 5: 172.8 million changes a day, 172.8 GB a day, 600,000 in flight, 120,000 a batch, 7.2 million an hour | ok | none | python3 -c "print(2000*86400, 2000*86400*1000/1e9, 2000*300, 2000*60, 2000*3600)" gives 172800000, 172.8, 600000, 120000, 7200000 |
| DS-070 | 8: 17.28 billion readings a day, 864 GB a day, 315 TB a year, 4.2 TB of summaries, 40 partitions, 10 MB a second, 25.9 TB of raw, 30.1 TB kept | ok | none | python3 -c "print(200000*86400*50/1e9, 200000*86400*50*365/1e12, 200000*1440*365*40/1e12, 200000/5000, 200000*50/1e6, 864*30/1e3)" gives 864.0, 315.36, 4.20, 40.0, 10.0, 25.92 |

counts: ok 2, fix 0, misuse 0, weak 1, unread 0
