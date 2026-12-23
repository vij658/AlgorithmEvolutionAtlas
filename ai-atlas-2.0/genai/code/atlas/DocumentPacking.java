// V1 · 2026-12-23 15:26 CST
package atlas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Puts documents, each closed by the end mark, into windows of one width: longest first, first fit. */
public class DocumentPacking {
    /** ids[i] is a token; doc[i] tells which document it came from, -1 for padding. */
    public static class Window {
        public final int[] ids;
        public final int[] doc;
        public int used;

        Window(int width, int pad) {
            ids = new int[width];
            doc = new int[width];
            Arrays.fill(ids, pad);
            Arrays.fill(doc, -1);
        }
    }

    /** Encodes each text, appends its end mark, then packs. The end id doubles as the padding id. */
    public static List<Window> documentPacking(List<int[]> merges, List<String> documents, int width) {
        List<List<Integer>> encoded = new ArrayList<>();
        for (String text : documents) {
            encoded.add(SpecialTokens.specialTokens(merges, List.of(text)));
        }
        return pack(encoded, width, SpecialTokens.end(merges));
    }

    /** A document longer than the width is cut into pieces of at most the width. */
    public static List<Window> pack(List<List<Integer>> documents, int width, int pad) {
        if (width < 1) {
            throw new IllegalArgumentException("need width >= 1");
        }
        List<int[]> pieces = new ArrayList<>(); // document, from, length
        for (int k = 0; k < documents.size(); k++) {
            for (int from = 0; from < documents.get(k).size(); from += width) {
                pieces.add(new int[] {k, from, Math.min(width, documents.get(k).size() - from)});
            }
        }
        pieces.sort((a, b) -> b[2] - a[2]);
        List<Window> windows = new ArrayList<>();
        for (int[] p : pieces) {
            Window home = null;
            for (Window w : windows) {
                if (w.used + p[2] <= width) {
                    home = w;
                    break;
                }
            }
            if (home == null) {
                home = new Window(width, pad);
                windows.add(home);
            }
            for (int i = 0; i < p[2]; i++) {
                home.ids[home.used] = documents.get(p[0]).get(p[1] + i);
                home.doc[home.used++] = p[0];
            }
        }
        return windows;
    }

    /** May place i look at place j? Only backwards or at itself, and only inside one document. */
    public static boolean mayRead(Window w, int i, int j) {
        return j <= i && w.doc[i] == w.doc[j];
    }

    /** Is the token after place i a target? Not across documents and not into padding. */
    public static boolean counts(Window w, int i) {
        return i + 1 < w.ids.length && w.doc[i] >= 0 && w.doc[i + 1] == w.doc[i];
    }

    public static double paddingShare(List<Window> windows) {
        long used = 0;
        long slots = 0;
        for (Window w : windows) {
            used += w.used;
            slots += w.ids.length;
        }
        return slots == 0 ? 0 : 1 - (double) used / slots;
    }
}
