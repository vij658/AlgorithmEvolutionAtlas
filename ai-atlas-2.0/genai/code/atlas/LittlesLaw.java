// V1 · 2026-12-23 14:38 CST
package atlas;

public class LittlesLaw {
    /** Long-run average number inside, from the arrival rate and the average stay. */
    public static double littlesLaw(double arrivalRate, double meanStay) {
        if (arrivalRate < 0 || meanStay < 0) throw new IllegalArgumentException("need rate, stay >= 0");
        return arrivalRate * meanStay;
    }
}
