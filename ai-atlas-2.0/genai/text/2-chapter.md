<!-- V1 · 2026-12-23 15:02 CST -->
# Layer 2 · Look back

Layer 1 turned text into numbers and learned to guess the next token, but only from a fixed window or a short run. A word said a page earlier is simply gone. The repair is to let every position choose what to read.

Each position makes a question, a label and a message (B-query-key-value). Scores between questions and labels, kept at a sensible size, become weights (B-scaled-dot-product). A writer must not read ahead (B-causal-mask), and with that rule the tokens of one text can attend to each other (B-self-attention). One average is too blunt, so several run side by side (B-multi-head-attention). A sum forgets order, so places get marks (B-positional-encoding), either trained (B-learned-positions) or applied as turns (B-rotary-position). Keys and values cost memory, so heads may share them (B-grouped-query-attention). A second sequence can be read the same way (B-cross-attention).

Attention only mixes. Each position then needs a small network of its own (B-feed-forward-block), sometimes with a gate (B-gated-feed-forward) or many experts to choose from (B-mixture-of-experts). Deep stacks need shortcuts and a steady scale (B-rms-norm, B-transformer-block). A last map turns vectors back into token scores (B-output-head), and the whole is a language model (B-decoder-language-model), or two stacks for reading and writing (B-encoder-decoder). Its size and work can be counted before it is built (B-parameter-count, B-forward-operation-count).

What breaks next: all of this is only a shape. Its weights are random, and one machine cannot hold the work of setting them. Layer 3 trains it.
