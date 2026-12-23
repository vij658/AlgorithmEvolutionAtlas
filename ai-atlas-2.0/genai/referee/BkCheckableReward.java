// V1 · 2026-12-23 16:10 CST
import atlas.AnswerReinforcement;
import atlas.CheckableReward;
import java.util.Arrays;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Model: a second reader of the marked result (a greedy pattern that keeps what follows the last mark,
// then strips white space by hand), and the pass chance as a sum over the answers that pass.
// 1. On 50000 seeded strings built from marks, numbers, steps and white space, the reward is 1 exactly
//    when the second reader finds the expected result.
// 2. The page: the three answers score 1, 0, 0; P(pass) is 0.2; the exact gradient is
//    (0.16, -0.10, -0.06), to 1e-12; the right number with no mark earns 0; wrong steps with a right
//    marked end earn 1.
// 3. On seeded cases the expected reward equals P(pass) and the exact gradient p (r - P) raises every
//    passing answer and lowers every failing one (when some pass and some fail).
// 4. If nothing passes, training leaves every score exactly as it was.
// 5. Training on draws only ever moves the pass chance up: with rewards 0 or 1 and one passing answer,
//    each batch leaves it unchanged or raises it, and 200 seeded batches of 8 raise it.
public class BkCheckableReward {
    static int checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-checkable-reward " + what);
            System.exit(1);
        }
        checks++;
    }

    static final Pattern LAST = Pattern.compile("(?s).*Answer: (.*)");

    static String second(String answer) {
        Matcher m = LAST.matcher(answer);
        if (!m.matches()) {
            return null;
        }
        String s = m.group(1);
        int a = 0;
        int b = s.length();
        while (a < b && s.charAt(a) <= ' ') {
            a++;
        }
        while (b > a && s.charAt(b - 1) <= ' ') {
            b--;
        }
        return s.substring(a, b);
    }

    public static void main(String[] args) {
        String[] pieces = {"Answer: ", "408", "398", " ", "\n", "12 * 34 = ", "step", "Answer:", "408 "};
        Random r = new Random(12345L);
        int passed = 0;
        for (int trial = 0; trial < 50000; trial++) {
            StringBuilder b = new StringBuilder();
            for (int k = r.nextInt(6); k > 0; k--) {
                b.append(pieces[r.nextInt(pieces.length)]);
            }
            String answer = b.toString();
            double want = "408".equals(second(answer)) ? 1 : 0;
            check(CheckableReward.checkableReward(answer, "408") == want, "reward of [" + answer + "]");
            passed += (int) want;
        }
        check(passed > 1000 && passed < 49000, "the strings did not test both outcomes: " + passed);

        String[] answers = {"12 * 34 = 408\nAnswer: 408", "Answer: 398", "408"};
        double[] rewards = CheckableReward.rewards(answers, "408");
        check(Arrays.equals(rewards, new double[] {1, 0, 0}), "rewards 1, 0, 0");
        double[] theta = {Math.log(0.2), Math.log(0.5), Math.log(0.3)};
        double[] p = AnswerReinforcement.policy(theta);
        check(Math.abs(AnswerReinforcement.expected(p, rewards) - 0.2) < 1e-12, "P(pass) 0.2");
        double[] g = AnswerReinforcement.exactGradient(theta, rewards);
        check(Math.abs(g[0] - 0.16) < 1e-12 && Math.abs(g[1] + 0.10) < 1e-12 && Math.abs(g[2] + 0.06) < 1e-12,
                "gradient (0.16, -0.10, -0.06)");
        check(CheckableReward.checkableReward("12 * 34 = 398\nAnswer: 408", "408") == 1, "wrong steps, right end");

        for (int trial = 0; trial < 2000; trial++) {
            int n = 2 + r.nextInt(5);
            double[] th = new double[n];
            double[] reward = new double[n];
            double pass = 0;
            boolean some = false;
            boolean none = true;
            double[] q;
            for (int a = 0; a < n; a++) {
                th[a] = 2 * r.nextDouble() - 1;
                reward[a] = r.nextBoolean() ? 1 : 0;
            }
            q = AnswerReinforcement.policy(th);
            for (int a = 0; a < n; a++) {
                if (reward[a] == 1) {
                    pass += q[a];
                    some = true;
                } else {
                    none = false;
                }
            }
            check(Math.abs(AnswerReinforcement.expected(q, reward) - pass) < 1e-12, "expected reward is P(pass)");
            if (some && !none) {
                double[] gr = AnswerReinforcement.exactGradient(th, reward);
                for (int a = 0; a < n; a++) {
                    check(reward[a] == 1 ? gr[a] > 0 : gr[a] < 0, "a passing answer lowered or a failing one raised");
                }
            }
        }

        double[][] u = new double[200][8];
        for (double[] b : u) {
            for (int k = 0; k < 8; k++) {
                b[k] = r.nextDouble();
            }
        }
        String[] wrong = {"Answer: 1", "Answer: 2", "3"};
        check(Arrays.equals(CheckableReward.train(theta, wrong, "408", u, 0.5), theta), "nothing passes, yet scores moved");

        double[] now = theta.clone();
        double before = AnswerReinforcement.policy(now)[0];
        for (double[] batch : u) {
            now = CheckableReward.train(now, answers, "408", new double[][] {batch}, 0.5);
            double after = AnswerReinforcement.policy(now)[0];
            check(after >= before - 1e-15, "a batch lowered the pass chance");
            before = after;
        }
        check(before > 0.2, "200 batches did not raise the pass chance");
        System.out.println("OK B-checkable-reward checks=" + checks);
        if (args.length > 0) {
            System.out.println("pass chance after 200 batches: " + before + "; strings that passed: " + passed);
        }
    }
}
