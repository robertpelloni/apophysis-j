package org.apophysis;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Headless integration coverage for the flame-file path used by
 * {@code --headless --in test.flame}: parses the {@code /test.flame}
 * fixture by delegating to {@code Main.readControlPoint}, without
 * instantiating any UI.
 */
public class FlameFileTest {

    /**
     * Delegates to {@code Main.readControlPoint} so the test exercises the
     * production scan loop directly (xform/finalxform/color plus
     * palette/colors branches and {@code appendUnknown}) instead of a
     * mirror copy that can drift.
     */
    static ControlPoint readFlame(BufferedReader r) throws Exception {
        return Main.readControlPoint(r);
    }

    @Test
    public void testParseTestFlame() throws Exception {
        InputStream in = getClass().getResourceAsStream("/test.flame");
        assertNotNull("src/test/resources/test.flame must be on the test classpath", in);

        ControlPoint cp;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            cp = readFlame(r);
        }

        assertNotNull("test.flame must contain one <flame> block", cp);
        assertEquals("test", cp.name);
        assertEquals(2, cp.nxforms);

        // Round-trip through the writer; the headless path saves what it parsed.
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        cp.save(pw);
        pw.flush();
        String saved = sw.toString();
        assertTrue(saved.contains("<flame "));
        assertTrue(saved.contains("linear="));
        assertTrue(saved.contains("sinusoidal="));
        assertTrue(saved.contains("</flame>"));
    }

    @Test
    public void testEmptyInputYieldsNoFlame() throws Exception {
        ControlPoint cp = readFlame(new BufferedReader(new StringReader("")));
        assertNull("empty input must yield no flame, as in Main.readControlPoint", cp);
    }
}
