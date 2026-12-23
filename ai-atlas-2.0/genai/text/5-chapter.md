<!-- V1 · 2026-12-23 15:28 CST -->
# Layer 5 · Serve it

A trained and shaped model answers well and costs too much to run naively: each new token takes a full pass, and users wait.

Start by seeing that reading a prompt and writing an answer are different jobs (B-prefill-and-decode), and that writing is held back by reading the weights (B-decode-bandwidth-limit). Then stop repeating work (B-kv-cache), count the memory that takes (B-kv-cache-size), hand it out in pages (B-paged-cache) or cap what is kept (B-window-attention). Move fewer bytes: round the weights (B-weight-quantisation) with scales chosen from real inputs (B-quantisation-calibration), and keep attention's working set close to the processor (B-tiled-attention). Get more out of each read by checking drafted tokens (B-speculative-decoding), keep the output in a required shape (B-constrained-decoding), or spend extra samples where one is not enough (B-best-of-samples).

One request still leaves the machine mostly idle. Requests are grouped (B-static-batching) and join and leave at every step (B-continuous-batching); shared openings are computed once (B-prefix-cache) and only what fits is let in (B-serving-admission). Then the wait is measured (B-token-latency), traded against batch size (B-throughput-latency), priced (B-cost-per-token) and softened by sending tokens as they come (B-response-streaming). Across machines, requests go where their prefix is warm (B-cache-aware-routing) and the two phases may be split apart (B-split-prefill-serving).

What breaks next: fast answers can still be old, private or invented, because the model knows only its weights and its window. Layer 6 grounds it.
