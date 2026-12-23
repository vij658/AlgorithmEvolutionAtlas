// V1 · 2026-12-23 14:59 CST
package atlas;

/** A table with one trained vector per position, added to the token vectors. */
public class LearnedPositions {
    /** table is (maxLength x d); a longer input has no row and is refused. */
    public static double[][] learnedPositions(double[][] x, double[][] table) {
        return PositionalEncoding.add(x, table);
    }
}
