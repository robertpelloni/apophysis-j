package org.apophysis;

import java.awt.image.BufferedImage;
import java.lang.reflect.Field;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Headless-path coverage for {@link Imager} ({@code TODO.md} pending item):
 * {@link Imager#getBufferedImage} must build the rendered image without
 * touching {@code java.awt.Toolkit} (which throws
 * {@code HeadlessException} where no display exists), and
 * {@link Imager#saveImage} uses it instead of {@code getImage()}.
 * No UI is instantiated.
 */
public class ImagerHeadlessTest {

    static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    static void setIntField(Object target, String name, int value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.setInt(target, value);
    }

    static Imager imagerWithPixels(int width, int height, int[] pixels) throws Exception {
        Imager imager = new Imager();
        setIntField(imager, "width", width);
        setIntField(imager, "height", height);
        setField(imager, "pixels", pixels);
        return imager;
    }

    @Test
    public void testGetBufferedImageNullBeforeRender() {
        // Fresh imager has no pixels yet: mirrors getImage()'s null contract.
        assertNull(new Imager().getBufferedImage());
    }

    @Test
    public void testGetBufferedImageDimensionsAndPixels() throws Exception {
        int[] pixels = new int[] { 0xFFFF0000, 0xFF00FF00 };
        Imager imager = imagerWithPixels(2, 1, pixels);

        BufferedImage image = imager.getBufferedImage();

        assertNotNull(image);
        assertEquals(2, image.getWidth());
        assertEquals(1, image.getHeight());
        assertEquals(BufferedImage.TYPE_INT_RGB, image.getType());
        assertEquals(0xFFFF0000, image.getRGB(0, 0));
        assertEquals(0xFF00FF00, image.getRGB(1, 0));
    }

    @Test
    public void testGetBufferedImageDefensiveCopy() throws Exception {
        // Mutating the returned image must not corrupt the imager's pixels.
        int[] pixels = new int[] { 0xFF0000FF };
        Imager imager = imagerWithPixels(1, 1, pixels);

        BufferedImage image = imager.getBufferedImage();
        image.setRGB(0, 0, 0xFFFFFF00);

        assertEquals(0xFF0000FF, imager.getBufferedImage().getRGB(0, 0));
    }

    @Test
    public void testMakeImageTransparentBufferedBlackBecomesTransparent() {
        // Opaque black is the transparency key: it must become fully clear.
        BufferedImage source = new BufferedImage(2, 1, BufferedImage.TYPE_INT_ARGB);
        source.setRGB(0, 0, 0xFF000000);
        source.setRGB(1, 0, 0xFFFF0000);

        BufferedImage result = new Imager().makeImageTransparentBuffered(source);

        assertNotNull(result);
        assertEquals(BufferedImage.TYPE_INT_ARGB, result.getType());
        assertEquals(0x00000000, result.getRGB(0, 0));
        assertEquals(0xFFFF0000, result.getRGB(1, 0));
    }

    @Test
    public void testMakeImageTransparentBufferedPreservesNonBlack() {
        // Every non-black pixel, including translucent ones, passes through.
        BufferedImage source = new BufferedImage(2, 1, BufferedImage.TYPE_INT_ARGB);
        source.setRGB(0, 0, 0x800000FF);
        source.setRGB(1, 0, 0xFF00FF00);

        BufferedImage result = new Imager().makeImageTransparentBuffered(source);

        assertEquals(0x800000FF, result.getRGB(0, 0));
        assertEquals(0xFF00FF00, result.getRGB(1, 0));
    }

    @Test
    public void testMakeImageTransparentBufferedNull() {
        assertNull(new Imager().makeImageTransparentBuffered(null));
    }
}
