<!-- V29 · 2026-12-23 16:02 CST -->
# ORDERS: the board of the Gen AI track

Only the integrator (seat INT) changes this file. A0 (the skeleton) makes it. A seat is free when its status is `open`, every key in its needs is `done`, and it has no branch `duet-genai-<KEY>-*` on GitHub. The table is in order of priority: the Director starts free seats from the top.

Phases: 1 is the axioms (gate 1), 2 is layers 1 to 3 (gate 4, the release), 3 is the rest.

PHASE: 3
PARALLEL: 8
RELEASE: 1

## Seats

| key | what | needs | ALLOW | status |
|---|---|---|---|---|
| INT | the integrator | A0 | `ORDERS.md` `referee/INDEX.csv` `referee/INDEX-blocks.csv` | open |
| X1 | axioms of accounting | A0 | `text/0-A-*.md` `code/atlas/*.java` `referee/Ax*.java` `referee/INDEX.csv` `data/axioms.csv` `data/walk-rounds/X1-*` | done |
| X2 | axioms of language modelling | A0 | `text/0-A-*.md` `code/atlas/*.java` `referee/Ax*.java` `referee/INDEX.csv` `data/axioms.csv` `data/walk-rounds/X2-*` | done |
| X3 | axioms of scale and shaping | A0 | `text/0-A-*.md` `code/atlas/*.java` `referee/Ax*.java` `referee/INDEX.csv` `data/axioms.csv` `data/walk-rounds/X3-*` | done |
| S1 | sources, Facts and origin stories: axioms and layers 1 to 5 | A0 | `data/sources.csv` `data/facts.csv` | done |
| S2 | sources, Facts and origin stories: layers 6 to 10 | A0 | `data/sources.csv` `data/facts.csv` | done |
| M1 | the landscape map and the radar | S1 | `data/landscape.csv` `data/radar.csv` | done |
| E1 | the reading edition builder | A0 | `tools/genbuild*` `build/*` | running |
| L1a | blocks of layer 1: Text as numbers (lane 1a) | X1 X2 X3 | `text/1-*.md` `code/atlas/*.java` `data/walk-rounds/L1a-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| L1b | blocks of layer 1: Text as numbers (lane 1b) | X1 X2 X3 L1a | `text/1-*.md` `code/atlas/*.java` `data/walk-rounds/L1b-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| R1a | block referees of lane 1a | L1a | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/1-B-*.md` | done |
| R1b | block referees of lane 1b | L1b | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/1-B-*.md` | done |
| P1 | problems of layer 1: Text as numbers | L1a L1b | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P1-*` `text/problem-*.md` `text/design-*.md` | done |
| ED | rebuild the edition after each merged layer | E1 L1a | `build/*` | open |
| L2a | blocks of layer 2: Look back (lane 2a) | X1 X2 X3 L1a | `text/2-*.md` `code/atlas/*.java` `data/walk-rounds/L2a-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| L2b | blocks of layer 2: Look back (lane 2b) | X1 X2 X3 L1a L1b L2a | `text/2-*.md` `code/atlas/*.java` `data/walk-rounds/L2b-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| R2a | block referees of lane 2a | L2a | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/2-B-*.md` | done |
| R2b | block referees of lane 2b | L2b | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/2-B-*.md` | done |
| P2 | problems of layer 2: Look back | L2a L2b | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P2-*` `text/problem-*.md` `text/design-*.md` | done |
| L3a | blocks of layer 3: Train it (lane 3a) | X1 X2 X3 L1a L2b | `text/3-*.md` `code/atlas/*.java` `data/walk-rounds/L3a-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| L3b | blocks of layer 3: Train it (lane 3b) | X1 X2 X3 L2b L3a | `text/3-*.md` `code/atlas/*.java` `data/walk-rounds/L3b-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| R3a | block referees of lane 3a | L3a | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/3-B-*.md` | done |
| R3b | block referees of lane 3b | L3b | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/3-B-*.md` | done |
| P3 | problems of layer 3: Train it | L3a L3b | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P3-*` `text/problem-*.md` `text/design-*.md` | done |
| V1 | second reader of Facts | S1 | `duet/verify/V1-*` | done |
| V2 | second reader of Facts | S1 | `duet/verify/V2-*` | done |
| V5 | second reader of Facts | S1 S2 | `duet/verify/V5-*` | done |
| V6 | second reader of story lines | S1 S2 | `duet/verify/V6-*` | done |
| RD1 | newcomer reader, layers 1 to 3 | L1a L1b L2a L2b L3a L3b | `duet/verify/RD1-*` | done |
| A1 | number audit, layers 1 to 3 | R1a R1b R2a R2b R3a R3b | `duet/verify/A1-*` | open |
| L4a | blocks of layer 4: Shape it (lane 4a) | X1 X2 X3 L1a L1b L3a | `text/4-*.md` `code/atlas/*.java` `data/walk-rounds/L4a-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| L4b | blocks of layer 4: Shape it (lane 4b) | X1 X2 X3 L1b L4a | `text/4-*.md` `code/atlas/*.java` `data/walk-rounds/L4b-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| R4a | block referees of lane 4a | L4a | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/4-B-*.md` | done |
| R4b | block referees of lane 4b | L4b | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/4-B-*.md` | open |
| P4 | problems of layer 4: Shape it | L4a L4b | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P4-*` `text/problem-*.md` `text/design-*.md` | open |
| L5a | blocks of layer 5: Serve it (lane 5a) | X1 X2 X3 L1b L2a L2b | `text/5-*.md` `code/atlas/*.java` `data/walk-rounds/L5a-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| L5b | blocks of layer 5: Serve it (lane 5b) | X1 X2 X3 L5a | `text/5-*.md` `code/atlas/*.java` `data/walk-rounds/L5b-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| R5a | block referees of lane 5a | L5a | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/5-B-*.md` | done |
| R5b | block referees of lane 5b | L5b | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/5-B-*.md` | done |
| P5 | problems of layer 5: Serve it | L5a L5b | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P5-*` `text/problem-*.md` `text/design-*.md` | done |
| V3 | second reader of Facts | S2 | `duet/verify/V3-*` | done |
| V4 | second reader of Facts | S2 | `duet/verify/V4-*` | done |
| L6a | blocks of layer 6: Ground it (lane 6a) | X1 X2 X3 L1a L2b | `text/6-*.md` `code/atlas/*.java` `data/walk-rounds/L6a-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| L6b | blocks of layer 6: Ground it (lane 6b) | X1 X2 X3 L2b L4a L5b L6a | `text/6-*.md` `code/atlas/*.java` `data/walk-rounds/L6b-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| R6a | block referees of lane 6a | L6a | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/6-B-*.md` | done |
| R6b | block referees of lane 6b | L6b | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/6-B-*.md` | open |
| P6 | problems of layer 6: Ground it | L6a L6b | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P6-*` `text/problem-*.md` `text/design-*.md` | open |
| RD2 | newcomer reader, layers 4 to 6 | L4a L4b L5a L5b L6a L6b | `duet/verify/RD2-*` | open |
| A2 | number audit, layers 4 to 6 | R4a R4b R5a R5b R6a R6b | `duet/verify/A2-*` | open |
| L7a | blocks of layer 7: Act (lane 7a) | X1 X2 X3 L4a L5a L5b | `text/7-*.md` `code/atlas/*.java` `data/walk-rounds/L7a-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| L7b | blocks of layer 7: Act (lane 7b) | X1 X2 X3 L4a L6b L7a | `text/7-*.md` `code/atlas/*.java` `data/walk-rounds/L7b-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| R7a | block referees of lane 7a | L7a | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/7-B-*.md` | open |
| R7b | block referees of lane 7b | L7b | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/7-B-*.md` | open |
| P7 | problems of layer 7: Act | L7a L7b | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P7-*` `text/problem-*.md` `text/design-*.md` | open |
| L8a | blocks of layer 8: Judge and guard (lane 8a) | X1 X2 X3 L3a L4a L7a | `text/8-*.md` `code/atlas/*.java` `data/walk-rounds/L8a-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| L8b | blocks of layer 8: Judge and guard (lane 8b) | X1 X2 X3 L1b L3a L3b L6b L7a L8a | `text/8-*.md` `code/atlas/*.java` `data/walk-rounds/L8b-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| R8a | block referees of lane 8a | L8a | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/8-B-*.md` | open |
| R8b | block referees of lane 8b | L8b | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/8-B-*.md` | open |
| P8 | problems of layer 8: Judge and guard | L8a L8b | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P8-*` `text/problem-*.md` `text/design-*.md` | open |
| L9a | blocks of layer 9: Other modalities (lane 9a) | X1 X2 X3 L1a L2a L2b | `text/9-*.md` `code/atlas/*.java` `data/walk-rounds/L9a-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| L9b | blocks of layer 9: Other modalities (lane 9b) | X1 X2 X3 L2a L2b L6a L9a | `text/9-*.md` `code/atlas/*.java` `data/walk-rounds/L9b-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | done |
| R9a | block referees of lane 9a | L9a | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/9-B-*.md` | done |
| R9b | block referees of lane 9b | L9b | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/9-B-*.md` | running |
| P9 | problems of layer 9: Other modalities | L9a L9b | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P9-*` `text/problem-*.md` `text/design-*.md` | open |
| L10 | blocks of layer 10: Designs (lane 10) | X1 X2 X3 L4a L4b L5a L5b L6a L6b L8a L8b | `text/10-*.md` `code/atlas/*.java` `data/walk-rounds/L10-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| R10 | block referees of lane 10 | L10 | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/10-B-*.md` | open |
| P10 | problems of layer 10: Designs | L10 | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P10-*` `text/problem-*.md` `text/design-*.md` | open |
| RD3 | newcomer reader, layers 7 to 10 | L7a L7b L8a L8b L9a L9b L10 | `duet/verify/RD3-*` | open |
| A3 | number audit, layers 7 to 10 | R7a R7b R8a R8b R9a R9b R10 | `duet/verify/A3-*` | open |
| F1 | freshness of Facts | L1a | `data/facts.csv` `duet/verify/F1-*` | done |

## Needs fix

none

## Gate results

- 2026-12-23 15:22 CST · gate 1: PASS at fc2f7f1d. PHASE set to 2.
- 2026-12-23 16:02 CST · gate 4: PASS at f06e03ff (gate 2 and gate 3 pass for layers 1, 2 and 3; edition tests 4 of 4 on this line). PHASE 3, RELEASE 1. Before publishing: the committed file in build/ is older than the pages; rebuild it (seat ED, waits on E1) or run the build on this line.
