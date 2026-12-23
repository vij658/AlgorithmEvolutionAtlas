<!-- V1 · 2026-12-23 15:36 CST -->
# Layer 4 · Shape it

Layer 3 gave weights that continue text. They do not take orders: a question may be answered with more questions. Shaping starts with a form the model can read, turns sealed by marks no one can type (B-chat-template), and with the cheapest lever, the input itself (B-prompting). When words are not enough, training goes on over good answers (B-supervised-tuning), graded only where the model speaks (B-answer-only-loss). Tuning every weight is heavy, so small matrices are trained beside frozen ones (B-low-rank-adapter) and later folded in (B-adapter-merging). A small model can learn from a large one (B-distillation), and any model can be taught to write its working before its result (B-worked-steps).

A good answer is hard to write but easy to pick. People compare two (B-preference-pairs), a model learns their taste (B-reward-model), and whole answers that score well are made more likely (B-answer-reinforcement), with a charge for drifting from the start (B-reference-penalty) or directly from the pairs (B-direct-preference-loss). Such updates are kept small and steady (B-clipped-update), because a learned score can be gamed (B-reward-hacking). Where a program can test the answer, it is the judge (B-checkable-reward).

What breaks next: the shaped model is slow and large to run. Layer 5 serves it.
