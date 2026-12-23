<!-- V1 · 2026-12-23 15:28 CST -->
# Layer 3 · Train it

Layer 2 built a model whose weights are random, and one machine cannot hold the work of setting them. This layer sets them.

The text supplies its own answers, so one number can be lowered: the surprise at each next token (B-pretraining-objective). The text must first be freed of copies and noise (B-corpus-cleaning), packed into windows of one shape (B-document-packing) and dealt in a shuffled order that can be resumed (B-training-stream). Then one move is repeated: forward, backward, update (B-training-step). It starts from weights that keep their scale through depth (B-depth-scaled-initialisation), climbs and falls in step size (B-warmup-and-decay), is capped when a batch goes wild (B-gradient-clipping), and is built from slices when the batch will not fit (B-gradient-accumulation).

Size then forces more repairs. Count the memory of a step (B-training-memory), compute in short floats (B-mixed-precision) without losing small gradients (B-loss-scaling), and recompute what cannot be stored (B-activation-recomputation). Split the work by batch (B-data-parallel-training), by state (B-sharded-optimiser-state), inside a layer (B-tensor-parallel) or by layers (B-pipeline-parallel). A long run is saved (B-run-checkpointing) and rolled back when it goes wrong (B-divergence-recovery). Small runs predict large ones (B-scaling-law-fit), which decides how to spend a budget (B-compute-budget).

What breaks next: the trained model continues text. It does not yet answer or follow instructions. Layer 4 shapes it.
