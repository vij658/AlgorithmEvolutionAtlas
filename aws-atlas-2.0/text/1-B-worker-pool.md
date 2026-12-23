<!-- V8 · 2026-12-23 08:03 CST -->
# B-worker-pool · Worker pool

Layer 1 · level 2 · lenses: perf · keep or derive: DERIVE

## The pressure

Requests arrive at 2,000 a second and each one holds a worker for 0.2 s. If every request gets a fresh worker there is no limit on how many exist, and the machine finds its limit by falling over. A fixed pool of workers with a line in front is the same job with a ceiling. The question is how big the pool must be, and Little's law gives the average.

## The block

**Picture.** A bank with a fixed number of tellers and one line. A customer who finds every teller busy waits; nobody opens a new counter in the middle of the day.

**Rule.**
- workers busy on average = arrival rate × time one request holds a worker: 2,000 × 0.2 = 400
- a margin on top grows as the square root of that average: exactly 400 never settles; 440 workers (two margins up) leave 3 in 100 requests waiting; for 1 in 100, 400 busy need 449 (12 percent more) and 4,000 need 4,152 (4 percent)
- the most the pool can take = workers ÷ time per request: 400 ÷ 0.2 = 2,000 a second
- for one server, mean time in the system = 1 ÷ (service rate − arrival rate), so at 90 percent busy it is 10 times the service time and at 99 percent it is 100 times; a pool of 440 (91 percent busy) waits 0.15 ms on average

**Cost.** Idle workers cost money and too few cost waiting time. Size for the peak, not the average: the last slice of capacity is the most expensive.

**Breaks when.** The time per request grows because something behind the pool slows down. At 2,000 a second and 1 s per request the pool needs 2,000 workers. A pool of 400 absorbs 400 a second, and the line in front grows by 1,600 a second until something gives.

**Unlocks.** B-stateless-fleet on layer 2 stands on it directly: a fleet is the pool repeated over many machines. B-bulkhead on layer 6 cuts one pool into separate parts. B-queue on layer 5 is the line in front, written down as a block of its own; B-autoscaling on layer 2 changes the pool size as the rate changes, and B-backpressure and B-load-shedding say what to do when the line grows.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). For any stable system the average number inside equals the arrival rate times the average time inside, so the pool size is derived, not guessed.
**Fact** (AWS, dated). F455: Lambda reads an SQS queue through an event source mapping that polls the queue and invokes the function once per batch, by default with up to 10 messages, and deletes the batch when the function succeeds. When a batch fails, its messages stay hidden for the queue's visibility timeout and then reappear, so the function must cope with duplicates. A function can report which items of a batch failed, so the rest are not retried.

**Story** `[label: documented]` `[src: src-little-1961]`. In 1961 John Little proved that in steady state the average number of items in a system equals the arrival rate times the average time each one stays, whatever the arrival pattern or server count (F316). A worker pool is that rule read the other way: choose the crew from the rate and the time.

## On AWS

Pointers only: EC2 Auto Scaling groups (workers as machines), Lambda concurrency (workers as function instances), ECS tasks (workers as containers), and Service Quotas for the limits on each.

## In numbers

DR-006: 2,000 requests a second at 50 ms each need 2,000 × 50 ÷ 1,000 = 100 workers. DR-024: 40 workers at 25 ms each absorb 40 × 1,000 ÷ 25 = 1,600 a second.

## Referee

Q03Little checks the rule that fixes the pool size. Q04Queue runs a one-server queue customer by customer against the formula, and also shows the counter-case of a fixed service time (Q04). BkWorkerPool: the exact chance of waiting for 40 to 4,000 busy workers, against seeded runs.
