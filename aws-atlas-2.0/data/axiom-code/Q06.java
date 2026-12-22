// V1 · 2026-12-21 19:54 CST
// any one copy is enough: the unavailabilities multiply (independent copies only)
static double parallel(double... a) { double down = 1; for (double x : a) down *= (1 - x); return 1 - down; }
// two copies of 0.99 -> 1 - 0.01 * 0.01 = 0.9999
