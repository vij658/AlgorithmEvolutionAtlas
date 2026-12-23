<!-- V2 · 2026-12-23 09:05 CST -->
# DS-076 · Expired certificate between services

## The ask

A certificate trusted by 300 internal services expired overnight and every call between them failed. Design how certificates are issued, renewed and watched so this cannot happen again. The figures are invented and each is worked out.

- 300 services that call each other: up to 300 × 299 = 89,700 caller and callee pairs, all broken by one certificate.
- Certificates of 90 days, renewed with 30 days left: each renewed every 60 days.
- Renewals a year: 300 × 365 / 90 = 1,217 at the full lifetime, 300 × 365 / 60 = 1,825 at the renewal point, about 5 a day.
- One expired certificate may break one service, never all 300.

proposed: renewals a year = 300 × 365 / 60 = 1825, about 5 a day.

## Version 1: one machine

One certificate, made by hand two years ago, sits on every service and is the thing they all trust. Its expiry date was written in one person's calendar. When the date passed, 89,700 pairs failed together, and the fix was a person copying a new certificate onto 300 services in the middle of the night.

## Then, one pressure at a time

### Step 1 · A certificate per service

**Pressure.** One shared certificate is one failure for 300 services.
**Block.** B-identity-permission: every service proves who it is with its own certificate, and each call names a who, an action and a resource, so a callee can decide per caller.
**Cost.** 300 certificates to issue instead of one, which is only possible if issuing is automatic.
**Next.** Something trusted must issue them, and its key must be safe.

### Step 2 · A private authority with a guarded key

**Pressure.** The authority's key signs every certificate; if it leaks or is lost, every service is affected.
**Block.** B-encryption-keys: the authority's key lives in a key service and never leaves it; each service's private key is made on the service and never copied.
**Cost.** The authority itself becomes something that can expire and must be renewed, years ahead, by Step 4's two-phase change.
**Next.** Certificates must be renewed without anyone remembering.

### Step 3 · Renew on a timetable

**Pressure.** About 5 renewals a day, every day, will not be done reliably by people.
**Block.** B-delayed-work: each certificate's renewal date, 30 days before expiry, is stored as data; a scheduler hands due renewals to a queue and a worker renews them.
**Cost.** A renewal can run twice or late, so it must be safe to repeat; a renewal that fails is retried daily for 30 days before the old certificate ends.
**Next.** A new certificate must reach the running service.

### Step 4 · Roll out like any change

**Pressure.** A new authority or a new trust list pushed to 300 services at once repeats the original outage.
**Block.** B-safe-deploy: a new trust anchor, the authority's own certificate that every service is told to trust, ships in two steps, first trusted beside the old one, then used; services pick up new certificates one zone at a time.
**Cost.** For weeks both anchors are trusted, which widens trust a little; the old one is removed on a fixed date.
**Next.** Something must notice before 30 days become zero.

### Step 5 · Watch expiry and failure

**Pressure.** The original outage gave no warning; the first sign was every call failing.
**Block.** B-alarm: page when any certificate in use has fewer than 14 days left, and on the symptom itself, a rise in failed handshakes between services, the opening exchange in which two services check each other's certificates.
**Cost.** The inventory of certificates in use must be complete, or the alarm misses the one that matters.
**Next.** The setup must not drift back to hand-made certificates.

### Step 6 · Everything in reviewed files

**Pressure.** A certificate made by hand during an incident is the next one to expire unseen.
**Block.** B-infra-as-code: the authority, the list of services, their lifetimes and trust settings are written in files that are reviewed; nothing is issued outside them.
**Cost.** A slower path for urgent changes, which must still go through the file.
**Next.** Nothing more of our own: no data placement, ordering or Region failover is involved.

## The finished picture

| requirement | block | AWS pointer |
|---|---|---|
| a certificate per service | B-identity-permission | AWS Private Certificate Authority |
| the authority's key guarded | B-encryption-keys | AWS KMS |
| renewals on a timetable | B-delayed-work | EventBridge Scheduler |
| new trust rolled out safely | B-safe-deploy | CodeDeploy |
| expiry and handshake alarms | B-alarm | CloudWatch alarms |
| no hand-made certificates | B-infra-as-code | CloudFormation |

If one renewal fails every day for 30 days, the expiry alarm has paged at 14 days, and at worst one service's certificate ends, breaking that service's calls only.

## Alternatives not taken

- Ten-year certificates: no renewals for a decade, but the outage comes back, larger, when everyone has forgotten. It wins never.
- Plain network rules with no certificates: nothing to expire, but nothing proves who is calling. It wins for traffic that is truly anonymous.

## The six lenses, one line each

- Operational excellence: renewals are logged with their dates, and a monthly report lists the next 30 days of expiries.
- Security: per-service certificates and a guarded authority key limit what one leak can do.
- Reliability: one expiry harms one service, not 89,700 pairs.
- Performance efficiency: handshakes reuse connections, so certificates add little to each call.
- Cost optimization: renewal is automatic, so no on-call hours are spent on it.
- Sustainability: about 5 small jobs a day instead of a fleet-wide emergency.

## Referee

Q05Q06Availability checks that a shared cause caps what any number of copies gives, which is exactly what one shared certificate was. D01Failures checks that among n parts some failure is likely, which is why 1,825 renewals a year need automatic retries and alarms. The renewal counts are proposed: sums.
