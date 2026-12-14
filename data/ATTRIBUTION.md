# Data attribution

`leetcode-problems.csv` holds facts about LeetCode problems: number, title, URL slug, level, premium flag, kind (algorithm, SQL, JavaScript, shell) and, for algorithm problems, the time, space and technique tags that the solution author published.

**Source:** https://github.com/kamyu104/LeetCode-Solutions at commit `59c79316b78700350de3f2099f42057a47fe653f` (2026-12-03).
**Licence:** MIT, Copyright (c) 2018 https://github.com/kamyu104/LeetCode-Solutions. The licence text is in `LICENSE-kamyu104.md` and covers the derived columns (time, space, tags).

LeetCode and the problem titles belong to LeetCode. This project is not affiliated with LeetCode. Problem statements, editorials and premium content are not included here and must not be added.

**Rebuild:** `python3 -I tools/extract_leetcode_index.py <clone of the upstream repo> data/leetcode-problems.csv`. The script corrects one upstream quirk (a misspelled level on five rows).

**Counts at this snapshot:** 4,129 problems: 3,735 algorithm, 323 SQL, 67 JavaScript/TypeScript, 4 shell; 810 are premium.

## Known upstream quirks

- **Levels can lag.** The level column is the upstream author's. LeetCode has re-rated some older problems since (for example, Merge Intervals is Hard in the table). Treat levels as rough; the study order does not depend on them.
- **Older titles.** Some rows keep a problem's earlier name. A handful of the most common were updated to today's names (15, 18, 167, 211, 518, 547); others remain. The link name still reaches the right problem.
- **Corrected rows.** Eleven rows where the title and the link disagreed were fixed by number in `tools/extract_leetcode_index.py`: titles for 559, 733, 2093 and 2931, and link names for 572, 663, 1569, 1833, 2522, 2837 and 3112.
- **Unresolved.** Rows 3896 and 3915 still have a title and a link that disagree. Check them before relying on either.
