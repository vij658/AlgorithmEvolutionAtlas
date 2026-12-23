<!-- V5 · 2026-12-22 22:37 CST -->
# B-prefix-index · Prefix index

Layer 3 · level 3 · lenses: perf · keep or derive: KEEP

## The pressure

A search box offers names as the user types. With 10,000,000 names in a record store (B-record-store) keyed by a hash, the only way to find every name that starts with "sam" is to read all 10,000,000. A file listing has the same need: every key under one folder path, and nothing else.

## The block

**Picture.** A paper dictionary. Words that begin alike sit together, so you open near "sa", walk to "sam", and read straight down until the words stop starting with "sam".

**Rule.**
- keep the keys in sorted order, or in a tree with one branch per character (LC-0208)
- a prefix query is a range: from the prefix itself up to the first key that no longer starts with it
- finding where the range begins costs a few page reads: ⌈log(n) ÷ log(f)⌉ = 4 for n = 100,000,000 keys and f = 100 per page
- a folder path is a prefix: "photos/2026/" finds every file under that folder (LC-0588, LC-1166)

**Cost.** Writes must keep the order, so each insert costs more than a hash put. A tree of characters can use a lot of memory for sparse keys.

**Breaks when.** The prefix is too short. One letter typed against 10,000,000 names matches about 10,000,000 ÷ 26 = 384,615 if first letters were even, so the query must stop after the top k (LC-0642). It also breaks when every new key shares one prefix, such as today's date, and all writes pile onto one part of the store.

**Unlocks.** Nothing stands on it in the tree yet; LC-0208, LC-0211, LC-0588, LC-0642 and LC-1166 stand on it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A hash spreads similar keys apart on purpose; sorted order keeps them together. A prefix query needs the second.

**Fact** (AWS, dated). F452: In S3 a prefix is a string at the start of an object key, of any length up to the 1,024-byte key limit. Prefixes organise keys the way directories do, but the guide says they are not directories. A listing by prefix returns only the keys that begin with it, and a delimiter such as a slash rolls up keys that share a further common prefix into one summary entry.

**Story** `[label: documented]` `[src: src-rfc1519-1993]`. The Internet met the same need in 1993. Routing tables were growing beyond what software, hardware and people could manage, and RFC 1519 answered by giving addresses meaning through a shared prefix: a provider holds a block, its customers take addresses from inside it, and one route covers them all, with routers picking the longest match (F991, F992).

## On AWS

Pointers only: Amazon S3 (a listing can ask for keys that begin with a prefix, and "folders" are only prefixes) and Amazon DynamoDB (a query can ask for sort keys that begin with a value inside one partition).

## In numbers

DR-102: page reads = ⌈log(n) ÷ log(f)⌉ = ⌈log 100,000,000 ÷ log 100⌉ = 4 to reach the start of the range.

More drills: DR-059, DR-060.

## Referee

BkPrefixIndex checks the sorted walk, the range up to the next prefix and a character tree against a full scan. Stopping after 10 keys reads 4 pages; the whole range of a hot first letter reads about 2,600. At 100,000,000 keys full pages give the 4, half-full pages give 5. A folder prefix needs its closing slash.
