<!-- V3 · 2026-12-23 08:41 CST -->
# DS-038 · Secrets and key management

## The ask

Keep database passwords, partner tokens and encryption keys so that only the code that needs each one can read it, change them on a schedule without an outage, and keep a record of every read. The figures are invented and each is worked out.

- 5,000 secrets used by 20,000 servers; each server needs about 10 of them.
- Each server renews its secrets once an hour: 20,000 × 10 ÷ 3,600 = 56 reads a second.
- A fleet restart brings 20,000 servers up in 10 minutes: 200,000 ÷ 600 = 333 reads a second.
- Every secret changes every 90 days: 5,000 ÷ 90 = 56 changes a day, with no failed request.

DR-115 is the same sum: reads a second = cached items ÷ lifetime = 200,000 ÷ 3,600 = 56 (hot keys ÷ TTL).

## Version 1: one machine

The secrets sit in a settings file kept with the code and copied onto every server. It works for a team of three. What breaks first is the blast radius: everyone who can read the code can read every password, a leaked laptop leaks all 5,000, nothing records who read what, and changing one password means redeploying every server that holds it.

## Then, one pressure at a time

### Step 1 · Callers prove who they are

**Pressure.** A secret store that hands secrets to anyone holding one shared password only moves the problem.
**Block.** B-identity-permission: each server runs with a role given to it by the platform, and every request to the store names who, which action and which secret; it is allowed only if a statement allows it and none denies it (F004, F005).
**Cost.** Every service needs its own role, written and reviewed.
**Next.** Roles drawn too wide undo the point.

### Step 2 · Each service reads only its own

**Pressure.** A role that may read all 5,000 secrets turns one compromised server into a leak of everything.
**Block.** B-least-privilege: each service's role names exactly its 10 secrets, 500 times fewer than 5,000. Access starts from nothing and grows only by a reviewed change (F503), and every read is written to a log the reader cannot edit.
**Cost.** A new secret needs a permission change before the code can use it; teams will push for wildcards, and the record of reads must be compared with the grants to catch drift.
**Next.** The secrets still sit somewhere in readable form.

### Step 3 · Encrypt under a key that never leaves

**Pressure.** Anyone with access to the store's disks or backups reads every secret.
**Block.** B-encryption-keys: each secret is encrypted with its own data key, and the data key is stored wrapped (encrypted) by a master key held in a key service that never releases it. Reading needs permission to the secret and permission to use the master key, and both uses are recorded. Changing the master key re-wraps 5,000 data keys of 32 bytes, 160 KB.
**Cost.** Deleting or disabling the master key makes every secret unreadable for ever, so deletion must wait out a period and need a second person.
**Next.** Secrets must change without breaking callers.

### Step 4 · Rotate on a schedule

**Pressure.** 56 changes a day; a password changed at the database while servers still hold the old one fails their requests.
**Block.** B-delayed-work: a scheduled job rotates each secret on its day, spread through the day rather than at midnight: create the new value, make both old and new valid for 24 hours, switch the store's current value, and retire the old one after the overlap.
**Cost.** Every system that checks a secret, such as a database or a partner, must accept two values at once for a while; one that cannot needs a short planned window.
**Next.** 20,000 servers asking for every secret on every request would flood the store.

### Step 5 · Cache in each server, shorter than the overlap

**Pressure.** Reading the store on every request would be millions of reads a second (at an assumed 100 requests a second on each of 20,000 servers, 2,000,000), and a store outage would stop every service.
**Block.** B-cache-aside: each server keeps its 10 secrets in memory for an hour, 56 reads a second for the fleet, 333 during a full restart. The cache lifetime, one hour, is shorter than the rotation overlap, 24 hours, so no server ever holds a value that has been retired.
**Cost.** An emergency change after a leak skips the 24-hour overlap and retires the old value at once; servers still holding it in memory fail their calls for up to an hour, unless they are told to refresh.
**Next.** Nothing more of our own: the ask needs no partitioning at this size, and the store is a managed service with its own copies.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| callers prove who they are | B-identity-permission | IAM roles for EC2, ECS and Lambda |
| each service reads only its own | B-least-privilege | IAM policies per secret, AWS CloudTrail |
| encrypted under a key that stays put | B-encryption-keys | AWS KMS |
| scheduled rotation with overlap | B-delayed-work | AWS Secrets Manager rotation |
| few reads, survives a short outage | B-cache-aside | the caching client in each server |

When the secret store is unreachable for half an hour, every server goes on with the secrets in its memory; only servers that start during the outage fail, which is why restarts wait for the store to return.

## Alternatives not taken

- Secrets as encrypted files in the code, decrypted at deploy: no service to run, but rotation is a deploy. It wins for a few secrets that change yearly.
- No cache, read on each request: fresh always, but a hard dependency and a large bill. It wins for a handful of servers.
- Short-lived credentials made on demand instead of stored passwords: nothing to rotate at all. It wins wherever the target system supports them, and should be preferred there.

## The six lenses, one line each

- Operational excellence: alarm on failed rotations and on secrets past their rotation date.
- Security: one role per service, ten secrets each, every read recorded.
- Reliability: overlap longer than the cache, so rotation never breaks a caller.
- Performance efficiency: memory reads; the store sees 56 a second.
- Cost optimization: caching keeps the per-request store bill near zero.
- Sustainability: retire secrets no service has read in 90 days.

## Referee

Q01Units checks the rate sums, such as 200,000 cached items renewed every 3,600 seconds. No class checks the permission rule; it rests on F004 and F005. The read and rotation rates are proposed: sums.
