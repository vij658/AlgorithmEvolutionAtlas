<!-- V1 · 2026-12-23 15:45 CST -->
# DS-P3-001 · Plan a pretraining run on eight workers

## The ask

Train a decoder of vocabulary 32000, width 512, 8 blocks, 8 heads and hidden width 2048 on 2000000000 tokens of raw text, once through. There are 8 devices of 4000000000 bytes each. Devices fail. All sizes are choices for this exercise.

## The walk

The data flows through these blocks.

1. B-corpus-cleaning removes scraps and near copies before anything is counted.
2. B-document-packing fills windows of 1024 with whole documents where it can, and B-training-stream deals them in an order that a position can name.
3. B-pretraining-objective turns each window into one number. B-depth-scaled-initialisation sets the start.
4. B-data-parallel-training gives 8 sequences to each worker, and B-training-step makes the same update on all.
5. B-training-memory counts the step. B-sharded-optimiser-state splits the state and B-mixed-precision runs the passes in 16 bits, with B-loss-scaling against lost gradients.
6. B-warmup-and-decay sets the rate and B-gradient-clipping caps it on odd batches.
7. B-run-checkpointing and B-divergence-recovery keep the run alive.
8. B-scaling-law-fit and B-compute-budget say, before the run, whether the chosen size suits the text.

## The numbers

One step takes 65536 tokens (drill DR-P3-029), so one pass is 30518 steps (drill DR-P3-030).

Each worker saves 1879048192 bytes of activations at 16 bits (drill DR-P3-031). Its share of the state is 83175424 bytes (drill DR-L3b-006). While the passes run it also holds a gathered 16-bit copy of the weights and an unsummed 32-bit gradient: 2211749888 bytes at the peak (drill DR-P3-032). That is inside the limit of each device, so no recomputation is planned.

A step costs 8994466824192 multiply-adds over all workers (drill DR-P3-033), with the backward pass counted as twice the forward one, and the run costs 274493138540691456 (drill DR-P3-034). No time is promised until a step is measured.

A save holds 499052544 bytes (drill DR-P3-035). If a save takes 60 seconds and one failure comes per day, save every 3219.937887599697 seconds (drill DR-L3b-009). Saving and replay then take about 3.7 percent of the time (drill DR-P3-036).

Using the made-up curve of PR-P3-007, with equal terms for size and data, this budget would favour about 288000000 weights (drill DR-P3-037), more than the 41587712 chosen. That is a prompt to fit real curves on small runs, not a result.

## What can go wrong

A bad batch is rolled back, but a slow drift of the loss is not seen by the jump test. The pipeline that loads data must keep seed, shard list and worker count, or a resume repeats or misses windows. The memory count lists this model's tables; a library's own buffers come on top. Measure the peak on one step before the long run.

## Alternatives not taken

- Keep the full state on every device and use 32 bits throughout. It is simpler, but the step then needs 4423499776 bytes (drill DR-L3b-001), over the limit.
- Cut each layer across devices. The model is small enough for one device, so the added exchange would buy nothing.
- Give each device a run of layers. Devices then wait for each other while the slices enter and leave.
- Save the weights alone. A restart would lose the averages and the place in the data.
