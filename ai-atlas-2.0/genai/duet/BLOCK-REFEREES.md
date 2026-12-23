<!-- V1 · 2026-12-23 14:31 CST -->
# Referees: how to write one

For the R seats (`referee/Bk<Name>.java`, one per block) and the X seats (`referee/Ax<Name>.java`, one per axiom). Adapted from `aws-atlas-2.0/duet/BLOCK-REFEREES.md`; the model classes named there (`aws-atlas-2.0/referee/`) show the shapes: copy a shape, not the sentences.

## What a referee is

The code is the referee. A page states a Rule in plain words and gives numbers. A referee is one small Java program that plays that Rule against a model built a different way, so that a wrong Rule or a wrong number shows up as a failing check. The numbers on the page must come out of the program, and a Rule line that can be false must have a check that would fail if it were.

## The class

1. File `referee/Bk<Name>.java` or `referee/Ax<Name>.java`; `<Name>` is the slug in UpperCamelCase. Default package, one public class named like the file, Java 11, standard library only.
2. It may `import atlas.*` and call the class it judges and the classes of that node's needs, nothing else. Those classes are what is judged: they are never the second model too.
3. First line `// V1 · YYYY-MM-DD HH:MM CST`, a real Chicago time. Raise `n` when you change the file.
4. Then a comment: the model in two or three lines and a numbered list of what is checked.
5. The first line printed on success is `OK <id> checks=<n>` (id = `A-...` or `B-...`), n counting real assertions. On a failure print `FAIL <id> <what>` and exit with status 1. More lines only when given an argument (`show`): the measured values.
6. Fixed seeds (`new Random(12345L)`, never `new Random()`). No clock, no files, no network. At most 20 seconds on 2 cores.

## Kinds

- **identity**: an exact equation on traces, in integers or rationals.
- **exhaustive**: every case of a small model.
- **numeric**: analytic against finite differences; the tolerance derived from the step size, the curvature and machine epsilon.
- **simulation**: seeded runs against a formula: mean plus or minus six standard deviations, both derived.
- **cited**: a published proof that code cannot decide; needs a source row, and the page says `none: cited`.

## The discipline that makes it right

1. **Derive every bound before the first run.** Never pick or widen a bound after seeing a run. If a run disagrees, find which of three is wrong (the model, the derivation or the page) and say so.
2. **A check must be able to fail**: a broken variant of the thing under test with the property failing for it, or a second model built another way. A loop that cannot fail is not a check.
3. Numbers in a Rule or in "In numbers" come out of the program's model, not out of the page's own formula.
4. Floats lie: say which comparisons are exact and which carry a derived tolerance.
5. Scale a huge thing down and say so in a comment, as long as the scaled claim is the same claim.

## Running and recording

Run `python3 -I tools/genatlas.py referee <ClassName>`: it compiles the class with the classes of the node's closure, runs it and writes `referee/INDEX.csv` or `referee/INDEX-blocks.csv`. Never type `checks` or `status` yourself. To see the measured values: compile into a scratch folder and run with `show`.

On the page, name the class in the Referee part (`none: cited` is replaced), with what it checks in 60 words or fewer. If only part of a Rule can be decided (the arithmetic, a simulation), write the class for that part and say in its comment what is left out. If nothing can be decided, leave `none: cited` and write `<block> | not code-decidable | why` in your doubts. If the program shows the page is wrong, do not edit the Rule, the numbers or the facts: write `<block> | what the page says | what the program shows | the smallest fix` in your doubts, and make the class check the true behaviour.
