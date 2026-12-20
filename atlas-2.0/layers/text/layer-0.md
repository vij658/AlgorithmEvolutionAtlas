<!-- V2 · 2026-12-20 17:27 CST -->
---
layer: 0
title: The axioms
---

## Model card

- Picture: a carpenter's bench before any furniture exists: a saw, a hammer, a ruler, a pot of glue. Nothing on it is a chair, but every chair will be made with these and nothing else.
- Rule: a block on this layer needs nothing. You cannot explain it in terms of anything smaller that this book uses.
- Cost: counted as one step each, which is what makes them fundamental. Adding two numbers, reading box number 7, testing a bit: each is one operation in the code, and the book counts it as one step. How many moves the hardware makes inside it is below the line this book draws.
- Breaks when: the value does not fit in the box. An `int` is 32 bits, so 2,147,483,647 + 1 wraps round to -2,147,483,648. A `double` keeps about 16 digits, so 0.1 + 0.2 is only close to 0.3. A number wider than a word, such as one with 50 digits, is no longer one `+` but a loop over its pieces, and the one-step count no longer holds.
- Unlocks: everything. Thirty-seven problems stand on axioms alone, and every block on every later layer is built from these twenty-four.

## In hand

Nothing. This is the bottom of the book. Everything in hand on later layers starts here, and this layer is the only one that may use the language's own operators without naming a block for them.

## The new move

Every story about algorithms has to begin somewhere, and the honest place to begin is with the operations that code can use without taking them apart. There are only a few of them. Code can add, subtract, multiply and divide whole numbers. It can compare two values. It can keep a value in a named box, keep many values in a row of numbered boxes, and keep in one box the number of another. It can test a yes-or-no fact and pick a path, repeat a set of steps, leave early, and run a set of steps by name.

To these the book adds a handful of facts that are not moves at all but truths about numbers and order: a digit's worth depends on its place, multiplication spreads over addition, sums come out the same in any order, more pigeons than holes means a shared hole, a chain of true steps proves every case, order passes along a chain, and cost is counted in steps. None of these can be taken apart into smaller pieces that this book uses. That is what makes them axioms.

There is no wall to climb on this layer, because there is nothing below it. The wall is above: try to solve anything interesting with one axiom and you will find it needs two or three working together. Layer 1 is where they start to combine.

## The blocks

Each axiom is a coding axiom: an operation or a law that the code can use as it stands, and that the book counts as one step. How many moves the hardware makes inside it does not matter here. An axiom starts with what it is, then has up to three marked parts. A Fact, in its own box, depends on the language or the machine, so you keep it in memory: it cannot be derived. The Logic, in its own box, says why the axiom cannot be taken apart; it holds in any language, so you can rebuild it. The story says how people came to need it, and it is there to make the axiom stay. The code is the axiom given a name, so that every later layer can point at it. Read the checks: they are the smallest proofs that the axiom does what it says.

### I-L0001 add

**What it is.** Two quantities become one: their sum. Three apples and four apples are seven apples: 3 + 4 = 7. In code one `+` adds any two numbers that fit, and the book counts it as one step.

**Fact (Java).** An `int` plus an `int` is worked out in 32 bits even when the answer goes into a `long`: `long x = a + b` wraps first and widens after. Write `(long) a + b` to add in 64 bits.

**Logic: why it cannot be taken apart.** You could say that adding is counting on, one at a time, but counting on is itself adding one. Adding is where counting turns into arithmetic, so the book takes it as given.

**How people came to need it.** Tally marks scratched on bones are tens of thousands of years old, and they are often read as the first records of counting. Whether their makers ever combined two tallies into one is a guess, and scholars disagree about what the marks mean. [label: folklore]

### I-L0002 subtract

**What it is.** How much one quantity exceeds another: their difference. It also answers how far apart two points sit on a line, and how much is left after you take some away.

**Logic: why it cannot be taken apart.** Subtraction undoes addition, but undoing is a new move: knowing how to add three does not by itself tell you how to remove it. The machine has its own instruction for it.

**How people came to need it.** The Rhind papyrus, an Egyptian scribe's workbook copied around 1550 BC, works problems of dividing loaves and measuring grain that need taking away as well as adding. [label: documented] [src: Rhind Mathematical Papyrus, British Museum EA 10057]

### I-L0003 multiply

**What it is.** Repeated addition done at once. Six groups of seven, numbered 0 to 5, are six different groups of the same size: 7₀ + 7₁ + 7₂ + 7₃ + 7₄ + 7₅ = 42, which is 6 × 7. In code one `*` asks for the whole sum, and the book counts it as one step, however large the numbers are, as long as the answer fits.

**Fact (Java).** `int * int` is also worked out in 32 bits: `100000 * 100000` wraps to 1,410,065,408, not 10,000,000,000. Write `100000L * 100000` to multiply in 64 bits.

**Logic: why it cannot be taken apart.** On paper you could add seven six times, but that costs six steps where the code spends one. The book treats one multiplication as one move because that is what the language gives you.

**How people came to need it.** The same Rhind papyrus multiplies using only doubling and adding. To do 6 times 7, double the 7 as often as needed:
- 7 × 1 = 7
- 7 × 2 = 14
- 7 × 4 = 28
Six is 2 + 4, so 6 × 7 = 14 + 28 = 42. In general, write the multiplier as a sum of powers of 2, and the product is the sum of the matching doublings. That idea comes back on layer 1 as binary doubling. [label: documented] [src: Rhind Mathematical Papyrus, British Museum EA 10057]

### I-L0004 divide with remainder

**What it is.** Split a whole number by another into how many fit and what is left: 17 divided by 5 is 3, with 2 left, because 17 = 3 × 5 + 2. In Java these are the operators `/` and `%`.

**Fact (Java).** `/` drops the fraction toward zero and `%` takes the sign of the left number: -7 / 2 is -3 and -7 % 2 is -1. Dividing a whole number by zero throws an error.

**Logic: why it cannot be taken apart.** You could subtract 5 from 17 until you cannot, counting as you go, but that costs as many steps as the quotient is large. One division gives both answers at once, and they always agree: three fives and two make seventeen.

**How people came to need it.** Euclid's Elements, written around 300 BC, opens its book on numbers by taking the smaller number away from the larger as often as it goes and keeping what is left. That leftover is the remainder, and it drives the oldest named algorithm in this book. [label: documented] [src: Euclid, Elements, Book VII, Propositions 1 and 2]

### I-L0005 compare

**What it is.** Decide whether one value is smaller than, equal to, or larger than another. It is the question every `if` asks: if a is smaller than b take one road, else take the other. The code says it first as a plain if and else, then as a number, -1, 0 or 1, which is the same convention Java's own comparing uses. From it come the larger of two and the smaller of two.

**Fact (Java).** `Integer.compare(a, b)` follows the same convention: negative, zero or positive. Comparing by `a - b` is a trap, because the difference can wrap round and flip the sign.

**Logic: why it cannot be taken apart.** You might subtract and look at the sign, but looking at the sign is itself a comparison with zero. Comparing is the one question code can ask about a number without changing it.

**How people came to need it.** Nobody knows who first asked which of two heaps was bigger. Balances for weighing goods appear in very old trading records, but the act of comparing is older than any record of it. [label: unknown]

### I-L0006 fixed-width integer

**What it is.** A machine number has a fixed number of bits, n. It can tell apart only 2ⁿ whole numbers, from -2ⁿ⁻¹ to 2ⁿ⁻¹ - 1. For n = 32 that is -2,147,483,648 to 2,147,483,647. One more than the largest is 2³¹, which does not fit, so it reads as 2³¹ - 2³² = -2³¹, the smallest: the way a car's odometer rolls over to zero.

**Fact (Java).** An `int` is 32 bits and a `long` is 64. A `short` is 16 and a `byte` is 8. Another language may choose differently.

**Logic: why it cannot be taken apart.** n bits can tell apart only 2ⁿ values, so one step past the top has to wrap round or fail. It is not a move but a limit of the box the number lives in. No algorithm changes it; every algorithm has to live with it.

**How people came to need it.** A signed 16-bit number holds -2¹⁵ to 2¹⁵ - 1, which is -32,768 to 32,767. In 1996 the first Ariane 5 rocket had to turn a 64-bit fractional number, tied to its sideways speed, into one of those 16-bit whole numbers. The same code had run on the older Ariane 4, whose values stayed in range. Ariane 5 flew a faster early path, so the value went past 32,767. The conversion failed with nothing to catch it, the guidance computer stopped, and about forty seconds into the flight sequence the rocket broke up. [label: documented] [src: Ariane 501 Inquiry Board report, July 1996]

### I-L0007 floating-point number

**What it is.** A number with a fractional part is stored as a few binary digits and a scale, so most fractions are kept only approximately. A tenth has no finite binary form (it repeats, 0.000110011…), just as a third has no finite decimal form (0.333…). So two such numbers are compared with a tolerance, never with `==`.

**Fact (Java).** A `double` is 64 bits and keeps about 16 significant digits; a `float` is 32 bits and keeps about 7. In Java, `0.1 + 0.2` prints as 0.30000000000000004.

**Logic: why it cannot be taken apart.** A fixed number of binary digits can hold only some fractions exactly: the ones that are sums of powers of 2, such as 0.5 and 0.25. Every other fraction is rounded, and no cleverness removes that.

**How people came to need it.** In 1991 a Patriot missile battery at Dhahran failed to stop an incoming missile. Its clock counted tenths of a second in a binary format that could not hold a tenth exactly, and after about a hundred hours the small error had grown to a third of a second. [label: documented] [src: US GAO report IMTEC-92-26, 1992]

### I-L0008 bitwise operations

**What it is.** A number is a row of bits, and and, or, xor, not and the shifts act on every bit of it at once. Bit 1 of 6 is 1, because 6 is 110 in binary.

**Fact (Java).** `>>` shifts right and keeps the sign; `>>>` shifts right and fills with zeros. A shift count is taken modulo 32 for an `int` and modulo 64 for a `long`, so `1 << 32` is 1, not 0.

**Logic: why it cannot be taken apart.** Each of these is one operator in code, and it acts on all 32 or 64 bits together. Simulating them with division by two would cost a step per bit.

**How people came to need it.** George Boole wrote an algebra of yes and no in 1854. In 1938 Claude Shannon showed that switching circuits obey the same algebra, which is why the machine can do it to every bit at once. [label: documented] [src: Boole, An Investigation of the Laws of Thought, 1854; Shannon, A Symbolic Analysis of Relay and Switching Circuits, 1938]

### I-L0009 branch

**What it is.** Choose between two actions on a yes-or-no test: if the test holds, do one thing, else do the other.

**Fact (Java).** The test in an `if` must be a `boolean`. Java does not treat 0 or null as false.

**Logic: why it cannot be taken apart.** Everything else on this layer runs straight through. A branch is the only way a program can behave differently on different inputs, so nothing smaller can stand in for it.

**How people came to need it.** Every recipe has a step that says: if the dough is sticky, add flour. Charles Babbage's plans for his Analytical Engine are often said to have let the machine act on its own results, but who first built a conditional step into a real machine is not something this book can settle. [label: unknown]

### I-L0010 boolean logic

**What it is.** Combine yes-or-no facts with and, or and not. A box is bulky if any side is long or its volume is large; it is both bulky and heavy only if both facts hold.

**Fact (Java).** `&&` and `||` stop as soon as the answer is known, so `x != 0 && 10 / x > 1` never divides by zero. `&` and `|` on booleans work out both sides.

**Logic: why it cannot be taken apart.** And, or and not are the grammar of conditions. You could write them as nested branches, but the facts themselves come first and the branches only use them.

**How people came to need it.** Boole's algebra of 1854 treated true and false as quantities with their own rules of combination, the rules this block follows. [label: documented] [src: Boole, An Investigation of the Laws of Thought, 1854]

### I-L0011 repeat

**What it is.** Do a step again and again while a condition holds: a loop, counted or open-ended. Halve 100 while it is even and you stop at 25.

**Logic: why it cannot be taken apart.** Without repetition a program does at most as many steps as it has lines. Every algorithm whose work grows with its input stands on this block.

**How people came to need it.** In her notes on the Analytical Engine, Ada Lovelace laid out a calculation of Bernoulli numbers in which a group of operations is used over and over, and she discussed such cycles directly. [label: documented] [src: Lovelace, Notes on Menabrea's Sketch of the Analytical Engine, 1843, Note G]

### I-L0012 stop early

**What it is.** Leave a loop or a method the moment the answer is known. Looking for the first number whose square passes 20, you stop at 5 and never look at 6.

**Fact (Java).** `break` leaves the loop, `continue` skips to the next round, and `return` leaves the method.

**Logic: why it cannot be taken apart.** A loop that runs to its end costs its full length every time. Stopping early is a separate move, and it is what makes searches cheap on lucky inputs.

**How people came to need it.** Anyone searching a shelf stops at the book they want. Who first made it a named instruction is not recorded in anything this book could check. [label: unknown]

### I-L0013 call

**What it is.** Give a sequence of steps a name, then run it by name: pass values in and get one back. Squaring 9 by calling a squaring routine gives 81.

**Fact (Java).** Java passes arguments by value: a method gets a copy of a number, or a copy of a reference, so it cannot change the caller's variable. It can change what a reference points at.

**Logic: why it cannot be taken apart.** A call is how a program reuses its own steps without copying them. This whole book rests on it: every later layer calls the blocks below it by name.

**How people came to need it.** The first book on programming a stored-program computer, about the Cambridge EDSAC, built its programs from a library of subroutines entered and left in a standard way. [label: documented] [src: Wilkes, Wheeler and Gill, The Preparation of Programs for an Electronic Digital Computer, 1951]

### I-L0014 variable

**What it is.** A named box that holds one value, which can be read or overwritten. In the code it is a box of one cell, so that even a step passed into another method can change it.

**Fact (Java).** A lambda or another method cannot change a local variable, which is why the code keeps the value in a box of one cell.

**Logic: why it cannot be taken apart.** Every running total, every best-so-far and every counter is a variable. Without one, a program cannot remember anything from one step to the next.

**How people came to need it.** In 1591 François Viète began writing letters for unknown and given quantities, so that a rule could be stated once for all numbers. A program's variable is a box with such a name. [label: documented] [src: François Viète, In artem analyticem isagoge, 1591]

### I-L0015 numbered box

**What it is.** Memory is a row of boxes numbered from zero, and box i can be read or written whatever i is, counted as one step. An array is a stretch of such boxes.

**Fact (Java).** Boxes are numbered from 0, so an array of n boxes ends at n - 1, and reading outside it throws an error. `new int[n]` starts with every box at 0.

**Logic: why it cannot be taken apart.** Reading box 7 does not mean walking past boxes 0 to 6. That reach by number, counted as one step, is a promise the machine makes, and half the blocks in this book depend on it.

**How people came to need it.** Von Neumann's 1945 report on the EDVAC describes a memory of numbered places that hold both numbers and instructions. [label: documented] [src: von Neumann, First Draft of a Report on the EDVAC, 1945]

### I-L0016 reference

**What it is.** A box can hold the number of another box, so one thing can point at another. Start at box 0, follow what it holds to box 2, follow again to box 1.

**Fact (Java).** An object variable holds a reference, not the object. `null` is the reference to nothing, and `==` on two references asks whether they point at the same object.

**Logic: why it cannot be taken apart.** Pointing is a different use of a number: not as a quantity but as a place. Lists, trees and graphs are all built from it.

**How people came to need it.** The list-processing languages of the late 1950s built their data from cells that held the address of the next cell. John McCarthy's 1960 paper on Lisp describes such cells. [label: documented] [src: McCarthy, Recursive Functions of Symbolic Expressions and Their Computation by Machine, 1960]

### I-L0017 character code

**What it is.** A letter is a small whole number, and text is a row of numbers shown as letters. 'A' is 65, so 'd' minus 'a' is 3, its place in the alphabet.

**Fact (Java).** A `char` is a 16-bit unsigned number. 'A' is 65 and 'a' is 97, so `'d' - 'a'` is 3.

**Logic: why it cannot be taken apart.** It is an agreement, not a calculation. Once letters are numbers, every move on numbers works on text too.

**How people came to need it.** Telegraph codes already turned letters into signals. The 1963 American standard code, ASCII, fixed the numbers that Java's first 128 characters still use. [label: documented] [src: American Standards Association, X3.4-1963]

### I-L0018 positional notation

**What it is.** A digit's worth depends on its place: in 4096 the 9 is worth ninety, because it sits in the tens place. A number is the sum of each digit times the base to the power of its place.

**Logic: why it cannot be taken apart.** It is a way of writing that turns ten symbols into every number. Digit extraction, carrying, binary and hashing all come out of it.

**How people came to need it.** Babylonian scribes wrote numbers by place in base 60 about four thousand years ago. Indian mathematicians had a decimal place system with a zero by the seventh century, and it reached Europe through Arabic texts. [label: documented] [src: Georges Ifrah, The Universal History of Numbers, 2000]

### I-L0019 distributive law

**What it is.** a times (b plus c) equals a times b plus a times c. Multiplying a sum is the same as adding the products, so one multiplication can do the work of many.

**Logic: why it cannot be taken apart.** It is a law that ties the two operations together, not a step of either. Remainders, the sum of a series and pairing large with large all lean on it.

**How people came to need it.** Euclid stated it with rectangles: a rectangle on one line and a line cut into pieces equals the rectangles on the pieces. [label: documented] [src: Euclid, Elements, Book II, Proposition 1]

### I-L0020 regroup and reorder

**What it is.** Sums and products come out the same in any order and any grouping. So do xor, the larger of two and the smaller of two. Combine 1 to 5 in pairs, then pairs of pairs, and you still get 15.

**Logic: why it cannot be taken apart.** It is a law, not a move. It is what lets an algorithm add things in whatever order is convenient, cancel equal values that never sit next to each other, and split work into halves.

**How people came to need it.** The words commutative and distributive were coined by François Servois in 1814, when mathematicians began to state the rules of algebra as rules. [label: documented] [src: Servois, Essai sur un nouveau mode d'exposition des principes du calcul différentiel, 1814]

### I-L0021 pigeonhole

**What it is.** Put more things than boxes and some box holds at least two. Put 13 letters in 12 slots and one slot gets two; it gets at least 13 over 12, rounded up.

**Logic: why it cannot be taken apart.** It is a counting fact, true before any algorithm runs. It tells you when a repeat must exist, which is how several later blocks know where to look.

**How people came to need it.** Peter Gustav Lejeune Dirichlet used it in number theory in the 1830s and it often carries his name, but a French book by Jean Leurechon used it in 1622. [label: documented] [src: Rittaud and Heeffer, The pigeonhole principle, two centuries before Dirichlet, Mathematical Intelligencer, 2014]

### I-L0022 induction

**What it is.** If something holds for the smallest case, and each case follows from the one before, it holds for every case. In code: the value at 0 is given, and each later value is made from the one before it.

**Logic: why it cannot be taken apart.** It is how a finite argument covers infinitely many inputs. Every loop that is correct because each round keeps a promise is correct by induction.

**How people came to need it.** Blaise Pascal used it in 1654 to prove facts about his arithmetical triangle row by row. Francesco Maurolico had argued in the same style about seventy years earlier. [label: documented] [src: Pascal, Traité du triangle arithmétique, 1654]

### I-L0023 order is transitive

**What it is.** If a comes before b and b before c, then a comes before c. So to check that a row is sorted, you only need to look at neighbours.

**Logic: why it cannot be taken apart.** It is the property that makes an order an order. Sorting, binary search and every sorted structure in this book rely on it.

**How people came to need it.** Euclid's first common notion says that things equal to the same thing are equal to each other: the same pass-along rule, for equality. [label: documented] [src: Euclid, Elements, Book I, Common Notion 1]

### I-L0024 counting steps

**What it is.** Cost is the number of basic steps taken, as a function of the size of the input. Halving a million until it reaches 1 takes 19 steps; walking down from a million one at a time takes a million.

**Logic: why it cannot be taken apart.** It is the measure every other block is judged by. Without it, the walls in this book would have no numbers on them.

**How people came to need it.** Gabriel Lamé counted the steps of Euclid's algorithm in 1844 and bounded them by the number of digits. In 1965 Hartmanis and Stearns made the count of steps, as a function of input size, a subject of its own. [label: documented] [src: Lamé, Comptes Rendus, 1844; Hartmanis and Stearns, On the Computational Complexity of Algorithms, 1965]

## The problems

Thirty-seven problems stand on axioms alone. Most are a single axiom used well: a remainder that tells the hour of a delayed train, a bit pattern that flips a number, a place value that names a spreadsheet column. Read them as warm-ups. Each one shows an axiom doing a job before the axioms start to combine into blocks of their own.

A few already strain against the layer. Excel Sheet Column Title needs place values in a system with no zero, and Nth Digit needs to skip whole bands of numbers before it can read one digit. Those two are the first hints of the blocks on layer 1: digit extraction, and numbers with d digits.

## Where it leads

Every problem on this layer was solved with one or two axioms and a loop written out by hand. The same loops keep appearing: peel the last digit with a remainder, keep a running total in a variable, walk the row box by box. Layer 1 gives those loops names. Once they have names, they can be called instead of written, and the next problems can stand on them.
