// V1 · 2026-12-21 19:54 CST
// same start, same operations, same order -> same state
static long apply(long state, long[] ops) { for (long op : ops) state = state * 2 + op; return state; }
// apply(0, {1, 2}) = 4 but apply(0, {2, 1}) = 5: a different order, a different state
