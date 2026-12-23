<!-- V5 · 2026-12-23 14:26 CST -->
# V11: a second reader for the axiom-story facts F896 to F922 and the 14 Story lines

An independent read: each source page in `data/sources.csv` was opened through the fetch tool and the claim compared with it, part by part; a second, narrower question settled F907, Q05 and M03. Paraphrase only; no Fact row and no Story was changed. Rows are in the card's order. The rows were read as they stand on `atlas-2-0` today, after the lead narrowed F907, F915 and F921 at 05:04 on 2026-12-23.

| fact | verdict | what differs | one line on why |
|---|---|---|---|
| F896 | ok | nothing | The board's report is dated 10 November 1999; it puts the last signal at about 09:04:52 UTC on 23 September 1999, during the orbit insertion burn, and blames a ground file (the small-forces output) given in pound-force seconds where the interface called for newton-seconds. |
| F897 | ok | nothing | Navigation assumed metric as the requirements said; the factor 4.45, the planned 226 km, the later estimate of about 57 km and the 80 km survival floor are all in the report, as is the line that the project's processes did not catch the error. |
| F898 | ok | nothing | The essay is dated May 1996 (revised later); it credits Cheriton at Stanford with the point that slow links can be paralleled for bandwidth but money cannot buy good latency, and says the speed of light sets a hard floor. |
| F899 | ok | nothing | The essay's trace from Stanford to MIT near Boston takes about 85 ms against a 43 ms light-speed minimum, and it works the 18 km to the provider out to about 0.1 ms. |
| F900 | ok | nothing | The biography names Johan Ludwig Jensen, chief engineer of the Copenhagen Telephone Company, who met Erlang at the Danish Mathematical Association and urged him onto call waiting times; Erlang joined in 1908 as scientific collaborator and head of the new laboratory. |
| F901 | ok | nothing | The 1909 paper is said to show Poisson arrivals for random calls and to give a partial answer to the delay problem; the 1917 formula for loss and waiting time was soon used in many countries, the British Post Office included. |
| F902 | ok | nothing | The page says it is taken from the Hoyland and Rausand textbook, says it was reported after the war that the first ten V-1s all failed, and has Lusser, a mathematician called in as consultant, quickly derive the product law for series parts. |
| F903 | ok | nothing | The product rule for a system that needs every part, the unnamed special assumptions, and the remark that many very reliable parts can still make a fairly unreliable system are all on the page. |
| F904 | ok | nothing | The paper names the I/O crisis as CPU and memory outpace slow mechanical disks, and its Amdahl example has 10 percent I/O and a tenfold faster machine giving about fivefold. |
| F905 | ok | nothing | The paper divides the single-disk MTTF by the disk count (30,000 hours gives about 300 for 100 disks and 30 for 1,000) and proposes check disks holding redundant information from which a failed disk is rebuilt; the division assumes independent failures, which the claim does not need to say. |
| F906 | ok | nothing | About one year of data from tens of cells of roughly 1,000 to 7,000 nodes; correlated node failures outweigh all other causes, and an independence model overstates availability by at least two orders of magnitude. |
| F907 | ok | nothing | The conclusions say the many short node failures cause most unavailability and call planned kernel upgrades a major source of correlated failures; section 3.1 makes planned reboots the main cause in the example cell; large bursts, though rarer, dominate stripe unavailability; rack-aware placement typically gives about three times the stripe MTTF for small and medium bursts, and multi-cell replication helps. |
| F908 | ok | nothing | Dateline 27 March 2008 (header 26 March); the release adds Elastic IPs and EC2 launches across Availability Zones, each on separate, independent infrastructure with its own networking, power and cooling, isolated from hazards such as flood and fire, and says only very large companies had that scale before. |
| F909 | ok | nothing | The quotation from Peter DeSantis, general manager of EC2, says zones let developers build fault-resilient web applications with a simple API call. |
| F910 | ok | nothing | Jeff Barr, 18 May 2010: S3 had been called highly durable with no metric; durability is defined over one year as staying intact and accessible; standard storage is eleven nines and can sustain concurrent loss in two facilities. |
| F911 | ok | nothing | RRS is four nines, which the post puts as possibly losing one of 10,000 objects a year on average, survives the loss of one facility, and is about 33 percent cheaper than standard storage. |
| F912 | ok | nothing | The September 2008 paper says it answers customer questions about data security; it places physical data centre security, the host systems and the network with AWS, and guest systems, firewall rules and protecting their own data with customers. |
| F913 | ok | nothing | Customers have full root access to their instances, AWS administrators cannot log in to the guest, and the inbound firewall is mandatory and default-deny, so each needed port is opened explicitly. |
| F914 | ok | nothing | The item is dated 11 September 2008, by Thomas Claburn; it says AWS published the security white paper to build faith in its infrastructure and that its cloud had a significant outage that summer. |
| F915 | ok | nothing | The post of 3 May 2011 quotes Eric Hammond on security-minded users who started with one key giving complete access and control; users can be a person, organisation or application, with groups, policies and keys, passwords and MFA devices managed in one place, and new users have no permissions until a policy is attached. |
| F916 | ok | nothing | The course copy's note says the 2011 post went public by accident and was quickly taken down; Yegge dates the mandate to around 2002, give or take a year, recounts it from memory, and lists service interfaces only, no other channel, and interfaces designed to be externalised. |
| F917 | ok | nothing | Pager escalation, quotas and throttling against peer teams, and a service registry are all in Yegge's list of what Amazon learned after the change; the list has more items, which the claim's 'such as' covers. |
| F918 | ok | nothing | At 12:47 AM PDT on 21 April a change meant to add capacity to the primary network in one US East zone sent traffic wrongly onto the lower-capacity redundant network; many EBS nodes lost both networks and were cut off from their peers. |
| F919 | ok | nothing | The control plane takes user requests, passes them to the clusters and elects each volume's primary; there is one per Region, spread across zones, while each cluster sits in one zone; long time-outs on Create Volume calls filled the regional thread pool and API calls failed in other zones. |
| F920 | ok | nothing | The summary lists better time-out handling against thread exhaustion, a zone-aware control plane that can shed load, and more control plane work moved into per-cluster services in the same zone. |
| F921 | ok | nothing | Jeff Barr, 1 December 2020: a write was durable but briefly not visible to every GET or LIST; this was very challenging for big data and data lakes that need the latest data at once; EMR built EMRFS Consistent View and Hadoop developers built S3Guard. |
| F922 | ok | nothing | GET, PUT and LIST and the operations that change tags, ACLs or metadata are now strongly consistent for new and existing objects in all Regions, at no extra charge and no performance cost; Dropbox moved a 34 PB analytics data lake from on-premises Hadoop to S3. |

counts: ok 27, weak 0, wrong 0, unread 0

| axiom | verdict | what differs |
|---|---|---|
| Q01 | ok | nothing; the 57 km is the report's estimate after the loss, and the Story says estimated. |
| Q02 | ok | nothing; 1996 is the essay's first version, which the page says was revised later. |
| Q04 | ok | nothing. |
| Q05 | ok | nothing; German is the page's own setting (a group in Germany), and the label folklore fits the single secondhand account. |
| Q06 | ok | nothing; both halves match their two sources (300 hours for 100 disks; at least two orders of magnitude). |
| D07 | ok | nothing; rests on F488 (bl-13), read again here: at most one instance running, no reply perhaps from a timeout, a blind retry could make a duplicate, checking first is much work for a rare case and still uncertain. |
| M01 | ok | nothing. |
| M02 | ok | nothing; 'a year' matches the post's one-year definition of durability. |
| M03 | ok | nothing; the paper describes the split service by service and never names one general rule, as the Story says. |
| M04 | ok | nothing; the single key is in Hammond's quotation, as the Story says. |
| M05 | ok | nothing; the Story keeps Yegge's from-memory framing, and folklore fits. |
| M06 | ok | nothing; rests on F504 (src-s3-launch-2006), read again here: 14 March 2006, a web service interface for developers, priced per gigabyte stored per month and per gigabyte transferred, no minimum fee, the same storage Amazon runs its own websites on. |
| M07 | ok | nothing. |
| M08 | ok | nothing. |

stories: ok 14, weak 0, wrong 0, unread 0
