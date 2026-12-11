/*
 * Portions of this file were generated with Claude (Anthropic), an AI assistant,
 * and integrated into the project by the SXFT15 team. See README.md, "AI assistance".
 */
package edu.arizona.clms;

import edu.arizona.clms.util.Hl7ResultParser;
import edu.arizona.clms.util.PasswordHasher;
import edu.arizona.clms.util.PasswordPolicy;
import edu.arizona.clms.util.ResultInterpreter;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ResultParsingTest {

    @Test
    void parsesTheConOpsExamples() throws Exception {   // SRS 6.3.5
        var r = Hl7ResultParser.parse("1234|Test^B123^T3 Uptake|28|202208221340");
        assertEquals("1234", r.barcode());
        assertEquals("B123", r.testCode());
        assertEquals("28", r.value());
        assertEquals(LocalDateTime.of(2022, 8, 22, 13, 40), r.testedAt());
        assertEquals("Absent", Hl7ResultParser.parse("5678|Test^U123^Nitrite|Absent|202208221340").value());
    }

    @Test
    void rejectsMalformedLines() {
        for (String bad : new String[]{"1234|Test^B123^T3|28", "1234|Lab^B123^T3|28|202208221340",
                "1234|Test^B123^T3|28|2022082213", "|Test^B123^T3|28|202208221340"}) {
            assertThrows(Hl7ResultParser.ParseException.class, () -> Hl7ResultParser.parse(bad), bad);
        }
    }

    @Test
    void interpretsResults() {
        assertEquals("Normal", ResultInterpreter.flag("24-39", "28"));
        assertEquals("High", ResultInterpreter.flag("70-99", "112"));
        assertEquals("Low", ResultInterpreter.flag("70-99", "65"));
        assertEquals("High", ResultInterpreter.flag("<200", "226"));
        assertEquals("Normal", ResultInterpreter.flag("Absent", "Absent"));
        assertEquals("Not expected", ResultInterpreter.flag("Absent", "Present"));
    }

    @Test
    void passwordsAreHashedAndChecked() {   // SRS 6.2.5
        String hash = PasswordHasher.hash("Manager#1");
        assertNotEquals("Manager#1", hash);
        assertTrue(PasswordHasher.matches("Manager#1", hash));
        assertFalse(PasswordHasher.matches("manager#1", hash));
        assertNull(PasswordPolicy.problem(PasswordPolicy.temporary()));
        assertNotNull(PasswordPolicy.problem("password"));
    }
}
