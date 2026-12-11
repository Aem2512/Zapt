package com.zapt.notiflogger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds one-time codes, tracking numbers, order numbers and links in notification text, on the
 * phone. Built for senders that ignore the usual OTP formats (Turkish cargo SMS, banks): a code is
 * a 4-8 digit number close to a code word, in Turkish or English.
 */
public final class Codes {
    private Codes() {}

    public static final int CODE = 0, TRACKING = 1, ORDER = 2, LINK = 3;

    public static final class Hit {
        public final int kind, start, end;
        /** What to copy: digits only for codes, the token for numbers, the URL for links. */
        public final String value;

        Hit(int kind, int start, int end, String value) {
            this.kind = kind; this.start = start; this.end = end; this.value = value;
        }
    }

    private static final Pattern CODE_WORD = Pattern.compile(
        "(?<![a-z])(kod|sifre|parola|dogrulama|onay|otp|code|pin|passcode|password|verif|one[- ]?time|tek kullanimlik"
            + "|guvenlik|token|2fa|codigo|passwort|kennwort|mot de passe)");
    private static final Pattern TRACK_WORD = Pattern.compile("(?<![a-z])(takip|tracking|track|gonderi|kargo|shipment|barkod)");
    private static final Pattern ORDER_WORD = Pattern.compile("(?<![a-z])(siparis|order)");
    /** 4-8 digits, or 3-3 with a dash; optionally after a letter prefix like "G-". */
    private static final Pattern DIGITS = Pattern.compile(
        "(?<![\\p{L}\\p{N}.,/+])(\\d{3}-\\d{3}|\\d{4,8})(?![\\p{L}\\p{N}]|[.,/]\\d|\\s?(?:tl|TL|₺|\\$|€|%|usd|USD|eur|EUR))");
    private static final Pattern ALNUM_AFTER = Pattern.compile(
        "(?:kod\\w*|code|sifre\\w*|pin)\\s*(?:is|:|=|-)?\\s*\\[?([A-Za-z0-9]{4,8})\\]?(?![\\p{L}\\p{N}])");
    private static final Pattern LONG = Pattern.compile("(?<![\\p{L}\\p{N}])([A-Z0-9]{6,24})(?![\\p{L}\\p{N}])");
    private static final Pattern LINK_RE = Pattern.compile("(?:https?://|www\\.)[^\\s<>\"']+[^\\s<>\"'.,;:!?)\\]]");
    /** İYS sender tags at the end of Turkish SMS, like "B016". Never a code. */
    private static final Pattern IYS = Pattern.compile("[A-Z]\\d{3}");

    /** Lower case with Turkish letters folded to ASCII, same length as the input. */
    static String fold(String s) {
        char[] out = new char[s.length()];
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case 'İ': case 'I': case 'ı': c = 'i'; break;
                case 'Ş': case 'ş': c = 's'; break;
                case 'Ğ': case 'ğ': c = 'g'; break;
                case 'Ü': case 'ü': c = 'u'; break;
                case 'Ö': case 'ö': c = 'o'; break;
                case 'Ç': case 'ç': c = 'c'; break;
                default: c = Character.toLowerCase(c);
            }
            out[i] = c;
        }
        return new String(out);
    }

    private static List<int[]> spans(Pattern p, String folded) {
        List<int[]> out = new ArrayList<>();
        Matcher m = p.matcher(folded);
        while (m.find()) out.add(new int[]{m.start(), m.end()});
        return out;
    }

    private static int distance(int s, int e, List<int[]> words) {
        int best = Integer.MAX_VALUE;
        for (int[] w : words) {
            int d = w[1] <= s ? s - w[1] : w[0] >= e ? w[0] - e : 0;
            best = Math.min(best, d);
        }
        return best;
    }

    private static boolean digitsOnly(String s) {
        for (int i = 0; i < s.length(); i++) if (!Character.isDigit(s.charAt(i))) return false;
        return !s.isEmpty();
    }

    private static int digitCount(String s) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) if (Character.isDigit(s.charAt(i))) n++;
        return n;
    }

    /** True when the number is one group of a spaced phone or card number, like "0850 222 06 00". */
    private static boolean inNumberRun(String t, int s, int e) {
        boolean before = s >= 2 && t.charAt(s - 1) == ' ' && Character.isDigit(t.charAt(s - 2));
        boolean after = e + 1 < t.length() && t.charAt(e) == ' ' && Character.isDigit(t.charAt(e + 1));
        return before || after;
    }

    /** The best one-time code, or null. */
    public static Hit code(String text) {
        if (text == null || text.isEmpty()) return null;
        String f = fold(text);
        List<int[]> words = spans(CODE_WORD, f);
        if (words.isEmpty()) return null;
        Hit best = null;
        int bestD = 80;
        Matcher m = DIGITS.matcher(text);
        while (m.find()) {
            int s = m.start(1), e = m.end(1);
            if (inNumberRun(text, s, e)) continue;
            int d = distance(s, e, words);
            if (d < bestD) {
                bestD = d;
                best = new Hit(CODE, s, e, m.group(1).replace("-", ""));
            }
        }
        if (best != null) return best;
        // No digit code: a short letter-and-digit code right after a code word ("Kod: AB12CD").
        Matcher a = ALNUM_AFTER.matcher(f);
        while (a.find()) {
            String v = text.substring(a.start(1), a.end(1));
            if (digitCount(v) == 0 || digitCount(v) == v.length() || IYS.matcher(v).matches()) continue;
            return new Hit(CODE, a.start(1), a.end(1), v);
        }
        return null;
    }

    /** Every highlight in the text, in reading order: the code, tracking and order numbers, links. */
    public static List<Hit> find(String text) {
        List<Hit> out = new ArrayList<>();
        if (text == null || text.isEmpty()) return out;
        String f = fold(text);
        Matcher l = LINK_RE.matcher(text);
        while (l.find()) out.add(new Hit(LINK, l.start(), l.end(), l.group()));
        Hit c = code(text);
        if (c != null && !overlaps(out, c.start, c.end)) out.add(c);
        List<int[]> track = spans(TRACK_WORD, f), order = spans(ORDER_WORD, f);
        Matcher n = LONG.matcher(text);
        while (n.find()) {
            int s = n.start(1), e = n.end(1);
            String v = n.group(1);
            if (overlaps(out, s, e)) continue;
            int dt = distance(s, e, track), dn = distance(s, e, order);
            int need = 0;
            if (dt <= 40 && dt <= dn && digitCount(v) >= 8) need = TRACKING;
            else if (dn <= 40 && digitCount(v) >= 5) need = ORDER;
            else continue;
            out.add(new Hit(need, s, e, v));
        }
        Collections.sort(out, (x, y) -> Integer.compare(x.start, y.start));
        return out;
    }

    private static boolean overlaps(List<Hit> hits, int s, int e) {
        for (Hit h : hits) if (s < h.end && h.start < e) return true;
        return false;
    }
}
