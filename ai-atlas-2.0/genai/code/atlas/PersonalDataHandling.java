// V1 · 2026-12-23 16:05 CST
package atlas;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Set;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Show a person only their permitted records, with the plainest identifiers cut out. */
public class PersonalDataHandling {
    private static final Pattern MAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");
    private static final Pattern LONG_NUMBER = Pattern.compile("\\d(?:[ -]?\\d){6,}");

    /** Catches only these two shapes; names and addresses stay. */
    public static String redact(String text) {
        return LONG_NUMBER.matcher(MAIL.matcher(text).replaceAll("[mail]")).replaceAll("[number]");
    }

    /** The same value and key give the same tag; without the key the tag cannot be recomputed. */
    public static String pseudonym(byte[] key, String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            byte[] tag = mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                out.append(String.format("%02x", tag[i]));
            }
            return out.toString();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    public static String[] personalDataHandling(String[] records, Set<String>[] readers, Set<String> asker) {
        int[] ids = PermissionFilteredRetrieval.visible(readers, asker);
        String[] out = new String[ids.length];
        for (int i = 0; i < ids.length; i++) {
            out[i] = redact(records[ids[i]]);
        }
        return out;
    }
}
