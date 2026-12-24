// V1 · 2026-12-23 16:05 CST
package atlas;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** One fingerprint for each input of a release, and one for all of them together. */
public class LineageRecord {
    /** model names a model you do not hold; run is the saved state of one you train. */
    public static Map<String, String> lineageRecord(String model, RunCheckpointing.Run run, String data,
            String prompt, EvaluationSet set) {
        StringBuilder cases = new StringBuilder();
        for (String[] c : set.cases) {
            cases.append(c[0].length()).append(':').append(c[0]).append(c[1].length()).append(':').append(c[1]);
        }
        Map<String, String> out = new LinkedHashMap<>();
        out.put("model", model);
        out.put("weights", run == null ? "not held" : hash(RunCheckpointing.runCheckpointing(run)));
        out.put("data", hash(bytes(data)));
        out.put("prompt", hash(bytes(prompt)));
        out.put("cases", hash(bytes(cases.toString())));
        StringBuilder all = new StringBuilder();
        out.values().forEach(v -> all.append(v.length()).append(':').append(v));
        out.put("release", hash(bytes(all.toString())));
        return out;
    }

    public static List<String> changed(Map<String, String> before, Map<String, String> after) {
        List<String> out = new ArrayList<>();
        before.forEach((field, value) -> {
            if (!value.equals(after.get(field))) {
                out.add(field);
            }
        });
        return out;
    }

    public static String hash(byte[] input) {
        try {
            StringBuilder out = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(input)) {
                out.append(String.format("%02x", b & 0xff));
            }
            return out.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }
}
