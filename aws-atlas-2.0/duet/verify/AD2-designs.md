<!-- V9 · 2026-12-22 00:04 CST -->
# AD2: second reader for the design walkthroughs DS-035 to DS-067

Owner's $493 save point reached at 00:02 CST (DS-035 to DS-051 pushed then). Owner's $499 stop reached at 00:04 CST: DS-035 to DS-057 read, DS-058 to DS-067 unread.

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
| DS-042 | 13 | ok | none | 1e7*20/86400*3=6944; 5e6/3600=1389; ceil(6944/700)=10; 6944/4=1736; 6944*0.05=347; 20000/60=333; 2*8000/200=80 ms; 6944*0.1=694; 694*0.05=35; 1389*3=4167 |
| DS-043 | 9 | ok | none | 2e7*30/86400*3=20833; 2*12000/200=120 ms; 3*10+60=90 s; 500*1=500 lost; 1e6/60=16667; 0.6*2=1.2; ceil(20833/700)=30 a Region, 60 in all; 6944*0.1=694 |
| DS-044 | 13 | ok | none | 0.001*30*86400*5000=12960000; 0.001*43200=43.2 min; 0.1/0.001=100; 30/100 days=7.2 h; 0.6*3/2=0.9; 5000*500*86400=216 GB; 5000*0.01*0.1*300=1500; 500*300=150000 |
| DS-045 | 19 | ok | none | 40*730*1.5=43800; 100000-43800-40000-5400=10800; 4*40+20*8=320; 320*30*1.5=14400 (30 days here against 730 h above, about 200 dollars apart, no change to the verdict); 8*730*1.5*0.3=2628; 11772+3900+4860+7560=28092, a 72 percent cut |
| DS-046 | 10 | ok | none | 4e6/200=20000 s (5.6 h); 2000*20000=4e7 writes, 40 GB; 4e7/(10000-2000)=5000 s (83 min); 2*20000/3600=11 h; 5.6+1.4=7 h of log; 20000*0.01=200; 2000*0.5=1000 |
| DS-047 | 12 | ok | none | 1e6*5/10000=500; 100*500=50000; *500 B=25 MB/s, 200 Mbps; ceil(1e6/35000)=29; 1e6/29=34483; 34483/10=3448; 200000/29=6897; /100000=69 ms; 100/5=20 s; 34483*100*500=1.7 GB |
| DS-048 | 12 | weak | the finished picture brings the 30 tier 1 systems back about 42 minutes each, two side by side: 30/2*42=630 minutes, so most miss the 2-hour objective set in Step 2 | ceil(30/(120//42))=15 restores side by side would be needed; every other sum agrees: 0.99**300=0.049; 150+30*7.5=375 TB; 7.5e6/14400=521 MB/s; 300/30=10 a day |
| DS-049 | 16 | weak | Step 2 says each shard holds the index for its own 300 GB of documents; 300 GB is the shard's share of the index, its documents are 50 TB/50=1 TB | 15000/300=50 shards; 5e9*10e3=50 TB; /50=1 TB; other sums agree: 100*(1-0.99**50)=39.5; ceil(1736/700)=3; 1736*0.6=1042; (2000-500)*3600=5.4e6; /384/3600=3.9 h; 1736/2=868 |
| DS-050 | 10 | ok | none | 2e7/30=666667; 2e7*100=2 GB; 1e8*10/86400=11574; 2e7/10=2e6; ceil(666667/70000)=10; 50000*200=1e7; 11574*40=462963, about a twentieth of 1e7 |
| DS-051 | 9 | ok | none | 0.01*0.5=0.5 percent; 0.33*0.5=17 percent; 5000*2=10000 s (2.8 h); 5000/30=167; 5000/3=1667; 4*10=40 min; 5000/10=500 |
| DS-052 | 9 | ok | none | 50/0.2=250; 10000*0.2=2000; 10000*2=20000; 1000/250=4 s; 60*0.1 either side=12 s; 1000/12=83; 1000/60=17; 250*0.2=50 in flight |
| DS-053 | 8 | ok | none | ceil(12000/700)=18; 12000/18=667; ceil(10000/700)=15; 10000/15=667; 18*(1-(17/18)**15)=10.4; 2*667=1333; (0.3+0.7/10)*10=3.7 |
| DS-054 | 11 | ok | none | 2000*0.05=100; 2000*2=4000; 2000*0.3=600; 2000*0.05*1.4=140; 2000*3=6000, /2500=2.4; 3**3=27; 3**5=243; 2000*0.1=200; 2000+200=2200; 2500*0.05=125 |
| DS-055 | 8 | ok | none | 500*1=500; 40*0.25=10; 5+10+25+7=47, 17 over 30; 3*10=30 s; 30+60=90 s (1.5 min); 5+1.5+2+7=15.5; 5e6/200/3600=6.9 h |
| DS-056 | 17 | weak | Step 6 adds 600 writes a second for this concert (4,000 + 600 = 4,600), a figure no earlier step gives: the waiting room admits 100 buyers, 200 holds, a second | the rest agrees: 100000/60=1667; *10=16670; ceil(16667/700)=24; 3000*0.02=60; 3000*0.5=1500; 1-exp(-10*0.05)=0.39; 200*120=24000; 200*300=60000; 40000/200=200 s; ceil(4600/700)=7 |
| DS-057 | 12 | weak | Step 3 has the client make the id, but the B-unique-ids rule needs each maker to own one of 2**10=1024 machine numbers, which 500,000 clients cannot | either the server makes the id and drops repeats by a client request key, or the client uses the rule's 128 random bits; sums agree: 2e7/86400*4=926; 926*20=18520; ceil(2e5/14000)=15; 2**41 ms=69.7 years; 926*4/700=5.3, so 6 lanes |
| DS-058 | 0 | unread | not reached | the owner's $499 stop came at 00:04 CST before this page was read |
| DS-059 | 0 | unread | not reached | the owner's $499 stop came at 00:04 CST before this page was read |
| DS-060 | 0 | unread | not reached | the owner's $499 stop came at 00:04 CST before this page was read |
| DS-061 | 0 | unread | not reached | the owner's $499 stop came at 00:04 CST before this page was read |
| DS-062 | 0 | unread | not reached | the owner's $499 stop came at 00:04 CST before this page was read |
| DS-063 | 0 | unread | not reached | the owner's $499 stop came at 00:04 CST before this page was read |
| DS-064 | 0 | unread | not reached | the owner's $499 stop came at 00:04 CST before this page was read |
| DS-065 | 0 | unread | not reached | the owner's $499 stop came at 00:04 CST before this page was read |
| DS-066 | 0 | unread | not reached | the owner's $499 stop came at 00:04 CST before this page was read |
| DS-067 | 0 | unread | not reached | the owner's $499 stop came at 00:04 CST before this page was read |

counts: ok 18, fix 0, misuse 0, weak 5, unread 10 (stopped at the owner's $499 mark; DS-058 to DS-067 unread)
