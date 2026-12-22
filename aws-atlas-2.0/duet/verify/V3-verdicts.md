<!-- V1 · 2026-12-21 23:00 CST -->
# V3: second reader for the lead's own facts F438 to F461, F432 to F437, F400 to F412, F420 to F422

Each source page was read through the fetch tool's stored copy. No Fact row was changed. Rows are in the card's order.

| fact | verdict | what differs | one line on why |
|---|---|---|---|
| F438 | ok | nothing | Four strategies, pilot light servers off, warm standby takes reduced traffic at once, no failover in active/active, and the data centre vs Region advice all match. |
| F439 | ok | nothing | Page says use only data plane operations for failover and classes Route 53 health checks and ARC as data plane, weights, traffic dials, Auto Scaling and Backup restore as control plane; it stresses regular tests including backups. |
| F440 | ok | nothing | 100 actions on 100 distinct items, one account and Region, 4 MB, no two actions on one item, 10-minute token window after the request finishes, two writes per item even when cancelled, serializable against single-item reads and writes. |
| F441 | ok | nothing | Default eventual mode replicates asynchronously with last writer wins; strong mode copies to at least one other Region before success and gives cross-Region strong reads at extra latency. |
| F442 | ok | nothing | Dual-write problem, outbox in the same transaction, a poller that sends to SQS and deletes on success, at-least-once with idempotent consumers, and change data capture via DynamoDB Streams as an alternative all match. |
| F443 | ok | nothing | 3,000 read and 1,000 write units per partition, the 4 KB and 1 KB unit definitions, uniform activity across keys and secondary indexes, and adaptive capacity for both modes all match. |

counts: ok 6, weak 0, wrong 0, unread 0
