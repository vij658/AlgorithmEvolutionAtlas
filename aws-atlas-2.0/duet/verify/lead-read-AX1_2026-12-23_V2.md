<!-- V2 · 2026-12-23 09:24 CST -->
# Lead read of the axiom pages: axioms Q01 to M08 (24 axiom pages, their code and Facts)

This is the lead's own newcomer read of the 24 axiom pages (data/axiom-pages.csv and data/axioms.csv), the 18 axiom code files and the Facts shown under each axiom. It is NOT an independent read: the lead wrote these pages, so any Duet reader report that arrives is a second opinion and only its report file may be folded. The reader is a newcomer who has met nothing else: every letter and sign must be said in plain words on the line where it is used, every figure must be worked out or labelled, and the math line, the statement, the breaks-when line, the story and the code must agree. Every worked figure and code comment was recomputed. Pages marked ok have nothing to change; small means a wording gap that one clause closes; no page is big.

Twelve of the 24 axiom pages need nothing, and every figure on all 24 holds: 86,400 seconds in a day; 10,000,000 users times 20 actions over 86,400 is 2,315 a second (the code comment gives the whole-number 2,314 and says so); 4,000 km in fibre is at least 40 ms; 2,000 a second times 0.2 s is 400 inside at once; 20 ms, 100 ms and 1 s at 50, 90 and 99 arrivals against a service rate of 100; three parts of 0.999 give 0.997, about 26 hours a year; two copies of 0.99 give 0.9999; 100 calls at 1 percent give 63.4 percent slow; 6.9, 16.8 and a ceiling of 20 at a serial share of 0.05; 10,000 parts at 0.0001 expect 1 failure and leave 37 percent that none fails; 6 over 5 for the quorum; 4 against 5 for the order example. Each code file matches its math line.

One gap ran through the set: the math line. Ten lines (Q03 to Q08, D01, D03, D05, D07) use letters that nothing on the line explains; the statement below each says it in words but never ties a letter to a word, so a newcomer must guess the match. Each now has one segment that says what the letters mean. D04 wrote f(1, 2) without saying what 1 and 2 are or what f does, and its example (double the state, then add the operation: 4 against 5) sat only in the code box; it is now on the line. M01 used the sign for contains and now says it in words.

The Fact boxes under an axiom are the Facts of the blocks that stand on it (the axiom column of the Facts table), so a Lambda concurrency Fact and a DynamoDB condition Fact sit under D04 with no hint why. The edition now says so in one line before the first Fact box. No Fact was moved, added or lost.

Left alone on purpose: the statement of Q02 writes the distance as D where the math line writes d (the line says d is the one-way distance, so nothing is lost). The story of Q08 was labelled folklore with no source when this read was made, because a story labelled documented needs a source row that was read. The lead then read Amdahl's 1967 paper in two course copies and rewrote the story to what the paper says: about 40 percent of the instructions in production runs were housekeeping that looked sequential, so parallel effort is wasted unless sequential speed rises by nearly as much; the paper has no formula. The story is now labelled documented, with a new source row. No Fact claim, code file or referee class changed, so the referee was not needed (this is version 2 of the report; version 1 was written before the Q08 story was checked).

Verdicts, in reading order (axiom | verdict | version of axiom-pages.csv that was read):

Q01 | ok | V7
Q02 | ok | V7
Q03 | small | V7
Q04 | small | V7
Q05 | small | V7
Q06 | small | V7
Q07 | small | V7
Q08 | small | V7
D01 | small | V7
D02 | ok | V7
D03 | small | V7
D04 | small | V7
D05 | small | V7
D06 | ok | V7
D07 | small | V7
D08 | ok | V7
M01 | small | V7
M02 | ok | V7
M03 | ok | V7
M04 | ok | V7
M05 | ok | V7
M06 | ok | V7
M07 | ok | V7
M08 | ok | V7

| axiom | kind | where | quote | why a newcomer stops | what was done |
|---|---|---|---|---|---|
| Q03 | TERM | Math | "L = λ × W" | L, λ and W are not said in plain words on the math line; the statement below describes them in words but never ties a letter to a word. | Said L is the average number inside, λ the average arrivals a second and W the average seconds each one stays. |
| Q04 | TERM | Math | "W = 1 ÷ (μ − λ)" | W, μ and λ are not said in plain words on the math line. | Said W is the mean time in the system, μ the service rate and λ the arrival rate. |
| Q05 | TERM | Math | "A = a₁ × a₂ × … × aₙ" | A and a₁ to aₙ are not said in plain words on the math line. | Said a is the share of time one part is up and A the share of time all of them are up. |
| Q06 | TERM | Math | "U = u₁ × u₂ × … × uₙ and A = 1 − U" | u, U and A are not said in plain words on the math line. | Said u is the share of time one copy is down, U the share of time all are down and A the share of time at least one is up. |
| Q07 | TERM | Math | "P(slow) = 1 − (1 − p)ⁿ" | P(slow), p and n are not said in plain words on the math line. | Said P(slow) is the chance the whole request is slow, p the chance one call is slow and n the number of calls. |
| Q08 | TERM | Math | "speed-up = 1 ÷ (s + (1 − s) ÷ w)" | s and w are not said in plain words on the math line. | Said s is the share of the work that cannot be split and w the number of workers. |
| D01 | TERM | Math | "expected failures = n × p" | n and p are used on the math line before they are said in plain words; only the values are given. | Said n is the number of parts and p the chance that one part fails in the period. |
| D03 | TERM | Math | "a → b if a came earlier on one machine" | a and b are not said to be events, and the arrow and C(a) are not read aloud. | Said a and b are events, read the arrow as happened before, and said what C(a) is. |
| D04 | VAGUE | Math | "f(1, 2) ≠ f(2, 1) unless the operations commute" | f(1, 2) does not say what 1 and 2 are or what f does; the example sits only in the code box. | Wrote f(op1, op2) and put the example on the line: from 0, double the state then add the operation, f(1, 2) = 4 but f(2, 1) = 5, as in the code. |
| D05 | TERM | Math | "r + w > n ⇒ every read set meets every write set" | n, w and r are not said in plain words on the math line. | Said n copies, a write goes to w of them, a read asks r of them. |
| D07 | TERM | Math | "effect(op, op) = effect(op)" | effect(op, op) is not said in plain words on the math line. | Said a second run changes nothing more than the first. |
| M01 | TERM | Math | "Region ⊃ several Availability Zones" | The sign for contains is not read in plain words. | Said a Region contains several Availability Zones. |
| all axioms with Facts | FLOW | Facts | "In Lambda, concurrency means requests in flight at the same moment" | Under D04 stand Facts about Lambda and DynamoDB with no hint why: the Facts under an axiom are those of the blocks that stand on it. | The edition now says before the first Fact box that they are Facts behind the axiom and the blocks that stand on it (builder V18). |
| Q08 | SOURCE | Story | "Gene Amdahl argued in 1967 that the part of a job" | The story is labelled folklore with no source, so a reader cannot check it. | Read the paper in two course copies, rewrote the story to what it says, labelled it documented and added the source row. |
