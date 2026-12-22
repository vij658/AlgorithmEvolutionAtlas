<!-- V1 · 2026-12-21 20:03 CST -->
# B-edge-cache · Edge cache

Layer 3 · level 4 · lenses: perf, cost · keep or derive: KEEP

## The pressure

The site serves users 4,000 km from its Region. Each round trip costs at least 40 ms in fibre before any work is done, and a page needs several. The cache beside the store does not help: it is in the same far-away place. The copy has to move toward the reader.

## The block

**Picture.** Small kiosks in every town carrying copies of the newspaper printed in the capital. Readers buy from the kiosk; the kiosk goes back to the printer only for editions it does not have.

**Rule.**
- round-trip floor = distance in km ÷ 100 ms, so a kiosk 300 km away costs at least 3 ms instead of 40
- requests reaching the origin = rate × (1 − hit ratio at the edge)

**Cost.** Content is copied to many places, and taking it back is the hard part: an old version can stay at the edge until it expires or is invalidated. Personal or fast-changing answers gain little.

**Breaks when.** The content is personal, so every user misses; or an urgent change must vanish now and invalidation is slow. Test it by changing a page and timing how long the old copy is still served from several places.

**Unlocks.** No block stands on it yet; DS-001 stands on it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Distance costs time, and no software makes light faster, so the only fix is less distance. It is cache-aside again, run in many places, found through names that point each reader to a near copy.

**Fact** (AWS, dated). none yet.

**Story** `[label: unknown]`. We have not read a documented origin, so we do not claim one.

## On AWS

Pointers only: CloudFront (keeps copies of responses at edge locations and fetches misses from your origin).

## In numbers

DR-004: a round trip over 4,000 km costs at least 4,000 ÷ 100 = 40 ms; DR-018 gives the origin load left after the edge hit ratio.

## Referee

none: cited
