<!-- V7 · 2026-12-21 23:03 CST -->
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
| F444 | ok | nothing | Page says SNS sends an SQS message per publish as a JSON document with subject, message and metadata, push removes polling, and SQS decouples parts that need not be up together and keeps messages for later. |
| F445 | ok | nothing | Incremental blocks since the last snapshot, deletion frees only unreferenced data and may not cut cost, hidden S3 buckets managed through EC2 console or API, and a new volume as an exact replica all match. |
| F446 | ok | nothing | Pool to avoid memory and CPU cost of new connections, a cap on connections, queue or throttle, reject beyond limits (load shedding), and pinning above 16 KB statement text all match. |
| F447 | ok | nothing | 1 byte to 1,048,576 bytes, Extended Client Library for Java and Python via S3 up to 2 GB, synchronous clients only, and 10 messages a batch all match. |
| F448 | ok | nothing | Parallel create, update and delete, implicit dependency through Ref, GetAtt and Sub with the referred resource created first and deleted last, and DependsOn overriding parallelism all match. |
| F449 | ok | nothing | Retries consuming thread pools and slowing the application, timeouts tracked as failures, open after a threshold with immediate failure, periodic retries that close on success, and logging failed calls while open all match. |
| F450 | weak | "the slowest recipient limits response time" | Definition, the two modes, reassigning from a lagging node and saying a timed-out reply is incomplete all match; the page limits the slowest-recipient point to operations that need every recipient before final processing. |
| F451 | ok | nothing | Fault injection on chaos engineering principles, template with actions, targets and stop conditions, a CloudWatch alarm that stops the run, real resources and a strong advice to plan and try pre-production first all match. |
| F452 | ok | nothing | String at the start of the key, any length up to the 1,024-byte key limit, like directories but not directories, prefix listing and delimiter roll-up all match. |
| F453 | ok | nothing | Drift definitions for resource and stack, deleted properties and resources, only explicitly set properties compared, NOT_CHECKED for unsupported types, nested stacks checked on their own, and advice to bring resources back in line all match. |
| F454 | ok | nothing | M of N breaching points not necessarily consecutive, evaluated every minute on a sliding window for periods of a minute or more, three states, and 10, 20 or 30 second high-resolution periods evaluated every 10 seconds all match. |
| F455 | ok | nothing | Event source mapping polls and invokes once per batch, default up to 10 messages, deletes on success, whole batch reappears after the visibility timeout, duplicates possible, and batch item failures can be reported. |
| F456 | ok | nothing | SLI as a metric with a threshold (200 ms example), attainment goal as a share of periods or requests over hours to a year, calendar or rolling, error budget in time or requests, and burn-rate alarms all match. |
| F457 | ok | nothing | Valkey and Redis OSS sorted sets keep elements unique and ordered, re-rank each addition at once into numeric order, move the work to the cluster, and the ZADD overwrite, ZREVRANGEBYSCORE and zero-based ZREVRANK example all match. |
| F458 | ok | nothing | 400 KB items counting names and values, keys of 1 to 2,048 and 1 to 1,024 bytes, 32 nesting levels, 1 MB per Query or Scan with LastEvaluatedKey, 100 items and 25 requests per batch within 16 MB all match. |
| F459 | ok | nothing | Duplicated portions stored once, compression on by default after dedup, a continual background process transparent to users, savings of 50 to 60, 30 to 50 and 70 to 80 percent, and the resource warning all match. |
| F460 | ok | nothing | Multiple variants with version IDs, overwrite makes a new restorable version, delete marker becomes current, no return to unversioned only suspend, and every version a whole object charged normally all match. |
| F461 | weak | "a restore creates a new table and does not overwrite the source" | Continuous backups, per-second restore, 35-day default and 1 to 35 range, independent table from a global replica, cross-Region restore and its charges match; the page never says a restore makes a new table and leaves the source alone, it only mentions restoring to a new table in the cross-Region pricing line. |
| F432 | ok | nothing | One worker thread runs several requests at once and they share the handler object and global state, advice to avoid mutable globals or keep state per request, and a synchronous handler limits a thread to one request all match. |
| F433 | ok | nothing | Concurrency as in-flight requests, a separate environment per concurrent request, and reuse for later requests of the same function without re-initialising all match. |
| F434 | weak | "can still appear in reads, queries and scans" | Deletion typically within a few days, Number in Unix seconds, no write capacity for the first delete and replicated deletes charged all match; the page only advises filtering expired items out of Scan and Query results and does not mention single-item reads. |
| F435 | ok | nothing | max-age or Expires held between the minimum and maximum TTL, default TTL when neither is sent (24 hours with no cache policy), 304 keeps and 200 replaces after expiry, and early eviction of rarely requested files all match. |
| F436 | ok | nothing | Write-through for PutItem, UpdateItem, DeleteItem and BatchWriteItem, table first then cluster with success only if both, eventually consistent hits served from DAX, strong reads passed through uncached, and a 5-minute item TTL all match. |
| F437 | weak | "allkeys-lru may evict any key" | Default volatile-lru evicting only keys with a TTL, LRU order, and noeviction failing writes with an out-of-memory error match; the page lists allkeys-lru and recommends it but never says what it evicts. |
| F400 | ok | nothing | Article says leases rest only on local elapsed duration, not wall-clock time, and that Amazon avoids depending on time, using it only for human consumption rather than for ordering. |
| F401 | ok | nothing | Article says exactly one leader cannot be guaranteed, there may be none or two during failures, and a system needing at most one must depose the old leader before electing a new one. |
| F402 | ok | nothing | Check remaining lease time often, above all before side effects, avoid heartbeating from a background thread, and slow networks, timeouts, retries and GC pauses as causes of early expiry all match. |
| F403 | ok | nothing | Idempotent work can often tolerate two leaders with little efficiency loss, and an underlying database can keep two lease holders from interfering. |
| F404 | ok | nothing | Single point of failure, of scaling and of trust with a high blast radius, and harder partial deployments match; Amazon weighs other options before leader election (Step Functions named for data processing and workflows). |
| F405 | ok | nothing | Quotas usually per AWS account and sometimes on a finer resource such as a DynamoDB table, a default quota per caller, and requests to raise it all match. |
| F406 | ok | nothing | Over-limit calls usually get 429 with some (older) services returning 503, and load shedding as cheap rejection that keeps performance steady for accepted requests all match. |
| F407 | ok | nothing | Tokens added at a rate up to a burst capacity, rejection with no token, and pairing a low-rate high-burst bucket with a high-rate low-burst bucket for a bounded burst rate all match. |
| F408 | ok | nothing | Article ties fairness to an abrupt load rise most likely from one tenant and to avoiding failed requests across all tenants. |
| F409 | ok | nothing | Lower quotas for expensive APIs and counting larger responses as several requests both match. |
| F410 | ok | nothing | Benefit only with uncorrelated failures, 0.01 percent for one server a day and 0.000001 percent for two both failing, match. |
| F411 | ok | nothing | Shared power, network and cooling, common dependencies such as DNS, operator tools on many servers, a defective hardware batch or ageing hardware, identical software and clients changing behaviour together all match. |

counts: ok 38, weak 4, wrong 0, unread 0
