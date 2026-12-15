---
layer: 2
title: Tools made from tools
---

## Model card

- Picture: a workshop bench where the drawer tools from layer 1 have been bolted together into jigs. A mitre box is only a saw and two guides, but once it is built nobody measures the angle again.
- Rule: a block on this layer calls at least one layer-1 block, and nothing above layer 1 except earlier blocks of this layer, always by name.
- Cost: still mostly one pass, but now a pass can carry memory. Prefix sums answer any range in one step after one pass. Two pointers walk a row once from both ends. Heaps, union-find and binary search cost about log n per step, and the layer says so where they appear.
- Breaks when: the memory a pass needs is itself a structure that has to grow and shrink as the pass moves. A window whose contents change shape, a stack of open choices with a best answer per prefix, or a table of answers to smaller versions of the same question all wait for layer 3.
- Unlocks: eight hundred and seventy-seven problems, the largest layer in the book, and the first real data structures: stack, queue, linked list, tree, graph, trie and the heap-driven greedy moves.

## In hand

Everything from [layer 0](#layer-0): arithmetic, comparison, bits, branch, repeat, stop early, the variable, the numbered box, character codes and place value.

Everything from [layer 1](#layer-1): the accumulator, scanning a row both ways, swapping, index arithmetic, the direct-address table, digit extraction, even and odd, modular arithmetic, sorting as a black box, the grid of boxes, the heap and the ordered map, the plain linked node, and union-find in its simplest form.

That is a full drawer. Layer 1 could count, look up and sort. What it could not do was hold on to anything across a walk except a single number.

## The new move

The new move is to bolt two tools together and get a third that neither could be alone.

An accumulator that records every value it passes through becomes prefix sums, and suddenly the sum of any stretch is one subtraction. A scan that keeps the best so far and a scan that counts the current run together find the longest streak. A scan from the left and a scan from the right, meeting in the middle, become two pointers. A table of letters and a tree of nodes become a trie.

The wall layer 1 hit was that every question about the middle of the row meant walking it again. Ask for the sum from position 40 to position 900 and layer 1 has to add 861 numbers. Ask whether a list has a pair summing to a target and layer 1 tries every pair. The blocks below remove that repetition by remembering the right thing on the first walk.

There is a second wall: shape. Layer 1 treated every input as a row. Here the rows start to have structure. A list can be linked, a tree can branch, a graph can loop back on itself, and a set of items can merge into groups over time. Each of those shapes gets its own block, built from nodes, tables and the union-find that layer 1 already holds.

## The blocks

Each block says what it is, what it is built from and the glue that holds the parts together, and, where a history is known, how people came to need it. The code sits in Layer2.java in the order you meet the blocks here.

### I-L0033 one pass over the row

**What it is.** Walk the row once and fold every item into a single carried value: a total, a count, a flag, a position. The pass ends when the row does.

**Built from.** The accumulator idea of layer 1 written over the scan, with the variable and add of layer 0. The glue is that the carried value and the position travel together, so the step can see both.

**How people came to need it.** Punched-card tabulators did exactly this: feed every card once, keep running totals in counters. The idea is older than any one machine. [label: folklore]

### I-L0042 running best

**What it is.** Keep the largest or smallest value seen so far, and where it was. A new item replaces the best only if it beats it.

**Built from.** One pass over the row, with min and max from layer 0. The glue is the rule that the best is never worse after a step, so at the end it is the best of all.

**How people came to need it.** Any record book works this way: the fastest time stands until someone beats it. [label: folklore]

### I-W0015 current run

**What it is.** Count how long the present streak of alike items has lasted. When the streak breaks, the count drops back to one.

**Built from.** The scan and branch. The glue is that each item looks only at its neighbour, so a streak is measured without remembering where it began.

**How people came to need it.** Run-length encoding of fax and image data rests on it, but streak counting is much older than computers. [label: folklore]

### I-L0029 range by two prefixes

**What it is.** Store the running total after each item once. The sum of any stretch is then the total at its end minus the total just before its start.

**Built from.** The accumulator, the numbered box and subtract. The glue is the law of regrouping: a sum up to b is the sum up to a plus the sum between them, so the middle can be had by taking one from the other.

**How people came to need it.** Tables of cumulative totals were kept by hand long before machines, so that a clerk could answer a range question with one subtraction. [label: folklore]

### I-L0028 step-by-step simulation

**What it is.** Do exactly what the problem describes, one move at a time, and keep going until a stopping rule says to stop. Count the moves if that is the answer.

**Built from.** Repeat, stop early and the variable. The glue is the step itself, written once and called until it reports that nothing more happens.

**How people came to need it.** Before formulas, people played the process out. Many problems on this layer are of that kind: the rule is short and the cheapest correct answer is to follow it. [label: folklore]

### I-W0003 every pair once

**What it is.** Visit each unordered pair of positions exactly once: the outer position from left to right, the inner one only to its right.

**Built from.** Two nested scans. The glue is the starting point of the inner scan, one past the outer, which stops a pair from being met twice or met with itself.

**How people came to need it.** It is the handshake count: n people shake hands n(n-1)/2 times. Brute force over pairs is the first thing anyone tries, and often the right thing for small inputs. [label: folklore]

### I-W0016 split into words

**What it is.** Cut a line of text at its spaces and hand back the pieces.

**Built from.** The scan and character codes. The glue is that a space ends a word and a non-space continues one.

**How people came to need it.** Every text reader has to find words before it can count or compare them. [label: folklore]

### I-W0022 bracket depth counter

**What it is.** Walk a string of brackets and keep one number: up one at each opener, down one at each closer. The string is balanced if the number never goes below zero and ends at zero.

**Built from.** The accumulator with add and subtract, and the running best to spot the lowest point. The glue is that depth is a single counter, so one kind of bracket needs no stack.

**How people came to need it.** Compilers for arithmetic formulas needed to check nesting before they could translate it. [label: folklore]

### I-W0038 last write wins, go backward

**What it is.** When many writes hit the same places and only the last one counts, walk the writes from the end and ignore any place already written.

**Built from.** Scanning back and the direct-address table's first-sight mark. The glue is the reversed order: going backward, the first write you meet is the last one made.

**How people came to need it.** Painters and printers know it: the top coat is what shows. [label: folklore]

### I-W0010 loop one, divide for the other

**What it is.** When two quantities are tied by a sum or a product, try every value of one and compute the other by division, instead of trying every pair.

**Built from.** A scan over one choice and divide with remainder. The glue is that the second value is forced once the first is chosen.

**How people came to need it.** Change-making and coin puzzles have always been solved this way. [label: folklore]

### I-L0035 reverse the digits

**What it is.** Read a number's digits from the low end and build a new number from them in that order.

**Built from.** Digit extraction and assembling digits in a base. The glue is that peeling off the last digit and appending to a new number reverses the order for free.

**How people came to need it.** Palindromic numbers and digit puzzles appear in recreational arithmetic for centuries. [label: folklore]

### I-L0037 column addition

**What it is.** Add two numbers written as digit strings, column by column from the right, carrying when a column passes the base.

**Built from.** Digit extraction, divide with remainder and the scan. The glue is the carry: one extra variable that moves leftward between columns.

**How people came to need it.** It is the school method, and before that the abacus method, for adding numbers too long to hold in the head. [label: folklore]

### I-L0031 casting out nines

**What it is.** A number and the sum of its digits leave the same remainder when divided by nine, so the digit sum can stand in for the number.

**Built from.** Digit sums and modular arithmetic. The glue is that ten leaves remainder one when divided by nine, so every place weight does too.

**How people came to need it.** Merchants and clerks used it to check long sums by hand. Medieval arithmetic books teach it. [label: documented] [src: Leonardo of Pisa, Liber Abaci, 1202]

### I-W0035 build palindromes from half

**What it is.** A palindrome is fixed by its first half, so generate halves in order and mirror each to get the palindromes in order.

**Built from.** Appending digits and the smallest number with d digits. The glue is the mirror step, which copies the half back on itself, dropping the middle digit for odd lengths.

**How people came to need it.** It turns a search over a billion numbers into a search over tens of thousands of halves. [label: folklore]

### I-W0002 divisor pairs

**What it is.** Divisors come in pairs d and n/d, and the smaller of each pair is at most the square root, so stop there.

**Built from.** Divisibility and a scan up to the root. The glue is the pairing: finding one partner gives the other for free.

**How people came to need it.** Anyone listing factors by hand learns to stop at the square root. [label: folklore]

### I-L0041 prime number

**What it is.** A number above one whose only divisors are one and itself. Testing for one means trying divisors up to its square root.

**Built from.** Divisor pairs and divisibility. The glue is that a composite number must have a divisor no bigger than its root.

**How people came to need it.** Primes are the atoms of multiplication. Euclid proved there is no largest one. [label: documented] [src: Euclid, Elements, Book IX, Proposition 20]

### I-W0021 visit every multiple

**What it is.** From each number, step forward by that number and mark everything landed on. A whole range gets classified in one sweep.

**Built from.** The numbered box and repeat with a stride. The glue is that a composite is always landed on by a smaller prime, so whatever is never landed on is prime.

**How people came to need it.** It is the sieve credited to Eratosthenes, described in an ancient arithmetic handbook. [label: documented] [src: Nicomachus of Gerasa, Introduction to Arithmetic, Book I]

### I-A0741 Euclid's GCD

**What it is.** The greatest common divisor of two numbers equals that of the smaller and the remainder of the larger by it. Repeat until the remainder is zero.

**Built from.** Divide with remainder and repeat. The glue is that any common divisor of a and b also divides a minus a multiple of b.

**How people came to need it.** Greek geometers needed a common measure for two lengths. It is one of the oldest algorithms still in daily use. [label: documented] [src: Euclid, Elements, Book VII, Propositions 1 and 2]

### I-W0001 factorial

**What it is.** The product of the numbers from one to n, which counts the orderings of n things.

**Built from.** Multiply in one pass, with modular multiply when it grows too large. The glue is that each new item can go in any of the places among those already ordered.

**How people came to need it.** Counting arrangements is ancient, and the n! notation came much later. [label: documented] [src: Christian Kramp, Éléments d'arithmétique universelle, 1808]

### I-W0008 Fibonacci numbers

**What it is.** Each term is the sum of the two before it, starting from 0 and 1.

**Built from.** Two variables and add, rolled forward. The glue is that only the last two terms are ever needed.

**How people came to need it.** It appears as a puzzle about breeding rabbits in a medieval arithmetic book, and Indian prosodists counted metres the same way earlier. [label: documented] [src: Leonardo of Pisa, Liber Abaci, 1202]

### I-W0032 trailing zeros of a product

**What it is.** The zeros at the end of a product count its tens, and each ten needs a two and a five. Count both factors and take the smaller.

**Built from.** Factoring by repeated division and the running best. The glue is that fives are always the scarcer factor in a factorial.

**How people came to need it.** The count of a prime in n! has a classical formula. [label: documented] [src: Adrien-Marie Legendre, Essai sur la théorie des nombres, 1808]

### I-A0780 Probability by counting

**What it is.** When every outcome is equally likely, a probability is favourable outcomes over all outcomes, kept as a reduced fraction.

**Built from.** Counting and Euclid's GCD for the reduction. The glue is the assumption of equal likelihood, which turns chance into counting.

**How people came to need it.** Dividing the stakes of an unfinished game started the subject in a famous exchange of letters. [label: documented] [src: Pascal and Fermat, correspondence of 1654]

### I-A0753 Fast exponentiation

**What it is.** Raise a number to a large power by squaring: write the exponent in binary and multiply in the squares for its one bits.

**Built from.** Modular multiply and the bits of the exponent. The glue is that x to the 2k is the square of x to the k, so the work grows with the number of digits, not the size.

**How people came to need it.** Indian prosody already used the halving trick for counting, and every cryptosystem built on modular powers needs it today. [label: documented] [src: Knuth, The Art of Computer Programming, Vol. 2, section 4.6.3]

### I-A0781 Newton's square root

**What it is.** Guess a root, then replace the guess by the average of the guess and the number divided by the guess. Each step roughly doubles the correct digits.

**Built from.** Divide, add and the refine-until-stable loop of layer 1. The glue is that the guess and n over the guess sit on either side of the true root.

**How people came to need it.** The Babylonian clay tablets already show this kind of averaging for square roots, and Newton's general method came much later. [label: documented] [src: Isaac Newton, De analysi, written 1669]

### I-A0962 Josephus problem

**What it is.** People stand in a circle and every k-th one leaves. The last survivor's place follows from the answer for one fewer person, shifted by k round the circle.

**Built from.** Induction and modular arithmetic. The glue is that after one removal the circle is the same problem, renumbered from the next person.

**How people came to need it.** The puzzle is named for the historian Josephus, who tells of a circle of soldiers in his account of the Jewish war. [label: documented] [src: Flavius Josephus, The Jewish War, Book III]

### I-A0942 Reservoir sampling

**What it is.** Pick one item uniformly from a stream of unknown length: keep the i-th item with chance one in i.

**Built from.** A scan and a random remainder. The glue is a short induction: after i items, each one has been kept with chance exactly one in i.

**How people came to need it.** Tape drives could be read only once, front to back, and sampling had to happen on the way. [label: documented] [src: Jeffrey Vitter, Random Sampling with a Reservoir, 1985]

### I-A0057 Fisher-Yates shuffle array

**What it is.** Walk from the back, and swap each position with a random position at or before it. Every ordering comes out equally likely.

**Built from.** Scanning back and swap. The glue is that the last slot is filled uniformly, then the problem shrinks by one.

**How people came to need it.** Statisticians needed random orderings for experiments, first with pencil and tables, then on machines. [label: documented] [src: Fisher and Yates, Statistical Tables, 1938; Durstenfeld, Algorithm 235, 1964]

### I-A0788 Gaussian elimination

**What it is.** Solve a system of equations by using one row to clear a variable from the others, column by column, until each row pins one variable. Here it runs over bits, where subtraction is XOR.

**Built from.** Bits, flip and multiply. The glue is that adding one equation to another never changes the solutions.

**How people came to need it.** Chinese mathematicians solved linear systems this way on counting boards two thousand years ago. [label: documented] [src: The Nine Chapters on the Mathematical Art, chapter 8]

### I-A0801 Count set bits (Kernighan)

**What it is.** x AND (x minus 1) clears the lowest one bit, so count how many times you can do that before reaching zero.

**Built from.** Bitwise operations and repeat. The glue is the borrow in x minus 1, which flips exactly the lowest one bit and the zeros below it.

**How people came to need it.** The trick was published early in a short note and later made famous in a C exercise. [label: documented] [src: Peter Wegner, A technique for counting ones in a binary computer, CACM 1960]

### I-A0808 Hamming distance

**What it is.** The number of places where two bit strings differ: the set bits of their XOR.

**Built from.** XOR and counting set bits. The glue is that XOR marks exactly the differing places.

**How people came to need it.** Error-correcting codes need to know how many flipped bits separate two code words. [label: documented] [src: Richard Hamming, Error detecting and error correcting codes, 1950]

### I-A0809 Subsets via bitmask

**What it is.** Number the items, and let each integer from 0 to 2^n minus 1 stand for the subset of items whose bits are set.

**Built from.** Bits as flags and repeat. The glue is that counting in binary visits every on-off pattern exactly once.

**How people came to need it.** Programmers on small machines packed sets into words to save memory. [label: folklore]

### I-A0810 Gray code via bits

**What it is.** An order of all n-bit patterns in which neighbours differ in one bit: the i-th pattern is i XOR (i shifted right by one).

**Built from.** XOR and shift. The glue is that consecutive integers differ in a block of low bits, and the shift-and-XOR collapses that block to a single change.

**How people came to need it.** Shaft encoders misread positions when several bits change at once, so a code that changes one bit at a time was patented for them. [label: documented] [src: Frank Gray, US Patent 2,632,058, 1953]

### I-A0814 Divide without operator

**What it is.** Divide by subtracting doubled copies of the divisor, largest first, and add up the doublings used.

**Built from.** Compare, subtract and shift. The glue is long division in base two.

**How people came to need it.** Early processors had no divide instruction, so division was written as a loop of shifts and subtractions. [label: folklore]

### I-A0815 Add without plus

**What it is.** XOR gives the sum without carries, AND shifted left gives the carries; repeat until no carries remain.

**Built from.** XOR, AND and shift. The glue is the carry loop, the same one a hardware adder runs.

**How people came to need it.** It is how adders are built in circuits, one bit at a time. [label: folklore]

### I-A0001 Opposite-end two pointers

**What it is.** One pointer starts at each end of a sorted row and they walk toward each other, each step moving whichever one cannot be part of an answer.

**Built from.** Two scans, compare and swap. The glue is the sorted order: if the pair sum is too small, the left item is too small for every partner left, so it can go.

**How people came to need it.** It is the standard way to find a pair with a given sum in a sorted list. [label: folklore]

### I-A0002 Fast and slow pointers

**What it is.** Two walkers through a linked structure, one taking two steps for each step of the other. If there is a loop they meet inside it; if not, the fast one falls off the end.

**Built from.** The linked node and repeat. The glue is that inside a loop the gap between them closes by one each round.

**How people came to need it.** Testing random number generators for cycles needed a way to detect a repeat with almost no memory. [label: documented] [src: Knuth, The Art of Computer Programming, Vol. 2, section 3.1, exercise 6, credited to Floyd]

### I-A0019 Merge two sorted arrays in place

**What it is.** Two sorted rows become one by always taking the smaller front item. Filling from the back lets it happen in place when one row has room.

**Built from.** Compare and two scans. The glue is that the smaller front item must be the smallest left overall.

**How people came to need it.** Merging sorted decks of punched cards was the core of early sorting, and an early stored-program sort was built on it. [label: documented] [src: Knuth, The Art of Computer Programming, Vol. 3, section 5.2.4]

### I-A0020 Dutch national flag partition

**What it is.** Sort a row of three kinds of item in one pass, keeping three regions: done low, done high and unknown in between.

**Built from.** Compare, swap and three indices. The glue is the invariant that every swap shrinks the unknown region by one.

**How people came to need it.** It was posed as a teaching problem about invariants, named after the flag's three colours. [label: documented] [src: Edsger Dijkstra, A Discipline of Programming, 1976]

### I-A0041 Cyclic sort

**What it is.** When a row holds the numbers 1 to n in some order, swap each value straight into the box its value names.

**Built from.** Index arithmetic, swap and a table read. The glue is that every swap puts at least one value home for good.

**How people came to need it.** It is the quick way to find missing or repeated values in a range without extra memory. [label: folklore]

### I-A0716 Longest palindrome by expansion

**What it is.** Every palindrome has a centre. Try each centre and grow outward while the two ends match.

**Built from.** Two pointers moving apart and the scan. The glue is that there are only 2n minus 1 centres to try.

**How people came to need it.** It is the plain method that a faster linear one later improved. [label: folklore]

### I-A0681 Naive string match

**What it is.** Try the pattern at every starting place and compare character by character until it fits or fails.

**Built from.** Two scans and stop early. The glue is nothing more than patience.

**How people came to need it.** It is the first text search anyone writes. [label: folklore]

### I-A0703 Longest common prefix

**What it is.** Walk the first word and stop at the first place where any other word disagrees or ends.

**Built from.** The scan and stop early. The glue is that the shared part must be shared by every word.

**How people came to need it.** File systems and dictionaries group entries by their common start. [label: folklore]

### I-A0081 Bubble sort

**What it is.** Pass over the row swapping each out-of-order neighbour pair; after each pass the largest unsettled item has risen to its place.

**Built from.** Compare and swap in a scan. The glue is that every pass fixes one more item at the end.

**How people came to need it.** It was described early under other names and later given its familiar one. [label: documented] [src: Owen Astrachan, Bubble Sort: An Archaeological Algorithmic Analysis, 2003]

### I-A0082 Insertion sort

**What it is.** Grow a sorted part on the left one item at a time, sliding each new item back past the larger ones.

**Built from.** Compare and swap. The glue is the sorted prefix, which stays sorted after each insertion.

**How people came to need it.** It is how people sort a hand of cards. [label: folklore]

### I-A0092 Bucket sort

**What it is.** Spread items into buckets by value range, sort each small bucket, then read the buckets in order.

**Built from.** Divide with remainder, the running best for the range, and sort. The glue is that buckets are already in order with each other.

**How people came to need it.** Card sorters split decks into bins by one column at a time. [label: folklore]

### I-A0096 Cycle sort

**What it is.** Count where each item belongs and move it straight there, following the chain of displaced items around each cycle. Each item is written at most once.

**Built from.** Sort for the target places and the first-sight mark. The glue is the cycle: the item pushed out of a box is the next one to place.

**How people came to need it.** It matters where writes are expensive, such as flash memory. [label: documented] [src: B. K. Haddon, Cycle-sort: a linear sorting method, The Computer Journal, 1990]

### I-A0111 Sort by custom comparator

**What it is.** Sort by any rule you can write as a comparison of two items: by length, then by name; by end time; by a computed key.

**Built from.** Sort as a black box and compare. The glue is the comparator, which must be consistent and transitive.

**How people came to need it.** Libraries offered a general sort that takes the comparison as an argument. [label: folklore]

### I-A0632 Exchange argument

**What it is.** A way to prove that a greedy order is best: show that swapping any two neighbours that break the order can only make things worse.

**Built from.** Sort and the comparison it uses. The glue is that an order with no bad neighbour pairs is the sorted one.

**How people came to need it.** Scheduling theory used it to justify shortest-job-first and earliest-deadline-first. [label: folklore]

### I-A0061 Classic binary search

**What it is.** In a sorted row, look at the middle and throw away the half that cannot hold the answer. Repeat until one place is left.

**Built from.** Compare and index arithmetic. The glue is the sorted order, which tells you which half to throw away.

**How people came to need it.** It is the way to find a name in a phone book. It was described in early computing lectures, and correct versions took years to settle. [label: documented] [src: Knuth, The Art of Computer Programming, Vol. 3, section 6.2.1]

### I-A0051 Search sorted 2D matrix staircase

**What it is.** In a grid sorted along rows and columns, start at the top right; step left if too big, step down if too small.

**Built from.** Compare and grid indices. The glue is that each step rules out a whole row or column.

**How people came to need it.** It is known as saddleback search in the program-derivation literature. [label: documented] [src: David Gries, The Science of Programming, 1981]

### I-A0049 Set matrix zeroes

**What it is.** Mark which rows and columns hold a zero in a first pass, then clear them in a second.

**Built from.** First-sight marks and the grid. The glue is the two passes: deciding first, writing after, so new zeros do not spread.

**How people came to need it.** It is a textbook lesson in not acting on data you are still reading. [label: folklore]

### I-A0050 Diagonal traversal

**What it is.** Walk a grid along its anti-diagonals, where row plus column stays the same, switching direction on each one.

**Built from.** Index arithmetic, min and max, and even or odd for the direction. The glue is that one number, row plus column, names each diagonal.

**How people came to need it.** Image compression reads blocks in a zigzag so that similar values sit next to each other. [label: folklore]

### I-A0053 Pascal's triangle rows

**What it is.** Each row starts and ends with one, and each inner entry is the sum of the two above it.

**Built from.** Add in a scan, carrying the previous row. The glue is that each entry counts the ways to choose, and a choice either takes the last item or does not.

**How people came to need it.** The triangle was known to Indian, Persian and Chinese mathematicians long before it carried Pascal's name. [label: documented] [src: Blaise Pascal, Traité du triangle arithmétique, 1665]

### I-A0595 Crossword fill

**What it is.** Check whether a word fits a slot: the slot must be exactly as long as the word, bounded by blocks, and every letter already there must match.

**Built from.** Runs in a grid and compare. The glue is that a slot is a run of open cells.

**How people came to need it.** Crossword setting by hand follows the same checks. [label: unknown]

### I-A0887 Sqrt decomposition

**What it is.** Cut a row into about the square root of n blocks and keep a summary for each. A query uses whole blocks where it can and single items at the ends.

**Built from.** Integer square root, divide and the running best. The glue is the balance: about root n blocks and root n items per block makes both kinds of step cost about root n.

**How people came to need it.** It is the simple trade-off people reach for before building a segment tree. [label: folklore]

### I-L0047 stack

**What it is.** A pile where the last item put on is the first taken off.

**Built from.** The numbered box and a top counter. The glue is that only the top is ever touched.

**How people came to need it.** Subroutine calls need to come back in the reverse order they were made, and translating formulas needs the same. [label: documented] [src: Friedrich Bauer and Klaus Samelson, Sequential formula translation, 1959]

### I-W0006 queue

**What it is.** A line where the first item in is the first served.

**Built from.** Boxes with a front and a back counter. The glue is that items join at one end and leave at the other.

**How people came to need it.** Any waiting line: shops, printers, network packets. [label: folklore]

### I-L0049 linked list

**What it is.** Items that each hold a pointer to the next one, so the list can grow, shrink and be spliced without moving anything.

**Built from.** The linked node of layer 1 and the reference. The glue is the pointer, which replaces a position number with a direct link.

**How people came to need it.** Early artificial-intelligence programs needed lists that changed size as they reasoned. [label: documented] [src: Newell, Shaw and Simon, the Information Processing Language, 1956]

### I-L0050 binary tree

**What it is.** Nodes with at most two children, a left and a right. Size and height are found by asking each child and combining.

**Built from.** The reference and the linked node. The glue is the recursive shape: every subtree is a tree.

**How people came to need it.** Sorting, searching and parsing all produce branching structures. [label: folklore]

### I-W0004 tree numbered level by level

**What it is.** Number the nodes of a complete binary tree row by row from 1. The children of node i are 2i and 2i plus 1, and its parent is i divided by two.

**Built from.** Multiply and divide. The glue is that each level doubles, so the numbering never leaves gaps.

**How people came to need it.** It lets a heap live inside a plain array with no pointers. [label: documented] [src: J. W. J. Williams, Algorithm 232: Heapsort, CACM 1964]

### I-L0052 graph

**What it is.** Points joined by edges, stored as a list of neighbours for each point, with counts of edges coming in.

**Built from.** Tables of lists and the scan. The glue is that each edge is recorded at its starting point.

**How people came to need it.** The question of crossing every bridge of Königsberg once started the subject. [label: documented] [src: Leonhard Euler, Solutio problematis ad geometriam situs pertinentis, 1736]

### I-L0054 hash function

**What it is.** Turn a key into a box number by mixing its parts and taking a remainder. Equal keys always land in the same box.

**Built from.** Character codes, multiply and modular arithmetic. The glue is the remainder, which folds a huge range of keys into a small table.

**How people came to need it.** IBM engineers wanted fast lookups of records by key and scattered them into buckets. [label: documented] [src: Knuth, The Art of Computer Programming, Vol. 3, section 6.4, history]

### I-A0721 Trie insert and search

**What it is.** A tree of letters where each path from the root spells a prefix. Inserting a word walks down, creating nodes as needed; searching walks down and checks the end mark.

**Built from.** A direct-address table of 26 children per node and the reference. The glue is that words sharing a prefix share the path.

**How people came to need it.** Retrieving words letter by letter was proposed for file searching, and the name comes from retrieval. [label: documented] [src: Edward Fredkin, Trie Memory, CACM 1960]

### I-A0852 IPO capital selection

**What it is.** Order projects by what they need, and each round unlock all you can afford, then take the most profitable unlocked one.

**Built from.** Sort by a key and a max-heap. The glue is that capital only grows, so a project once affordable stays affordable.

**How people came to need it.** It is a modern interview problem that models choosing jobs with a growing budget. [label: unknown]

### I-A0853 Meeting rooms II with heap

**What it is.** Sort meetings by start, keep a min-heap of end times; reuse a room when the earliest end has passed.

**Built from.** Sort by columns and a min-heap. The glue is that the room freeing soonest is the only one worth checking.

**How people came to need it.** Room booking and the older problem of interval partitioning. [label: folklore]

### I-A0854 Minimum cost to connect ropes

**What it is.** Always join the two cheapest pieces first and put the result back. The total cost is least.

**Built from.** A min-heap and add. The glue is the same exchange argument that makes optimal prefix codes.

**How people came to need it.** It is the same greedy merge used to build optimal codes. [label: documented] [src: David Huffman, A Method for the Construction of Minimum-Redundancy Codes, 1952]

### I-A0873 Two-heap median

**What it is.** Keep the smaller half in a max-heap and the larger half in a min-heap, balanced in size. The median sits on top of one of them.

**Built from.** A max-heap and a min-heap. The glue is the balance rule after each insertion.

**How people came to need it.** Running medians in streams of measurements. [label: folklore]

### I-A0322 Union by rank

**What it is.** When merging two groups, hang the shorter tree under the taller one, so trees stay shallow.

**Built from.** Union-find's parent table and a rank table. The glue is that a tree of rank r has at least 2^r nodes.

**How people came to need it.** Its near-constant cost per step, with path compression, was proved in a famous analysis. [label: documented] [src: Robert Tarjan, Efficiency of a Good But Not Linear Set Union Algorithm, JACM 1975]

### I-A0326 Redundant connection

**What it is.** Add edges one by one; the first edge whose ends are already in the same group closes a cycle.

**Built from.** Union-find. The glue is that same group means already connected.

**How people came to need it.** Spotting the cable that turns a network tree into a loop. [label: unknown]

### I-A0330 Satisfiability of equality equations

**What it is.** Join every pair of letters said to be equal, then check that no pair said to differ ended up joined.

**Built from.** Union-find and letter indices. The glue is two passes: equalities first, inequalities after.

**How people came to need it.** Checking equalities in logic and type systems uses the same grouping. [label: folklore]

### I-A0333 Weighted union-find

**What it is.** Union-find where each link also stores a weight, such as a ratio or a parity, so the relation between any two members can be read off their paths to the root.

**Built from.** Union-find's parent table and a weight per link. The glue is that weights compose along paths.

**How people came to need it.** Problems of consistent ratios and odd or even cycles. [label: folklore]

### I-A0334 Offline connectivity queries

**What it is.** When all questions are known in advance, sort the edges and the questions by limit, and add edges as the limit rises.

**Built from.** Sort by columns and union-find. The glue is that connectivity only grows as more edges are allowed.

**How people came to need it.** Answering many threshold questions at once. [label: folklore]

### I-A0340 Swim via union-find

**What it is.** Open grid cells in order of height and join them to open neighbours; stop when start and end join.

**Built from.** Union-find, grid cells and the four steps. The glue is that the answer is the height at which the two corners first connect.

**How people came to need it.** A modern puzzle about rising water. [label: unknown]

### I-L0055 divide and conquer

**What it is.** Split the input in half, solve each half, and combine the two answers.

**Built from.** Recursion over index ranges and merge. The glue is a combine step that costs no more than the size of its part.

**How people came to need it.** A merge-based sort was among the first programs written for a stored-program machine. [label: documented] [src: Knuth, The Art of Computer Programming, Vol. 3, section 5.2.4, history]

### I-L0061 state

**What it is.** Summarise everything that matters so far in a small value, and let each new input move it to a new value by a fixed rule.

**Built from.** The variable and branch. The glue is that the future depends only on the present state, not on the path to it.

**How people came to need it.** Models of nerve nets and switching circuits led to finite automata. [label: documented] [src: Stephen Kleene, Representation of Events in Nerve Nets and Finite Automata, 1956]

### I-W0027 backtracking

**What it is.** Build an answer one choice at a time; when a choice cannot lead anywhere, undo it and try the next.

**Built from.** Recursion, a path array and a test for each choice. The glue is the undo step, which returns the path to how it was.

**How people came to need it.** Puzzles like eight queens were solved this way, and the method got its name in the 1950s. [label: documented] [src: Golomb and Baumert, Backtrack Programming, JACM 1965]

### I-A0561 Subsets

**What it is.** List every subset by deciding for each item, in order, whether to take it.

**Built from.** Backtracking. The glue is the two-way choice at each item.

**How people came to need it.** Enumerating combinations is the first step of many brute-force searches. [label: unknown]

### I-A0926 Semaphore rate control

**What it is.** A counter of free permits: take one to go ahead, give it back when done, and wait when none are left.

**Built from.** A counter and a queue of waiters. The glue is that taking and giving are each one indivisible step.

**How people came to need it.** Operating systems needed a safe way for processes to share resources. [label: documented] [src: Edsger Dijkstra, Cooperating Sequential Processes, EWD 123, 1965]

## The problems

Eight hundred and seventy-seven problems stand on this layer: 713 with code, 97 premium problems kept as number and title, and 67 recent ones kept as number and title because they are newer than this book can recall reliably. Those are listed in layers/title-only.csv.

The anchors come first, and they show each block alone. Two Sum with a sorted row is opposite-end pointers. Linked List Cycle is fast and slow. Pascal's Triangle is its block written out. They read like exercises because they are: each problem is one block with a question attached.

The constraint problems add one condition to a block. Running best becomes the best time to buy and sell once. Prefix sums become a pivot index. A stack becomes a checker for valid brackets with three kinds.

Structure and combo problems are where the layer earns its size. Many of them take two blocks and a sort. Meeting rooms, the largest number from digits, and task schedules all read the same way: put the items in the right order, then walk them with a running best or a heap. Others mix three or four blocks: a grid, union-find in order of height, and a check at each step.

Some placements did not match the code, and the code says so with a doubt line instead of forcing a call. They group around a few patterns. The grid is often the input, not something the problem builds. A loop that stops early is the simulation stopping itself. A walk over every multiple is written out rather than run through the sieve. The report for each session lists them for the lead.

## Where it leads

Layer 2 can remember a single value across a walk, keep a sorted row, use a heap or a stack, and group items with union-find. What it cannot do is remember a structure that moves with the walk.

Ask for the longest stretch with no repeated letter. A scan from every start would work, but the right answer keeps a window: grow it at the right, shrink it at the left, and keep a table of what is inside. That is a sliding window, built from two pointers and a table, and it lives on layer 3.

Ask for the next larger value for every item. A stack can do it if it keeps only the items still waiting for an answer. That is a monotonic stack. Ask for the best answer to a big question built from the best answers to smaller ones, and you have dynamic programming. Each of those is two layer-2 blocks working together, and that is the next floor of the building.
