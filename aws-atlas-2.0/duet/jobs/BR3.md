<!-- V2 · 2026-12-22 21:58 CST -->
# Job BR3: block referees for layer 3 (12 blocks)

**CLOSED on Tue 2026-12-22 at 21:59: the lead is writing these referees itself. Never start this seat.** The card stays as the lead's own spec.

ALLOW: referee/Bk*.java referee/INDEX-blocks.csv text/3-B-*.md

## Why

Four blocks have a referee (eviction and lifetime, consistent hashing, idempotent consumer, circuit breaker); the other 86 have none. A referee is a Java program that plays the block's Rule against a model built another way, so that a wrong Rule or a wrong number fails a check. This job writes the twelve other blocks of layer 3 (copies and indexes). `BkEvictionTtl` is already there: read it first, because several of these blocks use the same ideas.

Do not start before the refill on Tue 2026-12-22 at 13:00 CST (see `LEAD-ORDERS.md`).

## Read first

1. `duet/BLOCK-REFEREES.md`: how to write one, the same for every BR seat. Follow it exactly.
2. The four worked examples it names, in `referee/`.
3. For each block below, its page `text/3-B-<name>.md`: the Rule lines and "In numbers" are what the class must test. A number marked (page) below is quoted from the page; if it differs from the page, the page wins, and you say so in `/tmp/unsure.txt`.

## Do

One class per block, in this order. The "model" and the "must show" columns are a starting point: you may build a better model, but every number on the page must come out of it, and each class needs a broken variant or a second model so that a check can fail.

| block | class | model to build | what the program must show |
|---|---|---|---|
| B-cache-aside | `BkCacheAside` | A store, a cache in front of it, read-through-on-miss, delete-on-write; seeded reads and writes | After every operation of a long sequence the cache never holds a value that the store no longer holds, in the single-threaded model; with two actors, enumerating interleavings finds the known race (a reader fills after a writer's delete) in the variant that fills without a version check; mean time = hit × cache time + miss × store time (1.45 ms for the page's numbers); the store sees rate × (1 − hit rate) |
| B-stampede-guard | `BkStampedeGuard` | Many callers on one expired key; the four guards of the page (single flight, serve stale while refreshing, refresh early, spread expiry and remember "not found") | Callers that miss during a rebuild = rate × rebuild time = 5,000 × 0.2 = 1,000, and 1 rebuild with single flight (DR-119), in a tick run; serving stale never blocks and never serves anything older than lifetime plus the grace; refresh early renews once in the background; spread expiry keeps the busiest second under a bound you derive (compare with `BkEvictionTtl`); a remembered "not found" reaches the store once per its lifetime |
| B-read-replica | `BkReadReplica` | A primary and replicas with a copy lag, in ticks; seeded writes and reads | A read at a replica shows the primary as it was lag seconds ago, never older (bound exact in the tick model); a user reading their own write can miss it unless their reads go to the primary for a while (the broken variant); promoting a replica loses the writes not yet copied = rate × lag (250 for the page's numbers); read capacity grows with replicas and write capacity does not |
| B-edge-cache | `BkEdgeCache` | Cache locations with a response lifetime, an origin, and objects whose new versions get new names | The origin sees only the misses: 20,000 × (1 − 0.95) = 1,000 a second, in a seeded run; a stored response is served while fresh and never after its lifetime; with a new name per version no stale object is ever served, and with a fixed name it is served until the lifetime ends (the broken variant); round trip 2 × 16,000 ÷ 200,000 = 0.16 s (DR-114) |
| B-write-policy | `BkWritePolicy` | A cache and a store with write-through, write-back and write-around; seeded writes and a crash | Write-through: cache and store are equal after every write; write-back: a crash loses the dirty entries, at most rate × flush interval (the page's 500 × 5), and repeated writes to one key reach the store once per flush (count store writes); write-around: a write does not fill the cache; a read after each policy's write returns the last written value (except after a write-back crash) |
| B-session-state | `BkSessionState` | A session id in a cookie, a shared store with a sliding idle expiry, a fleet of stateless machines | Every request is one lookup; a session expires an idle timeout after its last use, not after its creation (seeded timeline); storage = 2,000,000 × 2 KB = 4 GB and 20,000 lookups a second (DR-118); availability in series 0.999 × 0.9999 = 0.9989 (DR-117) exactly; losing one machine of the fleet loses no session, and keeping the session in machine memory does (the broken variant) |
| B-prefix-index | `BkPrefixIndex` | A trie of seeded words with counts, a sorted list with binary search, and a brute-force scan | The trie answers every prefix of length 1 to 3 exactly as the scan does; node visits depend on the prefix length, not on the number of words (count them while the word list grows); the sorted list's range [p, p + next character) gives the same answer. The page says "none: cited": your class replaces that, so edit the Referee part accordingly |
| B-ranked-index | `BkRankedIndex` | A top-k min-heap, a sorted structure with rank and range queries, and a two-heap running median, each against sorting | Top k by heap equals the first k of a full sort on seeded streams (state the tie rule); the two-heap median equals the middle of the sorted prefix after every insert; rank and range answers equal a scan; the heap never holds more than k items. The page says "none: cited": your class replaces that |
| B-versioned-store | `BkVersionedStore` | A store that keeps every version under a rising number; an as-of read by binary search | The as-of read equals a linear scan at every version number of seeded histories; probes ≤ ⌈log₂ 50⌉ = 6 for 50 versions (count them); a write never changes an older version (a snapshot read before and after is identical); a delete is a new version (a tombstone), and an as-of read before it still sees the value |
| B-inverted-index | `BkInvertedIndex` | Posting lists of document ids per term; an AND query by merging sorted lists | The merged answer equals a scan over every document for seeded queries; the work grows with the list sizes, not with documents × terms (count steps); a term not in the index gives the empty answer; the page's chance figure (1 − 0.99⁵⁰ = 39.5 percent: read what it is for) as a closed form against a seeded simulation within mean ± 6 standard deviations |
| B-interval-index | `BkIntervalIndex` | Half-open intervals [s, e); an overlap test; an index sorted by start with a running maximum end; brute force | overlap(a, b) is s_a < e_b and s_b < e_a, equal to "some integer point lies in both" for every pair of a small exhaustive universe; touching intervals [1,3) and [3,5) do not overlap; the index returns exactly the brute-force answer for point and range queries on seeded sets. Do not touch placements (open question about DS-019) |
| B-random-choice | `BkRandomChoice` | Uniform choice with swap-remove, weighted choice by prefix sums and binary search, reservoir sampling | Uniform: each of n items drawn with frequency inside mean ± 6 standard deviations, and swap-remove keeps every other item; weighted: frequency proportional to weight within the same kind of bound; reservoir of 1: item i of n ends chosen with probability exactly 1 ÷ n, by rational arithmetic over every random choice for small n; a variant that replaces with probability 1 ÷ 2 is not uniform (the broken variant) |

## Index

Add one row per class to `referee/INDEX-blocks.csv`: `block-id,class,,`. Then run `python3 -I tools/awsatlas.py referee`: it compiles every class, runs the ones listed and writes `checks` and `status` back. Never type those two columns. Never touch `referee/INDEX.csv`.

## Do not

Do not change a Rule, a number, a Fact or a Story on a page: only its Referee part (see `duet/BLOCK-REFEREES.md`). If the program shows a page is wrong, or a block cannot be decided by code, say so in `/tmp/unsure.txt` as that file describes.

## Done when

Every block above has a passing class or a line in `/tmp/unsure.txt` that says why not; `python3 -I tools/awsatlas.py check` prints `CHECK PASSED`. Push a checkpoint after every three classes (`finish BR3`, then `start BR3` again). Write `/tmp/unsure.txt` and run `finish BR3`.
