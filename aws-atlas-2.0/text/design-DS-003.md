<!-- V2 · 2026-12-23 08:30 CST -->
# DS-003 · Key-value store

## The ask

Store values by key so that every key lives on several machines and survives the loss of any one of them. The figures are invented and each is worked out.

- 5 billion keys at about 1 KB each is 5,000,000,000 × 1,000 bytes = 5 TB; three copies make 15 TB.
- 200,000 reads and 50,000 writes a second at the peak.
- Suppose one node holds 2 TB and takes 10,000 operations a second, planned at 70 percent: 7,000 (Q04).
- Never lose an acknowledged write; keep answering when any one node dies; a read must see the latest acknowledged write.

proposed: nodes = (200000 × 2 + 50000 × 3) ÷ (10000 × 0.7) = 78.6, so 79 (each read asks two copies, each write goes to three).

## Version 1: one machine

One server keeps a record store with a hash index: get a key in one step, put a key in one step. For a few million keys it is perfect. It breaks twice at once: 5 TB does not fit on a 2 TB disk, and one machine is one failure domain, so its loss loses every key.

## Then, one pressure at a time

### Step 1 · Cut the keys into pieces

**Pressure.** 5 TB of data against 2 TB a node, and 250,000 operations a second against 7,000.
**Block.** B-record-store on each node and B-hash-partition across them: node = hash of the key, mod n (the remainder after dividing by the number of nodes, n). Every client computes the same node without asking anyone, and a billion keys spread almost evenly (D08).
**Cost.** A scan of all keys now visits every node. Each node is its own failure point.
**Next.** The fleet will grow, and mod n punishes growth.

### Step 2 · Grow without moving everything

**Pressure.** Going from 40 nodes to 41 with mod n changes the answer for 40 of every 41 keys: about 4.9 TB would move.
**Block.** B-consistent-hashing: hash nodes and keys onto one ring, a key belongs to the first node clockwise, and each node sits at 100 points so the load evens out to about 10 percent. Adding the 41st node moves only about 1 ÷ 41 of the keys, roughly 120 GB.
**Cost.** Clients must all hold the same ring, or a key goes to its old owner.
**Next.** Someone has to tell every client where the ring stands.

### Step 3 · A map everyone agrees on

**Pressure.** A client with last week's ring sends writes to a node that no longer owns the key.
**Block.** B-shard-map: the ring and a version number live in a small, strongly consistent store. A node that gets a key it does not own answers "not mine" with the new version, and the client refreshes. A slice moves by copying while the old owner serves, then the map switches in one step.
**Cost.** Moving 120 GB at 200 MB a second takes 600 s; meanwhile writes go to the old owner and are copied after.
**Next.** Each key still has one copy.

### Step 4 · Three copies, two to agree

**Pressure.** One copy per key means one node's loss loses about 1 ÷ 79 of all data, some 63 GB of the 5 TB.
**Block.** B-quorum-store: three copies on the next three distinct nodes along the ring, in different zones. A write waits for two, a read asks two; 2 + 2 > 3, so every read meets the newest write and either side survives one lost copy (D05).
**Cost.** Each write is three writes and each read two reads, which is where the 79 nodes come from. Versions must come from a counter, not a clock (D03), or the reader cannot tell which copy is newest.
**Next.** A dead node must be replaced before a second one dies.

### Step 5 · Heal after a loss

**Pressure.** A lost node held 15 TB ÷ 79 = 190 GB of copies. Until they are rebuilt, those keys live on two copies, and one more loss leaves them on one.
**Block.** B-shard-map again: the map assigns the dead node's slices to its neighbours, which copy from the surviving copies at 200 MB a second: 190 GB takes 950 s, about 16 minutes. Spread over 10 neighbours it is about 95 s each.
**Cost.** The rebuild competes with live traffic; cap its speed so reads stay fast.
**Next.** Nothing more of our own: the ask has no transactions across keys and no second Region, so no atomic commit and no conflict rules between Regions.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| one node's data, found in one step | B-record-store | EC2 instances with local or block storage |
| 5 TB spread over many nodes | B-hash-partition, B-consistent-hashing | DynamoDB |
| clients agree where a key lives | B-shard-map | a small strongly consistent store for the map |
| survive the loss of any node | B-quorum-store | EC2 in three Availability Zones |

When one node dies, every key it held still has two copies, reads and writes still find two, and the rebuild restores the third in minutes. The weak spot is a second failure in the same neighbourhood before the rebuild ends.

## Alternatives not taken

- One leader per slice with followers: simpler reads, but a leader's loss pauses writes until a new one is chosen. It wins when the ask needs transactions inside a slice.
- Write one copy, read one copy: fastest, but reads can be stale and a lost node loses writes. It wins for a cache that can be refilled.
- Range partitioning: scans become cheap, but keys that grow in order pile onto one node. It wins when the ask needs "all keys from a to b".

## The six lenses, one line each

- Operational excellence: a dashboard of nodes below three copies and the time left on each rebuild.
- Security: encrypt each node's disk and require a signed caller on every request.
- Reliability: two of three copies across zones, rebuilt within minutes of a loss.
- Performance efficiency: one hash to find a key, two copies to read it, no central lookup.
- Cost optimization: three copies triple the disk; a two-copy class with a backup is cheaper for data that can wait to be restored.
- Sustainability: 100 points per node keeps nodes evenly busy, so none sits idle.

## Referee

D05Quorum checks that every set of r copies meets every set of w copies exactly when r + w > n, which is why two writes and two reads meet. D08Hashing checks that distinct keys spread evenly while one hot key cannot be spread. The node count, the 120 GB move and the rebuild times are proposed: sums.
