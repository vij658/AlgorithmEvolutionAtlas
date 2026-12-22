<!-- V2 · 2026-12-22 03:51 CST -->
# DS-085 · Least privilege for a data team

## The ask

A data team of 60 people shares one admin role. Give each person only the access their work needs, plus temporary extra access that ends by itself after four hours. The figures are invented and each is worked out.

- The shared role allows about 200 actions on 1,000 resources: 200 × 1,000 = 200,000 permissions, held by all 60 people.
- A reviewer of every person, action and resource would face 60 × 200 × 1,000 = 12,000,000 combinations.
- About one person in five asks for extra access on a working day: 60 × 0.2 = 12 grants a day, each for at most 4 hours.
- Nobody may lose access they need for more than an hour, and no grant may outlive its four hours.

DR-167 does the first sum: 200 actions × 1,000 resources = 200,000 permissions in one broad role.

## Version 1: one machine

One role with every right, and a shared login in a password manager. It works for a team of three who trust each other. What breaks first is knowing who did what: with 60 people on one role, the record says "the admin role deleted the table", and it could be any of them.

## Then, one pressure at a time

### Step 1 · One identity per person

**Pressure.** 60 people act as one name, so no action can be traced to a person and no one person can be cut off.
**Block.** B-identity-permission: every request names a who, an action and a resource; each person signs in as themselves and then takes a role, and the trail records both the person and the role.
**Cost.** 60 sign-ins to manage, and leavers must be removed on their last day; the sign-in directory becomes the front door to watch.
**Next.** Each person is now named, but each still holds 200,000 permissions.

### Step 2 · Roles cut to the work

**Pressure.** 200,000 permissions per person; one leaked laptop exposes them all.
**Block.** B-least-privilege: four roles by kind of work. Analysts get read and query on their 10 datasets: about 3 × 10 = 30 permissions, a blast radius 200,000 ÷ 30 = 6,667 times smaller. Engineers get write on the pipelines they own; a small admin group keeps the rest. Start from nothing and add only what a failing request proves is needed.
**Cost.** The first weeks bring "access denied" tickets, each answered within the hour the ask allows by one person on call for them, and the roles drift wider each time an exception is added.
**Next.** The roles must stay narrow, and by hand they will not.

### Step 3 · Permissions written as code

**Pressure.** Four roles, about 40 permission patterns and 60 memberships, changed by hand in a console: at one slip in a thousand changes, mistakes pile up unseen.
**Block.** B-infra-as-code: every role, pattern and membership lives in files the team reviews; the same file applied twice gives the same result. Every 90 days the used permissions are compared with the allowed ones and the unused part is cut.
**Cost.** A hand fix during an incident must be copied into the files the same day, or the next apply removes it.
**Next.** Narrow roles mean people sometimes need more, briefly.

### Step 4 · Extra access that ends by itself

**Pressure.** 12 grants a day, each meant for 4 hours; a grant removed by a person's memory lasts until someone remembers, often weeks.
**Block.** B-delayed-work: a grant is stored as data with its end time in universal time, and a scheduler removes it when due; the credential it hands out also expires by itself after 4 hours, so a missed removal still cannot be used. Removing twice does no harm. B-least-privilege: the grant names one extra role, not admin.
**Cost.** If the scheduler stops, memberships linger; the alarm is on grants past their end time. Someone who needs five hours must ask twice.
**Next.** Some actions should be impossible for every role, however it is granted.

### Step 5 · A fence nobody can open

**Pressure.** Of the 200 actions, a few, such as deleting the raw data store or turning off the trail, should never be done by any of the 60, including through a grant.
**Block.** B-identity-permission: an explicit deny above every role fences those actions off, because a deny beats every allow (M04); a request is refused unless some statement allows it and none denies it.
**Cost.** When those actions are truly needed, a separate break-glass role outside the team must be used, with two people and a recorded reason.
**Next.** Nothing more: the ask has no traffic, no copies and no second Region, so no fleet, partition or recovery steps.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| every person named in the record | B-identity-permission | IAM Identity Center, CloudTrail |
| each person gets only their work's access | B-least-privilege | IAM roles and permission sets, IAM Access Analyzer |
| roles stay narrow over time | B-infra-as-code | CloudFormation |
| extra access ends after 4 hours | B-delayed-work, B-least-privilege | IAM role session duration, EventBridge Scheduler |
| some actions forbidden to all | B-identity-permission | AWS Organizations service control policies |

The worst expected failure is a stolen laptop. The thief holds one person's narrow role, about 30 permissions rather than 200,000, and any grant on it expires within four hours; the forbidden actions stay forbidden whatever role is taken.

## Alternatives not taken

- One role per person, written by hand: very precise, but 60 roles drift apart and nobody can review them. It wins for a team of five.
- Approval by a manager for every action: tight, but slow enough that people find ways round it. It wins for the few actions behind the break-glass role.
- Access by data tag instead of by named dataset: fewer rules as datasets grow. It wins once there are hundreds of datasets.

## The six lenses, one line each

- Operational excellence: roles in reviewed files, a 90-day used-against-allowed review, an alarm on expired grants.
- Security: named people, narrow roles, expiring grants, a top-level deny.
- Reliability: a missed removal is covered by the credential's own expiry.
- Performance efficiency: four roles cover most work, so tickets stay few after the first weeks.
- Cost optimization: no extra machines; the cost is review time, kept small by patterns.
- Sustainability: unused roles and grants are deleted on a schedule rather than kept.

## Referee

none: cited. The rules here are M04 and the permission counts on the block pages; no class in referee/ checks policy evaluation, so the sums above are proposed: sums.
