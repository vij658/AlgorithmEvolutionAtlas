<!-- V6 · 2026-12-23 00:39 CST -->
# B-content-dedup · Content-addressed storage

Layer 1 · level 2 · lenses: cost, perf · keep or derive: KEEP

## The pressure

A file sync service (DS-010) has a million users, and each of them keeps the same 500 MB installer in a synced folder. Object storage (B-object-storage) names each object by where it lives, so it stores the installer a million times: 500 TB of bytes that are all the same.

## The block

**Picture.** A library that shelves each page by a fingerprint of its words. If a new page's fingerprint is already shelved, you leave a pointer instead of a second copy.

**Rule.**
- cut a file into chunks and name each chunk by a hash of its bytes: name = H(bytes)
- before storing, ask whether that name exists; if it does, store only a pointer
- a file becomes a list of chunk names, so two files that share chunks share storage
- the same bytes always give the same name, and a good hash spreads names evenly over the store (D08)
- LC-0609 is the small version: group files by content

**Cost.** Every write is hashed first, which costs CPU. A delete can no longer simply remove bytes, because other files may point to them: each chunk needs a count of its users, or a sweep that finds chunks nobody points to. The name also tells whoever can ask "do you have this?" that the bytes exist somewhere.

**Breaks when.** Chunk edges are fixed offsets: insert one byte at the start of a file and every later chunk shifts, so nothing matches any more; chunk edges must follow the content, not the position. It also breaks when each user encrypts with their own key, because equal files then have different bytes. A collision is not the risk: with a 256-bit hash and a million million chunks, the chance that any two differ but share a name is about 4 × 10^-52 percent.

**Unlocks.** Nothing stands on it in the tree yet. It is kept because LC-0609, DS-010 and DS-011 need it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). If the name is computed from the bytes, equal bytes cannot get two names, so "store once" needs no search and no coordination between writers: they agree without talking.

**Fact** (AWS, dated). F459: Data Deduplication in Amazon FSx for Windows File Server finds duplicated portions of a dataset and stores each only once; compression is on by default afterwards. It runs as a background process that keeps scanning and optimizing the file system, transparent to users. The guide reports typical savings of 50 to 60 percent for general file shares, 30 to 50 percent for user documents and 70 to 80 percent for software development data, and warns that the jobs use file server resources.

**Story** `[label: documented]` `[src: src-venti-2002, src-lbfs-2001, src-progit-objects]`. In 2002 Venti, from Bell Labs, named each archived block by its SHA-1 fingerprint, so a block stored twice took no extra space (F600). In 2001 LBFS indexed file chunks by hash at both ends and never sent a chunk the other side already held (F603). Git keys each object by a hash of its content (F605).

## On AWS

Pointers only: Amazon S3 (an object key can be the hash of the object; look up the checksums it can compute on upload) and Amazon DynamoDB (one place to keep the count of users per chunk). Amazon FSx for Windows File Server (F459) reaches a similar saving another way: a background job removes duplicate portions after the files are written, with no content names.

## In numbers

proposed: storage saved = 100 × (1 − 1 / copies), with copies = 1,000,000 identical files, gives 99.9999 percent.

More drills: DR-079, DR-080.

## Referee

D08Hashing checks that a hash spreads keys almost evenly over buckets and that one hot key stays in one bucket (D08). BkContentDedup builds a chunk store and checks exact rebuilds, shared storage, counted deletes, content-defined against fixed chunk edges, a weak one-byte hash, the savings formula and the collision odds.
