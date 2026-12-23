<!-- V1 · 2026-12-23 14:17 CST -->
# V9: second reader for the lead's own facts F462 to F499

Each source page was read through the fetch tool (mostly its stored copy). No Fact row was changed. Rows are in id order. This read was made without opening the lead's own re-read of these rows.

| fact | verdict | what differs | one line on why |
|---|---|---|---|
| F462 | ok | nothing | The guide gives 10 to 30 GiB for search latency, 30 to 50 GiB for write-heavy log work, warns that many small shards cost CPU and memory and can run out of memory, and aims to spread an index evenly over the data nodes. |
| F463 | ok | nothing | The page lists round robin (default, in order), least outstanding requests and weighted random (random order), one active algorithm per target group, and bars weighted random from slow start and sticky sessions. |
| F464 | ok | nothing | The paper names STOC 1994 as the preliminary version and SIAM J. Computing 1999 as the journal one, gives about ln n / ln ln n for one choice and ln ln n / ln d plus a constant for d at least 2, and suggests sampling two resources. |
| F465 | ok | nothing | Version 1, start time in epoch seconds as 8 hex digits, a 96-bit id as 24 hex digits; both sample scripts use the time and 12 random bytes; no collision figure is given. |
| F466 | ok | nothing | The article says the hash length sets the cell's precision, the example radius overlaps nine cells, neighbours are easy to find, only some returned pins fall in the radius, and it maps no radius to a length. |
| F467 | ok | nothing | Up to 100 items and 16 MB a call from one or more tables by key, possibly fetched in parallel, no order, partial results with UnprocessedKeys on size, throughput or 1 MB per partition, eventual reads unless ConsistentRead. |

counts: ok 6, weak 0, wrong 0, unread 0
