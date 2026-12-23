<!-- V2 · 2026-12-23 08:41 CST -->
# DS-045 · Analytics cost reduction

## The ask

A data platform costs 100,000 dollars a month. Cut the bill by half without changing a single answer its reports give. Every price and quantity here is invented for the exercise and is not an AWS price; each sum is worked out.

- Compute: a cluster of 40 machines running all month, 40 × 730 hours × 1.50 dollars = 43,800 dollars.
- Storage: 500 TB on attached disks at 0.08 dollars a GB-month, 500,000 × 0.08 = 40,000 dollars.
- Data sent out: 2 TB a day for 30 days at 0.09 dollars a GB, 2 × 30 × 1,000 × 0.09 = 5,400 dollars.
- Everything else, mostly test clusters: 100,000 − 43,800 − 40,000 − 5,400 = 10,800 dollars.
- The target is 50,000 dollars or less, with the same results on the same reports.

DR-016 is the same sum as the compute line, price × hours × count, at its own made-up figures.

## Version 1: one machine

The platform began as one big cluster that is always on, with all its data on its own disks, so the nightly reports find everything in place. It works and is simple. What breaks first is not speed but the bill: it grows with the data and the cluster size, whether or not anyone runs a query.

## Then, one pressure at a time

### Step 1 · Write the bill as a formula

**Pressure.** The team believes compute is the bill and argues about machine types, while storage alone is 40,000 of the 100,000 dollars.
**Block.** B-metered-bill: bill = the sum over every metered thing of price × quantity. Compute, storage and data sent out are the three main drivers (F019), so each gets its own line and owner.
**Cost.** Prices differ by Region and change, so the formula is kept and the prices are read again at each decision.
**Next.** The lines are known; the quantities behind them are still guesses.

### Step 2 · Measure the real load

**Pressure.** 40 machines × 24 hours = 960 machine-hours a day are paid, but the reports need 40 machines for only 4 hours a night.
**Block.** B-sizing: measure each hour, not the average. Four hours at 40 machines and twenty at 8 is 4 × 40 + 20 × 8 = 320 machine-hours a day, a third of what is paid.
**Cost.** A week of measuring, and the risk that the quiet week measured was not typical; keep the month-end peak in the sample.
**Next.** The cluster must follow that shape instead of holding the peak all day.

### Step 3 · Let the cluster follow the load

**Pressure.** 640 machine-hours a day sit idle: 960 − 320.
**Block.** B-autoscaling: scale out on a schedule before the 1 a.m. reports, since machines start slower than that jump, and in again by measured load; keep a floor of 8. Compute falls to a third of 43,800, since 320 / 960 = 1/3, which is 14,600 dollars, saving 29,200.
**Cost.** A start-up delay each night and a fleet that must be built automatically; a report that runs early finds too few machines.
**Next.** The data still sits on disks that are paid for every hour of the month.

### Step 4 · Move the data off the machines

**Pressure.** 40,000 dollars a month for 500 TB on disks, though four fifths of it was not read in 90 days.
**Block.** B-object-storage: keep the files as whole objects that the cluster reads when a query runs, at an invented 0.023 dollars a GB: 100 TB hot is 100,000 × 0.023 = 2,300 dollars. B-cost-levers, the cold-data lever: the 400 TB not read in 90 days goes to a colder class at an invented 0.004, which is 1,600 dollars. Storage drops from 40,000 to 3,900.
**Cost.** Queries read over the network, so the first scan is slower, and reading the cold class costs extra each time and may wait. Objects are rewritten whole, so the tables must be stored as many files, not one that is edited.
**Next.** Compute and storage are cut; three smaller levers are left.

### Step 5 · Commit, send less, delete

**Pressure.** The floor of 8 machines runs every hour of the month at the full rate, 5,400 dollars go out each month, and 10,800 dollars of test clusters run unwatched.
**Block.** B-cost-levers: commit only for the floor that is always there, 8 machines, at an invented 30 percent off, which saves 8 × 730 × 1.50 × 0.3 = 2,628 dollars; send compressed results instead of raw ones, an invented 10 percent off the transfer line, 540 dollars; and stop test clusters nobody uses, 30 percent of the rest, 3,240 dollars.
**Cost.** A commitment cannot be undone if the load later falls, so it covers 8 machines, never 40.
**Next.** Nothing more: the platform needs no copies, splits or queues for this ask; the work is in operation.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| see the bill as lines with owners | B-metered-bill | Cost Explorer |
| capacity for the real peak, not the average | B-sizing, B-autoscaling | EC2 Auto Scaling scheduled actions |
| data kept apart from the machines | B-object-storage | S3, read by Athena or EMR |
| cold data in a cheaper class, a commitment for the floor | B-cost-levers | S3 lifecycle rules, Savings Plans |

The new bill is about 11,972 + 3,900 + 4,860 + 7,560 = 28,292 dollars, a cut of 72 percent at these invented prices. The answers stay the same because the data and the queries are unchanged; run last month's reports on the old and the new platform and compare every number before the old one is switched off. The worst expected failure is a night when the scale-out fails: the reports then run late on 8 machines, not wrong.

## Alternatives not taken

- Buy a three-year commitment for all 40 machines: one decision, no engineering, but 32 of them idle most of the day. It wins only if the load is flat.
- Delete data older than a year: the biggest storage cut, but some reports would change their answers. It wins if the business agrees to shorter history.
- Rewrite the reports on a serverless query engine: may cut more, but every report must be proved equal again. It wins for a team about to rewrite anyway.

## The six lenses, one line each

- Operational excellence: each bill line has an owner and a monthly review against the formula.
- Security: moving data to object storage keeps its encryption and its access rules; check both before the move.
- Reliability: the old platform stays until the new one gives the same answers on a month of reports.
- Performance efficiency: machines exist only for the hours the reports run.
- Cost optimization: the two largest levers, scaling to the load and moving data off the disks, give 29,200 + 36,100 = 65,300 of the 71,708 saved.
- Sustainability: two thirds fewer machine-hours and cold data on cheaper storage.

## Referee

Q01Units checks that a total counted per second, per hour and as size times count agrees in whole numbers, which is the arithmetic every line of this bill rests on. All the prices are invented, so every saving here is proposed: sums.
