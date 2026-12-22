// V1 · 2026-12-21 19:54 CST
// items inside = arrival rate x time each one spends inside
static double inside(double arrivalsPerSecond, double secondsEach) { return arrivalsPerSecond * secondsEach; }
// 2,000 a second, 0.2 s each -> 400 inside at once: a pool of 300 workers makes the rest queue
