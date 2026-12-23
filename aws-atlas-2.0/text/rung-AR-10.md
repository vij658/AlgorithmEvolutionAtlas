<!-- V5 · 2026-12-23 10:07 CST -->
# AR-10 · A second Region

## How we got here

At AR-09 the cells limit what a change can break, but all ten stand in one Region, 8,000 km from some users. A round trip to them takes at least 80 ms, and no money lowers a floor set by the speed of light in fibre (Q02). A page that needs four trips one after another takes at least 320 ms against a 200 ms target. And one Region is one failure domain for every user at once.

## The design

Only a nearer Region shortens the distance. A second Region serves the users near it, and each user is sent to the nearest healthy Region by measured latency; a health check drops a Region that fails, and the time to move is at most detection plus the cached life of the answer, with invented settings 3 checks × 10 s + 60 s = 90 s (**B-global-routing**; F716 lists Route 53's routing policies, latency and failover among them). The same pair covers the loss of a Region, but a copy in another Region is a copy that is behind (**B-multi-region**). Copying without waiting loses rate × lag if the home Region is lost; waiting adds a round trip to every write; and failover must use only what already runs in the standby (F006: the data plane is simpler and more reliable than the control plane).

How much to spend is a ladder, with rough recovery times: backup and restore (hours), pilot light (tens of minutes), warm standby (minutes), both live (seconds to minutes), each dearer than the last. Pick the cheapest rung whose measured recovery and copy gap meet the objectives (**B-recovery-ladder**; F438 describes AWS's four strategies). A standby fixes the loss of a Region and not the distance. Both live fixes both, and then two writers can clash on an item changed from both Regions, such as a note's reaction count. Last writer wins would lose increments (both Regions read 10 and write 11), so the count is kept as one count per Region, copies merged by taking the larger of each, the total their sum. Last writer wins stays for items where a lost write is cheap, such as a display name, though it can drop a write silently when clocks differ (**B-conflict-resolution**; F441: DynamoDB global tables in their default mode settle concurrent updates by last writer wins). The types are multi-Region with a standby, multi-Region active in both, and the merge-based multi-writer.

## The numbers

These figures are assumptions of the walk, not facts about AWS. Light in fibre covers 200 km a millisecond.

- A round trip over 8,000 km takes at least 2 × 8,000 / 200 = 80 ms (DR-326).
- A page that needs four such trips, one after another, takes at least 4 × 80 = 320 ms (DR-327), over the 200 ms target.

A Region 1,000 km from those users. 2 × 1,000 / 200 = 10 ms a round trip and 40 ms for four (DR-353), inside the target. Parallel calls cost one trip, not four, which is why pages are shaped that way.

Writes at risk. At the peak of 10,000,000 × 4 × 3 / 86,400 = 1,389 writes a second, a lag of 1 s (invented) puts up to 1,389 writes at risk (DR-354). Waiting for the other Region adds one round trip between them to every write, 80 ms if they are 8,000 km apart (DR-326).

Room to take over. Two Regions that each run at 60 percent face 120 percent when one fails, so each must stay at 50 percent or lower (DR-355). Both live costs about 2 × 270 = 540 machines (DR-356; 270 is the count at AR-09), a warm standby 1.5 × 270 = 405 (DR-357; the ladder's invented ratios, 2.0 and 1.5).

No breaking point is stated: distance and the Region are limits of the machine, not user counts.

## What breaks next

M01 puts zones inside a Region, so a fault that takes the whole Region takes every zone with it; two Regions cure that, at a price. Both live is about double the machines, a charge for data copied between Regions (M06), and two sets of settings that must stay equal. AR-11 asks what the whole design costs to run.

## Alternatives and skips

- Backups copied to another Region, when a day of downtime is acceptable.
- A standby, when minutes of lost data are acceptable and distance is not the trouble.
- One writer for each item with the others forwarding to it, so that nothing needs merging, when the far users can pay 80 ms a write.

## Referee

ArLadder checks 80 ms, 320 ms and that 320 is over the 200 ms target, then 10 and 40 ms at 1,000 km, 1,389 writes at risk, the 50 percent ceiling for two Regions and the counts 540 and 405. All four blocks have a block referee of their own; the sums of DR-353 to DR-357 are also drills that the check recomputes.
