// V1 · 2026-12-21 19:54 CST
// n parts, each failing with probability p in a period
static double expectedFailures(double p, int n) { return n * p; }
static double noneFail(double p, int n) { return Math.pow(1 - p, n); }
// p = 0.0001, n = 10,000 -> 1 failure expected, and only a 37% chance that none fails
