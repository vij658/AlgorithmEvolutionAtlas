<!-- V1 · 2026-12-29 10:54 CST -->
# The AI book: a one-page map

This page is a plan, not a promise. It lists the cards of one book in two parts, AI and then Gen AI, and for each card it says which card of the algorithms book (the folder `book-v2`) and which law or rung of the System Design book (the folder `book-sd`) it stands on. Everything here can change, and the owner decides.

## The mental model first

**A model is a function with knobs.** It takes a row of numbers and gives back a number, or a row of chances. Learning is turning the knobs so that one number, the average miss on the examples we have, gets smaller. The hope, which has to be checked and never assumed, is that the miss also stays small on examples we have not seen.

**Gen AI is the same machine aimed at one task:** guess the next piece of a sequence. Writing a paragraph, a program or a picture is that guess made again and again, each time with what was just made added to the input. Everything else in Part B is about making the guess good, cheap to run, and useful to a person.

**What to keep in your head, and what to derive.** Keep the few laws: a miss you can average, a slope you can follow downhill, a chance that is a product of smaller chances, and the arithmetic of bytes and steps. Derive the rest. The names of models, their sizes and their prices go on the shelf at the end, each with its date, because facts go out of date and laws do not.

## How to read the map

The book is written the way the System Design book is: **laws first, then a ladder.** A law is a short truth that a small program in Java and Python can check by running it. A rung is one design, added to the ladder only because a number or a picture shows that the rung before it has broken. After each ladder come a few cards that stand beside it.

Each row gives:

- **Algorithms book:** `Ax n` is axiom n, `M n` is card n of the maths shelf, `B n` is block n of Layer 1, and `map:` names a block from the map of the other blocks at the end of Layer 1.
- **System Design book:** `L n` is law n, `R n` is rung n of the ladder, `P4` and `P5` are the planned parts on designs and on serving a language model. "none" means the card does not lean on that book.
- **Shared:** what the card reuses from those books: a program, a picture or an argument, pulled in rather than written again.
- **New:** what must be written for this book.

## Part A: AI

### Laws (thirteen)

| # | Law | In one line | Algorithms book | System Design book | Shared | New |
|--:|---|---|---|---|---|---|
| A1 | An example is a row of numbers | Every input, a house, a photo or a word, becomes a vector of features before any learning starts. | M9 vectors, Ax 23 numbered box, map: grid of boxes | none | the vector card and the grid of boxes | features and labels; coding a category as a row of zeros with one 1 (from Ax 12 character code) |
| A2 | Close in numbers means alike | Similarity is a distance or an angle between two vectors. | M9 vectors, map: Pythagorean theorem, map: law of cosines | none | the distance and angle programs | the dot product as a score of likeness; scaling features so that no one feature drowns the rest |
| A3 | The loss is the average miss | Learning needs one number to make small, and it is the mean of the misses. | M6 mean and spread, M12 fitting a line | L1 rate, time, amount (an average over many) | the miss at each point from M12 | squared miss and log miss; why the choice of miss changes the answer |
| A4 | Go downhill to find the low point | Follow the slope of the loss a small step at a time, and shrink the step when it stops helping. | map: gradient descent, B11 guess and refine | none | the gradient descent block | a slope for every knob at once (partial slopes); the step size and what goes wrong when it is too big |
| A5 | Blame flows backward along the chain | The slope of a chain of steps is the product of the slopes of its links, so it can be passed back one link at a time. | Ax 22 call, map: recursion | L5 parts in a row multiply | the product along a chain from L5 | the chain rule; reverse-mode differentiation, by hand on a graph of four nodes |
| A6 | A chance is a count of ways, weighted | Bayes' rule turns what we see into what we should now believe. | M14 probability, M15 distributions | none | counting the ways from M14 | conditional chance; Bayes' rule on a test for a rare condition |
| A7 | The best guess makes the data least surprising | Choose the knobs that give the data we saw the highest chance; logs turn the product of chances into a sum. | M2 logarithms, M14 probability, Ax 11 floating-point number | L5 parts in a row multiply (products of many chances shrink fast) | logs and the float card | likelihood; why a product of many small chances runs out of float, and the log that saves it |
| A8 | The training score flatters | A model must be judged on examples it never saw, because a flexible model can memorise. | M12 fitting a line, M16 reading an A/B test | none | luck against a real gap from M16 | training, checking and test sets; the overfitting curve |
| A9 | Too simple or too jumpy | Error splits into a part from a wrong shape and a part from chasing noise, and fixing one feeds the other. | M6 mean and spread, M15 distributions | none | spread from M6 | the bias and variance split, shown by refitting on fresh samples |
| A10 | Room grows faster than data | Each new feature multiplies the space to cover, so nearest points stop being near. | M1 exponents, M4 how fast the work grows | none | the growth curves | volume in many dimensions; why distances all look alike there |
| A11 | Floats drift, so compute in a safe order | A sum of many small floats loses digits, and a softmax of big numbers overflows unless it is shifted first. | Ax 11 floating-point number, Ax 10 fixed-width integer | none | the float card and its seam | the shift before the exponent (log-sum-exp); fewer bits for speed and what they cost |
| A12 | Every learner assumes something | No method wins on every problem; each wins where its assumption fits the world. | none (stands on A8) | none | none | the idea of a built-in assumption, shown with two learners on two worlds |
| A13 | Training cost is data times knobs times passes | Count the steps of learning the way the algorithms book counts the steps of a loop. | Ax 27 counting steps | L1 rate, time, amount; L8 the part that cannot be split | step counting and the time sum | multiply-adds per example; how the cost moves when data, size or passes double |

### The ladder (twelve rungs)

One invented task, predicting from a table and then from pictures, solved by a model that grows one rung at a time.

| # | Rung | In one line, and what breaks it | Algorithms book | System Design book | Shared | New |
|--:|---|---|---|---|---|---|
| A14 | Predict the average | The plainest model ignores its input; it breaks because it gives every example the same answer. | M6 mean and spread | R1 one box (the simplest design that works) | the mean program | the baseline every later rung must beat |
| A15 | A straight line | A weighted sum of the features; it breaks when the answer is yes or no. | M12 fitting a line, map: gradient descent | none | the line fit and its nudge | many features at once; the closed form against the downhill walk |
| A16 | A squashed line | Squash the sum into a chance between 0 and 1; it breaks on XOR, which no straight line can split. | Ax 15 branch (the boundary picture), Ax 17 gates (the XOR picture) | none | the boundary and XOR figures | the squashing curve; the log miss for yes-or-no |
| A17 | Ask the neighbours | Keep every example and let the nearest ones vote; it breaks on time per question and in many dimensions. | map: priority queue, map: scan the row, M9 vectors | L1 rate, time, amount (cost per question) | the priority queue for the k nearest | the vote; the choice of k; the cost that moves from training to asking |
| A18 | A tree of questions | Split the data with one yes-or-no test after another; it breaks by fitting every quirk. | Ax 15 branch, map: recursion, map: monotone predicate | none | recursion and the threshold search | choosing the best split; purity measures |
| A19 | Many trees | Average many trees grown on resampled data, or add trees that fix the last one's misses; it breaks when features must be hand-made. | M7 random numbers, map: rejection sampling | L6 copies side by side multiply their downtime (independent errors cancel) | random draws from M7 | bagging and boosting; why averaging helps only when the errors are not alike |
| A20 | A hidden layer | Bends added together make any shape, so a layer of kinks learns its own features; it breaks on pictures, where it has too many knobs. | Ax 15 branch (the max(0, x) picture) | none | the kink figure | layers, kinks between them, and A5 run on a real network |
| A21 | Share the knobs across the picture | Slide one small set of weights over every place in the image; it breaks when the network gets deep and stops learning. | map: index arithmetic, map: scan the row, map: grid of boxes | none | sliding a window over a row | convolution; pooling; the knob count against A20 |
| A22 | Keep deep networks steady | Add each layer's input to its output, keep the numbers in range, and start the knobs at a sensible size; it breaks by memorising. | Ax 11 floating-point number | L5 parts in a row multiply (slopes shrink or grow along the chain) | the product along a chain | skip connections; normalising; vanishing and exploding slopes |
| A23 | Hold it back | Penalise big knobs, drop parts at random, and stop when the check score turns; it breaks because labels are dear. | Ax 21 stop early, M7 random numbers | none | the stop-early axiom | weight decay; dropout; the early stop read from A8's curve |
| A24 | Learn without labels | Find groups and main directions in the data itself; it breaks because it never acts in the world. | M10 matrices, B11 guess and refine | none | matrices and guess and refine | k-means; the main directions of a cloud of points |
| A25 | Learn from reward | Try, score the result, and lean toward what paid; the ladder of Part A stops here, and Part B starts. | M14 probability, M16 reading an A/B test, B11 guess and refine | none | chance and the A/B card | the try-or-use dilemma on many slot machines; value of a state |

### Beside the ladder (seven)

| # | Card | In one line | Algorithms book | System Design book | Shared | New |
|--:|---|---|---|---|---|---|
| A26 | Search a space of states | Many problems are a walk on a graph from a start to a goal, and a good guess of the distance left makes the walk short. | M11 graphs, map: priority queue | none | graphs and the priority queue | breadth-first, depth-first and guided search; a guess that never overestimates |
| A27 | Play against someone | Look ahead, assume the other side plays its best, and cut branches that cannot matter. | map: recursion, map: Nim game theory | none | recursion and Nim | minimax; cutting branches early |
| A28 | Rules that must all hold | Fill in unknowns so that every rule is met, and let each choice shrink the others' options. | Ax 16 Boolean logic, Ax 17 gates | none | Boolean logic | constraints and propagation; a small puzzle solved both ways |
| A29 | A simple chance model | Assume features are independent given the answer, and Bayes' rule does the rest. | M14 probability | none | counting the ways | the naive model; when the independence assumption hurts |
| A30 | Hidden states in a sequence | A hidden state moves by chance and shows a clue at each step; the best path through the states is found one step at a time. | M10 matrices, M14 probability, M11 graphs | none | matrices and graphs | chains of states; the best-path table |
| A31 | Count the right and wrong kinds | Accuracy hides the rare case, so count hits, misses and false alarms apart. | M16 reading an A/B test, map: inclusion-exclusion | none | the A/B card | the table of four counts; precision and recall; the trade along a threshold |
| A32 | Words as points | Learn a vector for every word or item, so that alike things land near each other. | M9 vectors, map: direct-address table | none | the lookup table and vectors | an embedding table; the bridge to Part B |

## Part B: Gen AI

### Laws (thirteen)

| # | Law | In one line | Algorithms book | System Design book | Shared | New |
|--:|---|---|---|---|---|---|
| G1 | A sequence's chance is a chain of next-piece chances | The chance of a whole text is the product of the chance of each piece given the pieces before it. | M14 probability, Ax 4 multiply | L5 parts in a row multiply | the product along a row | the factorisation; why one bad piece sinks the whole text's chance |
| G2 | Text becomes numbers in pieces | Start from letters or bytes and keep merging the most common neighbouring pair into a new piece. | Ax 12 character code, B1 accumulator, map: direct-address table | none | the character code and the counting loop | the merge rule; the vocabulary; a toy tokenizer on a toy text |
| G3 | Predicting is compressing | A model that guesses well needs few bits per piece, and the bits per piece are its log miss in base two. | M2 logarithms, Ax 9 base two, M7 random numbers and entropy | none | logs and entropy | cross-entropy as bits; perplexity |
| G4 | Temperature reshapes the chances | Divide the scores before the softmax to make choices bolder or safer, and keep only the top few to stay on track. | M7 random numbers, M15 distributions, map: priority queue | none | random draws and the top-k queue | softmax; temperature; top-k and top-p sampling |
| G5 | Attention is a soft lookup | A query is compared with every key, and the answer is a blend of the values, weighted by how well each key matched. | Interlude A (a map finds a value by its key), M9 vectors, M10 matrices | L16 hashing spreads keys (the hard lookup it softens) | the map container and the dot product | queries, keys and values; heads |
| G6 | Attention costs the square of the length | Every piece looks at every earlier piece, so doubling the length about quadruples the work. | Ax 27 counting steps, M4 how fast the work grows, map: sum of 1 to n | L1 rate, time, amount | the step count and the sum of 1 to n | the masked triangle of pairs; what long prompts cost |
| G7 | Order must be written in | Attention alone does not see order, so each place gets its own mark, often a turn on a ring. | Ax 8 positional notation, M13 modular arithmetic, M10 matrices | none | positional notation and the ring | position marks; turning pairs of numbers by an angle that grows with the place |
| G8 | A model's size is knobs times bytes each | Memory needed is the number of weights times the bytes of each weight. | Ax 10 fixed-width integer, Ax 11 floating-point number | L1 rate, time, amount; R1 one box (what fills first) | the number boxes | the size sum at 32, 16, 8 and 4 bits |
| G9 | Each new piece reads every weight once | Writing one piece moves the whole model through memory, so memory speed, not arithmetic, sets the ceiling. | Ax 27 counting steps | L1 rate, time, amount; L4 queues explode near full load | the time sum | bytes moved per piece; the ceiling of pieces a second |
| G10 | Batching shares the read | Serve many requests in one pass so each weight read does many jobs, and pay for it in waiting. | map: amortized cost, Ax 27 counting steps | L3 Little's law, L4 queues explode near full load, L7 the slowest one decides | Little's law and the queue programs | throughput against latency for a batch |
| G11 | The cache trades memory for speed | Keep each earlier piece's keys and values so they are not computed again; the cache grows with every piece and every user. | map: direct-address table, Ax 23 numbered box | R7 precompute what readers want | the precompute rung's argument | the cache size sum; when it, not the weights, fills memory |
| G12 | Scale helps along a smooth curve | Loss falls along a power of compute, data and size, which is a straight line on log scales; the constants are cited, not derived. | M1 exponents, M2 logarithms, M12 fitting a line | none | the line fit, on logs | reading a log-log line; splitting compute between size and data |
| G13 | A preference is a comparison, not a score | People can say which of two answers is better, and those votes can be turned into scores, but they can also go round in a circle. | Ax 13 compare, Ax 14 order is transitive (the rock-paper-scissors picture) | none | the cycle figure | pairwise votes to scores; what a vote cannot say |

### The ladder (twelve rungs)

One invented assistant that answers questions about a small library of notes, grown one rung at a time.

| # | Rung | In one line, and what breaks it | Algorithms book | System Design book | Shared | New |
|--:|---|---|---|---|---|---|
| G14 | A table of counts | Guess the next word from how often it followed the last few; it breaks on any context it never saw, and the table explodes. | B1 accumulator, map: direct-address table, map: polynomial hashing | L16 hot keys do not spread (a few words carry most of the counts) | counting and hashing a sequence | n-gram counts; smoothing |
| G15 | Learned word vectors | Learn A32's vectors from which words stand near each other; it breaks because one vector a word ignores its sentence. | M9 vectors, map: gradient descent | none | A32 and gradient descent | learning from neighbours; analogies as vector sums |
| G16 | A running state | Read the text one piece at a time and carry a state forward; it breaks on long range and because it cannot be trained in parallel. | B1 accumulator (one thing in the pocket) | L8 the part that cannot be split caps the speed-up | the accumulator | recurrence; fading memory |
| G17 | The transformer block | Attention, then a small network, each with a skip connection, stacked; it breaks until it has seen a great deal of text. | none directly (stands on A20, A22, G5 and G7) | none | A20 and A22 | the block, drawn and run at toy size |
| G18 | Pretrain on a big corpus | Train the stack on G1's guess over a large pile of text across many machines; it breaks because it continues text rather than follows asks. | Ax 27 counting steps | L1, L8, L9 failure is normal at scale, L12 same order, same state | the failure and agreement laws | data-parallel training; checkpoints; A13 at full size |
| G19 | Tune on asked-and-answered | Train further on examples of a request and a good reply; it breaks because it cannot tell good from better. | M16 reading an A/B test (through A8) | none | the held-out check | instruction data and its format |
| G20 | Tune on preferences | Learn from G13's votes, with a reward model or directly from the pairs; it breaks because what it knows is frozen and unsourced. | Ax 13 compare, M14 probability | none | G13 | reward models; direct preference tuning; drifting too far from the start |
| G21 | Fetch, then answer | Find the passages nearest the question and put them in the prompt; it breaks because it can read but not act. | M9 vectors, map: priority queue, map: sorted set | L7 the slowest one decides, R7 precompute what readers want, L16 hashing spreads keys | the top-k queue and the precompute rung | chunking; a vector index; citing the passage used |
| G22 | Tools in a loop | Let the model call functions, read the result and decide again until it is done; it breaks on cost and on waiting. | Ax 22 call, Ax 20 repeat, Ax 21 stop early | L10 silence is ambiguous, L15 retries need idempotency | the call and loop axioms; the retry law | tool calls; a step limit; text a tool returns treated as data, never as orders |
| G23 | Make it small | Fewer bits a weight, a smaller student taught by a bigger one, or weights cut away; it breaks when quality has to be proved. | Ax 10 fixed-width integer, Ax 11 floating-point number | L1 rate, time, amount | the number boxes | quantising; distilling; what is lost and how to see it |
| G24 | Serve it | Batch requests, keep caches, and run many copies behind a balancer; it breaks when nobody can say whether it is good. | map: amortized cost | L3, L4, L6, L7, R3 a pair behind a balancer, R10 services and cells, P4, P5 | the serving laws and rungs | the planned Part 5 of the System Design book, written here or pointed to |
| G25 | Measure it | Test on held-out tasks, check that the tests were not in the training text, and compare versions fairly; the ladder stops here. | M16 reading an A/B test, M6 mean and spread | R12 run it | the A/B card | test sets for generation; leakage; one model judging another |

### Beside the ladder (four)

| # | Card | In one line | Algorithms book | System Design book | Shared | New |
|--:|---|---|---|---|---|---|
| G26 | Pictures from noise | Learn to remove a little noise, then start from pure noise and remove it step by step. | M15 distributions (the bell), M7 random numbers, B11 guess and refine | none | the bell and random draws | adding and removing noise; the step schedule |
| G27 | Pictures and words in one space | Train two encoders so that a picture and its caption land near each other. | M9 vectors, map: law of cosines | none | the angle program | pairing by contrast; search across kinds |
| G28 | Send each piece to a few experts | Many small networks, and a router that sends each piece to the best few, so only part of the model works per piece. | map: priority queue | L16 hot keys do not spread, L7 the slowest one decides | the top-k queue and the hot-key law | routing; keeping the experts evenly loaded |
| G29 | How it goes wrong | Fluent is not true, and text the model reads can carry orders it should not follow. | none | L10 silence is ambiguous | none | confident errors; injected instructions; refusing and checking |

## The shelf: dated facts

These are facts, not laws. Each carries the date it was last checked and must be checked again against a named source before it is printed. No law above leans on them.

| Fact | Checked |
|---|---|
| Most large language models are built from stacked transformer blocks, and some of them route each piece to a few experts. | 2026-12-29, from general knowledge; source to be named |
| Common tokenizers have vocabularies of tens of thousands to a few hundred thousand pieces. | 2026-12-29, from general knowledge; source to be named |
| Weights are commonly served at 16 or 8 bits, and 4-bit copies are common on a personal machine. | 2026-12-29, from general knowledge; source to be named |
| One training accelerator holds tens of gigabytes of fast memory, so a large model is split across many. | 2026-12-29, from general knowledge; source to be named |
| Leading models accept prompts of hundreds of thousands of pieces. | 2026-12-29, from general knowledge; source to be named |
| Preference tuning is done both with a learned reward model and with direct methods that skip it. | 2026-12-29, from general knowledge; source to be named |
| Image generators mostly remove noise step by step, or use close relatives of that method. | 2026-12-29, from general knowledge; source to be named |

## Size

Sixty-one cards: Part A has 32 (thirteen laws, twelve rungs and seven beside the ladder), and Part B has 29 (thirteen laws, twelve rungs and four beside the ladder). No card is written yet. The new maths this book needs that the algorithms book does not have is small: slopes of a function of many knobs, the chain rule, conditional chance and the softmax. It could become a short maths shelf of its own.

**The owner decides whether this book teaches each card in full, or only maps it to the two books and to outside reading.**
