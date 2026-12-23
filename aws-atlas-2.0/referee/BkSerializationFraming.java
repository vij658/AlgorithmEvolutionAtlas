// V1 · 2026-12-23 00:33 CST
/*
 * B-serialization-framing referee (layer 1). Standard library only, fixed seeds, no clock, no files, no network.
 *
 * What the page claims: a layout written down in advance turns a value into bytes and the same bytes back into the same
 * value; every message carries its own end, either a length written first or a marker that the body cannot hold; a
 * four-byte length adds 1.96 percent to a 200-byte body (4 over 204) and reaches bodies of 2^32 - 1 bytes; bytes left
 * over at the end of a read wait for the next one; a marker left unescaped splits a body that contains it. Two drills are
 * replayed: DR-051 (1,000 messages of 200 bytes with a 4-byte length take 204,000 bytes) and DR-052 (a two-byte length
 * reaches 65,535).
 *
 * Model. A xorshift64 generator with fixed seeds makes the values. A record is a 64-bit id, a flag and a name in UTF-8;
 * its layout is 8 bytes of id (big-endian), 1 byte of flag, then the name bytes up to the end of the body. The length-prefix
 * framer writes the body length in w bytes in front (w = 1 to 4). Its reader takes chunks of any size, holds the bytes
 * of an unfinished message and cuts a message as soon as it is complete. The marker framer ends a body with the byte 10;
 * its escaping form writes 10 as 92 110 and 92 as 92 92. Broken variants: a reader that takes each read as one message,
 * a marker framer without escaping, and an escaping reader that forgets a half-read escape at the end of a chunk.
 *
 * Checks (every number derived before the first run, by hand or by a separate Python program with its own xorshift;
 * none widened):
 *  1. 100,000 seeded records: decoding the bytes of each gives the same record (the encoder uses ByteBuffer, the decoder is
 *     written by hand). Coverage guards: at least 4,000 empty names, 2,000 names holding a newline and 10,000 names holding
 *     a four-byte character (expected about 4,760, 3,900 and 64,000).
 *  2. 100,000 seeded raw bodies of 0 to 40 bytes, 2,373 of them empty: each framed alone is read back as itself, all of them
 *     in one stream come back in order, and the stream is 4 x 100,000 + 2,000,595 = 2,400,595 bytes.
 *  3. The 100,000 records framed, cut into random chunks of 1 to 64 bytes and read back: the same records in the same order
 *     and no bytes left over.
 *  4. A 20-byte stream of three messages (bodies of 0, 3 and 5 bytes): all 2^19 = 524,288 ways to cut it into chunks read back
 *     the same three messages, while a reader that takes each read as one message is right in exactly 1 of them (cuts at 4 and 11).
 *  5. For every prefix of that stream (0 to 20 bytes) the reader has emitted as many messages as frame ends (4, 11, 20) lie
 *     inside the prefix, and keeps exactly the bytes after the last frame end.
 *  6. The largest body a header holds: widths 1, 2 and 3 accept bodies of 255, 65,535 and 16,777,215 bytes, which read back
 *     whole, and refuse one byte more; width 4 takes the length 4,294,967,295 in its header and refuses 4,294,967,296.
 *  7. 1,000 bodies of 200 bytes framed with 4 bytes each take 204,000 bytes, of which 196 ten-thousandths are header.
 *  8. The escaping marker framer returns each of the 100,000 raw bodies alone; 7,340 hold the marker byte and 7,506 hold the
 *     escape byte (counted straight from the bodies).
 *  9. Without escaping, exactly the 7,340 bodies that hold the marker byte are read back wrongly, and no other body.
 * 10. A 9-byte marker stream of three bodies (empty; 97 10 98; 92): all 2^8 = 256 chunkings read back right, while a reader
 *     that forgets a half-read escape at the end of a chunk is right in exactly 2^6 = 64 of them (a cut inside neither
 *     escape pair) and wrong in the other 192.
 */
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class BkSerializationFraming {
    static long checks = 0;
    static final StringBuilder notes = new StringBuilder();

    static void need(boolean ok, String why) {
        checks++;
        if (!ok) {
            System.out.println("FAIL B-serialization-framing " + why);
            System.exit(1);
        }
    }

    static void note(String s) {
        notes.append(s).append('\n');
    }

    static String c(long x) {
        return String.format(Locale.ROOT, "%,d", x);
    }

    // ---------- generator ----------
    static long state;

    static void seed(long s) {
        state = s;
    }

    static long next() {
        long x = state;
        x ^= x << 13;
        x ^= x >>> 7;
        x ^= x << 17;
        state = x;
        return x;
    }

    static int below(int n) {
        return (int) Long.remainderUnsigned(next(), n);
    }

    // ---------- records ----------
    static final class Rec {
        long id;
        boolean flag;
        String name;
    }

    static Rec randomRec() {
        Rec r = new Rec();
        r.id = next();
        r.flag = (next() & 1) == 1;
        int n = below(21);
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < n; k++) {
            int kind = below(8), cp;
            switch (kind) {
                case 0:
                case 1:
                case 2:
                    cp = 32 + below(95);
                    break;
                case 3:
                    cp = below(32);
                    break;
                case 4:
                    cp = 0xA1 + below(95);
                    break;
                case 5:
                    cp = 0x4E00 + below(2000);
                    break;
                case 6:
                    cp = 0x1F600 + below(80);
                    break;
                default:
                    cp = 'a' + below(26);
            }
            sb.appendCodePoint(cp);
        }
        r.name = sb.toString();
        return r;
    }

    static byte[] encodeRec(Rec r) {
        byte[] nm = r.name.getBytes(StandardCharsets.UTF_8);
        ByteBuffer b = ByteBuffer.allocate(9 + nm.length);
        b.putLong(r.id);
        b.put((byte) (r.flag ? 1 : 0));
        b.put(nm);
        return b.array();
    }

    static Rec decodeRec(byte[] body) {
        Rec r = new Rec();
        long id = 0;
        for (int i = 0; i < 8; i++) id = (id << 8) | (body[i] & 0xFFL);
        r.id = id;
        r.flag = body[8] == 1;
        r.name = new String(body, 9, body.length - 9, StandardCharsets.UTF_8);
        return r;
    }

    static boolean same(Rec a, Rec b) {
        return a.id == b.id && a.flag == b.flag && a.name.equals(b.name);
    }

    // ---------- length-prefix framing ----------
    static byte[] header(int width, long length) {
        long max = (1L << (8 * width)) - 1;
        if (length < 0 || length > max) throw new IllegalArgumentException("length does not fit the header");
        byte[] h = new byte[width];
        for (int i = 0; i < width; i++) h[i] = (byte) (length >>> (8 * (width - 1 - i)));
        return h;
    }

    static long parseHeader(int width, byte[] h) {
        long v = 0;
        for (int i = 0; i < width; i++) v = (v << 8) | (h[i] & 0xFFL);
        return v;
    }

    static byte[] frame(int width, byte[] body) {
        byte[] h = header(width, body.length);
        byte[] out = new byte[width + body.length];
        System.arraycopy(h, 0, out, 0, width);
        System.arraycopy(body, 0, out, width, body.length);
        return out;
    }

    static final class LenReader {
        final int width;
        byte[] buf = new byte[64];
        int start = 0, end = 0;

        LenReader(int width) {
            this.width = width;
        }

        int buffered() {
            return end - start;
        }

        List<byte[]> feed(byte[] src, int from, int to) {
            List<byte[]> out = new ArrayList<>();
            int n = to - from;
            if (end + n > buf.length) {
                int held = end - start;
                byte[] nb = (held + n > buf.length) ? new byte[Math.max(buf.length * 2, held + n)] : buf;
                System.arraycopy(buf, start, nb, 0, held);
                buf = nb;
                start = 0;
                end = held;
            }
            System.arraycopy(src, from, buf, end, n);
            end += n;
            while (end - start >= width) {
                long len = 0;
                for (int i = 0; i < width; i++) len = (len << 8) | (buf[start + i] & 0xFFL);
                if (end - start - width < len) break;
                int bodyStart = start + width;
                out.add(Arrays.copyOfRange(buf, bodyStart, bodyStart + (int) len));
                start = bodyStart + (int) len;
            }
            return out;
        }
    }

    static boolean sameList(List<byte[]> a, List<byte[]> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) if (!Arrays.equals(a.get(i), b.get(i))) return false;
        return true;
    }

    // ---------- marker framing ----------
    static final int DELIM = 10, ESC = 92, LOWER_N = 110;

    static byte[] delimFrame(byte[] body, boolean escape) {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (byte b : body) {
            int v = b & 0xFF;
            if (escape && v == DELIM) {
                o.write(ESC);
                o.write(LOWER_N);
            } else if (escape && v == ESC) {
                o.write(ESC);
                o.write(ESC);
            } else {
                o.write(v);
            }
        }
        o.write(DELIM);
        return o.toByteArray();
    }

    static final class DelimReader {
        final boolean escape, keepState;
        boolean pending = false, bad = false;
        final ByteArrayOutputStream cur = new ByteArrayOutputStream();

        DelimReader(boolean escape, boolean keepState) {
            this.escape = escape;
            this.keepState = keepState;
        }

        List<byte[]> feed(byte[] src, int from, int to) {
            List<byte[]> out = new ArrayList<>();
            for (int i = from; i < to; i++) {
                int v = src[i] & 0xFF;
                if (pending) {
                    pending = false;
                    if (v == LOWER_N) cur.write(DELIM);
                    else if (v == ESC) cur.write(ESC);
                    else bad = true;
                    continue;
                }
                if (escape && v == ESC) {
                    pending = true;
                    continue;
                }
                if (v == DELIM) {
                    out.add(cur.toByteArray());
                    cur.reset();
                    continue;
                }
                cur.write(v);
            }
            if (!keepState && pending) {
                cur.write(ESC);
                pending = false;
            }
            return out;
        }
    }

    static byte[] concat(List<byte[]> parts) {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (byte[] p : parts) o.write(p, 0, p.length);
        return o.toByteArray();
    }

    // ---------- the parts ----------
    static final List<Rec> RECS = new ArrayList<>();
    static final List<byte[]> RAW = new ArrayList<>();

    static void partRecords() {
        seed(2_463_534_242L);
        long bad = 0, empty = 0, newline = 0, wide = 0;
        for (int i = 0; i < 100_000; i++) {
            Rec r = randomRec();
            RECS.add(r);
            if (!same(r, decodeRec(encodeRec(r)))) bad++;
            if (r.name.isEmpty()) empty++;
            if (r.name.indexOf('\n') >= 0) newline++;
            if (r.name.codePoints().anyMatch(cp -> cp > 0xFFFF)) wide++;
        }
        need(bad == 0 && empty >= 4_000 && newline >= 2_000 && wide >= 10_000,
                "1 records that change on the way " + bad + ", empty names " + empty + ", names with a newline " + newline + ", names with a four-byte character " + wide);
        note("records: 100,000 round-trip; " + c(empty) + " empty names, " + c(newline) + " names with a newline, " + c(wide) + " names with a four-byte character");
    }

    static void partRaw() {
        seed(88_172_645_463_325_252L);
        long emptyCount = 0, totalBytes = 0;
        for (int i = 0; i < 100_000; i++) {
            int len = below(41);
            byte[] b = new byte[len];
            for (int k = 0; k < len; k++) b[k] = (byte) below(256);
            RAW.add(b);
            if (len == 0) emptyCount++;
            totalBytes += len;
        }
        long alone = 0;
        List<byte[]> frames = new ArrayList<>();
        for (byte[] b : RAW) {
            byte[] f = frame(4, b);
            frames.add(f);
            List<byte[]> got = new LenReader(4).feed(f, 0, f.length);
            if (got.size() != 1 || !Arrays.equals(got.get(0), b)) alone++;
        }
        byte[] stream = concat(frames);
        LenReader whole = new LenReader(4);
        List<byte[]> all = whole.feed(stream, 0, stream.length);
        need(alone == 0 && sameList(all, RAW) && whole.buffered() == 0 && emptyCount == 2_373L && stream.length == 4L * 100_000 + 2_000_595L && totalBytes == 2_000_595L,
                "2 bodies that change alone " + alone + ", empty bodies " + emptyCount + ", stream bytes " + stream.length + ", body bytes " + totalBytes);
        note("raw bodies: " + c(emptyCount) + " empty, " + c(totalBytes) + " body bytes, stream of " + c(stream.length) + " bytes");
    }

    static void partPipeline() {
        List<byte[]> frames = new ArrayList<>();
        for (Rec r : RECS) frames.add(frame(4, encodeRec(r)));
        byte[] stream = concat(frames);
        seed(362_436_069L);
        LenReader rd = new LenReader(4);
        int pos = 0, k = 0;
        long wrong = 0, chunks = 0;
        while (pos < stream.length) {
            int to = Math.min(stream.length, pos + 1 + below(64));
            for (byte[] body : rd.feed(stream, pos, to)) {
                if (k >= RECS.size() || !same(RECS.get(k), decodeRec(body))) wrong++;
                k++;
            }
            chunks++;
            pos = to;
        }
        need(wrong == 0 && k == RECS.size() && rd.buffered() == 0, "3 records read wrong " + wrong + ", read " + k + ", bytes left " + rd.buffered());
        note("pipeline: " + c(RECS.size()) + " records, " + c(stream.length) + " bytes, " + c(chunks) + " random chunks of 1 to 64 bytes");
    }

    static void partEverySplit() {
        List<byte[]> bodies = new ArrayList<>();
        bodies.add(new byte[0]);
        bodies.add(new byte[]{10, 92, 0});
        bodies.add(new byte[]{0, 0, 0, 3, (byte) 255});
        List<byte[]> frames = new ArrayList<>();
        for (byte[] b : bodies) frames.add(frame(4, b));
        byte[] stream = concat(frames);
        int n = stream.length;
        long chunkings = 0, right = 0, naiveRight = 0, leftBehind = 0;
        for (int mask = 0; mask < (1 << (n - 1)); mask++) {
            chunkings++;
            LenReader rd = new LenReader(4);
            List<byte[]> got = new ArrayList<>(), naive = new ArrayList<>();
            boolean naiveOk = true;
            int from = 0;
            for (int p = 1; p <= n; p++) {
                if (p == n || (mask & (1 << (p - 1))) != 0) {
                    got.addAll(rd.feed(stream, from, p));
                    byte[] piece = Arrays.copyOfRange(stream, from, p);
                    if (piece.length >= 4 && piece.length == 4 + parseHeader(4, piece)) naive.add(Arrays.copyOfRange(piece, 4, piece.length));
                    else naiveOk = false;
                    from = p;
                }
            }
            if (sameList(got, bodies)) right++;
            if (rd.buffered() != 0) leftBehind++;
            if (naiveOk && sameList(naive, bodies)) naiveRight++;
        }
        need(n == 20 && chunkings == 524_288L && right == chunkings && leftBehind == 0 && naiveRight == 1,
                "4 stream " + n + " bytes, chunkings " + chunkings + ", read right " + right + ", bytes left behind in " + leftBehind + " chunkings, one-read-one-message right in " + naiveRight);

        int[] ends = new int[bodies.size()];
        int acc = 0;
        for (int i = 0; i < bodies.size(); i++) {
            acc += 4 + bodies.get(i).length;
            ends[i] = acc;
        }
        long badPrefix = 0;
        for (int kk = 0; kk <= n; kk++) {
            LenReader rd = new LenReader(4);
            int emitted = rd.feed(stream, 0, kk).size();
            int wantMessages = 0, lastEnd = 0;
            for (int e : ends)
                if (e <= kk) {
                    wantMessages++;
                    lastEnd = e;
                }
            if (emitted != wantMessages || rd.buffered() != kk - lastEnd) badPrefix++;
        }
        need(badPrefix == 0 && Arrays.equals(ends, new int[]{4, 11, 20}), "5 prefixes that disagree with the frame ends " + badPrefix + ", frame ends " + Arrays.toString(ends));
        note("every split: " + c(chunkings) + " chunkings of a " + n + "-byte stream read right; a reader that takes each read as one message is right in " + naiveRight);
    }

    static void partWidths() {
        long[] maxBody = {255L, 65_535L, 16_777_215L};
        long bad = 0;
        for (int w = 1; w <= 3; w++) {
            int max = (int) maxBody[w - 1];
            byte[] body = new byte[max];
            for (int i = 0; i < max; i++) body[i] = (byte) (i * 31 + w);
            byte[] f = frame(w, body);
            List<byte[]> got = new LenReader(w).feed(f, 0, f.length);
            if (got.size() != 1 || !Arrays.equals(got.get(0), body)) bad++;
            boolean refused = false;
            try {
                frame(w, new byte[max + 1]);
            } catch (IllegalArgumentException e) {
                refused = true;
            }
            if (!refused) bad++;
        }
        byte[] top = header(4, 4_294_967_295L);
        boolean topOk = top.length == 4 && (top[0] & 0xFF) == 255 && (top[1] & 0xFF) == 255 && (top[2] & 0xFF) == 255 && (top[3] & 0xFF) == 255 && parseHeader(4, top) == 4_294_967_295L;
        boolean topRefused = false;
        try {
            header(4, 4_294_967_296L);
        } catch (IllegalArgumentException e) {
            topRefused = true;
        }
        need(bad == 0 && topOk && topRefused, "6 widths that misjudge the largest body " + bad + ", width 4 takes 2^32 - 1 " + topOk + ", refuses 2^32 " + topRefused);
        note("widths: largest bodies 255, 65,535 and 16,777,215 bytes read back whole at widths 1 to 3 and one byte more is refused; width 4 takes 4,294,967,295 and refuses 4,294,967,296");
    }

    static void partOverhead() {
        List<byte[]> frames = new ArrayList<>();
        for (int i = 0; i < 1_000; i++) frames.add(frame(4, new byte[200]));
        long total = concat(frames).length;
        long headerBytes = 4L * 1_000;
        long tenThousandths = headerBytes * 10_000 / total;
        need(total == 204_000L && tenThousandths == 196L, "7 bytes on the wire " + total + ", header share in ten-thousandths " + tenThousandths);
        byte[] worst = new byte[200];
        Arrays.fill(worst, (byte) DELIM);
        note("overhead: " + c(total) + " bytes for 1,000 bodies of 200, header share " + tenThousandths / 100 + "." + String.format(Locale.ROOT, "%02d", tenThousandths % 100)
                + " percent; a marker framer costs " + delimFrame(new byte[200], true).length + " bytes for a plain 200-byte body and " + delimFrame(worst, true).length + " when every byte is the marker");
    }

    static void partMarker() {
        long holdDelim = 0, holdEsc = 0, badEscaped = 0, wrongPlain = 0, wrongWithoutMarker = 0;
        for (byte[] b : RAW) {
            boolean hasDelim = false, hasEsc = false;
            for (byte x : b) {
                if ((x & 0xFF) == DELIM) hasDelim = true;
                if ((x & 0xFF) == ESC) hasEsc = true;
            }
            if (hasDelim) holdDelim++;
            if (hasEsc) holdEsc++;
            byte[] withEsc = delimFrame(b, true);
            DelimReader good = new DelimReader(true, true);
            List<byte[]> got = good.feed(withEsc, 0, withEsc.length);
            if (good.bad || got.size() != 1 || !Arrays.equals(got.get(0), b)) badEscaped++;
            byte[] plain = delimFrame(b, false);
            DelimReader naive = new DelimReader(false, true);
            List<byte[]> got2 = naive.feed(plain, 0, plain.length);
            boolean right = got2.size() == 1 && Arrays.equals(got2.get(0), b);
            if (!right) {
                wrongPlain++;
                if (!hasDelim) wrongWithoutMarker++;
            }
        }
        need(badEscaped == 0 && holdDelim == 7_340L && holdEsc == 7_506L, "8 bodies the escaping framer changes " + badEscaped + ", bodies with the marker " + holdDelim + ", with the escape " + holdEsc);
        need(wrongPlain == 7_340L && wrongWithoutMarker == 0, "9 bodies read wrongly without escaping " + wrongPlain + ", of them without the marker " + wrongWithoutMarker);
        note("marker framing: " + c(holdDelim) + " of 100,000 bodies hold the marker byte (each is read wrongly without escaping, none with it); " + c(holdEsc) + " hold the escape byte");

        List<byte[]> bodies = new ArrayList<>();
        bodies.add(new byte[0]);
        bodies.add(new byte[]{97, 10, 98});
        bodies.add(new byte[]{92});
        List<byte[]> frames = new ArrayList<>();
        for (byte[] b : bodies) frames.add(delimFrame(b, true));
        byte[] stream = concat(frames);
        int n = stream.length;
        long chunkings = 0, keepRight = 0, forgetRight = 0;
        for (int mask = 0; mask < (1 << (n - 1)); mask++) {
            chunkings++;
            DelimReader keep = new DelimReader(true, true), forget = new DelimReader(true, false);
            List<byte[]> a = new ArrayList<>(), f = new ArrayList<>();
            int from = 0;
            for (int p = 1; p <= n; p++) {
                if (p == n || (mask & (1 << (p - 1))) != 0) {
                    a.addAll(keep.feed(stream, from, p));
                    f.addAll(forget.feed(stream, from, p));
                    from = p;
                }
            }
            if (!keep.bad && sameList(a, bodies)) keepRight++;
            if (!forget.bad && sameList(f, bodies)) forgetRight++;
        }
        need(n == 9 && chunkings == 256L && keepRight == 256L && forgetRight == 64L, "10 stream " + n + " bytes, chunkings " + chunkings + ", right with state kept " + keepRight + ", right when a half-read escape is forgotten " + forgetRight);
        note("escape across chunks: " + chunkings + " chunkings of a " + n + "-byte marker stream; right with state kept in " + keepRight + ", right when a half-read escape is forgotten in " + forgetRight);
    }

    public static void main(String[] args) {
        partRecords();
        partRaw();
        partPipeline();
        partEverySplit();
        partWidths();
        partOverhead();
        partMarker();
        System.out.println("OK B-serialization-framing checks=" + checks);
        if (args.length > 0 && args[0].equals("show")) System.out.print(notes);
    }
}
