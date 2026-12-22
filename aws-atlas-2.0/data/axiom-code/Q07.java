// V1 · 2026-12-21 19:54 CST
// a request that waits for n calls is fast only if all n are fast
static double slowChance(double p, int n) { return 1 - Math.pow(1 - p, n); }
// p = 0.01, n = 100 -> 0.634: about two requests in three
