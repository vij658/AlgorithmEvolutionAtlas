<!-- V1 · 2026-12-21 18:09 CST -->
# DESIGN: the AWS Atlas 2.0

The owner's method, applied to system design: a small set of axioms that depend on nothing; blocks built only from earlier blocks, stored once and reused; problems that stand on blocks; layers that fall out of the order of need. Axioms and blocks are memorised, not re-derived each time. The progression matters more than any pattern name. The flow is a story, not a catalogue.

## 1. The mapping from the algorithm Atlas

| Algorithm Atlas | AWS Atlas |
|---|---|
| Machine: Java | Machine: AWS and the physics under it |
| Problem: a LeetCode problem | Problem: a design, a drill, an outage to diagnose, a LeetCode design problem |
| Axiom: one step the machine takes | Axiom: a law, a proven result, or a documented guarantee you may rely on |
| Block: a method built from earlier methods | Block: a design part (cache, queue, shard map) and the AWS service that implements it |
| Fact (Java, keep in memory) / Logic (derive) / Story | Fact (AWS, sourced and dated) / Logic (true on any cloud) / Story (the outage or paper behind it) |
| Referee: compile and asserts | Referees: simulations, sizing code, template lint (section 8) |

Keep in memory: the axiom list and the Facts. Derive: the Logic. The two meet often: the availability formula is Logic, but it assumes failures are independent, and an Availability Zone is the Fact that earns that assumption.

## 2. The 24 axioms (`data/axioms.csv`)

- **Quantities (Q):** Q01 rate, time, amount. Q02 distance costs time. Q03 Little's law. Q04 queues explode near full load. Q05 series multiplies availability. Q06 parallel copies multiply unavailability. Q07 fan-out multiplies the tail. Q08 serial work caps speed-up.
- **Distributed truths (D):** D01 failure is normal at scale. D02 silence is ambiguous. D03 no shared clock. D04 same order, same state. D05 quorums overlap. D06 partition: consistency or availability. D07 retries need idempotency. D08 hashing spreads, hot keys do not.
- **The AWS machine (M):** M01 Region and Availability Zone. M02 durability is not availability. M03 shared responsibility. M04 deny wins. M05 everything is an API with limits. M06 you pay for what you use. M07 control plane and data plane. M08 only documented guarantees count.

Q and D are Logic. M are Facts, each with its source rows. Every axiom names its referee kind: `identity` (an exact equation checked on traces), `exhaustive` (every case of a small model), `simulation` (seeded random runs against a formula) or `cited` (a published proof; needs a source row).

## 3. Layers: the pressure that forces a block into existence

Layer 0 is the axioms. Each layer opens with what broke in the one below; that is the "Breaks when" edge of the layer's blocks.

1. **One machine:** a request, a worker pool, a disk, an object store, who may do what, sizing, the bill.
2. **Many machines:** a stateless fleet, balancing, scaling, zones, names, limits.
3. **Copies:** caches, replicas, edge caches. Breaks when copies disagree.
4. **Splits:** partitions, consistent hashing, hot keys, indexes, fan-out. Breaks when one request needs two splits.
5. **Time:** queues, logs, pub/sub, idempotent consumers, windows. Breaks when work is duplicated or late.
6. **Failure:** timeouts, retries with jitter, breakers, shedding, multi-zone, backup, recovery ladder.
7. **Agreement:** leaders, leases, consensus, atomic commit, sagas, multi-Region.
8. **Operate:** observability, safe deploys, security, cost, game days.
9. **Designs:** whole systems, each a walk through the layers.

**Rule of need.** A block sits in the layer of the pressure that forces it. It may need axioms and blocks of the same or an earlier layer, never a later one, and never itself through a cycle. `awsatlas.py apply` refuses anything else and refuses a second block with the same idea. The tool also prints each block's depth in the dependency tree, so a block that could sit lower is visible.

## 4. Problems: four kinds, one registry of placements

- **LeetCode design problems** (`problems-leetcode.csv`): the mechanism inside a block, rehearsed in code. Shared with the algorithm Atlas by LeetCode id. Premium problems keep number and title only (rule 6 of the algorithm Atlas).
- **Designs** (`designs.csv`): original prompts in our own words, each with the pressures it applies and a rough scale.
- **Drills** (`drills.csv`): sizing questions with an expression; the checker recomputes every answer.
- **Outages** (`outages.csv`): public post-event write-ups to diagnose: which axiom failed, what the design should have done.

Every problem is placed on blocks with `PLACE`; its layer is the highest layer of its blocks. The walk asks of each problem: what must already exist? If a block exists, link it; if not, create it, ask the same of it, and go down until something needs only axioms.

## 5. Facts, Logic, Story (as in the algorithm book)

Fact: bound to AWS or to a date; sourced; expires. Logic: holds on any cloud; proved by a referee. Story: the outage, paper or case that made people need it; labelled `documented`, `independent`, `folklore` or `unknown`. Every block text carries the three, a lens line, and an `On AWS:` line (template: `templates/block.md`).

## 6. Lenses and the exam

`data/lenses.csv` holds the six Well-Architected pillars as a lens on every block. `data/exam-tasks.csv` holds the 14 task statements of the associate exam; `status` reports which task has a block covering it. The exam is an input, not the goal: the tree is the model.

## 7. Facts that expire

`facts.csv`: claim in own words, source row, `as_of`, `recheck`. `check` fails a Fact whose source was not read, or whose `recheck` date has passed. Unverified claims are allowed to exist only as `status=unverified`, and no axiom or block text may rest on one.

## 8. Referees: the code decides what code can decide

1. **Mechanisms** (`referee/`): small Java programs, one class per axiom or block. Each prints `OK <id> checks=<n>` and exits 0, or prints the failing case and exits 1. They use fixed seeds and exhaustive enumeration where the model is small (every quorum of 5 copies, ring movement when a node joins, a queue that redelivers).
2. **Numbers** (`drills.csv`, and per-design sizing later): every number in the text is computed, not typed.
3. **Wiring** (`cfn/`, later): CloudFormation snippets linted offline with cfn-lint.

Honest limit: code referees mechanisms and arithmetic. It does not referee judgement. Judgement is held by named alternatives in every block ("instead of this, that, because...") and by the owner's review.

## 9. Flow and the book

Each layer is a chapter that begins with what broke below, then the blocks in order of need, each as a model card (Picture, Rule, Cost, Breaks when, Unlocks), then the problems that stand on them. The same `book.py` pipeline as the algorithm Atlas (EPUB and PDF, versioned names with date and V+N) is copied in once the first layer text exists.

## 10. Order of work

Lead: axioms, referees for them, the first blocks, the walk style. Duet lanes: S1 sources and facts, S2 outage write-ups, S3 more designs and drills, R1 axiom referees, W1 the walk of the LeetCode set; later lanes draft block text per layer from the template. The lead reviews and folds every branch.
