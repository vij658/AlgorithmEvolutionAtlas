<!-- V3 · 2026-12-21 21:58 CST -->
# B-thread-coordination · Locks and turn-taking between threads

Layer 1 · level 3 · lenses: rel, perf · keep or derive: KEEP

## The pressure

A worker pool (B-worker-pool) runs many threads on one machine, and they share memory. Two threads that each read a counter at 7, add one and write 8 have lost an increment: the same operations in a different order gave a different state (D04). Some steps must also run in a set order, such as first, then second, then third (LC-1114).

## The block

**Picture.** One microphone in a meeting room. Only the person holding it speaks; the others wait without shouting, and the microphone is passed on, never dropped on the floor.

**Rule.**
- a lock lets one thread at a time into the code that touches shared state
- a thread that must wait for a turn sleeps on a signal and is woken; it does not spin on a check
- when a thread needs two locks, every thread takes them in the same fixed order (LC-1226)
- the locked part is serial work: with a share s held under the lock, n threads are at most 1 ÷ s times faster (Q08); with s = 0.5 that is 2 times, however many threads you add

**Cost.** Waiting. Every lock is a small serial queue, and a lock taken often becomes the speed limit of the whole program.

**Breaks when.** Two threads take two locks in opposite orders and each waits for the other forever. Or a thread holds a lock across a slow call: every other thread queues behind it. Or a thread waits for a signal that was sent before it began to wait, and sleeps for good.

**Unlocks.** Nothing stands on it in the tree yet; LC-1114, LC-1115, LC-1116, LC-1117, LC-1195, LC-1226 and LC-1279 stand on it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Shared state plus more than one writer needs an agreed order; a lock is the cheapest way to agree when all the writers live on one machine.

**Fact** (AWS, dated). F721: Lambda adds up to 1,000 execution environments every 10 seconds for each function in each Region, which the guide equates to 10,000 more requests per second every 10 seconds, refilled gradually and not saved up. It keeps scaling until the account concurrency quota; requests beyond what the function can reach are throttled with a 429 error. Reserved concurrency caps what one function may take.

**Story** `[label: documented]` `[src: src-dijkstra-ewd123]`. Dijkstra's notes on cooperating sequential processes showed that mutual exclusion built from shared variables alone is intricate and that busy waiting wastes the machine. He introduced the semaphore, whose P operation waits while the value is zero (F506), and used semaphores to let a producer and a consumer share a bounded buffer (F507).

## On AWS

Pointers only: AWS Lambda (look up how it runs invocations side by side before adding threads inside one) and Amazon CloudWatch (where a rising wait time shows a lock that has become the bottleneck).

## In numbers

DR-127: speed-up limit = 1 ÷ serial = 1 ÷ 0.5 = 2 times when half the work stays under a lock.

## Referee

Q08SpeedUp runs dependent tasks on n workers with a greedy scheduler and checks that no number of workers beats the serial chain; the locked part above is such a chain.
