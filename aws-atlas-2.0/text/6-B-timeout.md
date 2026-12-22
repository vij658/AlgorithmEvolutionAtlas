<!-- V6 · 2026-12-22 00:01 CST -->
# B-timeout · Timeout

Layer 6 · level 1 · lenses: rel · keep or derive: KEEP

## The pressure

A caller sends a request and no reply comes. It cannot tell whether the request was lost, is still running, or ran and lost its reply (D02). If it waits for ever, each stuck call holds a worker for ever. At 2,000 requests a second with 100 workers (each normally busy 50 ms, as in DR-006) the whole pool is stuck in 100 ÷ 2,000 = 0.05 s once the other side stops answering.

## The block

**Picture.** A phone call that goes quiet. You say "hello?" a few times and then hang up and decide what to do, instead of holding the line all afternoon.

**Rule.**
- every call that leaves the machine has a time limit, chosen from what normal looks like: a little above the slow end of normal latency, such as 300 ms where the slowest normal calls take 200 ms
- the limit is a guess about silence, never a fact (D02): the work may still have run, so whatever follows must be safe to repeat (D07)
- pass the time left down the chain, so a deep call never works on after its caller has given up
- workers tied up = rate × limit (Q03): the same 2,000 a second with a 5 s limit can tie up 2,000 × 5 = 10,000 workers

**Cost.** A limit that is too short makes good calls fail, and with retries adds load. One that is too long ties up workers in proportion to its length. The right value is a compromise that must be re-chosen when normal changes.

**Breaks when.** The limit was set in a quiet hour and the load rises: near full utilisation waits grow without bound (Q04), so calls that were fast start to time out together. Also when the caller's limit is shorter than the sum of its callee's tries, and the callee carries on with work nobody waits for.

**Unlocks.** B-retry-jitter and B-circuit-breaker both start from a timeout.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A timeout turns waiting without end into a failure of a size you chose. It does not remove the doubt of D02; it only decides when to stop waiting for an answer that may never come.

**Fact** (AWS, dated). F100: Amazon sets the timeout on a call to another service from the downstream latency percentile that matches the false-timeout rate it will accept; the Builders' Library article on timeouts and retries takes, in its in-Region example, the 99.9th percentile to accept 0.1 percent false timeouts.

**Story** `[label: documented]` `[src: bl-12]`. Amazon's own account starts from the plain fact that failures happen, from servers, networks, load balancers, software and operators alike, and that the aim is to stop a small failure rate turning into an outage (F484). Its author tells of a system that saw a few timeouts to a dependency right after each deployment and not otherwise: the limit was about 20 ms, and the timer also covered opening a new secure connection, which on a fresh server took longer. Raising the limit was the first patch; the lasting fix was to open connections at process start (F485). The rule it gives for choosing a limit is F100.

## On AWS

Pointers only: SDK clients, load balancers and functions each have timeout settings of their own, and they differ. Look up the default and the maximum of each one in the path before choosing yours.

## In numbers

DR-006: workers needed = rate × time = 2,000 × 50 ÷ 1,000 = 100. DR-152: workers tied up by a 5 s limit = 2,000 × 5 = 10,000.

## Referee

Q03Little checks the rate times time rule that sizes the pool. D02Silence lists every world of a lossy call (request lost or slow, callee crashing, reply lost) and checks that a caller who hears nothing cannot tell them apart (D02). Q07FanOut lists every slow and fast pattern of small fan-outs exactly and simulates fan-outs of 10 and 100 against the formula (Q07).
