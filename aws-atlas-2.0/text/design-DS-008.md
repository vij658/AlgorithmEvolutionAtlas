<!-- V3 · 2026-12-23 08:30 CST -->
# DS-008 · Search autocomplete

## The ask

Suggest popular completions while someone types, within a tenth of a second of each key. The figures are invented and each is worked out.

- 20,000 keystroke requests a second at the peak, each asking for the top 10 completions of what is typed so far.
- 2,000 finished searches a second feed the popularity counts, 172.8 million a day (2,000 × 86,400).
- 300 million prefixes, each with its top-10 list of about 200 bytes: 300,000,000 × 200 = 60 GB.
- 100 ms from key press to suggestions on screen, counting the network; suggestions may be an hour behind the world.

proposed: requests reaching the origin = 20000 × (1 − 0.95) = 1000 a second, if the edge answers 95 percent.

## Version 1: one machine

One server keeps every past search with its count. For each key press it scans for searches that start with the typed text, sorts them by count and returns ten. For a shop with ten thousand products it is fine. It breaks on the scan: one letter typed against 100 million searches matches millions of them, and sorting millions within 100 ms, 20,000 times a second, is out of reach.

## Then, one pressure at a time

### Step 1 · Answer from a ready list

**Pressure.** A one-letter prefix matches millions of searches, and the answer must come in a few milliseconds.
**Block.** B-prefix-index: keep the prefixes in sorted order, and store with each one its top-10 list, computed in advance. A key press is one lookup: about ⌈log 300,000,000 ÷ log 100⌉ = 5 page reads to find the prefix (a page holds about 100 prefixes, so each read narrows the search a hundredfold), and the list is right there.
**Cost.** Lists are only as fresh as the last rebuild. 60 GB of lists must be rebuilt as tastes change.
**Next.** The lists need counts, and the counts need a stream of searches.

### Step 2 · Count searches in windows

**Pressure.** 172.8 million finished searches a day must become popularity, and yesterday's news should fade.
**Block.** B-append-only-log and B-time-window: every finished search is appended to a log; a counting job reads it in tumbling windows of one hour and adds each window's counts into a score that weighs recent hours more. Every hour the top-10 lists of the prefixes that changed are rebuilt.
**Cost.** A search that becomes popular this minute shows up within the hour, not at once. A counting job that falls behind serves older lists, which is safe.
**Next.** 60 GB and 20,000 lookups a second outgrow one machine.

### Step 3 · Split the prefixes by range

**Pressure.** Suppose one node holds 20 GB and serves 5,000 lookups a second planned at 70 percent, 3,500: the lookups alone need ceil(20,000 ÷ 3,500) = 6 nodes.
**Block.** B-range-partition: cut the sorted prefixes into ranges, a to c, d to f and so on, each held by one node, so that a prefix and its longer forms live together and a rebuild touches one node.
**Cost.** Letters are not equally popular: the range holding "s" takes far more than the one holding "x". Busy ranges are split at a middle key, and the table of boundaries must be known to every server.
**Next.** Most key presses are short prefixes that everyone types.

### Step 4 · Keep the short prefixes in memory

**Pressure.** The first one or two letters of every search hit the same few nodes: there are only 36 one-character (26 letters and 10 digits) and 1,296 two-character prefixes, and they carry a large share of all lookups.
**Block.** B-cache-aside: every server keeps the lists for prefixes of up to three characters in its own memory with a lifetime of ten minutes, and reads the store only on a miss.
**Cost.** A short prefix's list can be ten minutes old on top of the hour. A cold server sends all its short prefixes to the store at once on start-up.
**Next.** The people typing are far from the servers.

### Step 5 · Answer near the person

**Pressure.** A person 8,000 km away pays about 80 ms there and back (Q02), most of the 100 ms budget, before any work is done.
**Block.** B-edge-cache: the answer for a prefix is the same for everyone in a language, so it is stored at edge locations with a lifetime of five minutes, keyed by prefix and language. At 95 percent hits, 1,000 requests a second reach the origin.
**Cost.** Personal suggestions, such as a person's own past searches, must not be stored at the edge; they are merged on the phone or page. A removed suggestion lives on for up to five minutes.
**Next.** Nothing more of our own: the ask has no spelling correction and no personal ranking, so no second index and no per-person store.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| one lookup per key press | B-prefix-index | ElastiCache or DynamoDB holding ready lists |
| popularity from real searches | B-append-only-log, B-time-window | Kinesis Data Streams and a counting job |
| 60 GB over several nodes | B-range-partition | nodes split by prefix range |
| short prefixes from memory | B-cache-aside | memory on each server |
| fast from anywhere | B-edge-cache | CloudFront |

When the counting job stops, nothing breaks: the lists simply stop changing and suggestions grow stale. The weak spot is a news event, which shows up only after the next hourly rebuild.

## Alternatives not taken

- Compute the top 10 at query time from a tree of characters: always fresh, but each short prefix walks millions of nodes. It wins for a catalogue of thousands.
- Hash partitioning of prefixes: even spread, but "app" and "appl" land on different nodes and a rebuild touches all of them. It wins when rebuilds are rare.
- Recount every day in a batch: simplest, but a day behind. It wins when tastes change slowly.

## The six lenses, one line each

- Operational excellence: alarm on the 99th percentile of time to suggestions and on the age of the newest rebuilt list.
- Security: filter offensive or private completions before a list is published, since lists are shown to everyone.
- Reliability: every layer can fail to an older list; suggestions go stale rather than missing.
- Performance efficiency: one lookup per key press, mostly served at the edge.
- Cost optimization: the edge carries 95 percent; the origin is sized for 1,000 a second, not 20,000.
- Sustainability: rebuild only prefixes whose counts changed.

## Referee

Q02Distance checks that a path of a given length costs at least a fixed time, which is why the edge step comes last and matters. Q03Little checks rate times time for the lookups in flight. The page-read count and the node count are proposed: sums.
