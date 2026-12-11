/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Reads one line of the analyzer output file (SRS 6.3.5, Oct 1 note):
 * BARCODE|Message type (Test)^Test ID^Test description|Value|Date and time
 * e.g. 1234|Test^B123^T3 Uptake|28|202208221340
 */
public final class Hl7ResultParser {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmm");

    public record ParsedResult(String barcode, String testCode, String description, String value,
                               LocalDateTime testedAt) {
    }

    public static class ParseException extends Exception {
        public ParseException(String message) {
            super(message);
        }
    }

    private Hl7ResultParser() {
    }

    public static ParsedResult parse(String line) throws ParseException {
        if (line == null || line.isBlank()) throw new ParseException("The line is empty.");
        String[] parts = line.trim().split("\\|", -1);
        if (parts.length != 4) {
            throw new ParseException("Expected 4 fields separated by |, found " + parts.length + ".");
        }
        String barcode = parts[0].trim();
        if (barcode.isEmpty()) throw new ParseException("The barcode is missing.");
        String[] msg = parts[1].split("\\^", -1);
        if (msg.length != 3 || !msg[0].trim().equals("Test")) {
            throw new ParseException("The second field must look like Test^Test ID^Description.");
        }
        String code = msg[1].trim();
        if (code.isEmpty()) throw new ParseException("The test ID is missing.");
        String value = parts[2].trim();
        if (value.isEmpty()) throw new ParseException("The result value is missing.");
        String ts = parts[3].trim();
        if (!ts.matches("\\d{12}")) throw new ParseException("The date and time must be 12 digits, YYYYMMDDHHMM.");
        LocalDateTime when;
        try {
            when = LocalDateTime.parse(ts, TIME);
        } catch (DateTimeParseException e) {
            throw new ParseException("The date and time " + ts + " is not a real date.");
        }
        return new ParsedResult(barcode, code, msg[2].trim(), value, when);
    }

    /** Builds a line in the same format, used to make sample files. */
    public static String format(String barcode, String code, String description, String value, LocalDateTime at) {
        return barcode + "|Test^" + code + "^" + description + "|" + value + "|" + TIME.format(at);
    }
}
