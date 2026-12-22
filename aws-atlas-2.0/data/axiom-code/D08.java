// V1 · 2026-12-21 19:54 CST
// m keys into n buckets: about m / n each; one hot key stays in one bucket
static int bucket(String key, int n) { return Math.floorMod(key.hashCode(), n); }
// 1,000,000 keys into 100 buckets: about 10,000 each; a key with 30% of the traffic still loads one bucket
