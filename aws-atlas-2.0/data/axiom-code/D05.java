// V1 · 2026-12-21 19:54 CST
// n copies, a write goes to w of them, a read asks r of them: they share a copy when r + w > n
static boolean mustOverlap(int n, int r, int w) { return r + w > n; }
// n = 5: w = 3 and r = 3 overlap (6 > 5); w = 2 and r = 3 may miss each other (5 is not more than 5)
