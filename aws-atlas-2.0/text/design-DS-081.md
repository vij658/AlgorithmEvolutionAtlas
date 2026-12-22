<!-- V1 · 2026-12-21 21:53 CST -->
# DS-081 · Rotating every service secret

## The ask

200 services use database passwords set two years ago. Rotate every secret every 30 days without downtime, and make sure no secret lives in source code. The figures are invented and each is worked out.

- 200 secrets every 30 days: 200 × 365 / 30 = 2,433 rotations a year, about 6.7 a day.
- A service keeps database connections open for up to 1 hour, so an old password must keep working for at least that long after a change.
- Some passwords are in source code today; every copy in the code history counts as leaked.
- No rotation may stop a service.

proposed: rotations a year = 200 × 365 / 30 = 2433, about 6.7 a day.

## Version 1: one machine

Each service has its password in a settings file in its repository, set by hand when it was built. Changing one means editing code, deploying, and changing the database at the same moment; get the order wrong and the service is down. So nobody changes them, and in two years every former employee with a copy of the code still holds them.

## Then, one pressure at a time

### Step 1 · Take the secrets out of the code

**Pressure.** A password in a repository is readable by everyone with the code, forever, in its history.
**Block.** B-encryption-keys: every secret moves to a secrets store, encrypted with a master key; services fetch their secret by name at start and keep it in memory.
**Cost.** A service cannot start if the store cannot be reached, so it caches the secret and retries; every password once in code is rotated at once, since it is already leaked.
**Next.** Any service could now ask for any secret.

### Step 2 · Each service reads only its own

**Pressure.** If every service may read every secret, one compromised service holds 200 passwords.
**Block.** B-identity-permission and B-least-privilege: each service has its own identity, and its permission names one secret; reading another is denied, and every read is logged.
**Cost.** 200 small permissions to write and review, which is only bearable if they come from one template.
**Next.** Rotation itself must happen 6.7 times a day without people.

### Step 3 · Rotate on a timetable

**Pressure.** 2,433 rotations a year will not be done by hand.
**Block.** B-delayed-work: each secret's next rotation date is stored as data; a scheduler hands due rotations to a worker, which may run twice or late and must be safe either way.
**Cost.** Due dates should spread over the month, so a bad rotation job does not hit 200 services on one night.
**Next.** A rotation must not break connections already open.

### Step 4 · Two passwords, then one

**Pressure.** Changing a password in the database breaks every service still using the old one, and connections live up to an hour.
**Block.** B-safe-deploy: rotate in two phases, as a format change ships in two releases: first add a new credential beside the old and let services pick it up as they reconnect; after more than an hour, when nothing uses the old one, remove it.
**Cost.** For an hour two credentials work; alarm if the old one is still used when it is due to go.
**Next.** The code must stay free of secrets after today.

### Step 5 · Keep code clean for good

**Pressure.** The next quick fix puts a password back in a file.
**Block.** B-infra-as-code: services and databases are defined in reviewed files that refer to secrets only by name; the pipeline scans every change for anything that looks like a credential and refuses it.
**Cost.** The scan has false alarms, so it needs a reviewed way to mark a harmless match.
**Next.** Nothing more of our own: the ask has no data placement, ordering or Region failure.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| secrets out of the code | B-encryption-keys | AWS Secrets Manager with AWS KMS |
| each service reads one secret | B-identity-permission, B-least-privilege | IAM roles per service |
| rotation every 30 days | B-delayed-work | Secrets Manager rotation schedules |
| no downtime during a change | B-safe-deploy | alternating database users |
| no secret back in code | B-infra-as-code | CloudFormation and a scan in CodePipeline |

If a rotation job fails, the old password keeps working, the secret simply waits for the next run, and an alarm reports the missed rotation; no service stops.

## Alternatives not taken

- Database sign-in by role with short-lived tokens: nothing to rotate at all. It wins for every database that supports it, and is the next step after this design.
- Rotate once a year by hand in a maintenance window: no machinery, but a year of exposure and planned downtime. It wins for a handful of services.

## The six lenses, one line each

- Operational excellence: a dashboard of each secret's age, and an alarm on any older than 35 days.
- Security: no secret in code, one secret per service, each read logged.
- Reliability: two-phase rotation never breaks an open connection.
- Performance efficiency: services cache their secret and refresh only on rotation or on a failed sign-in.
- Cost optimization: one store and one scheduler for all 200 services.
- Sustainability: 6.7 small jobs a day instead of yearly emergency weekends.

## Referee

D01Failures checks that among many parts some failure is expected, which is why 2,433 rotations a year need retries, alarms and a working old password. Q01Units checks that a rate times a time gives the count, which gives the 6.7 a day. The rotation counts are proposed: sums.
