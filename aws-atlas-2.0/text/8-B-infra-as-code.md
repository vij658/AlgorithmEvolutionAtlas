<!-- V6 · 2026-12-23 08:03 CST -->
# B-infra-as-code · Infrastructure as code

Layer 8 · level 1 · lenses: ops · keep or derive: KEEP

## The pressure

A real system has ten environments and about 200 settings in each: 2,000 settings that must match what was decided. If a person sets each one by hand and gets one wrong in a thousand, the chance that all 2,000 are right is 0.999 to the power 2,000, which is 13.5 percent. In 86.5 percent of cases something differs, and nobody knows what or where.

## The block

**Picture.** A recipe against cooking from memory. The recipe can be read, reviewed, kept and run again, and the dish comes out the same each time.

**Rule.**
- every resource and setting is written in a file the team reviews, as it reviews code
- the same file applied twice gives the same result (it is idempotent, D07)
- a change is a change to the file, and the tool works out the difference and the order
- the expected number of slips by hand is n × p = 2,000 × 0.001 = 2; with a file the slip is made once, in a review, and then repeated correctly

**Cost.** The files become a system of their own that needs reading, testing and versioning. Something changed by hand outside the files makes the files wrong, and the tool may undo the change at the next run.

**Breaks when.** Someone fixes production by hand during an incident and the file is not updated. The next apply either reverts the fix or fails. The rule that holds it together is that the file is the only way in, and the hand fix is copied into the file the same day.

**Unlocks.** Nothing stands on it in the tree yet; B-safe-deploy and B-game-day assume a system that can be rebuilt on demand.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Describing the wanted state, and letting a tool compare it with the actual state, replaces a sequence of manual steps whose order and number nobody remembers. It also makes the state diffable: you can ask what changed since last week.

**Fact** (AWS, dated). F453: CloudFormation drift detection reports whether a stack's actual configuration differs from its template and parameters. A resource has drifted if any actual property value differs, including a deleted property or resource, and a stack has drifted if one resource has. Only properties set in the template are compared, resources that do not support drift show as not checked, and nested stacks need their own check. The guide says to correct drifted resources so they match the template again. F448: CloudFormation creates, updates and deletes resources in parallel where it can, working out which resources depend on others. A reference through Ref, GetAtt or Sub makes an implicit dependency: the resource referred to is created before the one that uses it, and deleted after it. The DependsOn attribute adds an explicit order that overrides the default parallelism.

**Story** `[label: documented]` `[src: src-cloudformation-2011]`. AWS announced CloudFormation on 25 February 2011: a team describes the resources it needs in a plain-text template, and the service creates them in the right order, respecting their dependencies. The service had no charge of its own; users paid for what it created (F539).

## On AWS

Pointers only: AWS CloudFormation (templates that describe resources) and the AWS CDK (code that produces such templates). Every action in the console and the CLI is an API call (M05), which is what makes this possible.

## In numbers

DR-166: chance that at least one of n manual settings is wrong = 100 × (1 − (1 − p)^n) = 100 × (1 − 0.999^2,000) = 86.5 percent.

## Referee

BkInfraAsCode applies a wanted state to every world of three small resources: the result is the file, a second apply changes nothing, the plan names exactly the differing settings, a hand fix is reverted unless copied into the file, and creation follows dependencies. A seeded estate reproduces the 2 slips and the 86.5 percent.
