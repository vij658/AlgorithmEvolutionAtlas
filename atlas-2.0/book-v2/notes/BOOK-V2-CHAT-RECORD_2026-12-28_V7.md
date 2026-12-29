<!-- V7 · 2026-12-28 21:58 CST -->

# About this record

Version V7, written on Monday 28 December 2026 in the late evening (the stamp on the first line has the time). It replaces V6 (2026-12-28 00:33), which stays in this folder as it was, as do V1 to V5. This record covers the second book (the redo of the axioms, Layer 1 and the first 20 problems as a reading book), from the owner's order of Saturday 26 December 2026 at 15:08, through edition V8 (sent to him at 21:10 that evening), to his reply of Sunday 27 December at 15:51 and the re-evaluation of all the tracks that followed it, the first sample of the system-design book (Laws 1 to 4 of its Part 1), which was built the same afternoon, and the second sample (Laws 5 to 12), which was built that night between 22:50 and about 00:40. Since V6 it also covers the owner's four messages of Monday 28 December (12:21, 19:36, 20:00 and 21:06), the dark colours and the guess and answer boxes on every card of both books (editions V9 and V10 of the algorithms book, sample 3 of the system-design book), Laws 13 to 16 of the system-design book, which finish its Part 2 (samples 3 and 4), and the four blueprints (one contents PDF for each track). Edition V8 carries out his order of 16:53 (the maths-shelf additions). The record was started because the owner asked, at 19:47, to check in everything: the versions, the chats and the decisions.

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

## 2026-12-27 15:51 (his reply after edition V8 had been sent at 21:10 the evening before)

> I like the way the atlas 2.0 goes. It’s crisp, introduces a lot of concepts subtle. I am reviewing and will let you know. 1. Why I need the same style of system design, I don’t have time to read books like dtai but still I will try, this book we are writing doesn’t make you memorize a lot. The formulas and techniques like throughput, load math is useful. 2. I will think about as I start the course on [date left out]. Let’s see. Re evaluate all the tracks we have. Intuition is my main goal. Once my brain becomes intuitive I will be happy.

How I read it. "dtai" is a dictation slip for the well-known data-systems textbook. Item 1 answers the earlier question whether system design should be taught in the book style or only mapped over books: taught, in this style, and without asking him to memorise; the throughput and load arithmetic is what he finds useful. Item 2 answers the same question for the AI and Gen AI tracks: he will decide once his course has started. The last two sentences are the new order: re-evaluate every track, with intuition as the goal.

## 2026-12-27 22:50 (a status question; the usage page he showed is not copied)

> Where are we?

He also showed a screenshot of his usage page. The figures on it are private and are not recorded here. I answered at 22:52 with the state of the work and the plan for sample 2, and said he could tell me to stop or change course at any time. No newer message from him had arrived when this record was written.

## 2026-12-28 12:21 (a plan for the spare capacity; the usage page he pasted is not copied)

> will review and let you know. but lets plan tonight or tomorrow morning to burn all tokens.

How I read it. He will read at his own pace. He wants the capacity that is left in this week's allowance used up, tonight or tomorrow morning, before it resets on Tuesday at 1 PM. Nothing had to be decided until his next message.

## 2026-12-28 19:36 (the direction for the next stretch; the usage page he pasted is not copied)

> my suggestions : instead of focusing on problems in atlas focus on everything else now and complete the book. 1. system design comes next 2. the ai. we need to ficus on concepts, what we have so far and the style is good with me. analyze my req.

How I read it. Stop work on problems for now. "The book" means the set of concept books. System design comes first, then the AI. Concepts come first, in the style that exists, which he likes. The reading and the plan are in decision 54.

## 2026-12-28 20:00 (sent while the work was running)

> make the colors dark, doesnt show up in boox tab xc , give me atlas 2.0 , system design and ai whatever you have completed, next versions, add creatively the guesses, i like it.

How I read it. (1) Darker, stronger colours, because pale tints do not show on the Boox Tab X C colour screen (decision 55). (2) Send him the newest version of everything that is complete: the algorithms book, the system-design book and the reading pages of the AI tracks. (3) "Add creatively the guesses, i like it": more guess boxes, and varied ones, on every card (decision 56). All three were done and sent that evening.

## 2026-12-28 21:06 (sent while the work was running)

> i want the blueprint of each track as a pdf. whole TOC only, and one line sentences for each line there.

How I read it. One PDF for each of the four tracks (algorithms, system design, AI, Gen AI) that holds the whole table of contents and, for every line of it, one sentence and nothing more (decision 63). It went first, before Law 16.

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

24. **Maths shelf grows to sixteen cards (the 16:53 order, built from 20:30).** M13 Modular arithmetic (clock and weekday arithmetic, reduce first or last, a ring of servers, bucket numbers for text, factorials modulo a big prime, a Caesar shift); M14 Probability basics (counting the ways, a dice table, simulation against counting, the opposite, independence, the birthday clash, expected value, the law of large numbers with its 1 over the square root of n rule); M15 Distributions (uniform; the bell curve built by adding twelve uniform numbers, with the 68-95-99.7 rule counted; beta as a belief about a rate; a short table of other shapes); M16 Reading an A/B test (the gap and its wobble, the 95 percent range, a luck check by simulation, the peeking trap shown by 1,000 A/A tests, sample size, many metrics, and a checklist for debating a result).
25. **One random-number rule for both languages (M14).** Java's `Random` and Python's `random` differ, so a simulation would print different numbers in the two languages. The book writes out one rule (the one inside Java's `Random`, with its own starting state) and uses it in both, so every simulation prints identical numbers. Later cards copy it with the label "copied from Shelf M14".
26. **Hashing text (M13).** The card writes its own text hash, because Java's `hashCode` can come out negative (it keeps the sum in a signed 32-bit box) and Python's `hash` of text is salted anew on every run, so neither would print the same numbers twice. Both facts were checked against the language documentation and by running the code.
27. **"alpha-beta" is read as the beta distribution (M15).** The card says the two settings are written alpha and beta. The owner has not yet confirmed this reading.
28. **A reading order (16:53 item five).** The part opener of the maths shelf lists four short paths (counting and cost; chance and data; bits and structure; models), taken from which cards really lean on which. It answers the part of the 16:53 message about the order of learning.
29. **M2 and M3 additions.** M2: how many halvings a big pile needs (9, 19, 29 and 39 for a thousand, a million, a thousand million and a million million), the link between halvings and the number of binary digits, and the mirror image of the doubling cliff. M3: counting passwords (62 choices a place; 8 places give 218,340,105,584,896), and counting grid routes by a function that calls itself, with the formula beside it (the recursion makes exactly twice the routes minus one calls). The planned "recursive Fibonacci against a loop" example was not repeated, because Axiom 27 already counts those calls; M2 points there.
30. **Figures added.** A clock ring for remainders, the bell curve with its three bands, the A/B gap bars, three beta curves for 10, 100 and 1,000 visits, and a patched hash-row picture whose longer words fit their boxes.
31. **Page layout (V8).** The shelf opener now fits its list of sixteen cards on one page; the last boxes of M13 and M14 were shortened so that each card ends without a page holding only one box. Pages that hold only the last box of a card remain at the end of about two dozen cards (axioms, shelf cards M3, M4, M5 and M11, problems, Layer 1 blocks); none of them has been reported as a problem yet.
32. **Notes on the build (V8).** A long code pane that is cut at a blank line between two pages leaves a grey strip below its first part; this is how the PDF engine fills a split box and it was left as it is.
33. **System design in the same style (27 December 15:51, item 1; the owner's decision).** The system-design track becomes a book in this style: no memorising, short cards, the throughput and load arithmetic first. He will still read the big textbooks as time allows.
34. **AI and Gen AI (item 2; the owner's decision to wait).** Whether the Atlas teaches the content or only maps it over books and courses is decided after his course has started. Until then the two lines and Duet stay on hold; the working default is to teach the Logic (maths and mechanisms) and to map the Facts (current models, prices, programming interfaces) to dated lookup tables.
35. **Intuition is the main goal (the owner's words).** The re-evaluation judges each track by three things together: laws he can run in his head, numbers he has watched come out of a real run, and a small story to hang them on. Logic builds intuition and never goes stale; Facts expire and are kept few, dated and in small boxes.
36. **The re-evaluation (my work, 15:57).** Written in `notes/TRACKS-REEVALUATION_2026-12-27_V1.md`. Verdicts: the algorithm book stays the model and grows slowly; system design is rewritten as a book in this style; AI and Gen AI wait; the failure stories become Story boxes inside the system-design cards; Duet stays on hold.
37. **The plan for the system-design book (my proposal; not yet confirmed by the owner).** A sibling folder `atlas-2.0/book-sd/` built with the same engine through a `--book` switch; a spine of five parts (numbers you can feel, how machines that only talk behave, the twelve-step architecture ladder, designs, optional LLM-serving arithmetic) and a shelf of dated AWS facts; about 40 cards; the first sample is cards 1 to 4 of Part 1. The spine comes from data that already exists (the quantity laws, the distributed laws, the ladder where each step breaks at a stated number, the sizing drills, the design prompts); the book restates it in its own words with fresh runs.
38. **"Guess first" box (my proposal; not yet confirmed by the owner).** Before a simulation prints its numbers, a short box asks the reader for one guess; the run then gives the answer. It would start in the system-design book and could join the algorithm book from its next edition.

39. **Sample 1 of the system-design book is built (27 December, about 16:00 to 16:35).** Folder `atlas-2.0/book-sd/`, working title *System Design Atlas*. It holds the front pages, four law cards (Law 1 Rate, time, amount; Law 2 Distance costs time; Law 3 Little's law; Law 4 Queues explode near full load) and a last page with the plan of the whole book, marked as a plan. Thirteen programs: nine shown in Java and in Python, four hidden checks. Every printed output is the same in both languages, and the four hidden checks print OK. The PDF has 37 pages and the EPUB passes the EPUB checker. The files are `Atlas-2.0_System-Design_Sample-1_2026-12-27_V1.pdf` and `.epub` in the staging folder `editions/book-sd` (not in the repository: they can be rebuilt).
40. **Engine changes for a second book (builder V17, figures V21, stylesheet V10).** The builder takes `--book DIR`. A book's settings are in its `book.json`: title, cover, the names of the card kinds (Law, Rung, Design), the labels of the fact and logic boxes, and the wording of one sentence on the checked page. Nothing changes for the algorithms book: its check still prints 84 cards and 330 examples, and a test build of V8 gave the same 461 pages and the same text apart from time stamps. Four figures were added: the cover-up triangle, the distance ruler, Little's box and the queue curve.
41. **The "Guess first" box (decision 38, built as a proposal).** A dashed magenta box with a blank line to write on. It sits at the top of the law, before the law is stated, and the one-line summary under the law's title does not give the answer away. The answer is in the output of a program further down. The owner has not yet said yes or no.
42. **Numbers of sample 1 that were checked.** A day is 86,400 seconds; a million a day is 11.57 a second; the busiest hour of an invented day (the shape is labelled as invented) runs at 2.16 times the average; 2 terabytes over a 1 gigabit link take 4.44 hours, or 0.56 if bits and bytes are mixed up; the four distances (Dallas to Chicago 1,290 km, New York to London 5,570, New York to Tokyo 10,850, Sydney to London 16,990) were recomputed from city coordinates by a hidden check and agree within 10 km; the speed of light in fibre is 299,792 km a second divided by a group index of about 1.468 from the maker's data sheet, which is 204 km a millisecond, rounded to 200 so that 100 km costs 1 ms (the rounding makes the time about 2% longer than the straight-fibre truth, and the book says so and calls the result a fibre floor, not a law of nature); Little's law agrees to four decimals on steady, random and clumped arrivals, with peaks of 19, 26 and 101 inside at once; one worker with random work waits 1, 4, 9 and 19 work times at 50, 80, 90 and 95 percent busy by formula, and the runs gave 1.00, 3.98, 8.99 and 20.68 (the 95 percent row is 9 percent above the formula after a million customers, and the text says so); the same work every time halves the wait in line; at 110 percent busy the line grows by 0.09 work times per customer.
43. **Stories, each with a named source.** Law 1: the 1983 fuel slip of Air Canada flight 143 (a pounds-per-litre factor used instead of kilograms per litre; board of inquiry report). Law 2: Grace Hopper's nanosecond wire (Smithsonian object record, and a video clip). Law 3: John Little's proof of L = λW in 1961 and his look back in 2011. Law 4: A. K. Erlang and telephone circuits (university biography). All four are labelled documented. A widely repeated claim that a rival challenged readers to prove Little's rule is not repeated, because neither of Little's papers says it.
44. **One shared random-number rule again.** Law 3 holds the snippet: the same state update as Java's own `Random`, a fraction read from the top 32 bits, and the waiting-time formula minus the mean times the natural log of one minus a fraction. Law 4 and the hidden checks copy it with the label "copied from Law 3".
45. **No prices and no product numbers in sample 1.** The build refuses dollar signs, and the book keeps product facts for a dated shelf of eight cloud facts that is planned for a later piece.

46. **Sample 2 of the system-design book is built (27 December 22:50 to 28 December about 00:40).** Folder `atlas-2.0/book-sd/`. It adds eight law cards. Part 1 (orange) is now complete: Law 5 Parts in a row multiply their uptime; Law 6 Copies side by side multiply their downtime; Law 7 Fan out to many, and the slowest one decides; Law 8 The part that cannot be split caps the speed-up. Then come the first four laws of Part 2 (green, "How machines that only talk behave"): Law 9 Failure is normal at scale; Law 10 Silence is ambiguous; Law 11 There is no shared clock; Law 12 Same order, same state. The sample holds twelve laws, 29 programs shown in Java and in Python, and 12 hidden checks (41 examples). Every printed output is the same in both languages and every hidden check prints OK. The PDF has 101 pages and the EPUB passes the EPUB checker. The files are `Atlas-2.0_System-Design_Sample-2_2026-12-28_V2.pdf` and `.epub` in the staging folder `editions/book-sd` (not in the repository); the files of sample 1 stay there unchanged.
47. **Engine changes for sample 2 (builder V18, figures V23, stylesheet pdf.css V6).** (a) A new directive `@@color NAME` lets a later chapter file continue a part's colour: files 02 and 03 continue the orange part, file 05 the green part that file 04 opens. (b) A short plain run of code (under four lines, such as one `import math` line) stays with the block after it, so it cannot stand alone at the foot of a page. (c) In a long example the output moves to the next page whole and is not cut across two pages. (d) Seven figures were added: parts in a row (Law 5), copies side by side (Law 6), fan-out (Law 7), the speed-up curves (Law 8), the four ways to hear nothing (Law 10), clock skew (Law 11) and three copies hearing the same commands (Law 12). The algorithms book was not changed: the old and the new builder parse all eleven of its chapter files to the same result, its check still prints 84 cards and 330 examples, and the V8 PDF as delivered is unchanged (the page-break tweaks reach both books from their next build).
48. **Stories and facts of sample 2, each with a named source (stories are labelled documented).** The keys are in `book-sd/sources.csv` (21 sources). Law 5: the first ten V-1 flying bombs and Lusser's product rule, told as a reliability textbook tells it; the textbook gives no part count or figures and Lusser's own report was not found, and the box says so. Law 6: the fifth Space Shuttle computer, a separate backup flight system written independently of the primary software; the box passes on the view of John Garman, of the software division at the Johnson Space Center (the NASA page names him), that the backup did more harm than good, and does not judge it. That page names no author for the chapter: the name James E. Tomayko in the source list was added from general knowledge of the book and was not read from the page. Law 7: Dean and Barroso, The Tail at Scale (2013), restated in own words: a slow answer at the 99th percentile of each of 100 servers makes 63% of requests take over a second; a backup ("hedged") request after the 95th percentile adds about 5% load; in one benchmark a backup after 10 ms cost about 2% more requests and cut the 99.9th percentile from 1,800 ms to 74 ms. Law 8: Amdahl (1967) and Gustafson (1988). Law 9: Schroeder and Gibson (2007), about 100,000 disks: a datasheet promise of at most 0.88% lost a year against field rates usually above 1%, commonly 2% to 4%, and up to 13%; and a fact box on Netflix's Chaos Monkey, checked on 28 December against the post of 19 July 2011 (production instances switched off at random in the middle of a business day, closely watched, with engineers standing by). Law 10: Fischer, Lynch and Paterson (1985). Law 11: Lamport's paper of 1978 and his own account of how it came about, and a fact box on NTP (NIST: the asymmetry of delays usually limits the uncertainty to about a millisecond). Law 12: Schneider's tutorial of 1990 on the state machine approach, with Lamport's paper.
49. **Numbers of sample 2 that were checked.** Law 5: five parts each up 99.9% of the time make 99.5%, and ten make about 99%; three, four and five nines are 43 minutes, 4 minutes and 26 seconds of downtime a month. Law 6: one copy down 1% of the time is down 7.2 hours a month, two copies 4.3 minutes, three copies 2.6 seconds, and a shared cause sets a floor. Law 7: with one call in a hundred slow, the share of requests that wait for a slow call is 1.0, 9.6, 63.4 and 99.996 percent for 1, 10, 100 and 1,000 calls; a run of 10,000 requests of 100 calls each gave 63.0% over a second without a backup and 0.93% with one sent after 50 ms, the median falling from 1,003.6 ms to 56.5 ms, with 1.66% extra calls. Law 8: a 100-minute job with 5 serial minutes takes 5.1 minutes on 1,000 machines (speed-up 19.6, efficiency 2.0%); with a small cost for each machine added, the best number of machines is 97 (speed-up 14.4), and 1,000 machines give only 6.6. Law 9: 100,000 disks lose 5.5 a day at 2% a year (formula 5.479), 99.5% of days have at least one failure, and the worst day of the run had 15; datasheet rows 0.58% and 0.88%, field rows of 1%, 2%, 4% and 13% a year give 2.7, 5.5, 11.0 and 35.6 failures a day. Law 10: false alarms a day when m missed heartbeats are needed (m = 1 to 5, one heartbeat in ten lost) were 7,782, 781, 77.5, 7.1 and 0.87 against the formula's 7,776, 777.6, 77.8, 7.8 and 0.78; timeouts of 20, 50, 100, 500 and 2,000 ms make 14.7, 2.0, 1.3, 1.3 and 0.3% of requests look failed, and of those 98.6, 89.8, 84.6, 84.6 and 33.2% had in fact been done. Law 11: a clock 0, 1, 2, 5 or 10 ms ahead makes a message look as if it arrived before it was sent in 0.00, 0.00, 63.2, 98.2 and 99.99% of the cases (formula 63.21, 98.17, 99.99); in the script of seven events the machines' own clocks show one message arriving before it was sent, and the logical counters show none. Law 12: three deposits end in one balance in all six orders, three withdrawals (some of them refused) end in two, two withdrawals and a deposit in three, three overwrites in three, and five mixed commands in ten different balances over 120 orders; in 10,000 trials a leader's order left all copies equal, each copy's own arrival order left 1,320 of 10,000 equal, holding back by number left all 10,000 equal, and 54.5% of commands were held back (formula 54.3%).
50. **Invented or assumed parameters, each labelled in the book and on its checked page.** Law 7: one call in a hundred stalls for a second. Law 8: adding one machine costs 0.01% of the job (a coordination cost, k = 0.0001). Law 10: one heartbeat in ten is lost, and the loss and lateness of replies follow a stated random model. Law 11: network delays of 1 ms plus a random part with a mean of 1 ms, and the clock gaps tried. Law 12: the balances and the commands. The real figures come only from the sources of decision 48; everything else is arithmetic on stated assumptions.
51. **Honest notes on sample 2.** A simulated count of a rare event differs from its formula by noise (the false alarms of Law 10, for instance, 7.07 against 7.78 a day at m = 4); the text says "about" and puts the formula beside the run, and another starting state would move such counts by several. The Law 5 story is the textbook's telling and nothing more. One error was found and fixed before the build: a first draft of the Law 6 story said the manager was unnamed and the back page said his source does not name him; the NASA page does name him, so the story names him and the back page says only that the author of the chapter is not printed on the page.
52. **Front, plan and back pages (sample 2).** The front page says what the second piece holds, and its table of symbols gained four rows (a power aⁿ, the square root, the factorial n!, the arrow). The plan page shows Part 1 and Part 2 as tables with a State column (written or planned) and says the next piece would hold Laws 13 to 16 and the first rungs of the ladder. The checked page lists what was run, which figures are real and from which sources, what was simulated, what is made up, and the tellings at second hand. The README says "a sample of twelve laws".
53. **Page layout (sample 2).** Programs split only at blank lines, and an output block is never cut in half. The contact sheets of the front pages and of pages 36 to 101 were looked at after the fixes of decision 47, and the pages changed by the last edits (the Law 6 story, the Netflix box, the order table of Law 12, the plan and checked pages) were looked at again after the final build.

54. **The direction of 19:36 and the plan for the stretch (the lead's reading).** Written in `book-v2/notes/BURN-PLAN_2026-12-28_V1.md`, with a log line at each push. Problems 15 to 20 stay paused, and edition V10 of the algorithms book stays as it is until his comments come. "The book" means three concept books: the algorithms book, the System Design Atlas (laws first) and a new AI book that goes from the maths of learning to today's language models, built from the AI and Gen AI material that already exists and written in the book style (a rewrite, not a new outline). The AI and Gen AI folders stay read-only for this work. Queue: Part 2 of the system-design book (Laws 13 to 16); then Part 3, the ladder of twelve rungs; then a one-page map of the AI book for his yes or no. A wake-up message is set for the end of each five-hour window (Tuesday 00:41, 05:46 and 10:51), and new work stops at 12:55 on Tuesday, before the weekly reset. Samples go to him at a few points of the day, not at night. His comments, if any come, go to the front of the queue. The hold on the Duet seats is unchanged: book work is done by the lead itself and does not lift it.
55. **Dark colours (order of 20:00).** The stylesheet (book.css V11, 20:05) was changed so that every box, band, table head and outline is stronger and darker; the label bars are dark with light letters and each box has a dark left edge. The figures use the same stronger colours (figures V24). The pages stay white. Edition V9 of the algorithms book (464 pages, built 20:05) carries the colours; sample 3 of the system-design book was built with them too.
56. **A guess box and an answer box on every card (order of 20:00, "add creatively the guesses").** The guess sits under the heading of the card and the answer box, titled "Your guess, answered", at the end of the card. In the algorithms book 68 cards carry the pair: the 27 axioms, the 16 maths-shelf cards, the 14 problems and the 11 Layer 1 blocks (edition V10, 495 pages, built 20:31). In the system-design book every law has one (13 laws at that time; Laws 14 to 16 were written with theirs). The shapes vary, and the title of the box says which: Pick one (a to d), True or false?, Two guesses, or a plain question for one number. The answer box gives the answer in bold, then the reason, and a line in symbols when a number is worked out; in the system-design book it also names the row of the law's own output that shows the answer, and every number in an answer is one that a program of the law printed or its hidden check recomputed. The front pages of both books explain the two boxes. The 20:38 commit also varied the shapes on Laws 1 to 13 (sample 3, V4).
57. **Law 13, Quorums overlap (D05).** Guess "Will the read see it?": five copies, a write done when 2 have it, a read that asks 2 at random: how often are both asked copies ones that missed? Answer 30 percent (3 ways in 10); the counted table prints 30.00 and the simulation 29.83; with 3 and 3 over 5 copies the miss is 0.00 because 3 + 3 is more than 5. The law: a write that reaches W of N copies and a read that asks R share a copy whenever W + R is more than N, provided versions are numbered by a counter and not by a clock (Law 11); any two majorities meet; waiting for the k-th reply of n costs the k-th fastest reply, not the slowest (1 + 1/n + 1/(n − 1) + … ms for the delays used). New figure: `quorum`. Story (documented): David Gifford's weighted voting of 1979, whose table of three example files the book recomputed from the printed votes and delays and found the same. Fact: the settings and names of the Dynamo paper of 2007 ((N, R, W) = (3, 2, 2); the looser "sloppy quorum"), dated to the paper's year. Sources `gifford79` and `dynamo07`.
58. **Law 14, A partition forces a choice (D06).** Guess "Two branches, one account": an account of 100 on five copies, cut into three and two, one withdrawal of 10, 20, … or 100 on each side; in how many of the 100 pairs is the account below zero? Answer (c), 55 (1 + 2 + … + 10); the first table prints 55 with a lowest balance of −100, and two safe rules (limits that add up to at most the balance) print 0 below zero and each refuse 100 of the 200 requests. The law: during a cut a side answers from its copy and risks disagreeing, or refuses and stays consistent; no rule does both, because from inside one side a cut looks like nothing has happened on the other (Law 10). New figure: `partition`. Story (documented): Brewer's invited talk of July 2000, the proof of Gilbert and Lynch (2002), and Brewer's look back of 2012 (the slogan "two of three" misled; partition mode, recovery, the cash machine with a limit). Fact, dated 2017: Brewer on Google's Spanner (consistent, gives up availability in a partition; a private network, so partitions cause a small share of its outages; availability above five nines). Sources `gilbert-lynch02`, `brewer12`, `brewer17`. The exact counts are checked step by step; the percentages come from a simulation of 10,000 cuts and agree with the exact values to within its noise.
59. **Law 15, Retries need idempotency (D07).** Guess "Charged twice?": a shop sends a payment up to 4 times, a request lost 1 time in 10 and a reply lost 1 time in 10; of 1,000 payments about how many are carried out more than once? Answer (c), about 100 (exact chance 0.0996): the row "retry, plain bank" of the first table prints 102 and the row "retry with an id" prints 0. The 190 of choice (d) is the number of silences in 1,000 first sends, 100 lost requests and 90 lost replies, and only the 90 were carried out. The law: a sender that hears nothing cannot tell a lost request from a lost reply, so it must risk losing the request or risk sending it twice; the way out is an operation that is safe to run twice, by its nature or by an id that the sender makes once and sends with every copy and the receiver carries out once, looking and claiming in one step and saving the id together with the effect; Law 3 sizes the memory (ids kept = rate × time kept, here 2,000 payments a second for a day at 40 bytes each). New figure: `retry`. Story (documented): the end-to-end argument of Saltzer, Reed and Clark (conference of 1981, paper of 1984): only the two ends can discover the duplicate that an application's own retry makes. Fact: the pattern in one payment service's documentation read in December 2026 (a key for each operation, the answer saved, keys removable after 24 hours; its newer interface keeps them 30 days). Sources `saltzer84` and `stripe-idem`.
60. **Law 16, Hashing spreads keys, and hot keys do not spread (D08).** It finishes Part 2. Guess "A hundred keys, a hundred buckets": (a) the fullest bucket, (b) how many of the 100 buckets stay empty. Answer 4 or 5, and about 37. The exact law of the fullest bucket for 100 keys in 100 buckets is 12.6% for 3 or fewer, 57.5% for 4, 24.6% for 5 and 5.2% for 6 or more; a bucket stays empty with chance 0.99 to the power 100, 0.366. First half of the law: a good hash acts as a random pick, so m keys over n buckets give an average of m ÷ n and a swing of its square root; the fullest of 100 buckets is about 2.5 swings above the average (the factor is 1.5, 2.5, 3.2 and 4.9 for 10, 100, 1,000 and a million buckets), so the buckets are level only when each gets many keys (within 10% at 625 keys for each, within 25% at 100). Program 1 (`hash1`) prints, for 1, 10, 100, 1,000 and 10,000 keys per bucket over 100 buckets, the fullest, the emptiest, the empty buckets and the fullest as a percent of the average (400, 180, 121, 109, 103). Second half: a key with a share f of the requests puts at least f of them on one bucket whatever n is, so the busiest bucket carries 1 + (n − 1) × f times the average (1.99, 5.95 and 20.8 for 1%, 5% and 20% at n = 100) and a system whose buckets serve C requests a second cannot pass C ÷ f. The way out is to split the key into s pieces with a suffix: the busiest bucket falls to about (1 − f) + f × n ÷ s times the average, and a read must ask s buckets (Law 7: with 1 call in 100 slow, a read of 10 pieces is slow with chance 0.096). Program 2 (`hash2`) sends 100,000 requests to 100 buckets, with the hot key whole and split into 10 pieces: busiest as a percent of the average 109 and 109, 196 and 114, 596 and 151, 2,079 and 290 for hot shares of 0, 1, 5 and 20 in every 100; then, at 5%, with 100, 200, 500 and 1,000 buckets, 593, 1,097, 2,593 and 5,093 percent. New figure: `hot` (three panels of ten buckets and 100 requests). Story (documented): Karger, Lehman, Leighton, Panigrahy, Levine and Lewin, 1997: hot spots, random trees of caches, consistent hashing. Fact, dated late 2026: one database's limits for a partition (3,000 read units and 1,000 write units a second; a 20 KB item costs 5 read units, so 600 reads a second of one item reach the limit) and its write sharding (a suffix of 1 to 200, random or calculated; a read runs one query for each suffix and merges). Sources `karger97`, `dynamodb-keys`, `dynamodb-shard`. The Breaks box has five points (a hash must really scatter; keys are not requests; hashing scatters neighbours, and so range requests must ask every bucket; changing n moves keys, 10 in 11 with "mod n"; the pieces are keys too, and two of 10 pieces share a bucket 37 times in 100). The Try box replaces the bucket line with a bad hash, (k × 10) mod n: 90 of the 100 buckets stay empty in every row. The hidden check works out the exact law of the fullest bucket, the chance windows of the printed rows, the expected largest of n normal draws for the factors, the formulas, a replay of the 11 piece buckets, brute-force counts for the Try box and the resize, and the database arithmetic. It prints OK; changing any one of five quoted numbers made it print WRONG.
61. **Two design fixes made while writing Law 16.** A first draft of program 2 picked the buckets of the pieces again for every row of the table and chose the hot requests at random, so three of the four rows had collisions by chance and the hot share was 4,830 requests instead of 5,000. Now the buckets of the pieces are picked once and shared by all rows, and the hot requests are the first few of every hundred, so that the printed shares are exact and a reader can check them. A second fix: Java and Python round a half differently, so every percentage uses an integer helper, `percent(part, whole) = (200 × part + whole) ÷ (2 × whole)`, which gives the same number in both languages. The random-number rule is the one of Law 3 (the snippets library, V2, keeps it and a helper for counting choices); a random bucket is `(int) (nextFraction() × n)` in Java and `int(next_fraction() × n)` in Python.
62. **Samples 3 and 4 of the system-design book, and the pages around the laws.** Sample 3 holds Laws 1 to 13: V3 (built 20:06, 118 pages) and V4 (20:37, 120 pages, with the varied guess boxes and the answer boxes), and V4 was sent to him. Sample 4 holds all sixteen laws, Part 1 and Part 2 complete: `Atlas-2.0_System-Design_Sample-4_2026-12-28_V1` (built 21:50 and again 21:52 after one wording fix on the back page; 159 pages; EPUB valid; 37 programs shown in both languages and 16 hidden checks, 53 examples, all identical in both languages and all OK). It waits in the staging folder, since samples do not go out at night. For each law the front page, the plan page, the symbol table (a `mod` row came with Law 16) and the checked page were brought up to date: counts, the State column of the plan (all eight laws of Part 2 are marked written), the lists of what was simulated, made up and quoted, and, on the checked page, a plain sentence that the proofs inside the 1997 paper were not read and that the story rests on the parts that state its aim, its examples and its two tools.
63. **The blueprints (order of 21:06).** One PDF for each of the four tracks, each starting with its version and time, a cover with counts, a short "about" and a legend, then the whole contents list with one sentence on every line and a mark on every line: written or planned for the books; keep or derive for each block of the AI and Gen AI tracks. The generator is `book-v2/blueprints/blueprint.py` (V2). It reads the registry and the books and never writes to them, and takes the AI and Gen AI sentences from two files of one-line sentences in the same folder (`lines-ai.csv`, `lines-genai.csv`). The look is the look of the books (page of 8 by 10.65 inches, strong colours). Pages: algorithms 36, system design 14, AI 11, Gen AI 11. The four were sent at about 21:27. After Law 16 the system-design blueprint was rebuilt as V2 (all sixteen laws marked written; not sent); the AI blueprint V2 differs from the one sent only in the title of its last band, "Design tasks" (not sent). The university course material was not used for any blueprint.
64. **Honest notes on Laws 13 to 16.** A simulated count differs from its formula by noise, and the text says "about" and puts the formula beside the run. The rule that the fullest of 100 buckets sits about 2.5 swings above the average is a rule of thumb: the factor is the average of the largest of that many draws from the bell curve, worked out numerically, and it treats the counts in different buckets as independent. The proofs of the 1997 paper behind the Law 16 story were not read. Every source in `sources.csv` was looked up before it was named; a paper that was cited only in passing and not used (a survey on random choices among buckets) was left out of the list.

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
| V8 | As V7, with the maths shelf grown from twelve to sixteen cards (M13 to M16), additions to M2 and M3, a reading order on the shelf opener, a note on simulations in the closing notes (EPUB passes the EPUB checker) | 461 |

V6 was the sample sent to the owner at 18:03; V7 was sent at 20:30 (PDF and EPUB, as attachments); V8 was sent at 21:10 on 26 December (PDF and EPUB, as attachments). The first book (V1 of 20 December, the axioms and Layer 1) is listed in `atlas-2.0/layers/book-versions.csv`; this redo is the second book.

## Source files at this check-in (V8)

| File | Version and time | Lines |
|---|---|---|
| chapters/00-front.md | V3 · 20:58 | 129 |
| chapters/01-numbers.md | V2 · 15:44 | 550 |
| chapters/02-writing-numbers.md | V3 · 20:07 | 677 |
| chapters/03-deciding.md | V6 · 17:26 | 1441 |
| chapters/04-flow.md | V2 · 20:58 | 1002 |
| chapters/05-memory.md | V1 · 17:58 | 1979 |
| chapters/06-reasoning.md | V1 · 17:56 | 1545 |
| chapters/07-math-shelf.md | V8 · 21:06 | 3530 |
| chapters/10-problems-l0.md | V14 · 20:25 | 3101 |
| chapters/20-layer1.md | V22 · 20:24 | 2550 |
| chapters/90-atlas-map.md | V2 · 20:24 | 73 |
| chapters/zz-back.html | V3 · 21:08 | 11 |
| lib/snippets.md | V9 · 20:52 | 249 |
| sources.csv | V6 · 20:58 | 47 |
| README.md | V3 · 21:07 | 48 |
| tools/build.py | V16 · 20:24 | 1204 |
| tools/figs.py | V20 · 20:58 | 1723 |
| tools/stamp.py | V1 · 15:23 | 44 |
| style/book.css | V9 · 20:27 | 133 |
| style/pdf.css | V5 · 17:59 | 21 |
| style/epub.css | V2 · 15:45 | 14 |

All times are Chicago time on 2026-12-26. The whole-book check passes: 84 cards and 330 examples, each run in Java and in Python, and the EPUB passes the EPUB checker.

To rebuild: from `atlas-2.0/book-v2`, run `python3 -I tools/build.py check`, then `python3 -I tools/build.py build`.

Notes in `notes/` at this check-in: this record (V4); the earlier records V1 to V3, left as they were; `TRACKS-REEVALUATION_2026-12-27_V1.md` (V1 · 15:57 CST on 27 December), the track verdicts and the plan for the system-design book. None of the book's source files changed after the V8 build.

## The system-design sample 1 (the first edition of its own book, V1, built 27 December)

| File | Version and time | Lines |
|---|---|---|
| book-sd/book.json | (settings file, no stamp line) | 17 |
| book-sd/chapters/00-front.md | V1 · 16:28 | 110 |
| book-sd/chapters/01-numbers.md | V1 · 16:29 | 790 |
| book-sd/chapters/90-map.md | V1 · 16:23 | 45 |
| book-sd/chapters/zz-back.html | V1 · 16:29 | 13 |
| book-sd/lib/snippets.md | V1 · 16:23 | 27 |
| book-sd/sources.csv | V1 · 16:23 | 10 |
| book-sd/README.md | V1 · 16:23 | 12 |
| book-v2/tools/build.py | V17 · 16:27 | 1246 |
| book-v2/tools/figs.py | V21 · 16:27 | 1819 |
| book-v2/style/book.css | V10 · 16:27 | 136 |

All times are Chicago time on 2026-12-27. The check passes for both books: `python3 -I tools/build.py check` (84 cards, 330 examples) and `python3 -I tools/build.py check --book ../book-sd` (7 cards, 13 examples). To rebuild the sample, from `atlas-2.0/book-v2`: `python3 -I tools/build.py build --book ../book-sd --name NAME_V1`. Notes in `book-v2/notes/` at this check-in: this record (V5); the earlier records V1 to V4, left as they were; `TRACKS-REEVALUATION_2026-12-27_V1.md`.

## The system-design sample 2 (the second edition of its own book, V2, built 27 to 28 December)

| File | Version and time | Lines |
|---|---|---|
| book-sd/book.json | (settings file, no stamp line; unchanged) | 17 |
| book-sd/chapters/00-front.md | V2 · 00:31 | 116 |
| book-sd/chapters/01-numbers.md | V2 · 00:31 | 790 |
| book-sd/chapters/02-numbers-b.md | V1 · 00:31 | 507 |
| book-sd/chapters/03-numbers-c.md | V1 · 00:31 | 454 |
| book-sd/chapters/04-machines-a.md | V1 · 00:31 | 375 |
| book-sd/chapters/05-machines-b.md | V1 · 00:31 | 646 |
| book-sd/chapters/90-map.md | V2 · 00:31 | 56 |
| book-sd/chapters/zz-back.html | V2 · 00:31 | 15 |
| book-sd/lib/snippets.md | V1 · 16:23 on 27 December (unchanged) | 27 |
| book-sd/sources.csv | V2 · 00:31 | 23 |
| book-sd/README.md | V2 · 00:31 | 12 |
| book-v2/tools/build.py | V18 · 00:31 | 1251 |
| book-v2/tools/figs.py | V23 · 23:28 on 27 December | 2003 |
| book-v2/style/pdf.css | V6 · 00:31 | 22 |
| book-v2/style/book.css | V10 · 16:27 on 27 December (unchanged) | 136 |

All times are Chicago time on 2026-12-28 unless marked. The check passes for both books: `python3 -I tools/build.py check` (84 cards, 330 examples) and `python3 -I tools/build.py check --book ../book-sd` (16 cards, 41 examples). To rebuild the sample, from `atlas-2.0/book-v2`: `python3 -I tools/build.py build --book ../book-sd --name NAME_V2`. Notes in `book-v2/notes/` at this check-in: this record (V6); the earlier records V1 to V5, left as they were; `TRACKS-REEVALUATION_2026-12-27_V1.md`.

## The algorithms book, editions V9 and V10 (built 28 December)

Edition V9 (20:05, 464 pages) carries the dark colours. Edition V10 (20:31, 495 pages, EPUB valid) adds the guess box and the answer box on 68 cards and was sent to him. The files are `Atlas-2.0_Axioms-Maths-Shelf-M1-M16-Problems-1-14-and-Layer-1_SAMPLE_2026-12-28_V9` and `_V10`, in the staging folder (not in the repository).

| File | Version and time | Lines |
|---|---|---|
| book-v2/chapters/00-front.md | V4 · 20:29 | 138 |
| book-v2/chapters/01-numbers.md | V3 · 20:29 | 625 |
| book-v2/chapters/02-writing-numbers.md | V4 · 20:29 | 733 |
| book-v2/chapters/03-deciding.md | V7 · 20:29 | 1515 |
| book-v2/chapters/04-flow.md | V3 · 20:29 | 1054 |
| book-v2/chapters/05-memory.md | V2 · 20:29 | 2003 |
| book-v2/chapters/06-reasoning.md | V2 · 20:29 | 1579 |
| book-v2/chapters/07-math-shelf.md | V9 · 20:29 | 3746 |
| book-v2/chapters/10-problems-l0.md | V15 · 20:29 | 3275 |
| book-v2/chapters/20-layer1.md | V23 · 20:29 | 2690 |
| book-v2/chapters/90-atlas-map.md | V2 · 20:24 on 26 December (unchanged) | 73 |
| book-v2/chapters/zz-back.html | V3 · 21:08 on 26 December (unchanged) | 11 |

The check passes: `python3 -I tools/build.py check` (84 cards, 330 examples).

## The system-design samples 3 and 4 (built 28 December), file versions at sample 4

| File | Version and time | Lines |
|---|---|---|
| book-sd/book.json | (settings file, no stamp line; unchanged) | 17 |
| book-sd/chapters/00-front.md | V6 · 21:48 | 121 |
| book-sd/chapters/01-numbers.md | V3 · 20:36 | 826 |
| book-sd/chapters/02-numbers-b.md | V2 · 20:36 | 527 |
| book-sd/chapters/03-numbers-c.md | V2 · 20:36 | 475 |
| book-sd/chapters/04-machines-a.md | V5 · 21:48 | 396 |
| book-sd/chapters/05-machines-b.md | V3 · 21:09 | 666 |
| book-sd/chapters/06-machines-c.md (Laws 13 and 14) | V3 · 20:53 | 775 |
| book-sd/chapters/07-machines-d.md (Laws 15 and 16) | V2 · 21:48 | 747 |
| book-sd/chapters/90-map.md | V6 · 21:48 | 56 |
| book-sd/chapters/zz-back.html | V7 · 21:51 | 15 |
| book-sd/lib/snippets.md | V2 · 20:05 | 45 |
| book-sd/sources.csv | V5 · 21:48 | 33 |
| book-sd/README.md | V6 · 21:48 | 12 |
| book-v2/tools/build.py | V19 · 20:05 | 1252 |
| book-v2/tools/figs.py | V26 · 21:45 | 2118 |
| book-v2/style/book.css | V11 · 20:05 | 150 |
| book-v2/style/pdf.css | V6 · 00:31 (unchanged) | 22 |
| book-v2/style/epub.css | V2 · 15:45 on 26 December (unchanged) | 14 |

Figures: V24 added `quorum` and `partition` (Laws 13 and 14), V25 added `retry` (Law 15), V26 added `hot` (Law 16). The check passes for both books: `python3 -I tools/build.py check` (84 cards, 330 examples) and `python3 -I tools/build.py check --book ../book-sd` (20 cards, 53 examples). To rebuild sample 4, from `atlas-2.0/book-v2`: `python3 -I tools/build.py build --book ../book-sd --name NAME_V1`.

## The blueprints (built 28 December, 21:16 to 21:50)

| File | Version and time | Lines |
|---|---|---|
| book-v2/blueprints/blueprint.py | V2 · 21:49 | 692 |
| book-v2/blueprints/lines-ai.csv | V1 · 21:25 | 180 |
| book-v2/blueprints/lines-genai.csv | V1 · 21:25 | 190 |

To rebuild, from `atlas-2.0/book-v2`: `python3 -I blueprints/blueprint.py algorithms|system-design|ai|genai|all --version N`. The PDFs are in the staging folder, named `Atlas-2.0_Blueprint_<track>_2026-12-28_V<N>.pdf`. Notes in `book-v2/notes/` at this check-in: this record (V7); the earlier records V1 to V6, left as they were; `BURN-PLAN_2026-12-28_V1.md`; `TRACKS-REEVALUATION_2026-12-27_V1.md`.

# Part 4. Where the work stands (Monday 28 December, about 22:00)

- **Done and checked:** the algorithms book as edition V10 (27 axioms, the maths shelf M1 to M16, Problems 1 to 14, 11 Layer 1 blocks and the page of the other 37, the Atlas map, the closing notes; a guess box and an answer box on 68 cards; dark colours). The system-design book as sample 4: sixteen laws, Part 1 and Part 2 complete, 53 examples all passing, PDF of 159 pages, EPUB valid. The four blueprints.
- **Sent to the owner:** edition V10 and sample 3 (V4), with the reading pages of the AI tracks (that evening, after 20:30); the four blueprints (at about 21:27). **Built and waiting:** sample 4 (not sent: samples do not go out at night; the first send is planned for the morning), the system-design blueprint V2 and the AI blueprint V2.
- **Next (the plan of decision 54):** Part 3 of the system-design book, the ladder of twelve rungs (one box; two tiers and an object store; a pair behind a balancer; copies nearby; several zones; split the data; precompute what readers want; survive partial failure; agree; services and cells; a second Region; run it), each rung starting at a number computed from the laws, making one change, and ending at the number that breaks it; then the one-page map of the AI book. Wake-ups on Tuesday at 00:41, 05:46 and 10:51; new work stops at 12:55.
- **Paused:** Problems 15 to 20 (Power of Two, Number of 1 Bits, Reverse Integer, Sum of Two Integers, Pow(x, n), Sqrt(x)); they come back when he says. The Duet pause is unchanged.
- **Waiting on the owner:** his comments on editions V8 to V10 (the colours, the tan Layer 1 part, the new shelf cards, the new guess and answer boxes), the reading of "alpha-beta", his reading of samples 1 to 3, and the open questions below.
- **Later, if wanted:** register the three new axioms (Zero, Base two, Gates) in the Atlas tree with `walk.py apply`; add the second row for this book to `layers/book-versions.csv` when the book is released; turn the plain-text "Law N" mentions in the chapter files of the system-design book into links; Part 4 designs, the dated cloud shelf and Part 5 of the system-design book.

# Part 5. Open questions for the owner

- How do the new dark colours look on the Boox Tab X C, and is the tan of the Layer 1 part readable?
- Do the guess and answer boxes work as he wanted ("add creatively the guesses")? Which shapes does he like best: pick one, true or false, two guesses, one number?
- Does "alpha-beta" mean the beta distribution? Card M15 is written on that reading.
- Is the reading order on the shelf opener the order he wants? Should the shelf also say which cards the AI and master's-course material leans on?
- For the AI and Gen AI tracks, should the Atlas teach the content or only map it over the books? He will decide once his course has started; the plan has the one-page map of an AI book for his yes or no.
- When should Problems 15 to 20 come back?
- Is the plan for the system-design book right (decision 37), and does the ladder of Part 3 go next, as in the plan? How do samples 1 to 4 read: the length of the programs, the plan page at the end, the habit of asking for a guess before the law is stated?
- Should the scheduled refill task of Tuesday 29 December be cancelled, since the plan needs no Duet seat before his course starts? The other choice is to reword it so that it only sends a reminder and starts nothing while the hold is on.
- The failure-book choices from 24 December are still open (see its own record); he may also want that book as a fifth blueprint.
