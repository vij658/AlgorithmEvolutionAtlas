<!-- V4 · 2026-12-22 17:50 CST -->
# B-multi-region · Two-Region service

Layer 7 · level 7 · lenses: rel · keep or derive: KEEP

## The pressure

Zones sit inside one Region. A fault that takes out the whole Region, or the tools to manage it, takes every zone with it. A second Region survives that, but a copy of the data in another Region is a copy that is behind, because the distance costs time (Q02). The design must say how much it may lose and how fast it must be back.

## The block

**Picture.** A branch office that receives a copy of the ledger by courier. If headquarters is lost, the branch carries on from the ledger as of the last delivery.

**Rule.**
- the recovery ladder of layer 6 sets the shape: backup and restore, then pilot light, then warm standby, then both Regions live; each step recovers faster and costs more
- data is copied without waiting, so the copy lags by L seconds; if the home Region is lost, the last L seconds of writes are gone. Writes lost = rate × lag
- waiting for the other Region on every write is possible and adds a round trip to each one: 160 ms at 16,000 km
- when both Regions take writes you need B-global-routing and B-conflict-resolution
- failover should use only what already runs in the standby (B-static-stability) and not depend on creating resources during the outage (F006)

**Cost.** Roughly double the machines in the live case, and a bill for the data copied between Regions (M06). Operations also double: two sets of settings that must stay equal.

**Breaks when.** The standby is never exercised and drifts: quotas are per Region, so the second may not be allowed to grow to the first's size (B-capacity-planning). It also breaks when failover is a manual runbook nobody has timed; B-game-day finds that out.

**Unlocks.** Nothing stands on it in the tree yet; it is the last block of the reliability layers.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A copy that does not wait is behind, and the amount behind is rate × lag. Choose that number on purpose: it is what you give up for speed.

**Fact** (AWS, dated). F006: a control plane handles the administrative APIs that create and change resources, and a data plane does the service's main work. The page says the data plane is simpler and more reliable, so depending on it is likely to give higher availability than depending on the control plane.

**Story** `[label: documented]` `[src: src-s3-crr-2015, src-ddb-global-tables-2017]`. Two AWS launches show the lagging copy this block is about. In March 2015 S3 Cross-Region Replication began to copy each new object to a bucket in a Region the customer chose, for distance, rules and nearness to customers; the post gave no time for a copy to appear (F886). In November 2017 DynamoDB global tables accepted writes in every Region, settled two writes to one item by letting the last one win, and said updates usually finish within a second, with metrics for the lag (F887).

## On AWS

Pointers only: Aurora Global Database (a database copied to other Regions), Amazon S3 replication (objects copied between buckets) and DynamoDB global tables (items copied, writes allowed in each Region). Look up the lag each documents and what it promises.

## In numbers

DR-159: writes at risk = rate × lag = 500 a second × 1 s = 500 writes.

## Referee

Q03Little checks the rate times time rule behind the count of writes at risk. BkMultiRegion: at 500 writes a second and a 1 s lag, 500 are lost; with bursts that average 500 but peak at 1,000 the loss runs from 0 to 1,000, so the worst case is the peak rate times the lag. Waiting for the copy loses no acknowledged write. Two Regions writing one item conflict; a home Region avoids it.
