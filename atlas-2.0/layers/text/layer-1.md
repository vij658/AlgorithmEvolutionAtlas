<!-- V2 · 2026-12-20 17:34 CST -->
---
layer: 1
title: The first tools
---

## Model card

- Picture: a kitchen drawer of simple tools: a measuring jug, a sieve, a timer, a box of labelled jars. Each tool is just a few axioms held together in one shape, but nobody cooks by melting metal into a whisk each morning.
- Rule: a block on this layer is built from axioms only. Every call in its code goes down to layer 0 or to an earlier block of this layer.
- Cost: mostly one pass. A scan, a running total or a table lookup costs one step per item; the few library structures (sort, heap, sorted set) cost about log n steps per item, and the layer says so where it uses them.
- Breaks when: the input has structure the tools cannot see. A scan cannot remember a window, a table cannot hold keys that are too large, and a running total cannot answer a question about the middle of the row.
- Unlocks: four hundred and twelve problems, from reversing a number's digits to the first shortest-path ideas, and the building stock of every layer above.

## In hand

All twenty-four axioms of [layer 0](#layer-0): the four kinds of arithmetic, compare, fixed-width integers and floating-point numbers, bits, branch and boolean logic, repeat, stop early, call, the variable, the numbered box and the reference, character codes, place value, and the laws that let sums be regrouped, counted and trusted.

Nothing else. A layer-1 block may not lean on any other layer-1 idea that has not been built before it in the code, and it may not reach up.

## The new move

The new move is to give a habit a name. On layer 0 every problem was solved with a loop written out by hand, and the same loops kept turning up: walk the row, keep a running total, peel off the last digit, use a letter as a box number. Layer 1 writes each of those loops once, calls it a block, and lets every later problem call it instead of rewriting it.

That is a small step in code and a large one in thinking. Once the running total has a name, you stop seeing it as four lines and start seeing it as one move. A problem that needed six axioms now needs two blocks.

The wall the axioms hit is length. With only axioms, every solution restates its own loops, and a reader has to check each one again. The bigger wall is power: an axiom cannot remember anything across a loop, cannot find an item without walking to it, and cannot sort. The blocks below are the first answers to that. Some remember (accumulator, direct-address table), some count without walking (sum of 1 to n, numbers with d digits), and a handful bring in the standard library's sorting and ordered structures as black boxes, with their cost stated plainly.

## The blocks

Each block below says what it is, what it is built from and the glue that holds those parts together, and where a history is known, how people came to need it. The code for each block sits in Layer1.java under its own tag, in the order you meet them here.

### I-L0025 accumulator

**What it is.** One variable that lives outside a loop and is updated once each round: a running total, a count, the best so far. When the loop ends, the variable holds the answer. A running best past 32 bits uses the long versions of larger and smaller defined in this block, built on compare.

**Built from.** A variable and repeat, and compare for the long versions of larger and smaller. The glue is the rule that the variable is touched exactly once per round, so after k rounds it describes the first k items.

**How people came to need it.** Every adding machine has one: the register that keeps the total while the next number is keyed in. The word accumulator was used for exactly that register in the early electronic computers. [label: documented] [src: Burks, Goldstine and von Neumann, Preliminary Discussion of the Logical Design of an Electronic Computing Instrument, 1946]

### I-L0032 scan the row

**What it is.** Visit the boxes of a row in order, one at a time, first to last or last to first. The loop counter is the box number.

**Built from.** The numbered box and repeat. The glue is that the counter does two jobs at once: it counts rounds and it says which box to read.

**How people came to need it.** Reading a ledger line by line is as old as ledgers. There is no single inventor to name. [label: folklore]

### I-L0046 swap two boxes

**What it is.** Exchange the contents of two boxes by holding one in a spare variable while the other is copied across.

**Built from.** A variable and the numbered box. The glue is the spare variable: without it, the first copy would overwrite the value you still need.

**How people came to need it.** Every sorting machine that rearranges records in place needs it. It has no known first user. [label: unknown]

### I-L0045 index arithmetic

**What it is.** Box numbers are numbers, so where to read or write can be worked out: i plus n, 2i, 2i plus 1, n minus 1 minus i. Mirror, wrap round a circle, turn a row and column into one number and back.

**Built from.** The numbered box, add and multiply. The glue is that an address is an ordinary value, so all of arithmetic applies to it.

**How people came to need it.** Row-by-row storage of a table, with an element's place worked out from its row and column, was built into the first FORTRAN compiler. [label: documented] [src: Backus et al., The FORTRAN Automatic Coding System, 1957]

### I-L0026 even or odd

**What it is.** Every whole number is even or odd, and the remainder after dividing by two says which.

**Built from.** Divide with remainder. There is no glue to speak of: it is the axiom used with the divisor fixed at two, given a name because so many problems turn on it.

**How people came to need it.** The Pythagoreans split numbers into even and odd and built a theory on the split. [label: documented] [src: Euclid, Elements, Book VII, Definitions 6 and 7]

### I-L0040 divisibility

**What it is.** One number divides another exactly when the remainder is zero. Then the second is a multiple of the first.

**Built from.** Divide with remainder, asked a yes-or-no question.

**How people came to need it.** Euclid's books on numbers are mostly about which numbers measure which. [label: documented] [src: Euclid, Elements, Book VII, Definition 3]

### I-W0012 round-up division

**What it is.** The fewest pieces of size s that cover n: add s minus 1, then divide. Any leftover pushes the answer up by one.

**Built from.** Divide with remainder. The glue is the added s minus 1, which turns a leftover of any size into one more piece.

**How people came to need it.** Anyone who has packed eggs into boxes of twelve has done it. No author is known. [label: folklore]

### I-W0009 how many fit

**What it is.** When every unit costs the same, the most units a budget buys is the budget divided by the unit cost, capped by what is available.

**Built from.** Divide with remainder and compare. The glue is the cap: the division says what the money allows, the compare says what the shelf allows.

**How people came to need it.** Market arithmetic: the Rhind papyrus has problems of how many loaves a quantity of grain makes. [label: documented] [src: Rhind Mathematical Papyrus, British Museum EA 10057]

### I-L0027 digit extraction

**What it is.** Peel a number into its digits from the right: the remainder by ten is the last digit and the quotient is everything else. Any base works the same way.

**Built from.** Divide with remainder, place value and repeat. The glue is the repeat: each round hands the quotient back as the new number.

**How people came to need it.** Changing a number from one base to another by repeated division is described in Arabic arithmetic books of the tenth century. [label: documented] [src: al-Uqlidisi, Kitab al-Fusul fi al-Hisab al-Hindi, 952]

### I-L0034 assemble from digits

**What it is.** Build a number from its digits sweeping left to right: multiply what you have by the base, then add the next digit.

**Built from.** Multiply, add, place value and repeat. The glue is that each new digit pushes what you have one place left and drops in at the end.

**How people came to need it.** It is the same rule as evaluating a polynomial by nesting, which William Horner published in 1819. [label: documented] [src: Horner, A New Method of Solving Numerical Equations of All Orders, Philosophical Transactions, 1819]

### I-L0036 carry

**What it is.** A column holds one digit, so whatever overflows moves one place left as a single extra to add there. The code adds two numbers written as text in any base, and adds one to a number written as a row of digits.

**Built from.** Add, divide with remainder and place value. The glue is the split of a column's total into the digit that stays and the carry that moves.

**How people came to need it.** Pascal's calculating machine of 1642 carried from one wheel to the next mechanically, which was its chief difficulty and its pride. [label: documented] [src: Pascal, Advis nécessaire à ceux qui auront curiosité de voir la machine d'arithmétique, 1645]

### I-W0013 numbers with d digits

**What it is.** The numbers with exactly d digits run from 10 to the power d minus 1 up to one less than 10 to the d. A range of numbers can be cut into these bands and each band counted at once.

**Built from.** Place value and subtract. The glue is that the two ends of a band are powers of the base, so their difference counts the band.

**How people came to need it.** Printers counting the digits needed to number the pages of a book use exactly this split. [label: folklore]

### I-W0005 sum of 1 to n

**What it is.** The whole numbers from 1 to n add up to n times n plus 1, over 2. A run of consecutive numbers is summed in one step.

**Built from.** Add, multiply, and regroup and reorder. The glue is pairing the first term with the last: every pair adds to n plus 1, and there are n over 2 pairs.

**How people came to need it.** The story that the young Gauss found it to add 1 to 100 in class is told everywhere and never documented by him. The formula itself is much older. [label: folklore]

### I-W0024 geometric series

**What it is.** The sum 1 plus k plus k squared up to k to the m equals k to the m plus 1, minus 1, over k minus 1. In base k it is written as a row of ones.

**Built from.** Multiply, subtract, the distributive law and place value. The glue is that multiplying the sum by k moves every term up one place, so the two sums differ only at their ends.

**How people came to need it.** Euclid proved the sum of a geometric progression. [label: documented] [src: Euclid, Elements, Book IX, Proposition 35]

### I-L0030 modular arithmetic

**What it is.** The remainder of a sum or product depends only on the remainders of its parts, so you may reduce at every step and keep the numbers small. The code also fixes the usual modulus, one billion and seven.

**Built from.** Divide with remainder and the distributive law. The glue is to write each number as a multiple of m plus its remainder and expand: the multiples of m drop out.

**How people came to need it.** Gauss gave it its notation and made it a subject. [label: documented] [src: Gauss, Disquisitiones Arithmeticae, 1801]

### I-L0038 binary doubling

**What it is.** Doubling again and again reaches any size in about log base 2 steps, and any whole number is the sum of the doublings its binary digits pick. The code raises a number to a power this way, with or without a modulus.

**Built from.** Add, place value and repeat. The glue is the binary digits of the exponent: each one says whether to keep the current doubling.

**How people came to need it.** The method is in Pingala's work on poetic metre, from before 200 BC, and in the Rhind papyrus's way of multiplying. [label: documented] [src: Knuth, The Art of Computer Programming, Volume 2, section 4.6.3]

### I-L0039 guess and refine

**What it is.** Start from any guess and keep replacing it with a better one made from itself. Stop when it stops getting better. The code finds whole-number square roots and refines any decimal guess.

**Built from.** Repeat and compare. The glue is the stopping test: the guess is compared with the one before.

**How people came to need it.** Heron of Alexandria refined square roots by averaging a guess with the number divided by the guess. [label: documented] [src: Heron of Alexandria, Metrica, Book I]

### I-W0030 bits as flags

**What it is.** Keep yes-or-no facts about a few items as the bits of one number. The whole set fits in one box and can be flipped, counted or used as a table index in one step.

**Built from.** Bitwise operations and place value. The glue is that bit i of one number is the fact about item i.

**How people came to need it.** Status words with one bit per device were standard in early machine programming. No single source names a first. [label: unknown]

### I-A0802 Power of two check

**What it is.** A positive number is a power of two exactly when it has one bit set, which shows as n AND n minus 1 being zero.

**Built from.** Bitwise operations, place value and subtract. The glue is that subtracting one flips the lowest one bit and every zero below it.

**How people came to need it.** It is one of the tricks collected in the MIT memo known as HAKMEM. [label: documented] [src: Beeler, Gosper and Schroeppel, HAKMEM, MIT AI Memo 239, 1972]

### I-A0816 Lowest set bit trick

**What it is.** Pick out the lowest one bit of a number with x AND minus x, or drop it with x AND x minus 1.

**Built from.** Bitwise operations and subtract. The glue is two's complement: negation flips every bit above the lowest one and leaves it and the zeros below alone.

**How people came to need it.** Peter Wegner used x AND x minus 1 to count bits in 1960. [label: documented] [src: Wegner, A technique for counting ones in a binary computer, Communications of the ACM, 1960]

### I-L0058 xor cancels itself

**What it is.** A value xored with itself is zero, and zero changes nothing. In a long xor every value that appears twice disappears.

**Built from.** Bitwise operations, and regroup and reorder. The glue is that xor can be regrouped, so equal values meet and vanish whatever their order.

**How people came to need it.** Parity checks on punched tape and in memory rely on it. [label: unknown]

### I-A0807 Reverse bits

**What it is.** Mirror the bits of a fixed-width number: take the lowest bit of the input and push it onto the answer from the right, once per bit place.

**Built from.** Bitwise operations, repeat and place value.

**How people came to need it.** Fast Fourier transforms reorder their data by reversed bit order. [label: documented] [src: Cooley and Tukey, An algorithm for the machine calculation of complex Fourier series, 1965]

### I-A0573 Gray code generation

**What it is.** List all n-bit numbers so neighbours differ in exactly one bit, by taking each i xored with i shifted right by one.

**Built from.** Bitwise operations and repeat.

**How people came to need it.** Frank Gray patented the code for reading positions without glitches. [label: documented] [src: Gray, Pulse Code Communication, US Patent 2,632,058, 1953]

### I-A0772 Gray code math

**What it is.** The Gray code of n is n xor n shifted right; going back xors together every right shift of the code.

**Built from.** Bitwise operations and place value. The glue is that each shift undoes one layer of the xor.

**How people came to need it.** It follows directly from Gray's patent, and the inverse is worked out in the same tradition. [label: documented] [src: Gray, Pulse Code Communication, US Patent 2,632,058, 1953]

### I-A0812 Bitwise AND of range

**What it is.** The AND of every number in a range keeps only the leading bits the two ends share. Shift both right until they match, then shift back.

**Built from.** Bitwise operations and repeat.

**How people came to need it.** A puzzle about binary counting more than a field with a history. [label: unknown]

### I-A0512 Nim game theory

**What it is.** In Nim the player to move loses exactly when the xor of the pile sizes is zero. From any other position some move makes it zero.

**Built from.** Bitwise operations, regroup and reorder, and induction. The glue is the induction: from zero every move leads to non-zero, and from non-zero some move leads back to zero.

**How people came to need it.** Charles Bouton gave the full theory and named the game. [label: documented] [src: Bouton, Nim, a game with a complete mathematical theory, Annals of Mathematics, 1901]

### I-L0043 direct-address table

**What it is.** When keys are small whole numbers, or letters read as numbers, use the key as the box number. One read finds the value and one write changes it.

**Built from.** The numbered box and character codes. The glue is that the key itself is the address.

**How people came to need it.** Tally sheets with one column per letter or per value are as old as counting stock. Knuth calls the method direct addressing. [label: documented] [src: Knuth, The Art of Computer Programming, Volume 3, section 6.4]

### I-L0044 grid of boxes

**What it is.** A row whose boxes each hold a whole row. An item is found with two numbers: the row, then the place within it.

**Built from.** The numbered box and the reference. The glue is that each box of the outer row holds a reference to an inner row. The code also says which cells are inside the grid and lists the four and eight steps to a neighbour.

**How people came to need it.** Tables of numbers on clay tablets are four thousand years old. In programming, two-dimensional arrays came with FORTRAN. [label: documented] [src: Backus et al., The FORTRAN Automatic Coding System, 1957]

### I-L0048 linked node

**What it is.** One item that carries the address of the next, so a chain can grow without its items sitting side by side.

**Built from.** The reference and the numbered box. The glue is the pair: one part holds the value, the other the way to the next node.

**How people came to need it.** Newell, Shaw and Simon built list structures for their Logic Theory Machine. [label: documented] [src: Newell and Shaw, Programming the Logic Theory Machine, 1957]

### I-A0135 Intersection of two lists

**What it is.** Find where two linked lists join: walk both, and send each walker to the other list's head when it runs out. Both cover the same distance and meet at the join.

**Built from.** The reference, repeat and compare. The glue is the switch of heads, which evens out the two lengths.

**How people came to need it.** A well-known interview puzzle. No first author is known. [label: folklore]

### I-A0321 Union-find with path compression

**What it is.** Keep items in groups where each item points at a parent and the root names the group. Find walks up to the root; union points one root at the other.

**Built from.** The reference, the numbered box and repeat. The glue is the parent number each item keeps, and the shortcut that points every item on a walked path straight at the root.

**How people came to need it.** Galler and Fischer introduced the structure for equivalence statements in compilers, and Tarjan showed how little path compression costs. [label: documented] [src: Galler and Fischer, An improved equivalence algorithm, Communications of the ACM, 1964; Tarjan, Efficiency of a good but not linear set union algorithm, Journal of the ACM, 1975]

### I-W0017 recursion

**What it is.** A procedure that solves a problem by calling itself on a smaller version, until a case small enough to answer at once.

**Built from.** Call, branch and induction. The glue is the smallest case answered directly; induction shows every size gets answered.

**How people came to need it.** John McCarthy made recursive functions the centre of Lisp. [label: documented] [src: McCarthy, Recursive functions of symbolic expressions and their computation by machine, Communications of the ACM, 1960]

### I-L0057 monotone predicate

**What it is.** A yes-or-no test along an ordered range that says no up to one point and yes from there on, never flipping back. The point where it flips is what a search can find.

**Built from.** Order is transitive and boolean logic. The glue is that the test and the order agree. The code finds the first yes by halving the range.

**How people came to need it.** John Mauchly described binary search in the Moore School lectures, and Knuth traces the history. [label: documented] [src: Knuth, The Art of Computer Programming, Volume 3, section 6.2.1]

### I-L0059 amortized cost

**What it is.** Some steps are slow, but when each item can be handled only a fixed number of times, the slow steps are rare and the average stays small. The code is a row that doubles its room when full.

**Built from.** Counting steps, and regroup and reorder. The glue is to add the cost up item by item instead of step by step.

**How people came to need it.** Robert Tarjan named and formalised the idea. [label: documented] [src: Tarjan, Amortized computational complexity, SIAM Journal on Algebraic and Discrete Methods, 1985]

### I-W0036 sort the row

**What it is.** Put a row in rising order with the library sort, used as a black box that takes about n log n compares.

**Built from.** Compare, order is transitive and counting steps. The glue is the library's promise: each item is no larger than the next, and transitivity puts every pair in order.

**How people came to need it.** Hollerith's tabulating machines sorted punched cards for the 1890 census, and von Neumann wrote a merge sort for one of the first stored-program designs. [label: documented] [src: Knuth, The Art of Computer Programming, Volume 3, section 5.5]

### I-W0037 priority queue

**What it is.** A bag that always gives up its smallest, or largest, item first, used as a black box at about log n steps an add or remove.

**Built from.** Compare, order is transitive and counting steps.

**How people came to need it.** J. W. J. Williams published the binary heap with heapsort. [label: documented] [src: Williams, Algorithm 232: Heapsort, Communications of the ACM, 1964]

### I-W0039 sorted set

**What it is.** A set or map kept in key order. Add, remove, smallest, largest and nearest key above or below each take about log n steps.

**Built from.** Compare, order is transitive and counting steps.

**How people came to need it.** Adelson-Velsky and Landis gave the first balanced search tree. [label: documented] [src: Adelson-Velsky and Landis, An algorithm for the organization of information, 1962]

### I-W0018 intervals overlap

**What it is.** Two stretches on a line share a point exactly when neither ends before the other begins.

**Built from.** Compare and boolean logic. The glue is to test the two ways they could miss and say no to both.

**How people came to need it.** Timetables and room bookings ask it every day. [label: folklore]

### I-W0011 lines through a square

**What it is.** Two squares of a board share a row, a column or a diagonal exactly when one coordinate difference is zero or the two differences are equal in size.

**Built from.** Subtract, compare and boolean logic.

**How people came to need it.** The eight queens puzzle, posed by Max Bezzel in 1848, is built on this test. [label: documented] [src: Bezzel, Schachzeitung, 1848]

### I-W0025 Manhattan distance by sum and difference

**What it is.** The grid distance between two points is the larger of the gaps in x plus y and in x minus y. The farthest pair comes from the extremes of those two values.

**Built from.** Add, subtract and compare. The glue is a turn of the grid by forty-five degrees.

**How people came to need it.** Hermann Minkowski studied this distance in his geometry of numbers. [label: documented] [src: Minkowski, Geometrie der Zahlen, 1896]

### I-W0019 Pythagorean theorem

**What it is.** In a right triangle the long side squared is the sum of the other two sides squared. A straight-line distance comes from two perpendicular gaps, and comparing squares avoids square roots.

**Built from.** Multiply and add.

**How people came to need it.** Babylonian tables list such triples, and Euclid proved the theorem. [label: documented] [src: Euclid, Elements, Book I, Proposition 47]

### I-W0014 law of cosines

**What it is.** In any triangle the three sides fix every angle: the cosine of an angle is b squared plus c squared minus a squared, over 2bc.

**Built from.** Multiply, subtract and floating-point numbers.

**How people came to need it.** Euclid stated it for obtuse and acute triangles without the word cosine. [label: documented] [src: Euclid, Elements, Book II, Propositions 12 and 13]

### I-A0796 Polygon area (shoelace)

**What it is.** The area of a polygon from its corners: add the cross products of each pair of neighbouring corners and take half the absolute value.

**Built from.** Multiply, subtract and add.

**How people came to need it.** Albrecht Meister described it in 1769. [label: documented] [src: Meister, Generalia de genesi figurarum planarum, 1769]

### I-W0031 pair largest with largest

**What it is.** To make a sum of products as large as possible, pair the largest with the largest, the next with the next. Opposite orders make it smallest.

**Built from.** The distributive law, multiply and compare. The glue is that uncrossing two partners changes the sum by a product of two differences that is never negative.

**How people came to need it.** It is the rearrangement inequality. [label: documented] [src: Hardy, Littlewood and Pólya, Inequalities, 1934, section 10.2]

### I-A0765 Inclusion-exclusion

**What it is.** The size of a union is the sum of the sizes minus the overlaps of each pair, plus the overlaps of each three, and so on with alternating signs.

**Built from.** Add, subtract and boolean logic. The glue is that an item in both sets was counted twice, so the overlap is taken off once.

**How people came to need it.** Abraham de Moivre used it in the theory of chances. [label: documented] [src: de Moivre, The Doctrine of Chances, 1718]

### I-A0662 Polynomial hashing

**What it is.** Turn a sequence into one number by treating its items as digits in a large base and taking the remainder by a large prime. Equal sequences get equal codes; unequal ones rarely clash. Prefix codes let any slice be hashed in one step.

**Built from.** Place value, multiply, add and divide with remainder.

**How people came to need it.** Karp and Rabin used it to search text. [label: documented] [src: Karp and Rabin, Efficient randomized pattern-matching algorithms, IBM Journal of Research and Development, 1987]

### I-W0040 Long division to decimal digits

**What it is.** Write a fraction as decimal digits by dividing, multiplying the remainder by ten and dividing again, one digit per step.

**Built from.** Divide with remainder, multiply and repeat.

**How people came to need it.** Decimal fractions were taught in Europe by Simon Stevin. [label: documented] [src: Stevin, De Thiende, 1585]

### I-A0953 Rejection sampling

**What it is.** Get an even choice over an awkward set by drawing evenly from a bigger, easy set and drawing again whenever the draw lands outside.

**Built from.** Repeat, branch and divide with remainder.

**How people came to need it.** John von Neumann described the method. [label: documented] [src: von Neumann, Various techniques used in connection with random digits, 1951]

### I-A0981 Gradient descent

**What it is.** Find a low point of a smooth cost by stepping downhill from a guess and shrinking the step when a move no longer helps.

**Built from.** Floating-point numbers, repeat and compare.

**How people came to need it.** Augustin-Louis Cauchy proposed it for solving systems of equations. [label: documented] [src: Cauchy, Méthode générale pour la résolution des systèmes d'équations simultanées, Comptes Rendus, 1847]

## The problems

Four hundred and twelve problems stand on this layer: 333 with code, 42 premium problems kept as number and title, and 37 recent ones kept as number and title because they are newer than this book can recall reliably. They are listed in layers/title-only.csv.

The first ones are the cleanest. Plus One is carry. Integer to Roman is a direct-address table of numerals. Reverse Bits and Power of Two are single bit blocks. Each of them would have taken a page of loops on layer 0; here each is a few calls.

As the numbers rise, the problems start to combine three or four blocks. Find All People With Secret sorts meetings and runs union-find moment by moment. Abbreviating the Product of a Range counts factors with divisibility, keeps the last digits with modular arithmetic and the first digits with floating point. The sorted set and the priority queue turn up whenever the problem keeps asking for the smallest or the next.

Some placements did not fit the code, and the code says so with a doubt line instead of a forced call. The doubts gather around a few patterns: a scan that stops early is already the axiom firstIndex; a running total checked at every step is not a fold; the grid is often the input itself. The session reports list them for the lead.

## Where it leads

Layer 1 can walk a row, count, look up and sort. It cannot remember a stretch of the row without walking it again. Ask for the sum of every window of length k, or the longest run with no repeat, and a scan has to restart at every position.

Layer 2 fixes that with the first blocks built from blocks: prefix sums made from the accumulator, two pointers made from the scan, the sliding window made from both. The tools in this drawer become the parts of the next.
