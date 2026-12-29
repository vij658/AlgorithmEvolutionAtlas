<!-- V1 · 2026-12-29 12:30 CST -->
# The AI book: an outline

This page is a plan, not a chapter. Nothing in it is written, and nothing has been built. It takes the one-page map that sits beside it in this folder and lays the same cards out as the files of a book. For each part it says which file holds which cards and in what order, what each law means in one line, which cards borrow from the two older books and which must be written fresh, and which three cards to write first. Everything here can change, and the owner decides.

## How to read this outline

**Two parts.** Part 1 is AI and holds cards A1 to A32. Part 2 is Gen AI and holds cards G1 to G29. The map calls them Part A and Part B; the card numbers are the same here as there.

**Three groups in each part**, always in the same order: the laws, then the ladder, then the cards beside the ladder. A law is a short truth that a small program, run in Java and in Python, can check. A rung is one design that earns its place only when a number or a picture shows that the rung below it has failed. A card beside the ladder stands next to the ladder and uses what the ladder has built.

**Layout, as in the System Design book.** That book (the folder `book-sd`) is one front file, a run of chapter files whose names start with a two-digit number, one map file and one back file, with its settings in `book.json`. Most of its files hold two laws, the first holds four, and each ladder file holds three rungs. A topic that needs several files gets the letters a, b, c and d after its name (its first topic leaves the first file without a letter, which this outline does not copy), and the first file of a part opens with the part page. This outline copies that pattern, with one numbering for the whole book, so that the files sort in reading order. Every file would start with its version and a timestamp line, as this one does.

**Notation** (the same key as the map, in other words).

- Alg is the algorithms book (the folder `book-v2`). `Ax n` is axiom n, `M n` is card n of its maths shelf, `B n` is block n of Layer 1, `map:` points to one of the blocks listed in the map that closes Layer 1, and `Interlude A` is the interlude of that name.
- SD is the System Design book. `L n` is law n, `R n` is rung n, and `P4` and `P5` are two parts of it that are planned but not written: one on designs, one on serving a language model.
- **Reuses** lists what is brought in instead of being written twice: a program, a picture or an argument. **Written new** lists what has to be made for this book. Every card has some of both, except three, which are named in the totals.

## The idea that 00-front.md opens with

1. **A model is a function with knobs.** Numbers go in, and a number or a row of chances comes out. Learning means turning the knobs until the average miss on the known examples is small. Whether it stays small on unseen examples is only a hope, to be checked and never assumed.
2. **Gen AI is that same machine pointed at a single job:** predict the next piece of a sequence, append it to the input, and predict again. The rest of Part 2 is about making that prediction good, making it cheap to run, and making it useful to someone.
3. **Keep a few laws and derive the rest.** The few are a miss you can average, a slope you can follow, a chance built by multiplying smaller chances, and the sums of bytes and steps. Names and sizes of models go on a dated shelf at the end, because a fact goes stale and a law does not.

## The files at a glance

One numbering runs through the whole book. Part 1 takes files 01 to 11, and Part 2 takes files 12 to 22. Topic words follow the System Design habit (numbers, machines, ladder): each names what the file is about.

| File | Part and group | Holds | Cards |
|---|---|---|---|
| `00-front.md` | front | How to read this book: the idea above, the boxes, Java and Python side by side, the symbols | none |
| `01-learning-a.md` | 1, laws | rows, nearness, the miss | A1 A2 A3 |
| `02-learning-b.md` | 1, laws | the slope, and blame passed backward | A4 A5 |
| `03-learning-c.md` | 1, laws | chance, and the best guess | A6 A7 |
| `04-limits-a.md` | 1, laws | honest scores, two kinds of error, thin data | A8 A9 A10 |
| `05-limits-b.md` | 1, laws | floats, assumptions, the cost of training | A11 A12 A13 |
| `06-ladder-a.md` | 1, ladder | average, line, squashed line | A14 A15 A16 |
| `07-ladder-b.md` | 1, ladder | neighbours, one tree, many trees | A17 A18 A19 |
| `08-ladder-c.md` | 1, ladder | hidden layer, shared knobs, steady depth | A20 A21 A22 |
| `09-ladder-d.md` | 1, ladder | holding back, no labels, reward | A23 A24 A25 |
| `10-beside-a.md` | 1, beside | search, games, rules | A26 A27 A28 |
| `11-beside-b.md` | 1, beside | chance models, hidden states, honest counts, words as points | A29 A30 A31 A32 |
| `12-text-a.md` | 2, laws | a text's chance, text in pieces | G1 G2 |
| `13-text-b.md` | 2, laws | predicting as packing, temperature | G3 G4 |
| `14-attention.md` | 2, laws | soft lookup, its cost, order | G5 G6 G7 |
| `15-bytes-a.md` | 2, laws | size, and one read of every weight | G8 G9 |
| `16-bytes-b.md` | 2, laws | batching, the cache | G10 G11 |
| `17-training.md` | 2, laws | the scale curve, preferences | G12 G13 |
| `18-ladder-a.md` | 2, ladder | counts, word vectors, a running state | G14 G15 G16 |
| `19-ladder-b.md` | 2, ladder | the block, pretraining, instruction tuning | G17 G18 G19 |
| `20-ladder-c.md` | 2, ladder | preference tuning, fetching, tools | G20 G21 G22 |
| `21-ladder-d.md` | 2, ladder | small models, serving, measuring | G23 G24 G25 |
| `22-beside.md` | 2, beside | noise to pictures, one space, experts, failure | G26 G27 G28 G29 |
| `90-map.md` | back | The plan for the whole book | none |
| `zz-back.html` | back | What was checked and what was not | none |

Two ladders share the stem `ladder`, and two groups share `beside`. The leading numbers keep every name unique, and the part page inside each file says which part it belongs to.

---

## Part 1: AI (cards A1 to A32)

Thirty-two cards: thirteen laws, twelve rungs and seven cards beside the ladder. The laws are about numbers that stand for things, a miss you can average, a slope you can follow, a chance you can count, an honest score, and the plain arithmetic of floats and steps. The ladder grows one model a rung at a time on one invented task, first from a table and then from pictures. Each rung is added because a number or a picture shows the one before it has broken. The cards beside the ladder are what an AI book must also show: search, games, rules, simple chance models, honest counting, and words as points.

### Part 1 laws (A1 to A13), files 01 to 05

#### `01-learning-a.md` · A1, A2, A3

Opens Part 1 with the part page. Three laws that turn a problem into numbers and give it a score.

| # | Law | Mental model | Reuses | Written new |
|--:|---|---|---|---|
| A1 | An example is a row of numbers | A thing becomes a point: one axis for each feature, and its row of numbers is its address. | Alg: M9 vectors, Ax 23 numbered box, map: grid of boxes | features and labels; a category written as zeros with a single 1, borrowing from Ax 12 character code |
| A2 | Close in numbers means alike | Alike means near: a ruler gives the distance, a protractor gives the angle, and a feature in big units hogs both. | Alg: M9 vectors, map: Pythagorean theorem, map: law of cosines | the dot product as a likeness score; rescaling features so none dominates |
| A3 | The loss is the average miss | One number scores a model: the mean of its misses over the examples we have. | Alg: M6 mean and spread, M12 fitting a line. SD: L1 rate, time, amount | the squared and log versions of a miss, and how the measure picked changes the winner |

#### `02-learning-b.md` · A4, A5

The two laws of the walk downhill: the slope of every knob, and the slope of a whole chain passed backward.

| # | Law | Mental model | Reuses | Written new |
|--:|---|---|---|---|
| A4 | Go downhill to find the low point | The loss is a hilly field over the knobs: feel the slope, step downhill, and shrink the step when it stops paying. | Alg: map: gradient descent, B11 guess and refine | one slope per knob, taken together; choosing the step, and the damage of a step that is too long |
| A5 | Blame flows backward along the chain | A chain hands blame back link by link: multiply the local slopes from the end, and one sweep gives every knob its share of the blame. | Alg: Ax 22 call, map: recursion. SD: L5 parts in a row multiply | the chain rule as a backward sweep, worked by hand on four nodes |

#### `03-learning-c.md` · A6, A7

The two laws of chance that learning leans on.

| # | Law | Mental model | Reuses | Written new |
|--:|---|---|---|---|
| A6 | A chance is a count of ways, weighted | A chance is a share of ways: count the ways that fit the clue, divide by all the ways, and recount as clues arrive. | Alg: M14 probability, M15 distributions | chance given a clue; Bayes' rule on a screening test for something rare |
| A7 | The best guess makes the data least surprising | Pick the knobs under which what we saw is least surprising, and add the logs of chances instead of multiplying them. | Alg: M2 logarithms, M14 probability, Ax 11 floating-point number. SD: L5 parts in a row multiply | likelihood; how a long product of small chances underflows, and how adding logs repairs it |

#### `04-limits-a.md` · A8, A9, A10

Three laws of honest scoring. The first file of the group that is about what can go wrong.

| # | Law | Mental model | Reuses | Written new |
|--:|---|---|---|---|
| A8 | The training score flatters | Marks on the practice sheet flatter; only a paper the model has never seen says what it learned. | Alg: M12 fitting a line, M16 reading an A/B test | the split into train, check and test sets; the curve where the check score turns back |
| A9 | Too simple or too jumpy | Error has two parts, aiming wrong every time and aiming differently every time, and flexibility swaps the first for the second. | Alg: M6 mean and spread, M15 distributions | error cut into bias and variance, each made visible by refitting on new samples |
| A10 | Room grows faster than data | Every added feature multiplies the room, so the same crowd thins out until nothing is near anything. | Alg: M1 exponents, M4 how fast the work grows | how volume behaves in many dimensions; why the nearest point is barely nearer than the farthest |

#### `05-limits-b.md` · A11, A12, A13

Three laws of limits. The file ends the laws of Part 1.

| # | Law | Mental model | Reuses | Written new |
|--:|---|---|---|---|
| A11 | Floats drift, so compute in a safe order | A float keeps a handful of digits, so small beside large vanishes and a big exponent overflows: order the sum and shift first. | Alg: Ax 11 floating-point number, Ax 10 fixed-width integer | log-sum-exp: subtract the largest score first; narrower numbers for speed, and what is lost |
| A12 | Every learner assumes something | Each learner is a bet on how the world is shaped; it wins where the bet fits and loses where it does not. | none; stands on A8 of this book | all of it: the notion of a built-in assumption, with two learners tried on two kinds of world |
| A13 | Training cost is data times knobs times passes | Count learning like a loop: examples times knobs times passes, so doubling any one doubles the work. | Alg: Ax 27 counting steps. SD: L1 rate, time, amount; L8 the part that cannot be split | multiply-adds for one example, and the total when data, size or passes are doubled |

### Part 1 ladder (A14 to A25), files 06 to 09

The first file opens the ladder with its one invented task. The task is fixed when that file is written; the map says only that it is predicted from a table and then from pictures. A rung has no mental-model line of its own. The column that stands in its place says what breaks it, which is what the next rung exists to fix.

#### `06-ladder-a.md` · A14, A15, A16

| # | Rung | It breaks because | Reuses | Written new |
|--:|---|---|---|---|
| A14 | Predict the average | it gives every example the same answer | Alg: M6 mean and spread. SD: R1 one box | a baseline score that each later rung must beat |
| A15 | A straight line | it cannot say yes or no | Alg: M12 fitting a line, map: gradient descent | fitting many features together; the exact formula compared with the downhill walk |
| A16 | A squashed line | no single line splits the XOR pattern | Alg: Ax 15 branch (boundary picture), Ax 17 gates (XOR picture) | the curve that squeezes a sum into a chance; the log miss for yes-or-no answers |

#### `07-ladder-b.md` · A17, A18, A19

| # | Rung | It breaks because | Reuses | Written new |
|--:|---|---|---|---|
| A17 | Ask the neighbours | each question is slow, and many dimensions blur who is near | Alg: map: priority queue, map: scan the row, M9 vectors. SD: L1 rate, time, amount | the vote, and how k is picked; work that shifts from learning time to question time |
| A18 | A tree of questions | it fits every quirk of the examples | Alg: Ax 15 branch, map: recursion, map: monotone predicate | picking the best split; ways to score how pure a group is |
| A19 | Many trees | someone must still make the features by hand | Alg: M7 random numbers, map: rejection sampling. SD: L6 copies side by side | bagging and boosting; the reason averaging works only when the mistakes differ |

#### `08-ladder-c.md` · A20, A21, A22

| # | Rung | It breaks because | Reuses | Written new |
|--:|---|---|---|---|
| A20 | A hidden layer | pictures need far too many knobs | Alg: Ax 15 branch (the max(0, x) picture) | stacked layers with a kink between each; the backward sweep of A5 on a genuine network |
| A21 | Share the knobs across the picture | a deep stack stops learning | Alg: map: index arithmetic, map: scan the row, map: grid of boxes | convolution and pooling; how many knobs it saves compared with A20 |
| A22 | Keep deep networks steady | it memorises the examples | Alg: Ax 11 floating-point number. SD: L5 parts in a row multiply | skip connections and normalising; slopes that shrink to nothing or blow up |

#### `09-ladder-d.md` · A23, A24, A25

The last rung names what is left beside the ladder and hands over to Part 2.

| # | Rung | It breaks because | Reuses | Written new |
|--:|---|---|---|---|
| A23 | Hold it back | labelled examples are dear | Alg: Ax 21 stop early, M7 random numbers | weight decay and dropout; stopping early at the turn of the check curve of A8 |
| A24 | Learn without labels | it never acts in the world | Alg: M10 matrices, B11 guess and refine | k-means; finding the main directions of a scatter of points |
| A25 | Learn from reward | the ladder of Part 1 ends here, and Part 2 begins | Alg: M14 probability, M16 reading an A/B test, B11 guess and refine | exploring against exploiting, on a row of slot machines; how much a state is worth |

### Part 1 beside the ladder (A26 to A32), files 10 and 11

Cards that stand next to the ladder, as the designs of Part 4 would stand next to the System Design ladder. They use what the laws and rungs have built.

#### `10-beside-a.md` · A26, A27, A28

The AI that works by searching and by rules rather than by learning from examples.

| # | Card | Reuses | Written new |
|--:|---|---|---|
| A26 | Search a space of states | Alg: M11 graphs, map: priority queue | three ways to search (wide, deep, guided); a distance estimate that is never too high |
| A27 | Play against someone | Alg: map: recursion, map: Nim game theory | minimax, and pruning the branches that cannot change the answer |
| A28 | Rules that must all hold | Alg: Ax 16 Boolean logic, Ax 17 gates | constraints and how one choice narrows the rest; a small puzzle solved by two methods |

#### `11-beside-b.md` · A29, A30, A31, A32

Four tables: of counts, of moves between hidden states, of hits and misses, and of word vectors. A32 is the bridge to Part 2.

| # | Card | Reuses | Written new |
|--:|---|---|---|
| A29 | A simple chance model | Alg: M14 probability | the naive model, and the cases where its independence assumption fails |
| A30 | Hidden states in a sequence | Alg: M10 matrices, M14 probability, M11 graphs | chains of hidden states; the table that finds the best path one step at a time |
| A31 | Count the right and wrong kinds | Alg: M16 reading an A/B test, map: inclusion-exclusion | the four-way table of counts; precision and recall; how moving a threshold trades them |
| A32 | Words as points | Alg: M9 vectors, map: direct-address table | a table of vectors, one per word or item; the hand-over to Part 2 |

---

## Part 2: Gen AI (cards G1 to G29)

Twenty-nine cards: thirteen laws, twelve rungs and four cards beside the ladder. The same machine as Part 1, now pointed at a single job: predict the next piece of a sequence, append it, and predict again. The laws cover the chance of a text, text in pieces, bits, temperature, attention and what it costs, the marks that write order in, and the arithmetic of bytes (size, reads, batches, caches), then the scale curve and the way a preference is a comparison. The ladder grows an invented assistant that answers questions from a small collection of notes. The four cards beside it cover pictures from noise, pictures and words in one space, experts, and how it goes wrong.

### Part 2 laws (G1 to G13), files 12 to 17

#### `12-text-a.md` · G1, G2

Opens Part 2 with the part page.

| # | Law | Mental model | Reuses | Written new |
|--:|---|---|---|---|
| G1 | A sequence's chance is a chain of next-piece chances | A text's chance is one long product, each piece weighed given all before it, so one wildly unlikely piece sinks the lot. | Alg: M14 probability, Ax 4 multiply. SD: L5 parts in a row multiply | the chain factorisation itself; why a single very unlikely piece ruins the total |
| G2 | Text becomes numbers in pieces | Pieces are found, not chosen: start from single letters and keep gluing the pair that sticks together most often. | Alg: Ax 12 character code, B1 accumulator, map: direct-address table | the merge rule and the vocabulary it builds, run by a toy tokenizer on a toy text |

#### `13-text-b.md` · G3, G4

| # | Law | Mental model | Reuses | Written new |
|--:|---|---|---|---|
| G3 | Predicting is compressing | Guessing is packing: a model that predicts well writes the text in few bits, and surprise is counted in bits. | Alg: M2 logarithms, Ax 9 base two, M7 random numbers and entropy | cross-entropy counted in bits, and perplexity |
| G4 | Temperature reshapes the chances | Temperature is a boldness dial: divide the scores before softening them, then trim the tail so the text stays on track. | Alg: M7 random numbers, M15 distributions, map: priority queue | the softmax; dividing by a temperature; top-k and top-p sampling |

#### `14-attention.md` · G5, G6, G7

| # | Law | Mental model | Reuses | Written new |
|--:|---|---|---|---|
| G5 | Attention is a soft lookup | Attention is a dictionary with blurred edges: the query matches every key a little and returns a blend of the values. | Alg: Interlude A (a map finds a value by its key), M9 vectors, M10 matrices. SD: L16 hashing spreads keys (the hard lookup it softens) | queries, keys and values; running several heads side by side |
| G6 | Attention costs the square of the length | Everyone greets everyone who came before: double the crowd and the handshakes about quadruple. | Alg: Ax 27 counting steps, M4 growth of work, map: sum of 1 to n. SD: L1 rate, time, amount | the lower triangle of pairs that each piece may look at; what a long prompt costs |
| G7 | Order must be written in | Attention sees a bag, not a line, so each place wears a tag: a pair of numbers turned by an angle that grows with the place. | Alg: Ax 8 positional notation, M13 modular arithmetic, M10 matrices | marking each place; rotating pairs of numbers, with the angle growing along the text |

#### `15-bytes-a.md` · G8, G9

The first of the files on the arithmetic of bytes. It leans on the System Design laws of rate and of queues.

| # | Law | Mental model | Reuses | Written new |
|--:|---|---|---|---|
| G8 | A model's size is knobs times bytes each | Memory is a count times a width: weights times bytes each, so half the bits is half the room. | Alg: Ax 10 fixed-width integer, Ax 11 floating-point number. SD: L1 rate, time, amount; R1 one box (what fills first) | the size sum, worked for four widths of weight (from 32 bits down to 4) |
| G9 | Each new piece reads every weight once | To write one piece the machine carries every weight past the arithmetic, so the speed of memory, not of sums, sets the ceiling. | Alg: Ax 27 counting steps. SD: L1 rate, time, amount; L4 queues explode near full load | bytes moved to write one piece; the resulting ceiling in pieces per second |

#### `16-bytes-b.md` · G10, G11

Where the System Design laws on Little's law, queues, the slowest call and precomputing come back.

| # | Law | Mental model | Reuses | Written new |
|--:|---|---|---|---|
| G10 | Batching shares the read | One bus, many riders: a single pass over the weights serves many requests, and the cost is waiting for the bus to fill. | Alg: map: amortized cost, Ax 27 counting steps. SD: L3 Little's law, L4 queues, L7 the slowest one decides | throughput traded against latency as the batch grows |
| G11 | The cache trades memory for speed | Keep notes on what was already read so it is not read twice; the notes grow with every piece and every user until they outweigh the weights. | Alg: map: direct-address table, Ax 23 numbered box. SD: R7 precompute what readers want | sizing the cache per piece and per user; the crossover where it outgrows the weights |

#### `17-training.md` · G12, G13

Two laws that the late rungs lean on: G12 for pretraining at scale, G13 for tuning on preferences. The file ends the laws of Part 2.

| # | Law | Mental model | Reuses | Written new |
|--:|---|---|---|---|
| G12 | Scale helps along a smooth curve | On log paper the loss against compute is a straight line: each tenfold buys the same small drop, and the constants are cited, not derived. | Alg: M1 exponents, M2 logarithms, M12 fitting a line | how to read a straight line on log-log axes; sharing a compute budget between size and data |
| G13 | A preference is a comparison, not a score | People answer "this beats that" more surely than they give a mark, and a pile of such votes can chase its own tail like rock, paper, scissors. | Alg: Ax 13 compare, Ax 14 order is transitive (the rock-paper-scissors picture) | turning pairwise votes into scores; what a vote is unable to express |

### Part 2 ladder (G14 to G25), files 18 to 21

The first file opens the ladder with its invented assistant, which answers questions from a small collection of notes. As in Part 1, the middle column says what breaks the rung.

#### `18-ladder-a.md` · G14, G15, G16

| # | Rung | It breaks because | Reuses | Written new |
|--:|---|---|---|---|
| G14 | A table of counts | a context it never saw has no count, and the table explodes | Alg: B1 accumulator, map: direct-address table, map: polynomial hashing. SD: L16 hot keys do not spread (a few words carry most counts) | n-gram counts and smoothing for what was never seen |
| G15 | Learned word vectors | one vector per word ignores the sentence round it | Alg: M9 vectors, map: gradient descent. This book: A32 | learning vectors from which words keep company; analogies as vector sums |
| G16 | A running state | it forgets long range and cannot be trained in parallel | Alg: B1 accumulator. SD: L8 the part that cannot be split | recurrence, and memory that fades with distance |

#### `19-ladder-b.md` · G17, G18, G19

| # | Rung | It breaks because | Reuses | Written new |
|--:|---|---|---|---|
| G17 | The transformer block | it works only after it has seen a great deal of text | none from the two books; stands on A20, A22, G5 and G7 of this book | the block drawn out, then run at a toy size, with every number shown |
| G18 | Pretrain on a big corpus | it continues text instead of following requests | Alg: Ax 27 counting steps. SD: L1, L8, L9 failure is normal, L12 same order same state | data-parallel training; checkpoints; the sum of A13 at full size |
| G19 | Tune on asked-and-answered | it cannot tell good from better | Alg: M16 reading an A/B test, through A8 | what instruction data looks like and how it is laid out |

#### `20-ladder-c.md` · G20, G21, G22

| # | Rung | It breaks because | Reuses | Written new |
|--:|---|---|---|---|
| G20 | Tune on preferences | what it knows is frozen and has no source | Alg: Ax 13 compare, M14 probability. This book: G13 | reward models; tuning straight from pairs; the risk of straying from the starting model |
| G21 | Fetch, then answer | it can read but cannot act | Alg: M9 vectors, map: priority queue, map: sorted set. SD: L7 slowest decides, R7 precompute, L16 hashing | cutting notes into chunks; an index over vectors; naming the passage behind an answer |
| G22 | Tools in a loop | it costs a lot and keeps people waiting | Alg: Ax 22 call, Ax 20 repeat, Ax 21 stop early. SD: L10 silence is ambiguous, L15 retries need idempotency | tool calls; a cap on the number of steps; tool output read as data and never obeyed as an order |

#### `21-ladder-d.md` · G23, G24, G25

The last rung ends the ladder. Its closing box names what is left beside it, in file 22.

| # | Rung | It breaks because | Reuses | Written new |
|--:|---|---|---|---|
| G23 | Make it small | quality must be proved, not assumed | Alg: Ax 10 fixed-width integer, Ax 11 floating-point number. SD: L1 rate, time, amount | quantising; distilling a small student from a big teacher; seeing what was lost |
| G24 | Serve it | nobody can yet say whether it is good | Alg: map: amortized cost. SD: L3, L4, L6, L7, R3 pair behind a balancer, R10 services and cells, P4 and P5 (both planned) | nothing new if the planned System Design Part 5 comes first; otherwise the serving arithmetic is written here or pointed to |
| G25 | Measure it | none: the ladder stops here | Alg: M16 reading an A/B test, M6 mean and spread. SD: R12 run it | held-out tests for generated text; checking that the tests never leaked into training; a model used as judge |

### Part 2 beside the ladder (G26 to G29), file 22

#### `22-beside.md` · G26, G27, G28, G29

| # | Card | Reuses | Written new |
|--:|---|---|---|
| G26 | Pictures from noise | Alg: M15 distributions (the bell), M7 random numbers, B11 guess and refine | putting noise in and taking it out; the schedule of steps |
| G27 | Pictures and words in one space | Alg: M9 vectors, map: law of cosines | learning pairs by contrast; searching one kind with another |
| G28 | Send each piece to a few experts | Alg: map: priority queue. SD: L16 hot keys do not spread, L7 the slowest one decides | the router; keeping the load even across experts |
| G29 | How it goes wrong | none shared; leans on SD L10 silence is ambiguous | all of it: fluent mistakes; instructions hidden in text the model reads; refusing, and checking |

---

## Reuse and new: the totals

Every card sorted by what the map says it stands on. The count of laws and rungs is the same as in the map: twenty-six laws, twenty-four rungs and eleven cards beside the ladder, sixty-one cards in all.

| Kind of card | Part 1 | Part 2 | Book |
|---|--:|--:|--:|
| Stands on both older books | 8 | 16 | 24 |
| Stands on the algorithms book only | 23 | 11 | 34 |
| Stands on the System Design book only | 0 | 1 | 1 |
| Stands on neither | 1 | 1 | 2 |
| All cards | 32 | 29 | 61 |

- **Both books (24):** A3, A5, A7, A13, A14, A17, A19, A22, G1, G5, G6, G8, G9, G10, G11, G14, G16, G18, G21, G22, G23, G24, G25, G28.
- **Algorithms book only (34):** A1, A2, A4, A6, A8, A9, A10, A11, A15, A16, A18, A20, A21, A23, A24, A25, A26, A27, A28, A29, A30, A31, A32, G2, G3, G4, G7, G12, G13, G15, G19, G20, G26, G27.
- **System Design book only (1):** G29.
- **Neither (2):** A12, which stands on A8, and G17, which is assembled from A20, A22, G5 and G7.

Three cards share nothing with the two older books and must be written whole: A12, G17 and G29. G29 leans on L10 for its idea but pulls in no program, picture or argument. Every other card pulls something in and also has something new, so the new work is spread over all sixty-one.

Where the weight falls. The Part 2 laws about bytes and steps (G6, G8, G9, G10, G11) and the serving rung G24 rely on the System Design book, and G24 and G10 rely on parts of it that are only planned. The laws of Part 1 and the rungs A15 to A21 mostly rely on the algorithms book alone.

## The first three cards to write

The first three are A1, A2 and A3, in order. They need no card that is not yet written. They reuse the vector, distance, mean and line-fit cards of the algorithms book, so they are cheap. A14, the first rung, scores itself with A3. Together they use three of the guess-box shapes of the System Design book: pick one, true or false, and two guesses. Each guess below is answered by a number that the card's own program prints.

**A1, An example is a row of numbers**

- **Guess box (pick one):** when three kinds of heating are coded 1, 2 and 3, a model that works with distances sees kind 1 as equally far from kinds 2 and 3, as twice as far from kind 3, or as not comparable at all.
- **Program:** it builds a short table of houses with two numbers and one kind, turns each house into a row twice, once with the kind as 1, 2 or 3 and once as zeros with a single 1, and prints the distance between every pair of kinds under both codings.
- **Picture:** the grid of boxes from the algorithms book, one row for each house and one column for each feature, with the zero-and-one columns shaded so that the eye sees each kind in its own column and every pair of kinds equally far apart.

**A2, Close in numbers means alike**

- **Guess box (true or false):** when one feature is in square metres and another is a room count, the house nearest to a given house stays the same after each feature is divided by its spread.
- **Program:** it computes the straight distance and the angle from one query row to every other row, before and after dividing each feature by its spread, and prints the nearest row each time, so that the change shows.
- **Picture:** points on two axes with a ring drawn around the query point, once with the axes as they are and once with the axes stretched to equal spread, so that a different point falls inside the ring; the distance and angle figures of the algorithms book are the base.

**A3, The loss is the average miss**

- **Guess box (two guesses):** for the five numbers 1, 2, 3, 4 and 100, name the one constant that makes the sum of the absolute misses smallest and the one that makes the sum of the squared misses smallest.
- **Program:** it tries a grid of constants on those five numbers, prints the total absolute miss and the total squared miss for each, names the winner under each measure (the middle value, 3, and the mean, 22), and then scores a fitted line on a tiny table by its mean squared miss.
- **Picture:** a scatter with a line through it and a vertical stub from each point to the line, each stub one miss, drawn a second time as squares for the squared miss; it is the line-fit picture of the algorithms book with the stubs added.

If the owner wants a model that learns on the page sooner, A4 can stand in the second place: A1, A3 and A4 give a row, a miss and a walk downhill, which is all that the first two rungs, A14 and A15, ask for. A2 then moves up to just before A17, the first rung that needs it.

## Front, back and the shelf

- **`00-front.md`** holds how to read the book: the idea above, the boxes, the two languages side by side, and the symbol table with the few new signs this book needs (a slope, a sum over examples, a mean). It also says what the book takes from the two older books.
- **`90-map.md`** is the plan of the whole book, built from the map: the laws and rungs of both parts with a state column, the shelf, and the size.
- **`zz-back.html`** is what was checked and what was not: the programs that were run, and the hidden checks that work the numbers out again.
- **At the level of the folder:** `book.json` (title, and kind names Law, Rung and a word the owner picks for the cards beside the ladder), `sources.csv` (sources of the story boxes) and `lib/snippets.md` (shared code: one integer random-number generator for both languages, a toy data maker and a small vector helper).
- **A maths shelf is optional.** The map says the maths that is new to this book is small: the slope with many knobs at once, the chain rule, chance given a clue, and the softmax. If the owner wants it as a file of its own, `80-maths.md` fits between the last chapter and the map without renumbering anything.

**The shelf of dated facts.** Seven facts about models of today go in the small fact boxes of the cards they touch, never in a law. Each is printed only with a named source and the date it was last checked; the map records that none has a source yet.

| Fact, in short | Fact box in |
|---|---|
| Today's large language models are mostly stacks of transformer blocks, and some send each piece to a few experts | G17, G28 |
| The usual range of tokenizer vocabulary sizes | G2 |
| Weights are served at reduced precision, and smaller copies run on personal machines | G8, G23 |
| One training accelerator holds a limited amount of fast memory, so a large model is split over many | G8, G18 |
| Leading models accept very long prompts | G6, G11 |
| Preference tuning comes in two families: one learns a reward model first, the other skips it | G20 |
| Most image generators clear noise away in many small steps, or use close variants of that idea | G26 |

## Open choices for the owner

1. **Depth.** The map asks whether each card is taught in full, or only mapped to the two books and to outside reading. This outline assumes in full, as in the System Design book.
2. **G24 and G10.** Both lean on parts of the System Design book that are planned and not written (P4 designs, P5 serving a language model). Decide whether the serving arithmetic is written here or pointed to.
3. **How a reused program enters this book.** Copied into a card, or kept once in `lib/snippets.md`: a question for the lead who builds it. This outline only marks what is reused.
4. **Numbers that match.** The two languages must print the same numbers unless a card says why not (A11 shows floats differing on purpose). That means rounded prints and one shared integer generator, and toy sizes for G17 and G18 so that they run in plain Java and Python with no outside library.
5. **Links between cards of this book.** The map names only a few (A12 on A8, G15 on A32, G17 on four cards, G20 on G13). The full list of which laws each rung stands on is set when each card is written.
