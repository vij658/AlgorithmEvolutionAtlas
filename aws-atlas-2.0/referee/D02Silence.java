// V1 · 2026-12-21 18:45 CST
/**
 * Referee for D02, silence is ambiguous.
 * Model: a caller, a callee and a lossy link on a small clock. Every world is listed: the request lost, fast or slow
 * (possibly duplicated), the callee crashing, quick or slow, the reply lost, fast or slow. The caller waits to a timeout.
 */
public class D02Silence {
    static final int LOST = -1;
    static final int TIMEOUT = 6;
    static long checks = 0;

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL D02 " + what);
            System.exit(1);
        }
        checks++;
    }

    public static void main(String[] args) {
        int[] linkDelays = {LOST, 1, 2, 5};            // how long a message takes, or lost
        int[] workTimes = {LOST, 1, 4};               // how long the callee takes; LOST means it crashed before doing it
        boolean silentDone = false, silentNotDone = false, silentRunning = false, silentTwice = false;
        int worlds = 0;
        for (int req : linkDelays) for (int dup : linkDelays) for (int work : workTimes) for (int reply : linkDelays) {
            worlds++;
            // the clock: the request copies arrive, the callee works once per copy it receives, each finished copy sends a reply
            int[] copies = {req, dup == LOST ? LOST : dup + 1};   // the second copy is a duplicate sent one tick later
            int timesDone = 0, timesDoneByTimeout = 0, firstReplyAt = Integer.MAX_VALUE;
            boolean running = false;
            for (int arrive : copies) {
                if (arrive == LOST || work == LOST) continue;
                int doneAt = arrive + work;
                timesDone++;
                if (doneAt <= TIMEOUT) timesDoneByTimeout++; else running = true;
                if (reply != LOST) firstReplyAt = Math.min(firstReplyAt, doneAt + reply);
            }
            boolean replySeen = firstReplyAt <= TIMEOUT;
            if (replySeen) {
                check(timesDoneByTimeout > 0, "a reply was seen but no work was done");
                continue;
            }
            // silence: the caller sees exactly the same thing in every one of these worlds
            if (timesDoneByTimeout > 0) silentDone = true;
            if (timesDone == 0) silentNotDone = true;
            if (running && timesDoneByTimeout == 0) silentRunning = true;
            if (timesDone >= 2) silentTwice = true;
            checks++;
        }
        check(worlds == 4 * 4 * 3 * 4, "not every world was listed");
        check(silentDone, "no silent world had the work done");
        check(silentNotDone, "no silent world had the work undone");
        check(silentRunning, "no silent world had the work still running");
        check(silentTwice, "no silent world had the work done twice");
        // so any rule that reads silence as done, or as not done, is wrong in some world
        for (boolean ruleSaysDone : new boolean[] {true, false}) {
            boolean wrongSomewhere = ruleSaysDone ? silentNotDone : silentDone;
            check(wrongSomewhere, "the rule silence-means-" + (ruleSaysDone ? "done" : "not-done") + " was never wrong");
        }
        System.out.println("OK D02 checks=" + checks);
    }
}
