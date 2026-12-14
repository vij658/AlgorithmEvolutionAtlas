# Job 0: probe

Run on 2026-12-14 by a Claude Duet task, on branch `atlas-2-0` at commit a36fd49.

## What worked

| Step | Result |
|---|---|
| Reading files | worked |
| Running python | worked (python 3.13.18) |
| Writing a file | worked |
| Creating a branch | worked |
| Committing | worked |
| Pushing the branch | worked |

Note: `atlas-2-0` was not on GitHub when the job first started (`fatal: Remote branch atlas-2-0 not found in upstream origin`). On Sankar's go-ahead, the same task created it from `main` with the files of Atlas-2.0-public-safe-tree (2).zip added on top (51 files added, nothing on `main` changed or removed) and pushed it. That push is what the "pushing" row first rests on; this branch's own push is confirmed in the task's report.

## Outputs

1. `python3 -I tools/test_atlas.py` (last line)

```
54 of 54 passed
```

2. `python3 -I tools/atlas.py gate --all` (last line)

```
1000 ideas, 1316 links, 2 cards (0 stale), 0 error(s)
```

3. `python3 -I tools/atlas.py pack I-A0009` (first line)

```
PACK I-A0009 hash 59707f74cda8 about 566 tokens
```

4. `python3 -I tools/atlas.py next card -n 2`

```
2 idea(s) ready for a card (parents already have cards; --any ignores that)
I-A0001  Opposite-end two pointers  (level 0; category 1 > Two Pointers & Sliding Window)
I-A0149  Next greater element  (level 0; category 4 > Stack Patterns)
```

## Against the expected results

- Every test passes: yes (54 of 54).
- Gate prints "0 error(s)": yes. It also printed one warning: `crosswalk-a1000-lc.csv: 1 target(s) reached from more than one item: D01 460 <- A1000-0653, A1000-0902`.
- Pack line for I-A0009 reads `hash 59707f74cda8`: yes, about 566 tokens.
- `next card` lists I-A0001 and I-A0149: yes.

## What could not be done

Nothing in the job itself. No data file was changed. No permission was asked at any step of the job; the only question was whether to push the zip's tree as `atlas-2-0`, which Sankar answered before the job ran.
