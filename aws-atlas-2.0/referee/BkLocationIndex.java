// V1 · 2026-12-22 12:26 CST
import java.util.*;

/**
 * Referee for B-location-index. The page: interleave the bits of longitude and latitude into one code, 5 bits to a character; five
 * characters give 13 bits of longitude and 12 of latitude, and on an Earth 40,075 km round a cell is 4.9 km on a side at the equator
 * (4.892 km); six characters give a cell 1.2 km wide and 0.6 km tall; choose the length so that the smaller side of a cell is at least the
 * search radius, then the rider's cell and its 8 neighbours cover the whole circle; two points on either side of a big edge (the equator,
 * longitude 180) are close but their codes share no prefix, so the neighbours must be computed, never guessed from the prefix; 300,000
 * drivers reporting every 4 s are 75,000 writes a second, and 300,000 x 10,000 requests are 3,000,000,000 distance checks; the cells
 * around a cell number 3^d - 1, 8 on a map and 59,048 in 10 dimensions. Its example code is "9q8yy".
 * Models. A code is built the standard way (longitude bit first, base 32 alphabet 0123456789bcdefghjkmnpqrstuvwxyz); the two published
 * examples ezs42 (42.6, -5.6) and u4pruydqqvj (57.64911, 10.40744) must come out. Distances use the flat model of the page: a degree is
 * 40,075 / 360 = 111.32 km, and a degree of longitude is that times cos(latitude).
 *
 * Worked out by hand before any run:
 *  1. Sizes. Five characters = 25 bits: 13 of longitude (positions 0, 2, ..., 24) and 12 of latitude: a cell is 360 / 8,192 = 0.043945
 *     degrees wide and 180 / 4,096 = 0.043945 tall: 40,075 / 8,192 = 4.8920 km (the page's 4.892) wide at the equator, 20,037.5 / 4,096 =
 *     4.8920 km tall. Six characters = 30 bits: 15 and 15: 360 / 32,768 x 111.32 = 1.2230 km wide, 180 / 32,768 x 111.32 = 0.6115 km
 *     tall, the page's "1.2 wide, 0.6 tall". A cell narrows to the east-west with cos(latitude): w = 4.8920 cos(lat).
 *  2. The nine cells. A rider anywhere in a cell has every point within r km inside the block of 3 x 3 cells if w >= r and h >= r (the block
 *     reaches a whole cell beyond each edge). For r = 2: w >= 2 needs cos(lat) >= 2 / 4.8920 = 0.40883, lat <= 65.87 degrees (the height
 *     4.892 is enough everywhere). So: at 60 degrees w = 2.446 and nothing is ever missed; at 65 degrees w = 2.067, no miss; at 66 degrees w =
 *     1.990 < 2 and a rider at the east edge with a driver 2 km east is missed (x = w + 2 = 3.990 beyond the block's edge 2w = 3.979). At 70
 *     degrees w = 1.673: the share of random (rider, driver) pairs missed is, by the disc's segment beyond c (S(c) = (r^2 arccos(c / r) -
 *     c sqrt(r^2 - c^2)) / (pi r^2), 0.039 at c = 1.673, 0 at c = 2) integrated over where the rider stands, 2 / w x (the integral of S from
 *     w to r): about 2 / 1.673 x 0.0038 = 0.0046 (the range 0.002 to 0.01); the simulation must agree with the integral within 6 sqrt(p / N).
 *  3. Prefixes. A character holds 5 bits and the longitude bits sit at even positions: character 1 has 3 longitude bits, 2 has 2, 3 has 3,
 *     4 has 2, 5 has 3. Cells i and i + 1 in a row (13-bit i) differ in the last character unless adding 1 carries: into character 4 when
 *     (i + 1) is a multiple of 8, into character 3 when it is a multiple of 32, into character 2 when a multiple of 256, into character 1 when
 *     a multiple of 1,024. Over the 8,191 pairs i = 0 .. 8,190 that is 1,023, 255, 31 and 7 multiples, so the east neighbour shares exactly
 *     0, 1, 2, 3, 4 characters in 7, 24, 224, 768, 7,168 of the pairs: a prefix of 4 characters finds the east neighbour only in 7 of 8
 *     cases. The pair that wraps (8,191 and 0, across longitude 180) shares 0. Points 2 m apart on either side of the equator, of longitude
 *     0 and of longitude 180 share 0 characters (the first bit of latitude, of longitude, of longitude flips).
 *  4. The arithmetic: 300,000 / 4 = 75,000; 300,000 x 10,000 = 3 x 10^9; 3^2 - 1 = 8; 3^10 - 1 = 59,048.
 *  5. Area. Every cell of one code length spans the same degrees (0.043945 both ways for five characters), so its flat area is
 *     4.892 x 4.892 cos(lat) km2 = 23.93 km2 at the equator, half of that at 60 degrees (cos 60 = 0.5) and 0.342 of it at 70 (8.18 km2).
 *     The page said "cells are equal in area", which is false for these codes: equal in degrees, not in area.
 * Correction after the first run, which matched every figure above except one: the share missed at 70 degrees measured 0.0061 against the
 * 0.0046 of item 2. The formula was right; the number was a slip in my rough integral (0.0038). Near c = r the segment is
 * S = 0.2122 h^1.5 with h = r - c, so the integral from w to r is 0.2122 x 0.4 x 0.327^2.5 = 0.0052 (0.0051 exactly) and the share
 * is 2 / 1.673 x 0.0051 = 0.0061. The range 0.002 to 0.01 and the 6-sigma agreement were set before the run and were not moved.
 * Not modelled: hexagon cells (H3), crowded cells and hot keys (D08), the pole caps, great-circle distance, a real table with prefix queries.
 */
public class BkLocationIndex {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();   // measured values, shown only when the class is run with an argument

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-location-index " + why);
            System.exit(1);
        }
    }

    static boolean near(double got, double want, double within) { return Math.abs(got - want) <= within; }

    static final String B32 = "0123456789bcdefghjkmnpqrstuvwxyz";
    static final double KM = 40075.0 / 360;   // km in a degree (20,037.5 / 180 is the same)

    static int lonBits(int chars) { return (5 * chars + 1) / 2; }

    static int latBits(int chars) { return 5 * chars / 2; }

    /** The column and the row of the cell that holds the point. */
    static long[] cell(double lat, double lon, int chars) {
        int lb = lonBits(chars), tb = latBits(chars);
        long i = (long) Math.floor((lon + 180) / 360 * (1L << lb)), j = (long) Math.floor((lat + 90) / 180 * (1L << tb));
        i = Math.max(0, Math.min((1L << lb) - 1, i));
        j = Math.max(0, Math.min((1L << tb) - 1, j));
        return new long[]{i, j};
    }

    /** Interleave the bits, longitude first, and write them 5 at a time in base 32. */
    static String code(long i, long j, int chars) {
        int lb = lonBits(chars), tb = latBits(chars), bits = 5 * chars;
        StringBuilder sb = new StringBuilder();
        int v = 0;
        for (int b = 0; b < bits; b++) {
            int bit = (b % 2 == 0) ? (int) ((i >> (lb - 1 - b / 2)) & 1) : (int) ((j >> (tb - 1 - b / 2)) & 1);
            v = (v << 1) | bit;
            if (b % 5 == 4) {
                sb.append(B32.charAt(v));
                v = 0;
            }
        }
        return sb.toString();
    }

    static String encode(double lat, double lon, int chars) {
        long[] c = cell(lat, lon, chars);
        return code(c[0], c[1], chars);
    }

    /** The column and the row of a code. */
    static long[] index(String s) {
        long i = 0, j = 0;
        int b = 0;
        for (char ch : s.toCharArray()) {
            int v = B32.indexOf(ch);
            for (int k = 4; k >= 0; k--) {
                int bit = (v >> k) & 1;
                if (b % 2 == 0) i = (i << 1) | bit; else j = (j << 1) | bit;
                b++;
            }
        }
        return new long[]{i, j};
    }

    /** {south, north, west, east} in degrees. */
    static double[] bounds(String s) {
        int chars = s.length();
        long[] ij = index(s);
        double dLon = 360.0 / (1L << lonBits(chars)), dLat = 180.0 / (1L << latBits(chars));
        return new double[]{-90 + ij[1] * dLat, -90 + (ij[1] + 1) * dLat, -180 + ij[0] * dLon, -180 + (ij[0] + 1) * dLon};
    }

    static int shared(String a, String b) {
        int k = 0;
        while (k < a.length() && k < b.length() && a.charAt(k) == b.charAt(k)) k++;
        return k;
    }

    /** The share of (rider in the cell, driver within r km) pairs whose driver is outside the rider's cell and its 8 neighbours. */
    static double miss(double w, double h, double r, int samples, Random rnd) {
        long out = 0;
        for (int s = 0; s < samples; s++) {
            double xr = rnd.nextDouble() * w, yr = rnd.nextDouble() * h, dx, dy;
            do {
                dx = (2 * rnd.nextDouble() - 1) * r;
                dy = (2 * rnd.nextDouble() - 1) * r;
            } while (dx * dx + dy * dy > r * r);
            double x = xr + dx, y = yr + dy;
            if (x < -w || x > 2 * w || y < -h || y > 2 * h) out++;
        }
        return out / (double) samples;
    }

    /** The same by the formula: (2 / w) times the integral from w to r of the disc's segment beyond c (Simpson). The height is enough. */
    static double missFormula(double w, double r) {
        if (w >= r) return 0;
        int steps = 20000;
        double step = (r - w) / steps, sum = 0;
        for (int k = 0; k <= steps; k++) {
            double c = w + k * step;
            double s = (r * r * Math.acos(Math.min(1, c / r)) - c * Math.sqrt(Math.max(0, r * r - c * c))) / (Math.PI * r * r);
            sum += s * (k == 0 || k == steps ? 1 : (k % 2 == 1 ? 4 : 2));
        }
        return 2 / w * sum * step / 3;
    }

    public static void main(String[] args) {
        // 1. the codes, and the cell sizes
        need(encode(42.6, -5.6, 5).equals("ezs42") && encode(57.64911, 10.40744, 11).equals("u4pruydqqvj"),
                "the published examples should come out: ezs42 and u4pruydqqvj, but " + encode(42.6, -5.6, 5) + " and " + encode(57.64911, 10.40744, 11));
        String sf = encode(37.7749, -122.4194, 5);
        double[] sfBox = bounds("9q8yy");
        need(sf.equals("9q8yy") && sfBox[0] <= 37.7749 && 37.7749 <= sfBox[1] && sfBox[2] <= -122.4194 && -122.4194 <= sfBox[3],
                "the page's example 9q8yy should hold San Francisco (37.7749, -122.4194), but the code is " + sf);
        boolean roundTrip = true;
        Random rnd = new Random(2026);
        for (int n = 0; n < 20000; n++) {
            double lat = -90 + 180 * rnd.nextDouble(), lon = -180 + 360 * rnd.nextDouble();
            int chars = 1 + rnd.nextInt(8);
            String s = encode(lat, lon, chars);
            double[] b = bounds(s);
            if (!(b[0] <= lat && lat <= b[1] && b[2] <= lon && lon <= b[3]) || !encode((b[0] + b[1]) / 2, (b[2] + b[3]) / 2, chars).equals(s)) roundTrip = false;
        }
        need(roundTrip, "a point should lie in the cell of its code, and the centre of that cell should give the same code");
        double[] b5 = bounds(encode(0.01, 0.01, 5)), b6 = bounds(encode(0.01, 0.01, 6));
        double w5 = (b5[3] - b5[2]) * KM, h5 = (b5[1] - b5[0]) * KM, w6 = (b6[3] - b6[2]) * KM, h6 = (b6[1] - b6[0]) * KM;
        need(lonBits(5) == 13 && latBits(5) == 12 && lonBits(6) == 15 && latBits(6) == 15, "5 characters should be 13 + 12 bits and 6 characters 15 + 15");
        need(near(w5, 4.892, 0.001) && near(h5, 4.892, 0.001) && near(w6, 1.223, 0.001) && near(h6, 0.6115, 0.001),
                "cells: 4.892 by 4.892 km and 1.223 by 0.6115 km, but " + w5 + " by " + h5 + " and " + w6 + " by " + h6);
        notes.append(String.format("codes: ezs42 and u4pruydqqvj come out; (37.7749, -122.4194) is %s; 5 characters %.4f x %.4f km, 6 characters %.4f x %.4f km at the equator%n", sf, w5, h5, w6, h6));

        // 2. the nine cells hold a circle of radius 2 km only while the cell is at least 2 km wide
        final double r = 2.0;
        double w0 = w5, edge = Math.toDegrees(Math.acos(r / w0));
        need(near(edge, 65.87, 0.02), "the widest search the 9 cells can hold shrinks to 2 km at latitude 65.87 degrees, but " + edge);
        double[] lats = {60, 65, 66, 70};
        double[] width = new double[4];
        for (int k = 0; k < 4; k++) width[k] = w0 * Math.cos(Math.toRadians(lats[k]));
        need(near(width[0], 2.446, 0.001) && near(width[1], 2.067, 0.001) && near(width[2], 1.990, 0.001) && near(width[3], 1.673, 0.001),
                "cell widths at 60, 65, 66, 70 degrees: 2.446, 2.067, 1.990, 1.673, but " + Arrays.toString(width));
        // a rider at the east edge, a driver exactly r east: inside the block only if the cell is at least r wide
        boolean edge65 = (width[1] + r) <= 2 * width[1], edge66 = (width[2] + r) <= 2 * width[2];
        need(edge65 && !edge66, "a driver 2 km east of a rider at the east edge should be found at 65 degrees and missed at 66");
        Random mc = new Random(99);
        final int N = 4_000_000;
        double miss60 = miss(width[0], h5, r, N, mc), miss70 = miss(width[3], h5, r, N, mc);
        double formula70 = missFormula(width[3], r);
        need(miss60 == 0.0 && missFormula(width[0], r) == 0.0, "at 60 degrees no driver within 2 km is ever outside the 9 cells, but " + miss60);
        need(formula70 > 0.002 && formula70 < 0.01 && near(miss70, formula70, 6 * Math.sqrt(formula70 / N) + 0.00005),
                "at 70 degrees the share missed should match the formula (" + formula70 + "), but " + miss70);
        notes.append(String.format("2 km search with 5 characters: cell widths %.3f %.3f %.3f %.3f km at 60, 65, 66, 70 degrees; limit %.2f degrees; share of pairs missed at 60: %.5f, at 70: %.5f by simulation, %.5f by the formula%n",
                width[0], width[1], width[2], width[3], edge, miss60, miss70, formula70));

        // cells are equal in degrees, not in area: the flat area of one five-character cell at three latitudes
        boolean sameDegrees = true;
        Random rd = new Random(7);
        for (int n = 0; n < 5000; n++) {
            double[] bb = bounds(encode(-89 + 178 * rd.nextDouble(), -179 + 358 * rd.nextDouble(), 5));
            if (!near(bb[3] - bb[2], 360.0 / 8192, 1e-9) || !near(bb[1] - bb[0], 180.0 / 4096, 1e-9)) sameDegrees = false;
        }
        double[] areaAt = new double[3], atLat = {0.01, 60.0, 70.0};
        for (int k = 0; k < 3; k++) {
            double[] bb = bounds(encode(atLat[k], 10, 5));
            areaAt[k] = (bb[3] - bb[2]) * KM * Math.cos(Math.toRadians((bb[0] + bb[1]) / 2)) * (bb[1] - bb[0]) * KM;
        }
        need(sameDegrees && near(areaAt[0], 23.93, 0.02) && near(areaAt[1] / areaAt[0], 0.5, 0.01) && near(areaAt[2] / areaAt[0], 0.342, 0.01),
                "every cell should span the same degrees, with 23.93 km2 at the equator, half of it at 60 degrees and 0.342 of it at 70, but " + sameDegrees + " " + Arrays.toString(areaAt));
        notes.append(String.format("all 5-character cells span 0.043945 degrees both ways; flat area %.2f km2 at the equator, %.2f at 60 degrees, %.2f at 70%n", areaAt[0], areaAt[1], areaAt[2]));

        // 3. prefixes: the east neighbour of a cell, and the big edges
        int[] byShared = new int[6];
        final long row = 2000;
        for (long i = 0; i <= 8190; i++) byShared[shared(code(i, row, 5), code(i + 1, row, 5))]++;
        need(Arrays.equals(Arrays.copyOf(byShared, 5), new int[]{7, 24, 224, 768, 7168}) && byShared[5] == 0,
                "the east neighbour should share 0, 1, 2, 3, 4 characters in 7, 24, 224, 768, 7,168 of 8,191 pairs, but " + Arrays.toString(byShared));
        need(shared(code(8191, row, 5), code(0, row, 5)) == 0, "the cells either side of longitude 180 should share no character");
        int equator = shared(encode(0.00001, 10, 5), encode(-0.00001, 10, 5)), anti = shared(encode(10, 179.99999, 5), encode(10, -179.99999, 5)), prime = shared(encode(10, 0.00001, 5), encode(10, -0.00001, 5));
        need(equator == 0 && anti == 0 && prime == 0, "points 2 m apart across the equator, longitude 180 and longitude 0 should share no character, but " + equator + ", " + anti + ", " + prime);
        double metres = 0.00002 * KM * 1000;
        need(near(metres, 2.226, 0.001), "0.00002 degrees should be 2.2 m");
        notes.append(String.format("east neighbour shares 0/1/2/3/4 characters in %d/%d/%d/%d/%d of 8,191 pairs; across the equator, longitude 180 and longitude 0 (%.1f m apart) the codes share %d, %d, %d characters%n",
                byShared[0], byShared[1], byShared[2], byShared[3], byShared[4], metres, equator, anti, prime));

        // 4. the arithmetic of the page
        need(300_000 / 4 == 75_000 && 300_000L * 10_000 == 3_000_000_000L && (int) (Math.pow(3, 2) - 1) == 8 && (long) (Math.pow(3, 10) - 1) == 59_048L,
                "75,000 writes a second, 3,000,000,000 checks a second, 8 neighbours on a map, 59,048 in 10 dimensions");

        System.out.println("OK B-location-index checks=" + checks);
        if (args.length > 0) System.out.print(notes);
    }
}
