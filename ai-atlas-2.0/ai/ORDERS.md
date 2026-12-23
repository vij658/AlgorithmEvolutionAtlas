<!-- V10 · 2026-12-23 14:32 CST -->
# ORDERS: the board of the AI track

Only the integrator (seat INT) changes this file. A0 (the skeleton) is done. A seat is free when its status is `open`, every key in its needs is `done`, and it has no branch `duet-ai-<KEY>-*` on GitHub. The table is in order of priority: the Director starts free seats from the top.

Phases: 1 is the axioms (gate 1), 2 is layers 1 to 3 (gate 4, the release), 3 is the rest.

PHASE: 1
PARALLEL: 8
RELEASE: 0

## Seats

| key | what | needs | ALLOW | status |
|---|---|---|---|---|
| INT | the integrator | A0 | `ORDERS.md` `referee/INDEX.csv` `referee/INDEX-blocks.csv` | running |
| X1 | axioms of vectors, matrices and calculus | A0 | `text/0-A-*.md` `code/atlas/*.java` `referee/Ax*.java` `referee/INDEX.csv` `data/axioms.csv` `data/walk-rounds/X1-*` | done |
| X2 | axioms of probability, statistics and information | A0 | `text/0-A-*.md` `code/atlas/*.java` `referee/Ax*.java` `referee/INDEX.csv` `data/axioms.csv` `data/walk-rounds/X2-*` | done |
| X3 | axioms of learning and of the machine | A0 | `text/0-A-*.md` `code/atlas/*.java` `referee/Ax*.java` `referee/INDEX.csv` `data/axioms.csv` `data/walk-rounds/X3-*` | done |
| S1 | sources, Facts and origin stories, axioms and layers 1 to 5 | A0 | `data/sources.csv` `data/facts.csv` | running |
| S2 | sources, Facts and origin stories, layers 6 to 10 | A0 | `data/sources.csv` `data/facts.csv` | done |
| M1 | the curriculum map and the PREP list | S1 | `data/courses.csv` `PREP_*.md` | open |
| E1 | the reading edition builder | A0 | `tools/aibuild*` `build/*` | running |
| L1 | blocks of layer 1: One number to predict | X1 X2 X3 | `text/1-*.md` `code/atlas/*.java` `data/walk-rounds/L1-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| L2a | blocks of layer 2, lane a: Many features and many examples | X1 X2 X3 L1 | `text/2-*.md` `code/atlas/*.java` `data/walk-rounds/L2a-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| L2b | blocks of layer 2, lane b: Many features and many examples | X1 X2 X3 L1 | `text/2-*.md` `code/atlas/*.java` `data/walk-rounds/L2b-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| R1 | block referees of layer 1 | L1 | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/1-B-*.md` | open |
| P1 | problems of layer 1: One number to predict | L1 | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P1-*` `text/problem-*.md` `text/design-*.md` | open |
| L3a | blocks of layer 3, lane a: Bending the line | X1 X2 X3 L1 L2a | `text/3-*.md` `code/atlas/*.java` `data/walk-rounds/L3a-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| L3b | blocks of layer 3, lane b: Bending the line | X1 X2 X3 L1 L2a | `text/3-*.md` `code/atlas/*.java` `data/walk-rounds/L3b-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| L3c | blocks of layer 3, lane c: Bending the line | X1 X2 X3 L1 L2a | `text/3-*.md` `code/atlas/*.java` `data/walk-rounds/L3c-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| R2a | block referees of layer 2, lane a | L2a | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/2-B-*.md` | open |
| R2b | block referees of layer 2, lane b | L2b | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/2-B-*.md` | open |
| P2 | problems of layer 2: Many features and many examples | L2a L2b | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P2-*` `text/problem-*.md` `text/design-*.md` | open |
| ED | rebuild the edition after each merged layer | E1 L1 | `build/*` | open |
| R3a | block referees of layer 3, lane a | L3a | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/3-B-*.md` | open |
| R3b | block referees of layer 3, lane b | L3b | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/3-B-*.md` | open |
| R3c | block referees of layer 3, lane c | L3c | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/3-B-*.md` | open |
| P3 | problems of layer 3: Bending the line | L3a L3b L3c | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P3-*` `text/problem-*.md` `text/design-*.md` | open |
| RD1 | newcomer reader, layers 1 to 3 and the axiom pages | L1 L2a L2b L3a L3b L3c | `duet/verify/RD1-*` | open |
| A1 | number audit, layers 1 to 3 and the axiom pages | R1 R2a R2b R3a R3b R3c | `duet/verify/A1-*` | open |
| V1 | second reader of Facts | S1 S2 | `duet/verify/V1-*` | open |
| V2 | second reader of Facts | S1 S2 | `duet/verify/V2-*` | open |
| V5 | second reader of Facts | S1 S2 | `duet/verify/V5-*` | open |
| V6 | second reader of story lines | S1 S2 | `duet/verify/V6-*` | open |
| L4a | blocks of layer 4, lane a: Structure in data | X1 X2 X3 L2a L3b | `text/4-*.md` `code/atlas/*.java` `data/walk-rounds/L4a-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| L4b | blocks of layer 4, lane b: Structure in data | X1 X2 X3 L1 L2a L2b L3b | `text/4-*.md` `code/atlas/*.java` `data/walk-rounds/L4b-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| R4a | block referees of layer 4, lane a | L4a | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/4-B-*.md` | open |
| R4b | block referees of layer 4, lane b | L4b | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/4-B-*.md` | open |
| P4 | problems of layer 4: Structure in data | L4a L4b | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P4-*` `text/problem-*.md` `text/design-*.md` | open |
| L5a | blocks of layer 5, lane a: Uncertainty | X1 X2 X3 L2b | `text/5-*.md` `code/atlas/*.java` `data/walk-rounds/L5a-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| L5b | blocks of layer 5, lane b: Uncertainty | X1 X2 X3 L2a L2b L4b L5a | `text/5-*.md` `code/atlas/*.java` `data/walk-rounds/L5b-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| R5a | block referees of layer 5, lane a | L5a | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/5-B-*.md` | open |
| R5b | block referees of layer 5, lane b | L5b | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/5-B-*.md` | open |
| P5 | problems of layer 5: Uncertainty | L5a L5b | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P5-*` `text/problem-*.md` `text/design-*.md` | open |
| V3 | second reader of Facts | S1 S2 | `duet/verify/V3-*` | open |
| V4 | second reader of Facts | S1 S2 | `duet/verify/V4-*` | open |
| L6a | blocks of layer 6, lane a: Deciding | X1 X2 X3 L5a L5b | `text/6-*.md` `code/atlas/*.java` `data/walk-rounds/L6a-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| L6b | blocks of layer 6, lane b: Deciding | X1 X2 X3 L1 L2a L2b L3b L5a | `text/6-*.md` `code/atlas/*.java` `data/walk-rounds/L6b-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| R6a | block referees of layer 6, lane a | L6a | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/6-B-*.md` | open |
| R6b | block referees of layer 6, lane b | L6b | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/6-B-*.md` | open |
| P6 | problems of layer 6: Deciding | L6a L6b | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P6-*` `text/problem-*.md` `text/design-*.md` | open |
| RD2 | newcomer reader, layers 4 to 6 | L4a L4b L5a L5b L6a L6b | `duet/verify/RD2-*` | open |
| A2 | number audit, layers 4 to 6 | R4a R4b R5a R5b R6a R6b | `duet/verify/A2-*` | open |
| L7 | blocks of layer 7: Reasoning | X1 X2 X3 L6a | `text/7-*.md` `code/atlas/*.java` `data/walk-rounds/L7-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| R7 | block referees of layer 7 | L7 | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/7-B-*.md` | open |
| P7 | problems of layer 7: Reasoning | L7 | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P7-*` `text/problem-*.md` `text/design-*.md` | open |
| L8 | blocks of layer 8: Optimisation in depth | X1 X2 X3 L1 L2a L2b L3c | `text/8-*.md` `code/atlas/*.java` `data/walk-rounds/L8-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| R8 | block referees of layer 8 | L8 | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/8-B-*.md` | open |
| P8 | problems of layer 8: Optimisation in depth | L8 | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P8-*` `text/problem-*.md` `text/design-*.md` | open |
| L9 | blocks of layer 9: Language before the transformer | X1 X2 X3 L2b L4a L4b L5a L5b L6a | `text/9-*.md` `code/atlas/*.java` `data/walk-rounds/L9-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| R9 | block referees of layer 9 | L9 | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/9-B-*.md` | open |
| P9 | problems of layer 9: Language before the transformer | L9 | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P9-*` `text/problem-*.md` `text/design-*.md` | open |
| L10 | blocks of layer 10: Responsibility and practice | X1 X2 X3 L2a L2b L3b L5a L5b | `text/10-*.md` `code/atlas/*.java` `data/walk-rounds/L10-*` `data/blocks.csv` `data/placements.csv` `data/drills.csv` | open |
| R10 | block referees of layer 10 | L10 | `referee/Bk*.java` `referee/INDEX-blocks.csv` `text/10-B-*.md` | open |
| P10 | problems of layer 10: Responsibility and practice | L10 | `data/problems.csv` `data/drills.csv` `data/designs.csv` `data/placements.csv` `data/walk-rounds/P10-*` `text/problem-*.md` `text/design-*.md` | open |
| RD3 | newcomer reader, layers 7 to 10 | L7 L8 L9 L10 | `duet/verify/RD3-*` | open |
| A3 | number audit, layers 7 to 10 | R7 R8 R9 R10 | `duet/verify/A3-*` | open |

## Needs fix

- S1 (duet-ai-S1-20261223-1411): data/sources.csv: two branches wrote the row src-nesterov-1983 differently

## Gate results

none yet
