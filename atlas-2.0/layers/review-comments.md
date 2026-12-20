V10 · 2026-12-20 17:16 CST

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

## 5. Rhind doubling: too vague, say it in math

- Where: `layers/text/layer-0.md` line 52, multiply, "How people came to need it": the Rhind papyrus multiplies by doubling.
- Owner: Too vague. Explain with math or in simple English. Then: show it in math instead of words (6 times 7: doublings 7, 14, 28; six is 2 plus 4; add 14 and 28 to get 42; the scribe doubled, picked the doublings that make the multiplier, added them; comes back on layer 1 as binary doubling).
- Shown to the owner (not yet in the text): 7x1=7, 7x2=14, 7x4=28; 6 = 2 + 4 so 6x7 = 14 + 28 = 42; in general the multiplier written as a sum of powers of 2, product = sum of the matching doublings.
- Status: open, edit after all comments are in.

## 6. "Used by" lines need collapse and expand

- Where: the page, the "Used by" line at the foot of each block (build.py, not the text).
- Owner: "Used by" needs a collapse and expand.
- Owner, clarified: the line that reads "Problems: 15 167 317 330 ... 3846 and 4 more" needs a collapse and expand (fold the long list of problem numbers; show the rest on expand).
- Status: open, a page change (the long lists fold; Expand all / Collapse all cover them). Do after all comments are in.

## 7. Compare (I-L0005): talk about a simple if / else

- Where: `layers/text/layer-0.md` line 64, "What it is": decide whether one value is smaller than, equal to, or larger than another; from it the larger of two and the smaller of two.
- Owner: Needs to talk about a simple if else here.
- Shown to the owner (not yet in the text): the same decision as if (a < b) ... else if (a == b) ... else ..., and max / min as one if / else each.
- Status: open, edit after all comments are in.

## 8. Compare code: show a plain if / else, drop max and min from the box

- Where: `layers/java/Layer0.java` lines 34-39, block I-L0005 compare (shown as the block's code).
- Owner: Show if (a < b) print a is smaller, else print b is smaller; keep the rest as is; remove the long max and min (and, in the pasted code, the int ones); focus on compare, the base of much Java coding (compare returns -1, 0, 1).
- Found: Layer0.max is called 54 times, Layer0.min 59 times and Layer0.compare 247 times from Layers 0-5 and later (Layer0Problems, Layer1..5 and their Problems files). Deleting max or min breaks the gate's compile, and the tests on lines 183-185 use them.
- Options for the owner: (A) keep max and min in the code file but leave them out of the compare box, so later code still works; the page would need them to appear somewhere (their own small block, a tree change to decide) or the call links to them would have nowhere to land. (B) rewrite all the call sites to use compare or an if / else: large, risky. 
- Status: open. Discuss with the owner before any edit.

## 8b. Compare code, clarified: take out only the long max and min

- Owner: keep max and min for int (like add, subtract and multiply, int is fine at Layer 0). Take out the long ones only. "Now we evolve": long arrives later.
- Found (scratch compile, nothing in the repo changed): removing the long max and min from Layer0.java breaks 40 places: Layer0 2 (its own test line), Layer1 4, Layer1Problems 11, Layer2 4, Layer2Problems 9, Layer3 3, Layer3Problems 2, Layer4 3, Layer4Problems 1, Layer5 1. Layers 6-9 are fine.
- Plan to discuss: the long max and min move to Layer 1, where the fixed-width story first needs a wider number (one small block, or inside an existing Layer 1 block), and the 40 call sites that pass a long are pointed at the Layer 1 version. Layer 0 keeps compare (long, so it takes int and long), int max and int min, and its own test changes to int values.
- Status: open, edit after all comments are in; the gate must pass after.

## 9. Too vague; "one more than the largest becomes the smallest"

- Where (read by the lead, to confirm with the owner): `layers/text/layer-0.md` line 72, I-L0006 fixed-width integer, "What it is" (odometer sentence), and/or line 11, the Breaks-when line of comment 2.
- Owner: too vague; one more than the largest becomes the smallest (make that concrete).
- Shown to the owner (not yet in the text): a tiny worked example, Integer.MAX_VALUE + 1 gives Integer.MIN_VALUE, as the first sentence of the wrap-round limit.
- Status: open, edit after all comments are in.

## 10. Mark facts and logic apart

- Where: `layers/text/layer-0.md` I-L0006 "Why it cannot be taken apart" ("a fact about the box the number lives in"), and the idea in general.
- Owner: highlight facts, and highlight logic. Facts change with the language (a Java int is 32 bits; another language differs), the logic stays the same. He will think on it, but wants it for now.
- Shown to the owner (not yet in the text): a Fact tag (language-bound, names the language) and a Logic tag (holds in any language) on the lines of each axiom, in the text and on the page.
- Status: open, design to settle with the owner after all comments are in; do not build before that.

## 11. Ariane 5 story: show it with math, show a little more of the story

- Where: `layers/text/layer-0.md` I-L0006 fixed-width integer, "How people came to need it" (the Ariane 5 paragraph), and its "What it is".
- Owner: the reader should not have to dig up and understand; show it with math. Too vague; show the story a little.
- Shown to the owner (not yet in the text): a signed 16-bit number holds -2^15 to 2^15 - 1, that is -32,768 to 32,767; the guidance software had to turn a 64-bit decimal measurement (sideways speed) into that 16-bit whole number; the code was reused from the older Ariane 4, whose values stayed in range; Ariane 5 flew a faster early path, so v > 32,767; the conversion error was not protected, the computer stopped, about forty seconds after the flight sequence began the rocket broke up. For "What it is": n bits hold 2^n values, from -2^(n-1) to 2^(n-1) - 1; one past the top is 2^31, which reads as 2^31 - 2^32 = -2^31, the smallest.
- Checked against the Inquiry Board report text (64-bit floating point to 16-bit signed integer, code reused from Ariane 4, unprotected conversion, about 40 seconds).
- Status: open, edit after all comments are in.

## 12. Each axiom gets a small story, and the stories fold

- Owner: the axioms are crucial and need a small story so the reader remembers them; that is why the collapses are needed.
- Plan to discuss: story open by default in the axioms with a fold to hide it; where the origin is unknown the box says so (no invented stories).
- Status: open.

## 13. Boxes each a different colour, kept simple

- Owner: the boxes should each be a different colour, but keep it simple.
- Plan to discuss: axiom and block boxes each get their own soft tint, spaced round the colour wheel so neighbours never match; the layer colour stays on the layer heading; problem boxes keep their layer colour (thousands of different tints would be noise).
- Status: open, page change (build.py).

## 14. Do not generate until told

- Owner: "I will let you know when you need to generate again."
- Rule: no page rebuild, no artifact update, no EPUB and no PDF until the owner says so.

## 15. Atlas 2.0 is also a framework for further learning

- Owner: Atlas 2.0 is also the framework for his further learning: AI study starting Jan 8, and system design.
- Consequence: the box format (what it is, fact, logic, story, code) must not be Java-only; Layer 0 is the template for any later domain. No AI or system design content is started until the owner says so.

## 16. Keep in memory versus derive; the three

- Owner: learn the basic blocks, which show what to keep in memory and what can be derived. As he practises he will get familiar with "these three".
- Lead's reading (to confirm): Fact = keep in memory (it cannot be derived: a Java int is 32 bits); Logic = derive (n bits hold 2^n values, so one past the top wraps); Story = the hook that makes it stay. On blocks above the axioms a tag, Keep or Derive, with a two-line derivation from the parents for the Derive ones.
- Open question to the owner: are "these three" Fact, Logic and Story?
