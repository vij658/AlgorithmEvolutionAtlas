<!-- V9 · 2026-12-23 08:03 CST -->
# B-identity-permission · Identity and permission

Layer 1 · level 1 · lenses: sec · keep or derive: KEEP

## The pressure

Many people and many programs touch one account. One program may read a bucket and must never delete a database; one engineer may do both. Every request has to say who is asking, and something has to answer yes or no each time, quickly, without a human. The design question is where the answer is written down and which side wins when two statements disagree.

## The block

**Picture.** A building with a badge reader at every door. The reader checks the badge against the lists. A line saying "never this door" overrules every line saying "this door is fine".

**Rule.**
- every request names a who, an action and a resource
- allowed = (some statement allows it) AND NOT (any statement denies it)
- permissions are written as patterns over many actions and resources, not as one line per combination
- a stolen badge gets in as its owner, so who holds it matters

**Cost.** Every extra place that can say yes or no makes the final answer harder to predict. The cost is not speed: it is the time someone spends finding which statement decided.

**Breaks when.** You believe an allow in one place beats a deny in another, or you forget that statements on the person and the resource both apply. The count shows why patterns are needed: 50 people × 200 actions × 1,000 resources is 10,000,000 combinations, and nobody reviews ten million lines.

**Unlocks.** B-least-privilege on layer 8 is the habit of granting no more than the job needs, and B-encryption-keys asks the same question about who may use a key. B-network-boundary on layer 2 adds a second wall, around where traffic may flow; it stands on the same two axioms rather than on this block. The cost and safety reviews on layer 8 start from who is allowed to do what.

## Logic, Fact and Story

**Logic** (holds on any cloud, whatever the vendor). A rule set where a deny always wins is easy to audit: to prove an action is impossible you need one deny that applies, not a search through every allow. That is why the strongest "never" statements are written as denies.

**Fact** (AWS, dated). F004: in IAM policy evaluation an explicit deny overrides any allow. F003: AWS is responsible for the security of the cloud, and the customer for security in the cloud, which depends on the services chosen. F005: A request is denied unless a policy allows it (implicit deny). F430: The IAM guide says a new AWS account begins with one sign-in identity, the root user, which has complete access to all AWS services and resources in the account. AWS advises using it only for the few tasks that need root-level permissions. F723: The IAM guide lists jobs that need the root user. For a standalone account they include changing the root email, root password or root access keys, and closing the account. The list also includes turning on IAM access to the billing console, registering as a Reserved Instance seller, turning on MFA Delete for an S3 bucket, and fixing an S3 or SQS policy that denies every principal. In an organization, the management account or a delegated administrator can close member accounts and unlock such a policy.

**Story** `[label: documented]` `[src: src-saltzer-1975]`. Saltzer and Schroeder set out eight design principles for protecting stored information. Fail-safe defaults refuse access unless a stated condition grants it, and complete mediation checks authority on every access (F502); least privilege gives each program and user only what the job needs (F503).

## On AWS

Pointers only: IAM (users, roles, policies, and the policy evaluation page of the documentation), AWS Organizations (rules that sit above single accounts), CloudTrail (the record of who did what).

## In numbers

DR-101: combinations = people × actions × resources = 50 × 200 × 1,000 = 10,000,000.

## Referee

BkIdentityPermission evaluates every request of a small universe against wildcard statements, checks that a deny wins whatever their order, and that four patterns cover 10,000,000 combinations. AWS's own rule comes from its documentation.
