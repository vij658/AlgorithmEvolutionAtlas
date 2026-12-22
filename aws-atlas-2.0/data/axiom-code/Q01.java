// V1 · 2026-12-21 19:54 CST
// rate x time = amount, amount / rate = time
static long total(long perSecond, long seconds) { return perSecond * seconds; }
static long secondsNeeded(long amount, long perSecond) { return (amount + perSecond - 1) / perSecond; }   // rounded up
static final long DAY = 24 * 60 * 60;   // 86,400 seconds
// 10,000,000 users x 20 actions a day: 10_000_000L * 20 / DAY = 2,314 with whole-number division (2,314.8 exactly)
