V2 · 2026-12-20 16:50 CST

# Review comments on the layers book

The owner's comments on the book text, in the order they came. Nothing in the book has been changed for them yet.
The owner is still reading and will send the rest. The EPUB and the PDF are built after all comments are in.
Each entry says where the sentence is, what the owner said (close to their words), and what is open.

## 1. "A single move" is not accurate

- Where: `layers/text/layer-0.md` line 10, the model card, under Cost: "the machine does each of them in a single move, whatever the numbers are".
- Owner: A machine may take several moves, so this is not accurate. Reword it as fundamental.
- Status: open.

## 2. "Breaks when" is too vague

- Where: `layers/text/layer-0.md` line 11, the model card: "Breaks when: you forget what the machine really holds. Numbers have a fixed width and wrap round, fractions are approximations, and one step is one step only while the values fit in a word."
- Owner: Too vague. Rewrite it.
- Status: open.

## 3. "Any two numbers in a single step" is a coding axiom

- Where: `layers/text/layer-0.md` line 32, the axiom "add": "the machine does the same with any two numbers in a single step". The same kind of claim is on line 48 (multiply), line 90 (the bit operations) and line 144 (memory, "in one step").
- Owner: In code it is one step, but the machine may be doing several steps underneath. This is a coding axiom. Think and plan first, and discuss with the owner before editing.
- Status: open. Talk it through with the owner before any edit.
- Lead's first thoughts, for that talk (not decided):
  - Say once, at the top of Layer 0, what level an axiom lives at: a coding axiom is an operation the code can use without opening it up. How many moves the hardware makes inside may be several, and does not matter for the book.
  - Then the cost line says "counted as one step in the code", and every "single step" sentence on the lines above is reworded to match, with "fundamental" where the owner asked.
  - The "Breaks when" line (comment 2) then names the real limits with one small example each: a number that wraps round at a fixed width, a fraction that is only close (0.1 plus 0.2), and a number wider than a word that needs several steps.

## 4. Multiply: show the six sevens as different groups

- Where: `layers/text/layer-0.md` line 48, the axiom "multiply": "six groups of seven are forty-two".
- Owner: Show it as 7 plus 7 plus 7 and so on, with an index i so it is clear the sevens are different groups. Numbering from 0 to 5.
- Shown to the owner (not yet in the text): 7 with subscripts 0 to 5 added together makes 42, each subscripted 7 a different group of the same size; `6 * 7` asks for the same sum in one expression, counted as one step.
- Owner so far: fine. Reviewing as he goes.
- Open: whether add gets the same different-groups picture (3 apples and 4 apples).
- Status: open, edit after all comments are in.
