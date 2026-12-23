<!-- V2 · 2026-12-23 16:29 CST -->
# B-quality-monitoring · Watching quality in use

Layer 8 · level 15 · keep or derive: KEEP

## The pressure

The system scored well on release day. Then users began asking new things and a supplier changed the model behind the same name, and nothing raised an error, because a worse answer is still an answer.

## The block

**Picture.** Taste a spoonful from the pot every hour. One bad spoon proves little; a whole tray of them well below the usual mark rings a bell.

**Rule.** sample requests by a hash of their id, score the last n, and alarm when `high end of the Wilson interval < floor`, with the interval of B-score-uncertainty.

**Cost.** scoring of one request in every N, plus keeping the last n verdicts.

**Breaks when.** the grader drifts together with the system, the sample misses a small group of users, or the floor was set from a set unlike live traffic.

**Unlocks.** B-feedback-learning. See also aws/B-three-signals, aws/B-alarm.

## Logic, Fact and Story

**Logic** A window of n passes and failures is a sample, so its rate wobbles even when nothing changed. Alarming on the raw rate would ring constantly. Demanding that even the high end be under the floor asks for real evidence. A small window then misses small falls, and a large one reacts late. A hash of the id keeps the choice repeatable. Scores without true answers need a program check or a judge that was itself tested.

**Fact** F-S2-033: two chat models compared in March and June 2023 behaved very differently on some tasks, as of 2026-12-23.

**Story** [label: documented] Chen, Zaharia and Zou reported this in 2023 and argued that services built on such models should be watched continuously [src: src-chen-zaharia-2023].

## In numbers

Floor 0.9, n = 200, z = 1.96. At 171 passes the high end is 0.897, so it alarms (drill DR-L8b-014); at 172 it is 0.901, so it does not (drill DR-L8b-015). The class's exact binomial sum gives an alarm chance of 0.027 when the true rate is still 0.9, 0.61 at 0.85 and 0.98 at 0.8.

## In code

Uses: `ScoreUncertainty`

```java
package atlas;

/** Score a fixed sample of live requests and raise an alarm when the window is clearly too low. */
public class QualityMonitoring {
    /** The same id is always in or always out, about one in oneIn. */
    public static boolean sampled(String id, int oneIn) {
        return Math.floorMod(id.hashCode(), oneIn) == 0;
    }

    /** Alarm when even the high end of the interval is below the floor. */
    public static boolean qualityMonitoring(boolean[] window, double floor, double z) {
        return ScoreUncertainty.scoreUncertainty(window, z)[1] < floor;
    }

    /** Exact chance that a window of n alarms when each case passes with chance p, 0 < p < 1. */
    public static double alarmChance(int n, double p, double floor, double z) {
        double chance = Math.pow(1 - p, n);
        double sum = 0;
        boolean[] window = new boolean[n];
        for (int k = 0; k <= n; k++) {
            if (qualityMonitoring(window, floor, z)) {
                sum += chance;
            }
            if (k < n) {
                window[k] = true;
                chance *= (double) (n - k) / (k + 1) * p / (1 - p);
            }
        }
        return sum;
    }
}
```

## On the shelf

No NumPy or PyTorch name. On AWS: Amazon CloudWatch can hold the pass rate as a metric and alarm on it; a pointer only.

## Referee

`BkQualityMonitoring`: the Wilson high end written by hand for every window up to 60 cases; more passes never raise an alarm; the alarm chance against every window up to 14 cases and an exact 60-digit sum at 200; the page numbers 0.897, 0.901, 0.027, 0.61 and 0.98.
