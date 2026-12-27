<!-- V2 · 2026-12-26 20:24 CST -->
@@chapter atlasmap "Where each card sits in the Atlas" yellow

This book is one view of the Atlas, the project that keeps every idea once, with its parents and its children. The tables below tie the numbers of this book to the Atlas registry, so that a note made here can be found there. The book's numbers are for reading order and may change between editions. The registry ids stay the same.

**The axioms.** An axiom is an idea that depends on nothing else. The registry listed 24 when this edition began. This book has 27: three came out of reader comments on the first version, and they have no registry entry yet.

| # | Axiom | Registry id |
|--:|---|---|
| 1 | Add | <span class="nb">I-L0001</span> |
| 2 | Subtract | <span class="nb">I-L0002</span> |
| 3 | Zero | new in this book, not yet in the registry |
| 4 | Multiply | <span class="nb">I-L0003</span> |
| 5 | Distributive law | <span class="nb">I-L0019</span> |
| 6 | Regroup and reorder | <span class="nb">I-L0020</span> |
| 7 | Divide with remainder | <span class="nb">I-L0004</span> |
| 8 | Positional notation | <span class="nb">I-L0018</span> |
| 9 | Base two | new in this book, not yet in the registry |
| 10 | Fixed-width integer | <span class="nb">I-L0006</span> |
| 11 | Floating-point number | <span class="nb">I-L0007</span> |
| 12 | Character code | <span class="nb">I-L0017</span> |
| 13 | Compare | <span class="nb">I-L0005</span> |
| 14 | Order is transitive | <span class="nb">I-L0023</span> |
| 15 | Branch | <span class="nb">I-L0009</span> |
| 16 | Boolean logic | <span class="nb">I-L0010</span> |
| 17 | Gates | new in this book, not yet in the registry |
| 18 | Bitwise operations | <span class="nb">I-L0008</span> |
| 19 | Variable | <span class="nb">I-L0014</span> |
| 20 | Repeat | <span class="nb">I-L0011</span> |
| 21 | Stop early | <span class="nb">I-L0012</span> |
| 22 | Call | <span class="nb">I-L0013</span> |
| 23 | Numbered box | <span class="nb">I-L0015</span> |
| 24 | Reference | <span class="nb">I-L0016</span> |
| 25 | Pigeonhole | <span class="nb">I-L0021</span> |
| 26 | Induction | <span class="nb">I-L0022</span> |
| 27 | Counting steps | <span class="nb">I-L0024</span> |

**The Layer 1 blocks.** The last column counts the problems of the whole Atlas that stand on the block, directly or through blocks built on it, as the registry stood on 26 December 2026.

| # | Block | Registry id | Atlas problems on it |
|--:|---|---|--:|
| 1 | Accumulator | <span class="nb">I-L0025</span> | 104 |
| 2 | Even or odd | <span class="nb">I-L0026</span> | 138 |
| 3 | Divisibility | <span class="nb">I-L0040</span> | 20 |
| 4 | How many fit, and round up | <span class="nb">I-W0012</span> | 30 |
| 5 | Digit extraction | <span class="nb">I-L0027</span> | 91 |
| 6 | Assemble from digits | <span class="nb">I-L0034</span> | 22 |
| 7 | Carry | <span class="nb">I-L0036</span> | 3 |
| 8 | Lowest set bit trick | <span class="nb">I-A0816</span> | 1 |
| 9 | Power of two check | <span class="nb">I-A0802</span> | 2 |
| 10 | Binary doubling | <span class="nb">I-L0038</span> | 10 |
| 11 | Guess and refine | <span class="nb">I-L0039</span> | 3 |

**The problems.** The number in the first column is the order in this book, easiest ideas first. The second is the problem's LeetCode number. The last column names the axioms and cards that the solution stands on, and nothing else.

| # | LeetCode | Problem | Stands on |
|--:|--:|---|---|
| 1 | 2235 | Add Two Integers | Add, Fixed-width integer, Call |
| 2 | 2469 | Convert the Temperature | Multiply, Add, Floating-point number, Call |
| 3 | 2651 | Calculate Delayed Arrival Time | Add, Divide with remainder, Call |
| 4 | 3516 | Find Closest Person | Subtract, Compare, Branch, Call |
| 5 | 3024 | Type of Triangle | Compare, Order is transitive, Branch, Boolean logic |
| 6 | 412 | Fizz Buzz | Divide with remainder, Repeat, Branch, Boolean logic, the containers interlude |
| 7 | 2525 | Categorize Box According to Criteria | Compare, Boolean logic, Branch, Fixed-width integer, Multiply |
| 8 | 3492 | Maximum Containers on a Ship | Divide with remainder, Multiply, Compare, Call |
| 9 | 2806 | Account Balance After Rounded Purchase | Add, Subtract, Multiply, Divide with remainder |
| 10 | 326 | Power of Three | Divide with remainder, Positional notation, Repeat, Stop early, Floating-point number |
| 11 | 172 | Factorial Trailing Zeroes | Multiply, Regroup and reorder, Divide with remainder, Repeat, Fixed-width integer |
| 12 | 171 | Excel Sheet Column Number | Positional notation, Multiply, Add, Character code, Repeat |
| 13 | 1837 | Sum of Digits in Base K | Positional notation, Divide with remainder, Repeat, Add |
| 14 | 476 | Number Complement | Base two, Bitwise operations, Fixed-width integer, Repeat |

Problems 15 to 20 (*Power of Two*, *Number of 1 Bits*, *Reverse Integer*, *Sum of Two Integers*, *Pow(x, n)* and *Sqrt(x)*) are the next piece of the book. They are named in the "Comes back later" boxes so that you can see where each block is going.
