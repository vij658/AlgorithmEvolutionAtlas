# Data attribution

`leetcode-problems.csv` holds facts about LeetCode problems: number, title, URL slug, level, premium flag, kind (algorithm, SQL, JavaScript, shell) and, for algorithm problems, the time, space and technique tags that the solution author published.

**Source:** https://github.com/kamyu104/LeetCode-Solutions at commit `59c79316b78700350de3f2099f42057a47fe653f` (2026-12-03).
**Licence:** MIT, Copyright (c) 2018 https://github.com/kamyu104/LeetCode-Solutions. The licence text is in `LICENSE-kamyu104.md` and covers the derived columns (time, space, tags).

LeetCode and the problem titles belong to LeetCode. This project is not affiliated with LeetCode. Problem statements, editorials and premium content are not included here and must not be added.

**Rebuild:** `python3 -I tools/extract_leetcode_index.py <clone of the upstream repo> data/leetcode-problems.csv`. The script corrects one upstream quirk (a misspelled level on five rows).

**Counts at this snapshot:** 4,129 problems: 3,735 algorithm, 323 SQL, 67 JavaScript/TypeScript, 4 shell; 846 are premium here (810 carry the upstream lock; 36 more were set by hand, see below).

## Known upstream quirks

- **Locks missing.** The upstream table leaves the lock off some problems that LeetCode shows as locked. 36 were found on 2026-12-19: four by the lead, and 32 that a Duet session named from memory (`layers/lock-suspects.csv`). Each was checked by looking at its LeetCode page, one page each, and all 36 are set to premium in `LOCK_FIX` of the extractor. The memory audit covered only the coded problems, and only those up to number 1300 in any depth, so there may be more: read the premium flag as "at least these". A premium problem gets its number and title only in this project.
- **Levels can lag.** The level column is the upstream author's. LeetCode has re-rated some older problems since (for example, Merge Intervals is Hard in the table). Treat levels as rough; the study order does not depend on them.
- **Older titles.** Some rows keep a problem's earlier name. A handful of the most common were updated to today's names (15, 18, 167, 211, 518, 547); others remain. Two plain typos upstream (306, 1888) are corrected the same way. The link name still reaches the right problem.
- **Corrected rows.** Eleven rows where the title and the link disagreed were fixed by number in `tools/extract_leetcode_index.py`: titles for 559, 733, 2093 and 2931, and link names for 572, 663, 1569, 1833, 2522, 2837 and 3112.
- **Unresolved.** Rows 3896 and 3915 still have a title and a link that disagree. Check them before relying on either.
