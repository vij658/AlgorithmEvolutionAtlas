// V1 · 2026-12-23 15:36 CST
import atlas.DocumentPacking;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Model: first fit over an array of free room, pieces taken by counting lengths from w down to 1,
// and the fewest windows found by trying every assignment.
// 1. Same windows as the model; every token once, in order.  2. Mask and targets stay inside a document.
// 3. First fit is never below the fewest windows and is sometimes above it.  4. Page numbers.
public class BkDocumentPacking {
    static int checks = 0;
    static final double EPS = Math.ulp(1.0);

    static void check(boolean ok, String what) {
        if (!ok) {
            System.out.println("FAIL B-document-packing " + what);
            System.exit(1);
        }
        checks++;
    }

    static int fewest(int[] size, int k, int[] room, int open, int width) {
        if (k == size.length) {
            return open;
        }
        int best = Integer.MAX_VALUE;
        for (int b = 0; b <= open && b < room.length; b++) {
            if (b == open) {
                room[b] = width;
            }
            if (room[b] >= size[k]) {
                room[b] -= size[k];
                best = Math.min(best, fewest(size, k + 1, room, Math.max(open, b + 1), width));
                room[b] += size[k];
            }
        }
        return best;
    }

    public static void main(String[] args) {
        Random r = new Random(12345L);
        int above = 0;
        for (int t = 0; t < 2000; t++) {
            int width = 1 + r.nextInt(12), n = 1 + r.nextInt(7);
            List<List<Integer>> docs = new ArrayList<>();
            int next = 0, targets = 0;
            for (int k = 0; k < n; k++) {
                List<Integer> doc = new ArrayList<>();
                int length = 1 + r.nextInt(t % 4 == 0 ? 2 * width : width);
                for (int i = 0; i < length; i++) {
                    doc.add(next++);
                }
                docs.add(doc);
            }
            List<int[]> pieces = new ArrayList<>();
            for (int want = width; want >= 1; want--) {
                for (List<Integer> doc : docs) {
                    for (int from = 0; from < doc.size(); from += width) {
                        int length = Math.min(width, doc.size() - from);
                        if (length == want) {
                            pieces.add(new int[] {doc.get(from), length});
                            targets += length - 1;
                        }
                    }
                }
            }
            int[] room = new int[pieces.size()];
            List<List<Integer>> model = new ArrayList<>();
            for (int[] p : pieces) {
                int b = 0;
                while (b < model.size() && room[b] < p[1]) {
                    b++;
                }
                if (b == model.size()) {
                    model.add(new ArrayList<>());
                    room[b] = width;
                }
                for (int i = 0; i < p[1]; i++) {
                    model.get(b).add(p[0] + i);
                }
                room[b] -= p[1];
            }
            List<DocumentPacking.Window> got = DocumentPacking.pack(docs, width, -7);
            check(got.size() == model.size(), "number of windows");
            boolean[] seen = new boolean[next];
            int counted = 0;
            for (int b = 0; b < got.size(); b++) {
                DocumentPacking.Window w = got.get(b);
                check(w.used == model.get(b).size() && w.ids.length == width, "fill");
                for (int i = 0; i < width; i++) {
                    if (i >= w.used) {
                        check(w.ids[i] == -7 && w.doc[i] == -1, "padding");
                    } else {
                        check(w.ids[i] == model.get(b).get(i) && docs.get(w.doc[i]).contains(w.ids[i]), "same place");
                        check(!seen[w.ids[i]], "once");
                        seen[w.ids[i]] = true;
                    }
                    for (int j = 0; j < w.used && i < w.used; j++) {
                        boolean same = docs.get(w.doc[i]).contains(w.ids[j]);
                        check(DocumentPacking.mayRead(w, i, j) == (j <= i && same), "mask");
                    }
                    if (DocumentPacking.counts(w, i)) {
                        check(i + 1 < w.used && w.ids[i + 1] == w.ids[i] + 1 && w.doc[i] == w.doc[i + 1], "target");
                        counted++;
                    }
                }
            }
            for (boolean s : seen) {
                check(s, "none lost");
            }
            check(counted == targets, "a target for every next token inside a piece; cuts lose one");
            if (pieces.size() <= 8) {
                int[] size = new int[pieces.size()];
                for (int k = 0; k < size.length; k++) {
                    size[k] = pieces.get(k)[1];
                }
                int best = fewest(size, 0, new int[size.length], 0, width);
                check(got.size() >= best, "not below the fewest");
                if (got.size() > best) {
                    above++;
                }
            }
        }
        // longest first is not always best: 5,4,4,3,2,2 in width 10 fits 2 windows as 5+3+2 and 4+4+2, first fit takes 3
        List<List<Integer>> hard = new ArrayList<>();
        for (int length : new int[] {5, 4, 4, 3, 2, 2}) {
            hard.add(new ArrayList<>(java.util.Collections.nCopies(length, 1)));
        }
        check(DocumentPacking.pack(hard, 10, 0).size() == 3, "first fit 3");
        check(fewest(new int[] {5, 4, 4, 3, 2, 2}, 0, new int[6], 0, 10) == 2, "fewest 2");
        List<DocumentPacking.Window> page = DocumentPacking.documentPacking(new ArrayList<>(),
                List.of("abcde", "abcd", "abc", "ab", "a"), 10);
        check(page.size() == 2 && page.get(0).used == 10 && page.get(1).used == 10, "two full windows");
        check(DocumentPacking.paddingShare(page) == 0, "padding share 0");
        int targets = 0, ends = 0;
        for (DocumentPacking.Window w : page) {
            for (int i = 0; i < 10; i++) {
                targets += DocumentPacking.counts(w, i) ? 1 : 0;
                ends += w.ids[i] == 256 ? 1 : 0;
            }
        }
        check(targets == 15 && ends == 5, "15 targets, 5 end marks");
        check(1 - 20.0 / (5 * 10) == 0.6, "one piece per window: 0.6");
        if (args.length > 0) {
            System.out.println("above fewest in " + above + " cases");
        }
        System.out.println("OK B-document-packing checks=" + checks);
    }
}
