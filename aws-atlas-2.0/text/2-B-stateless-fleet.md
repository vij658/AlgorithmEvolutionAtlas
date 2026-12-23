<!-- V6 · 2026-12-23 05:29 CST -->
# B-stateless-fleet · Stateless fleet

Layer 2 · level 3 · lenses: rel, perf · keep or derive: KEEP

## The pressure

At scale machines fail every day (D01). A machine that keeps something between requests, such as a session, a file or a lock, cannot be lost without losing that thing, and requests must come back to it. Identical machines that keep nothing can be lost, replaced and added at will, and that turns failure from an event into a routine.

## The block

**Picture.** Taxis from one company in a city. Any taxi will take you; if one breaks down you hail the next and lose nothing but a minute.

**Rule.**
- every machine is built from the same image and gets its settings from outside when it starts
- nothing that matters lives only on a machine: sessions go to a shared store (B-session-state), files to object storage, records to a database
- a fleet of n machines that needs k to carry the load is up when at least k are up; at 99 percent each, 10 machines with 8 needed are up 99.989 percent of the time, where 8 machines with all 8 needed give 92.3 percent (Q05, Q06)
- so keep spare: plan n = k + 2 or more, and any one machine can be killed without anyone noticing

**Cost.** State must go somewhere else, so each request may need a call to a shared store. Start-up must be fast and fully automatic, or replacing a machine takes too long to be routine.

**Breaks when.** A machine holds something after all: a local file, a cache that is the only copy, a lock. Or the machines share a flaw, one image or one deploy, and fail together; the sum above assumes independent failures, and the word independent carries the whole claim (Q06).

**Unlocks.** B-autoscaling, B-zone-spread and B-session-state.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Interchangeable parts turn a hard question, how do I keep this machine alive, into an easy one, how many do I need. The fleet is a pool of workers (B-worker-pool) with a balancer in front.

**Fact** (AWS, dated). F421: The Dynamo paper of 2007 says that with tens of thousands of servers and network parts, small and large parts fail all the time. Failure handling must therefore be the normal case and must not cost availability, and how persistent state behaves during failures decides reliability and scalability.

**Story** `[label: documented]` `[src: src-12factor]`. Adam Wiggins wrote the Twelve-Factor App from what his colleagues saw on the Heroku platform: they had worked directly on hundreds of apps and indirectly seen hundreds of thousands more, and wanted to raise awareness of systemic problems in modern application development (F474). One rule says a process shares nothing and must not count on its memory or disk for a later request, because the next request often reaches another process (F474).

## On AWS

Pointers only: EC2 Auto Scaling groups (machines from one template) and Amazon ECS (identical containers). Look up how each replaces a machine that fails its health check.

## In numbers

DR-110: at least 8 of 10 machines up at 99 percent each = 0.99989, that is 99.989 percent. DR-111: all 8 of 8 = 0.99 to the power 8 = 0.923.

## Referee

BkStatelessFleet adds up every up-and-down pattern: 8 of 10 up gives 99.989 percent, 8 of 8 gives 92.3. Two spares reach 99.98 percent for 2 to 9 needed machines; 64 needed take 5 and 128 take 7. A flaw shared by every machine, at 0.1 percent, caps the fleet at 99.9 percent however many spares there are. Q05Q06Availability checks the series and parallel rules this sum extends.
