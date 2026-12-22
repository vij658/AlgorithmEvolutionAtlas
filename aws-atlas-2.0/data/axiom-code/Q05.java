// V1 · 2026-12-21 19:54 CST
// every part is needed: availabilities multiply
static double series(double... a) { double up = 1; for (double x : a) up *= x; return up; }
// three parts of 0.999 -> 0.997 (about 26 hours of downtime a year)
