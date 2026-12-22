// V1 · 2026-12-21 19:54 CST
// a round trip over d kilometres in fibre takes at least d / 100 milliseconds
static double minRoundTripMs(double km) { return km / 100.0; }
// 4,000 km -> 40.0 ms, however fast the software is
