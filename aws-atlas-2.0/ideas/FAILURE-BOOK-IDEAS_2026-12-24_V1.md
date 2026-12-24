<!-- V1 · 2026-12-24 07:18 CST -->
# Failure book: the owner's five ideas, logged (not built)

Logged on the owner's order of Thu 2026-12-24 07:19. Nothing here is a page yet. The owner is reviewing this week; no Duet seat is started on any of it. Status marks: CHECKED means a source was read on 2026-12-24; MEMORY means the lead wrote it from general knowledge and a source must be read before it becomes a Fact.

## The shape the owner asked for

A separate companion book (working title: *Why Systems Break*) next to the AWS Atlas, or a section inside it. The decision is open and the lead's lean is a separate book with a thin pointer from the AWS Atlas, because the failure stories are told as narrative and the blocks they teach already live in the Atlas. Same method: each story stands on blocks that are taught earlier, and the story shows what happens when one of them is missing.

## Idea 1: the dial that wraps (32-bit integer going from the largest value to the smallest)

The owner wants either a dial that resets, or a real-life case of a 32-bit signed integer going from its maximum to its minimum when one more is added.

- The picture: a car odometer or a mechanical counter that rolls from all nines back to all zeros. For a signed 32-bit number the maximum is 2,147,483,647 and one more lands on the minimum, minus 2,147,483,648.
- Real cases to check, all MEMORY: a video view counter on a very popular music video that outgrew a 32-bit field in 2014; an aircraft generator-control unit that had to be power-cycled after about 248 days because a counter of hundredths of a second overflowed (a safety directive followed in 2015); the year-2038 date limit of 32-bit seconds; the kill screen of an old arcade game at level 256 (8-bit); the Patriot missile clock drift in 1991 (not an overflow, a rounding drift; keep it for the "numbers are approximations" axiom).
- Already in the book's spine: the Ariane 5 first flight, 4 June 1996 (CHECKED: a 64-bit floating value for horizontal bias was forced into a 16-bit signed integer; the conversion was not protected; the inertial system shut down; the launcher broke up about 40 seconds after the start of the flight sequence; the code came from Ariane 4 where the value could not get that large). It teaches that a value fitted in one design and not in the next.
- Teaches: the axiom on fixed width numbers, and the block on checking a range before a conversion.

## Idea 2: the Loki television series as a whole, for system design

The idea is to map the show to design vocabulary, one idea per element. These are the lead's first mappings, to be argued with the owner, and are not facts.

- The TVA as a control plane that enforces one policy over everything.
- The Sacred Timeline as the single source of truth; branches as forks that diverge from it; a variant as a replica that no longer agrees.
- Pruning as deletion and garbage collection; a pruned branch is data removed to keep the system within capacity.
- The Time Keepers as a hidden configuration nobody reads; the handbook as a runbook; a reset charge as a rollback.
- Free will against enforced consistency: strong consistency is cheap to reason about and costly to scale.
- Season 1 ends with the single source of truth removed; season 2 is the failure that follows (see idea 3).

## Idea 3: the Loom, as its own section (throughput, capacity, scaling, exponential growth, infinity)

The owner will give this a separate chat. For now the ideas are only logged.

- CHECKED from reviews of season 2 (several outlets agree): the Temporal Loom refines raw time into a timeline; once the single timeline was no longer protected, branches grew without bound; pruning had been the safety valve that kept the Loom within capacity; adding capacity did not fix it, because the growth outran any size; the Loom failed. Treat these as the fiction's own claims, not engineering fact.
- Design ideas to develop, MEMORY: a new decision doubles the branches, so growth is exponential while any machine grows in steps; throughput against the queue at the entrance of the Loom is a bottleneck and a backpressure story; scaling up against scaling out; admission control, load shedding and time-to-live as the real-world versions of pruning.
- The owner's central point: a computer cannot handle infinity. Anything that looks unbounded is an illusion with a cap behind it. Virtual memory is the model: a process sees a huge private address space, but it is bounded by the address width (48 bits of address in common machines, so a few hundred terabytes), by the physical memory plus swap, and by the operating system's limits, and overcommit only postpones the day it fails. Other examples to check: a queue that is "unlimited" until memory ends; an autoscaling group with a hard account quota; a "serverless" function that still has a concurrency ceiling.
- Likely chapters: what is capacity; growth rates (linear, exponential); the illusion of infinity; the entrance queue; pruning as a design (eviction, expiry, shedding); what happens when the safety valve is removed.

## Idea 4: the avalanche (a small trigger, a huge settled system, a total collapse)

The picture the owner gave: a mountain at rest for millions of years, a small pebble loosens after a sunny day or a goat shifts an inch of snow, a crack runs, and the whole slope goes. In software the pebble is a small mistake, a concurrency fault that only appears under one rare timing, or a backdoor in an old system that lets an attacker in so that everything goes down.

- Stored-energy idea: the mountain was already loaded; the trigger only picks the moment. The matching design ideas are slack, load, coupling and blast radius.
- Cases to check, MEMORY: a race between two operators of a medical radiation machine (Therac-25, 1980s); a one-line regular expression that took a global edge network down in 2019; the 2012 leap second that hung many servers; an old network-device backdoor found in 2015 in firewall firmware; lawful-intercept systems in telephone networks abused by attackers (reported in 2024) as a case of a government-required access point becoming the way in.
- Teaches: coupling, blast radius, cells and bulkheads, circuit breakers, safe deploys, and the idea that a mandated backdoor cannot tell who walks through it.

## Idea 5: a list of the biggest software failures, told with curiosity

The owner wants every large failure collected, with real attacks, told so a reader wants to read on and learns a design lesson. Examples named by the owner: the telephone system that was fooled by a whistle; the AWS outage caused by a small mistake.

- The whistle: in the early telephone network the switching signals travelled in the same channel as the voice, and a tone of 2,600 hertz told the switch that a line was free; a toy whistle in a cereal box that produced that tone let people place free calls (the "phone phreaks"; the best known is John Draper). MEMORY; to be sourced. Lesson: control signals must not share a channel with user data (in-band against out-of-band signalling).
- The AWS storage outage of 28 February 2017 (CHECKED against the provider's own post-incident message and press): during a debugging task on the billing subsystem, one command was typed with a wrong input and removed far more servers than intended; two core subsystems of the storage service in one region were affected; restarting them took long because they had not been restarted for years and had grown; the status dashboard also depended on the same service, so the provider could not update its own status for a while; the service was restored in about four and a half hours. Lessons: blast radius, a tool that refuses to go below a minimum capacity, recovery that is practised, and no monitoring that depends on the thing being watched.
- Candidates, all MEMORY until sourced: the 1990 long-distance telephone switch crash; the Therac-25; the Morris worm of 1988; Y2K; the Mars Climate Orbiter units mix-up; Knight Capital's 2012 trading failure; a 2012 cloud leap-day outage; the 2016 Mirai botnet against a DNS provider; Heartbleed in 2014; the 2017 database deletion at a code-hosting company; Equifax 2017; the 2020 SolarWinds supply-chain attack; the 2021 social network outage from a routing withdrawal; Log4Shell in 2021; the 2024 faulty security-agent update that crashed millions of Windows machines; Healthcare.gov at launch in 2013.
- Form of each entry: the hook in one line; what happened in plain steps; the blocks it stands on; the one design lesson; a source row.

## Do such books exist? (searched 2026-12-24)

Yes, in parts. None found that combines a story-first telling with a dependency order from first principles.

- *Release It!* (second edition, Michael Nygard): real failures as extended case studies, with the stability patterns (circuit breaker, bulkhead, timeout). The closest to the aim for design lessons. CHECKED.
- *Site Reliability Engineering* and the companion workbook, plus *Building Secure and Reliable Systems* (Google): the cascading-failure chapter and example post-incident reports. CHECKED.
- *Chaos Engineering* (Rosenthal and Jones; also a separate title by Pawlikowski): deliberate failure injection, not a history of failures. CHECKED.
- *How Software Fails* (a self-published field guide on Leanpub, last updated September 2025): case studies of failures, such as a trading-firm loss and a faulty update crashing many machines. CHECKED from its sample and page.
- *Failure Management: Malfunctions of Technologies, Organizations, and Society* (Oxford University Press): eighteen well-known failure cases analysed in one framework; academic. CHECKED.
- A Leanpub title on software failure lore (leap-year bugs, Y2K, the 737 MAX software), and a Packt book with a chapter on learning from production failures. CHECKED as listings only.
- *Normal Accidents* (Charles Perrow): why tightly coupled complex systems fail together. MEMORY; the lead should confirm before citing.

The gap the owner's book could fill (the lead's reading, not a finding): a curious, story-first telling in which each failure is tied to blocks that were taught earlier, so a reader sees which missing block let the mountain slide.

## Next steps (all wait for the owner)

1. The owner chooses: separate book or a section of the AWS Atlas.
2. The Loom gets its own chat; this file is the starting note for it.
3. When work resumes, a Duet seat can source each candidate in idea 5 (a row in a sources file, own words, no quotation of 16 words or more) before any page is written.
4. Nothing on this list becomes a Fact until a source has been read.
