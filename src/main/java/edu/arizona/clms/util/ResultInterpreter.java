/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Compares a result value with its normal reference range. */
public final class ResultInterpreter {

    public static final String NORMAL = "Normal";
    public static final String HIGH = "High";
    public static final String LOW = "Low";
    public static final String NOT_EXPECTED = "Not expected";

    private static final Pattern BETWEEN = Pattern.compile("^\\s*([\\d.]+)\\s*[-–]\\s*([\\d.]+)\\s*$");
    private static final Pattern BELOW = Pattern.compile("^\\s*<\\s*([\\d.]+)\\s*$");

    private ResultInterpreter() {
    }

    /** Returns Normal, High, Low, Not expected, or "" when there is no value yet. */
    public static String flag(String range, String value) {
        if (value == null || value.isBlank()) return "";
        if (range == null || range.isBlank()) return "";
        Matcher m = BETWEEN.matcher(range);
        Matcher b = BELOW.matcher(range);
        Double v = parse(value);
        if (m.matches()) {
            if (v == null) return NOT_EXPECTED;
            double lo = Double.parseDouble(m.group(1)), hi = Double.parseDouble(m.group(2));
            return v > hi ? HIGH : v < lo ? LOW : NORMAL;
        }
        if (b.matches()) {
            if (v == null) return NOT_EXPECTED;
            return v >= Double.parseDouble(b.group(1)) ? HIGH : NORMAL;
        }
        return value.trim().equalsIgnoreCase(range.trim()) ? NORMAL : NOT_EXPECTED;
    }

    private static Double parse(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
