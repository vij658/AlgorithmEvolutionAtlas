<!-- V2 · 2026-12-29 12:52 CST -->
# Atlas 2.0: the three books, contents and status

Checked against branch atlas-2-0 (commit 3b0ec6db) on Tuesday 29 December, after the Duet shelf sources were merged. A program compared every title and number below with the chapters and the map in the repo, and found no differences.

**Complete** means the chapter text is written, built and checked. **Planned** means it is only listed, mapped or outlined.

## Status at a glance

- **Book 1, The Axioms and Layer 1: written as far as planned for now.** 27 axioms, 16 maths-shelf cards, 14 problems, 11 block cards and 2 interludes are done, and the check passes (330 examples). Waiting: Problems 15 to 20, paused by you, and 37 more Layer 1 blocks that are only mapped in a table.
- **Book 2, System Design Atlas: 28 of about 40 cards written.** All 16 laws and all 12 rungs are done. The latest build, Sample 7, has 353 pages, and all 87 examples print the same numbers in Java and Python. Waiting: the Part 4 designs, the optional Part 5 and the shelf of 8 dated facts.
- **Book 3, The AI book: planned, no card written yet.** In the repo: the one-page map of 61 cards, the outline, sources for the 7 shelf facts and a list of 13 links that are only analogies. The first cards to write are A1, A2 and A3.
- **Waiting on you:**
  - How deep the AI book goes: every card taught in full (the outline assumes this) or only mapped to the two older books and to outside reading.
  - Where the serving arithmetic lives. Two AI cards, G10 and G24, lean on System Design Part 4 and Part 5, which are not written.
  - Whether AI and Gen AI stay as one book in two parts, as mapped.
  - When Problems 15 to 20 come back.
  - Yes or no on the System Design plan, including the Part 4 list of designs, which you may change.

## Book 1: The Axioms and Layer 1 (algorithms)

### Front matter (complete)
- How to read this book: the boxes, Java and Python side by side, the symbols, the layout
- Python and Java on one page

### Part 1, Counting and arithmetic (complete)
1. Add
2. Subtract
3. Zero
4. Multiply
5. Distributive law
6. Regroup and reorder
7. Divide with remainder

### Part 2, How numbers are written (complete)
8. Positional notation
9. Base two
10. Fixed-width integer
11. Floating-point number
12. Character code

### Part 3, Deciding (complete)
13. Compare
14. Order is transitive
15. Branch
16. Boolean logic
17. Gates
18. Bitwise operations

### Part 4, Flow (complete)
19. Variable
20. Repeat
21. Stop early
22. Call

### Part 5, Memory (complete)
23. Numbered box
24. Reference
- Interlude A: Meet the containers
- Interlude B: Same or different?

### Part 6, Reasoning tools (complete)
25. Pigeonhole
26. Induction
27. Counting steps

### The maths shelf (complete, 16 cards)
M1 Exponents · M2 Logarithms · M3 Factorials and counting · M4 How fast the work grows · M5 Hex and base 64 · M6 Mean, median and spread · M7 Random numbers and entropy · M8 Sets · M9 Vectors · M10 Matrices · M11 Graphs · M12 Fitting a line · M13 Modular arithmetic · M14 Probability basics · M15 Distributions · M16 Reading an A/B test · Where each maths tool lives

### Problems that stand on the axioms alone (complete, 1 to 14)
1. Add Two Integers
2. Convert the Temperature
3. Calculate Delayed Arrival Time
4. Find Closest Person
5. Type of Triangle
6. Fizz Buzz
7. Categorize Box According to Criteria
8. Maximum Containers on a Ship
9. Account Balance After Rounded Purchase
10. Power of Three
11. Factorial Trailing Zeroes
12. Excel Sheet Column Number
13. Sum of Digits in Base K
14. Number Complement

### Layer 1: the building blocks, 11 cards (complete)
1. Accumulator
2. Even or odd
3. Divisibility
4. How many fit, and round up
5. Digit extraction
6. Assemble from digits
7. Carry
8. Lowest set bit trick
9. Power of two check
10. Binary doubling
11. Guess and refine

### Problems 15 to 20 (planned, paused)
15. Power of Two
16. Number of 1 Bits
17. Reverse Integer
18. Sum of Two Integers
19. Pow(x, n)
20. Sqrt(x)

### The other 37 blocks of Layer 1 (planned, mapped in a table only)
The registry lists 49 blocks at this level. The 11 cards cover 12 of them. The other 37 are described in one table in the book and have no card of their own yet.
- Holding things: sort the row, direct-address table, grid of boxes, scan the row, index arithmetic, bits as flags, priority queue, sorted set, Union-find with path compression, swap two boxes, linked node
- Numbers, remainders and sums: modular arithmetic, sum of 1 to n, numbers with d digits, Long division to decimal digits, geometric series, Polynomial hashing
- Bits: xor cancels itself, Gray code generation, Gray code math, Reverse bits, Bitwise AND of range
- Reasoning, searching and counting: intervals overlap, recursion, monotone predicate, Inclusion-exclusion, pair largest with largest, amortized cost, Nim game theory, Rejection sampling, Intersection of two lists, Gradient descent
- Shapes and distances: Manhattan distance by sum and difference, lines through a square, Pythagorean theorem, law of cosines, Polygon area (shoelace)

### Back matter (complete)
- Where each card sits in the Atlas
- What was checked, and what was not

## Book 2: System Design Atlas

### Front matter (complete)
- How to read this book

### Part 1, Numbers you can feel (complete, 8 laws)
1. Rate, time, amount
2. Distance costs time
3. Little's law
4. Queues explode near full load
5. Parts in a row multiply their uptime
6. Copies side by side multiply their downtime
7. Fan out to many, and the slowest one decides
8. The part that cannot be split caps the speed-up

### Part 2, How machines that only talk behave (complete, 8 laws)
9. Failure is normal at scale
10. Silence is ambiguous
11. There is no shared clock
12. Same order, same state
13. Quorums overlap
14. A partition forces a choice
15. Retries need idempotency
16. Hashing spreads keys, and hot keys do not spread

### Part 3, The ladder (complete, 12 rungs)
1. One box
2. Two tiers and an object store
3. A pair behind a balancer
4. Copies nearby
5. Several zones
6. Split the data
7. Precompute what readers want
8. Survive partial failure
9. Agree on one history
10. Services and cells
11. A second Region
12. Run it

### Part 4, Designs (planned, six to eight)
A first list, which you may change:
- A URL shortener
- An API rate limiter
- A news feed
- A chat service
- A hot partition
- A retry storm
- Two primaries after a network split
- Serving a model under load

### Part 5, The arithmetic of serving a language model (planned, optional)
- Requests in flight, memory per request and the effect of batching. Whether this part teaches the content or only points to other books is decided later.

### The shelf (planned, 8 dated facts about one cloud)
- Regions and zones · durability is not availability · who secures what · a deny beats an allow · every call is an API with limits · you pay for what you meter · the control plane and the data plane · only documented guarantees count

### Back matter (complete)
- The plan for the whole book
- What was checked, and what was not

Size: 28 of about 40 cards written.

## Book 3: The AI book (all planned; no card written yet)

In the repo today:
- The one-page map: 61 cards (32 AI, 29 Gen AI) and what each shares with the two older books.
- The outline: the files to write, from 00 to 22 with a plan page and a back page, and the first three cards, A1 to A3, in detail.
- Sources for the seven shelf facts: three checked in full and four in part. One of them, how long a prompt can be, is true but understates the top end now (one maker reports millions of pieces), so it needs rewording before it is printed.
- A list of 13 map links that are only analogies, so those cards would stand even without the System Design book.

### Front matter (planned)
- How to read this book: the idea of a model as a function with knobs, the boxes, the two languages side by side, the symbols, and what the book takes from the two older books

### Part 1, AI: laws (planned, A1 to A13)
A1 An example is a row of numbers · A2 Close in numbers means alike · A3 The loss is the average miss · A4 Go downhill to find the low point · A5 Blame flows backward along the chain · A6 A chance is a count of ways, weighted · A7 The best guess makes the data least surprising · A8 The training score flatters · A9 Too simple or too jumpy · A10 Room grows faster than data · A11 Floats drift, so compute in a safe order · A12 Every learner assumes something · A13 Training cost is data times knobs times passes

### Part 1, AI: the ladder (planned, A14 to A25)
A14 Predict the average · A15 A straight line · A16 A squashed line · A17 Ask the neighbours · A18 A tree of questions · A19 Many trees · A20 A hidden layer · A21 Share the knobs across the picture · A22 Keep deep networks steady · A23 Hold it back · A24 Learn without labels · A25 Learn from reward

### Part 1, AI: beside the ladder (planned, A26 to A32)
A26 Search a space of states · A27 Play against someone · A28 Rules that must all hold · A29 A simple chance model · A30 Hidden states in a sequence · A31 Count the right and wrong kinds · A32 Words as points

### Part 2, Gen AI: laws (planned, G1 to G13)
G1 A sequence's chance is a chain of next-piece chances · G2 Text becomes numbers in pieces · G3 Predicting is compressing · G4 Temperature reshapes the chances · G5 Attention is a soft lookup · G6 Attention costs the square of the length · G7 Order must be written in · G8 A model's size is knobs times bytes each · G9 Each new piece reads every weight once · G10 Batching shares the read · G11 The cache trades memory for speed · G12 Scale helps along a smooth curve · G13 A preference is a comparison, not a score

### Part 2, Gen AI: the ladder (planned, G14 to G25)
G14 A table of counts · G15 Learned word vectors · G16 A running state · G17 The transformer block · G18 Pretrain on a big corpus · G19 Tune on asked-and-answered · G20 Tune on preferences · G21 Fetch, then answer · G22 Tools in a loop · G23 Make it small · G24 Serve it · G25 Measure it

### Part 2, Gen AI: beside the ladder (planned, G26 to G29)
G26 Pictures from noise · G27 Pictures and words in one space · G28 Send each piece to a few experts · G29 How it goes wrong

### Back matter (planned)
- The shelf of seven dated facts (sources found; each is printed only with a named source and its date)
- The plan for the whole book
- What was checked, and what was not
- Optional: a small maths shelf of its own (the slope with many knobs, the chain rule, chance given a clue, the softmax)

## What changed since V1
- Duet's shelf sources and its list of analogy links are now merged into atlas-2-0. V1 said they were still on a branch.
- No title or number in V1 was wrong.
- The front and back pages are named as the books print them.
- Counts, check results, the shelf finding and the waiting list are new.
