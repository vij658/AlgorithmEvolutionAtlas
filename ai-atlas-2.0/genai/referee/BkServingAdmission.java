// V1 · 2026-12-23 15:52 CST
import atlas.KvCacheSize;
import atlas.ServingAdmission;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Model: a ledger. Each queued request carries its worst case, (prompt + maxNew) tokens times the bytes of one
// token counted coordinate by coordinate; the ledger admits the longest run from the head of the queue whose
// sum fits what is left of the budget. Then a token-by-token run grows each admitted cache by its real length.
// 1. offer() refuses exactly the requests whose worst case is over the budget.
// 2. servingAdmission(), reserved() and queued() equal the ledger over seeded streams of offers, admissions
//    and releases, and reserved() never passes the budget.
// 3. Admitted requests never run out: their real caches, grown one token at a time, stay within the budget.
// 4. A broken variant that reserves only the prompt does run out on some seeded stream: item 3 can fail.
// 5. Page numbers: 131072 bytes a token, 262144000 a request, 61 admitted, 101 with answers of 200.
// Left out: what a real server does with a refused request.
public class BkServingAdmission {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-serving-admission " + what);
            System.exit(1);
        }
        checks++;
    }

    static long tokenBytes(int layers, int heads, int width, int bits) {
        long bitsTotal = 0;
        for (int l = 0; l < layers; l++) {
            for (int h = 0; h < heads; h++) {
                for (int kv = 0; kv < 2; kv++) {
                    for (int c = 0; c < width; c++) {
                        bitsTotal += bits;
                    }
                }
            }
        }
        return (bitsTotal + 7) / 8;
    }

    /** Peak bytes held when requests (prompt, real answer) enter together and each grows one token a step. */
    static long peak(List<int[]> admitted, long perToken) {
        long peak = 0;
        for (int step = 0; ; step++) {
            long held = 0;
            boolean growing = false;
            for (int[] a : admitted) {
                int tokens = a[0] + Math.min(step, a[1]);
                held += tokens * perToken;
                growing |= step < a[1];
            }
            peak = Math.max(peak, held);
            if (!growing) {
                return peak;
            }
        }
    }

    static int ranOut = 0;

    public static void main(String[] args) {
        Random r = new Random(12345L);
        for (int run = 0; run < 3000; run++) {
            int layers = 1 + r.nextInt(2), heads = 1 + r.nextInt(2), width = 1 + r.nextInt(4), bits = 8 * (1 + r.nextInt(2));
            long per = tokenBytes(layers, heads, width, bits);
            long budget = per * (5 + r.nextInt(60));
            ServingAdmission s = new ServingAdmission(budget, layers, heads, width, bits);
            List<long[]> queue = new ArrayList<>();
            List<long[]> running = new ArrayList<>();
            List<int[]> real = new ArrayList<>();
            List<int[]> promptOnly = new ArrayList<>();
            long reserved = 0, promptReserved = 0;
            for (int op = 0; op < 40; op++) {
                int kind = r.nextInt(3);
                if (kind == 0) {
                    int prompt = 1 + r.nextInt(20), maxNew = 1 + r.nextInt(20);
                    long worst = (long) (prompt + maxNew) * per;
                    check(s.worstBytes(prompt, maxNew) == worst, "worst case");
                    int id = s.offer(prompt, maxNew);
                    check((id < 0) == (worst > budget), "refuse only what can never fit");
                    if (id >= 0) {
                        queue.add(new long[] {id, worst, prompt, maxNew});
                    }
                    if (prompt * per <= budget - promptReserved && ranOut == 0) {
                        promptReserved += prompt * per;
                        promptOnly.add(new int[] {prompt, 1 + r.nextInt(maxNew)});
                        if (peak(promptOnly, per) > budget) {
                            ranOut++;
                        }
                    }
                } else if (kind == 1) {
                    int want = 0;
                    while (!queue.isEmpty() && reserved + queue.get(0)[1] <= budget) {
                        long[] q = queue.remove(0);
                        reserved += q[1];
                        running.add(q);
                        real.add(new int[] {(int) q[2], 1 + r.nextInt((int) q[3])});
                        want++;
                    }
                    check(s.servingAdmission() == want, "admitted");
                    check(peak(real, per) <= budget, "admitted never run out");
                } else if (!running.isEmpty()) {
                    int k = r.nextInt(running.size());
                    long[] q = running.remove(k);
                    real.remove(k);
                    reserved -= q[1];
                    s.release((int) q[0]);
                }
                check(s.reserved() == reserved && reserved <= budget, "reserved");
                check(s.queued() == queue.size(), "queued");
            }
        }
        check(ranOut > 0, "prompt-only reservation runs out");
        long per = KvCacheSize.kvCacheSize(32, 8, 128, 1, 16);
        check(per == 131072 && tokenBytes(32, 8, 128, 16) == 131072, "page bytes a token");
        ServingAdmission page = new ServingAdmission(16_000_000_000L, 32, 8, 128, 16);
        check(page.worstBytes(1000, 1000) == 262_144_000L, "page worst");
        for (int i = 0; i < 1000; i++) {
            page.offer(1000, 1000);
        }
        int admitted = page.servingAdmission();
        check(admitted == 61 && 61L * 262_144_000L <= 16_000_000_000L && 62L * 262_144_000L > 16_000_000_000L, "page 61");
        ServingAdmission tight = new ServingAdmission(16_000_000_000L, 32, 8, 128, 16);
        for (int i = 0; i < 1000; i++) {
            tight.offer(1000, 200);
        }
        int fewer = tight.servingAdmission();
        check(fewer == 101, "page 101");
        System.out.println("OK B-serving-admission checks=" + checks);
        if (args.length > 0) {
            System.out.println(per + " " + page.worstBytes(1000, 1000) + " " + admitted + " " + fewer + " ranOut " + ranOut);
        }
    }
}
