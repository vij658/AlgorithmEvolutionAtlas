<!-- V8 · 2026-12-23 00:16 CST -->
# B-record-store · Record store on one machine

Layer 1 · level 2 · lenses: perf · keep or derive: KEEP

## The pressure

Programs ask for one record by its key: user 4217, order 99120. A disk holds the data, but scanning it for one record costs time in proportion to everything stored. With 100,000,000 records that is up to 100,000,000 looks for a single answer. An index turns the search into a handful of reads.

## The block

**Picture.** A phone book against a pile of loose papers. In the book you open near the middle, see whether the name comes before or after, and halve the search. A wide book needs few page turns.

**Rule.**
- a scan reads up to n records
- an ordered index with f entries per page reads about log base f of n pages: with n = 100,000,000 and f = 100 that is 4
- a hash index finds a key in one step but keeps no order, so it cannot answer "all keys between a and b"
- one machine and one copy are one failure domain

**Cost.** Every index makes reads quicker and writes slower, because a write must update the index too, and it takes space. A table with five indexes does six writes for one insert.

**Breaks when.** One key gets a large share of the traffic: the index finds it quickly, but every request still lands on the same page of the same disk of the same machine. The other break is growth past one machine.

**Unlocks.** B-hash-partition and B-range-partition split the records across machines when one is not enough, and B-read-replica adds copies. B-cache-aside keeps the hot records in memory in front of it, and B-outbox writes a record and the message about it in one transaction. B-secondary-index on layer 4 is a second index over the same records, reached through the partitions.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Finding a record by key is a search problem, and a search that halves the candidates each step beats a scan by a factor that grows with the data. Hashing a key to a bucket also spreads keys evenly on average and cannot spread one hot key.

**Fact** (AWS, dated). F458: In DynamoDB an item can be at most 400 KB, counting attribute names and values. A partition key value can be 1 to 2,048 bytes and a sort key value 1 to 1,024 bytes, and attributes may nest up to 32 levels. One Query or Scan call returns at most 1 MB, and the caller continues from LastEvaluatedKey. BatchGetItem takes up to 100 items and BatchWriteItem up to 25 put or delete requests per call, each within 16 MB.

**Story** `[label: documented]` `[src: src-codd-1970]`. In June 1970, at IBM Research in San Jose, Codd argued that programs should not depend on how data is stored: record order, indexes and access paths could change and break them. He proposed relations instead, to give data independence (F505). That paper is about the interface, not the keyed index this block is built on; we have not read where the index itself came from.

## On AWS

Pointers only: Amazon RDS (a relational database run for you, on a machine you choose), DynamoDB (a key-value and document store that you address by key; its machines are not visible to you), and the engine documentation for how each one indexes.

## In numbers

DR-102: reads = ⌈log(n) ÷ log(f)⌉, with n = 100,000,000 and f = 100, gives 4 page reads in place of up to 100,000,000 record looks; the checker recomputes it.

## Referee

Q01Units counts one seeded event log three ways (per-second buckets, per-hour buckets, size times count) and checks that the totals agree exactly (Q01). D08Hashing sends a million keys to buckets with two hash functions, evenly and with a skewed mix, and checks that hashing spreads keys but not one hot key (D08). BkRecordStore builds paged indexes and checks every lookup reads the formula's page count, 4 for 100,000,000 records; 1,000 neighbouring keys sit in 12 or 13 pages but spread over the whole hash table.
