# Inputs

The list of inputs is `data/dimensions.csv`. This folder holds notes on how an input is used, where the note is not itself data.

- `algomonster/NOTES.md`: notes on the algo.monster flowchart (D04). Linked, never copied.

## How each input is used

- **The Atlas book, its code and its Blind 75 journey (D05 to D07)** decide the order and supply the "need, wall, fix" text. Where the book has the text, it is quoted and sourced. Where it does not, the idea file says so and marks low confidence.
- **The Algorithms 1000 list (D03)** is a vocabulary of candidate idea names. It is not the structure, and it has no order.
- **The LeetCode list and its tags (D01, D02)** supply the instances. Each problem is placed at the join of the ideas it needs.
- **The flowchart (D04)** is a check on our own cue cards, never a source.
- **The video guide (D08)** says where to watch once an idea has a node.
- **Private inputs** (the private registry) join later with the same grammar and appear only in the private repository.

## Rule

A public repository gets the public set only. `python3 tools/stage.py public DEST` builds that set and refuses to finish if private material is in it.
