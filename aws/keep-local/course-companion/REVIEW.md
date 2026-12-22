# Review — Meridian on AWS course companion
*Reviewed September 26, 2026 · every file opened, every flagged claim checked against a primary source*

## How the review was done
1. **Structure** — each of the 31 HTML files scanned for placeholders, dead links, broken markup, missing sources/videos, stale text.
2. **Content** — prose extracted from every file (diagrams stripped) and read; every claim I had reason to doubt was re-checked with a fresh search against AWS's own announcements, docs, or official case studies.
3. **Diagrams** — labels inside each diagram read out and checked; four diagrams rendered as images and inspected visually.
4. **Consistency** — Meridian's numbers compared across files (fleet sizes, database engine, hit ratio, IOPS, traffic).

## What was wrong — by severity

### A. Factual errors (outdated or incorrect) — 10
| # | File | Was | Now | Verified against |
|---|---|---|---|---|
| 1 | Section 4 | gp3 caps at 16,000 IOPS, "know it cold"; io2 chosen because of that cap | gp3 goes to **80,000** (Sept 2025); io2 chosen for sub-ms latency + 99.999% durability; exam note explains old vs. new question banks | AWS What's New, Sep 26 2025 |
| 2 | Aurora | RDS supports 5 read replicas | RDS for MySQL/MariaDB/PostgreSQL: **15** since Oct 2022 (Oracle: 5) | AWS What's New, Oct 20 2022; RDS docs |
| 3 | Section 3 | AWS charges only for unattached Elastic IPs; "5 per account" | **Every** public IPv4 billed $0.005/hr since Feb 1 2024; quota is 5 **per Region** | AWS News Blog |
| 4 | IAM Fundamentals | Example group policy contained a `Principal` element | Removed — IAM rejects Principal in identity-based policies; text now explains why | IAM policy grammar |
| 5 | Purchasing | Spot Instances "bid" | No bidding since 2017; pay current Spot price, optional max | AWS Spot pricing model change |
| 6 | Storage Extras | Snow Family = Snowball, Snowcone | Snowcone discontinued Nov 2024; Snowmobile retired 2024; DataSync first | AWS Storage Blog; CNBC |
| 7 | Analytics | GE: "1.5 hours → 7 minutes, nearly 70%" | That pair was unverifiable **and** self-contradictory (90→7 min is ~92%). Now: ~70% faster, $500K/yr, 150 reports, 2023 migration, CMMC driver | Official AWS case study |
| 8 | DynamoDB | "126M req/s over the 66-hour event" | "66-hour" unsupported (2023 was 48h). Now the official trend: 105.2M (2022) → 126M → 146M → **151M (2025)** | AWS News Blog Prime Day recaps |
| 9 | Lambda | "recent Prime Day… 60M invocations… scaled to zero cost" | 60M was **2022** package planning; "zero cost" claim unsupported, removed; added 2024: 1.3 trillion invocations | AWS News Blog 2022, 2024 |
| 10 | NLB | "2017 — one AZ later than ALB"; NLB always preserves source IP | "a year after ALB"; preservation is on by default for instance targets, configurable | — |

### B. Architecture/design errors — 3
- **S3 lifecycle (worst finding):** the design used an age-based rule (90 days → Deep Archive). Lifecycle age counts from object *creation*, so it would have archived **live** product photos and broken product pages behind a 12-hour restore. Redesigned as a **tag-filtered** rule on delisted products, with Intelligent-Tiering noted for unpredictable live access. The numbers were also impossible ($276/month in Standard implied 12 TB of an 8 TB library). Corrected: $157.59 vs. $184.00/month — and the page now says plainly that at 8 TB the saving is ~$26/month, and why it still matters.
- **Security Groups diagram:** SSH was drawn going to the ALB (not possible); DB port was 5432 (PostgreSQL) while Meridian runs Aurora MySQL everywhere else; one edge said web→DB was both allowed and blocked. Rebuilt.
- **Database comparison diagram:** labeled "the same request" but showed three different requests. Relabeled as three access patterns with typical (not measured) latencies.

### C. Cross-file consistency — 1
- Purchasing said **30** Spot re-index workers; Sections 3, 4 and Containers all say **20**. Fixed; totals recomputed to $3.49/hr vs $5.70/hr (~39% saved, not the 42% previously claimed).

### D. Labeling honesty — 15 captions
Diagram captions called Meridian's **modeled** numbers "real" (latencies, hit ratio, instance counts, timings). That blurred the line between the fictional story and published sources — the line this project is built on. Every such caption now says *modeled* or *illustrative*; "real" is reserved for the blue sourced callouts.

### E. Visual defects — affected every generated diagram
- **Unreadable labels:** 436 diagram labels were dark gray (#2d3436) on the near-black panel (#111827), about 1.3:1 contrast. All 32 generated diagrams now sit on a light canvas.
- **Clipped labels:** the diagram engine sized canvases to icons, not labels, so long labels ran off the edges. All canvases widened.
- **Leaked filenames:** every diagram printed its internal filename (e.g. `sg_fixed`) as a caption. Removed from all 32.
- **Overlapping labels:** purchasing and monitoring diagrams rebuilt with wider spacing.

### F. Navigation / stale text — 5
Dead `href="#"` links (NLB, ASG); ALB footer still contained a meta-note from the planning phase; Purchasing footer said "already done from earlier"; IAM Fundamentals said "published 14 days ago"; an obsolete duplicate `section-03-ec2-saa-level-notes.md` was still in the package (removed).

## Added during the review
- **Real sources added to 9 files** from primary material verified in this pass: Section 3 (AWS IPv4 pricing post), Section 4 (gp3 announcement), RDS (15-replica announcement), Storage Extras (Snow device updates), Kinesis / SQS / ElastiCache (Prime Day 2025 recap), CloudFront (Prime Day 2024 recap), IAM Roles (Capital One breach analysis — the metadata-credential mechanism this page diagrams).
- **Section videos added to 5 files** where the already-verified video genuinely covers that topic (IAM Roles, Route 53 Routing Policies, Kinesis, DynamoDB, Serverless synthesis). Not added where the match would be loose.

## Still open after the first pass — *resolved in the follow-up below*
- **No mined real source (7 files):** Classic Architectures (a course synthesis page — may not need one), EC2 Instance Types, IAM MFA & Security Tools, Route 53 Fundamentals, Route 53 Routing Policies, S3 Fundamentals & Security, Security Groups.
- **No video (4 files):** Data & Analytics and Database Comparison (searched twice, nothing clean), EC2 Purchasing Options and IAM MFA (no dedicated search yet).
- **Not re-verified in this pass** (verified when first added, not re-checked today): Hyperplane 12.8 Tbps (re:Invent NET334), Ably's ~2M-connection NLB threshold, Babbel's Fargate deploy times, DoiT's 15% / $500K incident figures, Netflix polyglot persistence. **Lowest-authority source in the set:** the 12,000-interruption Spot study in Purchasing Options (third-party blog) — treat as directional.
- **Exam-currency caveat:** four topics changed after much prep material was written (gp3, RDS replicas, IPv4 pricing, Snow Family). The files now teach current AWS *and* flag how older questions frame it — worth confirming against the current SAA-C03 guide before the exam.
- `architecture-patterns-retention-deck.md` is a standalone reference from an earlier phase; it was not part of this review.

## Per-file status
| File | Real source | Video | Changes in this review |
|---|---|---|---|
| `section-03-ec2-saa-level.html` | yes | yes | FACT FIX: EIP quota is per Region; all public IPv4 billed since Feb 2024, not just idle EIPs; SOURCE ADDED: AWS News Blog on public IPv4 pricing; CAPTION: modeled numbers no longer labeled 'real' |
| `section-04-ec2-data-management.html` | yes | yes | FACT FIX: gp3 max IOPS is 80,000 since Sept 2025; REASONING FIX: io2 justified by latency/durability, not an IOPS cap that no longer exists; EXAM PATTERN rewritten for current limits + SOURCE ADDED |
| `topic-alb.html` | yes | yes | STALE META-NOTE replaced with navigation |
| `topic-asg.html` | yes | yes | DEAD LINKS fixed; CAPTION |
| `topic-aurora.html` | yes | yes | FACT FIX: RDS is also 15 replicas since Oct 2022, not 5 |
| `topic-classic-architectures.html` | **no** | yes | CAPTION |
| `topic-cloudfront-global-accelerator.html` | yes | yes | SOURCE ADDED; CAPTION |
| `topic-containers.html` | yes | yes | CAPTION |
| `topic-data-analytics.html` | yes | **no** | FACT FIX: removed unverifiable '1.5 hours -> 7 minutes' (also contradicted its own 70%); verified facts + link added; CAPTION |
| `topic-database-comparison.html` | yes | **no** | DIAGRAM FIX: was labeled 'same request' but showed three different requests; latencies now labeled typical |
| `topic-dynamodb.html` | yes | yes | FACT FIX: removed unsupported '66-hour event'; updated to official 2022-2025 figures + link; VIDEO ADDED |
| `topic-ec2-instance-types.html` | **no** | yes | No content errors found |
| `topic-ec2-purchasing-options.html` | yes | **no** | OUTDATED FIX: Spot bidding model; STALE FOOTER; CONSISTENCY FIX: 30 Spot workers -> 20 (matches Sections 3, 4, Containers); totals recomputed $3.49 vs $5.70/hr, ~39%; DIAGRAM rebuilt again: three labels overprinted each other |
| `topic-elasticache.html` | yes | yes | SOURCE ADDED; CAPTION |
| `topic-iam-fundamentals.html` | yes | yes | FACT FIX: removed Principal from an identity-based policy (invalid there); TEACHING FIX: explains why the example has no Principal; STALE TEXT: relative date removed |
| `topic-iam-mfa-security.html` | **no** | **no** | No content errors found |
| `topic-iam-roles.html` | yes | yes | SOURCE ADDED; VIDEO ADDED (section video, covers roles) |
| `topic-kinesis.html` | yes | yes | SOURCE ADDED; CAPTION; VIDEO ADDED (section video, covers Kinesis) |
| `topic-lambda-api-gateway.html` | yes | yes | FACT FIX: '60 million' was Prime Day 2022 (not 'recent') and 'scaled to zero cost' was unsupported; now dated and linked; CAPTION |
| `topic-machine-learning.html` | yes | yes | No content errors found |
| `topic-monitoring-auditing.html` | yes | yes | DIAGRAM rebuilt: two labels overlapped ('800msRule:') |
| `topic-nlb.html` | yes | yes | TYPO FIX: 'one AZ later' -> 'a year after'; PRECISION FIX: source-IP preservation depends on target type; DEAD LINKS fixed |
| `topic-rds.html` | yes | yes | SOURCE ADDED; CAPTION |
| `topic-route53-fundamentals.html` | **no** | yes | No content errors found |
| `topic-route53-routing-policies.html` | **no** | yes | VIDEO ADDED (section video, covers routing policies) |
| `topic-s3-fundamentals-security.html` | **no** | yes | No content errors found |
| `topic-s3-storage-classes.html` | yes | yes | DIAGRAM FIX: numbers were arithmetically impossible ($276 implied 12 TB of an 8 TB library); DESIGN FIX: age-based rule would have archived live product photos; now tag-filtered; SCENARIO REWRITE: honest savings math at 8 TB, growth over time; EXAM ROW ADDED: minimum storage durations |
| `topic-security-groups.html` | **no** | yes | DIAGRAM FIX: SSH now goes to web tier (can't SSH an ALB); DB port 3306 (Aurora MySQL) not 5432; removed contradictory 'web->db blocked' edge |
| `topic-serverless-architecture-synthesis.html` | yes | yes | VIDEO ADDED |
| `topic-sqs-sns-fanout.html` | yes | yes | SOURCE ADDED |
| `topic-storage-extras.html` | yes | yes | OUTDATED FIX: Snowcone discontinued, Snowmobile retired; EXAM ROW updated; SOURCE ADDED; CAPTION |

*Applies to every generated diagram as well: light canvas, widened canvas, filename caption removed.*


---

# Follow-up pass — same day
*Everything left open above was worked through. Result: 31/31 files with a verified real source, 30/31 with a video.*

## 1. Checked against the official SAA-C03 exam guide (2026 edition, from AWS's docs)
- **SAA-C03 is still the live exam.** One blog claims an "SAA-C04" launched in 2024; AWS's own documentation, the course (updated September 2026) and Tutorials Dojo all contradict it.
- **AWS Snow Family is still in scope** — the Storage Extras framing ("Snowball Edge on the exam, DataSync in practice") holds.
- **The guide lists no numeric limits** — gp3 IOPS, replica counts and IPv4 pricing can't be confirmed from it either way. The files now say so, and teach both current AWS and how older questions frame it.
- **New error found:** the guide puts **Amazon Personalize on its out-of-scope list**, and **Kendra** isn't on the in-scope list — yet the Machine Learning file taught both as exam answers. Fixed.
- **MFA for root users is an explicit exam skill** (Task 1.1) — now cited in the MFA file.

## 2. The seven missing sources — all added from primary material
| File | Source |
|---|---|
| EC2 Instance Types | AWS right-sizing whitepaper (per-family cost economics, up to 70% savings) |
| IAM MFA & Security | AWS What's New, June 2025 (root MFA enforced for all account types; >99% of password attacks blocked) + the 2024 Snowflake contrast |
| Route 53 Fundamentals | Amazon Builders' Library (Route 53 exists because CNAME can't work at the apex; shuffle sharding across 2,048 virtual name servers) |
| Route 53 Routing Policies | Well-Architected REL11-BP04 (weight changes are control-plane, us-east-1; failover should ride the data plane) — also fixed "weight 0 removes it **instantly**", which ignored TTL |
| S3 Fundamentals & Security | AWS What's New (Block Public Access + ACLs off by default since April 2023 — existing buckets unchanged) |
| Security Groups | Unit 42 honeypot study (80% of 320 exposed services compromised in 24h; SSH hit ~26×/day each) |
| Classic Architectures | AWS whitepaper *Web Application Hosting in the AWS Cloud* (May 2010 — same stack Meridian converged on) |

## 3. Videos
Added: Purchasing Options (Savings Plans vs RIs explainer), IAM MFA (2023 walkthrough, labeled as predating passkeys), Data & Analytics (Athena + Glue tutorial). **Database Comparison:** three searches found no strong video; it links AWS's official *Choosing an AWS database service* decision guide instead, labeled as a substitute.

## 4. Re-verifying the older sources — three of them were wrong in my files
| File | Finding | Fix |
|---|---|---|
| **ALB** | I'd written that 12.8 Tbps was the capacity of the infrastructure "underneath every ALB." The session attributes 12.8 Tbps to a single **EC2 instance's** Nitro networking, and describes Hyperplane as the layer under **NLB and Gateway Load Balancer**, not ALB. | Rewritten around a verified statement from NET311: the ELB team overprovisions every load balancer by at least one AZ (static stability). |
| **NLB** | I'd written connections were "broadly stable under ~1 million." Ably's post says drops of up to a third still happened below 1M, and **AWS advised ≤400,000 connections per NLB**. The post is from 2021. | Corrected, dated, and added the 500-targets-per-group hard limit they hit. Also fixed a line implying ALB runs on Hyperplane. |
| **Containers** | "25–30 min deploys → under 2 min" appears only in a secondary Medium post. | Replaced with Babbel's own account on AWS's Containers Blog (up to 25 minutes to add capacity during 2020's 2–3× surge; 10+ services moved to Fargate and Lambda). |
| Database comparison / Serverless | Netflix: "MySQL for billing" not in the source; Elasticsearch described as "managed" when Netflix runs it. | Rewritten to the 2017 InfoQ article by Netflix's database team; linked. |
| IAM Fundamentals | DoiT incident **confirmed word for word** (published Sept 10, 2026). | Labeled as vendor data (DoiT sells anomaly tooling). |
| Purchasing Options | The weakest source (a third-party "12,000 interruptions / 41% lost money" study) couldn't be traced to anything authoritative. | Replaced with AWS's own Spot data (historically <5% interruption frequency) — and added a gap it exposed: **AWS now recommends Savings Plans over Reserved Instances**, which the file barely covered. |

## What remained open after the follow-up — *resolved in the second follow-up below*
- **One video:** Database Comparison (substituted with AWS's official decision guide).
- **Dated sources, flagged in the text:** Ably (2021), Netflix (2017), right-sizing whitepaper (2020), web-hosting whitepaper (2010). They're used for durable lessons, not current limits.
- **Exam numbers:** the official guide can't confirm or refute specific limits. Worth a final check against a current practice-exam provider in the week before the exam.


---

# Second follow-up — same day
*Result: 31/31 files with a verified real source and a video.*

## 1. Database comparison video — found on the fourth search
Earlier searches used "RDS vs DynamoDB"-style queries and returned only blogs. Searching AWS's own framing — "purpose-built databases" — found the official session: **re:Invent 2019 leadership session, AWS purpose-built databases (DAT209-L)**, which teaches exactly this file's principle. Paired with re:Invent 2024 DAT201 (on AWS's video site) for the current lineup, and the official decision guide.

## 2. Dated sources — each now paired with a current one
| Old source | Current companion | What the newer source changed |
|---|---|---|
| Ably, NLB limits (2021) | AWS LCU Reservation launch + Networking Blog (Nov 2024) | **A correction in the ALB file.** It said "nobody sizes the ALB." Since Nov 2024 you can reserve minimum load-balancer capacity before a known surge; AWS says to consider it when traffic will more than double in under five minutes. Basecamp Days (30×) qualifies. |
| Netflix polyglot (2017) | Netflix TechBlog: Data Gateway (2024), distributed graph (2025) | Still polyglot, now behind a data-abstraction layer managing thousands of shards. And Netflix evaluated graph databases for a graph workload and chose its Key-Value layer instead — a nuance next to the exam's "graph → Neptune." |
| AWS right-sizing whitepaper (2020) | Well-Architected Cost Optimization pillar, COST06 (current) | Same principle, maintained: size from workload data, then correct continuously from metrics. |
| AWS web-hosting whitepaper (2010) | 2026 SAA-C03 exam guide | Kept deliberately as history; the 2026 guide still tests the same multi-tier/ALB/caching/read-replica pieces. |

## 3. Prep-material check (done now; repeat the week before the exam)
Paid practice-question banks aren't publicly visible, so this checks your **course slides (v48, June 14, 2026)** and **Digital Cloud Training's published cheat sheet** against current AWS.

| Topic | Current AWS | Your course (June 2026) | Practice provider | What to do |
|---|---|---|---|---|
| gp3 max IOPS | 80,000 (Sept 2025) | **16,000** | Digital Cloud Training: **16,000** | On the exam, if the only differentiator is ">16,000 IOPS," expect io1/io2 to be the intended answer. If latency, durability or >80,000 IOPS is stressed, io2 either way. In production: 80,000. |
| RDS read replicas | 15 (Oct 2022) | 15 ✓ | — | Aligned. |
| Snow Family | Snowcone and Snowmobile gone; Snowball Edge 210 TB | 210 TB ✓, but summary slides still list Snowcone/Snowmobile | — | Treat those mentions as history; still in exam scope. |
| Public IPv4 billing | All public IPv4 billed since Feb 2024 | Not covered | — | Learn from AWS directly; unlikely to be a precise exam number. |
| Personalize / Kendra | Personalize out of scope; Kendra not in scope | Both taught | — | Low exam priority. |

The gp3 rule is my inference from the prep material, not something AWS states — AWS doesn't publish which questions have been updated.
