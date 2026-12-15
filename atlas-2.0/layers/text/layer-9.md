---
layer: 9
title: The last turn of each rule
---

## Model card

- Picture: the delivery map once more, with the last three questions a dispatcher asks. Which route has the gentlest climb? Which way down costs least, and which way exactly? Which patterns can a code word take?
- Rule: a block on this layer calls at least one layer-8 block, and nothing above layer 8 except earlier blocks of this layer, always by name.
- Cost: the worst-step search costs what Dijkstra on a grid costs; guessing the limit adds a log of the height range. The pattern and palindrome tables cost one step per pair of places, with a short scan inside for the palindrome count.
- Breaks when: nothing in this book. These blocks are the tops of their towers; a harder problem joins two of them rather than growing a tenth layer.
- Unlocks: 5 blocks and 6 problems.

## In hand

Everything from [layer 0](#layer-0) to [layer 7](#layer-7), and from [layer 8](#layer-8): Dijkstra on a grid and on graphs never written down, searches with an extra fact in the state, the critical path, the coin counts, the triangle, the dungeon, cherry pickup, the falling path, the knight's chance, the square count, the common substring, edit distance, the longest palindromic subsequence, wildcard matching, distinct subsequences, interleaving, the supersequence, the delete sum and the cell-by-cell profile.

## The new move

Each tower takes one last turn. The grid search stops adding and starts taking the largest: a path is as hard as its steepest step, and the heap still settles the cheapest state first. The wildcard star learns to lean on the mark before it, and becomes the star of a regular expression. The palindrome table stops asking how long and starts asking how many, and the same table, read the other way, says how many letters to add.

The flow is king: the effort search is Dijkstra with one sign changed, the falling path is the layer-8 table read back, and the fewest insertions is a subtraction.

## The blocks

Each block says what it is, what it is built from and the glue that joins the parts, and, where a first source is known, how people came to need it. The code sits in Layer9.java in the order you meet the blocks here.

### I-A0293 Path with minimum effort

**What it is.** A grid path whose cost is its largest single height change: Dijkstra with that cost rule, or binary search the limit and check reachability.

**Built from.** Dijkstra on grid (layer 8). The glue: the grid heap search keeps its settle order but prices a path by its largest step instead of its sum; a second road guesses the limit and checks it with a plain search. [label: folklore]

### I-A0430 Minimum falling path

**What it is.** The cheapest path down a square grid moving straight or diagonally one column: each cell adds the smallest of the up to three cells above it.

**Built from.** Falling path sum (layer 8). The glue: the falling table run on a square grid, then read back row by row to name the columns of one cheapest fall. [label: folklore]

### I-A0447 Regex matching

**What it is.** Decide whether a pattern with any-letter and repeat marks matches a whole string, by a table over prefixes of both where each mark adds a few simple choices.

**Built from.** Wildcard matching (layer 8). The glue: the wildcard table where a star no longer stands alone: it binds to the mark before it, and may drop the pair or take one more matching letter.

**How people came to need it.** Stephen Kleene introduced regular expressions in 1956, the star among them, to describe the events a nerve net could recognise. [label: documented] [src: Kleene, Automata Studies, 1956]

### I-A0456 Count distinct palindromic subsequences

**What it is.** Count the different palindromes that appear as subsequences, by a table over stretches that adds inner counts when the ends match and subtracts repeats found inside.

**Built from.** Longest palindromic subsequence (layer 8). The glue: the palindrome table over stretches, counting different palindromes instead of the longest, with a fix for letters that repeat inside. [label: folklore]

### I-A0457 Make palindrome by insertions

**What it is.** Fewest letters to add so a string reads the same both ways: its length minus the longest palindromic subsequence, found by a table over stretches.

**Built from.** Longest palindromic subsequence (layer 8). The glue: the longest palindromic subsequence subtracted from the length; a direct table over stretches gives the same number. [label: folklore]


## The problems

Layer 9 carries 6 problems: the gentlest climb across a grid, the cheapest fall, full pattern matching, and the palindrome counts. The code sits in Layer9Problems.java, written by the problems lanes.

## Where it leads

This is the top of the book. Every block here can be traced down, call by call, to the axioms of layer 0. A new problem that seems to need a tenth layer is usually two of these towers joined by a little glue: a worst-step search over states with keys, or a pattern table run inside a palindrome check.
