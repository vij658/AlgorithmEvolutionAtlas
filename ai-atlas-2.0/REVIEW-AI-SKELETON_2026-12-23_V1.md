<!-- V1 · 2026-12-23 13:46 CST -->
# The lead's review of the AI skeleton

Line `duet-ai-line` at 57594777 (seat A0 finished Wed 00:31). The lead folded it into `atlas-2-0` at 13:44 and changed none of it. This review is for the Director of the AI track (who is also INT) and for the owner. The owner's own review comes on top of it, and his words win.

## What the lead did

It read the 19 axioms, the 158 blocks, the 58 course rows, the seed problems, designs, drills and Facts, the board and decisions D1 to D7. It recomputed the 12 seed drills by hand: all 12 are right. It also ran an audit of its own, kept as a lead tool, that anyone can run from a clone: `git fetch origin`, then `git show origin/atlas-2-0:ai-atlas-2.0/lead-tools/ai-audit_2026-12-23_V1.py > /tmp/ai-audit.py`, then `python3 -I /tmp/ai-audit.py ai-atlas-2.0/ai/data`.

## Verdict

The skeleton is sound. Every need names a real id, none points to a higher layer, there are no cycles (the longest chain of blocks is 9), every axiom is used, and 48 blocks are marked KEEP against 110 DERIVE. Six changes follow. The first three are cheap now and costly once the lane seats have started.

The Director decides each one. Apply it on `duet-ai-line` (the ALLOW lines bind seats, not the Director), record it as D8 in a new DECISIONS file (V2), and where you disagree say why in `QUESTIONS-FOR-LEAD.md`; the lead answers.

## 1. Seat needs: a chain of 11 can be 7

The board makes each lane seat wait for the whole layer below it, so the longest chain of lane seats is 11. The needs of the blocks themselves allow a chain of 7: L5a can run beside the layer 3 seats, and L8 beside the layer 4 seats. The checker forces seat needs only between lanes of one layer (the last loop of the seat rules in `aicheck.py`), so the long chain is a caution of A0 and not a rule.

Give each lane seat X1 X2 X3 and the lane seats derived from `data/blocks.csv`. For the skeleton as it stands they are:

| seat | needs, besides X1 X2 X3 |
|---|---|
| L1 | none |
| L2a, L2b | L1 |
| L3a, L3b, L3c | L1 L2a |
| L4a | L2a L3b |
| L4b | L1 L2a L2b L3b |
| L5a | L2b |
| L5b | L2a L2b L4b L5a |
| L6a | L5a L5b |
| L6b | L1 L2a L2b L3b L5a |
| L7 | L6a |
| L8 | L1 L2a L2b L3c |
| L9 | L2b L4a L4b L5a L5b L6a |
| L10 | L2a L2b L3b L5a L5b |

Keep the table in layer order, because that order is the priority order. Items 2 and 3 do not change this table. After any other edit of a block's needs or lane, run section 10 of the audit again: it prints the derived table, both chain lengths, and any derived need that the board does not reach (that list must be empty). Also make `check` enforce the rule for all layers: drop the condition that the two blocks are in the same layer in that last loop, so that a later edit cannot let a seat start too early. The R and P seats keep their needs.

## 2. The bell curve comes three layers too late

The note of B-maximum-likelihood (layer 2b) asks why we square errors here and take logs there. The squares are answered only by B-gaussian, in 5a. Move B-gaussian to layer 2, lane 2b, after B-maximum-likelihood: its needs are all in layers 0 to 2, and its users (B-state-filtering, B-maximum-a-posteriori, B-mixture-model, B-variational-autoencoder) are all in layer 5. Layer 2 then gives the one unifying idea at once: squared error is the Gaussian likelihood, and cross-entropy is the categorical one. Lane 5a falls to 7 blocks and 2b rises to 9.

## 3. A theorem that is used but never stated

B-gaussian says that sums of many small effects make a bell curve, and no axiom or block states the central limit theorem. Add the axiom A-central-limit (family chance, kind Logic): for n independent draws from one distribution with a finite third moment, the standardised sum is within a distance of the bell curve that shrinks like one over the root of n (the Berry-Esseen bound). Do not type its constant from memory: S1 records it as a dated Fact with its source. Referee: exact sums of dice against the normal curve.

X2 owns the axiom. If X2 is already running when you read this, let it finish and write the axiom yourself or in a second pass of X2. X1 and X3 do not wait. If you would rather not add an axiom, drop the claim from the block note and say so in D8.

## 4. Twenty blocks that nothing uses

No other block needs them, no problem places them and no course row names them: B-l1-sparsity, B-kernel-trick, B-layer-norm, B-dropout, B-gradient-clipping, B-early-stopping, B-hyperparameter-search, B-receptive-field, B-discrete-sampling, B-markov-chain-monte-carlo, B-variable-elimination, B-arc-consistency, B-knowledge-graph, B-smoothing, B-perplexity, B-conditional-random-field, B-paired-comparison, B-differential-privacy, B-robust-training, B-causal-effect.

The CONTRACT lets the Gen AI track stand on B-layer-norm, B-dropout and B-discrete-sampling, so those three stand. For the other seventeen, add this line to the job card of the P seat of their layer: a problem or design must stand on each of them before the seat finishes; if none can, the report says so and the lead decides whether it is a block at all. Two of them, B-differential-privacy and B-causal-effect, are marked KEEP, so a problem for each matters most. A block that nothing stands on is not yet a building block.

## 5. The one required course has two topics without a block

Ethics in AI has four topic rows. "History of ethics and AI, ethical theories" and "power and agency" have no block, and the lead does not want blocks invented for them. Tell M1 that the PREP list gives each of the two a short entry with named sources (a claim in it becomes a dated Fact through S2). The other two rows point at B-fairness-criteria, B-feature-attribution and B-monitoring-drift. The four other rows with no block that are not the Gen AI track's (computer graphics, parsing, question answering, semidefinite programming) get one line each in PREP saying that the Atlas does not cover them.

## 6. Two claims to write with care

- B-batch-norm: the 2015 reason (the inputs of a layer drift) was disputed later. The page says what the layer does and gives the 2015 reason as history. S1 records the dispute as a dated Fact from its source, the 2018 paper of Santurkar, Tsipras, Ilyas and Madry, "How Does Batch Normalization Help Optimization?". The disputed reason is not taught as settled.
- The NumPy and PyTorch names in the `shelf` column are unchecked pointers (the A0 report says so). Each lane seat checks the names of its own blocks against the library documentation and fixes the column in the same commit.

## Order of work

1. Apply items 1 to 3 on `duet-ai-line` first: `blocks.csv`, `axioms.csv`, `ORDERS.md`, `aicheck.py` and DECISIONS V2. Run `check`, push, and write one line in `QUESTIONS-FOR-LEAD.md` saying it is done.
2. X1, X3, S1, S2 and E1 may start now. Every lane seat waits for that line.
3. Items 4 to 6 go into the job cards and the START text of the seats named.
4. The answer on the degree rules (D6, lead message of 13:11) stands.
