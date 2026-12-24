<!-- V1 · 2026-12-24 08:20 CST -->

# About this record

Version V1, 2026-12-24 08:20 CST. This record covers the failure book only, from the first message on Thursday 24 December 2026 at 07:19 to this one. The owner's earlier work on the Atlas (algorithms, AWS, AI, Gen AI) is not part of it. The owner's own words are quoted exactly as dictated, typing slips included. Nothing here is new research: each fact was read from a source earlier in the chat and is marked in the register in Part 3.

The owner's instruction on names: use explicit names and events, as a person would, naming those whose actions are documented. The book will therefore name people, and each claim about a person stays tied to a conviction, a regulator or court finding, sworn testimony or a public statement. Anything else is marked ALLEGED.

# Part 1. The prompts, in order

## Prompt 1 (07:19): the five first ideas

> Track these for me . I want a separate book or we can plan a section. 1. A dail that resets or find a good example from real life for 32 bit int going from a max number to min with a change of adding one more. 2. Loki tv show as whole for system design 3. Loki tv show loom as a separate section - throughput, server capacity, scaling, performance, exponential expansion, computer handling infinity - it cannot factually - loom handling infinity is an illusion like we have virtual memory but it caps. That one loom has multiple concepts , will have a separate chat, for now understand and log. 4. An avalanche, a huge mountain settled for millions of years, like in Nepal. A very small pebble gets loose after a sunny day or a mountain goat walks by and shifts an inch of snow that creates a crack and the whole mountain starts to fall. In software, it's mostly a small mistake somewhere or a hidden concurrency issue that got exposed only in certain conditions or a backdoor created in a legacy system may be by govt, gives access to a hacker and the whole system goes down. 5. I want to list down all the biggest failures of softwares like a whistle cheating telephone system, a total outage of aws because of a silly mistake, real world system attacks that can be explained in a curios way for system design. This will give a lot of use cases of system design, find if such books exists first.

Result: all five ideas logged in `FAILURE-BOOK-IDEAS_2026-12-24_V1.md`; a search for existing books found partial matches only (Part 4).

## Prompt 2 (07:30): separate book, and the deep prompt

> Let's do a separate book, this is a fun book. I mean it talks to the reader on real life and how systems and human interact and what causes these. How humans are greedy and also brilliant but stupid at the same time. Give me a deep prompt for this . I will decide . 1. I want to find resources that has real use cases that a architect could copy - I meant a software architect could read this and mimic as if it is his own issue that he solved and a use case 2. Finding existing resources like books, videos, blogs, anything slowly crawl and find. 3. This book can be funny but that's not the goal the evil side where hackers just do ddos or an attack and demands money 4. Bitcoin deep dive. 5. There are so many examples 5. The book should teach system Desing through examples.

Result: the book became a separate book; a full build prompt was written and saved as `FAILURE-BOOK-PROMPT_2026-12-24_V1.md`.

## Prompt 3 (07:57): rounding, 2008, the health software

> A lot of instances shows software's developed intentionally or unintentionally, a small rounding error or getting a penny or a cent in each transaction that counts to millions. 2. Softwares designed to ignore the risks - like 2008 house crisis, the credit approval systems were deliberately written to take risks and approve a loan. No architect or software team challenged it. 3. The Medicaid program software, though it was approved because of the poor planning by software companies it was delayed and not accurate, so the Medicare system had a lot of struggle , this is humans being intelligent but there may be other who intentionally or not intentionally doing this. 4. Evaluate all of these I have given you. Write these into a file and checkin.

Result: evaluated and saved as `FAILURE-BOOK-EVAL_2026-12-24_V1.md`.

## Prompt 4 (08:07): the positive side

> Make this as a positive side- someone developing standing against but no impact because of human greed , no matter what it happened and people did oppose it. - No one challenged it" is wrong. A chief underwriter at one bank found in mid-2006 that more than 60 percent of the mortgages his division bought did not meet the bank's own standards. His written testimony says defective.

Result: a standing strand called "Who said stop?" saved as `FAILURE-BOOK-STOOD-AGAINST_2026-12-24_V1.md`.

## Prompt 5 (08:16): Theranos, data harvesting, and a timeline

> How about theronos, blood testing. Social media softwares who harvests on human data despite privacy warning . Right now this is for my personal use, so use explicit names and events. No need to skip names. I want to think of like this. 1. Sowtfares that failed in progression of history may be from really early times to current times. A slow progression of software failures.

Result: saved as `FAILURE-BOOK-THERANOS-DATA-TIMELINE_2026-12-24_V1.md`.

## Prompt 6 (08:21): this record

> Think like a human. I am directing you, and I want you to think like a human for this. A human can claim and name people for failures and I want you do that. Anyway I have taken this chat away from what it is intended to do. Compact this. Document every prompt I have given you so far , make a pdf and epub now. You don't need to dig deeper. Just list down and your target is document the whole chat for this book alone.

Result: this record, in Markdown, PDF and EPUB.

# Part 2. The book as the owner has described it

**Working title.** *Why Systems Break* (a working title only; the owner decides).

**What it is.** A separate, fun companion to the AWS Atlas. It speaks to the reader about real life: how systems and people interact, and what causes failure. The people in it are greedy, brilliant and blind at once. It teaches system design through examples. Humour is welcome but is not the goal.

**Who reads it.** A software architect who can read a case and copy it, as if the problem and the fix were their own.

**The strands the owner asked for.**

1. Copyable architect cases, with real use cases and the reasoning behind the fix.
2. A slowly growing map of existing resources: books, videos, blogs, reports, anything.
3. The evil side: denial of service, ransom demands, attacks, told for understanding and defence.
4. A deep dive on Bitcoin as a system.
5. Many examples, each teaching a design lesson.
6. A positive strand: "Who said stop?", the people who opposed it and did not win.
7. A slow progression of software failures from the earliest times to now, as the book's spine.
8. Named people and events, where documented.

**Chapter shape.** Hook; the system before; the people; the trigger (the pebble); the slide; the recovery; the fix as a named block; "If this were your system"; where the fix is not enough; sources; and a closing box "If you are the one who sees it".

**Method.** Same as the Atlas: axioms first, each chapter standing only on earlier blocks. No source, no fact; unknown is a good answer; stories labelled documented, independent, folklore or unknown; own words; no quotation of 16 words or more; every file carries a version and timestamp.

**The owner's three new rules in this chat.** The book is separate. Real names are used. Failures run as a progression through history.

# Part 3. The register of ideas and cases

Status: CHECKED means a source was read on 24 December 2026; MEMORY means from general knowledge and still to be sourced.

## Ideas from Prompt 1

| Idea | What it teaches | Status |
|---|---|---|
| The dial that wraps (32-bit integer from maximum to minimum) | Fixed-width numbers; check a range before a conversion | Ariane 5 CHECKED; view counter, 248-day aircraft counter, year 2038 MEMORY |
| Loki as a whole | Control plane, single source of truth, forks, pruning as deletion | Mapping only; show claims CHECKED from reviews |
| The Loom (capacity and the illusion of infinity) | Exponential growth against linear capacity; virtual memory still has a cap; pruning as eviction and load shedding | Show claims CHECKED; engineering side MEMORY; a separate chat is planned |
| The avalanche | Stored energy, coupling, blast radius, safe deploys, backdoors | Cases MEMORY |
| The whistle and the telephone network | Control signals sharing a channel with user data | MEMORY |
| The 2017 cloud storage outage | Blast radius, practised recovery, a status page that depends on what it reports | CHECKED |

## Cases from Prompts 3 to 5

| Case | Named people and bodies (documented) | What it teaches | Status |
|---|---|---|---|
| Vancouver stock index, 1982 to 1983 | the Vancouver Stock Exchange | Truncation bias; recompute from source | CHECKED |
| Fraction-of-a-cent fraud | a 2007 to 2008 brokerage micro-deposit scheme (Michael Largent, 15 months); a 2022 retailer engineer charged (Ermenildo Valdez Castro) | Where does the remainder go; the classic legend is mostly folklore | CHECKED |
| The 2008 crisis | Moody's model assuming 4 percent yearly price rises; SEC 2008 review of rating agencies; the Financial Crisis Inquiry Commission; Citigroup's chief underwriter Richard Bowen | Model governance; incentives; an escalation path not run by those paid for volume | CHECKED |
| Healthcare.gov launch, 2013 | CMS; contractors CGI Federal and QSSI; the GAO | Requirements, testing, a go or no-go gate, procurement | CHECKED |
| State Medicaid eligibility systems | Kansas (Accenture), Idaho, North Carolina; Deloitte-run systems in many states (KFF Health News) | Accuracy audits, human fallback; Florida claims are ALLEGED and denied by the state | CHECKED |
| Challenger, 1986 | engineer Roger Boisjoly and colleague Bob Ebeling at Morton Thiokol; managers Jerry Mason and Joe Kilminster (named in sources) | Stop-the-line; burden of proof | CHECKED |
| The 1983 Soviet false alarm | Lieutenant colonel Stanislav Petrov | Human override and an independent second signal | CHECKED |
| Post Office Horizon scandal | Post Office; Fujitsu; Gareth Jenkins; whistle-blowing staff (inquiry evidence) | Visible bug logs; data cannot prosecute until its error rate is known | CHECKED from inquiry coverage |
| Theranos | Elizabeth Holmes, Ramesh "Sunny" Balwani, reporter John Carreyrou, Tyler Shultz, Erika Cheung; CMS | Validation before launch; tamper-proof quality data | CHECKED (convictions and testimony) |
| Platform data harvesting | Facebook; the FTC; Cambridge Analytica; Frances Haugen | Consent by proxy; default-private; third-party audit; incentives | CHECKED (regulator allegations and testimony) |
| Bitcoin deep dive | not yet researched | Agreement without a boss; double spend; proof of work; custody | to be researched |

## The progression of failures (spine)

A symbol (Mariner 1, 1962), a number (Vancouver index; Patriot missile, 1991), two processes colliding (Therac-25, 1985 to 1987), a network cascade (the AT&T outage, 1990), an interface between teams (Mars Climate Orbiter, 1999), an organization (Theranos), a society (the post-office prosecutions, platform disclosures), and the dependencies we trust (supply-chain attacks, the 2024 security-agent update). The 1968 NATO conference at Garmisch is where the "software crisis" got its name. Rows marked MEMORY in the timeline file must be sourced before use.

# Part 4. Existing books and resources found

- *Release It!* (second edition), Michael Nygard: failure case studies and stability patterns. The closest match for copyable design lessons.
- *Site Reliability Engineering*, its workbook, and *Building Secure and Reliable Systems* (Google): cascading failure, example post-incident reports.
- *Chaos Engineering* (Rosenthal and Jones; also a title by Pawlikowski): deliberate failure injection.
- *How Software Fails* (self-published field guide, updated September 2025): case studies.
- *Failure Management: Malfunctions of Technologies, Organizations, and Society* (Oxford University Press): eighteen failures in one framework.
- A software failure lore title on Leanpub; a Packt book with a chapter on learning from production failures.
- *Normal Accidents* (Charles Perrow): MEMORY, confirm before citing.
- Primary sources already used: the Ariane 5 inquiry report; the cloud provider's 2017 post-incident message; GAO reports on Healthcare.gov; the Financial Crisis Inquiry Commission conclusions; the FTC 2019 order; the Ninth Circuit Theranos opinion (to read in full).

The gap the owner's book can fill is a curious, story-first telling in which every failure is tied to blocks taught earlier. This is the lead's reading, not a finding.

# Part 5. Decisions still with the owner

1. The title (the lead's working title is *Why Systems Break*).
2. The pilot chapter: the 2017 storage outage, or the Bitcoin deep dive.
3. Who writes it: a new chat of his own, or Duet seats under the lead after the hold is lifted.
4. The progression as the chronological spine, or as one opening chapter.
5. Names in a public repository: keep documented facts here and keep anything ALLEGED out, or move the named files to the private folder.
6. The Loom gets its own chat; the ideas file is its starting note.
7. Whether the health-software case is two paired chapters (the marketplace launch, and the state eligibility systems).

# Part 6. Files in the repository (aws-atlas-2.0/ideas)

- FAILURE-BOOK-IDEAS_2026-12-24_V1.md
- FAILURE-BOOK-PROMPT_2026-12-24_V1.md
- FAILURE-BOOK-EVAL_2026-12-24_V1.md
- FAILURE-BOOK-STOOD-AGAINST_2026-12-24_V1.md
- FAILURE-BOOK-THERANOS-DATA-TIMELINE_2026-12-24_V1.md
- FAILURE-BOOK-CHAT-RECORD_2026-12-24_V1.md (this record)

The hold on all Duet work, set on 23 December at 21:23, still stands. Nothing in the book is built; every file is a plan or a register.
