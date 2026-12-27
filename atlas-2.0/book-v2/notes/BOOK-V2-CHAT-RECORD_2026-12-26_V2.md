<!-- V2 · 2026-12-26 20:29 CST -->

# About this record

Version V2, 2026-12-26 20:30 CST. It replaces V1 (20:05), which stays in this folder as it was. This record covers the second book (the redo of the axioms, Layer 1 and the first 20 problems as a reading book), from the owner's order of Saturday 26 December 2026 at 15:08 to the delivery of edition V7 at 20:30 that evening. His last message in it is the one of 20:00. It was written because the owner asked, at 19:47, to check in everything: the versions, the chats and the decisions.

It holds three things: what the owner asked (Part 1), what was decided and why (Part 2), and every file with its version (Part 3). Parts 4 and 5 say where the work stands and what is still open.

The owner's words are quoted as this session holds them, typing slips included. For some older messages only pieces survive, and those are marked "kept in part". Text he pasted from other sources (two video transcripts, a video summary and a usage page) is not copied here. Left out on purpose: the Duet pause, usage, and the failure book, which have their own records.

# Part 1. What the owner asked, in order

## Standing review comments of 20 and 21 December (condensed)

The owner read the first book (V1 of 20 December) and sent review comments over several messages. They still apply to the redo. In my words:

- An axiom is a fundamental that depends on nothing; it is counted as one step, not described as "a single move".
- "Breaks when" must be concrete: a real input and a real output, never a vague warning.
- Show maths as maths, not only in words, and give each axiom a small story of how people came to need it (the Ariane 5 case was the first example).
- Facts that change with the language or machine get their own box colour; the logic stays the same in every language. Every box kind has its own colour.
- Compare starts from a plain if and else; max and min are shown for int, with long left out.
- Lists such as "Used by" and "Problems" collapse on the screen version.
- The book is also a frame for the owner's further learning: AI (a master's course) and system design.
- He wants "basic blocks" that show what to keep in memory and what can be derived.

Pieces of those messages kept word for word:

> show this . six groups of seven are forty-two(7i+7i+1+7i+2+7i+3.....). where i shows that these 7s are different. show me first.

> too vague. simplify. either we explain this with math or in simple english.

> you need to talk about a simple if else here. compare ...

> too vague and one more than the largest becomes the smallest

> but a fact about . highlight facts. ... facts changes with different languages, but logic remains the same.

> i want to learn basics blocks which will show what I should keep in memory and what I can derive ... as I practise I will get faimiliar with these three.

> generate the axioms and layer 1 only, as i read i will give more comments.

## 2026-12-26 15:08, the main order (kept word for word)

> Usage credits I want you to redo upto layer 1, first 20 problems(a. redo the axioms, b. read all the comments below c. each concepts needs in depth explanation, d. wherever expalining math in english always add math notations e. re-oder the axioms and problem list for simplification). read my comments, I went through the book. we need to alter. while problems are vast, which is what i want. i plan to use it like this, 1. I want to read this as a book in boox tab x device. 2. each code should be simple to read, if intoducing a java function, it needs a short dec on how it works. 3. as a book, its impoosible to go back to layer 1() or read the older methods, its ok to have a comment, but copy paste that method and show the reader that it is from axiiom/layer 1. 4. the code should be simple to read with comments and the outputs should be shown as a progression, but keep the simple, no need of complex jargons. 5. i like the concept of building upon but when i read the code lot of struggles because i am not able to relate to it. 6. the concept is to read merrily instead of breaking the head. 7. each axioms and layer1 needs deep explanations 8. problems needs deep comments and how it works. 7 times 7. And show rinds

It went on with a list of requests under the heading "Show how programming handles these". In my words, in his order:

- why counting starts from 0 (the first index);
- what happens when you divide by zero;
- putting an int into a float;
- a float losing its decimals when the box is an integer, with a picture of boxes and squares;
- Java and Python compared side by side, with a short introduction to data structures;
- compare as a basic component, equals and hashCode, and the sign that `Integer.compare(a, b)` returns;
- the odometer that rolls over to zero: find another picture for wrap-around;
- base two as an axiom, up to 2 to the power 10, with MB and GB;
- bit-shift tricks in a part that can be folded away;
- "switching circuits obey the same algebra" as an expandable column;
- the PDF with one axiom per page, like colourful one-page cards, each with a small diagram;
- start the branch of I-L0009 with the AI claim, and verify the claim;
- replace the bulky box with a small maths example with a triangle;
- Boolean logic as a core concept, and another axiom for xor, nor and the other gates.

## 2026-12-26 15:38

> boox tab x c

> do epub and pdf

## 2026-12-26 16:23 (the two pasted transcripts are not copied)

> I will read and give you comments for what you have generated. . do this next, dont pause on your current if you read this. this math should be the same way, but keep it short and explian these will be coming later or forms the basic idea of coding but math gives the base. include a section of these, pasted the transcript. after axioms, or include yhese in next math section.

## 2026-12-26 16:53 (the pasted video summary is not copied)

> this is for next iteration. give me the pdf and ebub once you are doen. in math or in next chapters, i want to include topics like below, think in terms of this, i can do coding, but not understanding the basics of wht i am doing will hurt me .

The pasted text listed, in my words: counting and combinatorics (how many passwords, how many paths), logarithms and exponentials (why binary search needs about 20 steps for a million items, how growth explodes), modular arithmetic (hash buckets, cycles, overflow), probability basics (weighted load balancing, average-case cost, sampling), and a sensible order in which to learn them. A second item asked for distributions, "normal and alpha-beta", as an everyday skill for reading A/B test results, forming hypotheses across iterations and debating feature choices.

## 2026-12-26 19:42

> AXIOM 9 · HOW NUMBERS ARE WRITTEN
> Base two - note this for now, when talking bases, we need to show real world in general operates on base 10.

## 2026-12-26 19:47

> lets pause on the problems and keep going with the next chapters, so far i like it. keep going. check in first with whatever you have incuding all the versions, chats, decisions we mad.

## 2026-12-26 20:00

> ?

# Part 2. Decisions

1. **Scope (15:08).** Redo the axioms, Layer 1 and the first 20 problems as a book for a colour e-ink tablet (Boox Tab X C), delivered as PDF and EPUB (15:38).
2. **One card per page.** Every axiom, block and problem is a card that starts a new page and has its own part colour. The book has Parts 1 to 6 for the axioms, a yellow maths shelf, a grey part for problems that need only axioms, and a tan part for Layer 1.
3. **Reading rules (15:08, items 2 to 8).** Code stays simple. A new Java function or piece of syntax gets a short "new in Java" box that says how it works, and a "new in Python" twin. A method taken from an earlier card is copied into the code with a label that says which card it came from, because a reader on paper cannot flip back. Outputs are shown as a progression in plain words. Names reuse the shapes of the axioms (`row`, `total`, `count`, `n % 10`).
4. **Every output is real.** The builder runs each Java and Python example and prints what really came out. If the two outputs differ the example is flagged and the page says "Java prints" and "Python prints". A hidden check on each card compares the card's claim with a brute-force run and must print OK.
5. **"In symbols".** Wherever maths is explained in words, a lilac line gives the same thing in symbols.
6. **The 27 axioms, in this order.** Part 1 Counting and arithmetic: Add, Subtract, Zero, Multiply, Distributive law, Regroup and reorder, Divide with remainder. Part 2 How numbers are written: Positional notation, Base two, Fixed-width integer, Floating-point number, Character code. Part 3 Deciding: Compare, Order is transitive, Branch, Boolean logic, Gates, Bitwise operations. Part 4 Flow: Variable, Repeat, Stop early, Call. Part 5 Memory: Numbered box, Reference, then two interludes (containers; same or different). Part 6 Reasoning tools: Pigeonhole, Induction, Counting steps. The registry holds 24 axioms; Zero, Base two and Gates are new in the book and are still to be registered.
7. **Words and boxes.** An axiom is "counted as one step". Gold boxes hold facts that depend on the language or machine; blue boxes hold logic that holds everywhere; each axiom has a small story (documented or independent stories name a source; folklore is labelled); "Breaks when" shows a real failing input and its real output; Compare starts from a plain if and else.
8. **Multiplication is shown the old way as well.** Axiom 4 shows 7 times 7 by Rhind doubling.
9. **Lists on paper.** Collapsing lists such as "Used by" print in full in the PDF and EPUB.
10. **Maths shelf (16:23).** Twelve short yellow cards, M1 to M12, follow the axioms. The pasted transcripts stay private. Cards M13 to M16 are the next iteration (see Part 4).
11. **Layer 1 scope.** The registry has 49 blocks at this level. Eleven get a full card: Accumulator, Even or odd, Divisibility, How many fit and round up, Digit extraction, Assemble from digits, Carry, Lowest set bit trick, Power of two check, Binary doubling, Guess and refine. The card "How many fit, and round up" holds two registry blocks (how many fit, and round-up division), so the eleven cards cover twelve blocks and **37** remain, not 38. They go into one catalogue page (name, a one-line meaning in plain words, what each is built from, how many problems of the whole Atlas stand on it). The book never claims a card that is not written.
12. **Keep box.** Every block card ends with a tan box "Keep in your head, derive the rest" that says what to memorise, what can be derived, and what to watch for.
13. **Problems.** Part B has 14 problems that need only axioms: 2235 Add Two Integers; 2469 Convert the Temperature; 2651 Calculate Delayed Arrival Time; 3516 Find Closest Person; 3024 Type of Triangle; 412 Fizz Buzz; 2525 Categorize Box According to Criteria; 3492 Maximum Containers on a Ship; 2806 Account Balance After Rounded Purchase; 326 Power of Three; 172 Factorial Trailing Zeroes; 171 Excel Sheet Column Number; 1837 Sum of Digits in Base K; 476 Number Complement. Part D has six that use Layer 1 blocks: 231 Power of Two; 191 Number of 1 Bits; 7 Reverse Integer; 371 Sum of Two Integers; 50 Pow(x, n); 69 Sqrt(x). **Since 19:47 the six of Part D are paused.**
14. **Measurements.** A sentence such as "I measured" or "I checked" is written only when the program was really run and the number came out of it.
15. **Versioning (the owner's rule of 20 December).** Every file name carries V and a number and the date; every file starts with its version and a time stamp; a changed file gets a new name once it has been delivered.
16. **19:42.** Axiom 9 (Base two) gets a note that the real world writes its numbers in base ten, so the reader sees base two as the machine's private way and not as the way people count.
17. **19:47.** Pause the problems, carry on with the chapters, check everything in.
18. **Working habits.** Only exact paths are committed. Only the branch atlas-2-0 is pushed. No registry file is touched by the book work. No Duet seat was started; the Duet pause stays.
19. **Block 11, Guess and refine (20:15).** Two jobs on one card: the guessing game ("I am thinking of a number from 1 to 100", always guess the middle, at most 7 guesses, 5.8 on average over all 100 secrets) and improving a number by averaging (the square root of 2, whose error roughly squares, so the correct digits double each round). The slips shown with real output: `low < high` misses 37 of the 100 secrets, `low = mid` never ends, and `(low + high) / 2` overflows in a Java `int`.
20. **Paused problems (20:19).** Every pointer to Problems 15 to 20 in the cards says "next edition", the front page says fourteen problems now and six more later, and the Layer 1 table at the start says where each block was met by hand and where it comes back.
21. **Front pages (20:18).** The box guide now explains the Try it, Comes back later and Keep boxes, and the "New in Python" twin of the Java box.
22. **Back pages (20:22).** A page maps every axiom, block and problem to its Atlas registry entry (three axioms are new in the book and have no entry yet); the last page says in plain words what was checked and what was not; a README in the folder says how to build the book and which rules the lint enforces.
23. **Page layout (20:27).** Tables with many words may break across pages (the catalogue); a registry id never splits at its hyphen; the "Built into" lists never split across pages (a two-line tail of Axiom 13 had its own page); two one-box tail pages were pulled back onto the page before (Problem 7 and the last maths card). Three one-box tail pages in the earlier axiom cards remain.

# Part 3. Versions

## The book editions built on 26 December (kept in the staging folder, not in the repository: they are large and can be rebuilt)

| Version | What it holds | Pages |
|---|---|---|
| V1 | Axioms, Part 1 | 31 |
| V2 | Parts 1 and 2 | 55 |
| V3 | Parts 1 to 3 | 102 |
| V4 | Parts 1 to 3 and the maths shelf | 144 |
| V5 | Parts 1 to 4 and the maths shelf | 172 |
| V6 | Parts 1 to 6 and the maths shelf (EPUB passes the EPUB checker) | 254 |
| V7 | Parts 1 to 6, the maths shelf, Problems 1 to 14, Layer 1 (11 cards and the page of the other 37 blocks), the Atlas map and the closing notes (EPUB passes the EPUB checker) | 416 |

V6 was the sample sent to the owner at 18:03; V7 was sent at 20:30 (PDF and EPUB, as attachments). The first book (V1 of 20 December, the axioms and Layer 1) is listed in `atlas-2.0/layers/book-versions.csv`; this redo is the second book. The next edition (V8) is due after the maths-shelf additions.

## Source files at this check-in

| File | Version and time | Lines |
|---|---|---|
| chapters/00-front.md | V2 · 20:18 | 129 |
| chapters/01-numbers.md | V2 · 15:44 | 550 |
| chapters/02-writing-numbers.md | V3 · 20:07 | 677 |
| chapters/03-deciding.md | V6 · 17:26 | 1441 |
| chapters/04-flow.md | V1 · 17:01 | 1002 |
| chapters/05-memory.md | V1 · 17:58 | 1979 |
| chapters/06-reasoning.md | V1 · 17:56 | 1545 |
| chapters/07-math-shelf.md | V5 · 20:26 | 1732 |
| chapters/10-problems-l0.md | V14 · 20:25 | 3101 |
| chapters/20-layer1.md | V22 · 20:24 | 2550 |
| chapters/90-atlas-map.md | V2 · 20:24 | 73 |
| chapters/zz-back.html | V2 · 20:20 | 10 |
| lib/snippets.md | V7 · 20:11 | 138 |
| sources.csv | V5 · 18:12 | 45 |
| README.md | V1 · 20:22 | 48 |
| tools/build.py | V16 · 20:24 | 1204 |
| tools/figs.py | V19 · 20:15 | 1592 |
| tools/stamp.py | V1 · 15:23 | 44 |
| style/book.css | V9 · 20:27 | 133 |
| style/pdf.css | V5 · 17:59 | 21 |
| style/epub.css | V2 · 15:45 | 14 |

All times are Chicago time on 2026-12-26. The whole-book check passes: 80 cards and 302 examples, each run in Java and in Python, and the EPUB passes the EPUB checker.

To rebuild: from `atlas-2.0/book-v2`, run `python3 -I tools/build.py check`, then `python3 -I tools/build.py build`.

# Part 4. Where the work stands (20:30)

- **Done and checked:** the 27 axioms (Parts 1 to 6), with the base-ten note and its picture in Axiom 9; maths shelf cards M1 to M12; Problems 1 to 14; all 11 Layer 1 blocks (Accumulator, Even or odd, Divisibility, How many fit and round up, Digit extraction, Assemble from digits, Carry, Lowest set bit trick, Power of two check, Binary doubling, Guess and refine), with every printed number compared with the sentences around it; the page of the other 37 blocks; the Atlas map; the closing notes; the README; the front-page box guide. Edition V7 has gone to the owner.
- **Next:** the maths-shelf additions of 16:53 (the next iteration): M13 Modular arithmetic, M14 Probability basics, M15 Distributions (uniform, normal with the 68-95-99.7 rule by simulation, beta), M16 Reading an A/B test (with the "peeking" trap shown by a real simulation), and additions to M2 and M3. Then edition V8, PDF and EPUB, to the owner.
- **Paused:** Problems 15 to 20 (Power of Two, Number of 1 Bits, Reverse Integer, Sum of Two Integers, Pow(x, n), Sqrt(x)). They are named in "Comes back later" boxes with the words "next edition". When they return they go in `chapters/30-problems-l1.md`.
- **Waiting on the owner:** his comments on V7 (the colours, the Layer 1 cards), and a decision on when the paused problems return.
- **Later, if wanted:** register the three new axioms (Zero, Base two, Gates) in the Atlas tree with `walk.py apply`; add the second row for this book to `layers/book-versions.csv` when the book is released.

# Part 5. Open questions for the owner

- How do the colours look on the Boox Tab X C, and is the tan of the Layer 1 part readable?
- Does "alpha-beta" mean the beta distribution? Card M15 is planned on that reading.
- For the AI and Gen AI tracks, should the Atlas teach the content, or only map it over the books?
- When should Problems 15 to 20 come back?
