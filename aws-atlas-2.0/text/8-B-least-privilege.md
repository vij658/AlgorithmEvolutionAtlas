<!-- V1 · 2026-12-21 20:08 CST -->
# B-least-privilege · Least privilege and audit

Layer 8 · level 2 · lenses: sec · keep or derive: KEEP

## The pressure

Identity (layer 1) says who is calling; it does not say how much each caller should be allowed. One role shared by 20 functions, with access to every table, means a bug or a leaked credential in any one of them reaches the data of all 20.

## The block

**Picture.** A hotel key card that opens one room and the gym, and a desk log of every door it opened.

**Rule.**
- each part gets its own identity with only the actions and resources it needs
- deny wins: an explicit deny overrides any allow
- every use is recorded, and unused permissions are removed

**Cost.** More roles and policies to write and review; a first deploy fails until the missing permission is found.

**Breaks when.** Wildcards stand in for thought. A role that allows every action on every resource has a blast radius of the whole account, and with 20 functions sharing it, one leak exposes 20 times what it should.

**Unlocks.** B-encryption-keys, B-tenant-isolation.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). The damage of a leaked credential is bounded by what it may do; shrinking each grant shrinks the worst case. A record of use turns a guess about who did what into a fact.

**Fact** (AWS, dated). In IAM policy evaluation an explicit deny overrides any allow, F004, as of 2026-12-21. AWS secures the cloud itself, and the customer secures what they put in it, including access, F003, as of 2026-12-20.

**Story** `[label: unknown]`. We have not read a documented origin.

## On AWS

Pointers only: IAM (roles and policies per workload), IAM Access Analyzer (finds unused and outside access), CloudTrail (records every API call).

## In numbers

proposed: functions = 20; functions ÷ 1 = 20 times the exposure of a shared role against one role per function.

## Referee

none: cited. The rule rests on M04 and F004; a policy-evaluation referee would test deny wins.
