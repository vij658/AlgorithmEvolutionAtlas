// V1 · 2026-12-21 19:54 CST
// one server: mean time in the system = 1 / (service rate - arrival rate)
static double meanTime(double service, double arrival) { return 1.0 / (service - arrival); }
// service 100 a second: arrival 50 -> 0.02 s, arrival 90 -> 0.1 s, arrival 99 -> 1.0 s
