<!-- V3 · 2026-12-23 09:05 CST -->
# DS-082 · Tamper-proof audit trail

## The ask

Record every admin action in 50 accounts so that nobody, the admins included, can change or delete a record for seven years, and so that an auditor can prove it. The figures are invented and each is worked out.

- 50 accounts × 200,000 actions a day = 10,000,000 records a day: 10,000,000 / 86,400 = 115.7 a second, 347 at three times the average (B-sizing).
- At about 1 KB each that is 10 GB a day, and 10 × 365 × 7 = 25,550 GB, about 25.6 TB, over seven years.
- Hourly files: 50 × 24 × 365 × 7 = 3,066,000 files to keep.
- Delay of minutes is fine and reads are rare. A record changed or removed, or a gap nobody can see, must never happen.

proposed: terabytes kept = 50 × 200000 × 1000 × 365 × 7 / 1000000000000 = 25.55 (Q01; DR-134 is the same kind of sum for one week).

## Version 1: one machine

Each account writes its trail into its own bucket, and its admins can read it. That works for ten honest users. What breaks first is trust, not size: the person being recorded holds the delete button for the record. One admin can remove the hour in which they did something, and nothing shows that the hour existed.

## Then, one pressure at a time

### Step 1 · Move the record out of reach

**Pressure.** In each account the admin role may do 200 actions on 1,000 resources, 200,000 permissions, and deleting the trail is one of them.
**Block.** B-identity-permission and B-least-privilege: every account sends its trail to one separate archive account where none of the 50 accounts' admins hold a role, and a deny over the whole group fences off stopping or deleting the trail (M04).
**Cost.** One more account to run; its few admins become the people to watch, and the deny itself must be guarded.
**Next.** The records sit elsewhere, but a store that allows overwrites still lets its owner edit them.

### Step 2 · Write once, lock for seven years

**Pressure.** 3,066,000 files, and any one of them overwritten makes the whole trail doubtful.
**Block.** B-object-storage and B-append-only-log: each hourly file is put once as a new object with the next position in its account's sequence, never replaced; a retention lock set at write time refuses changes and deletes for seven years, for every role, the archive's admins included.
**Cost.** A file written by mistake cannot be removed either, and storage only grows to 25.6 TB. A wrong lock period is permanent.
**Next.** Nothing stored can change; the auditor must still prove nothing was swapped before storing, and that no hour is missing.

### Step 3 · A chain the auditor can check

**Pressure.** 61,320 hourly files per account; an auditor cannot read 25.6 TB, and a missing hour looks like a quiet one.
**Block.** B-append-only-log: positions only rise, so a missing number is a visible gap; each hour also gets a small digest holding a hash of the file and of the digest before it. Change one file and every later link breaks, so the auditor checks the chain and samples files against it.
**Cost.** A lost digest reads as tampering, so its writer is watched like the log. The chain proves the files match what was written, not that the source recorded every action.
**Next.** The records hold names and reasons, and anyone who can read the archive can read them.

### Step 4 · Seal the contents, keep the key alive

**Pressure.** 25.6 TB of sensitive records in plain form; every read is a chance to leak.
**Block.** B-encryption-keys: each file has its own data key, kept encrypted (wrapped) under a master key in the archive account; reading needs the data permission and the key permission, both recorded. A new master key re-wraps 3,066,000 × 32 bytes = 98 MB, not 25.6 TB.
**Cost.** A deleted master key makes seven years unreadable, so deleting the key is denied like deleting the trail, and no role holds both data and key.
**Next.** The auditor must get in without becoming one more way to change things.

### Step 5 · A narrow door for the auditor

**Pressure.** The archive's admin role would hand the auditor 200,000 permissions where three would do.
**Block.** B-least-privilege: an auditor role with list and read on one bucket, plus key use for reading, 3 permissions against 200,000; every use of it is written to the trail too.
**Cost.** Each new audit question that needs more is a reviewed change, and the role drifts wider unless compared with what was used.
**Next.** Nothing more: the ask has no search over records, no second Region and no live alerts, so no index, copy or alarm steps.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| every action recorded, out of the admins' reach | B-identity-permission, B-least-privilege | CloudTrail organization trail, AWS Organizations, a log archive account |
| no change or delete for seven years | B-object-storage, B-append-only-log | S3 with Object Lock |
| proof that nothing changed or went missing | B-append-only-log | CloudTrail log file integrity validation |
| contents sealed, key kept alive | B-encryption-keys | KMS |
| auditor reads and nothing more | B-least-privilege | IAM |

The worst expected failure is a trusted insider. A rogue admin in one account can act but cannot erase the record, which lives where that admin has no role. A rogue archive admin can at most stop new files, and the gap in positions shows it within the hour.

## Alternatives not taken

- A database table with no update or delete rights: easy to query, but whoever runs the database can change rows underneath. It wins when records are searched daily and a separate proof is kept.
- Sending daily digests to an outside party: stronger proof, more effort. It wins when the auditor trusts no part of the company.
- A locked trail in each account: fewer parts, but each admin still controls the trail's settings. It wins for one or two accounts with one trusted owner.

## The six lenses, one line each

- Operational excellence: alarm when an account stops sending or positions skip; one infrastructure file sets every trail alike.
- Security: separate account, deny on delete, a narrow auditor role, two permissions to read anything.
- Reliability: object storage keeps copies apart; the chain shows a missing hour instead of hiding it.
- Performance efficiency: 115.7 records a second is small; hourly files keep the object count in the millions.
- Cost optimization: records older than a year are rarely read, so they move to colder storage under the same lock.
- Sustainability: compress the files and keep exactly seven years, then delete.

## Referee

Q01Units checks that a total counted by the second, by the hour and as size times count comes out the same, which is the sum behind 25.6 TB and 3,066,000 files. No class checks the deny rule, the hash chain or the re-wrap sum; those are proposed: sums and rules from the block pages.
