<!-- V1 · 2026-12-23 14:49 CST -->
# Layer 1 · Text as numbers

Below this layer there is arithmetic and probability, and neither says anything about letters. A model can only compute with numbers, so the first job is a code for text that loses nothing.

The plain answers come first. One id per character (B-character-tokens) is small but slow, and fails on a new symbol. One id per byte (B-byte-tokens) never fails, but is longer still. One id per word (B-word-vocabulary) is short, but every new word turns into the same unknown id. The repair is to let the data choose the pieces: glue frequent neighbours (B-byte-pair-merges), then replay those merges on new text (B-subword-encoding). Boundaries need ids that no text can spell (B-special-tokens). An id is still only a name, so each gets a learned vector (B-token-embedding), and only so many fit at once (B-context-window).

With text turned into numbers, guessing the next piece can be scored. Count what follows what (B-bigram-model, B-ngram-model), repair the zeros (B-add-k-smoothing), and measure surprise (B-next-token-loss, B-perplexity). Counts share nothing between like words, so a network takes over (B-neural-language-model). To write text, pick tokens: the top one (B-greedy-decoding), a random one (B-temperature-sampling), from a trimmed list (B-top-k-sampling, B-top-p-sampling), or by keeping several drafts (B-beam-search).

What breaks next is memory: a fixed window of a few tokens forgets a word said a page earlier. Layer 2 lets every position look back.
