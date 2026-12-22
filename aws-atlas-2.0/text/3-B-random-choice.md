<!-- V2 · 2026-12-22 12:19 CST -->
# B-random-choice · Random choice

Layer 3 · level 4 · lenses: perf, rel · keep or derive: KEEP

## The pressure

A balancer sends 50,000 requests a second to 1,000 targets. Asking each target for its load costs 50,000 × 1,000 = 50,000,000 looks a second. A random pick costs one step, but targets come and go, and an array with a hole cannot be drawn from evenly. Weights differ: weight 4 should get four times the requests of weight 1. And random is not even: 1,000 requests at 1,000 targets leave about 37 in 100 of them with nothing.

## The block

**Picture.** A raffle drum: every ticket equally likely, a bigger share is several tickets, and a ticket drawn out is replaced by the last one, so there is no gap.

**Rule.**
- uniform pick from a changing set: an array of the items and a map from item to place; draw a place from 0 to n − 1 (LC-0380)
- remove in one step: copy the last item into the hole, fix the map, shorten the array; repeated values keep a set of places each (LC-0381)
- weighted pick: running totals of the weights; draw r below the total; binary search the first total above r, about log₂ n steps (LC-0528)
- stream of unknown length: hold one item; the i-th arrival replaces it with probability 1 ÷ i (LC-0382)
- ids to avoid: map each excluded id in the range onto an allowed id outside it (LC-0710)
- two looks: draw two targets, send to the less loaded (F464)

**Cost.** The array and map hold every item twice. A changed weight means rebuilding the totals: n steps, or about log₂ n with a counting tree (B-ranked-index). A plain pick ignores load.

**Breaks when.** Evenness is needed in the short run. Spreading 1,000 requests over 1,000 targets at random leaves 100 × e^(−1) = 36.8 percent of the targets idle (DR-170) while others get several. Two looks cut the fullest target's load from about ln n ÷ ln ln n to about ln ln n ÷ ln 2 (F464). It also breaks when one caller must reach the same target every time: that needs a hash of the caller's key (D08).

**Unlocks.** Nothing in the tree yet; kept for DS-004 and five LeetCode problems.

## Logic, Fact and Story

**Logic** (any cloud). Looking at everything is exact and slow, at nothing fast and uneven, at two almost as good as all. A weight only changes the length of an item's interval.

**Fact** (AWS, dated). F463: An Application Load Balancer target group uses one routing algorithm at a time: round robin (the default; requests go in order across healthy targets), least outstanding requests (each request goes to the target with the fewest in progress) or weighted random (requests go across healthy targets in random order). Weighted random cannot be used with slow start or sticky sessions.

**Story** `[label: documented]` `[src: src-abku-1999]`. In 1994 Azar, Broder, Karlin and Upfal studied n balls dropped into n bins. One random bin per ball leaves the fullest with about ln n ÷ ln ln n balls; the less full of two random bins cuts that to about ln ln n ÷ ln 2 plus a constant (F464). They proposed the same for load balancing: sample two resources, use the less loaded.

## On AWS

Pointers only: Elastic Load Balancing (look up what weighted random does with automatic target weights) and Amazon Route 53 (weighted records; look up how a weight becomes a share of answers).

## In numbers

proposed: looks a second = 50,000 × 1,000 = 50,000,000 for a scan, against 50,000 × 10 = 500,000 steps for a weighted pick (10 = ⌈log₂ 1,000⌉). DR-170: idle share = 100 × e^(−1) = 36.79 percent. DR-171: log₂ 1,000 = 9.97, so 10 steps.

## Referee

BkRandomChoice: of 1,000 targets, 36.8 percent stay idle after 1,000 requests with one look, 23.8 with two; the fullest holds 5.5 requests, or 3.0 with two looks, above the formulas' 3.6 and 2.8. Array trick, weighted pick (9 or 10 steps) and stream sample draw evenly. D08Hashing checks that keys spread evenly (D08).
