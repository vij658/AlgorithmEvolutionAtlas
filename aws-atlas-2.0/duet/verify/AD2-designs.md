<!-- V2 · 2026-12-22 00:01 CST -->
# AD2: second reader for the design walkthroughs DS-035 to DS-067

Every worked number recomputed with python3; every block in a Block line read against its Rule on its block page. Fact lines are left to other seats. No page was changed.

| page | numbers checked | verdict | what differs | the python line or one line on why |
|---|---|---|---|---|
| DS-035 | 12 | weak | finished picture still lists B-hot-key-split (sub-keys in DynamoDB) after Step 3 says the split is no longer needed and Step 4 leaves 15 total writes a second | every sum agrees: 100000*86400=8.64e9; ceil(100000/700)=143; ceil(10/0.7)=15; 100000/20=5000 |
| DS-036 | 9 | ok | none | 5e9/86400=57870; *3=173611; 5e9*500=2.5 TB; 200000*1440*20=5.76 GB; 2.5e12/5.76e9=434 (page: about 430); 200000*6*50=60 MB |
| DS-037 | 11 | ok | none | 30e15/20e12=1500 disks; *0.02=30; /52=0.58; 10e9*200=2 TB; /40=50 GB; 55000/40=1375; 20e12/200e6=100000 s (27.8 h); /100=1000 s |
| DS-038 | 9 | ok | none | 20000*10/3600=55.6; 200000/600=333; 5000/90=55.6 a day; 5000/10=500; 5000*32=160 KB; 1 h cache under the 24 h overlap holds |
| DS-039 | 8 | ok | none | 6000+8000=14000; 6000+200=6200; 200*100=20000 units against 10000 fills the workers; 100/10=10 percent; comb(10,2)=45; 5000/10=500 a cell |
| DS-040 | 8 | ok | none | 5000*2=10000; 1000/2=500; (5000-500)*120=540000; 540000/450/60=20 min; (5000-1500)*120=420000; 420000/1450=290 s |
| DS-041 | 9 | ok | none | 5e12/86400/1000=57870; 57870*1000*86400*365/1e9=1824988 GB (page 1,825,000); 5e12/128e6=39063; 2e15/5e12=400; 3/50*5 TB=0.3 TB |

counts: ok 6, fix 0, misuse 0, weak 1, unread 0 (pages DS-042 to DS-067 not yet read at this checkpoint)
