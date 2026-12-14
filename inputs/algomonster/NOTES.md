# AlgoMonster flowchart: link only

https://algo.monster/flowchart

We do not copy this page. It is another person's work, and a copy would not help: its weak point is exactly what Atlas 2.0 is built to fix.

**What it is** (our own description, read 2026-12-13): a decision tree of 47 yes/no questions and 44 leaf boxes that reach about 31 distinct techniques. Several techniques are the answer of many branches (dynamic programming six times, two pointers four times). It has no order and no prerequisites, and some questions lean on remembering input sizes ("small constraints?", "is brute force enough?", "need O(1) memory?").

**How Atlas 2.0 uses it**

- As a check, not a source. When an idea file gets its recognition cues, compare against the flowchart's branches and note any technique we have no idea file for.
- Cues are written in our own words from each idea's `need` and `wall`.
- Size hints are derived from the cost wall, not memorized. A method that takes n² steps dies near n = 100,000 (10¹⁰ steps), so a large n rules it out. A learner who knows the wall can rebuild the table.
- Never paste the page's text, labels or structure into this repository.
