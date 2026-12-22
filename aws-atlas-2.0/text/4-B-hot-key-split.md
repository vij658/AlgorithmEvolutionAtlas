<!-- V1 · 2026-12-21 20:04 CST -->
# B-hot-key-split · Hot key spreading

Layer 4 · level 4 · lenses: perf · keep or derive: KEEP

## The pressure

Real traffic is skewed. In the D08Hashing run, one million requests drawn over 100,000 keys with a Zipf-like mix gave the top key about 13 percent of everything. At 12,000 requests a second that one key wants about 1,600 a second from a store rated at 1,000, and no number of extra stores changes it, because a hash keeps one key in one bucket.

## The block

**Picture.** One celebrity's counter written as k smaller counters, "star#0" to "star#k−1". Each write picks one at random; a read asks all k and adds them up.

**Rule.**
- splits k = ⌈hot key rate ÷ (store capacity × safe utilisation)⌉
- each split takes the hot rate ÷ k
- a read now waits for k calls

**Cost.** Reads multiply by k and inherit the fan-out tail: with k of 10 and each call slow 1 time in 100, about 9.6 percent of reads are slow. Code must know which keys are split, and anything that is not a sum (a latest value, a uniqueness rule) is hard to merge.

**Breaks when.** The merge is serial work (Q08): if every read must gather all k splits and combine them in one place, that combine step caps the gain. It also breaks when the hot key moves: a split chosen for yesterday's celebrity does nothing for today's.

**Unlocks.** Design DS-053.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A hash spreads distinct keys. Spreading one key means making it many keys on purpose, and paying for that on every read.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have no read source on who first split hot keys this way.

## On AWS

Pointers only: the block row names no service. Look for write sharding with a suffix in DynamoDB design guidance.

## In numbers

proposed: hot=1600; cap=1000; util=0.7; ceil(hot/(cap*util)) = 3 splits.

## Referee

none: cited until the R1 branch is folded. Its class D08Hashing shows that the hottest bucket holds the whole hot key for two different hash functions, however many buckets there are.
