<!-- V1 · 2026-12-23 15:54 CST -->
# DS-P5-001 · Serve a support assistant to many users at once

## The ask

One machine serves a support assistant. Assume, as design choices and not measurements: a model of 7 billion weights with 32 layers and 8 key-value heads of width 128; 48 billion bytes of memory; every request starts with the same 1200 tokens of instructions, adds up to 300 typed by the user, and may get up to 500 tokens back; 2 new requests a second with answers of about 400 tokens; a step time of 0.03 seconds plus 0.0004 for each request in the batch; a promise of at most 50 milliseconds between tokens; and a made-up price of 0.002 units per machine-second. How many users fit, what limits them, and what does a token cost?

## The walk

The data flows through these blocks.

1. B-serving-admission is the door: a request enters only when the cache it may need is free, and waits otherwise.
2. B-prefix-cache finds the 1200 tokens of instructions already stored and reuses them, so only the user's own tokens are read.
3. B-prefill-and-decode reads what is left of the prompt in one pass, then writes one token a step.
4. B-kv-cache and B-kv-cache-size hold and size what every request has read so far.
5. B-paged-cache hands out that cache in pages as tokens arrive, so a short answer does not hold the space of a long one.
6. B-continuous-batching refills a slot after every step.
7. B-weight-quantisation stores the weights in 4 bits, which leaves memory for caches.
8. B-throughput-latency picks the batch from the promised gap and the arrival rate.
9. B-response-streaming sends each piece of text as soon as it is whole.
10. B-cost-per-token turns the machine's price into a price per token.

## The numbers

Memory first. In 16 bits the weights take 14000000000 bytes (drill DR-P5-012). One token's keys and values take 131072 bytes (drill DR-P5-035), so a request of 2000 tokens may need 262144000 bytes (drill DR-P5-036), and 129 such requests fit beside 16-bit weights (drill DR-P5-054). In 4 bits with a scale per 64, the weights take 3937500000 bytes (drill DR-P5-013), which leaves 44062500000 bytes (drill DR-P5-052) and room for 168 requests (drill DR-P5-053). Storing the instructions once instead of in every request cuts each request's own worst case to 104857600 bytes (drill DR-P5-055), and 418 requests fit (drill DR-P5-056). Paging means the requests that end early give their pages back at once (drill DR-P5-033 shows the waste a page size of 16 leaves).

Then time. With the assumed step, the largest batch inside 50 milliseconds a token is 50 (drill DR-P5-038), serving 1000 tokens a second (drill DR-P5-039). Two requests a second of 400 tokens need a batch of about 35.3 (drill DR-P5-040). So memory allows hundreds of users at once and the promised pace allows 50 in a step: the pace is the real limit, and admission should count slots as well as bytes.

Each request reuses the instructions, so 1200 positions per layer are never computed again. In problem PR-P5-008, with 50 tokens of its own, that cut a request from 1449 positions to 249 (drills DR-P5-046 and DR-P5-047). With streaming, a user sees the first words after the first-token wait, 0.6 seconds in the worked case, instead of after 20.55 seconds for a whole 400-token answer (drills DR-P5-043 and DR-P5-045).

Cost: always full, a million tokens cost 2 units (drill DR-P5-041). Support traffic comes and goes; busy 40 percent of the time, the same million cost 5 units (drill DR-P5-042). The cheapest token is the one made on a machine that is not standing idle.

## What can go wrong

Four bits may answer worse than sixteen; that is measured on held-out conversations before release, with limits chosen from sample data (problem PR-P5-002). If instructions change often, every change makes the shared prefix cold for a while. The step time is a model: its two numbers must be measured on the chosen machine. A burst of arrivals past the batch the pace allows has to wait at the door, and the queue, not the model, then sets the first-token wait.

## Alternatives not taken

- Keep 16-bit weights and buy a second machine. Twice the price for the same promised pace, since the pace and not memory is the limit here.
- Reserve each request's longest length up front. Simple, but most of the reserved cache would stand empty (problem PR-P5-006).
- Separate machines for reading prompts. With only the user's own 300 tokens left to read after reuse, the gap a long prompt causes is small; it pays when prompts are long and not shared (problem PR-P5-008).
- A window over the cache. A support conversation is short, so the full cache fits, and a window would only risk forgetting the start of the talk.
