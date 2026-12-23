<!-- V1 · 2026-12-23 15:25 CST -->
# DS-P2-001 · Fit a writing model into a memory budget

## The ask

Run a small decoder-only model on one machine for one user. Assume, as design choices and not measurements: 32000 token ids, width 512, 8 blocks, hidden width 2048, 8 heads of width 64, a window of 2048 tokens, two bytes per stored number, and 100 million bytes allowed for weights and kept keys and values together. Does it fit?

## The walk

The data flows through these blocks.

1. B-decoder-language-model is the whole shape: a token table, position marks, a stack and a head.
2. B-transformer-block repeats eight times. Its B-causal-mask lets the model be trained on every position of a text at once and then write one token at a time.
3. B-output-head reuses the token table, so the vocabulary is stored once.
4. B-parameter-count turns the shape into weights.
5. B-grouped-query-attention is the change that makes it fit.
6. B-forward-operation-count says what the arithmetic costs.

## The numbers

With a set of keys and values for every head the model has 41587712 weights (drill DR-P2-017). The kept keys and values of one full window take 33554432 bytes (drill DR-P2-021). At two bytes a number the weights take 83175424 bytes (drill DR-P2-026), and the two together take 116729856 bytes (drill DR-P2-027), which passes the budget.

With two key and value groups, 3145728 weights go away (drill DR-P2-018), leaving 38441984 (drill DR-P2-019), or 76883968 bytes (drill DR-P2-020). The kept keys and values fall to 8388608 bytes (drill DR-P2-022). Together they need 85272576 bytes (drill DR-P2-023), which is inside the budget.

The room left is for the working vectors of a step, the program and the machine's own needs. None of those is sized here, so the fit is a first check only.

For work, take the ungrouped shape, which is what the formula counts. One pass over a full window with the head at every position takes 102282297344 multiply-adds (drill DR-P2-024). The head alone costs 16384000 multiply-adds for each position where it runs (drill DR-P2-025), so when writing, run it for the last position only. The grouped model makes somewhat fewer products in its key and value maps.

No speed is promised: that needs a measurement on the chosen machine.

## What can go wrong

A text longer than the window has to be cut, and what is cut cannot be read. Two groups may lose quality against a set per head; the two models must be trained and compared on held-out text. Two bytes per number is an assumption about the number format, and a format must be checked for the accuracy it keeps.

## Alternatives not taken

- Keep a set per head and halve the window. The kept bytes fall, but the weights do not, and the model reads half as far back.
- A mixture of experts in place of the plain step. It stores more weights, which is the thing this budget lacks.
- An encoder and decoder. It suits reading one text to write another; here there is one running text.
- A learned position table. It adds weights for each place in the window, where fixed waves add none.
