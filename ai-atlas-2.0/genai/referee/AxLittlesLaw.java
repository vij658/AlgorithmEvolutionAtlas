// V1 · 2026-12-23 14:38 CST
/* Model: time in ticks. In each of the first 5 ticks nobody, one item or two items arrive, each with a stay of
 * 1 to 3 ticks; the run ends when the last has left. All schedules are tried, in exact integers.
 * 1 counting who is inside, tick by tick, gives the same total as adding up the stays; so the average inside
 * equals the arrival rate times the mean stay; 2 the class agrees; 3 cut short while items are still inside,
 * the two totals differ by exactly the unfinished time; 4 when arrivals outrun departures the average inside
 * keeps growing with the window, so there is no long-run value; 5 the worked numbers of the page. */
import atlas.LittlesLaw;

public class AxLittlesLaw {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) { System.out.println("FAIL A-littles-law " + what); System.exit(1); }
        checks++;
    }

    public static void main(String[] args) {
        int[][] choice = {{}, {1}, {2}, {3}, {1, 1}, {1, 2}, {1, 3}, {2, 1}, {2, 2}, {2, 3}, {3, 1}, {3, 2}, {3, 3}};
        int slots = 5, total = 1;
        for (int i = 0; i < slots; i++) total *= choice.length;
        boolean cutDiffers = false;
        for (int code = 0; code < total; code++) {
            int[] inside = new int[slots + 3];
            int count = 0, stays = 0, x = code, late = 0;
            for (int t = 0; t < slots; t++, x /= choice.length) {
                for (int s : choice[x % choice.length]) {
                    count++;
                    stays += s;
                    for (int u = t; u < t + s; u++) inside[u]++;
                    late += Math.max(0, t + s - slots);
                }
            }
            int area = 0, cut = 0;
            for (int u = 0; u < inside.length; u++) {
                area += inside[u];
                if (u < slots) cut += inside[u];
            }
            check(area == stays, "area and stays differ, schedule " + code);
            check(stays - cut == late, "cut window, schedule " + code);
            if (late > 0) cutDiffers = true;
            if (count > 0) {
                double window = inside.length;
                double l = LittlesLaw.littlesLaw(count / window, (double) stays / count);
                check(Math.abs(l - area / window) <= 1e-12 * Math.max(1, l), "class, schedule " + code);
            }
        }
        check(cutDiffers, "no window was ever cut");

        // two arrive per tick, one can leave per tick: the queue never stops growing
        double previous = 0;
        for (int window = 100; window <= 1600; window *= 2) {
            long queue = 0, area = 0;
            for (int t = 0; t < window; t++) {
                queue += 2;
                area += queue;
                queue -= 1;
            }
            double average = (double) area / window;
            check(average == (window + 3) / 2.0, "growing average at " + window);
            check(average > previous * 1.9, "average stopped growing");
            previous = average;
        }
        check(LittlesLaw.littlesLaw(5, 2) == 10, "page");
        check(LittlesLaw.littlesLaw(5, 4) == 20, "page slower");
        System.out.println("OK A-littles-law checks=" + checks);
    }
}
