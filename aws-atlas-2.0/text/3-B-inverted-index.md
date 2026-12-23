<!-- V6 · 2026-12-22 22:22 CST -->
# B-inverted-index · Inverted index

Layer 3 · level 4 · lenses: perf · keep or derive: KEEP

## The pressure

A search engine (DS-049) holds a billion documents of about 10 KB each: 10 TB of text. Reading all of it at 1 GB a second to answer one keyword query takes 10,000 seconds, and the user wanted an answer in under one. The record store (B-record-store) finds a document fast by its id, but a query names words, not ids.

## The block

**Picture.** The index at the back of a book. You look up "lease" and turn only to the pages listed, instead of reading the whole book.

**Rule.**
- for each word keep a posting list: the ids of the documents that contain it, sorted
- a query for two words reads two lists and walks them side by side, keeping ids found in both; the work is about the length of the lists, not the size of the collection
- the matches are scored and only the best k are kept, which is the ranked index (B-ranked-index)
- adding a document adds its id to the list of every distinct word it holds

**Cost.** Writes multiply: an email (DS-032) with 200 distinct words touches 200 lists. Most systems therefore gather new documents in a small fresh index and merge it into the big one later, so a new document shows up after a delay. Deletes are usually marks that a later merge cleans up.

**Breaks when.** A word is in most documents: its list is nearly as long as the collection, and a query on it is a scan again; such words are dropped or scored apart. It also breaks on the split: spread documents over 50 shards and every query must ask all 50 and wait for the slowest; spread by word and one popular word lands on one hot shard (D08).

**Unlocks.** Nothing stands on it in the tree yet. It is kept because DS-021, DS-032 and DS-049 need it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Turn the question around: instead of asking each document "do you hold this word?", ask each word once, when the document is written, and keep the answer. The cost moves from every read to every write.

**Fact** (AWS, dated). F462: Amazon OpenSearch Service advises keeping each shard between 10 and 30 GiB where search latency matters, and between 30 and 50 GiB for write-heavy workloads such as log analytics. Too many small shards can cause performance problems and out-of-memory errors, because every shard uses some CPU and memory. The guide's aim is to spread an index evenly across all the data nodes.

**Story** `[label: documented]` `[src: src-brin-page-1998]`. In 1998 Brin and Page described the Google prototype at Stanford: the indexer turned pages into word hits held in barrels, and a sorter regrouped each barrel by word id, turning the forward index into an inverted one (F606). A query fetched each word's list of documents and scanned for the documents holding them all (F607). It is one documented use, not the first inverted index.

## On AWS

Pointers only: Amazon OpenSearch Service (an inverted index split into shards; F462 gives its advice on shard size; look up its refresh and merge settings).

## In numbers

DR-128: chance that a search over 50 shards waits for a slow one = 100 × (1 − 0.99^50) = 39.5 percent, which is the price of splitting an inverted index by document.

More drills: DR-081, DR-082.

## Referee

Q07FanOut checks the formula for the tail of a fan-out against a seeded simulation (Q07): a query that must hear from every shard is slow as often as that formula says. BkInvertedIndex checks the walk over posting lists against a scan of every document. Starting from the rare list costs about 100 times less than reading whole lists. A new document shows up only after the next refresh; a merge that clears the delete marks brings deleted documents back; splitting by word makes one shard hot.
