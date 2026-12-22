<!-- V6 · 2026-12-22 17:31 CST -->
# B-least-privilege · Least privilege and audit

Layer 8 · level 2 · lenses: sec · keep or derive: KEEP

## The pressure

On layer 1 the question was who may do what, and the answer was a list of statements. In operation the list grows: every new feature gets a broad permission "just to make it work". A role that may do 200 actions on 1,000 resources holds 200,000 permissions; if the credentials leak, an attacker holds all of them. The one that really needed 3 actions on 2 resources held 6.

## The block

**Picture.** A hotel key card. It opens your room and the gym, not every door. And the building logs which door opened when.

**Rule.**
- permissions held = actions allowed × resources they apply to
- 200 × 1,000 = 200,000 for the broad role, 3 × 2 = 6 for the narrow one: the blast radius of a leak is 33,333 times smaller
- start from nothing and add only what a failing request proves is needed
- allowed = (some statement allows) AND NOT (any statement denies), so a deny is the way to fence off what no role may ever do (M04)
- every use of a permission is written to a record that the holder cannot edit

**Cost.** Narrow roles take effort to write and to keep up to date as the system changes. A role that is too narrow breaks a deploy at the worst time, so each narrowing needs a test.

**Breaks when.** The permissions drift. A role is made narrow in January, then three exceptions are added, and by June it is broad again. The cure is to compare what was allowed with what was used, and to cut the unused part on a schedule.

**Unlocks.** B-tenant-isolation stands on it: a tenant's data is kept apart partly by who may touch it.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). Every permission is a possible path for a mistake or an attacker. Fewer permissions means fewer paths, and a record of use turns an unknown breach into a bounded one.

**Fact** (AWS, dated). F004: in IAM policy evaluation an explicit deny overrides any allow. F003: security of the cloud is AWS's side, and security in the cloud, which depends on the services chosen, is the customer's. F005: A request is denied unless a policy allows it (implicit deny).

**Story** `[label: documented]` `[src: src-saltzer-1975]`. Saltzer and Schroeder's paper on protecting information named the principle of least privilege: every program and user runs with only the privileges the job needs, which limits the harm of an accident or error (F503).

## On AWS

Pointers only: IAM (roles, policies and the access analysis tools it offers) and AWS CloudTrail (the record of API calls).

## In numbers

DR-167: permissions held = actions × resources = 200 × 1,000 = 200,000, against 3 × 2 = 6.

## Referee

BkLeastPrivilege counts what a role can do over 200 actions and 1,000 resources: 200,000 pairs for the broad role, 6 for the narrow one. Deny wins in any order (a first-match rule fails this), adding only what a failing request proves leaves exactly the pairs used, and a hash-chained log shows edits only against a head kept apart.
