// V1 · 2026-12-22 16:50 CST
import java.util.*;

/**
 * Referee for B-alarm: an alarm is a sum about how fast the error budget is being spent, not a taste.
 * Model: a service with 10,000 requests a minute and an objective of 99.9 percent over 30 days (43,200 minutes). The
 * budget is therefore 10,000 x 43,200 x 0.001 = 432,000 bad requests, and a burn rate of 1 is exactly 10 bad requests a
 * minute (UNIT). Everything is whole numbers: a burn rate T is T x 10 bad requests a minute, so 14.4 is 144, 6 is 60 and
 * 1 is 10. The model is a minute-by-minute run with sliding window sums, built differently from the page's formulas.
 * Bounds worked out before the first run (the run only confirms them):
 *  a. An error rate of e bad requests a minute empties the budget after ceil(432,000 / e) minutes: 4,320 minutes (3 days)
 *     for e = 100 (ratio 0.01), 3,000 minutes (2.08 days, "about 2.1") for e = 144 (ratio 0.0144).
 *  b. A rule (threshold T, long window W minutes, short window S = W / 12) fires when the long window holds at least
 *     T x 10 x W bad requests and the short window at least T x 10 x S. Starting from a clean timeline with a constant
 *     e >= T x 10, the long window is the one that binds, so the rule fires after m = ceil(T x 10 x W / e) minutes of
 *     the incident (exactly W when e = T x 10), and below T x 10 it never fires, however long the incident lasts.
 *  c. The budget spent before it fires is e x m, which lies between T x 10 x W and T x 10 x W + e - 1 (the ceiling adds
 *     less than one minute of errors). At e = T x 10 it is exactly T x 10 x W: 144 x 60 = 8,640 = 1/50 of 432,000 (2
 *     percent), 60 x 360 = 21,600 = 1/20 (5 percent), 10 x 4,320 = 43,200 = 1/10 (10 percent): the three numbers of
 *     the page's Story, the same whatever the severity.
 *  d. After the errors stop, the rule stops firing at the first clean minute k at which e x (S - k) < T x 10 x S, that
 *     is k = floor(S x (e - T x 10) / e) + 1, never more than S minutes; the long window alone would hold on for
 *     k = floor(W x (e - T x 10) / e) + 1, up to W minutes.
 *  e. A person who needs H minutes to act (H = 60) comes in time when the budget is not yet gone, (m + H) x e < 432,000.
 *     With m <= (8,640 + e - 1) / e this holds for every e <= 6,940, and it fails for every e >= 7,056
 *     ((432,000 - 8,640) / 60): a budget that empties faster than a person can act cannot be saved by any alarm.
 *  f. Fifty one-minute blips of 1,728 bad requests each (17.28 percent errors) spend 86,400 = 20 percent of the budget
 *     and trip none of the three rules (1,728 < 8,640, 21,600, 43,200 in their long windows), but the 5-minute window
 *     alone (threshold 720) trips on every one: 50 pages for a month that is well inside its budget.
 *  g. A sustained e = 144 never trips an alarm that pages only when 5 minutes are at 50 percent errors or worse, while
 *     the budget is gone after 3,000 minutes; the 1-hour rule fires after 60 minutes with 98 percent of the budget left.
 * Checked here: the page's 3 days and about 2.1 days, the burn-rate definition, the budget shares 2, 5 and 10 percent,
 * the firing time against the closed form for every severity of the 1-hour rule and a sample of the other two, no firing
 * below the threshold, the reset times with and without the short window, 2,000 seeded random severities at the edge of the closed form, the fifty
 * blips, the silent dead-service alarm, and the sum of detection time and a person's time.
 * Left out: whether a page has an action to take, and whether the alarm watches a symptom or a cause: those are about
 * people and practice, not code.
 */
public class BkAlarm {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-alarm " + why);
            System.exit(1);
        }
    }

    static final int REQUESTS = 10_000;                        // requests a minute
    static final int UNIT = 10;                                // bad requests a minute that spend the budget exactly: 10,000 x 0.001
    static final long PERIOD = 43_200;                         // minutes in 30 days
    static final long BUDGET = UNIT * PERIOD;                  // 432,000 bad requests

    static long ceilDiv(long a, long b) { return (a + b - 1) / b; }

    /** A rule of the page's Story: threshold in tenths of a burn rate (14.4 is 144, which is also the bad requests a minute), long window, short window. */
    static final class Rule {
        final String name; final int limit; final int w, s;
        Rule(String name, int tenths, int w, int s) { this.name = name; this.limit = tenths; this.w = w; this.s = s; }
        long needLong() { return (long) limit * w; }
        long needShort() { return (long) limit * s; }
    }

    static final Rule PAGE1 = new Rule("page 14.4 over 1 hour", 144, 60, 5);
    static final Rule PAGE6 = new Rule("page 6 over 6 hours", 60, 360, 30);
    static final Rule TICKET = new Rule("ticket 1 over 3 days", 10, 4_320, 360);
    static final Rule[] RULES = {PAGE1, PAGE6, TICKET};

    /** Sliding sums of the bad requests of the last w and the last s minutes, fed one minute at a time. */
    static final class Detector {
        final Rule r; final boolean useLong, useShort; final long[] ring; int pos = 0; long sumLong = 0, sumShort = 0;
        Detector(Rule r, boolean useLong, boolean useShort) { this.r = r; this.useLong = useLong; this.useShort = useShort; ring = new long[r.w]; }
        boolean feed(long e) {
            long leavingLong = ring[pos];
            long leavingShort = ring[((pos - r.s) % r.w + r.w) % r.w];     // the minute s ago (zero before the start)
            ring[pos] = e;
            sumLong += e - leavingLong;
            sumShort += e - leavingShort;
            pos = (pos + 1) % r.w;
            return (!useLong || sumLong >= r.needLong()) && (!useShort || sumShort >= r.needShort());
        }
    }

    /** Minutes of a constant e, from an idle detector, until the rule fires; -1 if it has not fired within limit minutes. */
    static int fireAfter(Rule r, boolean useLong, boolean useShort, long e, int limit) {
        Detector d = new Detector(r, useLong, useShort);
        for (int m = 1; m <= limit; m++) if (d.feed(e)) return m;
        return -1;
    }

    /** Clean minutes after an incident of e that lasted len minutes until the rule stops firing. */
    static int resetAfter(Rule r, boolean useLong, boolean useShort, long e, int len) {
        Detector d = new Detector(r, useLong, useShort);
        boolean firing = false;
        for (int m = 0; m < len; m++) firing = d.feed(e);
        need(firing, r.name + ": should be firing at the end of an incident of " + e + " for " + len + " minutes");
        for (int k = 1; k <= r.w + 1; k++) if (!d.feed(0)) return k;
        return -1;
    }

    public static void main(String[] args) {
        // 1. the budget drains: the page's 3 days and about 2.1 days, by stepping the minutes
        need(BUDGET == (long) REQUESTS * PERIOD / 1000, "the budget should be 0.1 percent of 432,000,000 requests");
        long[] rates = {10, 20, 50, 100, 144, 500, 1_000, 5_000, 10_000};
        for (long e : rates) {
            long total = 0; int minutes = 0;
            while (total < BUDGET) { total += e; minutes++; }
            double burn = (double) e / REQUESTS / 0.001;                        // error ratio now over the ratio the objective allows
            need(Math.abs(burn - (double) e / UNIT) < 1e-9, "burn rate " + e + " should be e / 10");
            need(minutes == ceilDiv(BUDGET, e), "stepped time to empty at " + e + " should be the ceiling of 432,000 / e, was " + minutes);
            need(minutes - 1 < PERIOD / burn + 1e-9 && PERIOD / burn - 1e-9 <= minutes, "stepped time should be the period over the burn rate " + burn + ", rounded up");
            if (e == 100) need(minutes == 4_320 && minutes % 1_440 == 0 && minutes / 1_440 == 3, "an error ratio of 0.01 should empty the budget in 3 days");
            if (e == 144) {
                need(minutes == 3_000, "an error ratio of 0.0144 should empty the budget in 3,000 minutes");
                need(Math.round(minutes / 1_440.0 * 10) / 10.0 == 2.1, "3,000 minutes should round to about 2.1 days");
            }
            notes.append("e=" + e + " (burn " + burn + "): budget gone after " + minutes + " minutes = " + String.format("%.3f", minutes / 1_440.0) + " days\n");
        }
        need(ceilDiv(BUDGET, 9) > PERIOD, "a burn rate below 1 should not empty the budget within the period");

        // 2. the three rules of the Story spend a fixed share of the budget before they fire, whatever the severity
        need(PAGE1.needLong() * 50 == BUDGET && PAGE6.needLong() * 20 == BUDGET && TICKET.needLong() * 10 == BUDGET, "the three rules should spend 2, 5 and 10 percent of the budget");
        need(PAGE1.w == 12 * PAGE1.s && PAGE6.w == 12 * PAGE6.s && TICKET.w == 12 * TICKET.s, "each short window should be one twelfth of the long one");
        int[] shareDivisor = {50, 20, 10};                          // 2, 5 and 10 percent of the budget
        for (int i = 0; i < RULES.length; i++) {
            Rule r = RULES[i];
            int m = fireAfter(r, true, true, r.limit, r.w + 10);
            need(m == r.w, r.name + ": at exactly the threshold the rule should fire when the long window is full, after " + r.w + " minutes, but " + m);
            need((long) r.limit * m * shareDivisor[i] == BUDGET, r.name + ": the budget spent at that moment should be 1/" + shareDivisor[i] + " of it");
        }
        int[] strides = {1, 3, 7};
        for (int i = 0; i < RULES.length; i++) {
            Rule r = RULES[i];
            int n = 0; long worstExtra = 0;
            for (long e = r.limit; e <= REQUESTS; e += strides[i]) {
                long expect = ceilDiv(r.needLong(), e);                             // derivation b
                int m = fireAfter(r, true, true, e, r.w + 5);
                need(m == expect, r.name + ": e=" + e + " should fire after " + expect + " minutes, but " + m);
                long spent = e * m;
                need(spent >= r.needLong() && spent <= r.needLong() + e - 1, r.name + ": e=" + e + " should spend between the threshold sum and that plus e - 1");
                worstExtra = Math.max(worstExtra, spent - r.needLong());
                n++;
            }
            notes.append(r.name + ": closed form matched for " + n + " severities; most it ever overshoots its share: " + worstExtra + " bad requests = " + String.format("%.2f", 100.0 * worstExtra / BUDGET) + " percent of the budget\n");
            long[] below = {r.limit - 1, r.limit / 2, 1};
            for (long e : below) need(fireAfter(r, true, true, e, 2 * r.w) == -1, r.name + ": e=" + e + " is below the threshold and should never fire");
        }
        // the severity decides which rule speaks first: at e = 143 (burn 14.3) the 1-hour page stays silent, the 6-hour page fires after 152 minutes, the ticket after 303
        need(fireAfter(PAGE1, true, true, 143, 120) == -1, "burn 14.3 should not trip the 1-hour page");
        need(fireAfter(PAGE6, true, true, 143, 800) == 152 && fireAfter(TICKET, true, true, 143, 5_000) == 303, "burn 14.3 should trip the 6-hour page at 152 minutes and the ticket at 303");
        need(143L * 152 < BUDGET / 19 && 143L * 152 > BUDGET / 21, "that page should come at about 5 percent of the budget");

        // 3. the short window makes the rule stop soon after the errors do (derivation d)
        long[] severities = {PAGE1.limit + 1, 200, 288, 500, 1_440, 5_000, 10_000};
        for (Rule r : RULES) {
            for (long e : severities) {
                if (e < r.limit) continue;
                int withShort = resetAfter(r, true, true, e, r.w + 100);
                int longOnly = resetAfter(r, true, false, e, r.w + 100);
                long expectShort = Math.floorDiv(r.s * (e - r.limit), e) + 1;
                long expectLong = Math.floorDiv((long) r.w * (e - r.limit), e) + 1;
                need(withShort == expectShort, r.name + ": e=" + e + " should reset after " + expectShort + " clean minutes, but " + withShort);
                need(longOnly == expectLong, r.name + ": e=" + e + " with the long window alone should reset after " + expectLong + ", but " + longOnly);
                need(withShort <= r.s && withShort <= longOnly, r.name + ": the short window should never make the reset slower than " + r.s);
            }
        }
        notes.append("reset after a severe incident (e=1,440): 1-hour page " + resetAfter(PAGE1, true, true, 1_440, 160) + " minutes with its short window, " + resetAfter(PAGE1, true, false, 1_440, 160) + " without\n");

        // 4. seeded random severities at the edge of the closed form: an incident that lasts the closed-form m minutes fires at
        // its last minute, one that lasts a minute less stays silent, and one below the threshold stays silent however long it lasts
        Random rnd = new Random(20261222);
        int edgeFired = 0, edgeSilent = 0;
        for (int i = 0; i < 2_000; i++) {
            Rule r = RULES[i % 3];
            long e = 1 + rnd.nextInt(REQUESTS);
            if (e >= r.limit) {
                int m = (int) ceilDiv(r.needLong(), e);
                Detector d = new Detector(r, true, true);
                int first = -1;
                for (int t = 1; t <= m; t++) if (d.feed(e) && first < 0) first = t;
                need(first == m, r.name + ": random e=" + e + " lasting " + m + " minutes should fire at its last minute, but " + first);
                edgeFired++;
                if (m >= 2) {
                    d = new Detector(r, true, true);
                    boolean any = false;
                    for (int t = 1; t < m; t++) any |= d.feed(e);
                    need(!any, r.name + ": random e=" + e + " lasting " + (m - 1) + " minutes should stay silent");
                    edgeSilent++;
                }
            } else {
                need(fireAfter(r, true, true, e, r.w + 50) == -1, r.name + ": random e=" + e + " below the threshold should stay silent");
                edgeSilent++;
            }
        }
        notes.append("random edge cases: " + edgeFired + " fired at their closed-form minute, " + edgeSilent + " stayed silent one minute short or below the threshold\n");

        // 5. fifty one-minute blips of 1,728 bad requests, 864 minutes apart: a month well inside its budget
        long blipSize = 1_728; int blips = 50; int spacing = (int) (PERIOD / blips);
        need(blips * blipSize * 5 == BUDGET, "fifty blips of 1,728 should spend 20 percent of the budget");
        Detector shortOnly = new Detector(PAGE1, false, true), multi = new Detector(PAGE1, true, true), d6 = new Detector(PAGE6, true, true), tk = new Detector(TICKET, true, true);
        int pagesShort = 0, pagesMulti = 0, pages6 = 0, tickets = 0; boolean wasShort = false;
        for (int t = 0; t < PERIOD; t++) {
            long e = (t % spacing == 0) ? blipSize : 0;
            boolean fs = shortOnly.feed(e);
            if (fs && !wasShort) pagesShort++;
            wasShort = fs;
            if (multi.feed(e)) pagesMulti++;
            if (d6.feed(e)) pages6++;
            if (tk.feed(e)) tickets++;
        }
        need(pagesShort == blips, "the 5-minute window alone should page once per blip, but " + pagesShort);
        need(pagesMulti == 0 && pages6 == 0 && tickets == 0, "no multi-window rule should fire for blips that spend 20 percent of the month");
        need(blipSize >= PAGE1.needShort() && blipSize < PAGE1.needLong(), "a blip should be over the 5-minute threshold and under the 1-hour one");
        notes.append("fifty blips: short window alone pages " + pagesShort + " times, the three rules 0, budget spent 20 percent\n");

        // 6. an alarm for a dead service misses a burn that empties the budget in 50 hours
        long e144 = 144; long cumulative = 0; int minute = 0; int deadPages = 0; int goneAt = -1;
        long deadWindow = 0; long[] last5 = new long[5];
        Detector page = new Detector(PAGE1, true, true);
        int pageAt = -1;
        while (goneAt < 0) {
            minute++;
            cumulative += e144;
            deadWindow += e144 - last5[minute % 5]; last5[minute % 5] = e144;
            if (deadWindow >= 5L * REQUESTS / 2) deadPages++;                        // 50 percent errors over 5 minutes
            if (page.feed(e144) && pageAt < 0) pageAt = minute;
            if (cumulative >= BUDGET) goneAt = minute;
        }
        need(deadPages == 0, "an alarm for a dead service should stay silent at 1.44 percent errors");
        need(goneAt == 3_000 && pageAt == 60, "the budget should be gone at 3,000 minutes and the 1-hour page should come at 60");
        need(BUDGET - 144L * pageAt == BUDGET * 98 / 100 && (goneAt - pageAt) == 2_940, "at the page 98 percent of the budget remains, 2,940 minutes (49 hours) to act");

        // 7. the threshold is a sum: detection time plus a person's time must be shorter than the time the budget lasts (derivation e)
        int human = 60; int firstUseless = -1, lastUseful = -1;
        for (long e = PAGE1.limit; e <= REQUESTS; e++) {
            int m = fireAfter(PAGE1, true, true, e, PAGE1.w + 5);
            boolean useful = (m + human) * e < BUDGET;
            if (e <= 6_940) need(useful, "e=" + e + " should leave the budget standing when a person needs an hour");
            if (e >= 7_056) need(!useful, "e=" + e + " empties the budget before a person who needs an hour can act");
            if (useful) lastUseful = (int) e; else if (firstUseless < 0) firstUseless = (int) e;
        }
        need(lastUseful >= 6_940 && firstUseless > 0 && firstUseless <= 7_056, "the turning point should lie between 6,940 and 7,056");
        long fastest = ceilDiv(BUDGET, REQUESTS);
        need(fastest == 44 && 44L * REQUESTS >= BUDGET, "a total outage empties the budget in 44 minutes (43.2 rounded up)");
        notes.append("with a person who needs " + human + " minutes, the page can save the budget only below e=" + (firstUseless) + " bad requests a minute (ratio " + String.format("%.2f", firstUseless / (double) REQUESTS) + "); a total outage empties it in " + fastest + " minutes\n");

        System.out.println("OK B-alarm checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
