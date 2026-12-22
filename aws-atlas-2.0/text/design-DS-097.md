<!-- V1 · 2026-12-21 21:53 CST -->
# DS-097 · Relieving a read-heavy database

## The ask

A reporting tool sends 8,000 reads a second to a database that also takes 300 writes a second, and writes are slowing down. Reduce the load with the least risk. The figures are invented and each is worked out.

- The database can do about 10,000 operations a second; 8,300 is 83 percent busy (B-sizing).
- Near full load waits grow fast: for one server at 83 percent, time in system is about 1 ÷ (1 − 0.83) = 5.9 times the bare service time (Q04).
- Reports can be a minute old; the app's own reads after a write cannot.
- No change to how writes are made, and nothing that can lose a write.

DR-035 does the wait sum: service time ÷ (1 − utilisation) = 10 ÷ (1 − 0.8) = 50 ms at 80 percent.

## Version 1: one machine

One database serves the app and the reports alike. It was fine when reports were few. What breaks first is the writes: they wait in the same line as 8,000 report reads a second, so a sale page waits behind a dashboard refresh, and one machine is also one failure for both.

## Then, one pressure at a time

### Step 1 · See where the load comes from

**Pressure.** 8,300 operations a second on one machine; before adding parts, know whether the reads are many cheap lookups or a few costly scans.
**Block.** B-record-store: an indexed lookup reads about 4 pages of a large table, a scan reads them all; the query log shows the reports are mostly indexed lookups repeated many times, so the load is count, not size. A missing index would have been the cheapest fix.
**Cost.** A day of query logging; it adds a little load to a busy machine, so sample it.
**Next.** The reads are fine one by one; there are just too many on the machine that writes.

### Step 2 · Reports read from copies

**Pressure.** 8,000 report reads a second share one machine with 300 writes.
**Block.** B-read-replica: the primary ships its log to two read copies that apply the same changes in the same order; the reporting tool points at the copies, 8,000 ÷ 2 = 4,000 reads each, and the primary keeps the writes and the app's own reads.
**Cost.** Reports can be a little behind, which the ask allows; the app must not read its own fresh writes from a copy. Two more machines to pay for.
**Next.** Two copies are each 40 percent busy, and most report reads ask the same few questions.

### Step 3 · Cache the repeated reports

**Pressure.** Dashboards ask the same questions over and over: 8,000 reads a second, mostly repeats.
**Block.** B-cache-aside: look in a cache first; on a miss, read a copy and fill the cache. At an 80 percent hit rate the copies see 8,000 × 0.2 = 1,600 a second, 800 each; mean time = 0.8 × 1 ms + 0.2 × 8 ms = 2.4 ms.
**Cost.** One more part on the read path; if the cache is lost, the copies take all 8,000 again, which they can, at 40 percent each.
**Next.** Cached answers must not grow too old.

### Step 4 · Bound how old a report can be

**Pressure.** Reports may be a minute old, no more; entries with no lifetime would show yesterday's totals.
**Block.** B-eviction-ttl: each entry lives 60 s, with a few seconds of randomness so they do not all expire at once; 1,000 hot report keys cost at most 1,000 ÷ 60 = 16.7 refresh reads a second, however many people look.
**Cost.** A report can be up to 60 s old; a key read rarely is evicted and refilled, which is fine.
**Next.** At 9 a.m. everyone opens the same dashboard as its entry expires.

### Step 5 · One rebuild, not a thousand

**Pressure.** The morning dashboard is one key read 500 times a second; if its rebuild takes 2 s, 500 × 2 = 1,000 callers miss together and all hit the copies.
**Block.** B-stampede-guard: on a miss, the first caller takes a short-lived marker and rebuilds; the others get the old value for those 2 s; hot entries are renewed in the background just before they expire.
**Cost.** A crashed rebuilder must not hold the marker forever, so the marker expires; the old value is served a little past 60 s.
**Next.** Nothing more: writes at 300 a second fit one primary at about 3 percent, so no splitting of the table is needed.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| know what the reads are | B-record-store | Performance Insights on RDS or Aurora |
| reports off the primary | B-read-replica | RDS read replicas or Aurora Replicas, with a reader endpoint |
| repeated reports from memory | B-cache-aside | ElastiCache |
| reports at most a minute old | B-eviction-ttl | ElastiCache key lifetimes |
| no rush at expiry | B-stampede-guard | logic in the reporting service |

If one copy fails, the reader name sends all report misses to the other, 1,600 a second, well within one machine; if the cache fails too, one copy takes 8,000 and runs hot but writes on the primary are untouched.

## Alternatives not taken

- A bigger database machine: one change, no code at all, but reports and writes still share one line. It wins when growth is small and time is short.
- A separate reporting copy loaded nightly: no load on the primary, but reports a day old. It wins for monthly reports.
- Split the table across machines: scales writes, which are not the problem, at the highest risk. It wins when writes outgrow one machine.

## The six lenses, one line each

- Operational excellence: alarm on copy lag, cache hit rate and primary write latency.
- Security: the reporting tool's login can read the copies only, never the primary.
- Reliability: two copies and a cache in front; the primary is left to its writes.
- Performance efficiency: the primary falls from 83 percent to a few percent busy.
- Cost optimization: two copies and a small cache, against a much larger primary.
- Sustainability: 80 percent of report reads never touch a disk.

## Referee

Q04Queue checks that waits explode as a server nears full load, which is why writes slowed at 83 percent. D04SameOrder checks that copies applying the same operations in the same order end equal. The hit-rate sums are proposed: sums.
