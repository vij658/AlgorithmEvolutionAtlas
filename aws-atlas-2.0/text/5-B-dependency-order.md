<!-- V7 · 2026-12-23 08:03 CST -->
# B-dependency-order · Work in dependency order

Layer 5 · level 2 · lenses: ops, rel · keep or derive: KEEP

## The pressure

A queue (B-queue) hands out work in the order it arrived, but real work has needs: the database must exist before the table, and the table before the app that reads it. A release of 12 steps run one by one at 5 minutes each takes 60 minutes; run in random order, a step starts before what it needs and fails. Run in a different order, the same steps can leave a different state (D04).

## The block

**Picture.** A recipe card with arrows: boil water, then add pasta; chop onions at any time. You start whatever has all its arrows met, and when nothing can start and steps are left, the arrows go in a circle.

**Rule.**
- for each step count the needs not yet finished; put every step with count 0 on the queue
- when a step finishes, lower the count of each step that needs it; any that reach 0 join the queue (LC-0207, LC-0210)
- if the queue empties while steps are left, the plan has a cycle: refuse it before anything runs
- with enough workers the run takes as long as the longest chain: if that is 4 steps of 5 minutes, 20 minutes, not 60

**Cost.** Every need must be written down, and a scheduler must keep the counts. A missing arrow does not show until the day a step runs too early.

**Breaks when.** A step fails halfway: what needs it must not start, and a rerun must be safe to repeat. Or a need exists but is not written down, so the order looks valid and is not. Or a change adds an edge that closes a cycle, and nothing can start.

**Unlocks.** Nothing stands on it in the tree yet; LC-0207, LC-0210 and LC-0631 stand on it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Needs form a graph; a valid order exists exactly when the graph has no cycle, and the longest chain is the floor on the time.

**Fact** (AWS, dated). F448: CloudFormation creates, updates and deletes resources in parallel where it can, working out which resources depend on others. A reference through Ref, GetAtt or Sub makes an implicit dependency: the resource referred to is created before the one that uses it, and deleted after it. The DependsOn attribute adds an explicit order that overrides the default parallelism.

**Story** `[label: documented]` `[src: src-cloudformation-2011]`. On 25 February 2011 AWS announced CloudFormation: a team describes the resources it needs in a plain-text template, and the service creates them in an order that respects the dependencies between them (F539). That is where AWS put dependency order into a service, not where the idea began; we have not read an origin for that.

## On AWS

Pointers only: AWS Step Functions (a state machine that runs steps in order, with parallel branches) and AWS CloudFormation (works out the order of resources from their references; look up how it reports a circular dependency).

## In numbers

proposed: run time = chain × minutes, with a longest chain of 4 steps of 5 minutes each, gives 20 minutes, against 12 × 5 = 60 minutes one by one.

More drills: DR-065, DR-066.

## Referee

Q08SpeedUp runs tasks with dependencies on n workers with a greedy scheduler that starts every ready task, and checks that the finish time never beats the serial chain; that scheduler is the rule above. BkDependencyOrder tries all 1,048,576 plans of five steps: the counting rule clears every step exactly when no step reaches itself, and 29,281 plans pass. It runs the twelve-step plan on 1 to 12 workers (60 down to 20 minutes), then a missing need and a failed step.
