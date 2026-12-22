// V1 · 2026-12-21 19:54 CST
// the bill: price x quantity, summed over every metered thing
static double bill(double[] price, double[] quantity) {
    double sum = 0;
    for (int i = 0; i < price.length; i++) sum += price[i] * quantity[i];
    return sum;
}
