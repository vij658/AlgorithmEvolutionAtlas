<!-- V3 · 2026-12-23 09:05 CST -->
# DS-098 · Meeting recovery targets at least cost

## The ask

A company needs its app back in another Region within 15 minutes of losing the first, losing at most 1 minute of data, at the lowest cost that meets both numbers. The figures and prices are invented and each is worked out.

- The app takes 500 writes a second; one minute of data is 500 × 60 = 30,000 writes, the most that may be lost.
- The home Region costs 20,000 dollars a month: 12,000 compute, 6,000 database, 2,000 the rest.
- The database holds 5 TB; a restore at 200 MB a second takes 5,000,000 ÷ 200 = 25,000 s, 6.9 hours.
- Recovery time objective 15 minutes, recovery point objective 1 minute.

DR-159 does the loss sum: rate × copy lag = 500 × 1 s = 500 writes at risk with a one-second lag.

## Version 1: one machine

Everything runs in one Region with nightly backups copied to a second. That is the right start for most apps. Against this ask it fails both numbers: a nightly copy risks 500 × 86,400 = 43,200,000 writes, not 30,000, and a 6.9-hour restore is 28 times the 15 minutes allowed.

## Then, one pressure at a time

### Step 1 · Write the chain down

**Pressure.** "15 minutes" is a sum of parts that each take time: noticing, deciding, promoting the data, starting the app, moving users.
**Block.** B-recovery-objectives: set the two numbers for this app, then list the chain and give each part a budget: detect 3 minutes, decide 2, promote the database 2, scale the app 5, move users 1.5, total 13.5 of 15.
**Cost.** Every budget is a guess until it is timed; a decision that waits for a manager on a phone at night can use the whole 15.
**Next.** Which rung of recovery fits 13.5 minutes and 1 minute of loss?

### Step 2 · Pick the cheapest rung that fits

**Pressure.** Four rungs, each faster and dearer; the cheapest, backup and restore, fails both numbers.
**Block.** B-recovery-ladder: backup and restore takes hours. A pilot light, data live and app off, meets 1 minute of loss but must build the whole fleet in 5 minutes. A warm standby, a small copy of the whole app already running, scales up in minutes. Both Regions live costs a second full Region. Warm standby is the cheapest rung that meets both.
**Cost.** A small fleet runs all the time in the second Region, and it must be able to grow tenfold in 5 minutes.
**Next.** The data must cross with less than a minute of lag.

### Step 3 · Copy the data continuously

**Pressure.** At most 30,000 writes may be lost, and a nightly copy loses 43.2 million.
**Block.** B-multi-region: copy every write to the second Region without waiting; writes lost = rate × lag, so a lag of about 1 s risks 500 writes, far inside 30,000. Waiting for the second Region on each write would add a round trip of over 100 ms and is not needed.
**Cost.** The lag must be watched; a lag that creeps past a minute breaks the objective silently, so it has its own alarm.
**Next.** Data and a small app wait in the second Region; users still go to the first.

### Step 4 · Move users in 90 seconds

**Pressure.** The 1.5-minute budget for moving users; a name cached for an hour would leave users on the dead Region for an hour.
**Block.** B-global-routing: health checks every 10 s, three misses drop the Region after 30 s, and a 60 s lifetime on the name: 30 + 60 = 90 s to move. The standby's own check passes only once its database takes writes and its fleet has grown, so the 90 s are the last stretch of the chain, not the first.
**Cost.** A check on a shared dependency can fail in both Regions at once; the check tests the app's own path, and failing back waits for a person.
**Next.** The standby must look like the home Region when it is needed.

### Step 5 · One set of files for both Regions

**Pressure.** A standby built by hand drifts: a setting changed at home in March is missing in the standby in June, and quotas in the second Region may stop it growing.
**Block.** B-infra-as-code: both Regions are built from the same reviewed files, applied the same way, so the standby differs only in its size; the quotas needed for full size are raised in advance.
**Cost.** Every change is applied twice, and a hand fix during an incident must be copied back the same day.
**Next.** The standby must cost as little as it can while still able to grow.

### Step 6 · Pay for the floor only

**Pressure.** A second full Region would add 20,000 a month for something used a few hours a year.
**Block.** B-cost-levers: saving = share cut × the line. The database copy runs at full size, 6,000; compute runs at a tenth, 1,200; the rest about 500: 7,700 a month, 38.5 percent of a full copy. A pilot light at 6,500 saves another 1,200 but cannot meet 5 minutes to build the fleet.
**Cost.** A tenth of the fleet carries no real traffic, so it must be exercised: a timed drill every quarter proves the 13.5 minutes.
**Next.** Nothing more: the ask needs one writing Region, so no conflict resolution between Regions.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| numbers written and timed | B-recovery-objectives | AWS Resilience Hub |
| cheapest rung that meets both | B-recovery-ladder | a warm standby in a second Region |
| at most 1 minute of data lost | B-multi-region | Aurora Global Database or DynamoDB global tables |
| users moved in 90 seconds | B-global-routing | Route 53 health checks and failover records |
| standby built like home | B-infra-as-code | CloudFormation StackSets |
| pay for the floor only | B-cost-levers | Auto Scaling minimums in the standby |

When the home Region fails, the chain runs: alarms at 3 minutes, the call at 5, the database promoted by 7, the fleet at full size by 12, users moved by 13.5; about 500 writes in flight are lost.

## Alternatives not taken

- Pilot light: 1,200 a month cheaper, but building the whole fleet in 5 minutes is the risky part. It wins with an RTO of an hour.
- Both Regions live: recovery in seconds, about 20,000 a month more. It wins when 15 minutes is too long.
- Backup and restore: almost free, hours to recover, a day of data at risk. It wins for internal tools.

## The six lenses, one line each

- Operational excellence: a quarterly timed drill against 13.5 minutes, with the result written down.
- Security: the same roles and keys exist in both Regions, so failover needs nothing from the lost one.
- Reliability: continuous copy, a running standby, a 90-second move.
- Performance efficiency: the standby is a tenth of the fleet and grows only when needed.
- Cost optimization: 7,700 a month, the cheapest rung that meets both numbers.
- Sustainability: nine tenths of the second fleet does not run until it is needed.

## Referee

Q05Q06Availability checks that a second copy cuts unavailability only when failures are independent, which is why the second copy is in another Region. The chain and cost sums are proposed: sums.
