<!-- V7 · 2026-12-23 08:07 CST -->
# B-thread-coordination · Locks and turn-taking between threads

Layer 1 · level 3 · lenses: rel, perf · keep or derive: KEEP

## The pressure

A worker pool (B-worker-pool) runs many threads on one machine, and they share memory. Two threads that each read a counter at 7, add one and write 8 have lost an increment: of the 6 orders of their four steps, 4 end at 8 and 2 at 9: the same operations in a different order gave a different state (D04). Some steps must also run in a set order (LC-1114).

## The block

**Picture.** One microphone in a meeting room. Only the person holding it speaks; the others wait without shouting, and the microphone is passed on, never dropped on the floor.

**Rule.**
- a lock lets one thread at a time into the code that touches shared state
- a thread that must wait for a turn sleeps on a signal and is woken; it does not spin on a check
- when a thread needs two locks, every thread takes them in the same fixed order (LC-1226)
- the locked part is serial work: with a share s held under the lock, n threads are at most 1 ÷ s times faster (Q08); with s = 0.5 that is 2 times, however many threads you add

**Cost.** Waiting. Every lock is a small serial queue, and a lock taken often becomes the speed limit of the whole program. At s = 0.5, 8 threads spend 75 percent waiting.

**Breaks when.** Two threads take two locks in opposite orders and each waits for the other forever: 2 of their 6 possible schedules but half of all runs (the stuck ones are short, so likelier), if each runnable thread is equally likely to move; one fixed order has none. Or a thread holds a lock across a slow call: every other thread queues behind it. Or a thread waits for a signal that was sent before it began to wait, and sleeps for good: 1 schedule in 5 when checking and sleeping are separate steps.

**Unlocks.** Nothing stands on it in the tree yet; LC-1114, LC-1115, LC-1116, LC-1117, LC-1195, LC-1226 and LC-1279 stand on it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Shared state plus more than one writer needs an agreed order; a lock is the cheapest way to agree when all the writers live on one machine.

**Fact** (AWS, dated). F433: In Lambda, concurrency means requests in flight at the same moment, and Lambda starts a separate execution environment for each concurrent request. An environment that has finished a request can serve later requests for the same function without running its initialization again. F432: In the Lambda Managed Instances model for Node.js, one worker thread handles several requests at the same time, and they share the same handler object and global state. The guide tells developers to make their code safe for concurrent requests: avoid mutable global state, or keep it per request. A synchronous handler lets a worker thread take only one request at a time.

**Story** `[label: documented]` `[src: src-dijkstra-ewd123]`. Dijkstra's notes on cooperating sequential processes showed that mutual exclusion built from shared variables alone is intricate and that busy waiting wastes the machine. He introduced the semaphore, whose P operation waits while the value is zero (F506), and used semaphores to let a producer and a consumer share a bounded buffer (F507).

## On AWS

Pointers only: AWS Lambda (an ordinary function gets a separate environment for each concurrent request, F433; the Managed Instances model puts several requests into one worker, F432, and that is where the rules of this block apply) and Amazon CloudWatch (where a rising wait time shows a lock that has become the bottleneck).

## In numbers

DR-127: speed-up limit = 1 ÷ serial = 1 ÷ 0.5 = 2 times when half the work stays under a lock.

More drills: DR-055, DR-056.

## Referee

BkThreadCoordination plays out every schedule of two threads (lost update, two locks, lost signal) and times n threads on one lock. Q08SpeedUp checks that no number of workers beats a serial chain (Q08).
