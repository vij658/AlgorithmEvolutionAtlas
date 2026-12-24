<!-- V1 · 2026-12-24 08:16 CST -->
# Failure book: Theranos, data harvesting by social platforms, and a timeline of failures (2026-12-24)

Logged on the owner's order of Thu 2026-12-24 08:16. At the owner's request for personal use, real names and events are used. Status marks: CHECKED means a source was read on 2026-12-24; MEMORY means from general knowledge, to be sourced before use. Claims about people are limited to convictions, regulator or court findings, sworn testimony and public statements, and anything else is marked ALLEGED. This folder sits in a public repository; if the owner wants the named material kept private, move this file to the private staging folder. Nothing is built; the hold stands.

## A. Theranos: a system that claimed a capability it did not have

Why it belongs in a system design book: it is a claim-versus-measurement failure. A product was described as doing something that no one had validated, the quality data was hidden or selected, and people downstream (patients, doctors, investors) built decisions on it. The software lesson is about verification, independent testing and who may see the numbers.

Facts (CHECKED):
- Theranos was a blood-testing company founded in 2003 by Elizabeth Holmes, with Ramesh "Sunny" Balwani as president and chief operating officer. It claimed a single device (called the Edison, the minilab or the TSPU in different places) could run the tests of a conventional lab from a few drops drawn by a finger prick.
- The collapse began with a Wall Street Journal story by John Carreyrou in October 2015 after a tip that the Edison was giving erratic results. The company pushed back hard.
- Carreyrou later reported that federal inspectors found the Edison failed quality control tests upwards of 30 percent of the time at the Newark lab. The Centers for Medicare and Medicaid Services inspected the Newark lab and sent a letter in January 2016 citing deficiencies that posed immediate jeopardy to patient health and safety; the full 121-page report followed in March 2016.
- The people who said stop: Tyler Shultz (a young employee, and the grandson of a Theranos board member) found that results varied widely when the same blood samples were rerun, complained to a New York regulator, and says he was pressed by lawyers and followed by private investigators; Erika Cheung, a lab worker, says she saw quality control data being cherry-picked and that the president became furious when she raised it. These are their accounts; the company disputed the reporting at the time.
- Outcome: Holmes was convicted in 2022 of four counts (investor fraud and conspiracy) and sentenced to about eleven years and three months; Balwani was convicted on all twelve counts, including defrauding patients, and sentenced to 155 months. The Ninth Circuit upheld both convictions in 2025, writing that the promise of hundreds of tests from one drop was a mirage and that the technology was never validated by the drug companies as investors had been told.

Design lessons to teach: independent validation before launch, quality control data that cannot be edited by the people who benefit, a visible failure rate, separating the people who build a measurement from the people who report it, a regulator-grade audit trail, and the rule that a claim about a measurement needs a measured error bar. In the "Who said stop?" strand it is the case where dissent was met with legal and personal pressure.

## B. Platforms that harvest personal data despite warnings

The strongest documented case is Facebook, and its pattern is a warning ignored, followed by the same behaviour.

Facts (CHECKED; the FTC positions are the regulator's allegations in a complaint that ended in a settlement):
- In 2012 Facebook agreed to a consent order with the Federal Trade Commission about privacy promises. That order is the warning.
- The FTC alleged that afterwards the company repeatedly used deceptive disclosures and settings that undermined users' privacy choices and violated the 2012 order, and shared users' data with third-party apps downloaded by their friends. Described plainly: if a user locked their profile to friends only, an app that a friend installed could still get that user's data. The FTC alleged that many users did not know, that Facebook knew apps were gaining large amounts of data, and that it took inadequate steps against apps violating its own rules. A commissioner tied this practice to how Cambridge Analytica obtained so much data.
- The FTC alleged that financial considerations affected how Facebook enforced its platform policies against app developers, and the court filing says that four months after the 2012 order the company removed a disclaimer about friends' data sharing while the sharing continued.
- In July 2019 the settlement imposed the largest civil penalty ever in an FTC enforcement action, a twenty-year order, an independent privacy committee, and tighter oversight of apps and facial recognition.
- In 2021 Frances Haugen, a product manager who had worked at Google, Yelp, Pinterest and then Facebook, disclosed tens of thousands of pages of internal research and testified to the Senate that the company chose growth over safeguards and kept harmful findings from the public. The company says the research was misrepresented and that other research shows benefits. Treat her statements as testimony and the company's as its reply.

MEMORY items to source before use: the 2007 Beacon advertising feature and its reversal; the 2010 Google Buzz privacy case; the app that collected the quiz data for Cambridge Analytica and the number of users affected; the later fines in Europe.

Design lessons: consent by proxy (one person agreeing cannot give away their friends' data), default-private settings that mean what they say, purpose limits on data, audits of third-party access with the power to cut off, logs of who read what, data minimisation, and the incentive problem: the revenue comes from the data, so the enforcement team has a conflict. This chapter pairs naturally with the 2008 chapter: a warning (a regulator's order, an internal underwriter) met by a business that depends on ignoring it.

## C. The slow progression of failures, from the earliest days to now

The thesis for the book's spine: each era's failures sit one level higher in the stack. Early failures are a single wrong symbol; then a wrong number; then two processes that collide; then a network that spreads one fault; then an organization whose incentives corrupt the system; then a whole society that cannot see inside the software it depends on. Each step teaches a block the earlier steps could not.

| Era | Event | Level | Status |
|---|---|---|---|
| 1947 onwards | The first "bug" stories (a moth in a relay is the famous one; the word is older) | the machine itself | MEMORY |
| 1962 | Mariner 1 was launched on 22 July and destroyed by mission control 293 seconds after launch; the cause is told two ways, a missing overbar in an equation (the more careful account) or a hyphen (the popular one); a fixed version flew months later | a symbol | CHECKED, label as uncertain |
| 1965 to 1985 | The "software crisis": over-budget, late projects; the term was used by some attendees of the 1968 NATO conference in Garmisch; OS/360 is the classic over-budget case | a project | CHECKED |
| 1982 to 1983 | Vancouver stock index loses half its value to truncation | a number | CHECKED |
| 1983 | A Soviet early-warning system reports missiles that do not exist | a signal and a human | CHECKED |
| 1985 to 1987 | Therac-25 radiation overdoses from a race between concurrent tasks; sources count between three and five deaths | two processes colliding | CHECKED |
| 1988 | Phobos 1 lost after a test routine was run by accident; one missing character is blamed | a command | CHECKED |
| 1988 | The first internet worm | a network | MEMORY |
| 1990 | The long-distance telephone network is down for nine hours after an untested patch spreads from switch to switch | a network cascade | CHECKED |
| 1991 | A Patriot battery at Dhahran fails to intercept a missile; 28 killed; the error in converting time grew the longer the system ran | a number that grows | CHECKED |
| 1993 to 1994 | The Pentium division flaw (sources differ on the year) | the hardware under the software | CHECKED |
| 1996 | Ariane 5 | reuse of an old assumption | CHECKED |
| 1999 | Mars Climate Orbiter lost over units (pound-force against newtons) | an interface between teams | CHECKED |
| 1999 to 2000 | Y2K, the date problem that mostly did not bite because of huge preparation | a shared assumption | MEMORY |
| 2003 | The north-east blackout with an alarm-software race condition | a grid | MEMORY |
| 2003 to 2018 | Theranos, a claim without validation | an organization | CHECKED |
| 2007 to 2008 | The crisis built on comfortable model assumptions | incentives | CHECKED |
| 2010 to 2012 | A trading flash crash; a trading firm destroyed in under an hour by a deploy | speed and deploys | MEMORY |
| 2012 to 2019 | Social-platform data sharing, a consent order, then a record penalty | consent and incentive | CHECKED |
| 2013 | The federal marketplace launch | procurement | CHECKED |
| 2014 | Heartbleed | a shared library | MEMORY |
| 2017 | The cloud storage outage from one wrong input; the credit bureau breach | blast radius | CHECKED for the first; MEMORY for the second |
| 2018 to 2019 | The 737 MAX flight-control software | a system and a company | MEMORY |
| 1999 to now | The post-office accounting system and the wrongful prosecutions | society | CHECKED from the inquiry |
| 2020 to 2021 | The software supply-chain attack; Log4Shell; the social-network routing outage | trust in dependencies | MEMORY |
| 2024 | A faulty update to a security agent crashes millions of machines | the privileged update channel | MEMORY |

Each row will become a short story in the book or a box inside a larger chapter.

## What this gives the book

1. The progression is the book's reading order: early chapters need only the first blocks, later chapters need the organization and incentive blocks. This matches the Atlas method.
2. Theranos and the data-harvesting case are the two "people, money and measurement" chapters. They connect to the 2008 chapter and the health-software chapters.
3. Every chapter gets the "Who said stop?" box. Here that includes the two Theranos employees and the Facebook product manager.

## Open points for the owner

1. Names in a public repository: keep this file here with documented facts only, or move it to the private folder? The lead's lean: keep documented facts here and keep anything ALLEGED out of the repository.
2. Should the timeline be the spine of the whole book (chronological parts), or a single opening chapter with the rest of the book grouped by block? The lead's lean: chronological spine, with the blocks as the thread.
3. Sources still to read in full before any page: the Ninth Circuit opinion, the January 2016 inspection letter, the FTC complaint and order, the committee testimony of Haugen, and primary accounts for each MEMORY row.
