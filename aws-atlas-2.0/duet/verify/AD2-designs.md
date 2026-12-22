<!-- V1 · 2026-12-22 00:00 CST -->
# AD2: second reader for the design walkthroughs DS-035 to DS-067

Every worked number recomputed with python3; every block in a Block line read against its Rule on its block page. Fact lines are left to other seats. No page was changed.

| page | numbers checked | verdict | what differs | the python line or one line on why |
|---|---|---|---|---|
| DS-035 | 12 | weak | finished picture still lists B-hot-key-split (sub-keys in DynamoDB) after Step 3 says the split is no longer needed and Step 4 leaves 15 total writes a second | every sum agrees: 100000*86400=8.64e9; ceil(100000/700)=143; ceil(10/0.7)=15; 100000/20=5000 |
| DS-036 | 9 | ok | none | 5e9/86400=57870; *3=173611; 5e9*500=2.5 TB; 200000*1440*20=5.76 GB; 2.5e12/5.76e9=434 (page: about 430); 200000*6*50=60 MB |
| DS-037 | 11 | ok | none | 30e15/20e12=1500 disks; *0.02=30; /52=0.58; 10e9*200=2 TB; /40=50 GB; 55000/40=1375; 20e12/200e6=100000 s (27.8 h); /100=1000 s |

counts: ok 2, fix 0, misuse 0, weak 1, unread 0 (pages DS-038 to DS-067 not yet read at this checkpoint)
