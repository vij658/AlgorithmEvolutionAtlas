<!-- V3 · 2026-12-21 21:12 CST -->
# B-circuit-breaker · Circuit breaker

Layer 6 · level 2 · lenses: rel · keep or derive: DERIVE

## The pressure

A dependency has failed. Each call to it still waits the full timeout before giving up, say 1 s, and at 2,000 calls a second that ties up 2,000 × 1 = 2,000 workers (Q03) doing nothing. The caller fails too, though its own code is fine. And the sick dependency, hit by 2,000 calls a second, has no room to recover.

## The block

**Picture.** The fuse in a house. When too much current flows it cuts the circuit at once, instead of letting the wires burn, and you reset it when the fault is found.

**Rule.**
- closed: calls go through, and failures are counted over a window
- open: when the failure share passes a limit (say half of at least 20 calls in 10 s) calls fail at once, with no wait, for a cooldown such as 30 s
- half-open: after the cooldown a few trial calls go through; if they succeed the breaker closes, if not it opens again
- a failed call returns something useful: a cached answer, a default, or a clear error

**Cost.** For the length of the cooldown some good calls are refused although the dependency may already be back. The limits need tuning, and the fallback must be built and tested.

**Breaks when.** One breaker covers many hosts of one dependency, so one bad host opens it for all. Or every breaker in a large fleet closes at the same moment and sends its trial calls together; add jitter to the cooldown, as in B-retry-jitter.

**Unlocks.** Nothing stands on it in the tree yet.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Failing at once is cheaper than failing slowly. It frees workers, gives the sick part room to recover, and lets the caller keep serving what does not need the dependency.

**Fact** (AWS, dated). none yet.

**Story** `[label: folklore]`. The name is borrowed from the electrical device, and the pattern is usually credited to Michael Nygard's book Release It!. We have not read it here.

## On AWS

Pointers only: a breaker is usually a library in your own code or a proxy in front of it. Managed load balancers drop hosts that fail health checks (B-health-check), the same idea applied to machines instead of calls.

## In numbers

DR-149: workers tied up by a failing dependency = rate × timeout = 2,000 × 1 = 2,000, against about 0 once the breaker is open.

## Referee

Q03Little checks the rate times time rule behind the number of workers tied up. D01Failures weights every failure pattern of small fleets exactly and simulates a fleet of 1000, to show that some machine failing is the normal case (D01).
