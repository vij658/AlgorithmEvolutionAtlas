// V1 · 2026-12-21 19:54 CST
// serial fraction s, w workers: the speed-up never passes 1 / s
static double speedup(double s, int workers) { return 1.0 / (s + (1 - s) / workers); }
// s = 0.05: 10 workers -> 6.9, 100 -> 16.8, a million -> 20.0
