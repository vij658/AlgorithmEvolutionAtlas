V11 · 2026-12-20 17:36 CST

# Review comments on the layers book

The owner's comments on the book text, in the order they came.
On 2026-12-20 the owner asked for the axioms and Layer 1 only. They are built as book V1
(`Atlas-2.0_Axioms-and-Layers_L0-L1_2026-12-20_V1`, an EPUB and a PDF; see `layers/book-versions.csv`).
Layers 2 to 9 are not rebuilt, and the page (the artifact) is not updated yet.
The owner is reading V1 and will send more comments; nothing is regenerated until he says so.
Each entry says where the sentence is, what the owner said (close to their words), and what was done.

## 1. "A single move" is not accurate

- Where: `layers/text/layer-0.md`, the model card, under Cost.
- Owner: A machine may take several moves, so this is not accurate. Reword it as fundamental.
- Status: applied in V1. Cost now says the axioms are counted as one step each, which is what makes them fundamental.

## 2. "Breaks when" is too vague

- Where: `layers/text/layer-0.md`, the model card.
- Owner: Too vague. Rewrite it.
- Status: applied in V1. It names the real limits with one example each: an int that wraps past 2,147,483,647, a double whose 0.1 + 0.2 is only close to 0.3, and a 50-digit number that needs a loop.

## 3. "Any two numbers in a single step" is a coding axiom

- Where: `layers/text/layer-0.md`, the axiom "add" and the same claim in multiply, the bit operations and memory.
- Owner: In code it is one step, but the machine may be doing several steps underneath. This is a coding axiom.
- Status: applied in V1, waiting for the owner's reading. "The blocks" now says once what a coding axiom is: an operation the code uses as one move and the book counts as one step; what the hardware does inside is below the line. The single-step sentences were reworded to match.

## 4. Multiply: show the six sevens as different groups

- Owner: Show it as 7 plus 7 plus 7 and so on, with an index so it is clear the sevens are different groups. Numbering from 0 to 5.
- Status: applied in V1: 7₀ + 7₁ + 7₂ + 7₃ + 7₄ + 7₅ = 42, each a different group of the same size; `6 * 7` asks for the same sum in one expression.
- Open: whether add gets the same different-groups picture. For now add says 3 + 4 = 7 with one `+`.

## 5. Rhind doubling: too vague, say it in math

- Owner: Show it in math instead of words (6 times 7: doublings 7, 14, 28; six is 2 plus 4; add 14 and 28 to get 42).
- Status: applied in V1: 7 × 1 = 7, 7 × 2 = 14, 7 × 4 = 28; 6 = 2 + 4 so 6 × 7 = 14 + 28 = 42; in general the multiplier is a sum of powers of 2 and the product the sum of the matching doublings. It comes back on layer 1 as binary doubling.

## 6. "Used by" lines need collapse and expand

- Owner: the "Used by" line, and in particular the long "Problems: 15 167 317 ... and 4 more" list, needs a collapse and expand.
- Status: applied in the page builder (`layers/build.py`): a closed fold with the counts in its heading. In the book the list shows its first links and "and N more". The page artifact is not updated yet.

## 7. Compare (I-L0005): talk about a simple if / else

- Owner: Needs to talk about a simple if else here.
- Status: applied in V1: "What it is" says it is the question every `if` asks, first as a plain if and else, then as -1, 0 or 1.

## 8. Compare code: show a plain if / else

- Owner: Show if (a < b) print a is smaller, else print b is smaller; keep the rest as is; focus on compare, the base of much Java coding.
- Status: applied in V1: `smaller(a, b)` is a plain if and else over four lines (it returns the sentence instead of printing it; equal reads "b is smaller, or equal"); `compare` returns -1, 0 or 1; `max` and `min` for int stay.

## 8b. Compare code, clarified: take out only the long max and min

- Owner: keep max and min for int; take out the long ones only. "Now we evolve": long arrives later.
- Status: applied in V1. The long `max` and `min` now live in the accumulator block (Layer 1), built on `Layer0.compare`. 41 call sites in Layers 1 to 5 (`Layer1Problems`, `Layer2`, `Layer2Problems`, `Layer3`, `Layer3Problems`, `Layer4`, `Layer4Problems`, `Layer5`) point at `Layer1.max` and `Layer1.min`. The tree changed by one idea: I-L0025 accumulator now needs compare as well (round `data/walk-rounds/lead-20261220-r01.txt`). The layer gate passes with 0 errors.
- Open: whether Layer 1's accumulator is the right home for the long max and min.

## 9. Too vague; "one more than the largest becomes the smallest"

- Owner: too vague; one more than the largest becomes the smallest (make that concrete).
- Status: applied in V1, in the fixed-width integer "What it is": one more than the largest is 2³¹, which does not fit, so it reads as 2³¹ − 2³² = −2³¹, the smallest.

## 10. Mark facts and logic apart

- Owner: highlight facts, and highlight logic. Facts change with the language (a Java int is 32 bits; another language differs), the logic stays the same.
- Status: applied in V1. A **Fact (Java)** paragraph on 15 of the 24 axioms (gold box) and a **Logic** paragraph on all 24 (blue box). The owner will think more on the design.

## 11. Ariane 5 story: show it with math, show a little more of the story

- Owner: the reader should not have to dig up and understand; show it with math. Show the story a little.
- Status: applied in V1: the signed 16-bit range (−32,768 to 32,767), the 64-bit fractional value tied to sideways speed, the code reused from Ariane 4, the faster Ariane 5 path, the unprotected conversion, the stopped computer, the break-up about forty seconds into the flight sequence. Checked against the Inquiry Board report; labelled documented with its source.

## 12. Each axiom gets a small story, and the stories fold

- Owner: the axioms are crucial and need a small story so the reader remembers them; that is why the collapses are needed.
- Status: applied in V1. Every axiom has "How people came to need it", open in the axioms; where the origin is unknown the box says so. On the page each story folds; in the book it is a labelled section.

## 13. Boxes each a different colour, kept simple

- Owner: the boxes should each be a different colour, but keep it simple.
- Status: applied in V1: each axiom and block has its own soft tint, spaced round the colour wheel so neighbours differ; problem boxes keep their layer colour.

## 14. Do not generate until told

- Owner: "I will let you know when you need to generate again."
- Rule: no page rebuild, no artifact update, no EPUB and no PDF until the owner says so.
- On 2026-12-20 the owner said: generate the axioms and Layer 1 only. That is book V1. Nothing else was generated.

## 15. Atlas 2.0 is also a framework for further learning

- Owner: Atlas 2.0 is also the framework for his further learning: AI study starting Jan 8, and system design.
- Consequence: the box format (what it is, fact, logic, story, code) must not be Java-only; Layer 0 is the template for any later domain. No AI or system design content is started until the owner says so.

## 16. Keep in memory versus derive; the three

- Owner: learn the basic blocks, which show what to keep in memory and what can be derived. As he practises he will get familiar with "these three".
- Lead's reading (to confirm): Fact = keep in memory (it cannot be derived: a Java int is 32 bits); Logic = derive (n bits hold 2^n values, so one past the top wraps); Story = the hook that makes it stay. On blocks above the axioms a tag, Keep or Derive, with a two-line derivation from the parents for the Derive ones.
- Open questions to the owner: are "these three" Fact, Logic and Story? Should every block above the axioms carry a Keep or Derive tag?
