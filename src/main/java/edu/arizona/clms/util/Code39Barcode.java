/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.util;

import java.util.Map;

/** Draws a Code 39 barcode as inline SVG for the sample label (SRS 6.3.4). */
public final class Code39Barcode {

    // n = narrow, w = wide; bar, space, bar, ... (9 elements per character)
    private static final Map<Character, String> PATTERNS = Map.ofEntries(
            Map.entry('0', "nnnwwnwnn"), Map.entry('1', "wnnwnnnnw"), Map.entry('2', "nnwwnnnnw"),
            Map.entry('3', "wnwwnnnnn"), Map.entry('4', "nnnwwnnnw"), Map.entry('5', "wnnwwnnnn"),
            Map.entry('6', "nnwwwnnnn"), Map.entry('7', "nnnwnnwnw"), Map.entry('8', "wnnwnnwnn"),
            Map.entry('9', "nnwwnnwnn"), Map.entry('*', "nwnnwnwnn"));

    private Code39Barcode() {
    }

    public static String svg(String digits) {
        if (digits == null || !digits.matches("\\d+")) throw new IllegalArgumentException("Barcode must be digits");
        StringBuilder rects = new StringBuilder();
        int x = 0;
        for (char ch : ("*" + digits + "*").toCharArray()) {
            String p = PATTERNS.get(ch);
            for (int i = 0; i < p.length(); i++) {
                int w = p.charAt(i) == 'w' ? 3 : 1;
                if (i % 2 == 0) {
                    rects.append("<rect x=\"").append(x).append("\" y=\"0\" width=\"").append(w).append("\" height=\"50\"/>");
                }
                x += w;
            }
            x += 1; // gap between characters
        }
        return "<svg class=\"barcode\" xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 " + x
                + " 50\" preserveAspectRatio=\"none\" role=\"img\" aria-label=\"Barcode " + digits + "\">"
                + rects + "</svg>";
    }
}
