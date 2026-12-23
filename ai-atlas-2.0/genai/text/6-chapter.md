<!-- V1 · 2026-12-23 15:27 CST -->
# Layer 6 · Ground it

A model knows only what its weights hold and its window shows, and a fast answer can still be old, private or invented. The repair is to find the right passages and put them in front of it.

First a passage becomes a point (B-passage-embedding), arranged by training so that questions land near answers (B-contrastive-training). The honest search scores every point (B-brute-force-search), over pieces cut to a sensible size (B-chunking). When that is too slow, search only near clusters (B-cluster-probe-index) or walk a graph (B-graph-search-index), and when memory runs out, store short codes (B-product-quantisation). Vectors blur exact names, so words are scored too (B-keyword-scoring), the two lists are merged (B-hybrid-retrieval) and the best few read closely (B-reranking).

Then the passages enter the input (B-retrieval-augmented-generation) and the answer points back to them (B-citation-grounding). The search is measured on its own (B-retrieval-measures), weighed against simply reading more (B-context-or-retrieval), kept current (B-index-freshness) and kept to what the asker may see (B-permission-filtered-retrieval).

What breaks next: a grounded answer is still only words. It cannot do anything.
