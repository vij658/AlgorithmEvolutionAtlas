# AWS Career Plan: Fundamentals → System Design → AI

**The actual goal:** the ability to build and troubleshoot real systems on AWS. Certifications are resume-visible checkpoints along the way, not the end in themselves.

**Sequence:** AWS fundamentals + first cert → system design using AWS, deeper → AI using AWS + cert.

---

## Phase 1 — SAA-C03 — 30 of 30 course sections done — the companion is fully built

**Cert:** AWS Certified Solutions Architect – Associate (SAA-C03)
$150 · 130 minutes · 65 questions (50 scored) · pass at 720/1000, compensatory
Domains: Secure 30% · Resilient 26% · High-Performing 24% · Cost-Optimized 20%

**The method, settled:** one self-contained HTML file per topic — inline SVG diagrams (editable, real AWS icons), a numbers-driven Meridian story (problem → AWS component → outcome, never resetting — Meridian's scale and history compound section to section), a mined-and-explained real source where one exists, exam essentials. Built ahead of actual watching/labbing — this is a reference book, not a strictly-paced companion. Everything lives in `meridian-aws-course-companion.zip`.

**Last full review: September 26, 2026, plus a same-day follow-up — see `REVIEW.md`. Every file now has a verified real source and a video.** 10 factual errors corrected (several were AWS changes since the prep material was written: gp3 80,000 IOPS, RDS 15 replicas, public IPv4 billing, Snow Family), 3 design errors fixed (the S3 lifecycle rule would have archived live product photos), diagram labels made readable across all 32 generated diagrams, and modeled numbers no longer captioned as "real." `architecture-patterns-retention-deck.md` remains in the package as a standalone reference from an earlier phase.

### Status by section

| # | Section | Content | Video |
|---|---|---|---|
| 1 | IAM & AWS CLI | ✅ 3 topics | ✅ |
| 2 | EC2 Fundamentals | ✅ 3 topics | ✅ |
| 3 | EC2 SAA Level | ✅ | ✅ |
| 4 | EC2 Data Management | ✅ | ✅ |
| 5 | HA & Scalability (ALB/NLB/ASG) | ✅ 3 topics | ✅ all 3 |
| 6 | RDS, Aurora & ElastiCache | ✅ 3 topics — **Aurora diagram enriched** (all 6 storage copies, readers, DR replica) | ✅ |
| 7 | Route 53 | ✅ 2 topics | ✅ |
| 8 | Classic Architecture Discussions | ✅ | ✅ |
| 9 | Amazon S3 | ✅ 2 topics | ✅ both — storage classes + security |
| 10 | S3 Advanced | folded into 9 | — |
| 11 | S3 Security | folded into 9 (CORS, presigned URLs, Object Lambda not separately covered) | — |
| 12 | CloudFront & Global Accelerator | ✅ | ✅ |
| 13 | Storage Extras | ✅ | ✅ |
| 14 | Messaging & Integration | ✅ 2 topics | ✅ |
| 15 | Containers | ✅ | ✅ |
| 16 | Serverless (Lambda/DynamoDB) | ✅ 2 topics | ✅ |
| 17 | Serverless Architecture Discussions | ✅ | n/a — course-internal synthesis |
| 18 | Databases in AWS | ✅ | ✅ (re:Invent purpose-built databases session) |
| 19 | Data & Analytics | ✅ | ✅ |
| 20 | Machine Learning | ✅ enriched diagram + real source (Amazon Shopping, ZOZO) | ✅ 2 videos |
| 21 | Monitoring & Auditing | ✅ enriched diagram + real source (Capital One breach analysis, ACM) | ✅ |
| 22 | IAM Advanced | ✅ 2 topics — Organizations/SCPs/Control Tower; policy evaluation/Identity Center (sources: Datadog 2025, AWS RCP launch) | ✅ |
| 23 | AWS Security & Encryption | ✅ 3 topics — KMS/CloudHSM/S3 encryption; Parameter Store/Secrets Manager/ACM; WAF/Shield/GuardDuty/Inspector/Macie (sources: Codefinger + AWS SSE-C default change, GitGuardian 2026, AWS Rapid Reset report) | ✅ |
| 24 | VPC & Networking (38 lectures, the big one) | ✅ 6 of 6 topics — VPC fundamentals/NAT; SGs vs NACLs/Flow Logs; VPC endpoints/PrivateLink (source: AWS Knowledge Center + VPC pricing); peering vs Transit Gateway (source: AWS multi-VPC whitepaper); Site-to-Site VPN/Direct Connect/DX Gateway + Client VPN gap-fill (source: TBC Bank case study); closing topic — networking costs/Traffic Mirroring/IPv6/Egress-only IGW/Network Firewall (source: AWS's own Network Firewall case study, 250B+ daily connections) | ✅ all 6 / read-or-listen substitutes where no strong video exists |
| 25 | Disaster Recovery & Migration | ✅ 4 of 4 topics — DR strategies + Elastic Disaster Recovery (source: RS2 Smart Processing case study); DMS/SCT/RDS&rarr;Aurora migration paths (source: Samsung case study, 1.1B users); on-premises strategies + AWS Backup (source: CalvertHealth case study, 97% RTO improvement); MGN + data-transfer math + VMware Cloud on AWS (source: Shutterfly case study) | ✅ all 4, all official AWS/re:Invent |
| 26 | More Solution Architectures | ✅ 2 of 2 topics — event processing/caching/blocking-an-IP synthesis (source: Instacart edge services case study, 90% cost cut); HPC on AWS + single-EC2-instance high availability (source: Western Digital, 20 days→8hrs at 1M vCPUs) | ✅ both, official AWS re:Invent |
| 27 | Other Services (15 lectures, second-biggest) | ✅ 4 of 4 topics — CloudFormation + Systems Manager (source: Rivian, CloudFormation-driven 3-week PoC); Cost Explorer + Cost Anomaly Detection + Instance Scheduler (source: Alert Logic, 28% spend cut); SES + Pinpoint + AppFlow + Amplify (source: Netflix's own SES case study, 99% inbox placement); Outposts + Batch (source: British American Tobacco, 45% cost cut) | ✅ all 4, official AWS re:Invent |
| 28 | WhitePapers & Architectures | ✅ 1 of 1 topic — Well-Architected Framework's 6 pillars, Well-Architected Tool, Trusted Advisor (source: RMS Cloud case study, 8-hour outage → zero downtime, response time 5–6min→15–20sec) | ✅ AWS re:Invent 2023, AWS TV |
| 29 | Exam Preparation | ✅ 1 of 1 topic — study strategy, exam-day logistics (verified live against AWS's own certification page, not just carried over from prep material), certification tiers &amp; the 7 role-based paths past this exam | n/a — closing reference page, no video; logistics independently re-verified against AWS's live pages instead |

**All 30 sections built, as of September 26, 2026.** What used to be three tracked gaps is now one settled record:
1. **Every section, 1–30, has an enriched diagram (or, for Section 29's exam-logistics content, deliberately none — a table-and-callout reference page fits that content better than forcing an AWS-architecture diagram onto it), a mined-and-verified real source, and a verified video** — with two honest, on-the-record exceptions rather than a forced weak match: Section 24's NACL/SG/Flow Logs topic (a fourth good-faith video search still found nothing covering all three sub-topics at real depth) and Section 29 itself (logistics content, not a service topic — verified against AWS's live certification pages instead of a video).
2. **Full individual review pass completed (Sept 26 2026):** every file that existed at the time was checked file-by-file for a real source and a video before the final push through Sections 26–29. Found and fixed two real gaps along the way: `topic-alb.html` had a video that was only linked inside a callout, not surfaced in the footer like every other page; `topic-peering-transit-gateway.html`'s "Listen instead of watch" was upgraded to a real "Watch" link after confirming AWS Bites also publishes to YouTube, not just as a podcast. Also caught this plan doc understating two older sections (18, 19) that already had videos — corrected.
3. **Diagram enrichment: every diagram-bearing file, Sections 1–28, shows a real outcome, a real number, or a real failure mode** instead of just the mechanism — cold-start milliseconds, hot-partition throttling, a DR replica most files didn't have before, an AWS-published 250-billion-connection firewall migration, a warm-standby failover, a 1-million-vCPU HPC run, a factory floor running at 1–3ms latency.

**Done when:** all 30 sections built ✅, videos verified where a good one exists ✅, every diagram enriched to this same standard ✅, domain-weighted practice questions land consistently at 80%+ (not started), exam scheduled and passed (not started). The building phase is finished — what's left is entirely on Sankar's side: work practice questions, and book the exam.

---

## Phase 2 — System Design Using AWS, Deeper

Open question, unresolved on purpose until Phase 1 is further along: PixelPost (hands-on, one running app, numbered parts, 14 architecture patterns already catalogued) and *System Design Through AWS* (conceptual, 13 chapters, real sourced case studies — Dynamo, Aurora, Netflix, Capital One, Stripe, Fetch Rewards) are two separate, both-real bodies of work. Whether this phase runs them in parallel, sequences one after the other, or has one feed the other is a call for when we get here.

---

## Phase 3 — AI Using AWS + Cert

**Cert:** AWS Certified AI Practitioner (AIF-C01) — $100 · 90 min · 65 questions · pass at 700/1000 · ~52% generative-AI content. The six-step fast-track plan for this is already built and unchanged — just waiting its turn behind Phase 1. *System Design Through AWS* Volume 2 (page 16+: responsible AI, Bedrock Guardrails) lines up directly with this phase.

---

## Working across sessions

Claude Pro resets on a rolling 5-hour window, plus a separate weekly cap. Hit the wall, wait, come back — normal usage, not a workaround. Stay in this same thread when possible (context just pauses, doesn't reset); keep the zip handy to re-upload if a fresh thread is ever needed.

---

## Week-before-exam check (standing item)
Exam-prep material lags AWS. Re-check these against current AWS docs, your course's latest slides, and a practice-exam provider the week before booking:
- **gp3 max IOPS** — AWS 80,000; course and Digital Cloud Training still 16,000 (as of Sept 2026). Rule in `section-04`.
- **RDS read replicas** — 15; course aligned.
- **Snow Family** — Snowcone/Snowmobile retired; still in exam scope.
- **Public IPv4 billing** — not in the course; learn from AWS.
- **SAA-C03 still current?** — confirmed as of Sept 26, 2026, directly against `docs.aws.amazon.com` and `aws.amazon.com/certification`: fee $150, 130 minutes, 65 questions (50 scored/15 unscored), pass at 720/1000 compensatory, domains exactly Secure 30% / Resilient 26% / High-Performing 24% / Cost-Optimized 20% — matches this plan's header and Section 29's page. Still worth a fresh check right before booking, since this can change between now and then.

## Next concrete action

Building is done — all 30 sections are in the zip. What's left is outside this companion's scope to do *for* Sankar: work through domain-weighted practice questions (heaviest on Secure 30% and Resilient 26%, per the domain weights at the top of this plan) until they land consistently at 80%+, do the Week-before-exam check below once a booking date is set, then register and sit SAA-C03. Once it's passed, this plan's own next line is Phase 2 — deciding how PixelPost and *System Design Through AWS* fit together.
