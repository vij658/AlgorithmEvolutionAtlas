// V1 · 2026-12-23 15:43 CST
package atlas;

/** Send all of it on every call, or search and send a few passages: compare the bill of a period. */
public class ContextOrRetrieval {
    /** calls x (corpus + question) tokens. */
    public static double longInput(double calls, double corpus, double question, double tokenPrice) {
        return calls * (corpus + question) * tokenPrice;
    }

    /** calls x (k passages of p tokens + question), plus each search, plus re-indexing what changed. */
    public static double retrieval(double calls, int k, double p, double question, double tokenPrice,
            double searchPrice, double changed, double indexPrice) {
        return calls * ((k * p + question) * tokenPrice + searchPrice) + changed * indexPrice;
    }

    /** The corpus size at which the two bills are equal. */
    public static double breakEven(double calls, int k, double p, double tokenPrice, double searchPrice,
            double changed, double indexPrice) {
        return k * p + (calls * searchPrice + changed * indexPrice) / (calls * tokenPrice);
    }

    /** True means retrieve: the corpus does not fit the window, or the long input costs more. */
    public static boolean contextOrRetrieval(double window, double calls, double corpus, int k, double p,
            double question, double tokenPrice, double searchPrice, double changed, double indexPrice) {
        return corpus + question > window
                || longInput(calls, corpus, question, tokenPrice)
                > retrieval(calls, k, p, question, tokenPrice, searchPrice, changed, indexPrice);
    }

    /** The price of one input token, from the machine that serves it. */
    public static double tokenPrice(double pricePerSecond, int b, double f, double c, double busy) {
        return CostPerToken.costPerToken(pricePerSecond, b, f, c, busy);
    }
}
