# Architecture Patterns — Retention Deck
## Backlog batch: 10 patterns, condensed for NotebookLM

Condensed from `architecture-patterns-aws.md` — full code examples live there. This version is concept, shape, PixelPost tie-in, and when to reach for it.

---

## Modular Monolith
One deployable, code split into bounded modules that only talk through public interfaces and an in-process event bus — never by importing each other's internals.
```
pixelpost-app/modules/{photos,users,search}/  ← each: routes → service → repository
shared/event-bus.js                            ← modules never import each other directly
```
**PixelPost:** the step that should have come before splitting into microservices in Part 6 — single ECS Fargate service, single RDS, optionally separate PostgreSQL schemas per module.
**Reach for this when:** 5–15 engineers, boundaries are getting clearer, microservices overhead isn't justified yet. The correct default for most apps.

## Strangler Fig
Migrate a monolith by routing specific paths to new services one at a time, until nothing's left on the original.
```
ALB listener: /users*  → new users-service   (extracted)
              /search* → new search-service  (extracted)
              /*       → monolith            (shrinking)
```
**PixelPost:** this is literally what Part 6 did to extract `/users` — the pattern just never had a name attached to it.
**Reach for this when:** migrating any live monolith. Never a big-bang rewrite — one bounded context at a time, verify, then the next.

## Hexagonal / Ports & Adapters
Business logic sits at the center, touching only port interfaces. Databases, queues, the AWS SDK — all adapters, swappable without touching domain code.
```
Domain (PhotoUploadService) → ports (Repository, EventPublisher, FileStorage)
                             → adapters (RDS, SNS, S3) ← swap for InMemory* in tests
```
**PixelPost:** same ECS/RDS/S3/SNS infrastructure as Parts 6–9 — the only change is code organization. Payoff shows at test time: domain logic runs with zero AWS credentials.
**Reach for this when:** domain logic is complex enough to need real unit tests, or you expect to swap a provider (S3→GCS) without touching business rules.

## Clean Architecture
A stricter, four-layer version of Hexagonal. Dependencies only point inward — Entities at the center, then Use Cases, then Interface Adapters, then Frameworks/Drivers at the edge.
**PixelPost:** `Photo`/`User` as plain objects (Layer 1) → `UploadPhotoUseCase` (Layer 2) → Express handlers + repositories (Layer 3) → Express/AWS SDK setup (Layer 4). Same AWS infra as Hexagonal, enforced by import discipline, not services.
**Reach for this when:** the dependency rule needs strict enforcement (a linter like `eslint-plugin-boundaries`), or onboarding many developers who need guardrails on where AWS SDK calls are allowed.

## CQRS (full version)
Write model and read model(s) are separate stores, each shaped for its own job.
```
WRITE: POST /upload → RDS (authoritative) → Kinesis event
READ:  GET /gallery  → Redis (recent) / DynamoDB (trending) / OpenSearch (search)
```
**PixelPost:** Part 4's Redis-backed gallery and Part 10's DynamoDB trending were already this pattern, just never named. The full version adds a dedicated projection Lambda maintaining a denormalized DynamoDB read model.
**Trade-off:** eventual consistency between write and read sides — fine for a photo gallery, not fine for a bank balance.
**Reach for this when:** read shape is fundamentally different from write shape, or read traffic vastly outweighs writes.

## Outbox Pattern
Solves the dual-write problem: writing to the DB and publishing to a queue as two separate steps means a crash in between silently loses the event. The fix — write the domain row and an "outbox" event row in the *same transaction*, then a separate process publishes from the outbox.
```
BEGIN; INSERT photos; INSERT outbox_events (published=false); COMMIT;
→ polling Lambda every 30s (simplest), or CDC via AWS DMS reading the WAL (lowest latency)
```
**PixelPost:** the fix for a real gap in Part 10's upload handler, where a crash between the DB write and the Kinesis `PutRecord` call loses the event today.
**Reach for this when:** you need guaranteed at-least-once delivery with zero events lost across crashes, on a relational primary store.

## Saga — Orchestration
(Choreography — services reacting to each other's events — is already covered, Parts 5 & 12.) Orchestration adds a central coordinator that calls each step explicitly and defines compensations on failure.
```
Step Functions: ChargeUser → StorePhoto → NotifyFollowers
   failure at any step → Catch → CompensateCharge (refund)
```
**Reach for this when:** you need single-place visibility into a long transaction's current step, compensations are complex, or a step needs human approval (Step Functions' `waitForTaskToken`).

## Event Sourcing
Store the sequence of events that produced the current state, instead of only the current state. Current state = replay (fold) the events, optionally from a snapshot forward.
```
DynamoDB event store: PhotoUploaded → LabelsDetected → ThumbnailReady
DynamoDB Streams → Lambda projector → Redis / OpenSearch / DynamoDB read models
```
**Trade-off:** full audit trail and the ability to add retroactive new projections, at the cost of query complexity and eventual consistency.
**Reach for this when:** you need a complete audit trail (compliance, financial), temporal queries ("what did this look like yesterday"), or new read models derived from history without re-querying the source.

## CQRS + Event Sourcing
The two compose naturally: Event Sourcing supplies the event stream, CQRS gives it somewhere to land. The event store is the single source of truth; every read model is a disposable, rebuildable projection of it.
**Reach for this when:** write and multiple read shapes genuinely differ, auditability matters, and eventual consistency plus projection-maintenance complexity are both acceptable trade-offs.

## Backends for Frontends (BFF)
One dedicated backend per client type instead of one API serving everyone.
```
Mobile  → /api/mobile/ → Lambda BFF → minimal payload, pre-sorted
Web     → /api/web/    → ECS BFF    → richer, pre-joined data
Partner → /api/v1/     → API GW     → API-key auth, rate limited, versioned
```
**Reach for this when:** clients have meaningfully different data needs, one general API is causing over-fetching, or client teams need to move independently without version conflicts.

---

## Pattern Selection Guide (the full decision tree — see diagram above for the team-size branch)

```
How many engineers?
  < 5      → Monolith. Ship. Don't over-engineer.
  5–15     → Modular Monolith. Clear boundaries, one deploy.
  15+      → Strangler Fig migration toward Microservices.
  Multiple teams, independent deployments → Microservices.

Is the workload async?
  Fire-and-forget, high throughput → Event-Driven (SNS/SQS/Kinesis)
  Multi-step with compensation → Saga
    Simple, services react to each other → Choreography (SNS fan-out)
    Complex, need visibility, approval steps → Orchestration (Step Functions)

Is read load >> write load, or read shape ≠ write shape?
  Yes → CQRS (separate read models)
  Also need full audit trail / temporal queries → CQRS + Event Sourcing

Is dual-write (DB + message broker) a problem?  → Outbox Pattern
Need domain logic testable without AWS?          → Hexagonal / Ports & Adapters
Multiple client types with different data needs? → BFF
Migrating from a monolith?                       → Strangler Fig, one route at a time
```

---
*Sidecar and the already-COVERED patterns (Monolith, Microservices, Event-Driven, Saga-Choreography) aren't repeated here — see `architecture-patterns-aws.md`, they already have Part references.*
