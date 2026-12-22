<!-- V2 · 2026-12-22 06:47 CST -->
# Block referees: how to write one

Read this once at the start of every BR seat (BR1 to BR9). It is the same for all nine. The lead wrote it; you never change it.

## What a block referee is

The code is the referee. A block page states a Rule in plain words and gives numbers. A block referee is one small Java program that plays that Rule against a model built a different way from the page's formula, so that a wrong Rule or a wrong number shows up as a failing check. The numbers on the page must come out of the program, and a Rule line that can be false must have a check that would fail if it were.

## Read the four worked examples first

They pass today and show the shapes. Copy a shape, not the sentences.

- `referee/BkCircuitBreaker.java`: a state machine and a tick-by-tick simulation; a closed form (the breaker opens (window + timeout) ÷ 2 after the outage begins) compared with the run; a sweep over 249 outage lengths against a derived bound; a fleet with a bound of the mean plus six standard deviations.
- `referee/BkIdempotentConsumer.java`: five variants of one handler, two of them broken on purpose, so the checks show that the Rule matters; random runs with fixed seeds.
- `referee/BkEvictionTtl.java`: the code under test against a slow, obvious model, operation by operation; two policies told apart by two patterns; a guarded and an unguarded run; the page's own number (1,000 ÷ 60 = 16.7) coming out of a simulation.
- `referee/BkConsistentHashing.java`: closed forms (1 in n + 1, 2.93 times, 1 over the square root of 100) against a simulation.

Run any of them with an argument to see the measured values: `javac --release 11 -d /tmp/ref referee/BkCircuitBreaker.java && java -cp /tmp/ref BkCircuitBreaker show`.

## The class

1. File `referee/Bk<Name>.java`, one per block. The card gives the exact name. Default package, one public class named like the file, Java 11, standard library only, no new packages.
2. First line `// V1 · YYYY-MM-DD HH:MM CST` with a real Chicago time (`TZ=America/Chicago date '+%F %H:%M'`), never later than the clock. Raise `n` when you change the file.
3. Then a comment block in the style of the examples: the model in two or three lines, and a numbered list of what is checked.
4. The first line printed on success is `OK <block-id> checks=<n>`, with n counting real assertions. On a failure print `FAIL <block-id> <what>` and exit with status 1. More lines only when the class is given an argument (`show`): the measured values.
5. Fixed seeds. No clock, no files, no network. At most 20 seconds on 2 cores.
6. **Derive every bound before the run:** an exact closed form, an exhaustive enumeration, a comparison with a second model, or, for a random quantity, its mean plus six standard deviations. Never pick or widen a bound after seeing a run. If a run disagrees with a bound you derived, find out which of three is wrong (the model, the derivation or the page) and say so in `/tmp/unsure.txt` if it is the page. A comment says how each bound was derived.
7. **A check must be able to fail.** Include a broken variant of the thing under test, as `BkIdempotentConsumer` does, and show that the property fails for it; or compare the code under test with a model built a different way, as `BkEvictionTtl` does.
8. Numbers that the page states in its Rule or in "In numbers" must come out of the program's model, not out of the page's own formula.
9. A toy is fine where the real thing is huge: scale a model down (for example 100 stores instead of 10,000) and say so in a comment, as long as the scaled claim is the same claim.

## Skip what is already done

The lead may write some referees itself, and other BR seats run at the same time. At the start of a seat and before each class, run `git fetch origin` and look at `git show origin/atlas-2-0:aws-atlas-2.0/referee/INDEX-blocks.csv`: a block that already has a row there, or a class file `referee/Bk<Name>.java` on `origin/atlas-2-0`, is done: skip it and take the next block on your card. Never rewrite another seat's class.

## What else you change

- `referee/INDEX-blocks.csv`: add one row per class, `block-id,class,,` (checks and status left empty). Then, from inside `aws-atlas-2.0/`, run `python3 -I tools/awsatlas.py referee`. It compiles every class, runs the ones in both indexes and writes `checks` and `status` back. Never type those two columns. Never edit `referee/INDEX.csv` (the command leaves it alone when nothing in it changed; if git shows it changed, run `git checkout -- referee/INDEX.csv`).
- The block page `text/<layer>-<block-id>.md`: add one or two sentences to its Referee part, in your own words, naming the class and what it checks (60 words at most), in front of what is already there, and raise the stamp. A page may have 700 words at most: if the page is close, shorten the older sentence about an axiom's class, never the Rule, Cost, Logic, Fact or Story. Change nothing else on the page.
- If the program shows that the page is wrong (a number that does not come out, a Rule line that is false in some case), do not edit the Rule, the numbers or the facts. Write one line in `/tmp/unsure.txt`: `block | what the page says | what the program shows | the smallest change that makes it right`. The class then checks the true behaviour, and the page's own claim stays as a labelled line of the `show` output.
- If no program can decide a block's Rule (it is about people, process or a vendor's policy), change nothing for it and write one line in `/tmp/unsure.txt`: `block | not code-decidable | why`. If only part of a Rule can be decided (the arithmetic, a policy evaluator, a simulation), write the class for that part and say in its comment what is left out.

## Done when

Every block on your card has a class that passes, or a line in `/tmp/unsure.txt` that says why not. `python3 -I tools/awsatlas.py check` prints `CHECK PASSED` (it checks that each indexed class exists and has status ok, and that the block page names its class). The pages you edited are within 120 to 700 words. Push a checkpoint after every three classes (`finish BRn`, then `start BRn`), because the credit can stop you at any moment; then run `finish BRn`. Run only one session per card.
