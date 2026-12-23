<!-- V2 · 2026-12-23 14:10 CST -->
# Decisions of the AI track (A0, then INT), for the owner to review

## D1. Language

Java 11 (`javac --release 11` everywhere, also in the tools), standard library only, as the START file says. One class per axiom and block in package `atlas`; referees in the default package may import the classes of their node's closure, and judge them against a model built another way. The tools are Python 3 standard library.

## D2. The layer order, and why

A layer opens with what broke below it.

| layer | lanes | what it repairs |
|---|---|---|
| 0 | 19 axioms | nothing: laws, proofs, one Java guarantee |
| 1 | one | guessing cannot improve: a line with knobs, an error, a step downhill |
| 2 | 2a, 2b | one input and one example are not enough: matrices and honest splits (2a); classes, probabilities, likelihood and error counts (2b) |
| 3 | 3a, 3b, 3c | no line splits XOR: other ways to bend (3a: features, kernels, margins, trees, ensembles, sample complexity), networks (3b), stepping well (3c) |
| 4 | 4a, 4b | dense layers forget structure: shared weights for grids, sequences and graphs (4a); learned vectors, search, low rank (4b) |
| 5 | 5a, 5b | a point answer hides doubt: sampling and chains (5a), Bayes, graphs and hidden causes (5b) |
| 6 | 6a, 6b | predicting is not acting: search, games, planning, bandits (6a); Markov decisions and learning from reward (6b) |
| 7 | one | learned answers cannot promise a rule: logic, satisfiability, constraints, knowledge |
| 8 | one | steps were guessed and limits ignored: convexity, duality, online learning |
| 9 | one | text is long and sparse: tokens, n-grams, word vectors, sequence labelling; the transformer is the Gen AI track's |
| 10 | one | a high test score says little: calibration, error bars, shift, fairness, privacy, attacks, cause, monitoring |

- Layer 3 has three ways to bend, not only networks, so that the classic machine learning ideas the curriculum names sit where the same pressure shows.
- Optimisers (3c) do not need the network blocks, so they can be written beside them.
- Optimisation theory (layer 8) comes after the uses of gradient descent: it answers problems already felt.
- Search comes before logic because satisfiability solvers are searches.
- A layer of more than 12 blocks is split into lanes. Lanes of one layer run side by side except 5b, which needs 5a.
- Seven axioms beyond the CONTRACT exist because blocks need them: the Hoeffding bound, the cost of moving data, seeded randomness (a Java Fact), no free lunch, counting sequences, the principle of optimality, truth tables.

## D3. Notation

Nothing changed from METHOD section 10.

## D4. What the contract forced

- All 12 axioms and 37 blocks of the CONTRACT exist with exactly those slugs.
- One block per contract id, even where an id holds several small ideas (evaluation metrics holds accuracy, precision, recall, F1 and the ROC curve).
- Low-rank factorisation must cover the SVD and its error, so it sits in layer 4 on least squares.
- Layer normalisation is a contract block; it is taught as the repair of batch normalisation, so it needs that block, which the contract does not list.
- Softmax needs log-sum-exp (the stable way to compute it), and momentum, Adam and the schedule sit in layer 3, where the Gen AI track's training layer can stand on them.

## D5. Mechanics added or changed beyond the START file

- ALLOW lines: lane seats also get `data/blocks.csv`, `data/placements.csv` (`apply` writes them) and `data/drills.csv` (a block page names a drill); axiom seats also get `referee/INDEX.csv` and `data/axioms.csv` (their own family); problem seats also get placements and walk rounds.
- `finish KEY done` marks a met card; plain `finish KEY` is a checkpoint.
- `merge` (INT) merges finished branches row by row for the keyed tables and undoes a merge that fails the check.
- Ids of facts, problems, drills and designs carry the seat (`DR-L3b-001`).
- Java on a problem page compiles with only the blocks the problem stands on; a build problem must show it.
- The tools fetch with written-out refspecs, because a single-branch clone leaves a plain fetch stale, and `start` refuses to begin new work when LEAD-ORDERS says stop or hold.
- The edition test fails on purpose until seat E1 writes the phone test, so gate 1 cannot pass before it.

## D6. The curriculum

The two official pages read differently. The graduate catalog says 30 hours: 12 of foundations (machine learning, deep learning, reinforcement learning, planning and reasoning) and 18 of electives. The program page says one required course, Ethics in AI, and nine electives from a list that includes the four foundations. Both are recorded as Facts (F-A0-001 to 007). Please check the current program handbook before choosing courses.

## D7. What is draft

The blocks, their needs, their KEEP or DERIVE marks and the axiom statements are A0's drafts. Lane seats may revise their own blocks by walk rounds; axiom seats may sharpen their rows.

## D8. The lead's review of the skeleton (all six changes accepted)

1. Each lane seat now needs X1, X2, X3 and the lanes its blocks really need; `check` enforces this across all layers, not only inside one. The longest chain of lane seats falls from 11 to 7.
2. `B-gaussian` moved to lane 2b, after maximum likelihood. `apply` had no way to move a block, so the Director (`--lead`) may now revise a block's `lane`.
3. New axiom `A-central-limit` (seat X2 writes it; S1 sources the constant); `B-gaussian` needs it.
4. The problem seats of each layer must stand a problem or design on the blocks nothing uses (on their cards).
5. The two Ethics in AI topics without a block get PREP entries, not invented blocks (on the M1 card).
6. Batch normalisation's 2015 reason is taught as history; lane seats check the shelf names (on the cards).

The START file itself is the lead's and was not changed.

## D9. D6 is settled

The owner's handbook decides: only Ethics in AI is required, plus nine electives. The program page says the same (F-A0-004), so M1 and PREP follow it. The handbook has no address and is not in the repository, so it is listed as a source not read by this track; no Fact rests on it alone.
