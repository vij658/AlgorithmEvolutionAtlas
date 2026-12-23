<!-- V1 · 2026-12-23 14:59 CST -->
# F1 freshness report, run 1 (2026-12-23)

Line read: `origin/duet-genai-line` at a04004f (after the S1 and S2 merges), `data/facts.csv` version V5 of 2026-12-23 14:57 CST.

## Result

No Fact is due. Nothing was rechecked and no row of `data/facts.csv` was changed, because the card forbids refreshing a date without reading the source and no row needed it.

| measure | count |
|---|---|
| Fact rows | 224 |
| status ok | 224 |
| status unverified | 0 |
| recheck date passed | 0 |
| recheck within 14 days (by 2027-01-06) | 0 |

Every row has `as_of` 2026-12-23 and `recheck` 2027-02-19 (58 days out, inside the 60-day limit). `status` agrees: "due within 14 days: none".

## When the next run is useful

All 224 rows fall due together on 2027-02-19, so a weekly run finds nothing until the 14-day window opens on 2027-02-05. The first run that has real work is the one on or after 2027-02-05; it should recheck all 224 rows, papers first (their claims rarely change), then the volatile Facts (model names, sizes, prices, limits, versions), which are the ones likely to move. Facts added by later seats with later dates will need their own run when their windows open.

## Doubts

none
