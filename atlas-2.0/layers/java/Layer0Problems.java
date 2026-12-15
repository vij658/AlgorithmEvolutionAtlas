import java.util.ArrayList;
import java.util.List;
import java.util.function.ToLongFunction;

// The problems of layer 0: each one stands on axioms alone.
// Every method calls the axiom it is placed under and the axioms it also needs, by name.
public class Layer0Problems {

    // ==== anchors

    // @problem 171 Excel Sheet Column Number
    // asks: read a spreadsheet column name such as "AB" as the number of that column.
    public static int lc171ExcelSheetColumnNumber(String title) {
        long total = 0;
        int len = title.length();
        for (int i = 0; i < len; i++) {
            long digit = title.charAt(i) - 'A' + 1;                                  // A is 1, Z is 26
            total += Layer0.multiply(digit, Layer0.placeWeight(26, len - 1 - i));   // worth of its place
        }
        return (int) total;
    }

    // @problem 172 Factorial Trailing Zeroes
    // asks: how many zeros end the decimal form of n factorial.
    public static int lc172FactorialTrailingZeroes(int n) {
        long[] fives = {0};                                   // each zero needs a 5; count the fives in 1..n
        Layer0.iterate(n, m -> m > 0, m -> {
            long q = Layer0.quotient(m, 5L);                  // multiples of 5, then of 25, then of 125 ...
            fives[0] += q;
            return q;
        });
        return (int) fives[0];
    }

    // @problem 263 Ugly Number
    // asks: is n a positive number whose only prime factors are 2, 3 and 5.
    public static boolean lc263UglyNumber(int n) {
        if (n <= 0) return false;
        long rest = n;
        for (int p : new int[]{2, 3, 5}) {
            rest = Layer0.iterate(rest, m -> Layer0.remainder(m, (long) p) == 0, m -> Layer0.quotient(m, (long) p));
        }
        return rest == 1;
    }

    // @problem 326 Power of Three
    // asks: is n equal to 3 raised to some whole power.
    public static boolean lc326PowerOfThree(int n) {
        if (n <= 0) return false;
        return Layer0.iterate(n, m -> Layer0.remainder(m, 3L) == 0, m -> Layer0.quotient(m, 3L)) == 1;
    }

    // @problem 401 Binary Watch
    // asks: list every time a watch of 4 hour lights and 6 minute lights can show with a given number of lights on.
    public static List<String> lc401BinaryWatch(int turnedOn) {
        List<String> out = new ArrayList<>();
        Layer0.repeat(12, h -> Layer0.repeat(60, m -> {
            int lit = 0;
            for (int i = 0; i < 6; i++) lit += Layer0.bit(h, i) + Layer0.bit(m, i);
            if (lit == turnedOn) out.add(h + ":" + (m < 10 ? "0" : "") + m);
        }));
        return out;
    }

    // @problem 412 Fizz Buzz
    // asks: write 1 to n, but Fizz for multiples of 3, Buzz for multiples of 5 and FizzBuzz for both.
    public static List<String> lc412FizzBuzz(int n) {
        List<String> out = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            boolean three = Layer0.remainder(i, 3) == 0, five = Layer0.remainder(i, 5) == 0;
            out.add(Layer0.choose(three && five, "FizzBuzz",
                    Layer0.choose(three, "Fizz", Layer0.choose(five, "Buzz", String.valueOf(i)))));
        }
        return out;
    }

    // @problem 458 Poor Pigs
    // asks: the fewest pigs that can find the one poisoned bucket among many within the testing time.
    public static int lc458PoorPigs(int buckets, int minutesToDie, int minutesToTest) {
        int states = minutesToTest / minutesToDie + 1;       // a pig can die after round 1, 2, ... or live
        return (int) Layer0.iterate(0, p -> Layer0.placeWeight(states, (int) p) < buckets, p -> p + 1);
    }

    // @problem 476 Number Complement
    // asks: flip every bit of a positive number up to its highest one bit.
    public static int lc476NumberComplement(int num) {
        int mask = (int) Layer0.iterate(1, m -> m < num, m -> m * 2 + 1);   // all ones, at least as wide as num
        return Layer0.flipBits(num, mask);
    }

    // @problem 521 Longest Uncommon Subsequence I
    // asks: the length of the longest subsequence of one string that is not a subsequence of the other.
    public static int lc521LongestUncommonSubsequenceI(String a, String b) {
        return Layer0.choose(a.equals(b), -1, Layer0.max(a.length(), b.length()));
    }

    // @problem 800 Similar RGB Color (premium: number and title only)

    // @problem 1009 Complement of Base 10 Integer
    // asks: flip the bits of a whole number's binary form, where 0 becomes 1.
    public static int lc1009ComplementOfBase10Integer(int n) {
        int mask = (int) Layer0.iterate(1, m -> m < n, m -> m * 2 + 1);
        return Layer0.flipBits(n, mask);
    }

    // @problem 1037 Valid Boomerang
    // asks: are three points all different and not on one straight line.
    public static boolean lc1037ValidBoomerang(int[][] p) {
        int left = Layer0.multiply(Layer0.subtract(p[1][1], p[0][1]), Layer0.subtract(p[2][0], p[0][0]));
        int right = Layer0.multiply(Layer0.subtract(p[2][1], p[0][1]), Layer0.subtract(p[1][0], p[0][0]));
        return left != right;                                // equal slopes, or a repeated point, give equal products
    }

    // @problem 1837 Sum of Digits in Base K
    // asks: write n in base k and add up its digits.
    public static int lc1837SumOfDigitsInBaseK(int n, int k) {
        int sum = 0;
        for (int place = 0; Layer0.placeWeight(k, place) <= n; place++) {
            sum += Layer0.remainder(Layer0.quotient((long) n, Layer0.placeWeight(k, place)), (long) k);
        }
        return sum;
    }

    // @problem 1880 Check if Word Equals Summation of Two Words
    // asks: read words of letters a to j as decimal numbers and check whether the first two add up to the third.
    public static boolean lc1880CheckIfWordEqualsSummationOfTwoWords(String first, String second, String target) {
        ToLongFunction<String> value = w -> {
            long v = 0;
            for (int i = 0; i < w.length(); i++) v += Layer0.letterIndex(w.charAt(i)) * Layer0.placeWeight(10, w.length() - 1 - i);
            return v;
        };
        return Layer0.add(value.applyAsLong(first), value.applyAsLong(second)) == value.applyAsLong(target);
    }

    // @problem 2194 Cells in a Range on an Excel Sheet
    // asks: list every cell name inside a rectangle given as two corners such as "K1:L2".
    public static List<String> lc2194CellsInARangeOnAnExcelSheet(String s) {
        char c0 = s.charAt(0), c1 = s.charAt(3);
        int r0 = Layer0.digitValue(s.charAt(1)), r1 = Layer0.digitValue(s.charAt(4));
        List<String> out = new ArrayList<>();
        // walk the two-place number (column offset, row): tens place is the column, ones place the row
        Layer0.repeat((c1 - c0 + 1) * 10, v -> {
            int row = Layer0.digitAt(v, 10, 0);
            if (row >= r0 && row <= r1) out.add("" + (char) (c0 + Layer0.quotient(v, 10)) + row);
        });
        return out;
    }

    // @problem 2235 Add Two Integers
    // asks: the sum of two numbers.
    public static int lc2235AddTwoIntegers(int num1, int num2) {
        return Layer0.add(num1, num2);
    }

    // @problem 2525 Categorize Box According to Criteria
    // asks: call a box Bulky, Heavy, Both or Neither from its three sides and its mass.
    public static String lc2525CategorizeBoxAccordingToCriteria(int length, int width, int height, int mass) {
        long volume = Layer0.multiply(Layer0.multiply((long) length, (long) width), (long) height);
        boolean bulky = Layer0.any(length >= 10_000, width >= 10_000, height >= 10_000,
                !Layer0.fitsInInt(volume) || volume >= 1_000_000_000L);   // three ints multiplied can pass the int limit
        boolean heavy = mass >= 100;
        return Layer0.choose(Layer0.all(bulky, heavy), "Both",
                Layer0.choose(bulky, "Bulky", Layer0.choose(heavy, "Heavy", "Neither")));
    }

    // @problem 2549 Count Distinct Numbers on Board
    // asks: how many different numbers end up on a board where each day every x with n mod x equal to 1 is added.
    public static int lc2549CountDistinctNumbersOnBoard(int n) {
        if (n == 1) return 1;
        // n mod (n - 1) is 1, so n - 1 joins; then n - 2 joins after it, and so on down to 2.
        assert Layer0.remainder(n, n - 1) == 1;
        return (int) Layer0.induct(1, n - 2, (k, onBoard) -> onBoard + 1);
    }

    // @problem 2651 Calculate Delayed Arrival Time
    // asks: the hour on a 24-hour clock when a train arrives after a delay.
    public static int lc2651CalculateDelayedArrivalTime(int arrivalTime, int delayedTime) {
        return Layer0.remainder(Layer0.add(arrivalTime, delayedTime), 24);
    }

    // @problem 2806 Account Balance After Rounded Purchase
    // asks: what is left of 100 after paying a price rounded to the nearest ten, with 5 rounding up.
    public static int lc2806AccountBalanceAfterRoundedPurchase(int purchaseAmount) {
        int rounded = Layer0.multiply(Layer0.quotient(Layer0.add(purchaseAmount, 5), 10), 10);
        return Layer0.subtract(100, rounded);
    }

    // @problem 3024 Type of Triangle
    // asks: name a triangle from three side lengths, or say none if they cannot close.
    public static String lc3024TypeOfTriangle(int[] s) {
        int a = s[0], b = s[1], c = s[2];
        if (Layer0.any(Layer0.add(a, b) <= c, Layer0.add(a, c) <= b, Layer0.add(b, c) <= a)) return "none";
        if (Layer0.all(Layer0.compare(a, b) == 0, Layer0.compare(b, c) == 0)) return "equilateral";
        if (Layer0.any(a == b, b == c, a == c)) return "isosceles";
        return "scalene";
    }

    // @problem 3370 Smallest Number With All Set Bits
    // asks: the smallest number at least n whose binary form is all ones.
    public static int lc3370SmallestNumberWithAllSetBits(int n) {
        return (int) Layer0.iterate(1, x -> x < n, x -> Layer0.withBit((int) x * 2, 0));
    }

    // @problem 3492 Maximum Containers on a Ship
    // asks: how many equal containers fit on an n by n deck without passing a weight limit.
    public static int lc3492MaximumContainersOnAShip(int n, int w, int maxWeight) {
        return Layer0.min(Layer0.multiply(n, n), Layer0.quotient(maxWeight, w));
    }

    // @problem 3516 Find Closest Person
    // asks: which of two people on a line is nearer to a third, or 0 for a tie.
    public static int lc3516FindClosestPerson(int x, int y, int z) {
        int d1 = Layer0.max(Layer0.subtract(x, z), Layer0.subtract(z, x));
        int d2 = Layer0.max(Layer0.subtract(y, z), Layer0.subtract(z, y));
        int c = Layer0.compare(d1, d2);
        return c < 0 ? 1 : (c > 0 ? 2 : 0);
    }

    // @problem 3560 Find Minimum Log Transportation Cost
    // asks: the cheapest way to cut two logs so every piece fits a truck of length k, where a cut costs the product of the pieces.
    public static long lc3560FindMinimumLogTransportationCost(int n, int m, int k) {
        long cost = 0;
        for (int len : new int[]{n, m}) {
            cost += Layer0.choose(Layer0.compare(len, k) > 0, 1, 0)
                    * Layer0.multiply((long) Layer0.subtract(len, k), (long) k);   // one cut: k and len - k
        }
        return cost;
    }

    // @problem 3827 Count Monobit Integers (title only)
    // @problem 3894 Traffic Signal Color (title only)
    // @problem 4061 Minimum Queen Moves to Reach Target (title only)

    // ==== constraint

    // @problem 168 Excel Sheet Column Title
    // asks: the spreadsheet column name, such as "AB", of a column number.
    public static String lc168ExcelSheetColumnTitle(int columnNumber) {
        long n = columnNumber;
        int letters = 1;
        while (n > Layer0.placeWeight(26, letters)) {         // skip every shorter name: 26, then 676, ...
            n -= Layer0.placeWeight(26, letters);
            letters++;
        }
        long rest = n - 1;                                    // now an ordinary base-26 number with `letters` digits
        StringBuilder out = new StringBuilder();
        for (int p = letters - 1; p >= 0; p--) {
            out.append((char) ('A' + Layer0.remainder(Layer0.quotient(rest, Layer0.placeWeight(26, p)), 26L)));
        }
        return out.toString();
    }

    // ==== structure

    // @problem 2224 Minimum Number of Operations to Convert Time
    // asks: the fewest steps of 1, 5, 15 or 60 minutes that move one clock time to a later one.
    public static int lc2224MinimumNumberOfOperationsToConvertTime(String current, String correct) {
        int left = (Integer.parseInt(correct.substring(0, 2)) * 60 + Integer.parseInt(correct.substring(3)))
                 - (Integer.parseInt(current.substring(0, 2)) * 60 + Integer.parseInt(current.substring(3)));
        int ops = 0;
        for (int step : new int[]{60, 15, 5, 1}) {
            ops += Layer0.quotient(left, step);
            left = Layer0.remainder(left, step);
        }
        return ops;
    }

    // @problem 2591 Distribute Money to Maximum Children
    // asks: the most children who can get exactly 8 dollars when every child gets at least 1 and nobody gets 4.
    public static int lc2591DistributeMoneyToMaximumChildren(int money, int children) {
        if (Layer0.compare(money, children) < 0) return -1;
        money -= children;                                    // one dollar each first
        int eights = Layer0.min(Layer0.quotient(money, 7), children);
        money -= eights * 7;
        if (eights == children) return money > 0 ? eights - 1 : eights;   // leftover must land on someone
        if (eights == children - 1 && money == 3) return eights - 1;      // the last child would hold exactly 4
        return eights;
    }

    // @problem 2600 K Items With the Maximum Sum
    // asks: the largest sum of k items picked from a bag of ones, zeros and minus ones.
    public static int lc2600KItemsWithTheMaximumSum(int numOnes, int numZeros, int numNegOnes, int k) {
        int ones = Layer0.min(k, numOnes);
        int zeros = Layer0.min(k - ones, numZeros);
        return ones - (k - ones - zeros);
    }

    // @problem 2769 Find the Maximum Achievable Number
    // asks: the largest x that can meet num when each of t steps moves x and num one apiece.
    public static int lc2769FindTheMaximumAchievableNumber(int num, int t) {
        return Layer0.add(num, Layer0.add(t, t));             // each step closes the gap by two
    }

    // @problem 4000 Largest Integer With Given Digit Sum (title only)

    // ==== combo

    // @problem 400 Nth Digit
    // asks: the n-th digit of the endless string 123456789101112...
    public static int lc400NthDigit(int n) {
        long k = n, len = 1, count = 9;
        while (k > len * count) {                             // skip all 1-digit numbers, then all 2-digit ones, ...
            k -= len * count;
            len++;
            count *= 10;
        }
        long number = Layer0.placeWeight(10, (int) len - 1) + Layer0.quotient(k - 1, len);
        int placeFromRight = (int) (len - 1 - Layer0.remainder(k - 1, len));
        return Layer0.digitAt(number, 10, placeFromRight);
    }

    // @problem 2469 Convert the Temperature
    // asks: turn degrees Celsius into Kelvin and Fahrenheit.
    public static double[] lc2469ConvertTheTemperature(double celsius) {
        return new double[]{Layer0.roundTo(Layer0.add(celsius, 273.15), 5),
                            Layer0.roundTo(Layer0.add(Layer0.multiply(celsius, 1.80), 32.00), 5)};
    }

    // @problem 3314 Construct the Minimum Bitwise Array I
    // asks: for each prime p, the smallest x with x OR (x + 1) equal to p, or -1.
    public static int[] lc3314ConstructTheMinimumBitwiseArrayI(List<Integer> nums) {
        int[] out = new int[nums.size()];
        for (int i = 0; i < out.length; i++) {
            int p = nums.get(i);
            if (p == 2) { out[i] = -1; continue; }           // x OR (x + 1) is always odd
            int ones = (int) Layer0.iterate(0, b -> Layer0.bit(p, (int) b) == 1, b -> b + 1);  // trailing ones
            out[i] = Layer0.withoutBit(p, ones - 1);          // clear the top one of them
        }
        return out;
    }

    // ---- the checks
    public static void selfCheck() {
        assert lc171ExcelSheetColumnNumber("A") == 1 && lc171ExcelSheetColumnNumber("AB") == 28 && lc171ExcelSheetColumnNumber("ZY") == 701;
        assert lc172FactorialTrailingZeroes(3) == 0 && lc172FactorialTrailingZeroes(5) == 1 && lc172FactorialTrailingZeroes(25) == 6;
        assert lc263UglyNumber(6) && lc263UglyNumber(1) && !lc263UglyNumber(14) && !lc263UglyNumber(0);
        assert lc326PowerOfThree(27) && !lc326PowerOfThree(0) && !lc326PowerOfThree(45);
        assert lc401BinaryWatch(1).size() == 10 && lc401BinaryWatch(1).contains("0:32") && lc401BinaryWatch(9).isEmpty();
        assert lc412FizzBuzz(15).get(14).equals("FizzBuzz") && lc412FizzBuzz(5).get(2).equals("Fizz") && lc412FizzBuzz(5).get(3).equals("4");
        assert lc458PoorPigs(4, 15, 15) == 2 && lc458PoorPigs(4, 15, 30) == 2 && lc458PoorPigs(1000, 15, 60) == 5 && lc458PoorPigs(1, 1, 1) == 0;
        assert lc476NumberComplement(5) == 2 && lc476NumberComplement(1) == 0;
        assert lc521LongestUncommonSubsequenceI("aba", "cdc") == 3 && lc521LongestUncommonSubsequenceI("aaa", "aaa") == -1;
        assert lc1009ComplementOfBase10Integer(5) == 2 && lc1009ComplementOfBase10Integer(7) == 0 && lc1009ComplementOfBase10Integer(0) == 1;
        assert lc1037ValidBoomerang(new int[][]{{1, 1}, {2, 3}, {3, 2}}) && !lc1037ValidBoomerang(new int[][]{{1, 1}, {2, 2}, {3, 3}});
        assert lc1837SumOfDigitsInBaseK(34, 6) == 9 && lc1837SumOfDigitsInBaseK(10, 10) == 1;
        assert lc1880CheckIfWordEqualsSummationOfTwoWords("acb", "cba", "cdb") && !lc1880CheckIfWordEqualsSummationOfTwoWords("aaa", "a", "aab");
        assert lc2194CellsInARangeOnAnExcelSheet("K1:L2").equals(List.of("K1", "K2", "L1", "L2"))
            && lc2194CellsInARangeOnAnExcelSheet("A1:F1").size() == 6;
        assert lc2235AddTwoIntegers(12, 5) == 17 && lc2235AddTwoIntegers(-10, 4) == -6;
        assert lc2525CategorizeBoxAccordingToCriteria(1000, 35, 700, 300).equals("Heavy")
            && lc2525CategorizeBoxAccordingToCriteria(200, 50, 800, 50).equals("Neither")
            && lc2525CategorizeBoxAccordingToCriteria(10_000, 10_000, 10_000, 100).equals("Both");
        assert lc2549CountDistinctNumbersOnBoard(5) == 4 && lc2549CountDistinctNumbersOnBoard(1) == 1;
        assert lc2651CalculateDelayedArrivalTime(15, 5) == 20 && lc2651CalculateDelayedArrivalTime(13, 11) == 0;
        assert lc2806AccountBalanceAfterRoundedPurchase(9) == 90 && lc2806AccountBalanceAfterRoundedPurchase(15) == 80;
        assert lc3024TypeOfTriangle(new int[]{3, 3, 3}).equals("equilateral") && lc3024TypeOfTriangle(new int[]{3, 4, 5}).equals("scalene")
            && lc3024TypeOfTriangle(new int[]{1, 1, 5}).equals("none") && lc3024TypeOfTriangle(new int[]{2, 2, 3}).equals("isosceles");
        assert lc3370SmallestNumberWithAllSetBits(5) == 7 && lc3370SmallestNumberWithAllSetBits(3) == 3 && lc3370SmallestNumberWithAllSetBits(1) == 1;
        assert lc3492MaximumContainersOnAShip(2, 3, 15) == 4 && lc3492MaximumContainersOnAShip(3, 5, 20) == 4;
        assert lc3516FindClosestPerson(2, 7, 4) == 1 && lc3516FindClosestPerson(2, 5, 6) == 2 && lc3516FindClosestPerson(1, 5, 3) == 0;
        assert lc3560FindMinimumLogTransportationCost(6, 5, 5) == 5 && lc3560FindMinimumLogTransportationCost(4, 4, 6) == 0;
        assert lc168ExcelSheetColumnTitle(1).equals("A") && lc168ExcelSheetColumnTitle(28).equals("AB")
            && lc168ExcelSheetColumnTitle(701).equals("ZY") && lc168ExcelSheetColumnTitle(702).equals("ZZ") && lc168ExcelSheetColumnTitle(703).equals("AAA");
        assert lc2224MinimumNumberOfOperationsToConvertTime("02:30", "04:35") == 3 && lc2224MinimumNumberOfOperationsToConvertTime("11:00", "11:01") == 1;
        assert lc2591DistributeMoneyToMaximumChildren(20, 3) == 1 && lc2591DistributeMoneyToMaximumChildren(16, 2) == 2
            && lc2591DistributeMoneyToMaximumChildren(2, 3) == -1 && lc2591DistributeMoneyToMaximumChildren(17, 2) == 1;
        assert lc2600KItemsWithTheMaximumSum(3, 2, 0, 2) == 2 && lc2600KItemsWithTheMaximumSum(3, 2, 0, 4) == 3 && lc2600KItemsWithTheMaximumSum(1, 1, 3, 4) == -1;
        assert lc2769FindTheMaximumAchievableNumber(4, 1) == 6 && lc2769FindTheMaximumAchievableNumber(3, 2) == 7;
        assert lc400NthDigit(3) == 3 && lc400NthDigit(11) == 0 && lc400NthDigit(190) == 1 && lc400NthDigit(1_000_000_000) == 1;
        double[] t = lc2469ConvertTheTemperature(36.50);
        assert Layer0.close(t[0], 309.65, 1e-5) && Layer0.close(t[1], 97.70, 1e-5);
        assert java.util.Arrays.equals(lc3314ConstructTheMinimumBitwiseArrayI(List.of(2, 3, 5, 7)), new int[]{-1, 1, 4, 3});
    }
}
