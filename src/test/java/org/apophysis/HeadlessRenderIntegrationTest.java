package org.apophysis;

import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URI;
import java.nio.file.Files;
import java.util.List;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Full {@code --headless --in/--out} path coverage
 * ({@code docs/TODO.md} immediate item): parses
 * {@code src/test/resources/test.flame} through the same static
 * {@code Main.openXMLFile} entry the headless branch of
 * {@code Apophysis.main} uses, renders it with a
 * {@code HeadlessRendererTarget} (no UI is instantiated), and saves
 * the result through the Toolkit-free {@code Imager.saveImage}.
 */
public class HeadlessRenderIntegrationTest {

    static String fixturePath() throws Exception {
        java.net.URL url = HeadlessRenderIntegrationTest.class.getResource("/test.flame");
        assertNotNull("src/test/resources/test.flame must be on the test classpath", url);
        URI uri = url.toURI();
        return new File(uri).getAbsolutePath();
    }

    @Test
    public void testHeadlessParseRenderSave() throws Exception {
        List<ControlPoint> flames = Main.openXMLFile(fixturePath());
        assertNotNull(flames);
        assertFalse("test.flame must contain at least one <flame> block", flames.isEmpty());

        ControlPoint cp = flames.get(0);
        // Keep the suite fast: small frame, low density.
        cp.width = 80;
        cp.height = 60;
        cp.sample_density = 2;

        HeadlessRendererTarget target = new HeadlessRendererTarget();
        Renderer renderer = new Renderer(target);
        renderer.setCP(cp);
        renderer.render();

        BufferedImage image = renderer.imager.getBufferedImage();
        assertNotNull("render must produce an image without a display", image);
        assertEquals(80, image.getWidth());
        assertEquals(60, image.getHeight());

        File out = File.createTempFile("headless-render-test", ".png");
        try {
            renderer.imager.saveImage(out.getAbsolutePath(), false, false, false);
            assertTrue("saveImage must write the output file", out.isFile());
            assertTrue("saved image must not be empty", out.length() > 0);
        } finally {
            Files.deleteIfExists(out.toPath());
        }
    }

    @Test
    public void testHeadlessMissingFileYieldsNoFlames() {
        // Mirrors the headless branch: a bad --in path parses to nothing.
        List<ControlPoint> flames = Main.openXMLFile("no-such-flame-file.flame");
        assertNotNull(flames);
        assertTrue(flames.isEmpty());
    }
}
