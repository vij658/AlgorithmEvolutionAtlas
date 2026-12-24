<!-- V1 · 2026-12-24 07:58 CST -->
# Failure book: evaluation of the owner's three new ideas (2026-12-24)

Logged on the owner's order of Thu 2026-12-24 07:57, after reading sources the same morning. Status marks: CHECKED means a source was read on 2026-12-24; MEMORY means written from general knowledge and still needs a source; UNVERIFIED means a claim met in a search result that the lead could not trust. Individuals are not named; the book tells what the system allowed.

## Verdict in one table

| Idea | What is right | What to correct | Chapter strength |
|---|---|---|---|
| 1. Rounding and fractions of a cent | Small errors do accumulate into large ones, and money is sliced thin on purpose in real fraud | The famous "round down into a secret account" story is mostly legend; the documented big case is an accident, not a theft | Strong, as two stories: the accident and the legend |
| 2. Software built to ignore risk, 2008 | Models did carry a comfortable assumption, and the decision to approve was built into the process | "Nobody challenged it" is wrong; people did, and were overruled. The sin was the assumptions and incentives, not the code | Strong, if told as model governance and incentives |
| 3. The health-program software | Planning was poor and the result was late and inaccurate | Two different failures are mixed: the federal marketplace launch and the state eligibility systems; blame lay chiefly with the agency's planning and oversight, with contractor quality second; intent is not shown | Strong, as two paired chapters |

## Idea 1: fractions of a cent

Three different things hide under this idea. The book must keep them apart.

1. The accident that accumulates (CHECKED). A stock-exchange index in Vancouver was started at 1000 in January 1982 and updated after every trade, thousands of times a day. After each update the value was cut off (truncated, not rounded) to three decimals and the cut value fed the next update. Cutting always loses a little in the same direction, so the index drifted down by roughly 25 points a month. Over a weekend in late November 1983 the error was corrected and the index jumped from about 525 to about 1099. No one was stealing; one design choice made every small loss point the same way. Blocks: rounding mode and its bias, exact decimal or whole-cent arithmetic for money and indexes, never feeding a rounded value into the next step when you can recompute from the source, and a reconciliation that recomputes from scratch.
2. The legend (CHECKED as a claim, not as a case). The classic story is a programmer who rounds interest down and sends the leftovers to a private account. Fact-checking sources treat the best-known examples as unconfirmed; a security writer who looked for a documented case reported finding none; the story is mostly known from films and one 1970s book. Tell it as folklore, labelled as such, and say why it is attractive: the loss per customer is below any customer's notice.
3. Real thin-slice frauds (CHECKED, partly). A young man in California ran a scheme from late 2007 to May 2008 that harvested tiny verification deposits by opening very many brokerage accounts; the press likened it to the film version, the companies found it independently, and he received a short prison term. An engineer at an online retailer was charged in 2022 with a scheme the prosecutors compared to the film (charged, not shown convicted in what was read). A claim that a large technology company's employee stole fractions of a cent through a rounding error was seen in a forum quoting a news item; UNVERIFIED, do not use.

The design lesson that works for all three: where does the rounding remainder go? Allocate remainders explicitly (assign the leftover cent by a stated rule), keep a ledger that must sum to the total, require review and separation of duties for any change to money arithmetic, and watch for a residual account that only ever grows.

Shape for the chapter: open with the accident (it is documented and surprising), then the legend, then the real cases that look nothing like the legend, then the reader's checklist.

## Idea 2: the 2008 housing crisis and the risk built into the process

What the sources support (CHECKED):
- The inquiry commission concluded the crisis could have been avoided and was caused by human action and inaction, not by models that malfunctioned. This is the sharpest correction to the owner's framing: the software did what it was told.
- A major rating firm built a model in 2003 for mortgage securities that assumed home prices would rise about 4 percent a year; prices later fell by more than a quarter between mid-2006 and the low in early 2010. A model with a comfortable assumption, a short history and no stress for a national fall.
- A securities regulator's 2008 review of the rating firms found that steps in the ratings process, including the reasons for departing from the models, were not always written down. So the models were also overridden by people, and the overrides left no trail.
- Warnings existed. The chief underwriter of a large bank's correspondent mortgage unit reported that by mid-2006 more than 60 percent of the loans his unit reviewed did not meet the bank's own standards, that the share rose past 80 percent in 2007, and he wrote to the bank's senior leaders in November 2007. He later testified to the inquiry. The warnings came from underwriting and risk staff, not (in anything read) from software teams; the lead found no source about architects or engineers raising or not raising concerns.

What to correct in the idea: say "software that faithfully carried out a decision to approve risk" rather than "software written to ignore risk". The failure is in who owned the assumptions, who was paid by approval, and where a warning could go that did not pass through someone who gained from ignoring it.

Design blocks to teach: model risk governance (assumptions have an owner and an expiry), independent validation and back-testing against a bad year, stress tests that include the case you hope never happens, override logs that cannot be skipped, incentive review (who is paid when the answer is yes), and an escalation path that does not go through the person whose bonus depends on the answer.

For the book's human thread this is the "brilliant but blind" case: very capable people, a rising market, and an incentive that made one answer comfortable. Keep the tone fair; the reader should feel they might have done the same.

## Idea 3: the health-program software

The owner's words mix several systems. Separate them (CHECKED):

A. The federal insurance marketplace website, launched 1 October 2013. The government accountability office found that the agency in charge did not plan or oversee the work well; it changed what contractors were asked to do again and again; the contract type was open-ended and may have encouraged costly changes; requirements were not managed well, testing was inconsistent, coding errors were found and not corrected before launch; the launch went ahead without checking that performance requirements were met and without the required approvals. A month before launch, the agency had written to the lead contractor about code quality and testing. A very large public sum was spent across many contracts. Later reports say the agency improved its requirements and testing practice after the failure. Weight: mostly planning and oversight by the buyer, with contractor quality as the second cause.

B. State systems that decide whether a person qualifies for the low-income health program (CHECKED from audits and reporting). Examples: a state system that was late and needed far more changes than the contractor had expected, with an audit calling the original timetable unrealistic; a state payments system whose design defects, enrollment problems and lack of coordination led to months of late and wrong payments; another state's audit blaming poor communication and unmonitored tickets; and a news investigation of one large vendor's systems in many states describing wrong notices, wrongly ended coverage and repeated errors, with the vendor saying the systems belong to the states and follow their direction. Claims in court that some mothers lost coverage because of one state's system were testimony that the state denied; report them as allegations.

On intent: nothing read shows that anyone meant to build a failing system. What the sources show is a pattern of incentives and structure: fixed dates set by politics, open-ended contracts, many hands and no single accountable owner, vendor lock-in, and testing squeezed at the end. Say so, and do not accuse.

Design blocks to teach: requirements with one owner, integrated testing before a real launch, load testing against the expected first-day peak, a go or no-go gate with real authority, staged rollout, one accountable integrator, accuracy audits of eligibility decisions (a denial rate that moves is a defect until shown otherwise), a human fallback path, and notices that can be checked against the decision.

Two chapters, paired: "The front door that would not open" (the marketplace launch) and "The door that closed on the wrong people" (eligibility systems and what happens when the output is a person's coverage).

## How these fit the book's human thread

- Idea 1 is greed and the blind spot of smallness: the loss per person is invisible, so no one looks.
- Idea 2 is incentive and a comfortable assumption: clever people, a rising market, an answer that paid.
- Idea 3 is hurry and fragmentation: a hard date, many contractors, no one owner.

Each gives the reader a "could this be my system" test, as the prompt requires.

## Sources to read in full before any chapter (titles only; web addresses go in a sources file)

- The final conclusions of the 2011 financial crisis inquiry commission.
- The 2008 securities regulator staff report on the rating firms' examinations.
- A news report of the 2011 inquiry material on the 2003 rating-model assumption.
- The chief underwriter's written testimony to the inquiry, April 2010.
- The accountability office reports on the federal marketplace: July 2014 on contracts, and March 2015 on development practice.
- A history of the Vancouver index error: the contemporary newspaper pieces and a software-failure compendium.
- A fact-check on the salami technique and a security writer's search for a documented case.
- State audit reports on the eligibility systems in Kansas and North Carolina, the Idaho payments audit, and the 2024 news investigation of eligibility vendors.

## Open points for the owner

1. Is "Medicaid and Medicare" in his note the federal marketplace launch, the state eligibility systems, or both? The lead's reading is both, as two paired chapters.
2. Does he want the 2008 chapter to name the large firms, or tell it by roles (the rating firm, the bank, the underwriter)? The lead's lean is roles first, firms in the sources.
3. These three join the candidate list of the failure book; nothing is written and the hold stands.
