<!-- V1 · 2026-12-23 16:33 CST -->
# PR-P8-010 · The score fell after the supplier changed

## The ask

An assistant passed about 92 percent of a checked sample before its model supplier changed something. Pick about one in 50 live requests, always the same ones for the same request id, and score them. Keep a window of 200 scored requests and raise an alarm when even the high end of its 95 percent interval is below a floor of 90 percent. Where exactly does the alarm start, how often does it fire by mistake when the true rate is 92 percent, and how often does it catch a fall to 84 percent?

## The walk

B-quality-monitoring takes the sample by a hash of the request id, so a rerun picks the same requests, and judges the window with the Wilson interval of B-score-uncertainty. It alarms only when the whole interval is below the floor, so a window that is merely unlucky does not page anyone.

## The answer

```java
import atlas.*;

public class LiveWatch {
    public static void main(String[] args) {
        int in = 0;
        for (int i = 0; i < 10000; i++) {
            in += QualityMonitoring.sampled("req-" + i, 50) ? 1 : 0;
        }
        System.out.println(in + " of 10000 requests sampled");
        System.out.println("same id again: " + (QualityMonitoring.sampled("req-7", 50) == QualityMonitoring.sampled("req-7", 50)));
        boolean[] low = new boolean[200];
        boolean[] near = new boolean[200];
        for (int i = 0; i < 200; i++) {
            low[i] = i < 171;
            near[i] = i < 172;
        }
        System.out.println("171 of 200 alarms: " + QualityMonitoring.qualityMonitoring(low, 0.9, 1.96));
        System.out.println("172 of 200 alarms: " + QualityMonitoring.qualityMonitoring(near, 0.9, 1.96));
        System.out.printf("false alarm chance at a true 0.92: %.4f%n", QualityMonitoring.alarmChance(200, 0.92, 0.9, 1.96));
        System.out.printf("caught chance at a true 0.84: %.4f%n", QualityMonitoring.alarmChance(200, 0.84, 0.9, 1.96));
        System.out.printf("caught chance at a true 0.88: %.4f%n", QualityMonitoring.alarmChance(200, 0.88, 0.9, 1.96));
    }
}
```

One in 50 of 10000 requests is 200 expected (drill DR-P8-019). The hash picks 198, close to that, and the same id is always picked or always left out, so the program prints true for it.

The alarm starts at 171 passes in 200. The high end of the interval is 0.8971 there (drill DR-L8b-014), below the floor, and 0.9013 at 172 (drill DR-L8b-015), above it; the program prints true and then false. So the alarm fires at a window score of 85.5 percent, well under the floor of 90. That gap is the price of not paging people for noise.

The program then counts, exactly over every possible window, how often the alarm fires. At a true rate of 0.92 it fires by mistake with a chance of 0.0014 per window. At a true rate of 0.84, a fall of eight points, it fires with a chance of 0.7463: about three windows in four catch it. A fall to 88 percent is caught by one window with a chance of only 0.1632, the last line the program prints. To see smaller falls, use a larger window, which takes longer to fill, or compare the live sample with the same requests scored on the old setup, as B-paired-comparison-eval does for the fixed set.
