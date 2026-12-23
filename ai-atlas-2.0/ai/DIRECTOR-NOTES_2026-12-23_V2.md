<!-- V2 · 2026-12-23 15:55 CST -->
# Director notes, AI track: restart from here

- **Line:** `duet-ai-line` holds every finished seat up to 15:54. `check` passes, 49 referee classes pass, the edition tests pass. Layers 1 to 3 and lane 5a have all their pages; layers 1 and 2 are refereed; layer 3 is not yet.
- **Running:** R3a (this Director's helper), ED (Duet).
- **Next:** free seats in table order, unless Duet has a branch for them. Claim a seat by pushing an empty `start KEY: running` commit, then mark it `running` on the board.
- **Then one fix pass** (lead, 15:15): cut each of the 36 partly supported Facts back to what its second reader found, reopening the source where needed; add the Facts L1 and L2a asked for, only from an opened page; give each Story with no source an opened one or its true label; one report with Fact id, change and page opened.
- **Every 10 minutes:** read LEAD-ORDERS; merge only while no helper is working in the clone; push after every merge or decision.
